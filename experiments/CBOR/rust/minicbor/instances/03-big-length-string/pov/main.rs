//! Sweep driver for the `minicbor` crate (CBOR).
//!
//! minicbor is not serde-based: it has its own `Decode` trait, so there is no
//! `IgnoredAny`. The faithful "ignore the whole value" entry is
//! `Decoder::new(bytes).skip()`, which fully walks one complete CBOR item,
//! descending through all nesting and reading every declared byte — the same
//! obligation serde's IgnoredAny carries for the other CBOR crates. (Decoding
//! into a single `minicbor::data::Token` would read only the head byte and
//! never recurse, so it is NOT used for the depth shape.)
//!
//! Canonical CBOR shape menu (byte generators are format-level, identical
//! across every CBOR crate):
//!   nested-array      (depth)    — n nested one-element arrays, innermost
//!                                  = uint 0. Probes recursion/skip depth.
//!                                  NOTE: the alloc `skip()` is iterative
//!                                  (counts items / uses a Vec stack) and does
//!                                  not recurse on *definite* nested arrays, so
//!                                  this shape is expected to stay bounded here.
//!   flat-array        (width)    — one array of n uint-0 items, declared with
//!                                  a 4-byte count. Valid, fully walked.
//!   big-length-string (declared) — a byte-string header claiming 2^50 bytes
//!                                  with only a few bytes supplied. Probes
//!                                  whether the declared length is trusted
//!                                  before the bytes are read (bytes_iter is
//!                                  expected to EOF-error quickly).
//!
//! load: minicbor::Decoder::new(bytes).skip()
//!   (public entries: Decoder::new at
//!    minicbor-2.3.1/src/decode/decoder.rs:17, skip at :550 under feature
//!    `alloc`). decode::Error implements Display (src/decode/error.rs:224).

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
    let mut dec = minicbor::Decoder::new(bytes);
    match dec.skip() {
        Ok(()) => Load::Parsed,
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
