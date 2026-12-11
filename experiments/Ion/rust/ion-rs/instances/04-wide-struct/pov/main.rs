//! Sweep driver for the `ion-rs` crate (Amazon Ion).
//!
//! Canonical Ion shape menu (plus the sibling container depth cases kept):
//!   nested-struct (depth) — nested text structs {a:{a: … 0 … }} [verbatim].
//!   nested-list   (depth) — nested text lists  [[[ … ]]]        [verbatim].
//!   nested-sexp   (depth) — nested text sexps   ((( … )))       [verbatim].
//!   wide-struct   (width) — one struct with n distinct fields {f0:0,f1:0,…};
//!                           valid, flat, no deep recursion.
//!
//! All use `ion_rs::Element::read_one` (reused verbatim).

use harness_rt::{run, Case, Load};

fn wrap(n: u64, open: &str, close: &str, leaf: &str) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(n * (open.len() + close.len()) + leaf.len());
    for _ in 0..n {
        s.push_str(open);
    }
    s.push_str(leaf);
    for _ in 0..n {
        s.push_str(close);
    }
    s.into_bytes()
}

fn nested_list(n: u64) -> Vec<u8> {
    wrap(n, "[", "]", "0")
}

fn nested_sexp(n: u64) -> Vec<u8> {
    wrap(n, "(", ")", "0")
}

fn nested_struct(n: u64) -> Vec<u8> {
    // {a:{a: … 0 … }}
    wrap(n, "{a:", "}", "0")
}

/// width: one struct with n distinct integer fields: {f0:0,f1:0,…,f{n-1}:0}.
/// Flat (depth 1), valid Ion, fully materialized into one Element.
fn wide_struct(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(8 * n + 2);
    s.push('{');
    for i in 0..n {
        if i > 0 {
            s.push(',');
        }
        s.push('f');
        s.push_str(&i.to_string());
        s.push(':');
        s.push('0');
    }
    s.push('}');
    s.into_bytes()
}

fn load(bytes: &[u8]) -> Load {
    match ion_rs::Element::read_one(bytes) {
        Ok(_e) => Load::Parsed, // dropped here, inside the timed region
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "nested-struct", gen: nested_struct, load },
        Case { name: "nested-list", gen: nested_list, load },
        Case { name: "nested-sexp", gen: nested_sexp, load },
        Case { name: "wide-struct", gen: wide_struct, load },
    ]);
}
