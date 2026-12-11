# 02 — wide-rects  (NPM PoV)

> **kind = manual** — hand-crafted for the net-new SVG format.
> Node PoV on `svgson` via the shared harness (`ttt/npm/pov-runner.js`). Run `node pov/main.js`
> or `./run-all-povs-npm.sh svgson`.

## 1. What it does
Many sibling `<rect>` elements (wide) -> bounded.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** svgson (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RangeError) / out-of-memory / timeout / other error / other.
Verdict recorded in `outputs/npm/svgson--02-wide-rects.md` after running.
