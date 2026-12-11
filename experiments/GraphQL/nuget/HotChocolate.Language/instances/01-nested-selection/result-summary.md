# 01 — nested-selection

> **Status: input GENERATED (see input/); run GUARDED — no DoS.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**No — guarded.** The deeply nested GraphQL selection set is rejected at depth 200 with a caught
`HotChocolate.Language.SyntaxException`. The parser caps nesting depth, so neither a
`StackOverflowException` nor a hang occurs; levels 1–199 consume cleanly.

## 2. The TTT instance
- **Topology:** self-referential selection-set composite.
- **Traversal (triggered):** `Utf8GraphQLOperationParser.Parse`, recursing once per nested selection
  set (one of 121 triggered traversals), reachable from `Utf8GraphQLParser.Parse`.
- **Trigger / guard:** HotChocolate.Language 16.7.8 enforces a maximum parse depth (200).
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Text — committed under `input/` (`.graphql`): `{f{f{…{__typename}…}}}`, selection sets nested `n`
deep.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. Levels 1–199 consume cleanly; level 200 onward throws the guard exception.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins HotChocolate.Language 16.7.8 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested selection; consume via Utf8GraphQLParser.Parse
input/
  nested-selection-{1..10}.graphql
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
