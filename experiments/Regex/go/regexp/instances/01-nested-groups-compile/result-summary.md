# 01 — nested-groups-compile  (Go PoV)

> **kind = ported** — ported from a sibling ecosystem's instance; see the provenance note.
> Go PoV on `regexp` (regular expressions) via the shared harness (`go-ttt/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh regexp`.

## 1. What it does

The same nested-group pattern against Go's stdlib RE2 engine — linear-time by construction and
size-capped. This is the safe-engine control, mirroring re2j against Python's `re`.

## 2. The instance

- **Kind:** control (safe engine).
- **Trigger:** `regexp.Compile`.
- **Traversal:** only 2 triggers reported, both buffer traversals in the parser.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/nested-groups-compile-N.txt` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/regexp--01-nested-groups-compile.md` once run.
