# protobuf-php — 01-nested-message

- **pov**: `Protobuf/php/protobuf-php/instances/01-nested-message/pov`
- **timestamp**: 2026-12-11T20:44:52+13:00
- **result**: stackoverflow
- **depth at failure**: n ≈ 131,072 (nesting depth / element count), 262,144-byte input — reached over 17 doubling steps (n = 1, 2, 4, …)
- **basis**: stack overflow — PHP C-stack exhausted (SIGSEGV / 'Maximum call stack size reached')
- **runner**: php (laughter-scanner sweep run; bwrap no-net + ro-fs, 128M memory_limit, 64 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter; the harness doubles it each step, so the step count is log₂(n). Per-level timings were not persisted.*

## trace

```
no process-level failure captured (sweep signal: stack_overflow).
reached n=131,072 (262,144 B) over 17 doubling steps.
```
