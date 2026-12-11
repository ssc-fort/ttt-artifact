//! Sweep driver for the `resvg` crate (SVG): depth + width shapes.
//!
//! Canonical SVG shape menu (reused verbatim from drivers/usvg):
//!   nested-svg   n nested `<g><g>…</g></g>` groups (depth).
//!   wide-rects   n sibling `<rect/>` elements under the root (width, benign).
//!
//! resvg does not parse SVG itself — it re-exports `usvg` (resvg-0.50.0/src/lib.rs:18
//! `pub use usvg;`) and renders a `usvg::Tree`. The parse entry is therefore
//! `resvg::usvg::Tree::from_str(text, &Options::default())`
//! (usvg-0.50.0/src/parser/mod.rs:160), reached through resvg's own re-export so
//! the probe runs against the usvg bundled with this resvg version.

use harness_rt::{run, Case, Load};
use resvg::usvg;

const HEAD: &str = "<svg xmlns=\"http://www.w3.org/2000/svg\">";
const TAIL: &str = "</svg>";

/// depth: n nested `<g>` groups wrapped in a minimal SVG.
fn nested_svg(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(HEAD.len() + TAIL.len() + 8 * n + 8);
    s.push_str(HEAD);
    for _ in 0..n {
        s.push_str("<g>");
    }
    s.push_str("<rect width=\"1\" height=\"1\"/>");
    for _ in 0..n {
        s.push_str("</g>");
    }
    s.push_str(TAIL);
    s.into_bytes()
}

/// width: n sibling `<rect/>` elements directly under the root (benign-intended).
fn wide_rects(n: u64) -> Vec<u8> {
    let n = n as usize;
    let rect = "<rect width=\"1\" height=\"1\"/>";
    let mut s = String::with_capacity(HEAD.len() + TAIL.len() + rect.len() * n);
    s.push_str(HEAD);
    for _ in 0..n {
        s.push_str(rect);
    }
    s.push_str(TAIL);
    s.into_bytes()
}

fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    match usvg::Tree::from_str(text, &usvg::Options::default()) {
        Ok(_tree) => Load::Parsed, // dropped here, inside the timed region
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "nested-svg", gen: nested_svg, load },
        Case { name: "wide-rects", gen: wide_rects, load },
    ]);
}
