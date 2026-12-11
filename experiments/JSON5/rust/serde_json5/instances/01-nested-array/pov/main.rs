//! Sweep driver for the `serde_json5` crate (JSON5, pest-based): depth + width.
//!
//! nested-array (depth): `[[[ … ]]]` — pest `value->array->value`, no set_call_limit,
//!   then visit_seq recurses through every level.
//! wide-array (width): flat array of n elements `[0,1,2, … ]`. Flat; parses without
//!   deep recursion — intended benign.
//!
//! Entry point reused verbatim: serde_json5::from_str into serde_json::Value.

use harness_rt::{run, Case, Load};

/// depth: n nested arrays `[[[ … ]]]`
fn nested_array(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(2 * n);
    for _ in 0..n {
        s.push('[');
    }
    for _ in 0..n {
        s.push(']');
    }
    s.into_bytes()
}

/// width: one flat array of n elements `[0,1,2, … ]` (benign-intended)
fn wide_array(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(8 * n + 2);
    s.push('[');
    for i in 0..n {
        if i > 0 {
            s.push(',');
        }
        s.push_str(&i.to_string());
    }
    s.push(']');
    s.into_bytes()
}

fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    match serde_json5::from_str::<serde_json::Value>(text) {
        Ok(_) => Load::Parsed,
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "nested-array", gen: nested_array, load },
        Case { name: "wide-array",   gen: wide_array,   load },
    ]);
}
