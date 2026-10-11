# TTT candidate amplifiers in JSON Schema validation (networknt json-schema-validator)

> **Provenance.** Source-derived catalogue (from the JSON Schema semantics + validator structure),
> not a Soot run — this sandbox can't reach Maven Central. Produce the tool's own output with
> `run-ttt.sh` (overwrites `results/findings.json`).

JSON Schema validation is a rich TTT target: `$ref` forms a reference graph, `anyOf`/`allOf`
combinators branch, and `pattern` embeds regex. Candidates, ranked by amplifier archetype:

## 01 — Recursive `$ref` (reference graph → validation recursion)
A schema whose `$defs/node` references itself; a matching instance nested `n` deep drives recursion.
Many-to-many via the shared `$ref` target. Trigger: `Schema.validate`. Likely stack-bounded.

## 02 — Nested `anyOf` (combinatorial explosion — the strong one)
`l_k = anyOf[$ref l_{k-1}, $ref l_{k-1}]`, shared via `$ref` so the schema is O(n) but validating a
value that fails every leaf explores **2^n** branches. Classic JSON-Schema validation DoS.

## 03 — Deeply nested schema+instance (validation recursion → stack)
`properties.p` nested `n` deep with a matching instance; a tree, so stack exhaustion only at large n.

## 04 — ReDoS via `pattern` (regex catastrophic backtracking)
Schema `{"pattern":"^(a+)+$"}` + instance `"a…ab"`; Java's backtracking regex is exponential in the
string length. Ties directly to the paper's ReDoS related work.

## What to expect
**02 (anyOf) and 04 (ReDoS) are the most likely to actually blow up** — both are genuinely
exponential with linear input. 01/03 are recursion/stack cases (large depth). Confirm with a run and
follow responsible disclosure.

## Sources
- networknt json-schema-validator: https://github.com/networknt/json-schema-validator
- JSON Schema anyOf/oneOf validation-complexity and ReDoS are well-documented DoS classes.
