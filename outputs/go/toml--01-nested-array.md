# toml — 01-nested-array

- **pov**: `TOML/go/toml/instances/01-nested-array/pov`
- **timestamp**: 2026-08-30T13:27:26+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 23,623 is 47,251 bytes, generated in 4ms and consumed in 4,344ms
input at level 23,624 started
input at level 23,624 is 47,253 bytes, generated in 8ms and consumed in 6,211ms
input at level 23,625 started
input at level 23,625 is 47,255 bytes, generated in 3ms and consumed in 4,154ms
input at level 23,626 started
input at level 23,626 is 47,257 bytes, generated in 3ms and consumed in 6,279ms
input at level 23,627 started
input at level 23,627 is 47,259 bytes, generated in 5ms and consumed in 4,079ms
input at level 23,628 started
input at level 23,628 is 47,261 bytes, generated in 3ms and consumed in 5,287ms
input at level 23,629 started
...
timeout reached
reached level 23629
```
