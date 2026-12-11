# DynamicExpresso.Core — 01-nested-parens

- **pov**: `EL/nuget/DynamicExpresso.Core/instances/01-nested-parens/pov`
- **timestamp**: 2026-12-08T13:28:16+1300
- **result**: stackoverflow (rc=134)
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
exit 134; most frequent managed frames:
 353    at DynamicExpresso.Parsing.Parser.ParseLogicalOr()
 353    at DynamicExpresso.Parsing.Parser.ParseExpressionSegment()
 353    at DynamicExpresso.Parsing.Parser.ParseConditionalOr()
 353    at DynamicExpresso.Parsing.Parser.ParseConditionalAnd()
```
