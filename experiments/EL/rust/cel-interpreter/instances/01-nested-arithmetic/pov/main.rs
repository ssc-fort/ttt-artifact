//! Sweep driver for the `cel-interpreter` crate (EL): depth + width shapes.
//!
//! Canonical EL menu:
//!   nested-arithmetic (depth)  — `(((1)))`, parser/evaluator recurse per level.
//!   flat-arithmetic   (width)  — `a+a+...+a`, a flat left-associative sum; benign-intended.
//!
//! NOTE: the original escalation driver's `struct` case (`Foo{a: 1}`) is a `todo!()`
//! panic at execute, NOT a resource-exhaustion shape, so it is deliberately omitted here.
//!
//! `load` is reused verbatim from drivers/cel-interpreter: Program::compile then execute.

use cel_interpreter::{Context, Program};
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
/// Intended benign: a wide expression the parser folds into a left-leaning sum.
fn flat_arithmetic(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(2 * n + 1);
    s.push('a');
    for _ in 0..n {
        s.push_str("+a");
    }
    s.into_bytes()
}

/// Compile then execute; the overflow may surface in either phase. Panics are
/// deliberately NOT caught. (Verbatim from the escalation driver.)
fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    match Program::compile(text) {
        Err(e) => Load::Domain(format!("{e:?}")),
        Ok(prog) => match prog.execute(&Context::default()) {
            Ok(_v) => Load::Parsed,
            Err(e) => Load::Domain(format!("{e:?}")),
        },
    }
}

fn main() {
    run(&[
        Case { name: "nested-arithmetic", gen: nested_arithmetic, load },
        Case { name: "flat-arithmetic", gen: flat_arithmetic, load },
    ]);
}
