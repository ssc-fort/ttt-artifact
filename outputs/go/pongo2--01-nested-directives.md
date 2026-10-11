# pongo2 — 01-nested-directives

- **pov**: `Templating/go/pongo2/instances/01-nested-directives/pov`
- **timestamp**: 2026-08-30T13:21:21+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 10,194 is 214,075 bytes, generated in 11ms and consumed in 12,269ms
input at level 10,195 started
input at level 10,195 is 214,096 bytes, generated in 11ms and consumed in 10,060ms
input at level 10,196 started
input at level 10,196 is 214,117 bytes, generated in 12ms and consumed in 12,739ms
input at level 10,197 started
input at level 10,197 is 214,138 bytes, generated in 24ms and consumed in 10,962ms
input at level 10,198 started
input at level 10,198 is 214,159 bytes, generated in 12ms and consumed in 12,909ms
input at level 10,199 started
input at level 10,199 is 214,180 bytes, generated in 9ms and consumed in 12,355ms
input at level 10,200 started
...
timeout reached
reached level 10200
```
