# Tomlyn — 01-nested-array

- **pov**: `TOML/nuget/Tomlyn/instances/01-nested-array/pov`
- **timestamp**: 2026-12-08T13:44:51+1300
- **result**: timeout
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
input at level 279323 started
input at level 279324 started
input at level 279325 started
input at level 279326 started
input at level 279327 started
input at level 279328 started
input at level 279329 started
input at level 279330 started
input at level 279331 started
input at level 279332 started
input at level 279333 started
input at level 279334 started
...
timeout reached
reached level 279332
consumer rejected generated inputs; first at level 64: TomlException
--- other exception stacktrace started here --- 
at input level 64 (consumption)
Tomlyn.TomlException: (1,68) : error : The maximum depth of 64 has been exceeded. Change TomlSerializerOptions.MaxDepth to allow deeper nesting.
   at Tomlyn.Helpers.TomlDepthHelper.ThrowDepthExceeded(Int32 effectiveMaxDepth, Nullable`1 span)
   at Tomlyn.Parsing.TomlParser.MoveNext()
   at Tomlyn.Serialization.TomlReader.Read()
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadArrayValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadArrayValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadArrayValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadArrayValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadArrayValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadArrayValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadArrayValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadArrayValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadArrayValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadArrayValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadArrayValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadArrayValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadArrayValue(TomlReader reader)
   at Tomlyn.Serialization.Converters.TomlUntypedObjectConverter.ReadValue(TomlReader reader)
--- other exception stacktrace ends here --- 
note: TomlException first seen at level 64 (consumption); earlier level(s) consumed cleanly
```
