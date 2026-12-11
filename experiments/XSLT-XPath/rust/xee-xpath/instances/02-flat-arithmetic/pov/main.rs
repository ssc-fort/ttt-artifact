//! Sweep driver for the `xee-xpath` crate (XPath compiler): depth + width shapes.
//!
//! Canonical XSLT/XPath menu (payloads identical to the sxd-xpath exemplar):
//!   nested-parens   (depth)  — `(((1)))`, precedence ladder recurses per level.
//!   flat-arithmetic (width)  — `1+1+1+…+1`, flat left-associative sum (benign).
//!
//! `load` compiles the XPath expression (no execution, no document needed).
//! Compilation happens when a Query is constructed: `Queries::sequence(s)` calls
//! `xee_xpath_compiler::parse(static_context, s)`. Found in
//! xee-xpath-0.1.5/src/queries.rs (Queries `#[derive(Default)]` @17,
//! sequence @195 -> sequence_with_context @201 -> parse). `Queries::default()`
//! supplies a default static context builder, so no explicit context/documents
//! setup is required for a pure compile.

use harness_rt::{run, Case, Load};
use xee_xpath::Queries;

/// Depth: `(((1)))` with n nested parentheses.
fn nested_parens(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(2 * n + 1);
    for _ in 0..n {
        s.push('(');
    }
    s.push('1');
    for _ in 0..n {
        s.push(')');
    }
    s.into_bytes()
}

/// Width: `1+1+1+…+1` with n+1 operands (n '+' operators). Flat, not nested.
fn flat_arithmetic(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(2 * n + 1);
    s.push('1');
    for _ in 0..n {
        s.push_str("+1");
    }
    s.into_bytes()
}

fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    let queries = Queries::default();
    match queries.sequence(text) {
        Ok(_query) => Load::Parsed, // compiled program dropped here, inside the timed region
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "nested-parens", gen: nested_parens, load },
        Case { name: "flat-arithmetic", gen: flat_arithmetic, load },
    ]);
}
