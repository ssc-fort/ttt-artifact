//! Sweep driver for the `taplo` crate (TOML CST): depth + width shapes.
//!
//! nested-array (depth): `a=[[[ … ]]]` — parse_value->parse_array->parse_value
//!   recurses (the crate's own FIXME(recursion) notes deep nesting overflows).
//! wide-table (width): n flat top-level `k=v` lines. Flat; parses without deep
//!   recursion — intended benign.
//!
//! Entry point reused verbatim: taplo::parser::parse (operates on the text/CST).

use harness_rt::{run, Case, Load};

/// depth: n nested arrays `a=[[[ … ]]]`
fn nested_array(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(2 * n + 2);
    s.push_str("a=");
    for _ in 0..n {
        s.push('[');
    }
    for _ in 0..n {
        s.push(']');
    }
    s.into_bytes()
}

/// width: n flat top-level `k=v` lines (benign-intended)
fn wide_table(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(8 * n);
    for i in 0..n {
        s.push('k');
        s.push_str(&i.to_string());
        s.push('=');
        s.push_str(&i.to_string());
        s.push('\n');
    }
    s.into_bytes()
}

fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    // parse recurses before reporting; a stack overflow aborts here.
    let parsed = taplo::parser::parse(text);
    if parsed.errors.is_empty() {
        Load::Parsed
    } else {
        Load::Domain(format!("{} parse error(s)", parsed.errors.len()))
    }
}

fn main() {
    run(&[
        Case { name: "nested-array", gen: nested_array, load },
        Case { name: "wide-table",   gen: wide_table,   load },
    ]);
}
