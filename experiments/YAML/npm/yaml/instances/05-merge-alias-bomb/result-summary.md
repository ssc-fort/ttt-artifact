# 05 — merge-alias-bomb  (NPM PoV)

> **kind = ttt** — traceable to `addMergeToJSMap` / `mergeValue` in
> `experiments/YAML/npm/yaml/results/ttt-analysis.txt`, both reported recursive and reachable from
> `parse`. The payload shape itself was hand-derived from the library source and predates that run;
> see `provenance.json`.
> Node PoV on `yaml` (eemeli/yaml) via the shared harness (`ttt/npm/pov-runner.js`): worker-thread
> watchdog, `generate`/`consume` + escalating loop. Run `node pov/main.js` or
> `./run-all-povs-npm.sh "npm/yaml/"`.

## 1. What it does

A `%YAML 1.1` document with a merge-key chain that doubles per level:
`a0: &a0 {k0: v, k1: v, k2: v, k3: v}`, then `ai: &ai {<<: [*a(i-1), *a(i-1)]}`. Linear in bytes
(~29 B per level), 2ⁿ merge resolutions.

The `%YAML 1.1` directive is attacker-supplied and activates the merge tag on its own — **no caller
opt-in**. Neither `merge: false` nor `version: '1.2'` suppresses it.

## 2. The instance

- **Kind:** amplifier — exponential, unguarded.
- **Trigger:** `YAML.parse` (`consume`).
- **Traversal:** `addPairToJSMap → addMergeToJSMap → mergeValue`
  (`schema/yaml-1.1/merge.js`), confirmed recursive and triggered from entry
  `parse` / `parseAllDocuments` by the Jelly TTT run.
- **Amplifier:** `mergeValue` resolves a merge source with `Alias.resolve()` — which returns the
  node — instead of `Alias.toJS()`. That bypasses the `maxAliasCount` counter **and** the
  `ctx.anchors` result memo in one step, so each level re-resolves both children from scratch.

## 3. The input

`input/merge-alias-bomb-N.yaml` — g(1..10). The escalating run generates the same family in process,
past the committed levels.

## 4. Outcome

- **Observed:** `timeout` (see `outputs/npm/yaml--05-merge-alias-bomb.md`) — but this is a time
  blow-out, not a healthy run that ran out of clock.
- **Growth: clean 2ⁿ.** Per-level parse cost from the escalating run, node v25.9.0, macOS arm64:

  | level | bytes | one parse | ×/level |
  | ---: | ---: | ---: | ---: |
  | 21 | 593 | 1.10 s | — |
  | 22 | 622 | 2.13 s | 1.94 |
  | 23 | 651 | 4.28 s | 2.01 |
  | 24 | 680 | 8.56 s | 2.00 |
  | 25 | 709 | 17.19 s | 2.01 |

  (Per-level figures are printed in **microseconds** under an `ms` label — caveat 3 in
  `06-wide-mapping/result-summary.md` — and converted here.)

  29 more bytes doubles the work. The attacker picks the level; the disclosure puts n = 35 at roughly
  five hours from under 1 KB.
- **No ceiling.** Output stays ~1 KB, so nothing allocates and there is no OOM to stop it — which is
  why this reports `timeout` rather than `out-of-memory`, and why the verdict understates it.
- **Contrast with `03-alias-bomb`:** the same alias topology through the *non-merge* path is rejected
  at level 5 by `maxAliasCount`. Merge bypasses that counter. The pair is the evidence that the guard
  is silent on this input rather than absent.

## 5. Disclosure

Reported 2026-09-10 as `disclosures/yaml/02-merge-alias-expansion`, CVSS 7.5, deadline 2026-10-25.
Root cause shared with `disclosures/yaml/01-merge-cycle-recursion` (one line in
`schema/yaml-1.1/merge.ts`); upstream #694 has the root cause but its flat 500-alias repro shows only
linear work and never reaches the exponential cost.
