# 01 — Deeply nested selection (parser recursion, CVE-2023-28867)

> **Status: input GENERATED ✅; DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/GraphQL/mvn/graphql-java/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: bounded on 21.5 (recursion/token limit).** A deeply nested selection recurses in the parser; the CVE-2023-28867 fix caps it, so a deep query is rejected quickly. On a vulnerable version it StackOverflows.

## 2. The TTT instance
- **Amplifier / traversal:** recursive-descent parse over the nested selection tree.
- **Trigger:** `Parser.parse` (graphql-java).

## 3. The generated input `g(n)`  ✅ GENERATED
Query `{a{a{...b...}}}` nested n deep. Present in `input/` for depths 1..20 (valid GraphQL).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins graphql-java:21.5 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../NestedQueryPoVTest.java   inlines g(n) + bounded runner; passes IFF super-linear
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
