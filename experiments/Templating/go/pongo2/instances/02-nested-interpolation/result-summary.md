# 02 — nested-interpolation  (Go PoV)

> **kind = ttt** — traceable to a finding of the static analysis in
> [`../../results/ttt-analysis.txt`](../../results/ttt-analysis.txt).
> Go PoV on `pongo2` (templating) via the shared harness (`ttt/go/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh pongo2`.

## 1. What it does

One interpolation wrapped in `2n` parentheses, driving the expression parser and the `Evaluate`
recursion the analysis reports.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `TemplateSet.FromBytes + Template.ExecuteBytes`.
- **Traversal:** `(*pongo2.Expression).Evaluate` and `FilterApplied`, reported as triggered traversals with
  heap flow over the parsed expression tree.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/nested-interpolation-N.tpl` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/pongo2--02-nested-interpolation.md` once run.
