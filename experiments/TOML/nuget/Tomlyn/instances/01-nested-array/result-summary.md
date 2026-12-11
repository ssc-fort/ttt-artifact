# 01 — nested-array

> **Status: input GENERATED (see input/); run GUARDED — no DoS.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**No — guarded.** The nested TOML array is rejected at depth 64 with a caught
`Tomlyn.TomlException`. The parser caps nesting depth, so neither a `StackOverflowException` nor a
hang occurs; levels 1–63 consume cleanly.

## 2. The TTT instance
- **Topology:** self-referential composite `ArraySyntax -> ValueSyntax` (`Items` via `ArrayItemSyntax`).
- **Traversal (triggered):** `SyntaxParser.Parse -> SyntaxVisitor.Visit -> ArraySyntax.Accept /
  ArrayItemSyntax.Accept`, recursing over the nested array, reachable from `TomlSerializer.Deserialize`.
- **Trigger / guard:** Tomlyn 2.11.1 enforces a maximum nesting depth (64).
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`). (The
  earlier `net`-branch version was `ported` from the smol-toml instance; re-stamped `ttt` now that the
  analysis exists and names the syntax-tree traversal.)

## 3. The generated input `g(n)`
Text — committed under `input/` (`.toml`): `a = [[[…1…]]]`, an array nested `n` deep.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. Levels 1–63 consume cleanly; level 64 onward throws the guard exception.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins Tomlyn 2.11.1 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested array; consume via TomlSerializer.Deserialize<TomlTable>
input/
  nested-array-{1..10}.toml
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
