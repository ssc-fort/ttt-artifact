//! Sweep driver for the `libxml` crate (libxml2 bindings): XML parse shapes.
//!
//! This is XML document parsing, NOT XPath. The sxd-xpath arithmetic payloads
//! do NOT apply here; the generators below are XML-document shapes:
//!   nested-element  depth: a chain of n nested `<a>…</a>` elements
//!   wide-element    width: one root with n empty `<a/>` child elements (benign)
//!
//! `load` is the public parse entry:
//!   libxml::parser::Parser::default().parse_string(bytes)
//! found in libxml-0.3.24/src/parser.rs (Parser Default @411, parse_string @489
//! -> parse_string_with_options @550). Default parser is XML (non-recover), so
//! malformed input is rejected as a domain error.
//!
//! NOTE: libxml is a thin binding over the C libxml2 library. libxml2 enforces
//! a hard-coded maximum element nesting depth (~256 by default, unless the
//! XML_PARSE_HUGE option is set, which `ParserOptions::default` does not), so
//! the nested-element shape is expected to bottom out as a DOMAIN error
//! ("Excessive depth in document") at a bounded level rather than overflow the
//! stack — a bounded finding, not an exhaustion. Recursion here is in C, not
//! Rust. The wide-element shape is handled iteratively by libxml2.

use harness_rt::{run, Case, Load};

/// depth: a chain of n nested `<a>…</a>` elements (outermost is the root).
fn nested_element(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(7 * n + 1);
    for _ in 0..n {
        s.push_str("<a>");
    }
    s.push('x');
    for _ in 0..n {
        s.push_str("</a>");
    }
    s.into_bytes()
}

/// width: one root `<r>` with n empty `<a/>` children (benign-intended).
fn wide_element(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(4 * n + 7);
    s.push_str("<r>");
    for _ in 0..n {
        s.push_str("<a/>");
    }
    s.push_str("</r>");
    s.into_bytes()
}

fn load(bytes: &[u8]) -> Load {
    let parser = libxml::parser::Parser::default();
    match parser.parse_string(bytes) {
        Ok(_doc) => Load::Parsed, // dropped here, inside the timed region
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "nested-element", gen: nested_element, load },
        Case { name: "wide-element", gen: wide_element, load },
    ]);
}
