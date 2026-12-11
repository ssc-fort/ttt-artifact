//! Sweep driver for the `markdown` crate (Markdown): depth + width shapes.
//!
//! nested-blockquote (depth): `> > > … x` parses iteratively, but the returned
//!   mdast tree's compiler-generated Drop recurses — the overflow is in the free.
//! wide-paragraphs (width): n blank-line-separated paragraphs. Flat; parses and
//!   drops without deep recursion — intended benign.
//!
//! The `drop` load (parse then let the tree's destructor run) is reused verbatim
//! from the escalation driver; the entry point is `markdown::to_mdast`.

use harness_rt::{run, Case, Load};
use markdown::{to_mdast, ParseOptions};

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

/// Parse (succeeds), announce, then let harness_rt drop the tree.
fn drop_case(bytes: &[u8]) -> Load {
    let text = std::str::from_utf8(bytes).unwrap();
    match to_mdast(text, &ParseOptions::default()) {
        Ok(tree) => {
            // parse finished; whatever happens next is in the drop of `tree`
            eprintln!("PARSED depth-ok, now dropping");
            drop(tree); // explicit, so the overflow point is unambiguous
            Load::Parsed
        }
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "nested-blockquote", gen: nested_blockquote, load: drop_case },
        Case { name: "wide-paragraphs",   gen: wide_paragraphs,   load: drop_case },
    ]);
}
