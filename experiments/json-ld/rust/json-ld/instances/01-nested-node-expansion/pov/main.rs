//! Sweep driver for the `json-ld` crate (v0.23.0): canonical shape menu.
//!
//! Shapes (canonical JSON-LD menu):
//!   nested-node-expansion   nested node objects
//!                           `{"http://e/p":{"http://e/p": … 1 … }}`    (depth)
//!   term-definition-chain   an `@context` whose term definitions form a
//!                           chain t0 -> t1 -> … -> t(n-1) -> an IRI, so
//!                           defining t0 recursively defines the whole
//!                           chain during context processing.           (aliasing)
//!
//! Entry point reused verbatim from drivers/json-ld: json_ld::JsonLdProcessor::expand
//! on a JsonLdDocument with the dummy `NoJsonLdLoader`. `expand` is the synchronous
//! wrapper (it polls the Box::pin'd async expansion to completion via `resolve_sync`),
//! so no external executor is needed; the recursive polling/term-definition still grows
//! the call stack with input nesting, which is exactly what we test.

use harness_rt::{run, Case, Load};
use json_ld::json_syntax::{JsonParse, JsonValue};
use json_ld::{JsonLdDocument, JsonLdProcessor, NoJsonLdLoader};

/// depth: nested node objects with an IRI property
/// `{"http://e/p":{"http://e/p": … 1 … }}`.
fn nested_node_expansion(n: u64) -> Vec<u8> {
    let open = "{\"http://e/p\":";
    let n = n as usize;
    let mut s = String::with_capacity(open.len() * n + 1 + n);
    for _ in 0..n {
        s.push_str(open);
    }
    s.push('1');
    for _ in 0..n {
        s.push('}');
    }
    s.into_bytes()
}

/// aliasing: `@context` with a chain of term definitions
/// `{"t0":"t1","t1":"t2", … ,"t{n-1}":"http://e/p"}`. Defining t0 forces the
/// processor to recursively define t1, t2, … before it resolves, so the call
/// stack grows with the chain length rather than with JSON nesting.
fn term_definition_chain(n: u64) -> Vec<u8> {
    let n = n.max(1) as usize;
    let mut s = String::from("{\"@context\":{");
    for i in 0..n {
        if i > 0 {
            s.push(',');
        }
        if i + 1 < n {
            s.push_str(&format!("\"t{i}\":\"t{}\"", i + 1));
        } else {
            s.push_str(&format!("\"t{i}\":\"http://e/p\""));
        }
    }
    s.push_str("},\"t0\":\"x\"}");
    s.into_bytes()
}

fn load(bytes: &[u8]) -> Load {
    let Ok(text) = std::str::from_utf8(bytes) else {
        return Load::Domain("not utf-8".into());
    };
    let value = match JsonValue::parse_str(text) {
        Ok((value, _code_map)) => value,
        Err(e) => return Load::Domain(format!("json parse: {e}")),
    };
    let input = JsonLdDocument::new(None, None, value);
    match input.expand(NoJsonLdLoader) {
        Ok(_expanded) => Load::Parsed, // dropped here, inside the timed region
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "nested-node-expansion", gen: nested_node_expansion, load },
        Case { name: "term-definition-chain", gen: term_definition_chain, load },
    ]);
}
