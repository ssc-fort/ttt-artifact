# TTT candidate amplifiers in Freemarker (org.freemarker:freemarker)

> **Provenance.** Source-derived catalogue (from the library's grammar/semantics), not a Soot
> run — this sandbox can't reach Maven Central. Produce the tool's own output with `run-ttt.sh`.

## 01 — nested-directives (amplifier)
deeply nested <#if> -> template parser recursion. **Predicted: StackOverflow (parse).** Deeply nested `<#if>` directives recurse in the FreeMarker parser.

## 02 — nested-interpolation (amplifier)
deeply nested ${(((...)))} -> expression parser recursion. **Predicted: StackOverflow (parse).** Deeply nested parentheses inside an interpolation recurse in the expression parser.

## 03 — recursive-macro (amplifier)
self-recursive macro -> runtime recursion (no depth bound). **Predicted: StackOverflow (render).** A self-recursive macro `<@m n=n-1/>` recurses to depth n at render time; FreeMarker sets no default macro-recursion bound.

## 04 — wide-interpolation (discriminator)
many flat interpolations -> width, not depth (discriminator). **Predicted: bounded / linear (discriminator).** Many flat `${0}` interpolations render in linear time — width is not a DoS.

## What to expect
Amplifiers (expect a blow-up): nested-directives, nested-interpolation, recursive-macro. Discriminators/controls (expect linear/bounded): wide-interpolation, plus `_controls`.
