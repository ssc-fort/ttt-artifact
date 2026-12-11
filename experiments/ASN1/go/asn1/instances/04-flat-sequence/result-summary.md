# 04 — flat-sequence  (Go PoV)

> **kind = ported** — ported from a sibling ecosystem's instance; see the provenance note.
> Go PoV on `asn1` (ASN.1 / DER) via the shared harness (`ttt/go/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh asn1`.

## 1. What it does

One DER SEQUENCE with `n` NULL children — width rather than depth, the control for the nesting
instances.

## 2. The instance

- **Kind:** control.
- **Trigger:** `asn1.Unmarshal`.
- **Traversal:** not reported for the decode path — the analysis reports only encoder-side
  recursion (`taggedEncoder.Encode`/`Len`, `multiEncoder.Encode`).
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/flat-sequence-N.der` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/asn1--04-flat-sequence.md` once run.
