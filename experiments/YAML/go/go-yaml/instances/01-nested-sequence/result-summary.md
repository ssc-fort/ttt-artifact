# 01 — nested-sequence  (Go PoV)

> **kind = ttt** — traceable to a finding of the static analysis in
> [`../../results/ttt-analysis.txt`](../../results/ttt-analysis.txt).
> Go PoV on `go-yaml` (YAML) via the shared harness (`go-ttt/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh go-yaml`.

## 1. What it does

A YAML flow sequence nested `n` deep. yaml.v3 stops this at its default 10,000-level depth
limit — this instance measures whether goccy ships the same bound.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `yaml.Unmarshal`.
- **Traversal:** `(*goccy.Decoder).decodeArray` / `decodeMap` and siblings, reported as triggered traversals
  on `ast.Node` with heap flow (202 triggers, 5 composites).
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/nested-sequence-N.yaml` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/go-yaml--01-nested-sequence.md` once run.
