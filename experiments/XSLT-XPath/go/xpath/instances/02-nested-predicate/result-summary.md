# 02 — nested-predicate  (Go PoV)

> **kind = ported** — ported from a sibling ecosystem's instance; see the provenance note.
> Go PoV on `xpath` (XPath) via the shared harness (`ttt/go/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh xpath`.

## 1. What it does

`n` nested predicates — `a[b[b[…]]]` — the predicate arm of the parser recursion.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `xpath.Compile`.
- **Traversal:** the 108 reported traversals are all `<kind>Query.Evaluate`/`Clone`, which run at Select
  time; this PoV compiles only — see the provenance note.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/nested-predicate-N.txt` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/xpath--02-nested-predicate.md` once run.
