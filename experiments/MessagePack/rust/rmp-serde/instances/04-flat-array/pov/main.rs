//! Sweep driver for the `rmp-serde` crate (MessagePack, serde).
//!
//! Canonical MessagePack shape menu (plus the crate's actual finding kept):
//!   nested-array      (depth)    — n nested one-element arrays -> IgnoredAny
//!                                  (the depth_count! guard should cap this).
//!   nested-map        (depth)    — the recursive-enum finding: n nested
//!                                  fixmap-of-one externally-tagged variants
//!                                  (deserialize_enum bypasses the depth guard).
//!   big-length-array  (declared) — ARRAY32 header claiming u32::MAX elements,
//!                                  no element bytes -> IgnoredAny (non
//!                                  pre-allocating: expected to EOF-error).
//!   flat-array        (width)    — a real, flat array of n positive fixints
//!                                  -> IgnoredAny; valid, benign.
//!
//! The `load` fns (enum into `E`, IgnoredAny) and the two nested generators are
//! reused verbatim.

use harness_rt::{run, Case, Load};
use serde::Deserialize;

/// Recursive enum. Externally tagged, so rmp-serde encodes `A(inner)` as a
/// 1-entry map {"A": inner} and the unit variant `B` as the string "B".
#[derive(Deserialize)]
enum E {
    A(Box<E>),
    #[allow(dead_code)]
    B,
}

/// `n` nested newtype variants ending in the unit variant. (verbatim `enum_gen`)
/// Per level: 0x81 (fixmap len 1) 0xA1 0x41 (str "A"); terminal 0xA1 0x42 (str "B").
fn nested_map(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut v = Vec::with_capacity(3 * n + 2);
    for _ in 0..n {
        v.extend_from_slice(&[0x81, 0xA1, 0x41]); // {"A":
    }
    v.extend_from_slice(&[0xA1, 0x42]); // "B"
    v
}

/// `n` nested 1-element arrays, innermost element nil. (verbatim `array_gen`)
/// Per level: 0x91 (fixarray len 1); terminal 0xC0 (nil).
fn nested_array(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut v = Vec::with_capacity(n + 1);
    for _ in 0..n {
        v.push(0x91);
    }
    v.push(0xC0);
    v
}

/// declared-length: ARRAY32 header claiming u32::MAX elements, no elements.
/// IgnoredAny does not pre-allocate, so this probes that the length is not
/// trusted before reading (expected: a quick EOF domain error). n irrelevant.
fn big_length_array(_n: u64) -> Vec<u8> {
    vec![0xdd, 0xff, 0xff, 0xff, 0xff]
}

/// width: a real, flat array of n positive fixints (0x00). Valid, fully read.
fn flat_array(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut v = Vec::with_capacity(n + 5);
    if n <= 15 {
        v.push(0x90 | n as u8); // fixarray
    } else if n <= u16::MAX as usize {
        v.push(0xdc); // array16
        v.extend_from_slice(&(n as u16).to_be_bytes());
    } else {
        v.push(0xdd); // array32
        v.extend_from_slice(&(n as u32).to_be_bytes());
    }
    v.extend(std::iter::repeat(0x00u8).take(n));
    v
}

fn enum_load(bytes: &[u8]) -> Load {
    match rmp_serde::from_slice::<E>(bytes) {
        Ok(_v) => Load::Parsed,
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn array_load(bytes: &[u8]) -> Load {
    match rmp_serde::from_slice::<serde::de::IgnoredAny>(bytes) {
        Ok(_v) => Load::Parsed,
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "nested-array", gen: nested_array, load: array_load },
        Case { name: "nested-map", gen: nested_map, load: enum_load },
        Case { name: "big-length-array", gen: big_length_array, load: array_load },
        Case { name: "flat-array", gen: flat_array, load: array_load },
    ]);
}
