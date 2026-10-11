# 02 — nested-anyof  (Go PoV)

> **kind = ttt** — traceable to a finding of the static analysis in
> [`../../results/ttt-analysis.txt`](../../results/ttt-analysis.txt).
> Go PoV on `jsonschema` (JSON Schema) via the shared harness (`go-ttt/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh jsonschema`.

## 1. What it does

`anyOf` doubling — level `k` references level `k-1` twice — so a schema that grows linearly forces
`2^n` branch evaluations. The same shared-child shape as the YAML alias bomb, in schema form.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `Compiler.Compile + Schema.Validate`.
- **Traversal:** `(*v6.validator).validateRef` and `(*v6.Schema).validate`, both reported as triggered
  traversals over the self-referential `v6.Schema` composites.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/nested-anyof-N.json` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/jsonschema--02-nested-anyof.md` once run.
