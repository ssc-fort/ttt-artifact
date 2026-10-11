# 03 — Directive overload (parse-time, CVE-2022-37734)

> **Status: input GENERATED ✅; DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/GraphQL/mvn/graphql-java/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: bounded on 21.5 (max-tokens).** Nested/repeated directives caused super-linear parse; the fix caps tokens (default 15,000). On a patched version parse is bounded.

## 2. The TTT instance
- **Amplifier / traversal:** parse over many repeated directives.
- **Trigger:** `Parser.parse` (graphql-java).

## 3. The generated input `g(n)`  ✅ GENERATED
Query `{ b @x @x ... @x }` with n directives. Present in `input/` for depths 1..20 (valid GraphQL).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins graphql-java:21.5 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../DirectiveOverloadPoVTest.java   inlines g(n) + bounded runner; passes IFF super-linear
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
