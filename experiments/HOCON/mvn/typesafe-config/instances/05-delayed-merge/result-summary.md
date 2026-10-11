# 05 — delayed-merge  (derived from the TTT analysis)

> **Status: derived from `results/ttt-analysis.txt`; input GENERATED; DoS verdict PREDICTED (confirm on a run).**
> Run `experiments/HOCON/mvn/typesafe-config/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: deep delayed-merge resolution (grounded in the analysis).** A chain `a(k) = ${a(k-1)} {k:1}` builds a stack of delayed-merge objects; `resolve()` walks them recursively — deep chains stress `ConfigDelayedMergeObject.resolveSubstitutions` (StackOverflow at large depth). Distinct from the string-concat substitution-bomb and the substitution-cycle.

## 2. The TTT instance (from the analyzer's own output)
- **Topology:** `Composite[cont=ConfigDelayedMergeObject, comp=AbstractConfigValue, field=stack, kind=COLLECTION]`
- **Traversal + Trigger:** `ConfigDelayedMergeObject.resolveSubstitutions(...)` reachable from `load` (depth 9)
  - path: `load -> load -> load -> resolve -> resolveWith -> resolve -> resolve -> realResolve -> resolveSubstitutions`

## 3. The generated input `g(n)`
Present in `input/` for depths 1..20 (`.conf`), produced by the same generator inlined in `Main`/the test.

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins com.typesafe:config:1.4.3 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../DelayedMergePoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
