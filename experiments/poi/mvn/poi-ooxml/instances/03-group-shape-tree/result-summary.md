# 03 — Group-shape tree (DrawingML / PresentationML)

> **Status: PREDICTED — not yet confirmed on a real run.** Run `experiments/poi/mvn/poi-ooxml/run.sh`; results
> land in `analysis/` and a sample input in `input/`.

## 1. Is this a DoS vulnerability?

**Predicted: NO (POI handles it).** Nested group shapes form a **tree**, so a recursive
`getShapes()` walk is linear in the node count. Deep groups could in principle exhaust the stack,
but not within realistic depths. Expect **LINEAR**. This is included because `GroupShape` is the
cleanest *structural* Composite in POI (see below), a good sanity target.

## 2. The TTT instance

- **Topology (composite):** `org.apache.poi.sl.usermodel.GroupShape` implements **both** `Shape`
  and `ShapeContainer` — the Composite pattern itself, exactly like Batik's `Node`. A group
  contains shapes, including other groups (`XSLFGroupShape` / `HSLFGroupShape` / `XSSFShapeGroup`).
- **Traversal:** `ShapeContainer.getShapes()` walked recursively; `DrawGroupShape.draw` when
  rendering; per-child transform/anchor cascades.
- **Trigger:** open a slideshow and iterate/render shapes (`XMLSlideShow` + `getShapes()`).

## 3. The generated input `g(n)`  ✅ GENERATED

A `.pptx` with one slide and `n` nested `<p:grpSp>` groups (innermost holds a text box so it is not
pruned). Built as **raw OOXML** (a zip of XML parts — no POI needed to generate; `PptxGenerators`).
Size linear in `n` (≈4.6 KB across depths 1–20).

**`input/group-shapes-1.pptx` … `group-shapes-20.pptx` are present in this folder.** Each was
validated with `python-pptx` (a POI-independent OOXML reader) — the package opens and the nested
group count equals the depth for all of 1..20. This is strong evidence POI's `XMLSlideShow` will
parse them too (confirm on a run).

## 4. Test-harness results

`analysis/harness.csv` + `analysis/verdict.txt` from the shared bench (workload `group-shapes`).
**Predicted classification: LINEAR → not super-linear.** (If `poi-ooxml-full` is absent the bench
marks this workload `SKIPPED`.)

## 5. PoV project structure (this folder)

```
pov/
  pom.xml                       pins poi-ooxml + poi-ooxml-full (PresentationML schemas) + JUnit 5
  src/test/java/.../GroupShapePoVTest.java
                                inlines g(n) + a bounded runner; passes IFF traversal is super-linear
```

`cd pov && mvn -q test` — expected to **FAIL** (POI handles nested groups linearly).
