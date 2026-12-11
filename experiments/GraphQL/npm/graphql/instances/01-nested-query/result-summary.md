# 01 — nested-query  (NPM PoV)

> **kind = ttt** — traceable to the Jelly-backed TTT analysis (`experiments/GraphQL/npm/graphql/results/findings.json`): Parser.parseSelectionSet / parseValueLiteral / parseList / parseObject (recursive query parse), reachable from parse.
> Node PoV on `graphql` via the shared harness (`ttt/npm/pov-runner.js`): worker-thread watchdog,
> `generate`/`consume` + escalating loop. Run `node pov/main.js` or `./run-all-povs-npm.sh graphql`.

## 1. What it does
Deeply nested selection `query{a{a{...b...}}}` recurses in graphql-js parse -> RangeError.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** graphql (`consume`).

## 3. Outcome

- **Observed:** `stackoverflow`  (see `outputs/npm/graphql--01-nested-query.md`).
- **Note:** graphql-js `parse` is recursive-descent: **nested-query** deeply nests selection sets and **overflows → stackoverflow**. The fragment/directive/cycle instances are parse-only **discriminators** (validation not run) → bounded (**timeout**).
