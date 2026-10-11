# re2j (mvn) — Regex

RE2/J (`com.google.re2j:re2j:1.8`) — Google's linear-time, non-backtracking regex engine for the JVM
(a DFA/NFA compiler, the ReDoS-safe alternative to `java.util.regex`). TTT target: the pattern
**compiler** (`com.google.re2j.Pattern.compile` → `Parser.parse` / `parseInternal`) on nested groups —
the regex *pattern* is the structured input, the compiler is the consumer.

> **Why RE2/J (not the JDK builtin):** RE2/J is a real Maven-Central artifact, so the TTT-on-a-library
> workflow applies (the JDK `java.util.regex` is a `java.base` builtin with no analyzable jar). RE2/J is
> also the *safe* engine — its compiler is expected to be bounded (explicit-stack / program-size limits)
> rather than recursive-descent, so the compile-recursion PoV may land as `other error`/bounded rather
> than `stackoverflow`. The exact verdict follows from the TTT analysis + the resulting PoV.
>
> **PoVs pending:** generated after `run-all-ttt-mvn.sh re2j` produces `results/ttt-analysis.txt`
> (TTT-informed). Run this first, then hand back.
