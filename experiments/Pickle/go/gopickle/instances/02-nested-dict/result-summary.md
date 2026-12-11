# 02 — nested-dict  (Go PoV)

> **kind = ported** — ported from a sibling ecosystem's instance; see the provenance note.
> Go PoV on `gopickle` (Python pickle) via the shared harness (`ttt/go/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh gopickle`.

## 1. What it does

Hand-built protocol-0 opcodes for `{0:{0:…{}}}` nested `n` deep.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `pickle.Loads`.
- **Traversal:** none reported — the analysis found no composites, traversals or triggers.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/nested-dict-N.pkl` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/gopickle--02-nested-dict.md` once run.
