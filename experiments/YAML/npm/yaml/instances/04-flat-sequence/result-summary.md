# 04 — flat-sequence  (NPM PoV)

> **kind = ported** — payload shape ported from `experiments/YAML/npm/js-yaml/instances/04-flat-sequence`;
> see `provenance.json`.
> Node PoV on `yaml` (eemeli/yaml) via the shared harness (`ttt/npm/pov-runner.js`): worker-thread
> watchdog, `generate`/`consume` + escalating loop. Run `node pov/main.js` or
> `./run-all-povs-npm.sh "npm/yaml/"`.

## 1. What it does

One flat flow sequence of `n` scalars, `[1,1,…,1]`. Width, no nesting, no anchors.

## 2. The instance

- **Kind:** control, not amplifier.
- **Trigger:** `YAML.parse` (`consume`).
- **Purpose:** hits the same `resolveFlowCollection` traversal as `01-nested-flow-sequence` with
  depth held at 1, so any cost difference between the two is attributable to nesting rather than to
  element count. A sequence also has no uniqueness rule, so — unlike `06-wide-mapping` — width alone
  triggers no membership scan.

## 3. The input

`input/flat-sequence-N.yaml` — g(1..10). The escalating run generates the same family in process,
past the committed levels.

## 4. Outcome

- **Observed:** `timeout` (see `outputs/npm/yaml--04-flat-sequence.md`).
- **No blow-up, as intended.** Reached level 9,202: an 18,405-byte payload parsing in ~13 ms, with
  per-level cost flat across the neighbouring levels. Cost tracks payload size — the parser is doing
  ordinary linear work and the 60 s watchdog simply runs out.

  | level | bytes | one parse |
  | ---: | ---: | ---: |
  | 9,197 | 18,397 | 13.3 ms |
  | 9,198 | 18,399 | 13.8 ms |
  | 9,199 | 18,401 | 14.0 ms |
  | 9,200 | 18,403 | 12.2 ms |
  | 9,201 | 18,405 | 13.1 ms |

  (Times are `ttt/npm/pov-runner.js`'s per-level figures, which are printed in **microseconds** under an
  `ms` label — see caveat 3 in `06-wide-mapping/result-summary.md` — and converted here.)
- **Verdict-collision note:** `timeout` here means "healthy, escalation bounded by the clock", while
  the same one-word verdict on `05-merge-alias-bomb` means "exponential, still running". The verdict
  alone does not separate the two.
