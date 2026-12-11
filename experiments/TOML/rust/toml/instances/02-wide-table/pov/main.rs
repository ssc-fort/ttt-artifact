//! Sweep driver for the `toml` crate (TOML): depth + width shapes.
//!
//! Canonical TOML shape menu (reused verbatim from drivers/basic-toml):
//!   nested-array (depth): `a=[[[…]]]` — n nested arrays.
//!   wide-table   (width): n flat top-level `k{i}={i}` pairs (benign).
//!
//! Parse entry: `toml::from_str::<toml::Value>(text)` (toml-1.2.2/src/de/mod.rs:72,
//! re-exported at src/lib.rs:184; `toml::Value` at src/lib.rs:191). Deserializing
//! into `toml::Value` builds the full document value, so the nested arrays are
//! materialized. `parse` + `serde` are default features, so no extra deps.

use harness_rt::{run, Case, Load};

fn nested_array(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(2 * n + 2);
    s.push_str("a=");
    for _ in 0..n { s.push('['); }
    for _ in 0..n { s.push(']'); }
    s.into_bytes()
}

// width: n flat top-level key=value pairs (benign-intended)
fn wide_table(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(8 * n);
    for i in 0..n { s.push_str(&format!("k{i}={i}\n")); }
    s.into_bytes()
}

fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else { return Load::Domain("not utf-8".into()); };
    match toml::from_str::<toml::Value>(text) {
        Ok(_) => Load::Parsed,
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "nested-array", gen: nested_array, load },
        Case { name: "wide-table",   gen: wide_table,   load },
    ]);
}
