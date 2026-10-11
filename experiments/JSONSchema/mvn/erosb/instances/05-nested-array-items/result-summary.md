# 05 — nested-array-items  (derived from the TTT analysis)

> **Status: derived from `results/ttt-analysis.txt`; input GENERATED; DoS verdict PREDICTED (confirm on a run).**
> Run `experiments/JSONSchema/mvn/erosb/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: StackOverflow (grounded in the analysis).** A schema of `items` nested n deep, validated against a matching nested array, recurses through `ArraySchema.accept(Visitor)` during validation. Distinct from the existing recursive-$ref, anyOf and deep-nested instances.

## 2. The TTT instance (from the analyzer's own output)
- **Traversal + Trigger:** `org.everit.json.schema.ArraySchema: void accept(org.everit.json.schema.Visitor)` reachable from `validate` (depth 5)
- **Related topology:** the `Visitor` walks the `ArraySchema.itemSchema` chain built by `SchemaLoader.load`.

## 3. The generated input `g(n)`
Present in `input/` for depths 1..20 (`.json`), produced by the same generator inlined in `Main`/the test.

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins com.github.erosb:everit-json-schema:1.14.6 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../NestedArrayItemsPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
