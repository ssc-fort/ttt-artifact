# System.Linq.Dynamic.Core — 01-nested-parens

- **pov**: `EL/nuget/System.Linq.Dynamic.Core/instances/01-nested-parens/pov`
- **timestamp**: 2026-12-08T13:29:55+1300
- **result**: stackoverflow
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
input at level 242 is 485 bytes, generated in 0ms and consumed in 0ms
input at level 243 started
input at level 243 is 487 bytes, generated in 0ms and consumed in 0ms
input at level 244 started
input at level 244 is 489 bytes, generated in 0ms and consumed in 0ms
input at level 245 started
input at level 245 is 491 bytes, generated in 0ms and consumed in 0ms
input at level 246 started
input at level 246 is 493 bytes, generated in 0ms and consumed in 0ms
input at level 247 started
input at level 247 is 495 bytes, generated in 0ms and consumed in 0ms
input at level 248 started
...
Stack overflow.
Repeated 248 times:
--------------------------------
   at System.Linq.Dynamic.Core.Parser.ExpressionParser.ParseAdditive()
```
