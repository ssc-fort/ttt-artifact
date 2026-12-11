//! Sweep driver for the `graphql-parser` crate (GraphQL): depth + width shapes.
//!
//! Canonical GraphQL menu (shape generators reused verbatim from the
//! async-graphql-parser exemplar; GraphQL payloads are format-level, not
//! crate-level). `parse_query` is a pure syntax parser (no schema), so the
//! syntax-only leaf-field width shape is valid:
//!   nested-query (depth)  — `{ a { a { … } } }`, nested selection sets.
//!   wide-fields  (width)  — `{ f0 f1 … }`, one selection set of n leaf fields; benign-intended.
//!
//! `load`: `graphql_parser::parse_query::<String>(text)` (syntax only, no schema
//! validation). See `rust/crates/graphql-parser-0.4.1/src/query/grammar.rs:268`
//! (`pub fn parse_query`); re-exported at the crate root
//! (`src/lib.rs:106 pub use crate::query::parse_query`). The `String` type
//! parameter selects owned-string AST text (the `Text` trait impl).

use graphql_parser::parse_query;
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
/// Syntax-only, so flat scalar-style fields are valid; flat, not deep.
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

/// Syntax parse only; drop the parsed document.
fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    match parse_query::<String>(text) {
        Ok(_doc) => Load::Parsed,
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "nested-query", gen: nested_query, load },
        Case { name: "wide-fields", gen: wide_fields, load },
    ]);
}
