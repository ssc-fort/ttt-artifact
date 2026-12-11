# JsonSchema.Net — 01-recursive-ref

- **pov**: `JSONSchema/nuget/JsonSchema.Net/instances/01-recursive-ref/pov`
- **timestamp**: 2026-12-08T13:33:00+1300
- **result**: stackoverflow
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
input at level 205 is 1847 bytes, generated in 0ms and consumed in 4ms
input at level 206 started
input at level 206 is 1856 bytes, generated in 0ms and consumed in 3ms
input at level 207 started
input at level 207 is 1865 bytes, generated in 0ms and consumed in 4ms
input at level 208 started
input at level 208 is 1874 bytes, generated in 0ms and consumed in 3ms
input at level 209 started
input at level 209 is 1883 bytes, generated in 0ms and consumed in 3ms
input at level 210 started
input at level 210 is 1892 bytes, generated in 0ms and consumed in 5ms
input at level 211 started
...
Stack overflow.
   at Json.Pointer.JsonPointer.Evaluate(System.Text.Json.JsonElement)
   at Json.Schema.Keywords.PropertiesKeyword.Evaluate(Json.Schema.KeywordData, Json.Schema.EvaluationContext)
   at Json.Schema.JsonSchemaNode.Evaluate(Json.Schema.EvaluationContext)
```
