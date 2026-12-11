# NJsonSchema — 01-recursive-ref

- **pov**: `JSONSchema/nuget/NJsonSchema/instances/01-recursive-ref/pov`
- **timestamp**: 2026-12-08T13:33:02+1300
- **result**: stackoverflow
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
input at level 3141 is 28271 bytes, generated in 0ms and consumed in 25ms
input at level 3142 started
input at level 3142 is 28280 bytes, generated in 0ms and consumed in 10ms
input at level 3143 started
input at level 3143 is 28289 bytes, generated in 0ms and consumed in 19ms
input at level 3144 started
input at level 3144 is 28298 bytes, generated in 0ms and consumed in 24ms
input at level 3145 started
input at level 3145 is 28307 bytes, generated in 0ms and consumed in 12ms
input at level 3146 started
input at level 3146 is 28316 bytes, generated in 0ms and consumed in 21ms
input at level 3147 started
...
Stack overflow.
Repeated 3148 times:
--------------------------------
   at NJsonSchema.Validation.JsonSchemaValidator.ValidateProperties(Newtonsoft.Json.Linq.JToken, NJsonSchema.JsonSchema, NJsonSchema.SchemaType, System.String, System.String, System.Collections.Generic.List`1<NJsonSchema.Validation.ValidationError>)
```
