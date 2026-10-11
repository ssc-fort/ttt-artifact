# json-gold — 01-nested-node-expansion

- **pov**: `json-ld/go/json-gold/instances/01-nested-node-expansion/pov`
- **timestamp**: 2026-08-30T12:48:38+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 9,996 is 199,923 bytes, generated in 12ms and consumed in 10,111ms
input at level 9,997 started
input at level 9,997 is 199,943 bytes, generated in 43ms and consumed in 10,077ms
input at level 9,998 started
input at level 9,998 is 199,963 bytes, generated in 16ms and consumed in 16,964ms
input at level 9,999 started
input at level 9,999 is 199,983 bytes, generated in 11ms and consumed in 9,019ms
input at level 10,000 started
input at level 10,000 is 200,003 bytes, generated in 14ms and consumed in 8,840ms
input at level 10,001 started
input at level 10,002 started
input at level 10,003 started
...
timeout reached
reached level 10003
--- other exception stacktrace started here --- 
at input level 10001 (consumption)
*json.SyntaxError: invalid character '{' exceeded max depth
--- other exception stacktrace ends here --- 
consumer rejected generated inputs; first at level 10001: *json.SyntaxError
```
