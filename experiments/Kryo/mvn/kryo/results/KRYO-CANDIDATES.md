# TTT candidate amplifiers in Kryo

> **Provenance.** Source-derived catalogue (from Kryo's serializer design + the paper's SerialDoS
> example), not a Soot run — this sandbox can't reach Maven Central. Produce the tool's own output
> with `run-ttt.sh` (overwrites `results/findings.json`).

Kryo deserializes an object graph by dispatching to a serializer per type; the built-in
`CollectionSerializer`, `MapSerializer` and `FieldSerializer` all recurse into nested components.
Kryo is explicitly **not safe for untrusted data** and applies no recursion-depth bound by default,
so an attacker who supplies the bytes controls the depth (and shape) of that recursion. This is a
textbook TTT target: a self-referential/composite **Topology**, a recursive **Traversal**
(`read`/`hashCode`), reached by the **Trigger** `Kryo.readClassAndObject`.

## 01 — Deeply nested collection (CollectionSerializer recursion)
Nested `ArrayList` (list-in-list). `CollectionSerializer.read` recurses one frame per level →
StackOverflowError. Payload is O(n) bytes. Trigger: `readClassAndObject`.

## 02 — Deeply nested map (MapSerializer recursion)
Nested `HashMap` `{k:{k:{...}}}`. `MapSerializer.read` recurses per level → StackOverflowError.
Same class as 01, map topology.

## 03 — Self-referential object chain (FieldSerializer recursion)
A `Node{Object next}` chain — the paper's self-referential *composite* topology exactly.
`FieldSerializer.read` recurses per node → StackOverflowError. Closest analog to Topology+Traversal.

## 04 — SerialDoS HashSet bomb (recursive hashCode) — the strong candidate
The paper's motivating example (Listing 1.1): a many-to-many nested `HashSet` graph whose recursive
`HashSet.hashCode()` is exponential in depth. Kryo reconstructs the graph and re-inserts
fully-populated child sets (`add`), driving that hashCode → super-linear/exponential CPU. Same bomb
as `src/.../samples/SerialDos.java`, but under a **new Trigger** (Kryo instead of Java serialization).

## What to expect
**01/02/03 StackOverflow** (three topologies of unbounded read recursion); **04 blows up in time**
(exponential hashCode → the 60s watchdog fires, or OOM). The recursion cases are crafted so the
*write* uses a large stack and the blow-up is on the *read* side (the realistic vector). Mitigations
worth noting: `Kryo.setMaxDepth(...)` bounds recursion; never deserialize untrusted data.

## Sources
- Kryo: https://github.com/EsotericSoftware/kryo  (see "Security" — not safe for untrusted data)
- SerialDoS (Wouter Coekaerts): the paper's Listing 1.1 motivating example.
