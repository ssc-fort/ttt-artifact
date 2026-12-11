# 01 — nested-flow-sequence

> **Status: input GENERATED (see input/); run GUARDED — no DoS.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**No — guarded.** The nested YAML flow sequence is rejected at depth 131 with a caught
`YamlDotNet.Core.MaximumRecursionLevelReachedException`. The deserializer caps recursion, so neither a
`StackOverflowException` nor a hang occurs; levels 1–130 consume cleanly.

## 2. The TTT instance
- **Traversal (triggered):** `NodeValueDeserializer.DeserializeValue ->
  CollectionNodeDeserializer.DeserializeHelper`, reachable from `Deserializer.Deserialize`.
- **Trigger / guard:** YamlDotNet 18.1.0 enforces a maximum recursion level (131).
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Text — committed under `input/` (`.yaml`): `[` × n + `]` × n, a flow sequence nested `n` deep.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. Levels 1–130 consume cleanly; level 131 onward throws the guard exception.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins YamlDotNet 18.1.0 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested flow sequence; consume via Deserialize<object>
input/
  nested-flow-sequence-{1..10}.yaml
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
