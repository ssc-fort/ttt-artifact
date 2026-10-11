# 01 — Node-object expansion (deep nesting)

> **Status: input GENERATED ✅; DoS verdict PREDICTED (confirm on a run).** The bench exercises this
> (workload `nested-node`). Run `experiments/json-ld/mvn/titanium-json-ld/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?

**Predicted: PLAUSIBLE at large depth — stack exhaustion.** JSON-LD expansion recurses into nested
node objects, so a deeply nested document can throw `StackOverflowError` (a DoS witness). This is
the general deep-JSON class (cf. Jackson `CVE-2025-52999`, Nimbus `CVE-2025-53864`). At depth ≤ 20
it will not trigger — the PoV sweeps to tens of thousands. Whether titanium bounds nesting is what
the run decides.

## 2. The TTT instance

- **Topology (composite):** `ExpansionProcessor` over nested `JsonObject` node objects (a tree).
- **Traversal:** `com.apicatalog.jsonld.expansion.ExpansionProcessor.expand` (recursive).
- **Trigger:** `com.apicatalog.jsonld.JsonLd.expand(...).get()`.

## 3. The generated input `g(n)`  ✅ GENERATED

`{"http://ex.org/p":{"http://ex.org/p":{ … "v" … }}}` nested `n` deep — plain JSON, absolute-IRI
keys (no context needed). Size linear in `n`.

**Present in this folder:** `input/nested-node-1.jsonld … nested-node-20.jsonld`, all valid JSON.

## 4. Test-harness results

`analysis/harness.csv` + `analysis/verdict.txt` (workload `nested-node`). **Predicted:** not
super-linear at depth ≤ 20; `BLOWUP` (StackOverflowError) at large depth.

## 5. PoV project structure (this folder)

```
pov/
  pom.xml                          pins com.apicatalog:titanium-json-ld:1.4.0 + a Jakarta JSON provider + JUnit 5
  src/test/java/.../NestedNodePoVTest.java
                                   inlines g(n) + a bounded runner; sweeps depth; passes IFF expansion
                                   blows up (StackOverflowError) while a shallow doc is fine
```

`cd pov && mvn -q test`. Most likely of the four to actually **PASS** (real stack exhaustion) if
titanium imposes no nesting limit.
