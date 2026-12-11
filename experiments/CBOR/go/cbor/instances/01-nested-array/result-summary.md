# 01 — nested-array  (Go PoV)

> **kind = ttt** — traceable to a finding of the static analysis in
> [`../../results/ttt-analysis.txt`](../../results/ttt-analysis.txt).
> Go PoV on `cbor` (CBOR) via the shared harness (`ttt/go/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh cbor`.

## 1. What it does

`n` nested CBOR `array(1)` items — `0x81` repeated, terminated by `0x00` — one byte per level of
decoder recursion.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `cbor.Unmarshal`.
- **Traversal:** `(*cbor.decoder).parseArrayToSlice` / `parseToValue`, reported as triggered traversals on
  `v2.typeInfo` with heap flow and as input-derived-index buffer traversals.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/nested-array-N.cbor` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/cbor--01-nested-array.md` once run.
