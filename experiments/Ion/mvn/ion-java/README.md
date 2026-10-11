# experiments/Ion/mvn/ion-java — pipeline wired for ion-java

Mirrors `experiments/poi`. TTT analysis runs once at the root (`results/`); each candidate Ion
amplifier gets a folder under `instances/` with its generated document, per-instance analysis, a
self-contained PoV, and a `result-summary.md`. **Target:** `com.amazon.ion:ion-java:1.9.5`
(pinned to a version affected by CVE-2024-21634 so the nested-container PoVs actually reproduce).

```
run.sh · run-ttt.sh · run-bench.sh
bench/     Workload + IonGenerators + IonWorkloads + Bench
results/   ttt-analysis.txt, findings.json, ION-CANDIDATES.md
instances/
  01-nested-list/       deeply nested list  -> loader/DOM recursion   (CVE-2024-21634)
  02-nested-struct/     deeply nested struct -> loader/DOM recursion   (CVE-2024-21634)
  03-nested-sexp/       deeply nested sexp   -> loader/DOM recursion   (CVE-2024-21634)
  04-wide-struct/       wide (non-nested) struct -> width not depth (discriminator)
  _controls/            n sibling values (linear)
```

Documents are plain Ion text (generated with no library, committed under each `input/`), all valid
Ion. The trigger materializes each into the `IonValue` model via `IonSystem.getLoader().load(...)`
— the DOM path implicated by **CVE-2024-21634** (StackOverflow on deeply nested Ion; fixed in
1.10.5). Prereq: JDK + Maven with Maven Central. Then `./run.sh`.

**Expect:** `nested-list`, `nested-struct` and `nested-sexp` StackOverflow on 1.9.5 (three
topologies of the same CVE); they are bounded on 1.10.5+ (bump `<ion.version>` to see the
discriminator). `wide-struct` is a linear control (width, not depth). `findings.json` is a
source-derived catalogue until `run-ttt.sh` overwrites it.
