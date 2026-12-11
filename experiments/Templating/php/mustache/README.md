# experiments/Templating/php/mustache — PHP PoV (mustache/mustache 3.2.0)

PHP port of the resource-exhaustion PoVs for `mustache`, ported from the laughter-scanner study
(`php/harness/drivers/mustache`). Each instance's `pov/main.php` carries `generate($n)` +
`consume($data)` and an escalating runner; the target package is pinned in `composer.json`.
No tests are ported.

```
composer.json      pins mustache/mustache 3.2.0
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-nested-inverted/   nested_inverted -> out-of-memory
  instances/02-nested-section/   nested_section -> out-of-memory
```

## Run one PoV
```
cd experiments/Templating/php/mustache
composer install --no-interaction --no-scripts --no-plugins
php instances/01-nested-inverted/pov/main.php
```
The runner escalates the input and ends on an uncatchable fatal (`Allowed memory size …
exhausted` = out-of-memory, or `Maximum call stack size … reached` = stack overflow) or the
60-second watchdog (`timeout reached`). Per-level output matches the other ecosystems' PoVs.
