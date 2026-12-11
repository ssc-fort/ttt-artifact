# 01 — nested-node-expansion

> **Status: input GENERATED (see input/); run is a CRASH — StackOverflow (with a caveat).** Run the
> PoV with `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**Yes in the expander, but the default JSON parse cap shields it.** json-ld.net expands
`Newtonsoft.Json` tokens. With default settings, `JToken` parsing rejects the deeply nested input at
depth 64 (`JsonReaderException`) before the expander sees it — so a caller on defaults is protected.
This PoV lifts that cap (`JsonTextReader.MaxDepth = null`) to reach the expander; the expander is then
**unguarded** and overflows the stack (`Stack overflow.`, exit 134) at about level 280.

## 2. The TTT instance
- **Topology:** JSON-LD node composite over Newtonsoft `JObject`.
- **Traversal (triggered):** the expansion traversal reachable from `JsonLdProcessor.Expand` that
  descends once per nested node (one of 17 triggered traversals).
- **Guard vs crash:** guarded at the JSON-reader layer (depth 64); unguarded in the expander once that
  layer is bypassed.
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Text — committed under `input/` (`.jsonld`): `{"http://ex.org/p": {"http://ex.org/p": … "v" … }}`
nested `n` deep.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. With the parse cap raised, levels up to ~279 consume; the next overflows the stack.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins json-ld.net 1.0.7 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested node; JsonLdProcessor.Expand with parse depth raised
input/
  nested-node-expansion-{1..10}.jsonld
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
