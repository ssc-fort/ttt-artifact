# 01 — nested-groups  (NPM PoV)

> **kind = manual** — hand-crafted for the net-new SVG format.
> Node PoV on `svgson` via the shared harness (`ttt/npm/pov-runner.js`). Run `node pov/main.js`
> or `./run-all-povs-npm.sh svgson`.

## 1. What it does
Deeply nested `<g>` groups: svgson's parser is sax-based / iterative, so this stays bounded (no stack-overflow) — the JS SVG parser resists the nesting DoS that overflows Python's svgelements.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** svgson (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RangeError) / out-of-memory / timeout / other error / other.
Verdict recorded in `outputs/npm/svgson--01-nested-groups.md` after running.
