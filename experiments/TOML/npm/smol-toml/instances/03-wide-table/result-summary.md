# 03 — wide-table  (NPM PoV)

> **kind = manual** — not traceable to any finding of the static analysis; see `provenance.json`.
> Node PoV on `smol-toml` 1.8.0 via the shared harness (`ttt/npm/pov-runner.js`): worker-thread watchdog,
> `generate`/`consume` + escalating loop. Run `node pov/main.js` or
> `./run-all-povs-npm.sh "npm/smol-toml"`.

## 1. What it does

One flat TOML table of `n` unique keys, `k0 = 0` … `kn-1 = n-1`. Width rather than depth, and no
nesting of any kind. Both sibling instances are depth shapes — `01-nested-array` and
`02-nested-inline-table` — and neither runs the per-key path more than a handful of times.

## 2. The instance

- **Kind:** amplifier — quadratic, not exponential.
- **Trigger:** `toml.parse` (`consume`).
- **Amplifier:** `parseKey` finds the dot separator with `ctx.s.indexOf('.', ctx.p)`
  (`src/struct.ts:97`), which is **not** bounded by `endPtr` even though the slice on the very next
  line is clamped to it. A bare key like `k0` has no dot, so the search runs to the end of the
  document and every key rescans the whole remainder. Θ(n²). A CPU profile of one 2 MB parse puts
  93.8% of samples in `parseKey`.
- **Why the sibling instances miss it:** both are depth shapes with a handful of keys, so `parseKey`
  runs a few times against a short document. The cost needs many keys *and* a long remainder to scan.
- **Control:** the same document with `0.5` values instead of `0` puts a dot on every line, so the
  search ends immediately. 12% larger, ~59x faster — which isolates the cause to the unbounded search
  rather than to key count or document size.

## 3. The input

`input/wide-table-N.toml` — g(1..10). The escalating run generates the same family in process, past
the committed levels.

## 4. Outcome

- **Observed:** `timeout` (see `outputs/npm/smol-toml--03-wide-table.md`), reached level 10,715 —
  a 138 KB payload parsing in ~14.9 ms.
- **Growth:** `measurements.csv` holds a geometric sweep of the same payload, keys doubling to
  262,144, median of 3 parses. Times are one `toml.parse`, real milliseconds.

  | keys | bytes | one parse | ×/doubling |
  | ---: | ---: | ---: | ---: |
  | 8,192 | 104 KB | 9.5 ms | — |
  | 32,768 | 469 KB | 133.4 ms | 3.79 |
  | 65,536 | 961 KB | 514.8 ms | 3.86 |
  | 131,072 | 2.01 MB | 2.13 s | 4.13 |
  | 262,144 | 4.23 MB | 8.96 s | 4.21 |

  Converging on 4x per doubling — quadratic. At 4.23 MB one parse blocks the event loop for nine
  seconds; the control arm at the same key count takes 143 ms.

## 5. Disclosure

Reported as `disclosures/smol-toml/01-unbounded-dot-scan` and **closed by upstream as a duplicate**,
citing commit `99102aa` (2026-09-15), which rewrites `parseKey` as a single-pass state machine and
removes `indexOf` from the key path. Verified: that build is linear (2.34x per doubling, 121 ms at
262,144 keys against 8,957 ms on 1.8.0). The fix is unmerged, untagged and carries no advisory, so
the pinned 1.8.0 measured here — and every release back to 1.0.0 — remains affected.

The finding is distinct from the project's three published DoS advisories, all of which need
malformed or deeply nested input; this document is well-formed and depth 1, so the parser is on its
normal success path throughout. The one control the library ships, `maxDepth` (default 1000), does not
apply.
