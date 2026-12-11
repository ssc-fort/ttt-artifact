# 01 — nested-array

> **Status: input GENERATED (see input/); run GUARDED — no DoS.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**No — guarded.** The nested MessagePack array is rejected at depth 501 with a caught
`MessagePack.MessagePackSerializationException`. The deserializer caps nesting depth at 500, so neither
a `StackOverflowException` (which would be uncatchable and abort the process) nor a hang occurs;
levels 1–500 consume cleanly.

## 2. The TTT instance
- **Topology / traversal (triggered):** recursive MessagePack array deserialization reachable from
  `MessagePackSerializer.Deserialize` (one of 14 triggered traversals) — the array formatter re-enters
  the object deserializer once per nested array element.
- **Trigger / guard:** MessagePack 3.1.12 (`MessagePack-CSharp`) enforces a maximum nesting depth
  (500), converting the recursion into a bounded, caught exception.
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Binary — committed under `input/` (`.msgpack`), built by pure byte construction (no library needed): a
fixarray-of-one header (0x91) nested `n` deep around an empty fixarray (0x90).

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume,
one line per level. Levels 1–500 consume cleanly; level 501 onward throws the guard exception.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins MessagePack 3.1.12 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested array; consume via MessagePackSerializer.Deserialize<object>
input/
  nested-array-{1..10}.msgpack
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
