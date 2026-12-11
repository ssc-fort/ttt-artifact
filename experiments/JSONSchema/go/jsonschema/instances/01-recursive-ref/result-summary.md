# 01 — recursive-ref  (Go PoV)

> **kind = ttt** — traceable to a finding of the static analysis in
> [`../../results/ttt-analysis.txt`](../../results/ttt-analysis.txt).
> Go PoV on `jsonschema` (JSON Schema) via the shared harness (`ttt/go/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh jsonschema`.

## 1. What it does

A self-referential `$ref` schema — `node` whose `next` is a `node` — against an instance nested
`n` deep, so the validator follows the reference once per level.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `Compiler.Compile + Schema.Validate`.
- **Traversal:** `(*v6.validator).validateRef`, reported as a triggered traversal on `v6.Schema` with heap
  flow, over the self-referential `v6.Schema` composites the analysis found.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/recursive-ref-N.json` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/jsonschema--01-recursive-ref.md` once run.
