# TTT candidate amplifiers in Velocity (org.apache.velocity:velocity-engine-core)

> **Provenance.** Source-derived catalogue (from the library's grammar/semantics), not a Soot
> run — this sandbox can't reach Maven Central. Produce the tool's own output with `run-ttt.sh`.

## 01 — nested-if (amplifier)
deeply nested #if -> template parser recursion. **Predicted: StackOverflow (parse).** Deeply nested `#if(true)...#end` directives recurse in the Velocity parser.

## 02 — nested-foreach (amplifier)
deeply nested #foreach -> template parser recursion. **Predicted: StackOverflow (parse).** Deeply nested `#foreach` blocks recurse in the parser.

## 03 — nested-parens (amplifier)
deeply nested ( ) in a condition -> expression parser recursion. **Predicted: StackOverflow (parse).** Deeply nested parentheses in an `#if(...)` condition recurse in the expression parser.

## 04 — recursive-macro (discriminator)
self-recursive #macro -> velocimacro.max.depth cap (discriminator). **Predicted: bounded (discriminator).** Velocity caps macro recursion via `velocimacro.max.depth` (default 20), so a self-recursive `#macro` is rejected instead of overflowing.

## What to expect
Amplifiers (expect a blow-up): nested-if, nested-foreach, nested-parens. Discriminators/controls (expect linear/bounded): recursive-macro, plus `_controls`.
