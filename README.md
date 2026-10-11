# ttt2artifact

Research artifact accompanying the paper *Lost in Traversals* (Anonymous).

## What's in the artifact

## Quick start

## Layout

```
experiments/<format>/<eco>/<pkg>/   studied package
  run-ttt.sh, run.sh                static analysis / local PoV drivers
  results/ttt-analysis.txt          static TTT findings
  instances/<id>/pov/               one PoV (+ provenance.json)
outputs/<eco>/<pkg>--<id>.md        one report per PoV run
results/                            generated summary tables, validator timing data
src/, go-ttt/, npm/, pypi/          per-ecosystem analysers and runners
tools/gen_payloads.py               payload generator
docs/                               supporting notes
run-all-*.sh                        top-level and per-ecosystem drivers
reviewed.csv, review_app.py         manual review verdicts and the review UI
```

## Reproducing

## Doc index
