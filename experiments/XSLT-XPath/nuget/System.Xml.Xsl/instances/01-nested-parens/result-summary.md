# 01 — nested-parens

> **Status: input GENERATED (see input/); run GUARDED — no DoS.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**No — guarded.** The deeply nested XPath expression is rejected at depth 200 with a caught
`System.Xml.XPath.XPathException`. The recursive-descent XPath parser caps nesting depth, so neither a
`StackOverflowException` nor a hang occurs; levels below 200 compile cleanly.

## 2. The TTT instance
- **Topology:** self-referential expression AST (`MS.Internal.Xml.XPath.AstNode`).
- **Traversal (triggered, confirmed):** `XPathParser.ParseExpression -> ParseOrExpr -> …`, recursing
  once per nested parenthesis, reachable from `XPathExpression.Compile`.
- **Trigger / guard:** System.Private.Xml enforces a maximum parse depth (200).
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Text — committed under `input/` (`.xpath`): `(` × n + `1` + `)` × n.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. Levels below 200 compile cleanly; level 200 onward throws the guard exception.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      references the runtime XPath (shared framework) + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested parens; consume via XPathExpression.Compile
input/
  nested-parens-{1..10}.xpath
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
