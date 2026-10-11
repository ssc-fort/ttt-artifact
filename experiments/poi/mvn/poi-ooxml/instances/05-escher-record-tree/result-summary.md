# 05 — Escher record tree (binary DrawingML)

> **Status: input GENERATED ✅; DoS verdict PREDICTED (confirm on a run).** A crafted Escher blob
> is now produced automatically (`EscherGenerators`); the bench exercises it (workload
> `escher-nested`). Run `experiments/poi/mvn/poi-ooxml/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?

**Predicted: PLAUSIBLE at large depth — stack exhaustion.** POI's `EscherContainerRecord.fillFields`
parses child records recursively, so a blob of deeply nested containers can throw
`StackOverflowError` (a DoS witness). At the experiment's default depth ≤ 20 it will not trigger —
the PoV sweeps to hundreds of thousands. Whether POI bounds the Escher recursion is what the run
decides.

## 2. The TTT instance

- **Topology (composite):** `org.apache.poi.ddf.EscherContainerRecord` holds child
  `org.apache.poi.ddf.EscherRecord`s including further containers → recursive composite.
- **Traversal:** `EscherContainerRecord.fillFields` / `getChildRecords()` recursion.
- **Trigger:** `DefaultEscherRecordFactory.createRecord(data,0).fillFields(data,0,factory)` — the
  path POI uses when it reads a drawing stream from an `.xls`/`.ppt`.

## 3. The generated input `g(n)`  ✅ GENERATED

A raw Escher blob of `n` nested container records. Each record is an 8-byte header
(`options=0x000F` marks a container, `recordId=0xF003` SpgrContainer, `length` = data bytes)
followed by its single child; the innermost is an empty container. Size linear in `n` (≈8 bytes
per level).

**Present in this folder:** `input/escher-nested-1.dat`, `-4`, `-8`, `-16`, `-20.dat`. Structurally
validated: the container headers parse and the nesting depth equals `n`.

## 4. Test-harness results

`analysis/harness.csv` + `analysis/verdict.txt` from the bench workload `escher-nested`.
**Predicted:** not super-linear at depth ≤ 20; `BLOWUP` (StackOverflowError) at large depth.

## 5. PoV project structure (this folder)

```
pov/
  pom.xml                          pins org.apache.poi:poi:5.5.1 + JUnit 5
  src/test/java/.../EscherNestedPoVTest.java
                                   inlines g(n) + a bounded runner; sweeps depth to 200k; passes
                                   IFF parsing blows up (StackOverflowError) while a shallow blob is fine
```

`cd pov && mvn -q test`. Most likely to actually **PASS** (demonstrate stack exhaustion) if POI
imposes no Escher-nesting limit; fails if POI bounds it.
