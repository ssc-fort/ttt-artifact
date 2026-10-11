# goldmark — 03-nested-emphasis

- **pov**: `Markdown/go/goldmark/instances/03-nested-emphasis/pov`
- **timestamp**: 2026-08-30T13:02:04+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 45,382 is 90,765 bytes, generated in 4ms and consumed in 2,718ms
input at level 45,383 started
input at level 45,383 is 90,767 bytes, generated in 4ms and consumed in 2,667ms
input at level 45,384 started
input at level 45,384 is 90,769 bytes, generated in 4ms and consumed in 2,851ms
input at level 45,385 started
input at level 45,385 is 90,771 bytes, generated in 5ms and consumed in 2,646ms
input at level 45,386 started
input at level 45,386 is 90,773 bytes, generated in 3ms and consumed in 3,294ms
input at level 45,387 started
input at level 45,387 is 90,775 bytes, generated in 4ms and consumed in 1,847ms
input at level 45,388 started
...
timeout reached
reached level 45388
```
