# TTT candidate amplifiers in Cbor (com.fasterxml.jackson.dataformat:jackson-dataformat-cbor)

> **Provenance.** Source-derived catalogue (from the format's grammar/semantics), not a Soot
> run — this sandbox can't reach Maven Central. Produce the tool's own output with `run-ttt.sh`.

> jackson-dataformat-cbor is pinned to 2.11.0, which is affected by CVE-2020-28491 (huge-length allocation, fixed in 2.11.4/2.12.1). The 'plus back-references' amplifier belongs to the Smile format (jackson-dataformat-smile) and is not covered here since only the CBOR artifact was requested.

## 01 — nested-array (amplifier)
deeply nested CBOR arrays -> tree-building recursion. **Predicted: StackOverflow (readTree).** Deeply nested CBOR arrays recurse when materialized into a JsonNode tree (no depth guard before Jackson 2.15).

## 02 — nested-map (amplifier)
deeply nested CBOR maps -> tree-building recursion. **Predicted: StackOverflow (readTree).** Deeply nested CBOR maps recurse when materialized into a JsonNode tree.

## 03 — big-length-string (amplifier)
byte string with huge declared length -> eager allocation (CVE-2020-28491). **Predicted: OutOfMemory — the strong candidate.** A CBOR byte string declaring a huge length (grown with depth) drives an eager allocation → OOM (CVE-2020-28491).

## 04 — flat-array (discriminator)
one flat CBOR array of n ints -> width, not depth (discriminator). **Predicted: bounded / linear (discriminator).** A single flat CBOR array of n integers parses in linear time.

## What to expect
Amplifiers (expect a blow-up): nested-array, nested-map, big-length-string. Discriminators/controls (expect linear/bounded): flat-array, plus `_controls`.
