# yaml.v3 — 03-alias-bomb

- **pov**: `YAML/go/yaml.v3/instances/03-alias-bomb/pov`
- **timestamp**: 2026-08-30T13:40:50+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 5 is 94 bytes, generated in 1ms and consumed in 62ms
input at level 6 started
input at level 6 is 112 bytes, generated in 1ms and consumed in 122ms
input at level 7 started
input at level 7 is 130 bytes, generated in 1ms and consumed in 207ms
input at level 8 started
input at level 8 is 148 bytes, generated in 2ms and consumed in 401ms
input at level 9 started
input at level 9 is 166 bytes, generated in 5ms and consumed in 786ms
input at level 10 started
input at level 11 started
input at level 12 started
...
timeout reached
reached level 12
--- other exception stacktrace started here --- 
at input level 10 (consumption)
document-contains-excessive-aliasing: yaml: document contains excessive aliasing
--- other exception stacktrace ends here --- 
consumer rejected generated inputs; first at level 10: document-contains-excessive-aliasing
```
