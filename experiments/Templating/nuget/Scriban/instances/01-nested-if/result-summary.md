# 01 — nested-if

> **Status: input GENERATED (see input/); run is a TIMEOUT — no DoS (robust).** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**No.** Scriban parses arbitrarily deep nested `if` blocks with essentially flat per-level cost (≈0ms
even at depth ~37,909 / ~720 KB): no `StackOverflowException`, no guard exception, no slowdown. The
escalating run ends in the watchdog timeout only because the loop never stops — not because any single
input is expensive.

## 2. The TTT instance
- **Topology:** self-referential composite `ScriptIfStatement -> ScriptStatement` (`_then` via
  `ScriptBlockStatement`).
- **Traversal (triggered):** the parse traversal reachable from `Template.Parse` that descends once per
  nested `if` (one of 427 triggered traversals).
- **Outcome:** timeout, but robust — the parser does not consume stack per nesting level at a rate that
  overflows.
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Text — committed under `input/` (`.scriban`): `{{ if a }}` × n + `0` + `{{ end }}` × n.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. Every level parses in ≈0ms; the run ends in the watchdog timeout.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins Scriban 7.6.1 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested if; consume via Template.Parse
input/
  nested-if-{1..10}.scriban
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
