# 01 — nested-array  (Go PoV)

> **kind = ported** — ported from a sibling ecosystem's instance; see the provenance note.
> Go PoV on `msgpack` (MessagePack) via the shared harness (`ttt/go/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh msgpack`.

## 1. What it does

`n` nested MessagePack `fixarray(1)` items — one byte per level of decoder recursion.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `msgpack.Unmarshal`.
- **Traversal:** none reported — the decoder works through `reflect`, which the static analysis cannot
  follow.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/nested-array-N.msgpack` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/msgpack--01-nested-array.md` once run.
