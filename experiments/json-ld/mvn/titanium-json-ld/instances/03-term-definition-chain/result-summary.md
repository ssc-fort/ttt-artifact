# 03 — Recursive term definition (prefix chain)

> **Status: input GENERATED ✅; verdict PREDICTED (confirm on a run).** Workload `term-chain`.

## 1. Is this a DoS vulnerability?
**Predicted: likely bounded (chain cost), not a hang.** `createTermDefinition` recursively defines
dependency terms; a "defined-terms" map prevents true cycles, so the interest is the cost of a
length-n chain (possibly n²), not non-termination.

## 2. The TTT instance
- **Topology (composite):** `TermDefinition` → `TermDefinition` via compact-IRI `@id` prefixes.
- **Traversal:** `createTermDefinition` (recursive dependency definition).
- **Trigger:** `JsonLd.expand(...).get()`.

## 3. The generated input `g(n)`  ✅ GENERATED
`{"@context":{"t0":"t1:","t1":"t2:",…,"tN":"http://ex.org/"},"t0:x":"v"}` — defining `t0` recurses
through `t1..tN`. Present: `input/term-chain-1.jsonld … -20.jsonld` (valid JSON).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}` (workload `term-chain`). Predicted: LINEAR / low-polynomial.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          titanium 1.4.0 + Jakarta JSON provider + JUnit 5
  src/test/java/.../TermChainPoVTest.java   inlines g(n); passes IFF expansion is super-linear
```
`cd pov && mvn -q test` — expected FAIL unless the chain cost is super-linear.
