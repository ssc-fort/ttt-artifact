//! Sweep driver for the `upon` crate — canonical shape menu.
//!
//! Shapes:
//!   nested-if         `{% if x %}…{% endif %}` nesting (depth) — the REF depth
//!                     shape from drivers/upon (compile_scope recursion per level).
//!   wide-interpolation flat `{{ x }}{{ x }}…` with n sibling interpolations
//!                     (width, benign-intended): valid, compiles, no recursion.
//!   recursive-macro   OMITTED — upon 0.11 has no partials/includes/macros that
//!                     can reference each other (expressions, filters, if/for
//!                     only), so no self/mutual template reference exists. NOTE.
//!
//! `load` reused verbatim from drivers/upon (Engine::add_template, owned String).

use harness_rt::{run, Case, Load};

fn blocks(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::new();
    for _ in 0..n {
        s.push_str("{% if x %}");
    }
    s.push('z');
    for _ in 0..n {
        s.push_str("{% endif %}");
    }
    s.into_bytes()
}

fn wide(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(n * 8);
    for _ in 0..n {
        s.push_str("{{ x }}");
    }
    s.into_bytes()
}

fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    let mut engine = upon::Engine::new();
    match engine.add_template("t", text.to_owned()) {
        Ok(()) => Load::Parsed,
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "nested-if", gen: blocks, load },
        Case { name: "wide-interpolation", gen: wide, load },
    ]);
}
