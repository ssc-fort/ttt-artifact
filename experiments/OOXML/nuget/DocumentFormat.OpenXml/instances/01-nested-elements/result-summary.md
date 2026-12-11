# 01 — nested-elements

> **Status: input GENERATED (see input/); run is a TIMEOUT — superlinear, no crash.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**Partial — superlinear slowdown, no crash.** The DOM build consumes every nesting level: no
`StackOverflowException`, no guard exception. But per-level cost rises with depth (≈0ms shallow, ≈81ms
at depth ~1,209), so total work is superlinear. Within a 25s budget the run reached depth ~1,209 and
ended in the watchdog timeout rather than a crash.

## 2. The TTT instance
- **Topology:** `OpenXmlCompositeElement -> OpenXmlElement` (collection, `_lastChild`).
- **Traversal (triggered):** the DOM-build traversal reachable from `WordprocessingDocument.Open` that
  descends once per nested element (one of 219 triggered traversals).
- **Outcome:** timeout (no guard, no crash within budget).
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Binary (ZIP/OOXML) — committed under `input/` (`.docx`): a minimal WordprocessingML package whose body
nests `<w:sdt><w:sdtContent>` `n` deep around a paragraph.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. All levels load; per-level time rises with depth; the run ends in the watchdog timeout.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins DocumentFormat.OpenXml 3.5.1 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested <w:sdt>; consume via WordprocessingDocument.Open + DOM load
input/
  nested-elements-{1..10}.docx
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
