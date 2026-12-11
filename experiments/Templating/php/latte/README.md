# experiments/Templating/php/latte — PHP PoV (latte/latte 3.1.10)

PHP port of the resource-exhaustion PoVs for `latte`, ported from the laughter-scanner study
(`php/harness/drivers/latte`). Each instance's `pov/main.php` carries `generate($n)` +
`consume($data)` and an escalating runner; the target package is pinned in `composer.json`.
No tests are ported.

```
composer.json      pins latte/latte 3.1.10
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-nested-html/   nested_html -> out-of-memory
  instances/02-nested-if/   nested_if -> out-of-memory
```

## Run one PoV
```
cd experiments/Templating/php/latte
composer install --no-interaction --no-scripts --no-plugins
php instances/01-nested-html/pov/main.php
```
The runner escalates the input and ends on an uncatchable fatal (`Allowed memory size …
exhausted` = out-of-memory, or `Maximum call stack size … reached` = stack overflow) or the
60-second watchdog (`timeout reached`). Per-level output matches the other ecosystems' PoVs.
