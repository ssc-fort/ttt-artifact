# xpath — 01-nested-parens

- **pov**: `XSLT-XPath/go/xpath/instances/01-nested-parens/pov`
- **timestamp**: 2026-08-30T13:30:43+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 195 is 391 bytes, generated in 0ms and consumed in 41ms
input at level 196 started
input at level 196 is 393 bytes, generated in 0ms and consumed in 41ms
input at level 197 started
input at level 197 is 395 bytes, generated in 0ms and consumed in 41ms
input at level 198 started
input at level 198 is 397 bytes, generated in 0ms and consumed in 41ms
input at level 199 started
input at level 199 is 399 bytes, generated in 0ms and consumed in 41ms
input at level 200 started
input at level 201 started
input at level 202 started
...
timeout reached
reached level 202
--- other exception stacktrace started here --- 
at input level 200 (consumption)
the-xpath-query-is-too-complex(depth->-200): the xpath query is too complex(depth > 200)
--- other exception stacktrace ends here --- 
consumer rejected generated inputs; first at level 200: the-xpath-query-is-too-complex(depth->-200)
```
