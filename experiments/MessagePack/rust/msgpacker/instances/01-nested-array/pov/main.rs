//! Sweep driver for the `msgpacker` crate (MessagePack).
//!
//! Canonical MessagePack shape menu:
//!   nested-array      (depth)    — n nested one-element arrays (verbatim `nest`).
//!   big-length-array  (declared) — a 5-byte ARRAY32 header claiming u32::MAX
//!                                  elements, no element bytes (verbatim `bigalloc`;
//!                                  the native Vec<u64> path pre-allocates).
//!   flat-array        (width)    — a real array of n positive-fixint 0s, decoded
//!                                  via serde into IgnoredAny; valid, benign, flat.
//!
//! The two existing `load` fns (serde IgnoredAny / native Vec<u64>) are reused
//! verbatim; the new width shape reuses `load_nest`.

use harness_rt::{run, Case, Load};
use serde::de::IgnoredAny;

/// n nested one-element fixarrays (0x91) ending in nil (0xc0). (verbatim)
fn nested_array(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut v = Vec::with_capacity(n + 1);
    v.extend(std::iter::repeat(0x91u8).take(n));
    v.push(0xc0); // nil leaf
    v
}

/// ARRAY32 header claiming u32::MAX elements, no element bytes following. (verbatim)
/// n is irrelevant: the allocation is driven by the length field, not input size.
fn big_length_array(_n: u64) -> Vec<u8> {
    vec![0xdd, 0xff, 0xff, 0xff, 0xff]
}

/// width: a real, flat array of n positive fixints (0x00). Valid MessagePack,
/// fully read by the serde deserializer; no deep recursion.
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
    v.extend(std::iter::repeat(0x00u8).take(n)); // n * positive fixint 0
    v
}

fn load_nest(bytes: &[u8]) -> Load {
    match msgpacker::serde::from_slice::<IgnoredAny>(bytes) {
        Ok(_v) => Load::Parsed,
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn load_bigalloc(bytes: &[u8]) -> Load {
    // Vec<u64>: 4.29G elements * 8 bytes ≈ 34 GB, over the 8 GiB cap, so a real
    // allocation attempt aborts rather than quietly succeeding.
    match msgpacker::unpack_from_slice::<Vec<u64>>(bytes) {
        Ok((_rest, _v)) => Load::Parsed,
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "nested-array", gen: nested_array, load: load_nest },
        Case { name: "big-length-array", gen: big_length_array, load: load_bigalloc },
        Case { name: "flat-array", gen: flat_array, load: load_nest },
    ]);
}
