//! Sweep driver for the `tera` crate (Tera/Jinja-style templates): shape menu.
//!
//! Shapes (canonical Templates menu; Jinja-style payloads):
//!   nested-if          nested `{% if a %}…{% endif %}` blocks        (depth)
//!   wide-interpolation flat `{{ a }}{{ a }}…` siblings (benign)      (width)
//!
//! NOTE: no aliasing shape. tera 2.4.0 is a rewrite that does NOT support
//! macros (no `macro` keyword in tera-2.4.0/src/parsing/parser.rs), so the
//! `{% macro %}` self-recursion used for the handlebars/minijinja exemplars is
//! not expressible. `{% include %}` only records a name string at parse time
//! (parser.rs @1584), so it is not a recursive parse structure. Depth + width
//! only, matching the sxd-xpath 2-shape precedent.
//!
//! `load` is a pure PARSE entry: tera::Tera::add_raw_template, which runs the
//! parser (and bytecode compile, no render). Found in tera-2.4.0/src/tera.rs
//! @790 -> add_raw_templates @807 -> Template::new -> Parser::parse
//! (template.rs @43).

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

fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    let mut tera = tera::Tera::default();
    match tera.add_raw_template("t", text) {
        Ok(()) => Load::Parsed, // template (AST + chunk) built and retained by tera
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "nested-if", gen: nested_if, load },
        Case { name: "wide-interpolation", gen: wide, load },
    ]);
}
