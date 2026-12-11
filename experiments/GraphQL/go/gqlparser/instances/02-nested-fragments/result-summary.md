# 02 — nested-fragments  (Go PoV)

> **kind = ported** — ported from a sibling ecosystem's instance; see the provenance note.
> Go PoV on `gqlparser` (GraphQL) via the shared harness (`ttt/go/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh gqlparser`.

## 1. What it does

Fragment doubling — `FN` spreads `F(N-1)` twice — so a linear document expands to `2^n` selections
when a consumer resolves fragments. The GraphQL form of the alias bomb.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `parser.ParseQuery`.
- **Traversal:** not reported for the parse path — the analysis reports only `ast.Type`/`ast.Value` printer
  methods and the formatter.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/nested-fragments-N.graphql` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/gqlparser--02-nested-fragments.md` once run.
