//! Sweep driver for the `serde-pickle` crate (Python pickle).
//!
//! Canonical pickle shape menu:
//!   nested-list        (depth) — NONE + TUPLE1 * n + STOP, via value_from_slice
//!                                (parse + convert_value recursion) [verbatim].
//!   nested-list-serde  (depth) — the same payload via from_slice into Value
//!                                (the serde Deserializer recursion) [verbatim].
//!   wide               (width) — a flat list of n NONE elements, built with
//!                                MARK/APPENDS; valid, benign, no deep recursion.
//!
//! Both `load` fns are reused verbatim.

use harness_rt::{run, Case, Load};
use serde_pickle::{from_slice, value_from_slice, DeOptions, Value};

/// NONE, then TUPLE1 repeated n times, then STOP. (verbatim `gen`)
fn nested(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut v = Vec::with_capacity(n + 2);
    v.push(b'N'); // NONE
    for _ in 0..n {
        v.push(0x85); // TUPLE1
    }
    v.push(b'.'); // STOP
    v
}

/// width: a flat list of n NONE elements.
///   ] ( N*n e .
///   EMPTY_LIST, MARK, n*NONE, APPENDS (extends the list with all marked items),
///   STOP. Produces one list of n items, depth 1.
fn wide(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut v = Vec::with_capacity(n + 4);
    v.push(b']'); // EMPTY_LIST
    v.push(b'('); // MARK
    for _ in 0..n {
        v.push(b'N'); // NONE
    }
    v.push(b'e'); // APPENDS
    v.push(b'.'); // STOP
    v
}

fn value_load(bytes: &[u8]) -> Load {
    match value_from_slice(bytes, DeOptions::new()) {
        Ok(_v) => Load::Parsed,
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn serde_load(bytes: &[u8]) -> Load {
    match from_slice::<Value>(bytes, DeOptions::new()) {
        Ok(_v) => Load::Parsed,
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "nested-list", gen: nested, load: value_load },
        Case { name: "nested-list-serde", gen: nested, load: serde_load },
        Case { name: "wide", gen: wide, load: value_load },
    ]);
}
