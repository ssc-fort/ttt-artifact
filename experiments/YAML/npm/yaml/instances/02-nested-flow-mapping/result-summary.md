# 02 — nested-flow-mapping  (NPM PoV)

> **kind = ported** — payload shape ported from `experiments/YAML/npm/js-yaml/instances/02-nested-flow-mapping`;
> see `provenance.json`. The later TTT run (`experiments/YAML/npm/yaml/results/ttt-analysis.txt`)
> independently confirms the matching traversal.
> Node PoV on `yaml` (eemeli/yaml) via the shared harness (`ttt/npm/pov-runner.js`): worker-thread
> watchdog, `generate`/`consume` + escalating loop. Run `node pov/main.js` or
> `./run-all-povs-npm.sh "npm/yaml/"`.

## 1. What it does

Nested flow mappings `{a: {a: … 1 …}}` at depth `n` — the mapping counterpart of
`01-nested-flow-sequence`, one key per map.

## 2. The instance

- **Kind:** amplifier — depth, linear payload.
- **Trigger:** `YAML.parse` (`consume`).
- **Traversal:** `composeNode → composeCollection → resolveCollection → resolveFlowCollection`
  (`compose/resolve-flow-collection.js:145` — the mapping arm, against `:94` for the sequence arm in
  01). Reported by the Jelly TTT run as a confirmed recursive traversal triggered from entry
  `parse` / `parseAllDocuments`.

## 3. The input

`input/nested-flow-mapping-N.yaml` — g(1..10). The escalating run generates the same family in
process, past the committed levels.

## 4. Outcome

- **Observed:** `stackoverflow` (see `outputs/npm/yaml--02-nested-flow-mapping.md`).
- **Mechanism:** identical to 01 — the stack is exhausted at depth 1,446 (earlier than the sequence
  arm, since a mapping level costs more frames), and `Composer.onError` wraps the `RangeError` in a
  `YAMLParseError` carrying `Maximum call stack size exceeded`, so escalation continues. Reached
  level 7,213 before the watchdog fired.
- **Relation to 06-wide-mapping:** this instance reaches the duplicate-key call site `mapIncludes`
  but holds **one key per map**, so the membership test always runs against an empty array and the
  Θ(n²) scan never shows. `06-wide-mapping` supplies the width at that same call site.
