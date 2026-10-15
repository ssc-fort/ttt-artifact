# ttt2artifact

Research artifact accompanying the paper *Lost in Traversals* (Anonymous).

## What's in the artifact

The corpus of studied packages, the static analysis that located their recursive traversals, the
payloads and standalone PoV drivers synthesised from it, a report for every PoV run, and the manual
review verdicts and summary tables the paper's numbers are computed from.

309 PoVs over 96 packages (32 mvn + 21 pypi + 16 npm + 27 go); `dataset.md` lists the packages and
the versions studied.

## Quick start

Nothing needs to be built to inspect the results: `analysis-summary.md` lists every PoV run with its
outcome, and `reviewed.csv` holds the reviewed category for each.

To re-run, with whichever toolchains are installed (each driver skips itself if its toolchain is
absent):

```
./run-all-ttt.sh      # static analysis  -> experiments/**/results/ttt-analysis.txt
./run-all-povs.sh     # every PoV        -> outputs/<eco>/<pkg>--<id>.md
```

Both take a filter substring, e.g. `./run-all-povs.sh yaml`, and skip a PoV that already has a
report unless `--force` is given. A single PoV can also be run on its own from its
`experiments/<format>/<eco>/<pkg>/instances/<id>/pov/` directory.

Requirements: JDK + Maven (mvn), python3 (pypi), node + npm (npm), Go toolchain (go). Each PoV
escalates its payload until the loader fails or a 60-second deadline passes, so a full run takes
hours.

## Layout

```
experiments/<format>/<eco>/<pkg>/   studied package
  run-ttt.sh, run.sh                static analysis / local PoV drivers
  results/ttt-analysis.txt          static TTT findings
  instances/<id>/pov/               one PoV (+ provenance.json)
outputs/<eco>/<pkg>--<id>.md        one report per PoV run
results/                            generated summary tables, validator timing data
src/, pom.xml                       the Java analyser
go-ttt/, npm/, pypi/                the other per-ecosystem analysers and runners
tools/gen_payloads.py               payload generator
run-all-*.sh                        top-level and per-ecosystem drivers
reviewed.csv, review_app.py         manual review verdicts and the review UI
```

## Reproducing

```
./run-all-ttt.sh                  # static analysis
./run-all-povs.sh                 # PoV runs -> outputs/
python3 build-analysis-summary.py # outputs/ -> analysis-summary.md
python3 review_app.py             # review each report; writes reviewed.csv
python3 create_summary_tables.py  # reviewed.csv -> results/classification.md, results/provenance.md
python3 build-dataset.py          # the package table -> dataset.md
```

Every generated file names the script that wrote it in its header and none is edited by hand. The
categories in `reviewed.csv` are human verdicts, each stamped with the reviewer, the sha256 of the
report reviewed and the commit it came from, so a re-run can be checked against them.

## Doc index

| file | what it covers |
|---|---|
| `dataset.md` | the studied packages: version, release date, stars, reach |
| `analysis-summary.md` | every PoV run and its outcome, by ecosystem and format |
| `classification.md` | the PoV outcome categories and their hierarchy |
| `results/classification.md` | reviewed category counts per ecosystem |
| `results/provenance.md` | instance counts per provenance kind |
| `provenance-defs.md` | how each instance records where it came from |
| `ttt-results.md` | raw static-analysis summary output |
