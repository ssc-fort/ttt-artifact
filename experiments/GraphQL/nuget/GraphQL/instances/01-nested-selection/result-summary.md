# 01 — nested-selection

> **Status: input GENERATED (see input/); run GUARDED — no DoS.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**No — guarded.** The deeply nested GraphQL selection set is rejected at depth 62 with a caught
`GraphQLParser.Exceptions.GraphQLMaxDepthExceededException`. The parser caps nesting depth, so neither
a `StackOverflowException` nor a hang occurs; levels 1–61 consume cleanly.

## 2. The TTT instance
- **Topology:** self-referential selection-set composite (a field's selection set contains fields with
  selection sets).
- **Traversal (triggered):** the parse traversal reachable from `GraphQLParser.Parser.Parse` that
  recurses once per nested selection set.
- **Trigger / guard:** GraphQL 8.8.5 (graphql-dotnet, via its GraphQLParser dependency) enforces a
  maximum parse depth (62).
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Text — committed under `input/` (`.graphql`): `{f{f{…{__typename}…}}}`, selection sets nested `n`
deep.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. Levels 1–61 consume cleanly; level 62 onward throws the guard exception.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins GraphQL 8.8.5 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested selection; consume via GraphQLParser.Parser.Parse
input/
  nested-selection-{1..10}.graphql
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
