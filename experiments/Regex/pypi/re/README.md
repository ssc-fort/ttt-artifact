# re (pypi) — Regex

Python's built-in `re` engine. TTT target: the recursive-descent **pattern compiler** (`re.compile` -> `_parser.parse` -> `_parse` / `_parse_sub`) which recurses on nested groups. Here the regex *pattern* is the structured input and the compiler is the consumer — the same recursive-traversal topology as the parser experiments (cf. the EL nested-expression instances).

> Only the **compile-recursion** ReDoS mechanism is modelled (nested `(((...)))` -> stack overflow); the catastrophic-backtracking mechanism is a different (algorithmic-complexity) DoS class and is intentionally out of scope. Python `re` is recursive-descent -> **RecursionError** at nesting depth ~500.
