//! Sweep driver for the `async-graphql-parser` crate (GraphQL): depth + width shapes.
//!
//! Canonical GraphQL menu:
//!   nested-query (depth)  — `{ a { a { … } } }`, nested selection sets via parse_query.
//!   wide-fields  (width)  — one selection set with n fields; benign-intended.
//!
//! `load` is reused verbatim from drivers/async-graphql-parser (the `load_query`
//! entry): async_graphql_parser::parse_query (syntax only, no schema validation).

use async_graphql_parser::parse_query;
use harness_rt::{run, Case, Load};

/// Depth: `{ a { a { … }}}` with n nested selection sets.
fn nested_query(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(5 * n + 1);
    for _ in 0..n {
        s.push_str("{ a ");
    }
    for _ in 0..n {
        s.push('}');
    }
    s.into_bytes()
}

/// Width: one selection set `{ f0 f1 … f(n-1) }` with n distinct leaf fields.
/// parse_query only checks syntax, so flat scalar-style fields are valid; flat, not deep.
fn wide_fields(n: u64) -> Vec<u8> {
    let n = n.max(1) as usize;
    let mut s = String::with_capacity(n * 6 + 4);
    s.push_str("{ ");
    for i in 0..n {
        s.push_str(&format!("f{i} "));
    }
    s.push('}');
    s.into_bytes()
}

/// Verbatim from the escalation driver's `load_query`.
fn load_query(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    match parse_query(text) {
        Ok(_doc) => Load::Parsed,
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "nested-query", gen: nested_query, load: load_query },
        Case { name: "wide-fields", gen: wide_fields, load: load_query },
    ]);
}
