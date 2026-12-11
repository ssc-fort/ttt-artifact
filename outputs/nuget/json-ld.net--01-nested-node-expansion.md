# json-ld.net — 01-nested-node-expansion

- **pov**: `json-ld/nuget/json-ld.net/instances/01-nested-node-expansion/pov`
- **timestamp**: 2026-12-08T13:32:59+1300
- **result**: stackoverflow
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
input at level 275 is 5503 bytes, generated in 0ms and consumed in 1ms
input at level 276 started
input at level 276 is 5523 bytes, generated in 0ms and consumed in 0ms
input at level 277 started
input at level 277 is 5543 bytes, generated in 0ms and consumed in 0ms
input at level 278 started
input at level 278 is 5563 bytes, generated in 0ms and consumed in 0ms
input at level 279 started
input at level 279 is 5583 bytes, generated in 0ms and consumed in 0ms
input at level 280 started
input at level 280 is 5603 bytes, generated in 0ms and consumed in 0ms
input at level 281 started
...
Stack overflow.
Repeated 282 times:
--------------------------------
   at JsonLD.Core.JsonLdApi.Expand(JsonLD.Core.Context, System.String, Newtonsoft.Json.Linq.JToken)
```
