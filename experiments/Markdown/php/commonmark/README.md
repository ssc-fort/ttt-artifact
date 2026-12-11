# experiments/Markdown/php/commonmark — PHP PoV (league/commonmark 2.10.8)

PHP port of the resource-exhaustion PoVs for `commonmark`, ported from the laughter-scanner study
(`php/harness/drivers/commonmark`). Each instance's `pov/main.php` carries `generate($n)` +
`consume($data)` and an escalating runner; the target package is pinned in `composer.json`.
No tests are ported.

```
composer.json      pins league/commonmark 2.10.8
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-blockquote/   blockquote -> out-of-memory
  instances/02-nested-list/   nested_list -> out-of-memory
```

## Run one PoV
```
cd experiments/Markdown/php/commonmark
composer install --no-interaction --no-scripts --no-plugins
php instances/01-blockquote/pov/main.php
```
The runner escalates the input and ends on an uncatchable fatal (`Allowed memory size …
exhausted` = out-of-memory, or `Maximum call stack size … reached` = stack overflow) or the
60-second watchdog (`timeout reached`). Per-level output matches the other ecosystems' PoVs.
