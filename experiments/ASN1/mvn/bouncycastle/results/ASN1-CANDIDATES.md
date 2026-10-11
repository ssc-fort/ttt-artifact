# TTT candidate amplifiers in Asn1 (org.bouncycastle:bcprov-jdk18on)

> **Provenance.** Source-derived catalogue (from the format's grammar/semantics), not a Soot
> run — this sandbox can't reach Maven Central. Produce the tool's own output with `run-ttt.sh`.

## 01 — nested-sequence (amplifier)
deeply nested SEQUENCE -> DER parser recursion. **Predicted: StackOverflow (parse).** Deeply nested DER SEQUENCE (tag 0x30) recurses in the ASN.1 reader.

## 02 — nested-set (amplifier)
deeply nested SET -> DER parser recursion. **Predicted: StackOverflow (parse).** Deeply nested DER SET (tag 0x31) recurses in the ASN.1 reader.

## 03 — nested-tagged (amplifier)
deeply nested context-tag [0] -> DER parser recursion. **Predicted: StackOverflow (parse).** Deeply nested explicit context tags (0xA0) recurse in the ASN.1 reader.

## 04 — flat-sequence (discriminator)
one SEQUENCE of n INTEGERs -> width, not depth (discriminator). **Predicted: bounded / linear (discriminator).** A single flat SEQUENCE of n INTEGERs parses in linear time.

## What to expect
Amplifiers (expect a blow-up): nested-sequence, nested-set, nested-tagged. Discriminators/controls (expect linear/bounded): flat-sequence, plus `_controls`.
