//! Sweep driver for basic-toml (TOML): depth + width shapes.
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
    match basic_toml::from_str::<serde::de::IgnoredAny>(text) {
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
