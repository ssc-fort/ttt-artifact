# TTT candidate amplifiers in Odfdom (org.odftoolkit:odfdom-java)

> **Provenance.** Source-derived catalogue (from the ODF format + the library's reader), not a Soot
> run — this sandbox can't reach Maven Central. Produce the tool's own output with `run-ttt.sh`.

## 01 — nested-list (amplifier)
deeply nested <text:list> -> content DOM parser recursion. **Predicted: StackOverflow (parse).** Deeply nested `<text:list>` elements recurse when `getContentDom()` parses content.xml.

## 02 — nested-section (amplifier)
deeply nested <text:section> -> content DOM parser recursion. **Predicted: StackOverflow (parse).** Deeply nested `<text:section>` elements recurse in the DOM parser.

## 03 — nested-span (amplifier)
deeply nested <text:span> -> content DOM parser recursion. **Predicted: StackOverflow (parse).** Deeply nested `<text:span>` elements recurse in the DOM parser.

## 04 — wide-paragraphs (discriminator)
many flat <text:p> -> width, not depth (discriminator). **Predicted: bounded / linear (discriminator).** Many flat paragraphs parse in linear time.

## What to expect
Amplifiers: nested-list, nested-section, nested-span. Discriminators/controls: wide-paragraphs, plus `_controls`.
