# 01 — nested-object

> **Status: input GENERATED (see input/); run is a TIMEOUT — no crash.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**Partial — superlinear slowdown, no crash.** The parser consumes every nesting level cleanly: no
`StackOverflowException`, no guard exception. But per-level parse cost rises with depth (≈0ms when
shallow, ≈290ms at depth ~2518), so total work is superlinear (≈O(n²) over the escalation). Within a
240s budget the run reached depth ~2518 and ended in the watchdog timeout rather than a crash. (The
mvn typesafe-config sibling eventually stack-overflows, but only near depth ~10,000.)

## 2. The TTT instance
- **Topology:** self-referential object composite (`HoconObject -> IHoconElement`,
  `HoconMergedObject -> HoconObject`).
- **Traversal (triggered):** the parse traversal reachable from `HoconParser.Parse` that descends once
  per nested object (one of 44 triggered traversals).
- **Outcome:** timeout (no guard, no crash within budget).
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Text — committed under `input/` (`.conf`): `{a:` × n + `0` + `}` × n, an object nested `n` deep.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. All levels consume cleanly; per-level time rises with depth; the run ends in the
watchdog timeout (`TTT_TIMEOUT`).

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins Hocon 2.0.4 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested object; consume via HoconParser.Parse
input/
  nested-object-{1..10}.conf
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
