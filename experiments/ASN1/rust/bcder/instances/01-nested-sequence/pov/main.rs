//! Sweep driver for the `bcder` crate (ASN.1 BER/CER/DER).
//!
//! `bcder::Mode::Der.decode(bytes, |cons| cons.skip_all())` is an UNTYPED DER
//! walk: it visits every tag-length-value under the top level without binding to
//! a schema, so the full canonical ASN.1 menu is expressible:
//!   nested-sequence (depth)    — n nested DER SEQUENCEs (verbatim escalation gen).
//!   flat-sequence   (width)    — one SEQUENCE containing n INTEGER elements.
//!   big-length      (declared) — a SEQUENCE whose length header claims ~2 GiB
//!                                but only a few content bytes follow.
//!
//! The DER byte generators are reused verbatim from the `simple_asn1` exemplar;
//! only the `load` fn differs (it calls this crate's parse entry).

use harness_rt::{run, Case, Load};
use std::collections::VecDeque;

/// DER definite length encoding (verbatim from the escalation driver).
fn der_len(len: usize) -> Vec<u8> {
    if len < 0x80 {
        vec![len as u8]
    } else {
        let be = len.to_be_bytes();
        let first = be.iter().position(|&b| b != 0).unwrap();
        let sig = &be[first..];
        let mut out = Vec::with_capacity(sig.len() + 1);
        out.push(0x80 | sig.len() as u8);
        out.extend_from_slice(sig);
        out
    }
}

// --- nested-sequence (depth): verbatim `nest` generator --------------------
fn nested_sequence(n: u64) -> Vec<u8> {
    // innermost: INTEGER 0 (valid leaf)
    let mut buf: VecDeque<u8> = VecDeque::from(vec![0x02, 0x01, 0x00]);
    for _ in 0..n {
        let child_len = buf.len();
        for &b in der_len(child_len).iter().rev() {
            buf.push_front(b);
        }
        buf.push_front(0x30); // SEQUENCE tag
    }
    buf.make_contiguous();
    Vec::from(buf)
}

// --- flat-sequence (width): one SEQUENCE of n INTEGER elements -------------
// 30 <len> | (02 01 00) * n   — a flat, valid SEQUENCE OF n INTEGER-0 values.
fn flat_sequence(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut content = Vec::with_capacity(3 * n);
    for _ in 0..n {
        content.extend_from_slice(&[0x02, 0x01, 0x00]); // INTEGER 0
    }
    let mut out = Vec::with_capacity(1 + 5 + content.len());
    out.push(0x30); // SEQUENCE tag
    out.extend_from_slice(&der_len(content.len()));
    out.extend_from_slice(&content);
    out
}

// --- big-length (declared-length): header claims ~2 GiB, few bytes follow --
// 30 84 7f ff ff ff | 02 01 00   (SEQUENCE claiming 0x7fffffff content bytes
// but only 3 present). Probes pre-allocation / unchecked length reads.
fn big_length(_n: u64) -> Vec<u8> {
    vec![0x30, 0x84, 0x7f, 0xff, 0xff, 0xff, 0x02, 0x01, 0x00]
}

fn load(bytes: &[u8]) -> Load {
    // `&[u8]: IntoSource`; `skip_all` walks every value at the top level.
    match bcder::Mode::Der.decode(bytes, |cons| cons.skip_all()) {
        Ok(()) => Load::Parsed,
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "nested-sequence", gen: nested_sequence, load },
        Case { name: "flat-sequence", gen: flat_sequence, load },
        Case { name: "big-length", gen: big_length, load },
    ]);
}
