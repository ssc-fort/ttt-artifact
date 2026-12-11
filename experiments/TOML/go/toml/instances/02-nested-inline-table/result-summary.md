# 02 — nested-inline-table  (Go PoV)

> **kind = ttt** — traceable to a finding of the static analysis in
> [`../../results/ttt-analysis.txt`](../../results/ttt-analysis.txt).
> Go PoV on `toml` (TOML) via the shared harness (`ttt/go/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh toml`.

## 1. What it does

A TOML inline table nested `n` deep — `a = {b={b={…1…}}}` — driving the map/struct arm of the same
decoder recursion.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `toml.Unmarshal`.
- **Traversal:** `(*toml.MetaData).unifyMap` / `unifyStruct`, reported as triggered input-derived-index
  recursion at `decode.go:366` and `330`.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/nested-inline-table-N.toml` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/toml--02-nested-inline-table.md` once run.
