# 01-cmap12-range — cmap12_range (dompdf/php-font-lib 1.0.2)

> PHP PoV ported from `laughter-scanner/php/harness/drivers/font-lib` (case `cmap12_range`).
> Run `composer install && php instances/01-cmap12-range/pov/main.php`.

## 1. Is this a DoS vulnerability?
Observed: **out-of-memory**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path; at the default `memory_limit`
(128 MB) the escalating payload exhausts memory before the C stack.

## 2. The instance
- **Amplifier:** cmap format-12 single group 0..n; glyphIndexArray densely filled to n+1 entries, unbounded.
- **Trigger:** dompdf/php-font-lib 1.0.2 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~68 bytes.

## 3. The generated input `g(n)`
`generate($n)` scales the nesting/size with `$n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncatchable fatal (OOM / stack overflow) or `timeout reached` (watchdog).
