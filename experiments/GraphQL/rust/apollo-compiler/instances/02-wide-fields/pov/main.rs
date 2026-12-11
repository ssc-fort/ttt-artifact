//! Sweep driver for the `apollo-compiler` crate (GraphQL): depth + width shapes.
//!
//! Canonical GraphQL menu:
//!   nested-query (depth)  — `{ a { a { … } } }`, nested inline selection sets.
//!   wide-fields  (width)  — one selection set with n fields; benign-intended.
//!
//! `load` is reused verbatim from drivers/apollo-compiler: ExecutableDocument::
//! parse_and_validate against the self-referencing schema `type Query { a: Query }`.

use apollo_compiler::validation::Valid;
use apollo_compiler::{ExecutableDocument, Schema};
use harness_rt::{run, Case, Load};

/// Depth: `{ a { a { … a }}}` with n nested selection sets.
fn nested_query(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(5 * n + 16);
    for _ in 0..n {
        s.push_str("{ a ");
    }
    for _ in 0..n {
        s.push('}');
    }
    s.into_bytes()
}

/// Width: one selection set with n fields, each an alias of `a` with a terminal
/// `{ __typename }` subselection (field `a` returns the object type `Query`, so a
/// subselection is required; `__typename` is a scalar meta-field available on any
/// composite type). Flat and valid against `type Query { a: Query }`, not deep.
fn wide_fields(n: u64) -> Vec<u8> {
    let n = n.max(1) as usize;
    let mut s = String::with_capacity(n * 20 + 4);
    s.push_str("{ ");
    for i in 0..n {
        s.push_str(&format!("f{i}: a {{ __typename }} "));
    }
    s.push('}');
    s.into_bytes()
}

fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    // Trivial self-referencing schema wrapped with Valid::assume_valid (the
    // apollo-provided escape hatch) to work around Name-keyed lookups mis-hashing
    // in this build environment; see the escalation driver for details.
    let parsed = match Schema::parse("type Query { a: Query }", "schema.graphql") {
        Ok(s) => s,
        Err(e) => e.partial,
    };
    let schema = Valid::assume_valid(parsed);
    match ExecutableDocument::parse_and_validate(&schema, text, "query.graphql") {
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
