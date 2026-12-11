# 03 — big-length-string  (Go PoV)

> **kind = ported** — ported from a sibling ecosystem's instance; see the provenance note.
> Go PoV on `cbor` (CBOR) via the shared harness (`ttt/go/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh cbor`.

## 1. What it does

A CBOR byte string whose 8-byte declared length is enormous while only two bytes of payload
follow. Tests whether the decoder allocates on the declared length before reading it — the
length-declaration attack rather than a traversal.

## 2. The instance

- **Kind:** allocation probe.
- **Trigger:** `cbor.Unmarshal`.
- **Traversal:** none — this is an allocation guard test, not a recursion.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/big-length-string-N.cbor` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/cbor--03-big-length-string.md` once run.
