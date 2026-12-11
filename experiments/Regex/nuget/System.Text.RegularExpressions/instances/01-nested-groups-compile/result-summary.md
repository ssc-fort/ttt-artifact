# 01 — nested-groups-compile

> **Status: input GENERATED (see input/); run is a TIMEOUT — no DoS (iterative compiler).** Run the
> PoV with `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**No.** Unlike CPython's `re` (whose recursive-descent compiler raises `RecursionError` on deeply
nested groups), .NET 10's `RegexParser` compiles nested groups iteratively. Compiling `(((…a…)))`
reached depth ~15,577 with no `StackOverflowException` and no exception; per-level cost stays low
(≈3ms), and the escalating run ends in the watchdog timeout only because the loop never stops.

## 2. The TTT instance
- **Topology:** nested regex groups (`(` × n … `)` × n) — a self-referential node tree in the compiler.
- **Traversal:** the compiler's group-parsing, internal to `RegexParser`; the analysis reports 0
  composites reachable from the public match entry points.
- **Provenance:** `manual` — hand-crafted from the regex format (language built-in), same payload family
  as the pypi re / mvn re2j / go regexp nested-groups-compile instances.

## 3. The generated input `g(n)`
Text — committed under `input/` (`.re`): `(` × n + `a` + `)` × n.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. Every level compiles; the run ends in the watchdog timeout.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      references the runtime regex (shared framework) + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested groups; consume via new Regex(pattern)
input/
  nested-groups-compile-{1..10}.re
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
