//! Sweep driver for the `fasteval` crate (EL): depth + width shapes.
//!
//! Canonical EL menu (shape generators reused verbatim from the evalexpr exemplar;
//! the payload bytes for an expression language are format-level, not crate-level):
//!   nested-arithmetic (depth)  — `(((1)))`, nested parentheses the recursive parser descends.
//!   flat-arithmetic   (width)  — `a+a+...+a`, flat left-associative sum; benign-intended.
//!
//! `load` is PARSE ONLY (no eval): `fasteval::Parser::new().parse(expr, &mut Slab::new().ps)`.
//! See `rust/crates/fasteval-0.2.4/src/parser.rs:280` (`Parser::parse`).
//!
//! NOTE: `Parser::new()` installs the crate's default safety limits
//! (`DEFAULT_EXPR_LEN_LIMIT = 4096`, `DEFAULT_EXPR_DEPTH_LIMIT = 32`;
//! parser.rs:255-256). So nested-arithmetic domain-errors (TooDeep) once depth
//! exceeds 32, and flat-arithmetic domain-errors (TooLong) once the string
//! exceeds 4096 bytes. i.e. this parser is bounded by construction under its
//! defaults; the sweep records that rather than an overflow.

use fasteval::{Parser, Slab};
use harness_rt::{run, Case, Load};

/// Depth: `(((1)))` with n nested parentheses.
fn nested_arithmetic(n: u64) -> Vec<u8> {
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

/// Width: `a+a+...+a` with n+1 operands (n '+' operators). Flat, not nested.
fn flat_arithmetic(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(2 * n + 1);
    s.push('a');
    for _ in 0..n {
        s.push_str("+a");
    }
    s.into_bytes()
}

/// Parse only (no eval): build the parse tree into a fresh slab and drop it.
fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    let mut slab = Slab::new();
    match Parser::new().parse(text, &mut slab.ps) {
        Ok(_expr_i) => Load::Parsed,
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "nested-arithmetic", gen: nested_arithmetic, load },
        Case { name: "flat-arithmetic", gen: flat_arithmetic, load },
    ]);
}
