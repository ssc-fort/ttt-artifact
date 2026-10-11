# TTT candidate amplifiers in Smile (com.fasterxml.jackson.dataformat:jackson-dataformat-smile)

> **Provenance.** Source-derived catalogue (from the Smile format + Jackson's tree binding), not
> a Soot run — this sandbox can't reach Maven Central. Produce the tool's own output with `run-ttt.sh`.

> Smile is Jackson's binary JSON; it adds **shared-name and shared-string back-references**. Payloads
> are produced by Jackson itself (so the back-references are real), then deserialized via the tree API.

## 01 — nested-array (amplifier)
deeply nested Smile arrays -> tree-building recursion. **Predicted: StackOverflow (readTree).** Deeply nested Smile arrays recurse when materialized into a JsonNode tree (no depth guard before Jackson 2.15). Built iteratively and written on a large stack, so the blow-up is on read.

## 02 — nested-object (amplifier)
deeply nested Smile objects -> tree-building recursion. **Predicted: StackOverflow (readTree).** Deeply nested Smile objects recurse when materialized into a JsonNode tree.

## 03 — shared-string-backrefs (amplifier)
shared-string back-references -> small stream expands to many materialized nodes. **Predicted: memory amplification (the requested back-reference vector).** With Smile's shared-string-value feature, repeated short strings are written as 2-byte back-references, so a small stream materializes into n string nodes. This is a *constant-factor* amplification (not exponential); at scale the materialized tree exhausts memory. Honest caveat: because building the source list also costs O(n), the asymmetry is modest — it demonstrates the back-reference feature rather than a tiny-input bomb.

## 04 — flat-array (discriminator)
one flat Smile array of n ints -> width, not depth (discriminator). **Predicted: bounded / linear (discriminator).** A single flat Smile array of n distinct integers deserializes in linear time.

## What to expect
Amplifiers: nested-array, nested-object (StackOverflow on readTree), and shared-string-backrefs (memory amplification via back-references — the requested vector, modest/constant-factor). Discriminator: flat-array; plus `_controls`.
