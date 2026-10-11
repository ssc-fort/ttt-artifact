# cbor — 03-big-length-string

- **pov**: `CBOR/go/cbor/instances/03-big-length-string/pov`
- **timestamp**: 2026-08-30T12:33:28+1200
- **result**: other error (unexpected-EOF)
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 1 started
input at level 2 started
input at level 3 started
...
input at level 1 started
--- other exception stacktrace started here --- 
at input level 1 (consumption)
unexpected-EOF: unexpected EOF
--- other exception stacktrace ends here --- 
input at level 2 started
input at level 3 started
consumer rejected generated inputs; first at level 1: unexpected-EOF
timeout reached
reached level 3
--- other exception stacktrace started here --- 
at input level 1 (consumption)
unexpected-EOF: unexpected EOF
--- other exception stacktrace ends here --- 
other error: unexpected-EOF (first seen at level 1, consumption)
--- other exception stacktrace started here --- 
at input level 1 (consumption)
unexpected-EOF: unexpected EOF
--- other exception stacktrace ends here --- 
consumer rejected generated inputs; first at level 1: unexpected-EOF
```
