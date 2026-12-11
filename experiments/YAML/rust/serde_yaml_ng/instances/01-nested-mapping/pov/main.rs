//! Sweep driver for the `serde_yaml_ng` crate (YAML): canonical shape menu.
//!
//! Shapes (canonical YAML menu; payloads verbatim from the saphyr exemplar):
//!   nested-mapping  nested flow mappings `{a: {a: … x … }}`   (depth)
//!   wide-mapping    n flat top-level keys `k0: 0` …           (width, benign)
//!   alias-bomb      anchor/alias doubling (billion laughs)    (aliasing)
//!
//! `load` is the public deserialize entry, deserializing into `IgnoredAny` so
//! the whole document is parsed/driven without materializing a typed value:
//!   serde_yaml_ng::from_str::<serde::de::IgnoredAny>(text)
//! `from_str` is re-exported at serde_yaml_ng-0.10.0/src/lib.rs @165 (defined in
//! src/de.rs @1808).

use harness_rt::{run, Case, Load};
use serde::de::IgnoredAny;

/// depth: nested flow mappings `{a: {a: … x … }}`.
fn nested_mapping(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(4 * n + 1);
    for _ in 0..n {
        s.push_str("{a: ");
    }
    s.push('x');
    for _ in 0..n {
        s.push('}');
    }
    s.into_bytes()
}

/// width: n flat top-level key/value pairs (benign-intended).
fn wide_mapping(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(8 * n);
    for i in 0..n {
        s.push_str(&format!("k{i}: {i}\n"));
    }
    s.into_bytes()
}

/// Billion laughs: each anchor references the previous one twice, so the
/// structure doubles per line while the document grows by one line.
fn alias_bomb(n: u64) -> Vec<u8> {
    let mut s = String::from("a0: &a0 [\"x\",\"x\"]\n");
    for i in 1..n {
        s.push_str(&format!("a{i}: &a{i} [*a{}, *a{}]\n", i - 1, i - 1));
    }
    s.push_str(&format!("root: *a{}\n", n.saturating_sub(1)));
    s.into_bytes()
}

fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    match serde_yaml_ng::from_str::<IgnoredAny>(text) {
        Ok(_ignored) => Load::Parsed, // dropped here, inside the timed region
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "nested-mapping", gen: nested_mapping, load },
        Case { name: "wide-mapping", gen: wide_mapping, load },
        Case { name: "alias-bomb", gen: alias_bomb, load },
    ]);
}
