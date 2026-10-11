# 05 — nested-allof  (derived from the TTT analysis)

> **Status: derived from `results/ttt-analysis.txt`; input GENERATED; DoS verdict PREDICTED (confirm on a run).**
> Run `experiments/JSONSchema/mvn/networknt/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: combinatorial blow-up (grounded in the analysis).** Each `l(k)` is an `allOf` of two `$ref`s to `l(k-1)`; building the schema instantiates `AllOfValidator`s combinatorially (mirrors the known nested-anyof OOM). Distinct from the existing nested-anyof (anyOf) instance.

## 2. The TTT instance (from the analyzer's own output)
- **Traversal + Trigger:** `com.networknt.schema.AllOfValidator.<init>(...)` reachable from `getInstance` (depth 13)
- **Note:** the blow-up is at schema construction (`JsonSchemaFactory.getSchema`), before validation.

## 3. The generated input `g(n)`
Present in `input/` for depths 1..20 (`.json`), produced by the same generator inlined in `Main`/the test.

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins com.networknt:json-schema-validator:1.5.4 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../NestedAllOfPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
