# experiments/Templating/php/twig — PHP PoV (twig/twig 3.31.1)

PHP port of the resource-exhaustion PoVs for `twig`, ported from the laughter-scanner study
(`php/harness/drivers/twig`). Each instance's `pov/main.php` carries `generate($n)` +
`consume($data)` and an escalating runner; the target package is pinned in `composer.json`.
No tests are ported.

```
composer.json      pins twig/twig 3.31.1
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-nested-if/   nested_if -> out-of-memory
  instances/02-nested-paren/   nested_paren -> out-of-memory
```

## Run one PoV
```
cd experiments/Templating/php/twig
composer install --no-interaction --no-scripts --no-plugins
php instances/01-nested-if/pov/main.php
```
The runner escalates the input and ends on an uncatchable fatal (`Allowed memory size …
exhausted` = out-of-memory, or `Maximum call stack size … reached` = stack overflow) or the
60-second watchdog (`timeout reached`). Per-level output matches the other ecosystems' PoVs.
