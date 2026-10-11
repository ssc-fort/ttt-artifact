# TTT candidate composites in Apache POI — beyond entity/nesting expansion

> **Provenance.** This is a *source-derived* catalogue of composite topologies in POI, not a
> Soot run — this environment can't reach Maven Central to run the analyzer. Produce the tool's
> own output with `experiments/poi/mvn/poi-ooxml/run-ttt.sh` (it overwrites `results/findings.json`). Every type
> and method named below is a real POI API; the point is to broaden the hunt past the weak
> nested-tables/entity-expansion case the `Bench` baseline uses.

The baseline `Bench` construct (nested `<w:tbl>` tables) is a **tree**: cost is linear in the node
count, so it is expected *not* to be super-linear — POI also hardened the classic OOXML
entity-expansion DoS long ago (CVE-2017-5644, fixed 3.15). The interesting TTT candidates are the
ones with **sharing (many-to-many) or cycles**, because those are what turn a linear walk into a
super-linear or non-terminating one. Ranked strongest first:

## 1. Formula dependency graph (SpreadsheetML) — strongest many-to-many

- **Topology.** Cells reference cells through formulas. A formula references *many* cells; a cell
  is referenced by *many* formulas → a genuine many-to-many object graph, the same shape as
  SerialDos and the PDF Page Tree. (`org.apache.poi.ss.usermodel.Cell` ↔ `Cell` via
  `org.apache.poi.ss.formula.ptg.Ptg` references.)
- **Traversal.** `org.apache.poi.ss.formula.WorkbookEvaluator.evaluate` recurses across referenced
  cells. It keeps an evaluation cache and detects direct circular references — so the naive bomb is
  defused — **but** a diamond/DAG of shared references (each cell referencing two deeper cells) is
  the case to probe, and cache-busting patterns (volatile functions, `INDIRECT`, cross-sheet
  fan-out) are worth testing.
- **Trigger.** `FormulaEvaluator.evaluateAll()` (or `evaluate(Cell)`).
- **g(n) sketch.** A workbook where `A(k) = A(k+1) op A(k+1)` for k = 1..n (each cell references the
  next twice); evaluate `A1`. If the cache collapses it → linear (POI safe); if not → 2ⁿ.

## 2. Formula expression tree (single deeply-nested formula) — stack exhaustion

- **Topology.** One formula's token/RPN tree: `SUM(SUM(SUM(…)))` nested n deep
  (`Ptg` → `Ptg`). A recursive expression composite.
- **Traversal.** `org.apache.poi.ss.formula.FormulaParser.parse` (recursive-descent) and the
  evaluator both recurse on nesting depth → potential `StackOverflowError` (a DoS witness the
  harness already treats as blow-up).
- **Trigger.** `FormulaEvaluator.evaluate(cell)` / setting a deeply nested formula string.
- **g(n) sketch.** One cell with an n-deep nested function call; parse/evaluate it.

## 3. Group-shape tree (DrawingML: PPTX/XLSX/HSLF) — textbook Composite

- **Topology.** `org.apache.poi.sl.usermodel.GroupShape` implements **both** `Shape` and
  `ShapeContainer` — the Composite pattern itself, exactly like Batik's `Node`. A group contains
  shapes, including other groups (`XSLFGroupShape`, `HSLFGroupShape`, `XSSFShapeGroup`).
- **Traversal.** `ShapeContainer.getShapes()` walked recursively; `org.apache.poi.sl.draw.DrawGroupShape.draw`
  recurses when rendering; cascaded coordinate/anchor resolution multiplies work per level.
- **Trigger.** Opening a slideshow and iterating/rendering shapes (`XMLSlideShow` + `getShapes()`),
  or rasterisation.
- **Sharing.** Nesting is a tree by construction, but transform/anchor cascades resolved per child
  can make deep groups super-linear even without sharing — worth measuring.
- **g(n) sketch.** A PPTX with n nested `<p:grpSp>` groups; open and traverse/render.

## 4. OLE2 / POIFS directory + block chains — cycles, not XML at all

- **Topology.** `org.apache.poi.poifs.filesystem.DirectoryNode` (a `DirectoryEntry` containing
  `Entry`s, including directories) is a composite tree; underneath, the **FAT / mini-stream block
  chains** are linked lists that a crafted OLE2 file can turn into a **cycle**.
- **Traversal.** Directory recursion and block-chain following; a cyclic chain → non-terminating
  read. This is the binary-container analogue of the paper's graph traversals and has a real
  history of crafted-OLE2 DoS.
- **Trigger.** `POIFSFileSystem.<init>(InputStream)` / opening any `.xls`/OLE2 document.
- **g(n) sketch.** Hand-craft an OLE2 header whose FAT points a chain back on itself (cycle) — or,
  parameterised, a chain of length n to measure linear vs. blow-up.

## 5. Escher record tree (binary DrawingML in HSSF/HSLF)

- **Topology.** `org.apache.poi.ddf.EscherContainerRecord` holds child `EscherRecord`s including
  further containers → recursive composite.
- **Traversal.** `getChildRecords()` / `getChildContainers()` recursion during drawing read.
- **Trigger.** Reading an `.xls`/`.ppt` with drawings.

## 6. OPC package relationship graph

- **Topology.** `org.apache.poi.openxml4j.opc.PackagePart`s reference parts via
  `PackageRelationship`s; a part can be referenced by many → many-to-many.
- **Traversal.** Relationship resolution can revisit shared parts.
- **Trigger.** `OPCPackage.open(...)` and part resolution.

## What to try next

The `Bench` is structured to swap generators easily. The highest-value additions, in order, are
**(1) the formula dependency graph** and **(2) the deeply-nested formula** — both are pure
SpreadsheetML, easy to emit as `.xlsx`, and both target `WorkbookEvaluator`/`FormulaParser`
recursion rather than a tree walk. On any confirmed super-linear result, render a `pov/` project
pinning `poi-ooxml:5.5.1` and follow responsible disclosure.

## Sources

- [POI `GroupShape` (Shape + ShapeContainer)](https://poi.apache.org/apidocs/4.1/org/apache/poi/sl/usermodel/GroupShape.html)
- [POI `XSLFGroupShape`](https://poi.apache.org/apidocs/dev/org/apache/poi/xslf/usermodel/XSLFGroupShape.html)
- [POI `WorkbookEvaluator`](https://poi.apache.org/apidocs/3.17/org/apache/poi/ss/formula/WorkbookEvaluator.html)
- [POI formula evaluation guide](https://poi.apache.org/components/spreadsheet/eval.html)
