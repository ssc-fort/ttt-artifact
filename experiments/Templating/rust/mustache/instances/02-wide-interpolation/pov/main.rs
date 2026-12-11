//! Sweep driver for the `mustache` crate — canonical shape menu.
//!
//! Shapes:
//!   nested-if         nested sections `{{#a}}…{{/a}}` (depth) — the REF depth
//!                     shape from drivers/mustache (parser O(n^2) source copy).
//!   wide-interpolation flat `{{a}}{{a}}…` with n sibling interpolations (width,
//!                     benign-intended): valid, accepted, no deep recursion.
//!   recursive-macro   OMITTED — mustache partials (`{{> name}}`) resolve from a
//!                     filesystem template loader; `compile_str` (the existing
//!                     load) has no partial registry, so self/mutual partial
//!                     references cannot be expressed through it. NOTE.
//!
//! `load` reused verbatim from drivers/mustache (mustache::compile_str).

use harness_rt::{run, Case, Load};

fn sections(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::new();
    for _ in 0..n {
        s.push_str("{{#a}}");
    }
    s.push('x');
    for _ in 0..n {
        s.push_str("{{/a}}");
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

fn load_compile(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    match mustache::compile_str(text) {
        Ok(_t) => Load::Parsed,
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "nested-if", gen: sections, load: load_compile },
        Case { name: "wide-interpolation", gen: wide, load: load_compile },
    ]);
}
