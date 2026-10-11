# experiments/Templating/mvn/freemarker — pipeline wired for freemarker

Mirrors `experiments/poi`. TTT analysis runs once at the root (`results/`); each candidate gets a
folder under `instances/` with its generated input, per-instance analysis, a self-contained PoV, and
a `result-summary.md`. **Target:** `org.freemarker:freemarker:2.3.32`.

```
run.sh · run-ttt.sh · run-bench.sh
bench/     Workload + FreemarkerGenerators + FreemarkerWorkloads + Bench
results/   ttt-analysis.txt, findings.json, FREEMARKER-CANDIDATES.md
instances/
  01-nested-directives/      deeply nested <#if> -> template parser recursion  (amplifier)
  02-nested-interpolation/   deeply nested ${(((...)))} -> expression parser recursion  (amplifier)
  03-recursive-macro/        self-recursive macro -> runtime recursion (no depth bound)  (amplifier)
  04-wide-interpolation/     many flat interpolations -> width, not depth (discriminator)  (discriminator)
  _controls/                 linear baseline
```

Inputs are plain text (generated with no library, committed under each `input/`). The trigger runs
`freemarker` on each. Prereq: JDK + Maven with Maven Central. Then `./run.sh`. Verdicts in the
`result-summary.md` files are source-derived predictions until a run confirms them.
