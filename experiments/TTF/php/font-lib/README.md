# experiments/TTF/php/font-lib — PHP PoV (dompdf/php-font-lib 1.0.2)

PHP port of the resource-exhaustion PoVs for `font-lib`, ported from the laughter-scanner study
(`php/harness/drivers/font-lib`). Each instance's `pov/main.php` carries `generate($n)` +
`consume($data)` and an escalating runner; the target package is pinned in `composer.json`.
No tests are ported.

```
composer.json      pins dompdf/php-font-lib 1.0.2
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-cmap12-range/   cmap12_range -> out-of-memory
```

## Run one PoV
```
cd experiments/TTF/php/font-lib
composer install --no-interaction --no-scripts --no-plugins
php instances/01-cmap12-range/pov/main.php
```
The runner escalates the input and ends on an uncatchable fatal (`Allowed memory size …
exhausted` = out-of-memory, or `Maximum call stack size … reached` = stack overflow) or the
60-second watchdog (`timeout reached`). Per-level output matches the other ecosystems' PoVs.
