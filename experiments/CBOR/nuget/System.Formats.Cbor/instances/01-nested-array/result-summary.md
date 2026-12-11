# 01 — nested-array

> **Status: input GENERATED (see input/); run GUARDED — no DoS.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**No — guarded.** The nested CBOR array is rejected at depth 65 with a caught
`System.Formats.Cbor.CborContentException: The depth of the CBOR data exceeded the maximum allowed
depth of 64`. The reader enforces a maximum nesting depth of 64, so neither a `StackOverflowException`
nor a hang occurs; levels 1–64 consume cleanly.

## 2. The TTT instance
- **Provenance:** `ported` from `experiments/CBOR/mvn/jackson-cbor/instances/01-nested-array`.
  System.Formats.Cbor is a streaming pull-reader (`CborReader`) with no composite DOM; the .NET
  analysis (`results/ttt-analysis.txt`) found **0 composites and 0 triggered traversals**, so the PoV
  could not be built from the findings and was ported instead.
- **Driver:** `CborReader.SkipValue`, which validates and walks the whole item tree, descending once
  per nested array.
- **Trigger / guard:** System.Formats.Cbor 11.0.0 enforces a maximum nesting depth (64).

## 3. The generated input `g(n)`
Binary — committed under `input/` (`.cbor`), built by pure byte construction (no library needed): a
CBOR array-of-one header (0x81) nested `n` deep around a 0 integer (0x00).

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume,
one line per level. Levels 1–64 consume cleanly; level 65 onward throws the guard exception.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins System.Formats.Cbor 11.0.0 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested array; consume via CborReader.SkipValue
input/
  nested-array-{1..10}.cbor
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
