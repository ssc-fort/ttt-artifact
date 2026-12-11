//! Sweep driver for the `cbor4ii` crate (CBOR, serde).
//!
//! Canonical CBOR shape menu (byte generators are format-level, identical
//! across every CBOR crate):
//!   nested-array      (depth)    — n nested one-element arrays, innermost
//!                                  = uint 0. Probes recursion in the decoder.
//!   flat-array        (width)    — one array of n uint-0 items, declared with
//!                                  a 4-byte count. Valid, fully read.
//!   big-length-string (declared) — a byte-string header claiming 2^50 bytes
//!                                  with only a few bytes supplied. Probes
//!                                  whether the declared length is trusted /
//!                                  pre-allocated before the bytes are read.
//!
//! load: cbor4ii::serde::from_slice::<serde::de::IgnoredAny>(bytes)
//!   (public entry: cbor4ii-1.2.5/src/serde.rs:56, re-exported at
//!    src/serde.rs:88 as `pub use slice_reader::from_slice`; the whole
//!    `serde` module is gated on the serde1 feature). Returns
//!    DecodeError<Infallible>, whose Display is used for the domain message.

use harness_rt::{run, Case, Load};

/// depth: n nested one-element arrays, innermost element uint 0.
/// Per level: 0x81 (array of 1) ×n, terminal 0x00 (uint 0).
fn nested_array(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut v = Vec::with_capacity(n + 1);
    for _ in 0..n {
        v.push(0x81);
    }
    v.push(0x00);
    v
}

/// width: one array of n uint-0 items.
/// 0x9a (array, 4-byte count follows) + big-endian u32(n) + n×0x00.
fn flat_array(n: u64) -> Vec<u8> {
    let n = n as usize;
    let count = n as u32;
    let mut v = Vec::with_capacity(n + 5);
    v.push(0x9a);
    v.extend_from_slice(&count.to_be_bytes());
    v.extend(std::iter::repeat(0x00u8).take(n));
    v
}

/// declared-length: byte-string header claims 2^50 bytes, few supplied.
/// 0x5b (byte string, 8-byte length follows) + big-endian u64(1<<50)
/// + min(n,1024)×0x41. n only grows the supplied tail (capped at 1024).
fn big_length_string(n: u64) -> Vec<u8> {
    let n = n as usize;
    let supplied = n.min(1024);
    let mut v = Vec::with_capacity(9 + supplied);
    v.push(0x5b);
    v.extend_from_slice(&(1u64 << 50).to_be_bytes());
    v.extend(std::iter::repeat(0x41u8).take(supplied));
    v
}

fn load(bytes: &[u8]) -> Load {
    match cbor4ii::serde::from_slice::<serde::de::IgnoredAny>(bytes) {
        Ok(_v) => Load::Parsed,
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "nested-array", gen: nested_array, load },
        Case { name: "flat-array", gen: flat_array, load },
        Case { name: "big-length-string", gen: big_length_string, load },
    ]);
}
