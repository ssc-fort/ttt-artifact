# experiments/CBOR/mvn/jackson-cbor — pipeline wired for jackson-dataformat-cbor

Mirrors `experiments/poi`. TTT analysis runs once at the root (`results/`); each candidate gets a
folder under `instances/` with its generated input, per-instance analysis, a self-contained PoV, and
a `result-summary.md`. **Target:** `com.fasterxml.jackson.dataformat:jackson-dataformat-cbor:2.11.0`.

> jackson-dataformat-cbor is pinned to 2.11.0, which is affected by CVE-2020-28491 (huge-length allocation, fixed in 2.11.4/2.12.1). The 'plus back-references' amplifier belongs to the Smile format (jackson-dataformat-smile) and is not covered here since only the CBOR artifact was requested.

```
run.sh · run-ttt.sh · run-bench.sh
bench/     Workload + CborGenerators + CborWorkloads + Bench
results/   ttt-analysis.txt, findings.json, CBOR-CANDIDATES.md
instances/
  01-nested-array/           deeply nested CBOR arrays -> tree-building recursion  (amplifier)
  02-nested-map/             deeply nested CBOR maps -> tree-building recursion  (amplifier)
  03-big-length-string/      byte string with huge declared length -> eager allocation (CVE-2020-28491)  (amplifier)
  04-flat-array/             one flat CBOR array of n ints -> width, not depth (discriminator)  (discriminator)
  _controls/                 linear baseline
```

Inputs are binary (committed, built by pure byte construction). The trigger runs
`jackson-dataformat-cbor` on each. Prereq: JDK + Maven with Maven Central. Then `./run.sh`. Verdicts in the
`result-summary.md` files are source-derived predictions until a run confirms them.
