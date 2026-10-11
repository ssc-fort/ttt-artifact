# 03 — alias-bomb  (Go PoV)

> **kind = ttt** — traceable to a finding of the static analysis in
> [`../../results/ttt-analysis.txt`](../../results/ttt-analysis.txt).
> Go PoV on `yaml.v3` (YAML) via the shared harness (`go-ttt/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh yaml.v3`.

## 1. What it does

The YAML alias bomb (billion laughs): anchor `aN` names `a(N-1)` twice, so expanding `root` costs
`2^n` node visits from a document that grows linearly. This is the aliasing shape TTT is built for —
one child reachable by many parents, with no cycle for cycle detection to catch.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `yaml.Unmarshal`.
- **Traversal:** `(*yaml.v3.decoder).alias`, reported as a triggered traversal on `yaml.v3.Node` with heap
  flow — the alias-expansion edge itself.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/alias-bomb-N.yaml` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/yaml.v3--03-alias-bomb.md` once run.
