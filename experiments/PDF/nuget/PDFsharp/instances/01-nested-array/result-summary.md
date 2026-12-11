# 01 — nested-array

> **Status: input GENERATED (see input/); run CRASHES — stack overflow (real DoS).** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**Yes — unguarded.** PDFsharp's object parser recurses once per array nesting level with no depth cap
and overflows the stack at ~level 9,447. The overflow is an uncatchable `StackOverflowException` that
aborts the process (exit 134) — a denial-of-service from a small input (~19 KB).

## 2. The TTT instance
- **Topology:** `PdfSharp.Pdf.PdfArray -> PdfItem` (indirect, `_elements` via `ArrayElements`).
- **Traversal (triggered):** the object-parser traversal reachable from `PdfReader.Open` that descends
  once per nested array.
- **Trigger:** no depth guard — recursion continues until the stack is exhausted.
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Binary/text — committed under `input/` (`.pdf`): a valid PDF-1.4 file with xref whose Catalog carries
`/X [[[…0…]]]` nested `n` deep.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. Every level up to ~9,446 parses in ≈0ms; level ~9,447 overflows the stack and the
process aborts (exit 134). The PoV accepts PDFsharp's AGPL license (`PdfSharpLicense.SetAgplLicense`)
before parsing.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins PDFsharp 6.5.0 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested array in Catalog /X; consume via PdfReader.Open
input/
  nested-array-{1..10}.pdf
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
