//! Sweep driver for the `apollo-parser` crate (GraphQL): depth + width shapes.
//!
//! Canonical GraphQL menu (shape generators reused verbatim from the
//! async-graphql-parser exemplar; GraphQL payloads are format-level, not
//! crate-level). apollo-parser is a pure syntax parser (no schema), so the
//! syntax-only leaf-field width shape is valid:
//!   nested-query (depth)  — `{ a { a { … } } }`, nested selection sets.
//!   wide-fields  (width)  — `{ f0 f1 … }`, one selection set of n leaf fields; benign-intended.
//!
//! `load`: `apollo_parser::Parser::new(text).parse()` then inspect `.errors()`
//! (syntax parse, no schema validation). See
//! `rust/crates/apollo-parser-0.8.7/src/parser/mod.rs:123` (`Parser::new`),
//! `:153` (`parse`) and `src/parser/syntax_tree.rs:75` (`SyntaxTree::errors`).
//!
//! NOTE: `Parser::new` installs `DEFAULT_RECURSION_LIMIT = 500`
//! (parser/mod.rs:117). Past that depth the parser stops recursing and records
//! a limit error in `.errors()` rather than overflowing, so nested-query
//! domain-errors beyond depth 500 — i.e. depth is bounded by construction here.

use apollo_parser::Parser;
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

/// Syntax parse only; Ok when the parser accumulated no errors, else the first error.
fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    let tree = Parser::new(text).parse();
    match tree.errors().next() {
        None => Load::Parsed,
        Some(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "nested-query", gen: nested_query, load },
        Case { name: "wide-fields", gen: wide_fields, load },
    ]);
}
