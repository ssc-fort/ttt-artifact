//! Sweep driver for the `jsonpath-rust` crate (JSONPath): depth + width shapes.
//!
//! This is a QUERY-STRING parser (RFC 9535 JSONPath), NOT an arithmetic
//! expression parser, so the payloads below are ADAPTED to JSONPath syntax
//! (they are not the EL `(((1)))` / `a+a+...` shapes). The `load` parses a
//! JSONPath query string only — no JSON document is queried.
//!
//! `load`: `jsonpath_rust::parser::parse_json_path(text)`. See
//! `rust/crates/jsonpath-rust-1.0.13/src/parser.rs:38` (`pub fn parse_json_path`);
//! `parser` is a public module (lib.rs:89). Returns `Parsed<JpQuery>` =
//! `Result<JpQuery, JsonPathError>` (parser.rs:33). Parsing is recursive both in
//! the underlying pest PEG grammar and in the AST construction.
//!
//! Shapes (ADAPTED — flagged):
//!   nested-filter (depth) — `$` + (`[?@`)×n + (`]`)×n, i.e. `$[?@[?@[?@…]]]`.
//!       A filter selector `[?<logical>]` whose test is the relative query `@`,
//!       which itself carries another bracketed filter segment, nested n deep.
//!       Grammar: bracketed_selection → filter_selector `?` logical_expr →
//!       test_expr → rel_query `@` → segments → bracketed_selection (recurse).
//!       Each level opens one `[`, which is exactly what drives parser recursion.
//!   wide-union (width) — `$['a','a',…,'a']` with n name selectors in ONE
//!       bracket (comma-separated union). Flat: a single bracketed_selection
//!       with a long `(S ~ "," ~ S ~ selector)*` repetition; benign-intended.
//!
//! NOTE: parse_json_path calls `check_nesting_depth` first, with
//! `MAX_NESTING_DEPTH = 128` (parser.rs:42), which counts open `(`/`[`. So the
//! nested-filter depth shape domain-errors (`MaxNestingDepthExceeded`) once
//! depth exceeds 128 — i.e. nesting is bounded by construction here; the flat
//! wide-union shape is unaffected by that guard.

use harness_rt::{run, Case, Load};
use jsonpath_rust::parser::parse_json_path;

/// Depth (ADAPTED): `$[?@[?@[?@…]]]` — n nested bracketed filter segments.
fn nested_filter(n: u64) -> Vec<u8> {
    let n = n.max(1) as usize;
    let mut s = String::with_capacity(3 * n + 1 + n);
    s.push('$');
    for _ in 0..n {
        s.push_str("[?@");
    }
    for _ in 0..n {
        s.push(']');
    }
    s.into_bytes()
}

/// Width (ADAPTED): `$['a','a',…,'a']` — one bracket with n union name selectors.
fn wide_union(n: u64) -> Vec<u8> {
    let n = n.max(1) as usize;
    let mut s = String::with_capacity(4 * n + 2);
    s.push_str("$[");
    for i in 0..n {
        if i > 0 {
            s.push(',');
        }
        s.push_str("'a'");
    }
    s.push(']');
    s.into_bytes()
}

/// Parse the JSONPath query string only; drop the resulting `JpQuery`.
fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    match parse_json_path(text) {
        Ok(_query) => Load::Parsed,
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "nested-filter", gen: nested_filter, load },
        Case { name: "wide-union", gen: wide_union, load },
    ]);
}
