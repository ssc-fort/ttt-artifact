# 01 — nested-array  (NPM PoV)

> **kind = ttt** — traceable to the Jelly-backed TTT analysis (`experiments/TOML/npm/smol-toml/results/findings.json`): extractValue / parseInlineTable / parseArray (recursive TOML value parse), reachable from parse.
> Node PoV on `smol-toml` via the shared harness (`ttt/npm/pov-runner.js`). Run `node pov/main.js`
> or `./run-all-povs-npm.sh smol-toml`.

## 1. What it does
Deeply nested TOML arrays `a = [[[...]]]`: smol-toml enforces a nesting limit -> TomlError (precondition) rather than an unbounded recursion.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** smol-toml (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RangeError) / out-of-memory / timeout / other error / other.
Verdict recorded in `outputs/npm/<pkg>--01-nested-array.md` after running.
