# TTT candidate amplifiers in Flexmark (com.vladsch.flexmark:flexmark)

> **Provenance.** Source-derived catalogue (from the format's grammar/semantics), not a Soot
> run — this sandbox can't reach Maven Central. Produce the tool's own output with `run-ttt.sh`.

## 01 — nested-blockquote (amplifier)
deeply nested blockquote -> block parser recursion. **Predicted: StackOverflow / super-linear (parse).** Deeply nested `> > > ...` blockquotes recurse in the block parser.

## 02 — nested-brackets (amplifier)
deeply nested [ ] -> inline link parsing backtracking (quadratic). **Predicted: super-linear (parse).** Deeply nested `[[[...]]]` stresses inline link parsing, historically O(n^2) in CommonMark parsers.

## 03 — nested-emphasis (amplifier)
many emphasis delimiters -> delimiter-stack processing (quadratic). **Predicted: super-linear (parse).** A long run of `*` emphasis delimiters stresses delimiter-stack matching.

## 04 — wide-paragraphs (discriminator)
many flat paragraphs -> width, not depth (discriminator). **Predicted: bounded / linear (discriminator).** Many blank-line-separated paragraphs parse in linear time.

## What to expect
Amplifiers (expect a blow-up): nested-blockquote, nested-brackets, nested-emphasis. Discriminators/controls (expect linear/bounded): wide-paragraphs, plus `_controls`.
