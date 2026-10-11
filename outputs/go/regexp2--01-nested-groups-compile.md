# regexp2 — 01-nested-groups-compile

- **pov**: `Regex/go/regexp2/instances/01-nested-groups-compile/pov`
- **timestamp**: 2026-08-30T13:14:15+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 15,498 is 30,997 bytes, generated in 4ms and consumed in 7,546ms
input at level 15,499 started
input at level 15,499 is 30,999 bytes, generated in 3ms and consumed in 9,754ms
input at level 15,500 started
input at level 15,500 is 31,001 bytes, generated in 4ms and consumed in 9,761ms
input at level 15,501 started
input at level 15,501 is 31,003 bytes, generated in 5ms and consumed in 8,500ms
input at level 15,502 started
input at level 15,502 is 31,005 bytes, generated in 8ms and consumed in 9,145ms
input at level 15,503 started
input at level 15,503 is 31,007 bytes, generated in 4ms and consumed in 9,969ms
input at level 15,504 started
...
timeout reached
reached level 15504
```
