//! Sweep driver for the `hocon` crate (HOCON): depth + width + aliasing shapes.
//!
//! Canonical HOCON menu:
//!   nested-object     (depth)      — `a={a={a=1}}`, recursive descent per level.
//!   wide-object       (width)      — n flat top-level keys; benign-intended.
//!   substitution-bomb (aliasing)   — `${x}` chain doubling each level (billion-laughs).
//!
//! `load` is reused verbatim from drivers/hocon: HoconLoader::new().load_str(s)?.hocon().

use harness_rt::{run, Case, Load};

/// Depth: `a={a={a= … 1 … }}` with n nested objects.
fn nested_object(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(4 * n + 3);
    s.push_str("a=");
    for _ in 0..n {
        s.push_str("{a=");
    }
    s.push('1');
    for _ in 0..n {
        s.push('}');
    }
    s.into_bytes()
}

/// Width: n flat top-level `k{i}={i}` keys. Valid HOCON, flat, not deep.
fn wide_object(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(8 * n);
    for i in 0..n {
        s.push_str(&format!("k{i}={i}\n"));
    }
    s.into_bytes()
}

/// Aliasing: a0=x, a1=${a0}${a0}, …, aN=${aN-1}${aN-1}. Each resolved substitution
/// is deep-cloned, so the value of aN is 2^N copies of "x": HOCON billion laughs.
fn substitution_bomb(n: u64) -> Vec<u8> {
    let mut s = String::from("a0=x\n");
    for i in 1..n {
        s.push_str(&format!("a{i}=${{a{j}}}${{a{j}}}\n", i = i, j = i - 1));
    }
    s.into_bytes()
}

/// Parse, merge and resolve substitutions. Verbatim from the escalation driver.
fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    match hocon::HoconLoader::new()
        .load_str(text)
        .and_then(|l| l.hocon())
    {
        Ok(_) => Load::Parsed,
        Err(e) => Load::Domain(format!("{:?}", e)),
    }
}

fn main() {
    run(&[
        Case { name: "nested-object", gen: nested_object, load },
        Case { name: "wide-object", gen: wide_object, load },
        Case { name: "substitution-bomb", gen: substitution_bomb, load },
    ]);
}
