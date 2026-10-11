# gqlparser — 03-directive-overload

- **pov**: `GraphQL/go/gqlparser/instances/03-directive-overload/pov`
- **timestamp**: 2026-08-30T12:41:35+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 34,290 is 102,878 bytes, generated in 4ms and consumed in 3,422ms
input at level 34,291 started
input at level 34,291 is 102,881 bytes, generated in 4ms and consumed in 3,538ms
input at level 34,292 started
input at level 34,292 is 102,884 bytes, generated in 4ms and consumed in 3,573ms
input at level 34,293 started
input at level 34,293 is 102,887 bytes, generated in 4ms and consumed in 3,520ms
input at level 34,294 started
input at level 34,294 is 102,890 bytes, generated in 4ms and consumed in 5,468ms
input at level 34,295 started
input at level 34,295 is 102,893 bytes, generated in 14ms and consumed in 5,568ms
input at level 34,296 started
...
timeout reached
reached level 34296
```
