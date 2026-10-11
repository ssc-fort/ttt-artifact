# 02 — Nested fragments (2^n field expansion)

> **Status: input GENERATED ✅; DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/GraphQL/mvn/graphql-java/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: SUPER-LINEAR / exponential — the strong candidate.** Field collection / overlapping-fields validation expands nested fragments to 2^n fields while the query stays O(n) tokens (not caught by token limits).

## 2. The TTT instance
- **Amplifier / traversal:** fragment expansion during validation (2^n).
- **Trigger:** `GraphQL.execute` (graphql-java).

## 3. The generated input `g(n)`  ✅ GENERATED
Fragments `Fk = {...F(k-1) ...F(k-1)}`, query spreads `Fn`. Present in `input/` for depths 1..20 (valid GraphQL).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins graphql-java:21.5 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../NestedFragmentsPoVTest.java   inlines g(n) + bounded runner; passes IFF super-linear
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
