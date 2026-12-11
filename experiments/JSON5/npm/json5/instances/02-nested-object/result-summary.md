# 02 — nested-object  (NPM PoV)

> **kind = manual** — traceable to json5's recursive-descent parser (parse -> internalize) traversal. Originally traced to the js-callgraph TTT analysis.
> Node PoV on `json5` via the shared harness (`ttt/npm/pov-runner.js`): worker-thread watchdog,
> `generate`/`consume` + escalating loop. Run `node pov/main.js` or `./run-all-povs-npm.sh json5`.

## 1. What it does
Nested objects `{a:{a:...}}` recurse in the json5 parser -> RangeError.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** json5 (`consume`).

## 3. Outcome

- **Observed:** `timeout`  (see `outputs/npm/json5--02-nested-object.md`).
- **Note:** json5's parser is iterative (parses depth 100k without recursing), so nested input does not overflow — **hardened**; bounded (**timeout**). The TTT-found recursive traversal (`internalize`) only fires with a reviver, not on plain `parse`.
