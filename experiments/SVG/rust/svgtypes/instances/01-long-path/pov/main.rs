//! Sweep driver for the `svgtypes` crate (SVG value micro-syntaxes).
//!
//! DIFFERENT PAYLOAD from the usvg/resvg SVG-document drivers. svgtypes does NOT
//! parse whole SVG documents — it parses the small value grammars that appear
//! inside SVG attributes (path data, transform lists, number lists, colors, …).
//! So the `<svg>…</svg>` document shapes do not apply here.
//!
//! These micro-syntax parsers are flat, single-pass token iterators built from a
//! byte `Stream` (svgtypes-0.16.2/src/stream.rs); they are NOT recursive-descent
//! and the grammars do not nest (a transform list is a flat sequence of functions;
//! path data is a flat sequence of commands). There is therefore NO genuine
//! "depth"/nesting shape for svgtypes — both shapes below are WIDTH-style: long
//! flat sequences that make the parser iterate n times.
//!
//! Parse entries (both implement `From<&str>` + `Iterator<Item = Result<_, Error>>`):
//!   long-path       `svgtypes::PathParser::from(text)`          (src/path.rs:192 / From at :198, Iterator at :207)
//!   long-transform  `svgtypes::TransformListParser::from(text)` (src/transform.rs:97 / From at :103, Iterator at :113)
//! Each parser is driven to completion; on the first `Err` token we report Domain.

use harness_rt::{run, Case, Load};
use svgtypes::{PathParser, TransformListParser};

/// width (path): a MoveTo followed by n LineTo commands: `M0 0 l1 1 l1 1 …`.
/// Each ` l1 1` is one more path segment the PathParser must emit.
fn long_path(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(5 + 6 * n);
    s.push_str("M0 0");
    for _ in 0..n {
        s.push_str(" l1 1");
    }
    s.into_bytes()
}

/// width (transform list): n `translate(1 1)` functions in a flat list.
/// Each one is a separate token the TransformListParser must emit.
fn long_transform(n: u64) -> Vec<u8> {
    let n = n as usize;
    let f = "translate(1 1) ";
    let mut s = String::with_capacity(f.len() * n);
    for _ in 0..n {
        s.push_str(f);
    }
    s.into_bytes()
}

/// Drive the PathParser to completion; Domain on the first malformed segment.
fn load_path(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    for seg in PathParser::from(text) {
        if let Err(e) = seg {
            return Load::Domain(e.to_string());
        }
    }
    Load::Parsed
}

/// Drive the TransformListParser to completion; Domain on the first bad token.
fn load_transform(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    for tok in TransformListParser::from(text) {
        if let Err(e) = tok {
            return Load::Domain(e.to_string());
        }
    }
    Load::Parsed
}

fn main() {
    run(&[
        Case { name: "long-path",      gen: long_path,      load: load_path },
        Case { name: "long-transform", gen: long_transform, load: load_transform },
    ]);
}
