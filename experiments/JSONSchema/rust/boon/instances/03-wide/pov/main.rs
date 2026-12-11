//! Sweep driver for the `boon` crate (JSON Schema): canonical shape menu.
//!
//! Shapes (canonical JSON Schema menu):
//!   recursive-ref  compile+validate the self-referencing schema `{"$ref":"#"}`
//!                  against a trivial instance `1`.                     (aliasing)
//!   deep-nested    validate a deep instance `[[[[...]]]]` (n levels,
//!                  built as a serde_json::Value in code so NOT capped by
//!                  serde_json's 128 text-parse limit) against
//!                  `{"items":{"$ref":"#"}}`.                           (depth)
//!   wide           compile+validate against an object schema with n
//!                  properties (built in code), validate against `{}`.  (width, benign)
//!
//! Entry points reused verbatim from drivers/boon:
//! boon::Compiler::compile / boon::Schemas::validate (via the `compile` helper).
//!
//! Oversized Values are built in code iteratively so construction never
//! recurses; the library does the recursing.

use boon::{Compiler, Schemas};
use harness_rt::{run, Case, Load};
use serde_json::{json, Map, Value};

const LOC: &str = "http://x/schema.json";

/// Payload is just n filler bytes; its length carries the size parameter.
fn mark(n: u64) -> Vec<u8> {
    vec![b'x'; n as usize]
}

/// Build an n-deep array value `[[[ ... [] ... ]]]` iteratively (no recursion).
fn deep_array(depth: usize) -> Value {
    let mut v = Value::Array(Vec::new());
    for _ in 0..depth {
        v = Value::Array(vec![v]);
    }
    v
}

fn compile(compiler: &mut Compiler, schemas: &mut Schemas, schema: Value) -> Result<boon::SchemaIndex, String> {
    compiler
        .add_resource(LOC, schema)
        .map_err(|e| e.to_string())?;
    compiler.compile(LOC, schemas).map_err(|e| e.to_string())
}

/// recursive-ref: self-referencing schema `{"$ref":"#"}`, validate against `1`.
/// The cycle is in the schema, so n is irrelevant.
fn load_recursive_ref(_bytes: &[u8]) -> Load {
    let schema = json!({ "$ref": "#" });
    let mut schemas = Schemas::new();
    let mut compiler = Compiler::new();
    let idx = match compile(&mut compiler, &mut schemas, schema) {
        Ok(i) => i,
        Err(e) => return Load::Domain(e),
    };
    let instance = json!(1);
    match schemas.validate(&instance, idx) {
        Ok(()) => Load::Parsed,
        Err(_) => Load::Parsed,
    }
}

/// deep-nested: deep array against `{"items":{"$ref":"#"}}`.
fn load_deep_nested(bytes: &[u8]) -> Load {
    let n = bytes.len().max(1);
    let schema = json!({ "items": { "$ref": "#" } });
    let mut schemas = Schemas::new();
    let mut compiler = Compiler::new();
    let idx = match compile(&mut compiler, &mut schemas, schema) {
        Ok(i) => i,
        Err(e) => return Load::Domain(e),
    };
    let instance = deep_array(n);
    // validation returns Ok(()) if valid or Err(ValidationError) if invalid;
    // either way the library accepted and walked it. A stack overflow here is
    // the signal we are after.
    match schemas.validate(&instance, idx) {
        Ok(()) => Load::Parsed,
        Err(_) => Load::Parsed,
    }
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

    let mut schemas = Schemas::new();
    let mut compiler = Compiler::new();
    let idx = match compile(&mut compiler, &mut schemas, schema) {
        Ok(i) => i,
        Err(e) => return Load::Domain(e),
    };
    let instance = json!({});
    match schemas.validate(&instance, idx) {
        Ok(()) => Load::Parsed,
        Err(_) => Load::Parsed,
    }
}

fn main() {
    run(&[
        Case { name: "recursive-ref", gen: mark, load: load_recursive_ref },
        Case { name: "deep-nested", gen: mark, load: load_deep_nested },
        Case { name: "wide", gen: mark, load: load_wide },
    ]);
}
