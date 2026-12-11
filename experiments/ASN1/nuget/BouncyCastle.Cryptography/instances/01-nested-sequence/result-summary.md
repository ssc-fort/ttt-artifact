# 01 — nested-sequence

> **Status: input GENERATED (see input/); run GUARDED — no DoS.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**No — guarded.** The nested DER SEQUENCE is rejected at depth 65 with a caught
`Org.BouncyCastle.Asn1.Asn1Exception: maximum nested construction level reached`. The parser caps
nested construction depth, so neither a `StackOverflowException` nor a hang occurs; the escalating
loop keeps consuming deeper inputs cleanly (the cap fires before the stack runs out).

## 2. The TTT instance
- **Topology:** `Composite[cont=Asn1Sequence, comp=Asn1Encodable, field=elements, kind=ARRAY]`,
  self-referential via `Asn1Encodable`.
- **Traversal (triggered):** `Asn1InputStream.ReadObject -> ReadVector -> BuildObject`, recursing over
  the nested elements, reachable from entry `Asn1Object.FromByteArray`.
- **Trigger / guard:** BouncyCastle.Cryptography 2.7.0 (`Org.BouncyCastle.Asn1`) enforces a maximum
  nested-construction depth, which converts the recursion into a bounded, caught exception.
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Binary — committed under `input/` (`.der`), built by pure byte construction (no library needed): a
SEQUENCE (0x30) nested `n` deep around a NULL (0x05 0x00).

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume,
one line per level. Levels 1–64 consume cleanly; level 65 onward throws the guard exception.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins BouncyCastle.Cryptography 2.7.0 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested SEQUENCE; consume via Asn1Object.FromByteArray
input/
  nested-sequence-{1..10}.der
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
