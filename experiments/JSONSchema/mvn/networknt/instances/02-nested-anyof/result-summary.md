# 02 — Nested anyOf (combinatorial 2^n)

> **Status: input GENERATED ✅; DoS verdict PREDICTED (confirm on a run).** Workload id below; run
> `experiments/JSONSchema/erosb/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: SUPER-LINEAR / exponential — the strong candidate.** Validating a failing value against nested anyOf explores 2^n subschema branches, while the schema stays O(n) (shared via $ref).

## 2. The TTT instance
- **Amplifier / traversal:** anyOf branch exploration (2^n) in CombinedSchema.
- **Trigger:** `factory.getSchema(schema).validate(instance)` (networknt).

## 3. The generated input `g(n)`  ✅ GENERATED
Schema `l_k = anyOf[$ref l_{k-1}, $ref l_{k-1}]` + instance `"x"` (fails every integer leaf). Each input is a `{"schema":…,"instance":…}` envelope; size linear in `n`. Present in
`input/` for depths 1..20 (valid JSON).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins json-schema-validator:1.5.4 + JUnit 5
  src/test/java/.../NestedAnyOfPoVTest.java   inlines g(n) + bounded runner; passes IFF validation is super-linear
```
`cd pov && mvn -q test`.
