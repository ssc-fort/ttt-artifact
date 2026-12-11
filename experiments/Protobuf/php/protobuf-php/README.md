# experiments/Protobuf/php/protobuf-php — PHP PoV (protobuf-php/protobuf 0.1.3)

PHP port of the resource-exhaustion PoVs for `protobuf-php`, ported from the laughter-scanner study
(`php/harness/drivers/protobuf-php`). Each instance's `pov/main.php` carries `generate($n)` +
`consume($data)` and an escalating runner; the target package is pinned in `composer.json`.
No tests are ported.

```
composer.json      pins protobuf-php/protobuf 0.1.3
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-nested-message/   nested_message -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/Protobuf/php/protobuf-php
composer install --no-interaction --no-scripts --no-plugins
php instances/01-nested-message/pov/main.php
```
The runner escalates the input and ends on an uncatchable fatal (`Allowed memory size …
exhausted` = out-of-memory, or `Maximum call stack size … reached` = stack overflow) or the
60-second watchdog (`timeout reached`). Per-level output matches the other ecosystems' PoVs.
