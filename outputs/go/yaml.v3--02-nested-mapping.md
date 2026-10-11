# yaml.v3 — 02-nested-mapping

- **pov**: `YAML/go/yaml.v3/instances/02-nested-mapping/pov`
- **timestamp**: 2026-08-30T13:39:49+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 9,996 is 49,981 bytes, generated in 4ms and consumed in 9,448ms
input at level 9,997 started
input at level 9,997 is 49,986 bytes, generated in 11ms and consumed in 8,761ms
input at level 9,998 started
input at level 9,998 is 49,991 bytes, generated in 4ms and consumed in 9,391ms
input at level 9,999 started
input at level 9,999 is 49,996 bytes, generated in 3ms and consumed in 7,956ms
input at level 10,000 started
input at level 10,000 is 50,001 bytes, generated in 4ms and consumed in 9,591ms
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
