# toml — 02-nested-inline-table

- **pov**: `TOML/go/toml/instances/02-nested-inline-table/pov`
- **timestamp**: 2026-08-30T13:28:27+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 1,642 is 6,573 bytes, generated in 1ms and consumed in 109,621ms
input at level 1,643 started
input at level 1,643 is 6,577 bytes, generated in 2ms and consumed in 110,471ms
input at level 1,644 started
input at level 1,644 is 6,581 bytes, generated in 1ms and consumed in 105,723ms
input at level 1,645 started
input at level 1,645 is 6,585 bytes, generated in 2ms and consumed in 109,121ms
input at level 1,646 started
input at level 1,646 is 6,589 bytes, generated in 2ms and consumed in 107,498ms
input at level 1,647 started
input at level 1,647 is 6,593 bytes, generated in 2ms and consumed in 109,907ms
input at level 1,648 started
...
timeout reached
reached level 1648
```
