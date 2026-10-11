# experiments/Templating/mvn/velocity — pipeline wired for velocity-engine-core

Mirrors `experiments/poi`. TTT analysis runs once at the root (`results/`); each candidate gets a
folder under `instances/` with its generated input, per-instance analysis, a self-contained PoV, and
a `result-summary.md`. **Target:** `org.apache.velocity:velocity-engine-core:2.3`.

```
run.sh · run-ttt.sh · run-bench.sh
bench/     Workload + VelocityGenerators + VelocityWorkloads + Bench
results/   ttt-analysis.txt, findings.json, VELOCITY-CANDIDATES.md
instances/
  01-nested-if/              deeply nested #if -> template parser recursion  (amplifier)
  02-nested-foreach/         deeply nested #foreach -> template parser recursion  (amplifier)
  03-nested-parens/          deeply nested ( ) in a condition -> expression parser recursion  (amplifier)
  04-recursive-macro/        self-recursive #macro -> velocimacro.max.depth cap (discriminator)  (discriminator)
  _controls/                 linear baseline
```

Inputs are plain text (generated with no library, committed under each `input/`). The trigger runs
`velocity-engine-core` on each. Prereq: JDK + Maven with Maven Central. Then `./run.sh`. Verdicts in the
`result-summary.md` files are source-derived predictions until a run confirms them.
