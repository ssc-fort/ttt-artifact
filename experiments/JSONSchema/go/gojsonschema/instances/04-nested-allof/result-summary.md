# 04 — nested-allof  (Go PoV)

> **kind = ttt** — traceable to a finding of the static analysis in
> [`../../results/ttt-analysis.txt`](../../results/ttt-analysis.txt).
> Go PoV on `gojsonschema` (JSON Schema) via the shared harness (`ttt/go/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh gojsonschema`.

## 1. What it does

`allOf` doubling against a valid instance, so no branch can be short-circuited.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `gojsonschema.Validate`.
- **Traversal:** `(*gojsonschema.Schema).parseReference` on `subSchema`, reported as a triggered traversal
  with heap flow.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/nested-allof-N.json` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/gojsonschema--04-nested-allof.md` once run.
