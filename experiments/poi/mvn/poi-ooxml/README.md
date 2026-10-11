# experiments/poi — the full pipeline, wired for Apache POI

This puts the whole approach together on a real, popular library. The **TTT static analysis** runs
**once at the root** (`results/`); then **each candidate TTT instance gets its own folder** under
`instances/`, holding its generated input, its per-instance analysis (harness CSV + verdict), a
self-contained PoV project, and a `result-summary.md`. Input generation is attempted for every
instance; those without a generator yet (crafted binary needed) are documented explicitly.

```
experiments/poi/mvn/poi-ooxml/
  run.sh            end-to-end: root analysis, then per-instance generate + evaluate
  run-ttt.sh        root analysis: TTT on poi-ooxml -> results/{ttt-analysis.txt, findings.json}
  run-bench.sh      per-instance: sweep every workload with POI under the harness
  gen-inputs.sh     optional: export the docx control inputs for inspection
  bench/            shared engine: Workload + PoiWorkloads (one g(n) per instance) + Bench
  results/          ROOT analysis: ttt-analysis.txt, findings.json, TTT-POI-CANDIDATES.md
  instances/
    01-formula-dependency-graph/   result-summary.md · input/ · analysis/ · pov/  (generator)
    02-nested-formula/             result-summary.md · input/ · analysis/ · pov/  (generator)
    03-group-shape-tree/           result-summary.md · input/ · analysis/ · pov/  (generator)
    04-ole2-poifs-block-chains/    result-summary.md · pov/README (crafted input needed)
    05-escher-record-tree/         result-summary.md · pov/README (crafted input needed)
    06-opc-relationship-graph/     result-summary.md · pov/README (crafted input needed)
    _controls/                     nested/flat tables (linear baselines)
```

Each `instances/<id>/result-summary.md` answers, for that instance: (1) is it a DoS vulnerability,
(2) the TTT instance (composite/traversal/trigger), (3) the generated input, (4) the harness
results, (5) the PoV project structure. The folders map 1:1 to the sections of
`results/TTT-POI-CANDIDATES.md`.

## Prerequisites

A JDK (8/11/17) and Maven **with Maven Central access** (to resolve Soot and to fetch POI). Then:

```bash
cd experiments/poi
./run.sh            # or: ./run.sh 20 8000 3   (MAX_DEPTH, CAP_MS, REPEATS)
```

Each step can also be run on its own (`run-ttt.sh`, `gen-inputs.sh`, `run-bench.sh`).

## One generator per TTT instance

`PoiWorkloads` maps each catalogued composite to a depth-parameterised generator `g(n)` and a POI
trigger. The `xlsx` inputs are built with POI's write API; the `docx`, `pptx` and OLE2 inputs are
built as **raw bytes** (no POI needed to generate — the pptx is validated with `python-pptx`, the
OLE2 with `olefile`). The trigger then re-reads/evaluates the input and that is the cost measured.

| Workload | TTT instance targeted | g(n) | trigger |
|----------|-----------------------|------|---------|
| `formula-graph` | Cell reference graph (many-to-many) | `A(k)=A(k+1)+A(k+1)` chain, `n` rows (xlsx) | `FormulaEvaluator.evaluateAll` |
| `nested-formula` | Ptg expression tree | one cell `SUM(SUM(…1…))` `n` deep (xlsx) | `evaluate(cell)` (recursive parse+eval) |
| `group-shapes` | `GroupShape` composite | pptx with `n` nested `grpSp` (raw OOXML) | open + recursive `getShapes()` |
| `ole2-cycle` | POIFS block chain | OLE2 with a directory-chain cycle `1→…→n→1` (raw binary) | `new POIFSFileSystem(...)` |
| `escher-nested` | Escher record tree | `n` nested `EscherContainerRecord`s (raw binary) | `DefaultEscherRecordFactory` parse |
| `opc-cycle` | OPC relationship graph | xlsx with `n` custom parts in a relationship cycle (raw OOXML) | `OPCPackage.open` + related-part walk |
| `nested-tables` | `XWPFTable` nesting (tree) | docx with `n` nested tables | `new XWPFDocument(...)` |
| `flat-tables` | linear control | docx with `n` sibling tables | `new XWPFDocument(...)` |

Input size grows linearly in `n` for all of them; the oracle asks whether *parse/eval cost* grows
faster. **All six catalogued instances now have a generator** — `ole2-cycle` and `opc-cycle` have a
binary signal (the reader/walk loops, or is guarded) rather than a growth curve; `escher-nested`
and `nested-formula` blow up via `StackOverflowError` only at large depth.

`gen-inputs.sh` exports the raw-OOXML `docx` control inputs to `results/inputs/`; the `pptx` and
OLE2 corpora are already committed under `instances/03-group-shape-tree/input/` and
`instances/04-ole2-poifs-block-chains/input/`.

## How to read the result

`Bench` prints a trial table + verdict per workload and a one-row-per-instance summary:

- **super-linear on a candidate (e.g. `formula-graph`) but not the controls**: a genuine
  algorithmic-complexity DoS candidate — confirm and follow responsible disclosure.
- **all linear / low-polynomial**: POI handles these constructs safely. Likely for current POI
  (5.5.1): trees are linear, `WorkbookEvaluator` caches results and detects direct cycles, and POI
  long since hardened the OOXML entity-expansion class (CVE-2017-5644, fixed 3.15). A clean negative
  is still a result — it exercises the whole pipeline and shows the oracle acting as a
  **discriminator**, not just a detector. (`nested-formula` is the most likely to blow up — via
  `StackOverflowError` at higher depth.)

Because no cost-probe agent is attached here, cost is fine-grained wall-clock time with censoring
under the cap (the `SerialDos` path in `HarnessDemo`). To get the exact, noise-free work count,
attach a ByteBuddy agent that binds `CostProbe.hit()` to the traversal method the analysis names
(the documented next step) — then swap `parse()` to drive it.

## Candidate composites (results/)

- **`results/findings.json`** — the analysis findings. Until you run `run-ttt.sh` (which needs
  Maven Central), this holds a **source-derived candidate catalogue** of real POI composite
  topologies chosen to go *beyond* the weak nested-tables/entity-expansion case; a real run
  overwrites it with the tool's own output.
- **`results/TTT-POI-CANDIDATES.md`** — the human-readable ranking. The strongest TTT candidates
  are the ones with *sharing or cycles*, not trees: the **formula dependency graph**
  (`WorkbookEvaluator.evaluate`, many-to-many), a **deeply-nested formula** (`FormulaParser`
  stack exhaustion), **DrawingML group shapes** (`GroupShape` is both `Shape` and
  `ShapeContainer` — a textbook Composite, like Batik's `Node`), the **OLE2/POIFS block chains**
  (craftable into cycles → non-terminating), and **Escher record** trees. Nested tables are kept
  only as the linear control.

## Extending

- Point the generator at whatever construct the **analysis flags** in `findings.json` — start with
  the top-ranked alternatives in `TTT-POI-CANDIDATES.md` (formula graph, nested formula, group
  shapes). The amplifiers that add *sharing* (many-to-many) or *cycles*, not just nesting, are the
  ones likely to be super-linear.
- Raise `MAX_DEPTH` and `CAP_MS` to probe deeper (a true exponential blows up well before 20).
- On confirmation, render a `pov/` project (see `pov/README.md`) pinning `poi-ooxml:5.5.1`.

> Ethics: keep depths modest, evaluation capped, and follow responsible disclosure for anything
> confirmed against current POI.
