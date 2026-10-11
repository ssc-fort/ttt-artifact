# expr — 01-nested-parens

- **pov**: `EL/go/expr/instances/01-nested-parens/pov`
- **timestamp**: 2026-08-30T12:35:30+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 33,217 is 66,435 bytes, generated in 5ms and consumed in 8,818ms
input at level 33,218 started
input at level 33,218 is 66,437 bytes, generated in 5ms and consumed in 3,154ms
input at level 33,219 started
input at level 33,219 is 66,439 bytes, generated in 5ms and consumed in 3,082ms
input at level 33,220 started
input at level 33,220 is 66,441 bytes, generated in 4ms and consumed in 3,100ms
input at level 33,221 started
input at level 33,221 is 66,443 bytes, generated in 4ms and consumed in 5,139ms
input at level 33,222 started
input at level 33,222 is 66,445 bytes, generated in 4ms and consumed in 7,304ms
input at level 33,223 started
...
timeout reached
reached level 33223
```
