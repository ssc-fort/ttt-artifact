# 06 — wide-mapping  (NPM PoV)

> **kind = manual** — the *cost site* is not a finding of the static analysis, though the composite
> it scans is; see `provenance.json`.
> Node PoV on `yaml` (eemeli/yaml) via the shared harness (`ttt/npm/pov-runner.js`): worker-thread
> watchdog, `generate`/`consume` + escalating loop. Run `node pov/main.js` or
> `./run-all-povs-npm.sh yaml`.

## 1. What it does

One wide block mapping of `n` unique keys, `k0: 0` … `kn-1: n-1`. Width rather than depth, and a
mapping rather than a sequence — no nesting, no anchors, no aliases. Payload shape taken from
`disclosures/yaml/03-duplicate-key-scan/poc/poc.js`.

## 2. The instance

- **Kind:** amplifier — quadratic, not exponential.
- **Trigger:** `YAML.parse` (`consume`).
- **Amplifier:** duplicate-key detection. `mapIncludes` (`compose/util-map-includes.ts:18`) scans
  every pair already composed, once per new key, so cost is Θ(n²/2) with no hash index. See
  `disclosures/yaml/03-duplicate-key-scan/advisory.md`.
- **Why the sibling instances miss it:** `02-nested-flow-mapping` is a mapping but holds one key per
  map, so the membership test runs against an empty array — it reaches the call site without
  exposing the cost; `04-flat-sequence` is wide but a sequence, and a sequence has no uniqueness
  rule to enforce. Width **and** a mapping are both needed, and no other instance in this library
  supplies both.

## 3. The input

`input/wide-mapping-N.yaml` — g(1..10). The escalating run generates the same family in process,
past the committed levels.

## 4. Outcome

- **Observed:** `timeout`, reached level 3,361 — so 3,360 keys, 38,100 bytes, one parse taking
  48 ms. That is the same one-word verdict `03-alias-bomb` and `05-merge-alias-bomb` report, and
  those are exponential. The verdict does not distinguish the two classes.
- **Growth:** `measurements.csv` holds a geometric sweep of the same payload, n doubling to 65,536.
  Times are one `YAML.parse`, node v25.9.0, macOS arm64.

  | keys | bytes | one parse | ×/doubling |
  | ---: | ---: | ---: | ---: |
  | 1,024 | 10 KB | 10.6 ms | — |
  | 2,048 | 22 KB | 28.9 ms | 2.7 |
  | 4,096 | 47 KB | 92 ms | 3.2 |
  | 8,192 | 96 KB | 251 ms | 2.7 |
  | 16,384 | 207 KB | 855 ms | 3.4 |
  | 32,768 | 437 KB | 3.83 s | 4.5 |
  | 65,536 | 895 KB | 22.5 s | 5.9 |

  The ratio crosses 4 only at ~32,768 keys. At n = 65,536 (895 KB) one parse takes 22.5 s,
  consistent with the advisory's 36-43 s at 1,021 KB.
- **Classifier:** `go-ttt -classify measurements.csv -n levels_L -size file_bytes -cost consumed_ms`
  gives `POLYNOMIAL, cost ~ size^1.67` over the points with n ≥ 1024. Below 2.0 because the linear
  parse term still contributes at the low end and because `file_bytes` grows slightly faster than n
  (key names lengthen).

## 5. Three measurement caveats this instance exposes

Recorded here because they affect every PoV, not just this one.

1. **The escalating run never reaches the quadratic regime.** With the harness's `n += 1` schedule
   the 60 s watchdog is spent on 3,360 near-identical parses and stops at 3,360 keys — roughly 20x
   below the width at which the quadratic term takes over. Fitting that curve gives
   `LINEAR, cost ~ size^1.18`. The same payload on a doubling schedule reaches 65,536 keys in 17
   parses and fits `POLYNOMIAL`. The schedule, not the classifier, decides whether the class is
   visible.
2. **Early samples invert the verdict.** Including the warm-up region (n ≤ 128, where times *fall*
   from 1,783 µs to 235 µs as the JIT warms), the fit over all 17 points of the doubling sweep is
   `LINEAR, cost ~ size^0.85`. Any automated fit needs the warm-up excluded.
3. **The trace's time unit is mislabelled.** `ttt/npm/pov-runner.js:96` prints `hrtime.bigint()/1000n` —
   microseconds — under an `ms` label; `ttt/go/escalate/escalate.go:118` does the same with
   `.Microseconds()`. Absolute times in `outputs/` are therefore 1000x too small. Slopes are
   unaffected, so no existing classification changes.
