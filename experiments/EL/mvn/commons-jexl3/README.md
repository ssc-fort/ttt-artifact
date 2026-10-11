# experiments/EL/mvn/commons-jexl3 — pipeline wired for commons-jexl3

Mirrors `experiments/poi`. TTT analysis runs once at the root (`results/`); each candidate gets a
folder under `instances/` with its generated input, per-instance analysis, a self-contained PoV, and
a `result-summary.md`. **Target:** `org.apache.commons:commons-jexl3:3.3`.

```
run.sh · run-ttt.sh · run-bench.sh
bench/     Workload + JexlGenerators + JexlWorkloads + Bench
results/   ttt-analysis.txt, findings.json, JEXL-CANDIDATES.md
instances/
  01-nested-parens/          deeply nested ( ) -> parser recursion  (amplifier)
  02-nested-list/            deeply nested list/array literal -> parser recursion  (amplifier)
  03-nested-arithmetic/      right-nested arithmetic -> parser recursion  (amplifier)
  04-flat-arithmetic/        flat left-associative arithmetic -> iterative (discriminator)  (discriminator)
  _controls/                 linear baseline
```

Inputs are plain text (generated with no library, committed under each `input/`). The trigger runs
`commons-jexl3` on each. Prereq: JDK + Maven with Maven Central. Then `./run.sh`. Verdicts in the
`result-summary.md` files are source-derived predictions until a run confirms them.
