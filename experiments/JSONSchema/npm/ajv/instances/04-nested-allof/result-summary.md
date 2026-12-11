# 04 — nested-allof  (NPM PoV)

> **kind = ported** — ported from the Java instance `experiments/JSONSchema/mvn/networknt/instances/05-nested-allof`.
> Node PoV on `ajv` via the shared harness (`ttt/npm/pov-runner.js`): worker-thread watchdog,
> `generate`/`consume` + escalating loop. Run `node pov/main.js` or `./run-all-povs-npm.sh ajv`.

## 1. What it does
Deeply nested `allOf` subschemas -> ajv compilation recurses -> RangeError.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** ajv (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RangeError) / out-of-memory / timeout / other error / other.
Verdict recorded in `outputs/npm/ajv--04-nested-allof.md` after running.
