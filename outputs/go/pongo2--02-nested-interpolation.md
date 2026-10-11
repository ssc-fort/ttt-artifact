# pongo2 — 02-nested-interpolation

- **pov**: `Templating/go/pongo2/instances/02-nested-interpolation/pov`
- **timestamp**: 2026-08-30T13:22:22+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 11,225 is 44,907 bytes, generated in 4ms and consumed in 14,514ms
input at level 11,226 started
input at level 11,226 is 44,911 bytes, generated in 4ms and consumed in 23,754ms
input at level 11,227 started
input at level 11,227 is 44,915 bytes, generated in 3ms and consumed in 6,173ms
input at level 11,228 started
input at level 11,228 is 44,919 bytes, generated in 4ms and consumed in 16,088ms
input at level 11,229 started
input at level 11,229 is 44,923 bytes, generated in 3ms and consumed in 16,780ms
input at level 11,230 started
input at level 11,230 is 44,927 bytes, generated in 3ms and consumed in 18,646ms
input at level 11,231 started
...
timeout reached
reached level 11231
```
