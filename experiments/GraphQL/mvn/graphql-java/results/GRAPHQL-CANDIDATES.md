# TTT candidate amplifiers in GraphQL (graphql-java)

> **Provenance.** Source-derived catalogue (from GraphQL semantics + graphql-java's CVE history),
> not a Soot run — this sandbox can't reach Maven Central. Produce the tool's own output with
> `run-ttt.sh` (overwrites `results/findings.json`).

GraphQL query processing is a strong TTT target: the selection set is a tree (parse recursion),
fragments form a reference graph that can expand combinatorially or cycle, and directives/tokens can
be overloaded. graphql-java has a documented DoS history, so several candidates map to real CVEs.

## 01 — Deeply nested selection (parser recursion) — CVE-2023-28867
`{a{a{...b...}}}` nested n deep. The recursive-descent parser (and validation) recurse on depth →
StackOverflowError. Fixed by adding a parse recursion/token limit; on a patched version the deep
query is rejected quickly (discriminator). Trigger: `Parser.parse`.

## 02 — Nested fragments (2^n field expansion) — the strong candidate
`fragment Fk on Query { ...F(k-1) ...F(k-1) }`, query spreads `Fn`. The document is O(n) tokens, but
field collection / overlapping-fields validation expands to **2^n** fields — exponential CPU that
token limits do not catch. Trigger: `GraphQL.execute`.

## 03 — Directive overload (parse-time blow-up) — CVE-2022-37734
`{ b @x @x ... @x }` with n repeated directives. Nested repetition caused super-linear parse time;
fixed by capping tokens (default 15,000) via a SafeTokenSource. On a patched version parse is bounded
(discriminator). Trigger: `Parser.parse`.

## 04 — Fragment cycle (validator cycle detection)
`F1 -> F2 -> ... -> Fn -> F1`. The spec forbids fragment cycles; the `NoFragmentCycles` validation
rule must detect them. A correct validator rejects quickly (discriminator, like the POI OLE2/OPC
cycles). Trigger: `GraphQL.execute`.

## What to expect
**02 (nested fragments) is the most likely to actually blow up** — it is genuinely exponential with
linear input and is not caught by token limits. 01/03 are the recursion/token cases (bounded on
patched versions); 04 tests cycle detection. Also relevant but not implemented here:
introspection-query DoS (CVE-2024-40094).

## Sources
- graphql-java: https://github.com/graphql-java/graphql-java
- CVE-2023-28867 (unbounded recursion), CVE-2022-37734 (directive overload), CVE-2024-40094 (introspection).
