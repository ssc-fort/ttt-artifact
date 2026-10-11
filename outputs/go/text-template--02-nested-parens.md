# text-template — 02-nested-parens

- **pov**: `Templating/go/text-template/instances/02-nested-parens/pov`
- **timestamp**: 2026-08-30T13:25:25+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 9,996 is 19,997 bytes, generated in 1ms and consumed in 1,555ms
input at level 9,997 started
input at level 9,997 is 19,999 bytes, generated in 1ms and consumed in 1,571ms
input at level 9,998 started
input at level 9,998 is 20,001 bytes, generated in 1ms and consumed in 2,851ms
input at level 9,999 started
input at level 9,999 is 20,003 bytes, generated in 1ms and consumed in 1,562ms
input at level 10,000 started
input at level 10,000 is 20,005 bytes, generated in 23ms and consumed in 2,541ms
input at level 10,001 started
input at level 10,002 started
input at level 10,003 started
...
timeout reached
reached level 10003
--- other exception stacktrace started here --- 
at input level 10001 (consumption)
pov:1:-max-expression-depth-exceeded: template: pov:1: max expression depth exceeded
--- other exception stacktrace ends here --- 
consumer rejected generated inputs; first at level 10001: pov:1:-max-expression-depth-exceeded
```
