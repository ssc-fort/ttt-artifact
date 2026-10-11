# 04 — Framing over a cyclic node graph (many-to-many)

> **Status: input GENERATED ✅; verdict PREDICTED (confirm on a run).** Workload `framing-cycle`.

## 1. Is this a DoS vulnerability?
**Predicted: likely bounded (spec requires circular-reference handling).** Framing walks the node
graph following `@id` references with `@embed`; a cyclic graph is a genuine many-to-many topology
(the paper's exact shape). titanium should guard the cycle — binary signal (bounded vs. blow-up),
like the POI OLE2/OPC cycles.

## 2. The TTT instance
- **Topology (composite):** `FramingProcessor` over a node graph; nodes reference nodes via `@id`.
- **Traversal:** `com.apicatalog.jsonld.framing.FramingProcessor.frame` (recursive over the graph).
- **Trigger:** `JsonLd.frame(input, frame).get()`.

## 3. The generated input `g(n)`  ✅ GENERATED
A `@graph` of `n` nodes `n0→n1→…→n(k)→n0` linked by a typed `next` property (cycle), plus a fixed
frame (`input/framing-frame.jsonld`) that recursively `@embed`s `next`. Present:
`input/framing-cycle-1.jsonld … -20.jsonld` (valid JSON).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}` (workload `framing-cycle`). Like the POI cycle instances the
signal is binary: the framer loops, or detects the cycle.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          titanium 1.4.0 + Jakarta JSON provider + JUnit 5
  src/test/resources/{framing-cycle-8.jsonld,framing-frame.jsonld}   crafted cyclic graph + frame
  src/test/java/.../FramingCyclePoVTest.java   JsonLd.frame under a cap; passes IFF it does not terminate
```
`cd pov && mvn -q test` — expected FAIL (titanium bounds circular embeds).
