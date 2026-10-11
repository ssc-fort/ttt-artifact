# 04 — ReDoS via 'pattern' regex

> **Status: input GENERATED ✅; DoS verdict PREDICTED (confirm on a run).** Workload id below; run
> `experiments/JSONSchema/erosb/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: SUPER-LINEAR / exponential — the strong candidate.** A catastrophic-backtracking `pattern` makes validation exponential in the instance string length (Java regex backtracks). Ties to the paper's ReDoS related work.

## 2. The TTT instance
- **Amplifier / traversal:** java.util.regex Matcher backtracking driven by the schema 'pattern'.
- **Trigger:** `factory.getSchema(schema).validate(instance)` (networknt).

## 3. The generated input `g(n)`  ✅ GENERATED
Schema `{"pattern":"^(a+)+$"}` + instance `"a…ab"` (length n). Each input is a `{"schema":…,"instance":…}` envelope; size linear in `n`. Present in
`input/` for depths 1..20 (valid JSON).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins json-schema-validator:1.5.4 + JUnit 5
  src/test/java/.../RedosPoVTest.java   inlines g(n) + bounded runner; passes IFF validation is super-linear
```
`cd pov && mvn -q test`.
