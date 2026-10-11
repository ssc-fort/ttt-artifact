# protobuf — 02-wide-fields

- **pov**: `Protobuf/go/protobuf/instances/02-wide-fields/pov`
- **timestamp**: 2026-08-30T13:12:13+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 11,049 is 2,209,800 bytes, generated in 357ms and consumed in 10,299ms
input at level 11,050 started
input at level 11,050 is 2,210,000 bytes, generated in 327ms and consumed in 10,331ms
input at level 11,051 started
input at level 11,051 is 2,210,200 bytes, generated in 311ms and consumed in 10,242ms
input at level 11,052 started
input at level 11,052 is 2,210,400 bytes, generated in 298ms and consumed in 10,575ms
input at level 11,053 started
input at level 11,053 is 2,210,600 bytes, generated in 358ms and consumed in 10,422ms
input at level 11,054 started
input at level 11,054 is 2,210,800 bytes, generated in 313ms and consumed in 10,282ms
input at level 11,055 started
...
timeout reached
reached level 11055
```
