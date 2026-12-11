//! Sweep driver for the `valico` crate (JSON Schema): canonical shape menu.
//!
//! Shapes (canonical JSON Schema menu):
//!   recursive-ref  compile the self-referencing schema `{"$ref":"#"}` and
//!                  validate it against `1`.                            (aliasing)
//!   deep-nested    validate a deep instance `[[[[...]]]]` (n levels,
//!                  built as a serde_json::Value in code so NOT capped by
//!                  serde_json's 128 text-parse limit) against
//!                  `{"items":{"$ref":"#"}}`.                           (depth)
//!   wide           validate `{}` against an object schema with n
//!                  properties (built in code).                         (width, benign)
//!
//! Entry point reused verbatim from drivers/valico:
//! Scope::compile_and_return(schema, false)?.validate(&instance).
//!
//! `validate` returns a ValidationState (not a Result); a self-$ref loop
//! overflows the stack inside the call before it ever returns. Oversized
//! Values are built in code iteratively so construction never recurses.

use harness_rt::{run, Case, Load};
use serde_json::{json, Map, Value};
use valico::json_schema;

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
    let mut scope = json_schema::Scope::new();
    let compiled = match scope.compile_and_return(schema, false) {
        Ok(c) => c,
        Err(e) => return Load::Domain(format!("{e:?}")),
    };
    let instance = json!(1);
    let _state = compiled.validate(&instance);
    Load::Parsed
}

/// deep-nested: deep array against `{"items":{"$ref":"#"}}`.
fn load_deep_nested(bytes: &[u8]) -> Load {
    let n = bytes.len().max(1);
    let schema = json!({ "items": { "$ref": "#" } });
    let mut scope = json_schema::Scope::new();
    let compiled = match scope.compile_and_return(schema, false) {
        Ok(c) => c,
        Err(e) => return Load::Domain(format!("{e:?}")),
    };
    let instance = deep_array(n);
    let _state = compiled.validate(&instance);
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

    let mut scope = json_schema::Scope::new();
    let compiled = match scope.compile_and_return(schema, false) {
        Ok(c) => c,
        Err(e) => return Load::Domain(format!("{e:?}")),
    };
    let instance = json!({});
    let _state = compiled.validate(&instance);
    Load::Parsed
}

fn main() {
    run(&[
        Case { name: "recursive-ref", gen: mark, load: load_recursive_ref },
        Case { name: "deep-nested", gen: mark, load: load_deep_nested },
        Case { name: "wide", gen: mark, load: load_wide },
    ]);
}
