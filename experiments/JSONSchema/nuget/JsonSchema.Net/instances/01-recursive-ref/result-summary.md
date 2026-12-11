# 01 — recursive-ref

> **Status: input GENERATED (see input/); run is a CRASH — StackOverflow (with a caveat).** Run the
> PoV with `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**Yes in the evaluator, but the default JSON parse cap shields it.** JsonSchema.Net evaluates
`System.Text.Json` values. With default settings, `JsonDocument.Parse` rejects the deeply nested
instance at depth 64 (`JsonReaderException`) before the evaluator sees it — so a caller on defaults is
protected. This PoV lifts that cap (`JsonDocumentOptions.MaxDepth = int.MaxValue`) to reach the
evaluator; the evaluator is then **unguarded** and overflows the stack (`Stack overflow.`, exit 134)
at about level 210.

## 2. The TTT instance
- **Topology:** self-referential schema-node composite (`$ref` back to `#/$defs/node`).
- **Traversal (triggered):** the evaluation traversal reachable from `JsonSchema.Evaluate` that
  descends once per nested instance level (one of 61 triggered traversals).
- **Guard vs crash:** guarded at the JSON-reader layer (depth 64); unguarded in the evaluator once
  that layer is bypassed.
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Text — committed under `input/` (`.json`): an instance `{"next":{"next":…{}…}}` nested `n` deep,
validated against the fixed recursive schema `{"$ref":"#/$defs/node","$defs":{"node":{…"next":{"$ref":
"#/$defs/node"}}}}`.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. With the parse cap raised, levels up to ~209 consume; the next overflows the stack.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins JsonSchema.Net 9.7.1 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested instance; schema.Evaluate with parse depth raised
input/
  recursive-ref-{1..10}.json
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
