# experiments/GraphQL/mvn/graphql-java — pipeline wired for graphql-java

Mirrors `experiments/poi`. TTT analysis runs once at the root (`results/`); each candidate GraphQL
amplifier gets a folder under `instances/` with its generated query, per-instance analysis, a
self-contained PoV, and a `result-summary.md`. **Target:** `com.graphql-java:graphql-java:21.5`.

```
run.sh · run-ttt.sh · run-bench.sh
bench/     Workload + GraphQLGenerators + GraphQLWorkloads + Bench
results/   ttt-analysis.txt, findings.json, GRAPHQL-CANDIDATES.md
instances/
  01-nested-query/       deeply nested selection -> parser recursion   (CVE-2023-28867; parse)
  02-nested-fragments/   nested fragments -> 2^n field expansion        (strong; execute)
  03-directive-overload/ directive overload -> parse-time blow-up       (CVE-2022-37734; parse)
  04-fragment-cycle/     fragment cycle -> validator cycle detection     (execute)
  _controls/             n aliased fields (linear)
```

Queries are plain GraphQL text (generated with no library, committed under each `input/`), valid
against the minimal schema `type Query { a: Query  b: String }`. Prereq: JDK + Maven with Maven
Central. Then `./run.sh`.

**Expect:** `nested-fragments` is the most likely to actually blow up (2^n field expansion, linear
input, not caught by token limits). `nested-query` and `directive-overload` map to CVEs that are
fixed on 21.5 (recursion/token limits) → discriminator; `fragment-cycle` tests cycle detection.
`findings.json` is a source-derived catalogue until `run-ttt.sh` overwrites it.
