//! Sweep driver for the `rmpv` crate (MessagePack, dynamic `Value`).
//!
//! Canonical MessagePack shape menu (payload generators copied VERBATIM from the
//! msgpacker / rmp-serde exemplars — the byte layout is format-level, not crate-
//! level):
//!   nested-array      (depth)    — n nested one-element fixarrays ending in nil.
//!                                  `read_value` recurses one level per `0x91`;
//!                                  rmpv guards this with MAX_DEPTH = 1024, so a
//!                                  deep input returns `Error::DepthLimitExceeded`
//!                                  (see rmpv-1.3.1/src/decode/value.rs:84 and
//!                                  decode/mod.rs:14,28).
//!   big-length-array  (declared) — a 5-byte ARRAY32 header claiming u32::MAX
//!                                  elements, no element bytes. `read_array_data`
//!                                  deliberately does NOT pre-allocate
//!                                  (value.rs:16-18), so this EOF-errors instead
//!                                  of exhausting memory.
//!   flat-array        (width)    — a real, flat array of n positive fixints;
//!                                  valid MessagePack, fully read, no recursion.
//!
//! Load entry: `rmpv::decode::read_value(&mut &bytes[..])` — reads one dynamic
//! `Value`, which walks all three shapes. (rmpv-1.3.1/src/decode/value.rs:221,
//! re-exported at decode/mod.rs:10.)

use harness_rt::{run, Case, Load};

/// n nested one-element fixarrays (0x91) ending in nil (0xc0). (verbatim)
fn nested_array(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut v = Vec::with_capacity(n + 1);
    v.extend(std::iter::repeat(0x91u8).take(n));
    v.push(0xc0); // nil leaf
    v
}

/// ARRAY32 header claiming u32::MAX elements, no element bytes following. (verbatim)
/// n is irrelevant: the declared length is read but elements are never present.
fn big_length_array(_n: u64) -> Vec<u8> {
    vec![0xdd, 0xff, 0xff, 0xff, 0xff]
}

/// width: a real, flat array of n positive fixints (0x00). Valid MessagePack,
/// fully read; no deep recursion. (verbatim)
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

/// Read one dynamic `Value` from the whole buffer. Covers every shape.
fn load(bytes: &[u8]) -> Load {
    match rmpv::decode::read_value(&mut &bytes[..]) {
        Ok(_v) => Load::Parsed,
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "nested-array", gen: nested_array, load },
        Case { name: "big-length-array", gen: big_length_array, load },
        Case { name: "flat-array", gen: flat_array, load },
    ]);
}
