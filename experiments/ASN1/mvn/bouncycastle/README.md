# experiments/ASN1/mvn/bouncycastle — pipeline wired for bcprov-jdk18on

Mirrors `experiments/poi`. TTT analysis runs once at the root (`results/`); each candidate gets a
folder under `instances/` with its generated input, per-instance analysis, a self-contained PoV, and
a `result-summary.md`. **Target:** `org.bouncycastle:bcprov-jdk18on:1.80`.

```
run.sh · run-ttt.sh · run-bench.sh
bench/     Workload + Asn1Generators + Asn1Workloads + Bench
results/   ttt-analysis.txt, findings.json, ASN1-CANDIDATES.md
instances/
  01-nested-sequence/        deeply nested SEQUENCE -> DER parser recursion  (amplifier)
  02-nested-set/             deeply nested SET -> DER parser recursion  (amplifier)
  03-nested-tagged/          deeply nested context-tag [0] -> DER parser recursion  (amplifier)
  04-flat-sequence/          one SEQUENCE of n INTEGERs -> width, not depth (discriminator)  (discriminator)
  _controls/                 linear baseline
```

Inputs are binary (committed, built by pure byte construction). The trigger runs
`bcprov-jdk18on` on each. Prereq: JDK + Maven with Maven Central. Then `./run.sh`. Verdicts in the
`result-summary.md` files are source-derived predictions until a run confirms them.
