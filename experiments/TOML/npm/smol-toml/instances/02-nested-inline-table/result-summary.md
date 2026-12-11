# 02 — nested-inline-table  (NPM PoV)

> **kind = ttt** — traceable to the Jelly-backed TTT analysis (`experiments/TOML/npm/smol-toml/results/findings.json`): extractValue / parseInlineTable / parseArray (recursive TOML value parse), reachable from parse.
> Node PoV on `smol-toml` via the shared harness (`ttt/npm/pov-runner.js`). Run `node pov/main.js`
> or `./run-all-povs-npm.sh smol-toml`.

## 1. What it does
Deeply nested TOML inline tables `a = {b = {b = ...}}`: guarded by smol-toml's nesting limit -> TomlError.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** smol-toml (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RangeError) / out-of-memory / timeout / other error / other.
Verdict recorded in `outputs/npm/<pkg>--02-nested-inline-table.md` after running.
