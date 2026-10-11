# 02 — Nested scoped @context (context-processing recursion)

> **Status: input GENERATED ✅; verdict PREDICTED (confirm on a run).** Workload `scoped-context`.

## 1. Is this a DoS vulnerability?
**Predicted: likely bounded, possibly super-linear.** Each nesting level re-enters context
processing, which is heavier than plain node nesting. If contexts are re-processed per level the
cost can be super-linear; titanium likely bounds it. Confirm in `analysis/verdict.txt`.

## 2. The TTT instance
- **Topology (composite):** `ActiveContext` ↔ `TermDefinition`; a property-scoped `@context` nested inside a term definition, n deep.
- **Traversal:** scoped `@context` processing (recursive) in `com.apicatalog.jsonld.context`.
- **Trigger:** `JsonLd.expand(...).get()`.

## 3. The generated input `g(n)`  ✅ GENERATED
`@context` where term `p → {@id, @context:{p → {@id, @context:{…}}}}` nested `n` deep, with a body
that nests `p` to the same depth. Present: `input/scoped-context-1.jsonld … -20.jsonld` (valid JSON).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}` (workload `scoped-context`). Predicted: LINEAR / low-polynomial.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          titanium 1.4.0 + Jakarta JSON provider + JUnit 5
  src/test/java/.../ScopedContextPoVTest.java   inlines g(n); passes IFF expansion is super-linear
```
`cd pov && mvn -q test` — expected FAIL (titanium bounds context processing) unless super-linear.
