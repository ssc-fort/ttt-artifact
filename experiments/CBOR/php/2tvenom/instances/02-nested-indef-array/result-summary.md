# 02-nested-indef-array — nested_indef_array (2tvenom/cborencode 1.0.2)

> PHP PoV ported from `laughter-scanner/php/harness/drivers/2tvenom` (case `nested_indef_array`).
> Run `composer install && php instances/02-nested-indef-array/pov/main.php`.

## 1. Is this a DoS vulnerability?
Observed: **out-of-memory**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path; at the default `memory_limit`
(128 MB) the escalating payload exhausts memory before the C stack.

## 2. The instance
- **Amplifier:** n nested indefinite-length arrays (0x9f)*, 0x00 leaf, closed by n*0xff.
- **Trigger:** 2tvenom/cborencode 1.0.2 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~262,145 bytes.

## 3. The generated input `g(n)`
`generate($n)` scales the nesting/size with `$n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncatchable fatal (OOM / stack overflow) or `timeout reached` (watchdog).
