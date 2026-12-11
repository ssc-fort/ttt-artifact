# 03 — deep-nested  (NPM PoV)

> **kind = ported** — ported from the Java instance `experiments/JSONSchema/mvn/networknt/instances/03-deep-nested`.
> Node PoV on `ajv` via the shared harness (`ttt/npm/pov-runner.js`): worker-thread watchdog,
> `generate`/`consume` + escalating loop. Run `node pov/main.js` or `./run-all-povs-npm.sh ajv`.

## 1. What it does
Deeply nested object `properties` -> ajv compilation recurses per level -> RangeError. (nesting = 25*level, see note above.)

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** ajv (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RangeError) / out-of-memory / timeout / other error / other.
Verdict recorded in `outputs/npm/ajv--03-deep-nested.md` after running.
