# 03 — directive-overload  (NPM PoV)

> **kind = ttt** — traceable to the Jelly-backed TTT analysis (`experiments/GraphQL/npm/graphql/results/findings.json`): Parser.parseSelectionSet / parseValueLiteral / parseList / parseObject (recursive query parse), reachable from parse.
> Node PoV on `graphql` via the shared harness (`ttt/npm/pov-runner.js`): worker-thread watchdog,
> `generate`/`consume` + escalating loop. Run `node pov/main.js` or `./run-all-povs-npm.sh graphql`.

## 1. What it does
Many directives on one field (wide, not deep).

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** graphql (`consume`).

## 3. Outcome

- **Observed:** `timeout`  (see `outputs/npm/graphql--03-directive-overload.md`).
- **Note:** graphql-js `parse` is recursive-descent: **nested-query** deeply nests selection sets and **overflows → stackoverflow**. The fragment/directive/cycle instances are parse-only **discriminators** (validation not run) → bounded (**timeout**).
