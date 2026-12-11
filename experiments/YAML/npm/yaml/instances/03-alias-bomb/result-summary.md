# 03 — alias-bomb  (NPM PoV)

> **kind = ported** — payload shape ported from `experiments/YAML/npm/js-yaml/instances/03-alias-bomb`;
> see `provenance.json`. The later TTT run (`experiments/YAML/npm/yaml/results/ttt-analysis.txt`)
> independently confirms the matching traversal.
> Node PoV on `yaml` (eemeli/yaml) via the shared harness (`ttt/npm/pov-runner.js`): worker-thread
> watchdog, `generate`/`consume` + escalating loop. Run `node pov/main.js` or
> `./run-all-povs-npm.sh "npm/yaml/"`.

## 1. What it does

Classic YAML anchor/alias bomb: `a0: &a0 [x]`, then `ai: &ai [*a(i-1), *a(i-1)]` for `i = 1..n-1`,
and `root: *a(n-1)`. Linear in bytes, 2ⁿ nodes on expansion.

> The js-yaml original had `L.join('\n')` written inside a non-template string, so it emitted a
> literal backslash-n and produced a one-line document that never parsed. Fixed in this port.

## 2. The instance

- **Kind:** amplifier — exponential on expansion, if unguarded.
- **Trigger:** `YAML.parse` (`consume`).
- **Traversal:** `Document.toJS → toJS → addPairToJSMap → Alias.toJSON` (`nodes/Alias.js:76`), plus
  `resolveFlowCollection` during compose. Reported by the Jelly TTT run as confirmed recursive
  traversals triggered from entry `parse` / `parseAllDocuments`.

## 3. The input

`input/alias-bomb-N.yaml` — g(1..10). The escalating run generates the same family in process, past
the committed levels.

## 4. Outcome

- **Observed:** `timeout` (see `outputs/npm/yaml--03-alias-bomb.md`).
- **Guarded by design.** From level 5 onward every consume throws
  `ReferenceError: Excessive alias count indicates a resource exhaustion attack` from
  `Alias.toJSON` — eemeli/yaml's `maxAliasCount` limit (default 100) fires before any expansion
  work is done. Levels 1–4 consume cleanly, so the end line is `note:`, not `other error:`, and the
  verdict stays `timeout`.
- **Escalation is therefore vacuous past level 4:** the loop reached 2,390, but every level beyond 4
  was rejected in constant time. A **default-filter case** (cf. `filters.md`) — the same class that
  js-yaml reports via `YAMLException`.
- **Contrast with `05-merge-alias-bomb`:** merge keys resolve via `Alias.resolve()` rather than
  `Alias.toJS()` and so bypass this very counter. Same alias topology, opposite outcome — that pair
  is the point of having both instances.
