# 03 — term-definition-chain  (Go PoV)

> **kind = ttt** — traceable to a finding of the static analysis in
> [`../../results/ttt-analysis.txt`](../../results/ttt-analysis.txt).
> Go PoV on `json-gold` (JSON-LD) via the shared harness (`go-ttt/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh json-gold`.

## 1. What it does

A chain of `n` term definitions where each expands through the next, so resolving one IRI walks
the whole chain.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `ld.JsonLdProcessor.Expand`.
- **Traversal:** `(*ld.Context).ExpandIri` / `AsMap` / `CompactIri`, reported as triggered traversals on
  `ld.Context` with heap flow.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/term-definition-chain-N.jsonld` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/json-gold--03-term-definition-chain.md` once run.
