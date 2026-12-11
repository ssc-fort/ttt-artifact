# 02-objstm-dict — objstm_dict (smalot/pdfparser 2.13.1)

> PHP PoV ported from `laughter-scanner/php/harness/drivers/smalot-pdfparser` (case `objstm_dict`).
> Run `composer install && php instances/02-objstm-dict/pov/main.php`.

## 1. Is this a DoS vulnerability?
Observed: **out-of-memory**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path; at the default `memory_limit`
(128 MB) the escalating payload exhausts memory before the C stack.

## 2. The instance
- **Amplifier:** n-deep nested dictionary inside an uncompressed /ObjStm stream -> ElementStruct::parse recursion (maxNestingDepth not applied).
- **Trigger:** smalot/pdfparser 2.13.1 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~9,413 bytes.

## 3. The generated input `g(n)`
`generate($n)` scales the nesting/size with `$n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncatchable fatal (OOM / stack overflow) or `timeout reached` (watchdog).
