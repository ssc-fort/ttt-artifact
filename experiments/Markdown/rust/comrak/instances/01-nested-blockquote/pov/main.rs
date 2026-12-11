//! Sweep driver for the `comrak` crate (Markdown): depth + width shapes.
//!
//! Canonical Markdown shape menu (reused verbatim from drivers/markdown):
//!   nested-blockquote (depth): `> > > … x` — nested block quotes.
//!   wide-paragraphs   (width): n blank-line-separated paragraphs (flat, benign).
//!
//! Parse entry: `comrak::markdown_to_html(md, &comrak::Options::default())`
//! (comrak-1.2.0/src/lib.rs:111). It returns a `String` and is infallible — there
//! is no parse error path — so this driver always reports `Load::Parsed`; a
//! stack overflow during the internal document parse/render would abort instead.

use harness_rt::{run, Case, Load};
use comrak::{markdown_to_html, Options};

/// depth: n nested block quotes `> > > … x` (one line, iterative to parse)
fn nested_blockquote(n: u64) -> Vec<u8> {
    let mut s = String::with_capacity(2 * n as usize + 1);
    for _ in 0..n {
        s.push_str("> ");
    }
    s.push('x');
    s.into_bytes()
}

/// width: n blank-line-separated paragraphs `p0\n\np1\n\n…` (flat, benign)
fn wide_paragraphs(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(8 * n);
    for i in 0..n {
        s.push('p');
        s.push_str(&i.to_string());
        s.push_str("\n\n");
    }
    s.into_bytes()
}

/// Parse + render to HTML (infallible), drop the result, report Parsed.
fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    let html = markdown_to_html(text, &Options::default());
    drop(html);
    Load::Parsed
}

fn main() {
    run(&[
        Case { name: "nested-blockquote", gen: nested_blockquote, load },
        Case { name: "wide-paragraphs",   gen: wide_paragraphs,   load },
    ]);
}
