# experiments/HOCON/mvn/typesafe-config — pipeline wired for config

Mirrors `experiments/poi`. TTT analysis runs once at the root (`results/`); each candidate gets a
folder under `instances/` with its generated input, per-instance analysis, a self-contained PoV, and
a `result-summary.md`. **Target:** `com.typesafe:config:1.4.3`.

```
run.sh · run-ttt.sh · run-bench.sh
bench/     Workload + HoconGenerators + HoconWorkloads + Bench
results/   ttt-analysis.txt, findings.json, HOCON-CANDIDATES.md
instances/
  01-nested-object/          deeply nested object -> HOCON parser recursion  (amplifier)
  02-nested-array/           deeply nested array -> HOCON parser recursion  (amplifier)
  03-substitution-bomb/      self-referential substitutions -> exponential resolve (billion-laughs)  (amplifier)
  04-substitution-cycle/     substitution cycle -> cycle detection (discriminator)  (discriminator)
  _controls/                 linear baseline
```

Inputs are plain text (generated with no library, committed under each `input/`). The trigger runs
`config` on each. Prereq: JDK + Maven with Maven Central. Then `./run.sh`. Verdicts in the
`result-summary.md` files are source-derived predictions until a run confirms them.
