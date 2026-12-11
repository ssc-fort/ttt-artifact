# justinrainbow — 02-deep-nested

- **pov**: `JSONSchema/php/justinrainbow/instances/02-deep-nested/pov`
- **timestamp**: 2026-12-11T20:44:52+13:00
- **result**: out-of-memory
- **depth at failure**: n ≈ 4,096 (nesting depth / element count), 8,192-byte input — reached over 12 doubling steps (n = 1, 2, 4, …)
- **basis**: out-of-memory — PHP fatal 'Allowed memory size of 134217728 bytes exhausted' (memory_limit=128M, exit 255)
- **runner**: php (laughter-scanner sweep run; bwrap no-net + ro-fs, 128M memory_limit, 64 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter; the harness doubles it each step, so the step count is log₂(n). Per-level timings were not persisted.*

## trace

```
captured stderr tail (PHP fatal / stack-trace footer):
#0 /home/elliott/laughter-scanner/php/harness/drivers/justinrainbow/vendor/justinrainbow/json-schema/src/JsonSchema/Entity/JsonPointer.php(125): array_map()
#1 {main}
```
