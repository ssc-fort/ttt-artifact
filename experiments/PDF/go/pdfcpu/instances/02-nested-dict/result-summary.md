# 02 — nested-dict  (Go PoV)

> **kind = ttt** — traceable to a finding of the static analysis in
> [`../../results/ttt-analysis.txt`](../../results/ttt-analysis.txt).
> Go PoV on `pdfcpu` (PDF) via the shared harness (`go-ttt/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh pdfcpu`.

## 1. What it does

A PDF dictionary nested `20n` deep — the dictionary arm of the same object-graph recursion.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `api.ReadAndValidate`.
- **Traversal:** `validateDict` / `validateObject` on `types.Object`, reported as triggered traversals — the
  validation walk over the parsed object graph.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/nested-dict-N.pdf` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/pdfcpu--02-nested-dict.md` once run.
