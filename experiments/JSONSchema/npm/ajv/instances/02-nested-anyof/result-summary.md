# 02 — nested-anyof  (NPM PoV)

> **kind = ported** — ported from the Java instance `experiments/JSONSchema/mvn/networknt/instances/02-nested-anyof`.
> Node PoV on `ajv` via the shared harness (`ttt/npm/pov-runner.js`): worker-thread watchdog,
> `generate`/`consume` + escalating loop. Run `node pov/main.js` or `./run-all-povs-npm.sh ajv`.

## 1. What it does
Deeply nested `anyOf` subschemas -> ajv schema compilation recurses -> RangeError. (nesting = 25*level: ajv recompiles the whole schema each level, so we escalate faster to reach the recursion limit promptly.)

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** ajv (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RangeError) / out-of-memory / timeout / other error / other.
Verdict recorded in `outputs/npm/ajv--02-nested-anyof.md` after running.
