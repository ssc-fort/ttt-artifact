# protobuf-php — 01-nested-message

- **pov**: `Protobuf/php/protobuf-php/instances/01-nested-message/pov`
- **timestamp**: 2026-11-25T19:50:42+13:00
- **result**: stackoverflow
- **depth at failure**: n ≈ 131,072 (nesting depth / element count), 262,144-byte input — reached over 17 doubling steps (n = 1, 2, 4, …)
- **basis**: stack overflow — stderr matched `Maximum call stack size of N bytes reached` or SIGSEGV, exit 139
- **runner**: php (laughter-scanner sandboxed run; bwrap no-net + ro-fs, memory_limit=128M, 64 MiB input cap, 60 s watchdog)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the study's runner.*

## trace

```
(no stderr was captured for this run)
```
