# 01 — nested-array

> **Status: input GENERATED (see input/); run is a CRASH — StackOverflow.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**Yes — unguarded stack overflow.** The nested TOML array drives the recursive-descent parser with no
depth cap; the runtime prints `Stack overflow.` and aborts the process (exit 134) at about level 8268.
Unlike Tomlyn, which guards this exact payload at depth 64, Tomlet has no nesting limit.

## 2. The TTT instance
- **Topology:** self-referential composite `TomlArray -> TomlValue` (`ArrayValues` collection).
- **Traversal (triggered):** the parse traversal reachable from `TomlParser.Parse` that recurses once
  per nested array (one of 11 triggered traversals).
- **Outcome:** stack overflow (no guard).
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Text — committed under `input/` (`.toml`): `a = [[[…1…]]]`, an array nested `n` deep.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. Each level consumes in ≈0ms; near depth ~8268 the recursion overflows the stack and
aborts the process.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins Samboy063.Tomlet 6.2.0 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested array; consume via new TomlParser().Parse
input/
  nested-array-{1..10}.toml
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
