//! Sweep driver for the `minijinja` crate — canonical shape menu.
//!
//! Shapes:
//!   nested-interpolation nested parens `{{ ((((x)))) }}` (depth) — the REF depth
//!                     shape from drivers/minijinja (expression-parser recursion).
//!   wide-interpolation flat `{{ a }}{{ a }}…` with n sibling interpolations
//!                     (width, benign-intended): valid, accepted, no recursion.
//!   recursive-macro   inline self-recursive macro `{% macro f() %}{{ f() }}
//!                     {% endmacro %}{{ f() }}` (aliasing): minijinja supports
//!                     macros that can call themselves/each other.
//!
//! `load` reused verbatim from drivers/minijinja (Environment::template_from_str).

use harness_rt::{run, Case, Load};

fn parens(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::from("{{ ");
    for _ in 0..n {
        s.push('(');
    }
    s.push('x');
    for _ in 0..n {
        s.push(')');
    }
    s.push_str(" }}");
    s.into_bytes()
}

fn wide(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(n * 8);
    for _ in 0..n {
        s.push_str("{{ a }}");
    }
    s.into_bytes()
}

/// Self-recursive macro. n is irrelevant to the aliasing structure.
fn recursive_macro(_n: u64) -> Vec<u8> {
    b"{% macro f() %}{{ f() }}{% endmacro %}{{ f() }}".to_vec()
}

fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    let env = minijinja::Environment::new();
    match env.template_from_str(text) {
        Ok(_tmpl) => Load::Parsed,
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "nested-interpolation", gen: parens, load },
        Case { name: "wide-interpolation", gen: wide, load },
        Case { name: "recursive-macro", gen: recursive_macro, load },
    ]);
}
