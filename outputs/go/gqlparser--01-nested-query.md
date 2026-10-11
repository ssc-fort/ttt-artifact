# gqlparser — 01-nested-query

- **pov**: `GraphQL/go/gqlparser/instances/01-nested-query/pov`
- **timestamp**: 2026-08-30T12:39:33+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 9,967 is 29,909 bytes, generated in 10,203ms and consumed in 4,986ms
input at level 9,968 started
input at level 9,968 is 29,912 bytes, generated in 10,390ms and consumed in 6,527ms
input at level 9,969 started
input at level 9,969 is 29,915 bytes, generated in 10,463ms and consumed in 7,020ms
input at level 9,970 started
input at level 9,970 is 29,918 bytes, generated in 10,487ms and consumed in 4,811ms
input at level 9,971 started
input at level 9,971 is 29,921 bytes, generated in 10,458ms and consumed in 5,740ms
input at level 9,972 started
input at level 9,972 is 29,924 bytes, generated in 10,665ms and consumed in 5,644ms
input at level 9,973 started
...
timeout reached
reached level 9973
```
