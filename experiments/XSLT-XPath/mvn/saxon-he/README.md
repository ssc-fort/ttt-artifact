# experiments/XSLT-XPath/mvn/saxon-he — pipeline wired for Saxon-HE

Mirrors `experiments/poi`. TTT analysis runs once at the root (`results/`); each candidate gets a
folder under `instances/` with its generated input, per-instance analysis, a self-contained PoV, and
a `result-summary.md`. **Target:** `net.sf.saxon:Saxon-HE:12.5`.

```
run.sh · run-ttt.sh · run-bench.sh
bench/     Workload + SaxonGenerators + SaxonWorkloads + Bench
results/   ttt-analysis.txt, findings.json, SAXON-CANDIDATES.md
instances/
  01-nested-parens/          deeply nested ( ) -> XPath parser recursion  (amplifier)
  02-nested-predicate/       deeply nested predicates a[a[...]] -> XPath parser recursion  (amplifier)
  03-nested-arithmetic/      right-nested arithmetic -> XPath parser recursion  (amplifier)
  04-flat-arithmetic/        flat left-associative arithmetic -> iterative (discriminator)  (discriminator)
  _controls/                 linear baseline
```

Inputs are plain text (committed under each input/). The trigger runs
`Saxon-HE` on each. Prereq: JDK + Maven with Maven Central. Then `./run.sh`. Verdicts in the
`result-summary.md` files are source-derived predictions until a run confirms them.
