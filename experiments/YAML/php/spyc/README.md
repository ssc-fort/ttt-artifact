# experiments/YAML/php/spyc — PHP PoV (mustangostang/spyc 0.6.3)

PHP port of the resource-exhaustion PoVs for `spyc`, ported from the laughter-scanner study
(`php/harness/drivers/spyc`). Each instance's `pov/main.php` carries `generate($n)` +
`consume($data)` and an escalating runner; the target package is pinned in `composer.json`.
No tests are ported.

```
composer.json      pins mustangostang/spyc 0.6.3
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-nested-map/   nested_map -> out-of-memory
  instances/02-nested-seq/   nested_seq -> out-of-memory
```

## Run one PoV
```
cd experiments/YAML/php/spyc
composer install --no-interaction --no-scripts --no-plugins
php instances/01-nested-map/pov/main.php
```
The runner escalates the input and ends on an uncatchable fatal (`Allowed memory size …
exhausted` = out-of-memory, or `Maximum call stack size … reached` = stack overflow) or the
60-second watchdog (`timeout reached`). Per-level output matches the other ecosystems' PoVs.
