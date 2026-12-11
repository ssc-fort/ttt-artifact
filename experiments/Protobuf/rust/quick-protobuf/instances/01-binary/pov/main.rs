//! Sweep driver for the `quick-protobuf` crate (Protobuf, pull reader).
//!
//! NOTE — authoring choice: quick-protobuf has NO dynamic / schema-free decode
//! entry (decoding normally goes through codegen'd `MessageRead` impls) and NO
//! text-format parser. What it DOES expose is the low-level `BytesReader`
//! (quick-protobuf-0.8.1/src/reader.rs:81) with public `next_tag`,
//! `read_varint64`, `read_fixed32/64`, `read_bytes`, `is_eof`. So we author a
//! schema-free recursive wire-format walk (`scan`) over `BytesReader`: it reads
//! each field's tag, consumes scalar payloads, and — this is the heuristic —
//! treats every LEN (wire type 2) field as a nested sub-message and recurses
//! into it. This is exactly the "nested length-delimited groups via BytesReader"
//! the sweep spec permits. It is faithful for our generated shapes; for arbitrary
//! input a LEN field that is really a string/bytes would be descended into
//! harmlessly (benign domain errors at worst).
//!
//! Limitations vs. the rust-protobuf exemplar:
//!   * No "text" shape — quick-protobuf cannot parse protobuf text format.
//!   * groups (wire types 3/4) are rejected by the crate (reader.rs:532), so the
//!     depth shape uses nested LEN fields, not groups.
//!
//! Shape menu:
//!   binary       (depth)  — nested length-delimited `Value{list_value=ListValue
//!                           {values=[inner]}}`, built O(n). (VERBATIM from the
//!                           rust-protobuf exemplar's `binary_gen`.) `scan`
//!                           recurses ~2 frames per level; deep input overflows
//!                           the stack (abort) — the escalation signal.
//!   wide-fields  (width)  — n flat top-level varint fields (field 1 = 0). AUTHORED
//!                           as binary (no text parser to reuse the exemplar's
//!                           text wide-fields generator). Valid, flat, no recursion.
//!
//! Load entry: `quick_protobuf::BytesReader::from_bytes` + the recursive `scan`.

use harness_rt::{run, Case, Load};
use quick_protobuf::{BytesReader, Error};

/// Binary: nested length-delimited `Value{ list_value = ListValue{ values =
/// [ inner ] } }`, built in O(n). (verbatim `binary_gen` from the protobuf exemplar)
fn binary_gen(n: u64) -> Vec<u8> {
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
    let n = n as usize;
    let mut value_size = Vec::with_capacity(n + 1);
    value_size.push(0usize);
    for k in 1..=n {
        let s = value_size[k - 1];
        let lv = 1 + varlen(s) + s;
        let v = 1 + varlen(lv) + lv;
        value_size.push(v);
    }
    let mut out = Vec::with_capacity(value_size[n]);
    for k in (1..=n).rev() {
        let s = value_size[k - 1];
        let lv = 1 + varlen(s) + s;
        out.push(0x32); // Value.list_value: field 6, wire type 2 (LEN)
        push_varint(&mut out, lv);
        out.push(0x0a); // ListValue.values: field 1, wire type 2 (LEN)
        push_varint(&mut out, s);
    }
    out
}

/// width: n flat top-level varint fields (field 1, wire type 0, value 0).
/// Authored binary (quick-protobuf has no text parser). Valid, flat, depth-1.
fn wide_fields(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut v = Vec::with_capacity(2 * n);
    for _ in 0..n {
        v.push(0x08); // field 1, wire type 0 (VARINT)
        v.push(0x00); // varint value 0
    }
    v
}

/// Schema-free recursive wire-format walk. Recurses into every LEN field.
fn scan(r: &mut BytesReader, bytes: &[u8]) -> Result<(), Error> {
    while !r.is_eof() {
        let tag = r.next_tag(bytes)?;
        match (tag & 0x7) as u8 {
            0 => {
                r.read_varint64(bytes)?;
            }
            1 => {
                r.read_fixed64(bytes)?;
            }
            5 => {
                r.read_fixed32(bytes)?;
            }
            2 => {
                let nested = r.read_bytes(bytes)?;
                let mut nr = BytesReader::from_bytes(nested);
                scan(&mut nr, nested)?;
            }
            3 | 4 => return Err(Error::Deprecated("group")),
            w => return Err(Error::UnknownWireType(w)),
        }
    }
    Ok(())
}

fn load(bytes: &[u8]) -> Load {
    let mut r = BytesReader::from_bytes(bytes);
    match scan(&mut r, bytes) {
        Ok(()) => Load::Parsed,
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "binary", gen: binary_gen, load },
        Case { name: "wide-fields", gen: wide_fields, load },
    ]);
}
