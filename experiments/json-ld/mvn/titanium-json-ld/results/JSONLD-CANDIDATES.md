# TTT candidate amplifiers in JSON-LD (titanium-json-ld)

> **Provenance.** Source-derived catalogue (from the JSON-LD 1.1 algorithms and titanium's
> processor packages), not a Soot run — this environment can't reach Maven Central. Produce the
> tool's own output with `experiments/json-ld/mvn/titanium-json-ld/run-ttt.sh` (overwrites `results/findings.json`).

JSON-LD is a strong TTT target because processing is more than parsing JSON: **context processing**
and **framing** add recursion and reference graphs on top of the document tree. The candidates,
ranked by how likely the amplifier is to be *super-linear or unbounded* (sharing/cycles/expansion),
mirror `experiments/json-ld/mvn/titanium-json-ld/instances/`:

## 01 — Node-object expansion (deep nesting)

- **Topology / traversal:** `ExpansionProcessor.expand` recurses into nested node objects (a tree).
- **Amplifier:** depth. A tree is linear in nodes, so this is the *stack-exhaustion* case — it
  blows up (StackOverflowError) only at large depth, like the general deep-JSON DoS class
  (Jackson `CVE-2025-52999`, Nimbus `CVE-2025-53864`).
- **Trigger:** `JsonLd.expand`.  **g(n):** `{"http://ex.org/p":{...}}` nested n deep.

## 02 — Nested scoped @context (context-processing recursion)

- **Topology / traversal:** a term definition carries a property-scoped `@context` that again
  defines the term with a scoped `@context`, n deep; each nesting level re-enters context
  processing.
- **Amplifier:** context processing is heavier than plain node nesting; potentially super-linear if
  contexts are re-processed per level.
- **Trigger:** `JsonLd.expand`.  **g(n):** `@context` with `p → {@id, @context:{p → …}}` n deep.

## 03 — Recursive term definition (prefix chain)

- **Topology / traversal:** `createTermDefinition` recursively defines a term's dependency terms
  when `@id` is a compact IRI whose prefix is another local term (`t0→t1→…→tN→IRI`).
- **Amplifier:** a length-n dependency chain (a "defined-terms" guard prevents true cycles, so the
  interest is chain cost / potential n²).
- **Trigger:** `JsonLd.expand`.  **g(n):** `@context:{t0:"t1:", …, tN:"http://ex.org/"}`.

## 04 — Framing over a cyclic node graph (many-to-many)

- **Topology / traversal:** `FramingProcessor.frame` walks the node graph following `@id`
  references with `@embed`; a **cyclic** graph is a genuine many-to-many topology — the paper's
  exact shape.
- **Amplifier:** cycle + recursive `@embed`. The spec requires circular-reference handling, so this
  tests titanium's guard (binary: bounded vs. blow-up), like the POI OLE2/OPC cycles.
- **Trigger:** `JsonLd.frame(input, frame)`.  **g(n):** a `@graph` of n nodes `n0→n1→…→n(k)→n0`.

## What to expect

Modern titanium implements the JSON-LD 1.1 algorithms with the spec's cycle guards, so **02–04 are
likely bounded** (good for demonstrating the oracle as a discriminator) and **01 is the most likely
to actually blow up** (stack exhaustion at large depth). As always, confirm with a run and follow
responsible disclosure for anything reproduced against a current release.

## Sources

- titanium-json-ld: <https://github.com/filip26/titanium-json-ld>
- JSON-LD 1.1 API (Expansion / Context Processing / Framing algorithms): <https://www.w3.org/TR/json-ld11-api/>
- Deep-nesting JSON DoS precedents: Jackson `CVE-2025-52999`, Nimbus JOSE+JWT `CVE-2025-53864`.
