# TTT candidate amplifiers in Handlebars (com.github.jknack:handlebars)

> **Provenance.** Source-derived catalogue (from the library's grammar/semantics), not a Soot
> run — this sandbox can't reach Maven Central. Produce the tool's own output with `run-ttt.sh`.

## 01 — nested-if (amplifier)
deeply nested {{#if}} -> template parser recursion. **Predicted: StackOverflow (compile).** Deeply nested `{{#if a}}...{{/if}}` blocks recurse in the Handlebars parser at `compileInline`.

## 02 — nested-each (amplifier)
deeply nested {{#each}} -> template parser recursion. **Predicted: StackOverflow (compile).** Deeply nested `{{#each a}}...{{/each}}` blocks recurse in the parser.

## 03 — nested-subexpression (amplifier)
deeply nested (subexpressions) -> parser recursion. **Predicted: StackOverflow (compile).** Deeply nested subexpressions `{{a (a (a x))}}` recurse in the parser.

## 04 — wide-mustache (discriminator)
many flat {{a}} -> width, not depth (discriminator). **Predicted: bounded / linear (discriminator).** Many flat `{{a}}` mustaches compile in linear time — width is not a DoS.

## What to expect
Amplifiers (expect a blow-up): nested-if, nested-each, nested-subexpression. Discriminators/controls (expect linear/bounded): wide-mustache, plus `_controls`.
