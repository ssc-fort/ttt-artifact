//! Sweep driver for the `protobuf` crate (rust-protobuf 3.7.2).
//!
//! Canonical protobuf shape menu:
//!   text         (depth)  — nested `list_value { values { ... } }` messages
//!                           parsed from TEXT format (no depth limit) [verbatim].
//!   binary       (depth)  — the same nesting as length-delimited BINARY
//!                           (capped at recursion depth 100) [verbatim].
//!   wide-fields  (width)  — a `Struct` with n scalar (number_value) fields,
//!                           parsed from text format; valid, flat, no recursion.
//!
//! The recursive carrier is the well-known `google.protobuf.Value`. For width we
//! use `Value.struct_value` (a `Struct` = map<string, Value>) with n entries,
//! each value a scalar `number_value`. Both `load` fns are reused verbatim.

use harness_rt::{run, Case, Load};
use protobuf::well_known_types::struct_::Value;
use protobuf::Message;

/// Text format: `list_value { values { ` repeated n times (left unclosed; the
/// parser descends per `{` before reaching the error). (verbatim `text_gen`)
fn text_gen(n: u64) -> Vec<u8> {
    let n = n as usize;
    let unit = "list_value { values { ";
    let mut s = String::with_capacity(unit.len() * n);
    for _ in 0..n {
        s.push_str(unit);
    }
    s.into_bytes()
}

/// Binary: nested length-delimited `Value{ list_value = ListValue{ values =
/// [ inner ] } }`, built in O(n). (verbatim `binary_gen`)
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

/// width: text-format `Struct` with n scalar fields. Each map entry is a
/// `fields { key: "k{i}" value { number_value: 1 } }`. Valid, flat, depth-2.
fn wide_fields(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(40 * n + 16);
    s.push_str("struct_value { ");
    for i in 0..n {
        s.push_str("fields { key: \"k");
        s.push_str(&i.to_string());
        s.push_str("\" value { number_value: 1 } } ");
    }
    s.push('}');
    s.into_bytes()
}

fn text_load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    match protobuf::text_format::parse_from_str::<Value>(text) {
        Ok(_m) => Load::Parsed,
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn binary_load(bytes: &[u8]) -> Load {
    match <Value as Message>::parse_from_bytes(bytes) {
        Ok(_m) => Load::Parsed,
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "text", gen: text_gen, load: text_load },
        Case { name: "binary", gen: binary_gen, load: binary_load },
        Case { name: "wide-fields", gen: wide_fields, load: text_load },
    ]);
}
