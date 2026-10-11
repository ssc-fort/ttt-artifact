# 02 — Nested formula (Ptg expression tree)

> **Status: PREDICTED — not yet confirmed on a real run.** Run `experiments/poi/mvn/poi-ooxml/run.sh` on a
> machine with Maven Central access; the harness fills `analysis/harness.csv` +
> `analysis/verdict.txt` and drops a sample input in `input/`.

## 1. Is this a DoS vulnerability?

**Predicted: PLAUSIBLE at large depth — stack exhaustion.** A single formula nested `SUM(SUM(…))`
is parsed by the recursive-descent `FormulaParser` and evaluated recursively, so deep enough
nesting can throw `StackOverflowError` (which the harness treats as a blow-up witness). At the
experiment's default depth ≤ 20 this will **not** trigger — you need hundreds–thousands of levels;
raise `MAX_DEPTH` (the PoV sweeps to a few thousand). Whether POI imposes a formula-nesting limit
that turns this into a *controlled* rejection (not a DoS) is exactly what the run decides — see
`analysis/verdict.txt`.

## 2. The TTT instance

- **Topology (composite):** `org.apache.poi.ss.formula.ptg.Ptg` ↔ `Ptg` — a recursive expression
  tree (function arguments that are themselves functions).
- **Traversal:** `org.apache.poi.ss.formula.FormulaParser.parse` (and the evaluator) recursing on
  nesting depth.
- **Trigger:** `FormulaEvaluator.evaluate(cell)` / setting a deeply nested formula string.

## 3. The generated input `g(n)`

An `.xlsx` with a single cell `A1 = SUM(SUM(… SUM(1) …))` nested `n` deep. Size linear in `n`.
Note: `setCellFormula` parses the string at generation time, so **generation itself** exercises the
recursive parser — the PoV measures generation+evaluation together. Sample:
`input/nested-formula-8.xlsx`.

## 4. Test-harness results

`analysis/harness.csv` + `analysis/verdict.txt` from the shared bench (workload `nested-formula`).
**Predicted:** not super-linear at depth ≤ 20; `BLOWUP` (StackOverflowError) at much larger depth.

## 5. PoV project structure (this folder)

```
pov/
  pom.xml                          pins org.apache.poi:poi-ooxml:5.5.1 + JUnit 5
  src/test/java/.../NestedFormulaPoVTest.java
                                   inlines g(n) + a bounded runner; sweeps depth into the
                                   thousands; passes IFF a depth blows up (SOF/timeout) while a
                                   shallow formula is fine
```

`cd pov && mvn -q test`. This is the instance most likely to actually **PASS** (i.e. demonstrate a
stack-exhaustion DoS) if POI imposes no nesting limit; if POI rejects deep formulas cleanly, it
fails (not a DoS).
