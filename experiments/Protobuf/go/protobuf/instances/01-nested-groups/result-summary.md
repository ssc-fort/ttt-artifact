# 01 — nested-groups  (Go PoV)

> **kind = ported** — ported from a sibling ecosystem's instance; see the provenance note.
> Go PoV on `protobuf` (Protocol Buffers) via the shared harness (`go-ttt/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh protobuf`.

## 1. What it does

`200n` nested `START_GROUP` tags followed by their `END_GROUP` tags — the CVE-2024-7254 shape.
Expect a depth guard by default, as in the mvn/pypi/npm Protobuf rows.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `proto.Unmarshal`.
- **Traversal:** not reported for the wire decoder — the analysis reports `protogen`/`filedesc` descriptor
  resolution, `protojson`, and the `testing/protopack` helper.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/nested-groups-N.pb` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/protobuf--01-nested-groups.md` once run.
