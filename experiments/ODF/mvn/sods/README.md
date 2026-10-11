# experiments/ODF/mvn/sods — pipeline wired for SODS

Mirrors `experiments/poi`. TTT analysis runs once at the root (`results/`); each candidate gets a folder
under `instances/` with its generated ODF package, per-instance analysis, a self-contained PoV, and a
`result-summary.md`. **Target:** `com.github.miachm.sods:SODS:1.10.1`.

> SODS expands run-length attributes (`table:number-columns-repeated`, `table:number-rows-repeated`) into real cells while reading, so a tiny document can declare a huge grid -> eager allocation -> OOM.

```
run.sh · run-ttt.sh · run-bench.sh
bench/     Workload + SodsGenerators + SodsWorkloads + Bench
results/   ttt-analysis.txt, findings.json, SODS-CANDIDATES.md
instances/
  01-columns-repeated/     table:number-columns-repeated=N -> eager cell expansion (OOM)  (amplifier)
  02-rows-repeated/        table:number-rows-repeated=N -> eager row expansion (OOM)  (amplifier)
  03-repeated-area/        rows-repeated x columns-repeated -> N*N cells (OOM)  (amplifier)
  04-flat-rows/            n real rows (no run-length) -> width, not a bomb (discriminator)  (discriminator)
  _controls/               linear baseline
```

Inputs are committed ODF packages (`.ods` = a ZIP of `mimetype` + `content.xml` +
`META-INF/manifest.xml`), built by pure construction (no library needed). The trigger runs
`SODS` on each. Prereq: JDK + Maven with Maven Central. Then `./run.sh`. Verdicts in the
`result-summary.md` files are source-derived predictions until a run confirms them.
