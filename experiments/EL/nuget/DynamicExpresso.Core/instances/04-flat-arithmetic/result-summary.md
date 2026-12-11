# 04 — flat-arithmetic

> **Status: input GENERATED (see input/); run is a TIMEOUT — superlinear, no crash.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**Partial — superlinear slowdown, no crash.** A flat `1+1+…+1` chain parses without a
`StackOverflowException` however long it gets: DynamicExpresso parses the additive expression
iteratively (left-fold), so it consumes no extra stack per operand. Confirmed by escalation — depth
~1,588 at a 25s budget, ~2,489 at 60s, still no crash, only the watchdog timeout. But per-level parse
cost rises with length (≈0ms short → ≈29ms at ~1,588 operands / ~3.2 KB), so total work is superlinear.
Contrast `01-nested-parens`, where the recursive-descent parser overflows the stack at ~641: the
crash path for this library is deep nesting, not flat chains.

## 2. The TTT instance
- **Topology:** flat left-associative arithmetic (`1 (+1)*`) — the grammar's additive production, not a
  type composite (the analysis finds 0 composites; grammar recursion).
- **Outcome:** timeout, superlinear; no stack overflow at any length.
- **Provenance:** `ported` from the mvn commons-jexl3 04-flat-arithmetic instance.

## 3. The generated input `g(n)`
Text — committed under `input/` (`.txt`): `1` followed by `+1` repeated `n-1` times.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. Every level parses; per-level time rises with length; the run ends in the watchdog
timeout.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins DynamicExpresso.Core 2.19.6 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) = 1+1+...+1; consume via new Interpreter().Parse
input/
  flat-arithmetic-{1..10}.txt
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
