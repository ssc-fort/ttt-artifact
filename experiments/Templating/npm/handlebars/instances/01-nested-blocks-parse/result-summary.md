# 01 — nested-blocks-parse  (NPM PoV)

> **kind = ttt** — traceable to the Jelly-backed TTT analysis (`experiments/Templating/npm/handlebars/results/findings.json`): validateAstNode (recursive AST validation, reachable from parse).
> Node PoV on `handlebars` via the shared harness (`ttt/npm/pov-runner.js`): worker-thread watchdog,
> `generate`/`consume` + escalating loop. Run `node pov/main.js` or `./run-all-povs-npm.sh handlebars`.

## 1. What it does
Deeply nested block helpers build a deeply nested AST that drives the recursive AST-validation traversal `validateAstNode`, reached from `Handlebars.parse`.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** handlebars (`consume`).

## 3. Outcome

- **Observed:** `timeout`  (see `outputs/npm/handlebars--01-nested-blocks-parse.md`).
- **Note:** introduced with the Jelly call-graph backend; it has no counterpart in the earlier
  js-callgraph-backed npm arm, so there are no committed `input/` samples yet — re-run the PoV to
  produce them.
