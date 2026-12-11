# 01 — nested-blockquote  (NPM PoV)

> **kind = ttt** — traceable to the Jelly-backed TTT analysis (`experiments/Markdown/npm/marked/results/findings.json`): blockquote / list / emStrong / link / reflink (recursive block & inline lexing), reachable from lex.
> Node PoV on `marked` via the shared harness (`ttt/npm/pov-runner.js`): worker-thread watchdog,
> `generate`/`consume` + escalating loop. Run `node pov/main.js` or `./run-all-povs-npm.sh marked`.

## 1. What it does
Deeply nested blockquotes recurse in marked's block lexer.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** marked (`consume`).

## 3. Outcome

- **Observed:** `timeout`  (see `outputs/npm/marked--01-nested-blockquote.md`).
- **Note:** marked's block/inline lexer recurses; a **one-shot** deeply nested input RangeErrors (~depth 5000), but `marked.parse` is slow, so the escalating harness reaches the 60 s watchdog before the crash depth (recorded **timeout**). Real DoS confirmed out-of-band.
