# experiments/Templating/mvn/handlebars — pipeline wired for handlebars

Mirrors `experiments/poi`. TTT analysis runs once at the root (`results/`); each candidate gets a
folder under `instances/` with its generated input, per-instance analysis, a self-contained PoV, and
a `result-summary.md`. **Target:** `com.github.jknack:handlebars:4.3.1`.

```
run.sh · run-ttt.sh · run-bench.sh
bench/     Workload + HandlebarsGenerators + HandlebarsWorkloads + Bench
results/   ttt-analysis.txt, findings.json, HANDLEBARS-CANDIDATES.md
instances/
  01-nested-if/              deeply nested {{#if}} -> template parser recursion  (amplifier)
  02-nested-each/            deeply nested {{#each}} -> template parser recursion  (amplifier)
  03-nested-subexpression/   deeply nested (subexpressions) -> parser recursion  (amplifier)
  04-wide-mustache/          many flat {{a}} -> width, not depth (discriminator)  (discriminator)
  _controls/                 linear baseline
```

Inputs are plain text (generated with no library, committed under each `input/`). The trigger runs
`handlebars` on each. Prereq: JDK + Maven with Maven Central. Then `./run.sh`. Verdicts in the
`result-summary.md` files are source-derived predictions until a run confirms them.
