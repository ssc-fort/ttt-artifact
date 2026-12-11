# 01 — nested-submessages

> **Status: input GENERATED (see input/); run GUARDED — no DoS.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**No — guarded.** The nested sub-messages are rejected at depth 512 with a caught
`System.InvalidOperationException: Maximum model depth exceeded (see TypeModel.MaxDepth): 512`. The
deserializer enforces `TypeModel.MaxDepth` (512), so neither a `StackOverflowException` nor a hang
occurs; levels 1–511 consume cleanly.

## 2. The TTT instance
- **Topology:** recursive composite `SubItemSerializer -> MetaType`.
- **Traversal (triggered):** `ProtoReader.Merge -> State.DeserializeRootFallback -> ... ->
  State.ReadAny`, the sub-item path reachable from `Serializer.Deserialize`.
- **Trigger / guard:** protobuf-net 3.4.51 enforces `TypeModel.MaxDepth` (512).
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Binary — committed under `input/` (`.pb`), built by pure byte construction (no library needed): a
length-delimited field-1 sub-message (tag 0x0a) nested `n` deep, with an empty innermost message.
Deserialized into a self-referential `[ProtoContract] Node { [ProtoMember(1)] Node Child }`.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. Levels 1–511 consume cleanly; level 512 onward throws the guard exception.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins protobuf-net 3.4.51 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested sub-messages; consume via Serializer.Deserialize<Node>
input/
  nested-submessages-{1..10}.pb
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
