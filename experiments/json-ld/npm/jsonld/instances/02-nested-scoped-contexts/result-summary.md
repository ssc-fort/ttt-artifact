# 02 — nested-scoped-contexts  (NPM PoV)

> **kind = ported** — ported from the Java instance `experiments/json-ld/mvn/titanium-json-ld/instances/02-nested-scoped-contexts`.
> Node PoV on `jsonld` via the shared harness (`ttt/npm/pov-runner.js`): worker-thread watchdog,
> `generate`/`consume` + escalating loop. Run `node pov/main.js` or `./run-all-povs-npm.sh jsonld`.

## 1. What it does
Nested term-scoped node objects under a defined `@context` term -> expansion recursion -> RangeError.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** jsonld (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RangeError) / out-of-memory / timeout / other error / other.
Verdict recorded in `outputs/npm/jsonld--02-nested-scoped-contexts.md` after running.
