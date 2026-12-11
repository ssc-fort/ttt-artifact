# 01 — nested-groups-compile  (Go PoV)

> **kind = ttt** — traceable to a finding of the static analysis in
> [`../../results/ttt-analysis.txt`](../../results/ttt-analysis.txt).
> Go PoV on `regexp2` (regular expressions) via the shared harness (`ttt/go/escalate`): generate g(n), consume,
> one line per level until the consumer dies or the 4 GB watchdog fires.
> Run `cd pov && go run .`, or `./run-all-povs-go.sh regexp2`.

## 1. What it does

A pattern of `n` nested groups — `(((…a…)))`. The regex *pattern* is the structured input and the
compiler is the consumer; catastrophic backtracking is deliberately out of scope as a different DoS
class.

## 2. The instance

- **Kind:** amplifier.
- **Trigger:** `regexp2.Compile`.
- **Traversal:** `(*syntax.RegexNode).ComputeMinLength` and the `syntax.CharSet` recursion, reported as
  triggered traversals over the parsed pattern tree.
- **Provenance:** see [`provenance.json`](provenance.json).

## 3. The input

`input/nested-groups-compile-N.txt` — g(1..10), regenerated with `cd pov && go run . -emit ../input`. The escalating
run generates the same family in process, past the committed levels.

## 4. Outcome

Classified by `run-all-povs-go.sh` as stackoverflow / out-of-memory (including a watchdog abort) /
timeout / other error / other. The verdict is recorded in `outputs/go/regexp2--01-nested-groups-compile.md` once run.
