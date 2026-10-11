# experiments/JSONSchema/erosb — pipeline wired for json-schema-validator

Mirrors `experiments/poi`. TTT analysis runs once at the root (`results/`); each candidate JSON
Schema amplifier gets a folder under `instances/` with its generated input, per-instance analysis,
a self-contained PoV, and a `result-summary.md`. **Validator:** `com.networknt:json-schema-validator:1.5.4`.

```
run.sh · run-ttt.sh · run-bench.sh
bench/     Workload + SchemaGenerators + JsonSchemaWorkloads (networknt trigger) + Bench
results/   ttt-analysis.txt, findings.json, JSONSCHEMA-CANDIDATES.md
instances/
  01-recursive-ref/   recursive $ref -> validation recursion
  02-nested-anyof/     nested anyOf -> 2^n exploration (strong)
  03-deep-nested/      deep schema+instance -> recursion (stack)
  04-redos-pattern/    ReDoS via 'pattern' regex (strong)
  _controls/           trivial schema (linear)
```

Inputs are `{"schema":…,"instance":…}` envelopes (plain JSON, generated with no library and
committed under each `input/`). Prereq: JDK + Maven with Maven Central. Then `./run.sh`.

**Expect:** `nested-anyof` and `redos` are the most likely to actually blow up (both exponential
with linear input); `recursive-ref`/`deep-nested` are stack cases at large depth. `findings.json`
is a source-derived catalogue until `run-ttt.sh` overwrites it.
