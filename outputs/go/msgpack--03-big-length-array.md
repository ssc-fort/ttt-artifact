# msgpack — 03-big-length-array

- **pov**: `MessagePack/go/msgpack/instances/03-big-length-array/pov`
- **timestamp**: 2026-08-30T13:06:07+1200
- **result**: out-of-memory
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 1 started
input at level 2 started
...
watchdog: live heap passed 4.0 GB and is still growing -> would OOM
reached level 2
--- other exception stacktrace started here --- 
at input level 1 (consumption)
EOF: EOF
--- other exception stacktrace ends here --- 
other error: EOF (first seen at level 1, consumption)
--- other exception stacktrace started here --- 
at input level 1 (consumption)
EOF: EOF
--- other exception stacktrace ends here --- 
other error: EOF (first seen at level 1, consumption)
```
