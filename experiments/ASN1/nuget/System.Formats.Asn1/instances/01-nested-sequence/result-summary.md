# 01 — nested-sequence

> **Status: input GENERATED (see input/); run is a TIMEOUT — no DoS (lazy reader).** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**No.** `System.Formats.Asn1.AsnReader` is a lazy pull-reader: `ReadSequence` returns a sub-reader for
the contents and does not recursively descend the nested structure on its own. Walking the whole tree
explicitly reaches depth ~9,101 at ≈0ms per level with no `StackOverflowException` and no guard
exception; the escalating run ends in the watchdog timeout only because the loop never stops.

## 2. The TTT instance
- **Topology:** nested DER `SEQUENCE` (`0x30`), definite length, n deep around a `NULL` (`05 00`).
- **Traversal:** none library-internal — the analysis found 0 composites / 0 triggered traversals
  (lazy pull-reader; same shape as Go's `encoding/asn1`). The PoV supplies its own `Walk` to drive the
  reader the way a full-tree consumer would.
- **Provenance:** `ported` from the mvn BouncyCastle nested-sequence instance (identical payload).

## 3. The generated input `g(n)`
Binary — committed under `input/` (`.der`): `SEQUENCE` nested `n` deep around a `NULL`.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. Every level consumes in ≈0ms; the run ends in the watchdog timeout.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins System.Formats.Asn1 11.0.0 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested SEQUENCE; consume by walking AsnReader.ReadSequence
input/
  nested-sequence-{1..10}.der
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
