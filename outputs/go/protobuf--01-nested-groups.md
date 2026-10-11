# protobuf — 01-nested-groups

- **pov**: `Protobuf/go/protobuf/instances/01-nested-groups/pov`
- **timestamp**: 2026-10-07T08:55:15+1300
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 9,997 is 19,994 bytes, generated in 6ms and consumed in 91ms
input at level 9,998 started
input at level 9,998 is 19,996 bytes, generated in 6ms and consumed in 94ms
input at level 9,999 started
input at level 9,999 is 19,998 bytes, generated in 6ms and consumed in 91ms
input at level 10,000 started
input at level 10,000 is 20,000 bytes, generated in 6ms and consumed in 88ms
input at level 10,001 started
input at level 10,001 is 20,002 bytes, generated in 6ms and consumed in 108ms
input at level 10,002 started
input at level 10,003 started
input at level 10,004 started
...
timeout reached
reached level 10004
--- other exception stacktrace started here --- 
at input level 10002 (consumption)
*errors.prefixError: proto: cannot parse invalid wire-format data
--- other exception stacktrace ends here --- 
consumer rejected generated inputs; first at level 10002: *errors.prefixError
```
