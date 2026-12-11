# 02-sub-compare — sub_compare (mossadal/math-parser 1.3.16)

> PHP PoV ported from `laughter-scanner/php/harness/drivers/math-parser` (case `sub_compare`).
> Run `composer install && php instances/02-sub-compare/pov/main.php`.

## 1. Is this a DoS vulnerability?
Observed: **out-of-memory**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path; at the default `memory_limit`
(128 MB) the escalating payload exhausts memory before the C stack.

## 2. The instance
- **Amplifier:** `(x+x+…+x)-(x+x+…+x)` — the '-' simplify calls ExpressionNode::compareTo on two deep equal subtrees at parse time.
- **Trigger:** mossadal/math-parser 1.3.16 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~524,295 bytes.

## 3. The generated input `g(n)`
`generate($n)` scales the nesting/size with `$n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncatchable fatal (OOM / stack overflow) or `timeout reached` (watchdog).
