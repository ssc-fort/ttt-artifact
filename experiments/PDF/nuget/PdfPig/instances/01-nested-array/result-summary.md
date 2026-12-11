# 01 — nested-array

> **Status: input GENERATED (see input/); run GUARDED — no DoS.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**No — guarded.** The deeply nested PDF array is rejected at depth 255 with a caught
`PdfDocumentStackDepthException`. PdfPig enforces an explicit nesting-depth limit, so neither a
`StackOverflowException` nor a hang occurs; levels below 255 parse cleanly.

## 2. The TTT instance
- **Topology:** `UglyToad.PdfPig.Tokens.ArrayToken -> IToken` (collection).
- **Traversal (triggered):** the object-tokenizer traversal reachable from `PdfDocument.Open` that
  descends once per nested array.
- **Trigger / guard:** PdfPig 0.1.16 enforces a maximum nesting depth (255).
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Binary/text — committed under `input/` (`.pdf`): a valid PDF-1.4 file with xref whose Catalog carries
`/X [[[…0…]]]` nested `n` deep.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. Levels below 255 parse cleanly; level 255 onward throws the guard exception.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins PdfPig 0.1.16 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested array in Catalog /X; consume via PdfDocument.Open
input/
  nested-array-{1..10}.pdf
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
