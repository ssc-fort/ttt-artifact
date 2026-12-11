//! Sweep driver for the `prost` crate (Protobuf).
//!
//! NOTE — authoring choice: prost has NO dynamic / schema-free decoder — decoding
//! always targets a concrete type implementing `prost::Message` (message.rs:105,
//! `fn decode(impl Buf) -> Result<Self, DecodeError>`), and prost's default
//! `derive` feature is on (prost-0.14.6/Cargo.toml:40-44), so we DECLARE our own
//! minimal `#[derive(Message)]` types rather than inventing any API:
//!   * `Nested { inner: Option<Box<Nested>> }` — a recursive message (field 1) so
//!     the depth shape actually recurses through prost's decoder.
//!   * `Wide { values: Vec<i64> }` — a flat repeated field for the width shape.
//!
//! prost enforces a hard recursion guard `RECURSION_LIMIT = 100`
//! (prost-0.14.6/src/lib.rs:30), so the depth shape returns a `DecodeError`
//! ("recursion limit reached") once nesting exceeds 100 — it cannot be driven to
//! a stack overflow. This is the analogue of the rust-protobuf exemplar's capped
//! binary shape. There is no text-format shape (prost has no text parser).
//!
//! Shape menu:
//!   binary       (depth)  — nested length-delimited `Nested{ inner = ... }`,
//!                           built O(n), innermost empty. Decoded into `Nested`;
//!                           prost caps recursion at 100 (domain error beyond).
//!   wide-fields  (width)  — n flat top-level varint entries of repeated field 1,
//!                           decoded into `Wide.values: Vec<i64>`. Valid, flat.
//!
//! Load entries: `<Nested as prost::Message>::decode(bytes)` and
//! `<Wide as prost::Message>::decode(bytes)`.

use harness_rt::{run, Case, Load};
use prost::Message;

/// Recursive message: field 1 is an optional boxed child of the same type.
#[derive(Clone, PartialEq, Message)]
struct Nested {
    #[prost(message, optional, boxed, tag = "1")]
    inner: Option<Box<Nested>>,
}

/// Flat message: field 1 is a repeated int64.
#[derive(Clone, PartialEq, Message)]
struct Wide {
    #[prost(int64, repeated, tag = "1")]
    values: Vec<i64>,
}

fn push_varint(out: &mut Vec<u8>, mut v: usize) {
    loop {
        let byte = (v & 0x7f) as u8;
        v >>= 7;
        if v == 0 {
            out.push(byte);
            break;
        } else {
            out.push(byte | 0x80);
        }
    }
}

fn varlen(mut v: usize) -> usize {
    let mut len = 1;
    while v >= 0x80 {
        v >>= 7;
        len += 1;
    }
    len
}

/// depth: n nested length-delimited `Nested{ inner }` messages (field 1, wire
/// type 2), innermost empty. Built O(n), outermost first.
fn binary_gen(n: u64) -> Vec<u8> {
    let n = n as usize;
    // size[k] = encoded byte length of a k-deep Nested message (size[0] = 0).
    let mut size = Vec::with_capacity(n + 1);
    size.push(0usize);
    for k in 1..=n {
        let s = size[k - 1];
        let framed = 1 + varlen(s) + s; // tag(1) + len varint + payload
        size.push(framed);
    }
    let mut out = Vec::with_capacity(size[n]);
    for k in (1..=n).rev() {
        let s = size[k - 1];
        out.push(0x0a); // Nested.inner: field 1, wire type 2 (LEN)
        push_varint(&mut out, s);
    }
    out
}

/// width: n flat top-level varint entries for repeated field 1, value 0.
fn wide_fields(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut v = Vec::with_capacity(2 * n);
    for _ in 0..n {
        v.push(0x08); // field 1, wire type 0 (VARINT)
        v.push(0x00); // varint value 0
    }
    v
}

fn load_depth(bytes: &[u8]) -> Load {
    match Nested::decode(bytes) {
        Ok(_m) => Load::Parsed,
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn load_width(bytes: &[u8]) -> Load {
    match Wide::decode(bytes) {
        Ok(_m) => Load::Parsed,
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "binary", gen: binary_gen, load: load_depth },
        Case { name: "wide-fields", gen: wide_fields, load: load_width },
    ]);
}
