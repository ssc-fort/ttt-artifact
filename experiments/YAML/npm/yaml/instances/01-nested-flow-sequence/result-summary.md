# 01 — nested-flow-sequence  (NPM PoV)

> **kind = ported** — payload shape ported from `experiments/YAML/npm/js-yaml/instances/01-nested-flow-sequence`;
> see `provenance.json`. The later TTT run (`experiments/YAML/npm/yaml/results/ttt-analysis.txt`)
> independently confirms the matching traversal.
> Node PoV on `yaml` (eemeli/yaml) via the shared harness (`ttt/npm/pov-runner.js`): worker-thread
> watchdog, `generate`/`consume` + escalating loop. Run `node pov/main.js` or
> `./run-all-povs-npm.sh "npm/yaml/"`.

## 1. What it does

Nested flow sequences `[[[…]]]` at depth `n` — the classic recursive-descent depth payload, no
anchors or aliases.

## 2. The instance

- **Kind:** amplifier — depth, linear payload.
- **Trigger:** `YAML.parse` (`consume`).
- **Traversal:** `composeNode → composeCollection → resolveCollection → resolveFlowCollection`
  (`compose/resolve-flow-collection.js:94`), one JS frame group per nesting level. Reported by the
  Jelly TTT run as a confirmed recursive traversal triggered from entry `parse` / `parseAllDocuments`.

## 3. The input

`input/nested-flow-sequence-N.yaml` — g(1..10). The escalating run generates the same family in
process, past the committed levels.

## 4. Outcome

- **Observed:** `stackoverflow` (see `outputs/npm/yaml--01-nested-flow-sequence.md`).
- **Mechanism:** the V8 stack is exhausted at depth 1,633, but eemeli/yaml does **not** propagate the
  `RangeError` — `Composer.onError` (`compose/composer.js:70`) converts it into a `YAMLParseError`
  carrying the text `Maximum call stack size exceeded`. The loop therefore keeps escalating past the
  overflow and ran to level 10,274 before the watchdog fired.
- **Classifier note:** the verdict is `stackoverflow` because the runner keys on the
  `Maximum call stack size exceeded` substring, which survives inside the wrapped `YAMLParseError`.
  The end line is `note: … earlier level(s) consumed cleanly`, not `other error:`, so the crash
  marker rather than the exception type decides the classification here.
- **Comparison:** `04-flat-sequence` is the width control — the same collection type with no nesting
  never overflows, which isolates depth as the cause.
