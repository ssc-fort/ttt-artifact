# xpath — 04-flat-arithmetic

- **pov**: `XSLT-XPath/go/xpath/instances/04-flat-arithmetic/pov`
- **timestamp**: 2026-08-30T13:33:45+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 1,019 is 2,039 bytes, generated in 0ms and consumed in 97ms
input at level 1,020 started
input at level 1,020 is 2,041 bytes, generated in 0ms and consumed in 97ms
input at level 1,021 started
input at level 1,021 is 2,043 bytes, generated in 0ms and consumed in 97ms
input at level 1,022 started
input at level 1,022 is 2,045 bytes, generated in 0ms and consumed in 97ms
input at level 1,023 started
input at level 1,023 is 2,047 bytes, generated in 0ms and consumed in 97ms
input at level 1,024 started
input at level 1,025 started
input at level 1,026 started
...
timeout reached
reached level 1026
--- other exception stacktrace started here --- 
at input level 1024 (consumption)
the-xpath-expressions-is-too-complex: the xpath expressions is too complex
--- other exception stacktrace ends here --- 
consumer rejected generated inputs; first at level 1024: the-xpath-expressions-is-too-complex
```
