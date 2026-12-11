# 01 — nested-list  (Go PoV)

> **kind = ported** — ported from a sibling ecosystem's instance; see the provenance note.
> Go PoV on `gopickle` (Python pickle) via the shared harness (`ttt/go/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh gopickle`.

## 1. What it does

Hand-built protocol-0 pickle opcodes for a list nested `n` deep — MARK×n, LIST×n, STOP. Built by
hand rather than with a pickler, because a pickler would itself recurse while generating.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `pickle.Loads`.
- **Traversal:** none reported — the analysis found no composites, traversals or triggers.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/nested-list-N.pkl` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/gopickle--01-nested-list.md` once run.
