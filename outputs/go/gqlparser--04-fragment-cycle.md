# gqlparser — 04-fragment-cycle

- **pov**: `GraphQL/go/gqlparser/instances/04-fragment-cycle/pov`
- **timestamp**: 2026-08-30T12:42:36+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 13,707 is 498,666 bytes, generated in 1,019ms and consumed in 7,664ms
input at level 13,708 started
input at level 13,708 is 498,704 bytes, generated in 1,002ms and consumed in 7,642ms
input at level 13,709 started
input at level 13,709 is 498,742 bytes, generated in 1,045ms and consumed in 7,738ms
input at level 13,710 started
input at level 13,710 is 498,780 bytes, generated in 1,074ms and consumed in 7,623ms
input at level 13,711 started
input at level 13,711 is 498,818 bytes, generated in 1,014ms and consumed in 7,702ms
input at level 13,712 started
input at level 13,712 is 498,856 bytes, generated in 1,228ms and consumed in 7,757ms
input at level 13,713 started
...
timeout reached
reached level 13713
```
