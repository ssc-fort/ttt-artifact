//! Sweep driver for the `markdown-it` crate (Markdown): depth + width shapes.
//!
//! nested-blockquote (depth): `> > > … x` — parse builds a deep tree (stacker-
//!   protected), but HTMLRenderer::render recurses per level with no depth cap.
//! wide-paragraphs (width): n blank-line-separated paragraphs. Flat; parses and
//!   renders without deep recursion — intended benign.
//!
//! Entry point reused verbatim: MarkdownIt::parse(text).render().

use harness_rt::{run, Case, Load};

/// depth: n nested block quotes `> > > … x`
fn nested_blockquote(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(2 * n + 1);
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

fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    let mut md = markdown_it::MarkdownIt::new();
    markdown_it::plugins::cmark::add(&mut md);
    // parse (stacker-protected) then render (unbounded recursion under test).
    let ast = md.parse(text);
    let _html = ast.render();
    Load::Parsed
}

fn main() {
    run(&[
        Case { name: "nested-blockquote", gen: nested_blockquote, load },
        Case { name: "wide-paragraphs",   gen: wide_paragraphs,   load },
    ]);
}
