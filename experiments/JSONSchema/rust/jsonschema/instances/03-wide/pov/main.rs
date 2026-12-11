//! Sweep driver for the `jsonschema` crate (JSON Schema): canonical shape menu.
//!
//! Shapes (canonical JSON Schema menu):
//!   recursive-ref  validate `1` against the self-referencing schema
//!                  `{"$ref":"#"}`.                                     (aliasing)
//!   deep-nested    validate a deep instance `[[[[...]]]]` (n levels,
//!                  built as a serde_json::Value in code so NOT capped by
//!                  serde_json's 128 text-parse limit) against
//!                  `{"items":{"$ref":"#"}}`.                           (depth)
//!   wide           validate `{}` against an object schema with n
//!                  properties (built in code).                         (width, benign)
//!
//! Entry point reused verbatim from drivers/jsonschema:
//! jsonschema::validator_for(&schema)?.is_valid(&instance).
//!
//! Oversized Values are built in code iteratively so construction never
//! recurses; the library does the recursing.

use harness_rt::{run, Case, Load};
use serde_json::{json, Map, Value};

fn mark(n: u64) -> Vec<u8> {
    vec![b'x'; n as usize]
}

fn deep_array(depth: usize) -> Value {
    let mut v = Value::Array(Vec::new());
    for _ in 0..depth {
        v = Value::Array(vec![v]);
    }
    v
}

/// recursive-ref: self-referencing schema `{"$ref":"#"}`, validate `1`.
/// The cycle is in the schema, so n is irrelevant.
fn load_recursive_ref(_bytes: &[u8]) -> Load {
    let schema = json!({ "$ref": "#" });
    let validator = match jsonschema::validator_for(&schema) {
        Ok(v) => v,
        Err(e) => return Load::Domain(e.to_string()),
    };
    let instance = json!(1);
    let _ = validator.is_valid(&instance); // overflow here is the signal
    Load::Parsed
}

/// deep-nested: deep array against `{"items":{"$ref":"#"}}`.
fn load_deep_nested(bytes: &[u8]) -> Load {
    let n = bytes.len().max(1);
    let schema = json!({ "items": { "$ref": "#" } });
    let validator = match jsonschema::validator_for(&schema) {
        Ok(v) => v,
        Err(e) => return Load::Domain(e.to_string()),
    };
    let instance = deep_array(n);
    let _ = validator.is_valid(&instance); // overflow here is the signal
    Load::Parsed
}

/// wide: object schema with n properties (built in code), validate against `{}`.
/// Benign-intended: flat and large rather than deep.
fn load_wide(bytes: &[u8]) -> Load {
    let n = bytes.len().max(1);
    let mut props = Map::new();
    for i in 0..n {
        props.insert(format!("p{i}"), json!({ "type": "integer" }));
    }
    let mut root = Map::new();
    root.insert("type".into(), json!("object"));
    root.insert("properties".into(), Value::Object(props));
    let schema = Value::Object(root);

    let validator = match jsonschema::validator_for(&schema) {
        Ok(v) => v,
        Err(e) => return Load::Domain(e.to_string()),
    };
    let instance = json!({});
    let _ = validator.is_valid(&instance);
    Load::Parsed
}

fn main() {
    run(&[
        Case { name: "recursive-ref", gen: mark, load: load_recursive_ref },
        Case { name: "deep-nested", gen: mark, load: load_deep_nested },
        Case { name: "wide", gen: mark, load: load_wide },
    ]);
}
