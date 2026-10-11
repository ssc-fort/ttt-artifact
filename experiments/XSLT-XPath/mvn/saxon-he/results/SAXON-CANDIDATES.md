# TTT candidate amplifiers in Saxon (net.sf.saxon:Saxon-HE)

> **Provenance.** Source-derived catalogue (from the format's grammar/semantics), not a Soot
> run — this sandbox can't reach Maven Central. Produce the tool's own output with `run-ttt.sh`.

## 01 — nested-parens (amplifier)
deeply nested ( ) -> XPath parser recursion. **Predicted: StackOverflow (compile).** Deeply nested parentheses `((((1))))` recurse in the XPath parser.

## 02 — nested-predicate (amplifier)
deeply nested predicates a[a[...]] -> XPath parser recursion. **Predicted: StackOverflow (compile).** Deeply nested predicates `a[a[a[1]]]` recurse in the XPath parser.

## 03 — nested-arithmetic (amplifier)
right-nested arithmetic -> XPath parser recursion. **Predicted: StackOverflow (compile).** Right-nested arithmetic `(1+(1+(1+1)))` recurses in the XPath parser.

## 04 — flat-arithmetic (discriminator)
flat left-associative arithmetic -> iterative (discriminator). **Predicted: bounded / linear (discriminator).** Flat `1+1+...+1` is parsed iteratively — linear, not a DoS.

## What to expect
Amplifiers (expect a blow-up): nested-parens, nested-predicate, nested-arithmetic. Discriminators/controls (expect linear/bounded): flat-arithmetic, plus `_controls`.
