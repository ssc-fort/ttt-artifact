# 01 — nested-array  (NPM PoV)

> **kind = manual** — hand-crafted for the net-new PDF format.
> Node PoV on `pdf-lib` via the shared harness (`ttt/npm/pov-runner.js`). Run `node pov/main.js`
> or `./run-all-povs-npm.sh pdf-lib`.

## 1. What it does
A PDF object holding a deeply nested array `[[[...]]]`: pdf-lib's object parser stops at its internal parse limit rather than recursing unboundedly, so this stays bounded (no stack-overflow) — contrast Python's pypdf which overflows.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** pdf-lib (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RangeError) / out-of-memory / timeout / other error / other.
Verdict recorded in `outputs/npm/pdf-lib--01-nested-array.md` after running.
