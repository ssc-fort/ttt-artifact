# 04 — framing-cycle  (Go PoV)

> **kind = ttt** — traceable to a finding of the static analysis in
> [`../../results/ttt-analysis.txt`](../../results/ttt-analysis.txt).
> Go PoV on `json-gold` (JSON-LD) via the shared harness (`ttt/go/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh json-gold`.

## 1. What it does

`n` nodes linked in a reference cycle — the shape that needs cycle detection rather than a depth
bound.

## 2. The instance

- **Kind:** cycle probe.
- **Trigger:** `ld.JsonLdProcessor.Expand`.
- **Traversal:** `(*ld.Context).ExpandIri` / `AsMap` / `CompactIri`, reported as triggered traversals on
  `ld.Context` with heap flow.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/framing-cycle-N.jsonld` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/json-gold--04-framing-cycle.md` once run.
