# 01 — nested-if

> **Status: input GENERATED (see input/); run is a TIMEOUT — no crash.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**Partial — superlinear slowdown, no crash.** Compilation consumes every nesting level cleanly: no
`StackOverflowException`, no guard exception. But per-level compile cost rises with depth (≈0ms when
shallow, ≈76ms at depth ~746), so total work is superlinear. Within a 25s budget the run reached depth
~746 and ended in the watchdog timeout rather than a crash.

## 2. The TTT instance
- **Topology:** self-referential block-context composite (`BindingContext -> BindingContext` via
  `BlockHelperOptions`).
- **Traversal (triggered):** the compile traversal reachable from `Handlebars.Compile` that descends
  once per nested `{{#if}}` block (one of 82 triggered traversals).
- **Outcome:** timeout (no guard, no crash within budget).
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Text — committed under `input/` (`.hbs`): `{{#if a}}` × n + `0` + `{{/if}}` × n.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. All levels compile; per-level time rises with depth; the run ends in the watchdog
timeout.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins Handlebars.Net 2.5.0 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested {{#if}}; consume via Handlebars.Compile
input/
  nested-if-{1..10}.hbs
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
