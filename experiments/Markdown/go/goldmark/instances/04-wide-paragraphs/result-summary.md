# 04 — wide-paragraphs  (Go PoV)

> **kind = ported** — ported from a sibling ecosystem's instance; see the provenance note.
> Go PoV on `goldmark` (Markdown) via the shared harness (`go-ttt/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh goldmark`.

## 1. What it does

`n` sibling paragraphs — width rather than depth. The control for the nesting instances: many
blocks, no nesting.

## 2. The instance

- **Kind:** control.
- **Trigger:** `goldmark.Markdown.Convert`.
- **Traversal:** none specific — deliberately non-recursive.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/wide-paragraphs-N.md` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/goldmark--04-wide-paragraphs.md` once run.
