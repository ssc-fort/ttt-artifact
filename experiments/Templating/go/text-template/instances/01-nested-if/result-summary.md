# 01 — nested-if  (Go PoV)

> **kind = manual** — hand-designed from the TTT model; see the provenance note.
> Go PoV on `text-template` (templating) via the shared harness (`ttt/go/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh text-template`.

## 1. What it does

`n` nested `{{if}}` actions — the Go-syntax counterpart of the jinja2 nested-directives instance.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `template.Template.Parse + Execute`.
- **Traversal:** none triggered — the analysis reports 1 composite and no triggered traversals.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/nested-if-N.tpl` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/text-template--01-nested-if.md` once run.
