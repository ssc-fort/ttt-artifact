# experiments/EL/php/math-parser — PHP PoV (mossadal/math-parser 1.3.16)

PHP port of the resource-exhaustion PoVs for `math-parser`, ported from the laughter-scanner study
(`php/harness/drivers/math-parser`). Each instance's `pov/main.php` carries `generate($n)` +
`consume($data)` and an escalating runner; the target package is pinned in `composer.json`.
No tests are ported.

```
composer.json      pins mossadal/math-parser 1.3.16
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-deep-eval/   deep_eval -> out-of-memory
  instances/02-sub-compare/   sub_compare -> out-of-memory
```

## Run one PoV
```
cd experiments/EL/php/math-parser
composer install --no-interaction --no-scripts --no-plugins
php instances/01-deep-eval/pov/main.php
```
The runner escalates the input and ends on an uncatchable fatal (`Allowed memory size …
exhausted` = out-of-memory, or `Maximum call stack size … reached` = stack overflow) or the
60-second watchdog (`timeout reached`). Per-level output matches the other ecosystems' PoVs.
