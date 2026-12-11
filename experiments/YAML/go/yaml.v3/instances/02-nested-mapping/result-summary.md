# 02 — nested-mapping  (Go PoV)

> **kind = ttt** — traceable to a finding of the static analysis in
> [`../../results/ttt-analysis.txt`](../../results/ttt-analysis.txt).
> Go PoV on `yaml.v3` (YAML) via the shared harness (`ttt/go/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh yaml.v3`.

## 1. What it does

A YAML flow mapping nested `n` deep — `{a: {a: …1…}}` — the mapping arm of the same recursion.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `yaml.Unmarshal`.
- **Traversal:** `(*yaml.v3.decoder).mapping` / `mappingStruct`, both reported as triggered traversals on
  `yaml.v3.Node` with heap flow.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/nested-mapping-N.yaml` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/yaml.v3--02-nested-mapping.md` once run.
