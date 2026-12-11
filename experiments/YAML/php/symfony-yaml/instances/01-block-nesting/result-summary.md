# 01-block-nesting — block_nesting (symfony/yaml 8.1.11)

> PHP PoV ported from `laughter-scanner/php/harness/drivers/symfony-yaml` (case `block_nesting`).
> Run `composer install && php instances/01-block-nesting/pov/main.php`.

## 1. Is this a DoS vulnerability?
Observed: **out-of-memory**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path; at the default `memory_limit`
(128 MB) the escalating payload exhausts memory before the C stack.

## 2. The instance
- **Amplifier:** n-deep nested block mapping `k0:\n  k1:\n    k2: …` — Parser doParse/parseBlock recursion (DEFAULT_MAX_NESTING_LEVEL).
- **Trigger:** symfony/yaml 8.1.11 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~1,055,660 bytes.

## 3. The generated input `g(n)`
`generate($n)` scales the nesting/size with `$n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncatchable fatal (OOM / stack overflow) or `timeout reached` (watchdog).
