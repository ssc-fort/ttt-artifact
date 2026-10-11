# gqlparser — 02-nested-fragments

- **pov**: `GraphQL/go/gqlparser/instances/02-nested-fragments/pov`
- **timestamp**: 2026-08-30T12:40:34+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 13,448 is 585,322 bytes, generated in 1,351ms and consumed in 7,577ms
input at level 13,449 started
input at level 13,449 is 585,368 bytes, generated in 1,381ms and consumed in 7,523ms
input at level 13,450 started
input at level 13,450 is 585,414 bytes, generated in 1,319ms and consumed in 7,610ms
input at level 13,451 started
input at level 13,451 is 585,460 bytes, generated in 1,269ms and consumed in 7,761ms
input at level 13,452 started
input at level 13,452 is 585,506 bytes, generated in 1,303ms and consumed in 7,592ms
input at level 13,453 started
input at level 13,453 is 585,552 bytes, generated in 1,296ms and consumed in 7,792ms
input at level 13,454 started
...
timeout reached
reached level 13454
```
