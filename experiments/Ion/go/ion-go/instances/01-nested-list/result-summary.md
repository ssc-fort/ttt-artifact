# 01 — nested-list  (Go PoV)

> **kind = ported** — ported from a sibling ecosystem's instance; see the provenance note.
> Go PoV on `ion-go` (Amazon Ion) via the shared harness (`ttt/go/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh ion-go`.

## 1. What it does

An Ion list nested `20n` deep — the step is 20 per level, matching the ion-python instance so the
curves are comparable.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `ion.Unmarshal`.
- **Traversal:** not reported for the decode path — the analysis reports only `ion.Encoder.encode*`.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/nested-list-N.ion` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/ion-go--01-nested-list.md` once run.
