# experiments/EL/mvn/ognl — pipeline wired for ognl

Mirrors `experiments/poi`. TTT analysis runs once at the root (`results/`); each candidate gets a
folder under `instances/` with its generated input, per-instance analysis, a self-contained PoV, and
a `result-summary.md`. **Target:** `ognl:ognl:3.4.6`.

> NOTE: `org.apache.commons:commons-ognl` (requested) has no Maven Central release (only an unreleased 4.0-SNAPSHOT), so this experiment targets the maintained `ognl:ognl` (package `ognl`).

```
run.sh · run-ttt.sh · run-bench.sh
bench/     Workload + OgnlGenerators + OgnlWorkloads + Bench
results/   ttt-analysis.txt, findings.json, OGNL-CANDIDATES.md
instances/
  01-nested-parens/          deeply nested ( ) -> parser recursion  (amplifier)
  02-nested-list/            deeply nested list/array literal -> parser recursion  (amplifier)
  03-nested-arithmetic/      right-nested arithmetic -> parser recursion  (amplifier)
  04-flat-arithmetic/        flat left-associative arithmetic -> iterative (discriminator)  (discriminator)
  _controls/                 linear baseline
```

Inputs are plain text (generated with no library, committed under each `input/`). The trigger runs
`ognl` on each. Prereq: JDK + Maven with Maven Central. Then `./run.sh`. Verdicts in the
`result-summary.md` files are source-derived predictions until a run confirms them.
