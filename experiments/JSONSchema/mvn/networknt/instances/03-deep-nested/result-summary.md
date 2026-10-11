# 03 — Deeply nested schema+instance

> **Status: input GENERATED ✅; DoS verdict PREDICTED (confirm on a run).** Workload id below; run
> `experiments/JSONSchema/erosb/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: likely stack-bounded.** Nested `properties` + matching instance recurse n deep; blow-up only at large depth.

## 2. The TTT instance
- **Amplifier / traversal:** Schema.validate recursion over nested properties (tree).
- **Trigger:** `factory.getSchema(schema).validate(instance)` (networknt).

## 3. The generated input `g(n)`  ✅ GENERATED
Schema `properties.p` nested n deep + instance `{"p":{…}}` n deep. Each input is a `{"schema":…,"instance":…}` envelope; size linear in `n`. Present in
`input/` for depths 1..20 (valid JSON).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins json-schema-validator:1.5.4 + JUnit 5
  src/test/java/.../DeepNestedPoVTest.java   inlines g(n) + bounded runner; passes IFF validation is super-linear
```
`cd pov && mvn -q test`.
