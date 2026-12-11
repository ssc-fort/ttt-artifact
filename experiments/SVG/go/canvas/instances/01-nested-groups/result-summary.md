# 01 — nested-groups  (Go PoV)

> **kind = ported** — ported from a sibling ecosystem's instance; see the provenance note.
> Go PoV on `canvas` (SVG) via the shared harness (`ttt/go/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh canvas`.

## 1. What it does

`20n` nested `<g>` groups around a single rect — one parser frame and one transform push per level.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `canvas.ParseSVG`.
- **Traversal:** not reported for the parse path — the only traversal the analysis reports is
  `SweepNode.print`.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/nested-groups-N.svg` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/canvas--01-nested-groups.md` once run.
