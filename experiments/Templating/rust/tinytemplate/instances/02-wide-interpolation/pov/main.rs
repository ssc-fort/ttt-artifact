//! Sweep driver for the `tinytemplate` crate — canonical shape menu.
//!
//! Shapes:
//!   nested-if         `{{ if x }}…{{ endif }}` nesting (depth), rendered with
//!                     x=true — the REF `nested` shape from drivers/tinytemplate
//!                     (compiles to a flat instruction list; benign contrast).
//!   wide-interpolation flat `{{ x }}{{ x }}…` with n sibling interpolations
//!                     (width, benign-intended), rendered with x=true: valid,
//!                     accepted, no recursion.
//!   recursive-macro   self-referential `{{ call t with a }}` descending a data
//!                     tree nested n deep (aliasing) — the REF `deepdata` shape;
//!                     `call` re-enters render once per level with no cycle guard.
//!
//! `load` fns reused verbatim from drivers/tinytemplate (load_nested renders with
//! x=true; load_deepdata builds the self-calling template + nested Value).

use harness_rt::{run, Case, Load};
use std::collections::HashMap;

fn nested_if(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::new();
    for _ in 0..n {
        s.push_str("{{ if x }}");
    }
    s.push('z');
    for _ in 0..n {
        s.push_str("{{ endif }}");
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

/// Carry the nesting depth n in the payload; the template itself is fixed.
fn depth(n: u64) -> Vec<u8> {
    n.to_string().into_bytes()
}

fn load_deepdata(bytes: &[u8]) -> Load {
    let n: usize = std::str::from_utf8(bytes)
        .ok()
        .and_then(|s| s.trim().parse().ok())
        .unwrap_or(0);
    // Build {"a": {"a": … {"a": 0}}} nested n deep, iteratively (no recursion here).
    let mut v = serde_json::Value::from(0i64);
    for _ in 0..n {
        let mut m = serde_json::Map::with_capacity(1);
        m.insert("a".to_string(), v);
        v = serde_json::Value::Object(m);
    }
    let mut tt = tinytemplate::TinyTemplate::new();
    if let Err(e) = tt.add_template("t", "{{ call t with a }}") {
        return Load::Domain(format!("{e:?}"));
    }
    // render recurses once per data level; the leaf (0) finally fails the `a` lookup.
    match tt.render("t", &v) {
        Ok(_s) => Load::Parsed,
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn load_nested(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    let mut tt = tinytemplate::TinyTemplate::new();
    if let Err(e) = tt.add_template("t", text) {
        return Load::Domain(format!("{e:?}"));
    }
    let mut ctx: HashMap<String, bool> = HashMap::new();
    ctx.insert("x".to_string(), true);
    match tt.render("t", &ctx) {
        Ok(_s) => Load::Parsed,
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "nested-if", gen: nested_if, load: load_nested },
        Case { name: "wide-interpolation", gen: wide, load: load_nested },
        Case { name: "recursive-macro", gen: depth, load: load_deepdata },
    ]);
}
