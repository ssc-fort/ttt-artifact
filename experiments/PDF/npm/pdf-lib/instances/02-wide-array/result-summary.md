# 02 — wide-array  (NPM PoV)

> **kind = manual** — hand-crafted for the net-new PDF format.
> Node PoV on `pdf-lib` via the shared harness (`ttt/npm/pov-runner.js`). Run `node pov/main.js`
> or `./run-all-povs-npm.sh pdf-lib`.

## 1. What it does
A PDF object holding one flat array of N zeros (wide) -> bounded.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** pdf-lib (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RangeError) / out-of-memory / timeout / other error / other.
Verdict recorded in `outputs/npm/pdf-lib--02-wide-array.md` after running.
