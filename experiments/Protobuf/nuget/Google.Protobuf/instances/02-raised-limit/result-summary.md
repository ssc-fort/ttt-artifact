# 02 — raised-limit

> **Status: input GENERATED (see input/); run is a CRASH — StackOverflow.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**Yes, once the guard is removed.** With the default recursion limit (100) lifted via
`CodedInputStream.CreateWithLimits(stream, int.MaxValue, int.MaxValue)`, the nested-group recursion
descends unbounded and overflows the stack: the runtime prints `Stack overflow.` and aborts the
process (exit 134) at about level 20 (~4000 groups). This is the unguarded form of the same traversal
that `01-nested-groups` shows the default limit protecting.

## 2. The TTT instance
- **Topology:** self-referential composite `UnknownFieldSet -> groupList -> UnknownField`.
- **Traversal (triggered):** `UnknownFieldSet.MergeFieldFrom -> ParsingPrimitivesMessages.ReadGroup ->
  UnknownFieldSet.MergeGroupFrom`, reachable from a message's `ParseFrom`.
- **What changed vs 01:** the recursion limit is raised, so the depth guard no longer fires.
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Binary — committed under `input/` (`.pb`): `n*200` start-group tags (0x0b) then `n*200` end-group
tags (0x0c).

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. Levels up to ~19 consume; the next overflows the stack and aborts the process.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins Google.Protobuf 3.36.2 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested groups; parse via CodedInputStream with limits raised
input/
  nested-groups-{1..10}.pb
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
