# 04 — flat-sequence  (Go PoV)

> **kind = ported** — ported from a sibling ecosystem's instance; see the provenance note.
> Go PoV on `yaml.v3` (YAML) via the shared harness (`ttt/go/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh yaml.v3`.

## 1. What it does

A single flat sequence of `n+1` scalars — width rather than depth. The control for the nesting
instances: it allocates without recursing, so it separates a depth guard from an allocation bound.

## 2. The instance

- **Kind:** control.
- **Trigger:** `yaml.Unmarshal`.
- **Traversal:** none specific — this instance is deliberately non-recursive.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/flat-sequence-N.yaml` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/yaml.v3--04-flat-sequence.md` once run.
