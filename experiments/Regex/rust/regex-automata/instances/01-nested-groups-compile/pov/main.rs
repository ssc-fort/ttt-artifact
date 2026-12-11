//! Sweep driver for the `regex-automata` crate (Regex): depth + width shapes.
//!
//! Canonical Regex menu (the PATTERN is the input; load = compile):
//!   nested-groups-compile (depth)  — `((((a))))`, nested capture groups.
//!   flat-alternation      (width)  — `a|a|...|a`, flat alternation; benign-intended.
//!
//! `load` compiles the pattern via regex_automata::meta::Regex::new (the meta
//! engine that composes all backends; the public pattern-string compile entry).

use harness_rt::{run, Case, Load};
use regex_automata::meta::Regex;

/// Depth: `((((a))))` with n nested groups.
fn nested_groups_compile(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(2 * n + 1);
    for _ in 0..n {
        s.push('(');
    }
    s.push('a');
    for _ in 0..n {
        s.push(')');
    }
    s.into_bytes()
}

/// Width: `a|a|...|a` with n+1 alternatives (n '|' separators). Flat, not nested.
fn flat_alternation(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(2 * n + 1);
    for _ in 0..n {
        s.push_str("a|");
    }
    s.push('a');
    s.into_bytes()
}

/// Compile the pattern (dropped here, inside the timed region).
fn load(bytes: &[u8]) -> Load {
    let Ok(pattern) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    match Regex::new(pattern) {
        Ok(_re) => Load::Parsed,
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "nested-groups-compile", gen: nested_groups_compile, load },
        Case { name: "flat-alternation", gen: flat_alternation, load },
    ]);
}
