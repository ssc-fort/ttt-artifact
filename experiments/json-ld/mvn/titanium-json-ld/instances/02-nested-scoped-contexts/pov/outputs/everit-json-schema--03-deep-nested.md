# everit-json-schema — 03-deep-nested

- **pov**: `JSONSchema/erosb/instances/03-deep-nested/pov`
- **timestamp**: 2026-07-28T14:14:18+1200
- **result**: other (rc=1)
- **main**: `io.github.ssc_fort.pov.jsonschema.Main`

## trace

```
input at level 2,154 is 92,665 bytes, generated in 2,289ms and consumed in 55,354ms
input at level 2,155 is 92,708 bytes, generated in 2,327ms and consumed in 55,814ms
input at level 2,156 is 92,751 bytes, generated in 2,301ms and consumed in 55,362ms
input at level 2,157 is 92,794 bytes, generated in 2,445ms and consumed in 55,224ms
input at level 2,158 is 92,837 bytes, generated in 2,279ms and consumed in 54,786ms
input at level 2,159 is 92,880 bytes, generated in 2,330ms and consumed in 70,191ms
input at level 2,160 is 92,923 bytes, generated in 2,303ms and consumed in 55,226ms
input at level 2,161 is 92,966 bytes, generated in 2,305ms and consumed in 55,266ms
input at level 2,162 is 93,009 bytes, generated in 2,277ms and consumed in 55,184ms
input at level 2,163 is 93,052 bytes, generated in 2,299ms and consumed in 55,091ms
input at level 2,164 is 93,095 bytes, generated in 2,311ms and consumed in 55,262ms
input at level 2,165 is 93,138 bytes, generated in 2,295ms and consumed in 67,335ms
...
	at org.everit.json.schema.loader.TypeBasedSchemaExtractor.extract(SchemaExtractor.java:253)
	at org.everit.json.schema.loader.AbstractSchemaExtractor.extract(SchemaExtractor.java:114)
	at org.everit.json.schema.loader.SchemaLoader.runSchemaExtractors(SchemaLoader.java:424)
	at org.everit.json.schema.loader.SchemaLoader.loadSchemaObject(SchemaLoader.java:388)
	at org.everit.json.schema.loader.JsonValue$Multiplexer.requireAny(JsonValue.java:47)
	at org.everit.json.schema.loader.SchemaLoader.load(SchemaLoader.java:462)
	at org.everit.json.schema.loader.SchemaLoader.loadChild(SchemaLoader.java:466)
	at org.everit.json.schema.loader.ObjectSchemaLoader.addPropertySchemaDefinition(ObjectSchemaLoader.java:70)
	at org.everit.json.schema.loader.ObjectSchemaLoader.lambda$populatePropertySchemas$9(ObjectSchemaLoader.java:64)
	at org.everit.json.schema.loader.JsonObject.iterateOnEntry(JsonObject.java:84)
	at org.everit.json.schema.loader.JsonObject.lambda$forEach$1(JsonObject.java:79)
	at java.base/java.util.HashMap$EntrySet.forEach(HashMap.java:1134)
	at org.everit.json.schema.loader.JsonObject.forEach(JsonObject.java:79)
	at org.everit.json.schema.loader.ObjectSchemaLoader.populatePropertySchemas(ObjectSchemaLoader.java:61)
	at org.everit.json.schema.loader.ObjectSchemaLoader.lambda$load$0(ObjectSchemaLoader.java:32)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at org.everit.json.schema.loader.ObjectSchemaLoader.load(ObjectSchemaLoader.java:32)
	at org.everit.json.schema.loader.AbstractSchemaExtractor.buildObjectSchema(SchemaExtractor.java:139)
	at org.everit.json.schema.loader.TypeBasedSchemaExtractor.loadForExplicitType(SchemaExtractor.java:283)
	at org.everit.json.schema.loader.JsonValue$Multiplexer.requireAny(JsonValue.java:47)
	at org.everit.json.schema.loader.TypeBasedSchemaExtractor.extract(SchemaExtractor.java:253)
	at org.everit.json.schema.loader.AbstractSchemaExtractor.extract(SchemaExtractor.java:114)
	at org.everit.json.schema.loader.SchemaLoader.runSchemaExtractors(SchemaLoader.java:424)
	at org.everit.json.schema.loader.SchemaLoader.loadSchemaObject(SchemaLoader.java:388)
	at org.everit.json.schema.loader.JsonValue$Multiplexer.requireAny(JsonValue.java:47)
	at org.everit.json.schema.loader.SchemaLoader.load(SchemaLoader.java:462)
	at org.everit.json.schema.loader.SchemaLoader.loadChild(SchemaLoader.java:466)
	at org.everit.json.schema.loader.ObjectSchemaLoader.addPropertySchemaDefinition(ObjectSchemaLoader.java:70)
	at org.everit.json.schema.loader.ObjectSchemaLoader.lambda$populatePropertySchemas$9(ObjectSchemaLoader.java:64)
	at org.everit.json.schema.loader.JsonObject.iterateOnEntry(JsonObject.java:84)
	at org.everit.json.schema.loader.JsonObject.lambda$forEach$1(JsonObject.java:79)
	at java.base/java.util.HashMap$EntrySet.forEach(HashMap.java:1134)
	at org.everit.json.schema.loader.JsonObject.forEach(JsonObject.java:79)
	at org.everit.json.schema.loader.ObjectSchemaLoader.populatePropertySchemas(ObjectSchemaLoader.java:61)
	at org.everit.json.schema.loader.ObjectSchemaLoader.lambda$load$0(ObjectSchemaLoader.java:32)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at org.everit.json.schema.loader.ObjectSchemaLoader.load(ObjectSchemaLoader.java:32)
	at org.everit.json.schema.loader.AbstractSchemaExtractor.buildObjectSchema(SchemaExtractor.java:139)
	at org.everit.json.schema.loader.TypeBasedSchemaExtractor.loadForExplicitType(SchemaExtractor.java:283)
	at org.everit.json.schema.loader.JsonValue$Multiplexer.requireAny(JsonValue.java:47)
```
