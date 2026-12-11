# 01 — recursive-ref

> **Status: input GENERATED (see input/); run is a CRASH — StackOverflow (with a caveat).** Run the
> PoV with `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**Yes in the validator, but the default JSON parse cap shields it.** NJsonSchema validates
`Newtonsoft.Json` tokens. With default settings, `JToken` parsing rejects the deeply nested instance
at depth 64 (`JsonReaderException`) before the validator sees it — so a caller on defaults is
protected. This PoV lifts that cap (`JsonTextReader.MaxDepth = null`) to reach the validator; the
validator is then **unguarded** and overflows the stack (`Stack overflow.`, exit 134) at about level
1572.

## 2. The TTT instance
- **Topology:** self-referential schema node (`next` property `$ref`s the root `#`).
- **Traversal (triggered):** `JsonSchemaValidator.Validate(JToken, JsonSchema, …)` over the recursive
  node (one of 29 triggered traversals), reachable from `JsonSchema.FromJsonAsync` + `Validate`.
- **Guard vs crash:** guarded at the JSON-reader layer (depth 64); unguarded in the validator once
  that layer is bypassed.
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Text — committed under `input/` (`.json`): an instance `{"next":{"next":…{}…}}` nested `n` deep,
validated against the fixed self-referential schema `{"type":"object","properties":{"next":{"$ref":
"#"}}}`.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. With the parse cap raised, levels up to ~1571 consume; the next overflows the stack.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins NJsonSchema 11.6.2 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested instance; schema.Validate(JToken) with parse depth raised
input/
  recursive-ref-{1..10}.json
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
