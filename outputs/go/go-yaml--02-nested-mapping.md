# go-yaml — 02-nested-mapping

- **pov**: `YAML/go/go-yaml/instances/02-nested-mapping/pov`
- **timestamp**: 2026-08-30T13:35:46+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 4,995 is 24,976 bytes, generated in 2ms and consumed in 10,611ms
input at level 4,996 started
input at level 4,996 is 24,981 bytes, generated in 3ms and consumed in 11,921ms
input at level 4,997 started
input at level 4,997 is 24,986 bytes, generated in 3ms and consumed in 12,118ms
input at level 4,998 started
input at level 4,998 is 24,991 bytes, generated in 2ms and consumed in 12,820ms
input at level 4,999 started
input at level 4,999 is 24,996 bytes, generated in 4ms and consumed in 12,611ms
input at level 5,000 started
input at level 5,001 started
input at level 5,002 started
...
timeout reached
reached level 5002
--- other exception stacktrace started here --- 
at input level 5000 (consumption)
exceeded-max-depth: exceeded max depth
--- other exception stacktrace ends here --- 
consumer rejected generated inputs; first at level 5000: exceeded-max-depth
```
