# experiments/CBOR/mvn/jackson-smile — pipeline wired for jackson-dataformat-smile

Mirrors `experiments/poi`, and sits beside `jackson-cbor` (Smile is Jackson's other binary format).
TTT analysis runs once at the root (`results/`); each candidate gets a folder under `instances/` with
a self-contained PoV and a `result-summary.md`. **Target:** `com.fasterxml.jackson.dataformat:jackson-dataformat-smile:2.11.0`.

Smile adds **shared-string / shared-name back-references** (the vector requested alongside CBOR).
Payloads are produced by Jackson Smile itself (with `CHECK_SHARED_STRING_VALUES` enabled) so the
back-references are real; the trigger is `ObjectMapper(SmileFactory).readTree(...)`. Recursion
payloads are serialized on a large-stack writer thread so the blow-up is on the read side. Because
the payloads are binary and need the library, `input/` files are generated at runtime, not committed.

```
run.sh · run-ttt.sh · run-bench.sh
bench/     Workload + SmileGenerators + SmileWorkloads + Bench
results/   ttt-analysis.txt, findings.json, SMILE-CANDIDATES.md
instances/
  01-nested-array/           deeply nested arrays  -> readTree recursion (StackOverflow)
  02-nested-object/          deeply nested objects -> readTree recursion (StackOverflow)
  03-shared-string-backrefs/ shared-string back-references -> memory amplification (constant-factor)
  04-flat-array/             flat array of n ints (linear discriminator)
  _controls/                 linear baseline
```

Prereq: JDK + Maven with Maven Central. Then `./run.sh`. Verdicts in the `result-summary.md` files
are source-derived predictions until a run confirms them. The back-reference instance is an honest,
modest amplifier (not exponential) — it demonstrates the feature rather than a tiny-input bomb.
