//! Sweep driver for the `handlebars` crate — canonical shape menu.
//!
//! Shapes:
//!   nested-if         nested block helpers `{{#if a}}…{{/if}}` (depth) — the REF
//!                     depth shape from drivers/handlebars (pest recursion).
//!   wide-interpolation flat `{{a}}{{a}}…` with n sibling interpolations (width,
//!                     benign-intended): valid, accepted, no deep recursion.
//!   recursive-macro   self-referential partial `{{> t}}` (aliasing): handlebars
//!                     supports partials that can reference each other.
//!
//! `load` reused verbatim from drivers/handlebars (register_template_string).

use harness_rt::{run, Case, Load};

fn block(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::new();
    for _ in 0..n {
        s.push_str("{{#if a}}");
    }
    s.push('x');
    for _ in 0..n {
        s.push_str("{{/if}}");
    }
    s.into_bytes()
}

fn wide(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(n * 5);
    for _ in 0..n {
        s.push_str("{{a}}");
    }
    s.into_bytes()
}

/// Self-referential partial: registering template "t" with body `{{> t}}` makes
/// it a partial that includes itself. n is irrelevant to the aliasing structure.
fn recursive_macro(_n: u64) -> Vec<u8> {
    b"{{> t}}".to_vec()
}

fn load_parse(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    let mut h = handlebars::Handlebars::new();
    match h.register_template_string("t", text) {
        Ok(()) => Load::Parsed,
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "nested-if", gen: block, load: load_parse },
        Case { name: "wide-interpolation", gen: wide, load: load_parse },
        Case { name: "recursive-macro", gen: recursive_macro, load: load_parse },
    ]);
}
