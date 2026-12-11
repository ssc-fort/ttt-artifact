//! Sweep driver for the `liquid` crate (Liquid templates): canonical shape menu.
//!
//! Shapes (canonical Templates menu; Liquid-flavored payloads):
//!   nested-if          nested `{% if a %}…{% endif %}` blocks        (depth)
//!   wide-interpolation flat `{{ a }}{{ a }}…` siblings (benign)      (width)
//!   recursive-include  self-referential `{% include "t" %}`         (aliasing)
//!
//! `load` is the public parse entry:
//!   liquid::ParserBuilder::with_stdlib().build()?.parse(text)
//! found in liquid-0.26.11/src/parser.rs (ParserBuilder::with_stdlib @33,
//! build @152, Parser::parse @241). Parsing builds the template AST only; the
//! include tag records the partial name without loading it at parse time, so
//! the self-reference is expressible as a pure-parse payload.

use harness_rt::{run, Case, Load};

/// depth: nested `{% if a %}…{% endif %}` blocks.
fn nested_if(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::new();
    for _ in 0..n {
        s.push_str("{% if a %}");
    }
    s.push('x');
    for _ in 0..n {
        s.push_str("{% endif %}");
    }
    s.into_bytes()
}

/// width: flat `{{ a }}{{ a }}…` with n sibling interpolations (benign-intended).
fn wide(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(n * 7);
    for _ in 0..n {
        s.push_str("{{ a }}");
    }
    s.into_bytes()
}

/// Self-referential include: template body `{% include "t" %}` names itself.
/// n is irrelevant to the aliasing structure.
fn recursive_include(_n: u64) -> Vec<u8> {
    b"{% include \"t\" %}".to_vec()
}

fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    let parser = match liquid::ParserBuilder::with_stdlib().build() {
        Ok(p) => p,
        Err(e) => return Load::Domain(format!("{e:?}")),
    };
    match parser.parse(text) {
        Ok(_tmpl) => Load::Parsed, // dropped here, inside the timed region
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "nested-if", gen: nested_if, load },
        Case { name: "wide-interpolation", gen: wide, load },
        Case { name: "recursive-include", gen: recursive_include, load },
    ]);
}
