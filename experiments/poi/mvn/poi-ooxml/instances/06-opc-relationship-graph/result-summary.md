# 06 — OPC package relationship graph

> **Status: input GENERATED ✅; verdict PREDICTED (confirm on a run).** A crafted cyclic-relationship
> package is now produced automatically (`OpcGenerators`); the bench exercises it (workload
> `opc-cycle`). Run `experiments/poi/mvn/poi-ooxml/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?

**Predicted: a hazard for relationship-walking client code, not a POI-parser DoS.** `OPCPackage.open`
reads the package fine (a finite set of parts). The danger is a client that follows *related parts*
recursively without a visited set: on a cyclic relationship graph such a walk loops forever
(StackOverflow / non-termination). So the crafted file is a real amplifier for the *traversal*, but
the parser itself is not looping. The harness trigger performs exactly such a naive walk to expose
it; expect it to **blow up (censored)** on the crafted package.

## 2. The TTT instance

- **Topology (composite):** `org.apache.poi.openxml4j.opc.PackagePart` ↔ `PackagePart` via
  `org.apache.poi.openxml4j.opc.PackageRelationship` — a many-to-many reference graph.
- **Traversal:** relationship resolution walking related parts (`getRelatedPart` / `getRelationships`).
- **Trigger:** `OPCPackage.open(...)` then a relationship walk.

## 3. The generated input `g(n)`  ✅ GENERATED

A valid minimal `.xlsx` (workbook + one sheet) plus `n` custom parts
(`xl/parts/part1.xml … partN.xml`) whose relationship parts form a cycle
`part1 → part2 → … → partN → part1`. Size linear in `n`.

**Present in this folder:** `input/opc-cycle-1.xlsx`, `-4`, `-8`, `-16`, `-20.xlsx`. Validated: every
XML/rels part is well-formed, the cycle closes (`partN → part1`), and `openpyxl` opens the workbook.

## 4. Test-harness results

`analysis/harness.csv` + `analysis/verdict.txt` from the bench workload `opc-cycle`. Like
`ole2-cycle`, the signal is binary rather than a growth curve: the naive walk loops (censored) on
the cyclic package regardless of `n`.

## 5. PoV project structure (this folder)

```
pov/
  pom.xml                                pins org.apache.poi:poi-ooxml:5.5.1 + JUnit 5
  src/test/resources/opc-cycle-4.xlsx    the crafted cyclic-relationship package
  src/test/java/.../OpcCyclePoVTest.java
                                         OPCPackage.open + a naive related-part walk under a cap;
                                         passes IFF the walk does not terminate (cycle hazard present)
```

`cd pov && mvn -q test`. Expected to **PASS** in the sense that the naive walk loops on the cycle —
but read §1: this is a client-side relationship-walking hazard, not a POI parser DoS.
