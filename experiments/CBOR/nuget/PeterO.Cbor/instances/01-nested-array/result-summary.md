# 01 — nested-array

> **Status: input GENERATED (see input/); run GUARDED — no DoS.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**No — guarded.** The nested CBOR array is rejected at depth 501 with a caught
`PeterO.Cbor.CBORException: Too deeply nested`. The decoder caps nesting depth at 500, so neither a
`StackOverflowException` nor a hang occurs; levels 1–500 consume cleanly.

## 2. The TTT instance
- **Topology:** `CBORObject` array composite — a self-referential item list.
- **Traversal (triggered):** `CBORObject.DecodeFromBytes -> Read`, recursing over the nested array
  items, reachable from entry `CBORObject.DecodeFromBytes`.
- **Trigger / guard:** PeterO.Cbor 4.5.5 (`PeterO.Cbor`) enforces a maximum nesting depth (500),
  which converts the recursion into a bounded, caught exception.
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Binary — committed under `input/` (`.cbor`), built by pure byte construction (no library needed): a
CBOR array-of-one header (0x81) nested `n` deep around a 0 integer (0x00).

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume,
one line per level. Levels 1–500 consume cleanly; level 501 onward throws the guard exception.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins PeterO.Cbor 4.5.5 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested array; consume via CBORObject.DecodeFromBytes
input/
  nested-array-{1..10}.cbor
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
