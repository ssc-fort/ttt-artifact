# graphql-php — 02-wide-fields

- **pov**: `GraphQL/php/graphql-php/instances/02-wide-fields/pov`
- **timestamp**: 2026-12-11T20:44:52+13:00
- **result**: out-of-memory
- **depth at failure**: n ≈ 262,144 (nesting depth / element count), 524,290-byte input — reached over 18 doubling steps (n = 1, 2, 4, …)
- **basis**: out-of-memory — PHP fatal 'Allowed memory size of 134217728 bytes exhausted' (memory_limit=128M, exit 255)
- **runner**: php (laughter-scanner sweep run; bwrap no-net + ro-fs, 128M memory_limit, 64 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter; the harness doubles it each step, so the step count is log₂(n). Per-level timings were not persisted.*

## trace

```
captured stderr tail (PHP fatal / stack-trace footer):
#0 /home/elliott/laughter-scanner/php/packages/webonyx-graphql-php-v15.39.0/src/Language/Lexer.php(310): GraphQL\Language\Token->__construct()
#1 {main}
```
