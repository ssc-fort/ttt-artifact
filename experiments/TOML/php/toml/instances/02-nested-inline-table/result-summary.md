# 02-nested-inline-table — nested_inline_table (yosymfony/toml 1.0.4)

> PHP PoV ported from `laughter-scanner/php/harness/drivers/toml` (case `nested_inline_table`).
> Run `composer install && php instances/02-nested-inline-table/pov/main.php`.

## 1. Is this a DoS vulnerability?
Observed: **out-of-memory**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path; at the default `memory_limit`
(128 MB) the escalating payload exhausts memory before the C stack.

## 2. The instance
- **Amplifier:** n nested inline tables `a = {k1 = {k2 = { … }}}` with distinct keys — parseInlineTable->parseKeyValue->parseInlineTable recursion.
- **Trigger:** yosymfony/toml 1.0.4 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~709,796 bytes.

## 3. The generated input `g(n)`
`generate($n)` scales the nesting/size with `$n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncatchable fatal (OOM / stack overflow) or `timeout reached` (watchdog).
