# 04 — flat-array  (Go PoV)

> **kind = ported** — ported from a sibling ecosystem's instance; see the provenance note.
> Go PoV on `cbor` (CBOR) via the shared harness (`go-ttt/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh cbor`.

## 1. What it does

A single flat CBOR array of `n` items, `n` capped at 23 where the length stops being immediate.
Width rather than depth — the control for the nesting instances.

## 2. The instance

- **Kind:** control.
- **Trigger:** `cbor.Unmarshal`.
- **Traversal:** none specific — deliberately non-recursive.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/flat-array-N.cbor` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/cbor--04-flat-array.md` once run.
