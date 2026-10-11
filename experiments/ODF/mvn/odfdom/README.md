# experiments/ODF/mvn/odfdom — pipeline wired for odfdom-java

Mirrors `experiments/poi`. TTT analysis runs once at the root (`results/`); each candidate gets a folder
under `instances/` with its generated ODF package, per-instance analysis, a self-contained PoV, and a
`result-summary.md`. **Target:** `org.odftoolkit:odfdom-java:0.12.0`.

```
run.sh · run-ttt.sh · run-bench.sh
bench/     Workload + OdfdomGenerators + OdfdomWorkloads + Bench
results/   ttt-analysis.txt, findings.json, ODFDOM-CANDIDATES.md
instances/
  01-nested-list/          deeply nested <text:list> -> content DOM parser recursion  (amplifier)
  02-nested-section/       deeply nested <text:section> -> content DOM parser recursion  (amplifier)
  03-nested-span/          deeply nested <text:span> -> content DOM parser recursion  (amplifier)
  04-wide-paragraphs/      many flat <text:p> -> width, not depth (discriminator)  (discriminator)
  _controls/               linear baseline
```

Inputs are committed ODF packages (`.odt` = a ZIP of `mimetype` + `content.xml` +
`META-INF/manifest.xml`), built by pure construction (no library needed). The trigger runs
`odfdom-java` on each. Prereq: JDK + Maven with Maven Central. Then `./run.sh`. Verdicts in the
`result-summary.md` files are source-derived predictions until a run confirms them.
