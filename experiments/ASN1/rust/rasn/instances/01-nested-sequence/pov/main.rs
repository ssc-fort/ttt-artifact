//! Sweep driver for the `rasn` crate (ASN.1, BER).
//!
//! Canonical ASN.1 shape menu:
//!   nested-sequence (depth)   — the recursive CHOICE/SEQUENCE nesting from the
//!                               escalation driver (BER path, guarded at 128).
//!   flat-sequence   (width)   — one CHOICE `sequence` whose INTEGER `id` is n
//!                               bytes wide (and `next` omitted); valid, fully
//!                               decoded, no recursion.
//!   big-length      (declared)— a TLV whose length header claims ~2 GiB but
//!                               only a few bytes follow (probes pre-allocation).
//!
//! All three decode into the same recursive `RecursiveChoice` type via the
//! escalation driver's `load_ber` (reused verbatim). The BER length helper
//! `ber_len` and the nested `ber` generator are reused verbatim too.
//!
//! (The escalation driver's XER/text depth case is dropped here: this sweep is
//! the binary ASN.1 menu, and XER is an XML text encoding.)

use harness_rt::{run, Case, Load};

#[allow(non_camel_case_types, non_snake_case, unused)]
pub mod rm {
    extern crate alloc;
    use rasn::prelude::*;
    #[derive(AsnType, Debug, Clone, Decode, Encode, PartialEq, Eq, Hash)]
    #[rasn(choice, automatic_tags)]
    pub enum RecursiveChoice {
        id(Integer),
        sequence(RecursiveSequence),
    }
    #[derive(AsnType, Debug, Clone, Decode, Encode, PartialEq, Eq, Hash)]
    #[rasn(automatic_tags)]
    pub struct RecursiveSequence {
        pub id: Integer,
        pub next: Option<Box<RecursiveChoice>>,
    }
}

use rm::RecursiveChoice;

// --- BER length helper (verbatim from the escalation driver) ---------------
fn ber_len(len: usize) -> Vec<u8> {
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

// --- nested-sequence (depth): verbatim `ber` generator ---------------------
fn nested_sequence(n: u64) -> Vec<u8> {
    use std::collections::VecDeque;
    // leaf: RecursiveChoice::id(0) = 80 01 00
    let mut buf: VecDeque<u8> = VecDeque::from(vec![0x80, 0x01, 0x00]);
    let prepend = |buf: &mut VecDeque<u8>, bytes: &[u8]| {
        for &b in bytes.iter().rev() {
            buf.push_front(b);
        }
    };
    for _ in 0..n {
        // wrap current child in the `next` field: a1 <len> <child>
        let child_len = buf.len();
        prepend(&mut buf, &ber_len(child_len));
        buf.push_front(0xa1);
        // prepend the id field of this sequence: 80 01 01
        prepend(&mut buf, &[0x80, 0x01, 0x01]);
        // wrap the sequence content in the CHOICE `sequence` alternative: a1 <len> <content>
        let content_len = buf.len();
        prepend(&mut buf, &ber_len(content_len));
        buf.push_front(0xa1);
    }
    buf.make_contiguous();
    Vec::from(buf)
}

// --- flat-sequence (width): one SEQUENCE, a wide INTEGER id ----------------
// RecursiveChoice::sequence(RecursiveSequence{ id: <n-byte positive int>, next: None }).
//   a1 <len> | 80 <intlen> <n * 0x01>
// `next` is OPTIONAL and omitted. The INTEGER bytes are all 0x01 (first byte
// < 0x80, so a valid minimal positive integer). Grows ~n bytes, no recursion.
fn flat_sequence(n: u64) -> Vec<u8> {
    let n = (n as usize).max(1);
    // id field: context [0] primitive = 0x80, length n, value = n * 0x01
    let mut id_field = Vec::with_capacity(2 + n);
    id_field.push(0x80);
    id_field.extend_from_slice(&ber_len(n));
    id_field.extend(std::iter::repeat(0x01u8).take(n));
    // wrap as the CHOICE `sequence` alternative: a1 <len> <id_field>
    let mut out = Vec::with_capacity(2 + id_field.len());
    out.push(0xa1);
    out.extend_from_slice(&ber_len(id_field.len()));
    out.extend_from_slice(&id_field);
    out
}

// --- big-length (declared-length): header claims ~2 GiB, few bytes follow --
// a1 84 7f ff ff ff | 80 01 00   (sequence alternative claiming 0x7fffffff
// content bytes but only 3 present). Probes whether the decoder pre-allocates
// or reads from the declared length before checking the remaining input.
fn big_length(_n: u64) -> Vec<u8> {
    vec![0xa1, 0x84, 0x7f, 0xff, 0xff, 0xff, 0x80, 0x01, 0x00]
}

// --- load (verbatim `load_ber` from the escalation driver) -----------------
fn load_ber(bytes: &[u8]) -> Load {
    match rasn::ber::decode::<RecursiveChoice>(bytes) {
        Ok(_v) => Load::Parsed,
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "nested-sequence", gen: nested_sequence, load: load_ber },
        Case { name: "flat-sequence", gen: flat_sequence, load: load_ber },
        Case { name: "big-length", gen: big_length, load: load_ber },
    ]);
}
