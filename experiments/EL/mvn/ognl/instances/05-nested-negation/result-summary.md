# 05 — nested-negation  (derived from the TTT analysis)

> **Status: derived from `results/ttt-analysis.txt`; input GENERATED; DoS verdict PREDICTED (confirm on a run).**
> Run `experiments/EL/mvn/ognl/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: StackOverflow (grounded in the analysis).** `!!!!...true` builds a chain of `ASTNegate` nodes; parsing/evaluating recurses per level. Distinct from the existing nested-parens, nested-list and nested-arithmetic instances.

## 2. The TTT instance (from the analyzer's own output)
- **Traversal + Trigger:** `ognl.ASTNegate: java.lang.Object getValueBody(ognl.OgnlContext, java.lang.Object)` reachable from `compileExpression` (depth 6)

## 3. The generated input `g(n)`
Present in `input/` for depths 1..20 (`.ognl`), produced by the same generator inlined in `Main`/the test.

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins ognl:ognl:3.4.6 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../NestedNegationPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
