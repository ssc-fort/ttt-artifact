# experiments/Markdown/mvn/commonmark — pipeline wired for commonmark

Mirrors `experiments/poi`. TTT analysis runs once at the root (`results/`); each candidate gets a
folder under `instances/` with its generated input, per-instance analysis, a self-contained PoV, and
a `result-summary.md`. **Target:** `org.commonmark:commonmark:0.28.0`.

```
run.sh · run-ttt.sh · run-bench.sh
bench/     Workload + CommonmarkGenerators + CommonmarkWorkloads + Bench
results/   ttt-analysis.txt, findings.json, COMMONMARK-CANDIDATES.md
instances/
  01-nested-blockquote/      deeply nested blockquote -> block parser recursion  (amplifier)
  02-nested-brackets/        deeply nested [ ] -> inline link parsing backtracking (quadratic)  (amplifier)
  03-nested-emphasis/        many emphasis delimiters -> delimiter-stack processing (quadratic)  (amplifier)
  04-wide-paragraphs/        many flat paragraphs -> width, not depth (discriminator)  (discriminator)
  _controls/                 linear baseline
```

Inputs are plain text (committed under each input/). The trigger runs
`commonmark` on each. Prereq: JDK + Maven with Maven Central. Then `./run.sh`. Verdicts in the
`result-summary.md` files are source-derived predictions until a run confirms them.
