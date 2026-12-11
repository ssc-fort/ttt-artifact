//! Sweep driver for the `sxd-xpath` crate (XPath): depth + width shapes.
//!
//! Canonical XSLT/XPath menu:
//!   nested-parens   (depth)  — `(((1)))`, precedence ladder recurses per level.
//!   flat-arithmetic (width)  — `1+1+1+...+1`, flat left-associative sum; benign-intended.
//!
//! `load` is reused verbatim from drivers/sxd-xpath: sxd_xpath::Factory::build (parse only).

use harness_rt::{run, Case, Load};
use sxd_xpath::Factory;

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

/// Width: `1+1+1+...+1` with n+1 operands (n '+' operators). Flat, not nested.
fn flat_arithmetic(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(2 * n + 1);
    s.push('1');
    for _ in 0..n {
        s.push_str("+1");
    }
    s.into_bytes()
}

/// Parse the XPath expression (dropped here, inside the timed region). Verbatim.
fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    let factory = Factory::new();
    match factory.build(text) {
        Ok(_xpath) => Load::Parsed,
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "nested-parens", gen: nested_parens, load },
        Case { name: "flat-arithmetic", gen: flat_arithmetic, load },
    ]);
}
