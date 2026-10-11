# yaml.v3 — 01-nested-sequence

- **pov**: `YAML/go/yaml.v3/instances/01-nested-sequence/pov`
- **timestamp**: 2026-08-30T13:38:49+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 9,996 is 19,992 bytes, generated in 1ms and consumed in 4,921ms
input at level 9,997 started
input at level 9,997 is 19,994 bytes, generated in 1ms and consumed in 5,740ms
input at level 9,998 started
input at level 9,998 is 19,996 bytes, generated in 1ms and consumed in 5,619ms
input at level 9,999 started
input at level 9,999 is 19,998 bytes, generated in 1ms and consumed in 5,027ms
input at level 10,000 started
input at level 10,000 is 20,000 bytes, generated in 1ms and consumed in 5,509ms
input at level 10,001 started
input at level 10,002 started
input at level 10,003 started
...
timeout reached
reached level 10003
--- other exception stacktrace started here --- 
at input level 10001 (consumption)
exceeded-max-depth-of-10000: yaml: exceeded max depth of 10000
--- other exception stacktrace ends here --- 
consumer rejected generated inputs; first at level 10001: exceeded-max-depth-of-10000
```
