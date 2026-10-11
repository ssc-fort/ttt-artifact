# 01 — Formula dependency graph (SpreadsheetML)

> **Status: PREDICTED — not yet confirmed on a real run.** This sandbox can't reach Maven Central
> to run POI. Run `experiments/poi/mvn/poi-ooxml/run.sh` (or `run-bench.sh`) on a machine with Maven access; the
> harness then writes `analysis/harness.csv` and `analysis/verdict.txt`, and a sample input to
> `input/`. Read those for the authoritative result.

## 1. Is this a DoS vulnerability?

**Predicted: NO (POI handles it).** The naive shape is exponential (each cell references the next
twice → 2ⁿ), but `WorkbookEvaluator` **caches** intermediate cell values, collapsing the DAG to
linear work, and it **detects direct circular references** and throws rather than looping. Expect
the oracle to classify this **LINEAR**. Confirm in `analysis/verdict.txt`. (Cache-busting variants
— volatile functions, `INDIRECT`, cross-sheet fan-out — are the way to probe further.)

## 2. The TTT instance

- **Topology (composite):** `org.apache.poi.ss.usermodel.Cell` ↔ `Cell`, a **many-to-many**
  reference graph (a formula references many cells; a cell is referenced by many formulas) — the
  same shape as SerialDos / the PDF Page Tree.
- **Traversal:** `org.apache.poi.ss.formula.WorkbookEvaluator.evaluate` (recursive over referenced
  cells).
- **Trigger:** `org.apache.poi.ss.usermodel.FormulaEvaluator.evaluateAll()`.

## 3. The generated input `g(n)`

A single-sheet `.xlsx`: column A, rows `A1..A(n+1)`, with `A(k) = A(k+1)+A(k+1)` for `k = 1..n`
and `A(n+1) = 1`. Size grows linearly in `n`; the (naive) evaluation cost is 2ⁿ. Built with POI's
`XSSFWorkbook` write API (so it is guaranteed valid). A sample lands in
`input/formula-graph-8.xlsx` after a run.

## 4. Test-harness results

`analysis/harness.csv` — columns `n,bytes,cost,censored,ms` for `n = 1..MAX` — and
`analysis/verdict.txt` (classification + super-linear?). Produced by the shared bench
(`bench/`, workload `formula-graph`) under the bounded runner + growth oracle. **Predicted
classification: LINEAR → not super-linear.**

## 5. PoV project structure (this folder)

`pov/` is a self-contained xshady-style Maven project:

```
pov/
  pom.xml                         pins org.apache.poi:poi-ooxml:5.5.1 + JUnit 5
  src/test/java/.../FormulaGraphPoVTest.java
                                  inlines g(n) + a bounded runner; single test that passes
                                  IFF evaluation is super-linear (blows past the cap)
```

Run `cd pov && mvn -q test`. Because POI is expected to handle this safely, the test is expected
to **FAIL** (no vulnerability) — the correct xshady semantics (a test passes only when the
vulnerability is present). Bump `poi-ooxml` or switch to a cache-busting formula to experiment.
