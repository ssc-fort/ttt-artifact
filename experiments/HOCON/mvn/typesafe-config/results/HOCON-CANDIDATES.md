# TTT candidate amplifiers in Hocon (com.typesafe:config)

> **Provenance.** Source-derived catalogue (from the library's grammar/semantics), not a Soot
> run — this sandbox can't reach Maven Central. Produce the tool's own output with `run-ttt.sh`.

## 01 — nested-object (amplifier)
deeply nested object -> HOCON parser recursion. **Predicted: StackOverflow (parse).** A deeply nested object `{a:{a:{...}}}` recurses in the HOCON parser.

## 02 — nested-array (amplifier)
deeply nested array -> HOCON parser recursion. **Predicted: StackOverflow (parse).** A deeply nested array `[[[...]]]` recurses in the HOCON parser.

## 03 — substitution-bomb (amplifier)
self-referential substitutions -> exponential resolve (billion-laughs). **Predicted: SUPER-LINEAR / exponential — the strong candidate.** `a(k)=${a(k-1)}${a(k-1)}` makes `resolve()` expand the value to 2^n copies while the document stays O(n).

## 04 — substitution-cycle (discriminator)
substitution cycle -> cycle detection (discriminator). **Predicted: bounded (discriminator).** A substitution cycle `a0=${a1}...a(n-1)=${a0}` is detected by `resolve()`, which throws quickly instead of looping.

## What to expect
Amplifiers (expect a blow-up): nested-object, nested-array, substitution-bomb. Discriminators/controls (expect linear/bounded): substitution-cycle, plus `_controls`.
