# 01 — nested-elements

> **Status: input GENERATED (see input/); run CRASHES — stack overflow (real DoS).** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**Yes — unguarded.** NPOI's WordprocessingML body parser recurses once per nesting level with no depth
cap and overflows the stack at ~level 506. The overflow is an uncatchable `StackOverflowException` that
aborts the process (exit 134) — a denial-of-service from a tiny input (~1.3 KB).

## 2. The TTT instance
- **Topology:** self-referential WordprocessingML body composite (NPOI's body container nests sdt
  content).
- **Traversal (triggered):** the parse traversal reachable from reading a `.docx` (`XWPFDocument`) that
  descends once per nested element.
- **Trigger:** no depth guard — recursion continues until the stack is exhausted.
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Binary (ZIP/OOXML) — committed under `input/` (`.docx`): a minimal WordprocessingML package whose body
nests `<w:sdt><w:sdtContent>` `n` deep around a paragraph.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. Every level up to ~505 reads in ≈1ms; level ~506 overflows the stack and the process
aborts (exit 134).

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins NPOI 2.8.1 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested <w:sdt>; consume via new XWPFDocument(stream)
input/
  nested-elements-{1..10}.docx
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
