# 01 — nested-groups

> **Status: input GENERATED (see input/); run GUARDED — no DoS.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**No — guarded at the default limit.** The nested groups are rejected with a caught
`Google.Protobuf.InvalidProtocolBufferException: Protocol message had too many levels of nesting`.
The parser enforces a default recursion limit of 100; the payload starts at 200 groups (level 1), so
it is rejected immediately. No `StackOverflowException`, no hang. See `02-raised-limit` for what
happens once the limit is lifted.

## 2. The TTT instance
- **Topology:** self-referential composite `UnknownFieldSet -> groupList -> UnknownField`.
- **Traversal (triggered):** `UnknownFieldSet.MergeFieldFrom -> ParsingPrimitivesMessages.ReadGroup ->
  UnknownFieldSet.MergeGroupFrom`, reachable from a message's `ParseFrom`.
- **Trigger / guard:** Google.Protobuf 3.36.2 default recursion limit (100).
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Binary — committed under `input/` (`.pb`), built by pure byte construction (no library needed):
`n*200` start-group tags (0x0b, field 1 wire type 3) then `n*200` end-group tags (0x0c).

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. Every level exceeds the default limit and is rejected (`other error`).

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins Google.Protobuf 3.36.2 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested groups; consume via Empty.Parser.ParseFrom
input/
  nested-groups-{1..10}.pb
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
