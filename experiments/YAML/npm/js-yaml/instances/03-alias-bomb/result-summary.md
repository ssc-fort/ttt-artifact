# 03 — alias-bomb  (NPM PoV)

> **kind = ttt** — traceable to a traversal in `experiments/YAML/npm/js-yaml/results/ttt-analysis.txt`.
> Node PoV on `js-yaml` via the shared harness (`ttt/npm/pov-runner.js`): worker-thread watchdog,
> `generate`/`consume` + escalating loop. Run `node pov/main.js` or `./run-all-povs-npm.sh js-yaml`.

## 1. What it does
YAML anchor/alias bomb: a polynomial-size doc whose aliases expand combinatorially (or is rejected by js-yaml's alias limit).

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** js-yaml (`consume`).

## 3. Outcome

- **Observed:** `other error (YAMLException)`  (see `outputs/npm/js-yaml--03-alias-bomb.md`).
- **Note:** js-yaml enforces a built-in nesting-depth / alias guard (throws `YAMLException`), so deep input is rejected rather than overflowing — the DoS is prevented by design; the escalation is bounded (**timeout**). A default-filter case (cf. filters.md).
