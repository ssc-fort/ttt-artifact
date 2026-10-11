# canvas — 02-nested-svg

- **pov**: `SVG/go/canvas/instances/02-nested-svg/pov`
- **timestamp**: 2026-08-30T13:16:17+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 5,576 is 1,226,773 bytes, generated in 145ms and consumed in 22,148ms
input at level 5,577 started
input at level 5,577 is 1,226,993 bytes, generated in 93ms and consumed in 22,352ms
input at level 5,578 started
input at level 5,578 is 1,227,213 bytes, generated in 113ms and consumed in 20,328ms
input at level 5,579 started
input at level 5,579 is 1,227,433 bytes, generated in 57ms and consumed in 23,696ms
input at level 5,580 started
input at level 5,580 is 1,227,653 bytes, generated in 90ms and consumed in 24,066ms
input at level 5,581 started
input at level 5,581 is 1,227,873 bytes, generated in 116ms and consumed in 19,119ms
input at level 5,582 started
...
timeout reached
reached level 5582
```
