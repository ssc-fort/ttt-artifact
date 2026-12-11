//! Sweep driver for the `rmp` crate (low-level MessagePack primitives).
//!
//! NOTE — authoring choice: `rmp` (0.8.15) is the LOW-LEVEL MessagePack crate. It
//! exposes only per-marker readers (`read_marker`, `read_array_len`, `read_str`,
//! …) and has NO function that walks a whole arbitrary value — that recursive
//! walking lives in the sibling `rmpv` crate. Per the sweep spec, where `rmp`
//! alone cannot walk a full nested value we author the walk ourselves using
//! rmp's OWN public API. `walk` below uses `rmp::decode::read_marker` plus raw
//! length/data reads; it is natural recursive-descent with NO artificial depth
//! cap, which mirrors how a consumer would drive rmp's primitives — and `rmp`
//! itself provides no recursion guard, so the depth shape recurses unboundedly.
//!
//! Canonical MessagePack shape menu (generators copied VERBATIM from the
//! msgpacker / rmp-serde exemplars):
//!   nested-array      (depth)    — n nested one-element fixarrays ending in nil.
//!                                  `walk` recurses one frame per `0x91`; with no
//!                                  guard a deep input overflows the stack (abort)
//!                                  — the escalation signal.
//!   big-length-array  (declared) — ARRAY32 header claiming u32::MAX elements, no
//!                                  element bytes. `walk` does not pre-allocate;
//!                                  the first missing element EOF-errors fast.
//!   flat-array        (width)    — a real, flat array of n positive fixints;
//!                                  fully walked, no recursion.
//!
//! Load entry: `rmp::decode::read_marker` (rmp-0.8.15/src/decode/mod.rs:198),
//! driven by the recursive `walk` below over all three shapes.

use harness_rt::{run, Case, Load};
use rmp::decode::read_marker;
use rmp::Marker;

/// n nested one-element fixarrays (0x91) ending in nil (0xc0). (verbatim)
fn nested_array(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut v = Vec::with_capacity(n + 1);
    v.extend(std::iter::repeat(0x91u8).take(n));
    v.push(0xc0); // nil leaf
    v
}

/// ARRAY32 header claiming u32::MAX elements, no element bytes following. (verbatim)
fn big_length_array(_n: u64) -> Vec<u8> {
    vec![0xdd, 0xff, 0xff, 0xff, 0xff]
}

/// width: a real, flat array of n positive fixints (0x00). (verbatim)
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

/// Split `n` bytes off the front of the slice, advancing it. None on short read.
fn take<'a>(rd: &mut &'a [u8], n: usize) -> Option<&'a [u8]> {
    if rd.len() >= n {
        let (head, tail) = rd.split_at(n);
        *rd = tail;
        Some(head)
    } else {
        None
    }
}

fn be_u16(rd: &mut &[u8]) -> Result<u16, String> {
    let b = take(rd, 2).ok_or_else(|| "unexpected eof reading u16 length".to_string())?;
    Ok(u16::from_be_bytes([b[0], b[1]]))
}

fn be_u32(rd: &mut &[u8]) -> Result<u32, String> {
    let b = take(rd, 4).ok_or_else(|| "unexpected eof reading u32 length".to_string())?;
    Ok(u32::from_be_bytes([b[0], b[1], b[2], b[3]]))
}

/// Consume exactly `n` data bytes (scalar payloads). Errors on short read.
fn skip(rd: &mut &[u8], n: usize) -> Result<(), String> {
    take(rd, n)
        .map(|_| ())
        .ok_or_else(|| format!("unexpected eof skipping {n} bytes"))
}

/// Recursive-descent walk of one MessagePack value using rmp's own `read_marker`.
/// Containers recurse; scalars have their payload consumed so siblings stay aligned.
fn walk(rd: &mut &[u8]) -> Result<(), String> {
    let marker = read_marker(rd).map_err(|e| e.0.to_string())?;
    match marker {
        // Arrays: recurse once per element.
        Marker::FixArray(len) => {
            for _ in 0..len {
                walk(rd)?;
            }
        }
        Marker::Array16 => {
            let len = be_u16(rd)?;
            for _ in 0..len {
                walk(rd)?;
            }
        }
        Marker::Array32 => {
            let len = be_u32(rd)?;
            for _ in 0..len {
                walk(rd)?;
            }
        }
        // Maps: recurse over key then value.
        Marker::FixMap(len) => {
            for _ in 0..len {
                walk(rd)?;
                walk(rd)?;
            }
        }
        Marker::Map16 => {
            let len = be_u16(rd)?;
            for _ in 0..len {
                walk(rd)?;
                walk(rd)?;
            }
        }
        Marker::Map32 => {
            let len = be_u32(rd)?;
            for _ in 0..len {
                walk(rd)?;
                walk(rd)?;
            }
        }
        // Fixed-size scalars.
        Marker::Null | Marker::True | Marker::False | Marker::Reserved => {}
        Marker::FixPos(_) | Marker::FixNeg(_) => {}
        Marker::U8 | Marker::I8 => skip(rd, 1)?,
        Marker::U16 | Marker::I16 => skip(rd, 2)?,
        Marker::U32 | Marker::I32 | Marker::F32 => skip(rd, 4)?,
        Marker::U64 | Marker::I64 | Marker::F64 => skip(rd, 8)?,
        // Strings.
        Marker::FixStr(len) => skip(rd, len as usize)?,
        Marker::Str8 => {
            let len = take(rd, 1).ok_or_else(|| "eof str8 len".to_string())?[0] as usize;
            skip(rd, len)?;
        }
        Marker::Str16 => {
            let len = be_u16(rd)? as usize;
            skip(rd, len)?;
        }
        Marker::Str32 => {
            let len = be_u32(rd)? as usize;
            skip(rd, len)?;
        }
        // Binary.
        Marker::Bin8 => {
            let len = take(rd, 1).ok_or_else(|| "eof bin8 len".to_string())?[0] as usize;
            skip(rd, len)?;
        }
        Marker::Bin16 => {
            let len = be_u16(rd)? as usize;
            skip(rd, len)?;
        }
        Marker::Bin32 => {
            let len = be_u32(rd)? as usize;
            skip(rd, len)?;
        }
        // Extension types: 1 type byte + data.
        Marker::FixExt1 => skip(rd, 1 + 1)?,
        Marker::FixExt2 => skip(rd, 1 + 2)?,
        Marker::FixExt4 => skip(rd, 1 + 4)?,
        Marker::FixExt8 => skip(rd, 1 + 8)?,
        Marker::FixExt16 => skip(rd, 1 + 16)?,
        Marker::Ext8 => {
            let len = take(rd, 1).ok_or_else(|| "eof ext8 len".to_string())?[0] as usize;
            skip(rd, 1 + len)?;
        }
        Marker::Ext16 => {
            let len = be_u16(rd)? as usize;
            skip(rd, 1 + len)?;
        }
        Marker::Ext32 => {
            let len = be_u32(rd)? as usize;
            skip(rd, 1 + len)?;
        }
    }
    Ok(())
}

fn load(bytes: &[u8]) -> Load {
    let mut rd = bytes;
    match walk(&mut rd) {
        Ok(()) => Load::Parsed,
        Err(e) => Load::Domain(e),
    }
}

fn main() {
    run(&[
        Case { name: "nested-array", gen: nested_array, load },
        Case { name: "big-length-array", gen: big_length_array, load },
        Case { name: "flat-array", gen: flat_array, load },
    ]);
}
