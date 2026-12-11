//! Sweep driver for the `pulldown-cmark` crate (Markdown): depth + width shapes.
//!
//! Canonical Markdown shape menu (reused verbatim from drivers/markdown):
//!   nested-blockquote (depth): `> > > … x` — nested block quotes.
//!   wide-paragraphs   (width): n blank-line-separated paragraphs (flat, benign).
//!
//! Parse entry: `pulldown_cmark::Parser::new(text)` (pulldown-cmark-0.13.6/src/parse.rs:262,
//! re-exported at src/lib.rs:99). `Parser` is an `Iterator` of events
//! (parse.rs:2416); `.count()` drives it to completion, so the full document is
//! parsed inside the timed region. Parsing is infallible (no error event), so this
//! driver always reports `Load::Parsed`; a stack overflow would abort instead.

use harness_rt::{run, Case, Load};
use pulldown_cmark::Parser;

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

/// Build the parser and consume every event, then report Parsed.
fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    let n = Parser::new(text).count();
    // keep the work observable so it is not optimized away
    let _ = n;
    Load::Parsed
}

fn main() {
    run(&[
        Case { name: "nested-blockquote", gen: nested_blockquote, load },
        Case { name: "wide-paragraphs",   gen: wide_paragraphs,   load },
    ]);
}
