# pongo2 — 03-recursive-macro

- **pov**: `Templating/go/pongo2/instances/03-recursive-macro/pov`
- **timestamp**: 2026-08-30T13:23:23+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 10,767 is 79 bytes, generated in 0ms and consumed in 17,986ms
input at level 10,768 started
input at level 10,768 is 79 bytes, generated in 1ms and consumed in 7,059ms
input at level 10,769 started
input at level 10,769 is 79 bytes, generated in 0ms and consumed in 7,150ms
input at level 10,770 started
input at level 10,770 is 79 bytes, generated in 0ms and consumed in 7,455ms
input at level 10,771 started
input at level 10,771 is 79 bytes, generated in 0ms and consumed in 20,491ms
input at level 10,772 started
input at level 10,772 is 79 bytes, generated in 0ms and consumed in 7,084ms
input at level 10,773 started
...
timeout reached
reached level 10773
```
