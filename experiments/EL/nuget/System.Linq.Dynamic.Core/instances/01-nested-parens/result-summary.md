# 01 — nested-parens

> **Status: input GENERATED (see input/); run is a CRASH — StackOverflow.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**Yes — unguarded stack overflow.** A chain of `n` nested parentheses around `1` drives the
recursive-descent expression parser with no depth cap; the runtime prints `Stack overflow.` and aborts
the process (exit 134) at about level 247.

## 2. The TTT instance
- **Payload family:** expression-grammar nested parentheses — `((((…1…))))`.
- **Provenance:** `ported` from `experiments/EL/mvn/commons-jexl3/instances/01-nested-parens`. The .NET
  analysis found **0 composites / 0 triggered traversals**, because the recursion is in the
  recursive-descent grammar rather than over a composite data structure the TTT topology model
  captures — so this is `ported`, not `ttt`.
- **Outcome:** stack overflow (no guard).

## 3. The generated input `g(n)`
Text — committed under `input/` (`.txt`): `(` × n + `1` + `)` × n.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. Each level consumes in ≈0ms; near depth ~247 the recursion overflows the stack and
aborts the process.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins System.Linq.Dynamic.Core 1.8.0 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested parens; consume via DynamicExpressionParser.ParseLambda
input/
  nested-parens-{1..10}.txt
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
