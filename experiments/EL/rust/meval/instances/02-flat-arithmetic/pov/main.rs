//! Sweep driver for the `meval` crate (EL): depth + width shapes.
//!
//! Canonical EL menu (shape generators reused verbatim from the evalexpr exemplar;
//! expression-language payloads are format-level, not crate-level):
//!   nested-arithmetic (depth)  — `(((1)))`, nested parentheses the tokenizer/shunting-yard descend.
//!   flat-arithmetic   (width)  — `a+a+...+a`, flat left-associative sum; benign-intended.
//!
//! `load` is PARSE ONLY (no eval): `text.parse::<meval::Expr>()`, i.e.
//! `meval::Expr::from_str`. See `rust/crates/meval-0.2.0/src/expr.rs:429-438`
//! (`impl FromStr for Expr` — tokenize then to_rpn; no evaluation). `Expr` is
//! re-exported at the crate root via `pub use expr::*` (lib.rs:208).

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

/// Parse only (no eval): build the `Expr` RPN and drop it.
fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    match text.parse::<meval::Expr>() {
        Ok(_expr) => Load::Parsed,
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "nested-arithmetic", gen: nested_arithmetic, load },
        Case { name: "flat-arithmetic", gen: flat_arithmetic, load },
    ]);
}
