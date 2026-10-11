# 04 — flat-arithmetic  (Go PoV)

> **kind = ttt** — traceable to a finding of the static analysis in
> [`../../results/ttt-analysis.txt`](../../results/ttt-analysis.txt).
> Go PoV on `expr` (expression language) via the shared harness (`go-ttt/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh expr`.

## 1. What it does

A flat sum of `n+1` terms — `1+1+1+…` — width rather than depth. Control for the nesting
instances.

## 2. The instance

- **Kind:** control.
- **Trigger:** `expr.Compile`.
- **Traversal:** `(*compiler.compiler).BinaryNode` / `ArrayNode` / `CallNode` and siblings — the compiler's
  recursive walk of the parsed AST, all reported triggered.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/flat-arithmetic-N.txt` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/expr--04-flat-arithmetic.md` once run.
