# TTT candidate amplifiers in Spel (org.springframework:spring-expression)

> **Provenance.** Source-derived catalogue (from the library's grammar/semantics), not a Soot
> run — this sandbox can't reach Maven Central. Produce the tool's own output with `run-ttt.sh`.

## 01 — nested-parens (amplifier)
deeply nested ( ) -> parser recursion. **Predicted: StackOverflow (parse).** Deeply nested parentheses `((((0))))` recurse in the recursive-descent parser.

## 02 — nested-list (amplifier)
deeply nested list/array literal -> parser recursion. **Predicted: StackOverflow (parse).** A deeply nested list literal recurses in the parser.

## 03 — nested-arithmetic (amplifier)
right-nested arithmetic -> parser recursion. **Predicted: StackOverflow (parse).** Right-nested arithmetic `(1+(1+(1+0)))` recurses in the parser.

## 04 — flat-arithmetic (discriminator)
flat left-associative arithmetic -> iterative (discriminator). **Predicted: bounded / linear (discriminator).** Flat `1+1+...+1` is parsed left-associatively in a loop — linear, not a DoS. Isolates depth as the amplifier.

## What to expect
Amplifiers (expect a blow-up): nested-parens, nested-list, nested-arithmetic. Discriminators/controls (expect linear/bounded): flat-arithmetic, plus `_controls`.
