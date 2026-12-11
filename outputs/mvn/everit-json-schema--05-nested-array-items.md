# everit-json-schema — 05-nested-array-items

- **pov**: `JSONSchema/mvn/erosb/instances/05-nested-array-items/pov`
- **timestamp**: 2026-08-12T22:55:12+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.jsonschema.Main`)

## trace

```
input at level 2,280 is 61,602 bytes, generated in 786ms and consumed in 43,198ms
input at level 2,281 started
input at level 2,281 is 61,629 bytes, generated in 780ms and consumed in 42,553ms
input at level 2,282 started
input at level 2,282 is 61,656 bytes, generated in 777ms and consumed in 43,217ms
input at level 2,283 started
input at level 2,283 is 61,683 bytes, generated in 788ms and consumed in 46,977ms
input at level 2,284 started
input at level 2,284 is 61,710 bytes, generated in 795ms and consumed in 42,869ms
input at level 2,285 started
input at level 2,285 is 61,737 bytes, generated in 793ms and consumed in 43,301ms
input at level 2,286 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at java.base/java.util.AbstractCollection.addAll(AbstractCollection.java:337)
	at java.base/java.util.HashSet.<init>(HashSet.java:121)
	at org.everit.json.schema.loader.ProjectedJsonObject.keySet(ProjectedJsonObject.java:113)
	at org.everit.json.schema.loader.ProjectedJsonObject.keySet(ProjectedJsonObject.java:113)
	at org.everit.json.schema.loader.ProjectedJsonObject.keySet(ProjectedJsonObject.java:113)
	at org.everit.json.schema.loader.ProjectedJsonObject.keySet(ProjectedJsonObject.java:113)
	at org.everit.json.schema.loader.KeyConsumer.keyConsumed(SchemaExtractor.java:46)
	at java.base/java.util.Arrays$ArrayList.forEach(Arrays.java:4305)
	at org.everit.json.schema.loader.AbstractSchemaExtractor.buildNumberSchema(SchemaExtractor.java:148)
	at org.everit.json.schema.loader.TypeBasedSchemaExtractor.loadForExplicitType(SchemaExtractor.java:273)
	at org.everit.json.schema.loader.JsonValue$Multiplexer.requireAny(JsonValue.java:47)
	at org.everit.json.schema.loader.TypeBasedSchemaExtractor.extract(SchemaExtractor.java:253)
	at org.everit.json.schema.loader.AbstractSchemaExtractor.extract(SchemaExtractor.java:114)
	at org.everit.json.schema.loader.SchemaLoader.runSchemaExtractors(SchemaLoader.java:424)
	at org.everit.json.schema.loader.SchemaLoader.loadSchemaObject(SchemaLoader.java:388)
	at org.everit.json.schema.loader.JsonValue$Multiplexer.requireAny(JsonValue.java:47)
	at org.everit.json.schema.loader.SchemaLoader.load(SchemaLoader.java:462)
	at org.everit.json.schema.loader.SchemaLoader.loadChild(SchemaLoader.java:466)
	at org.everit.json.schema.loader.ArraySchemaLoader.lambda$load$2(ArraySchemaLoader.java:49)
	at org.everit.json.schema.loader.JsonValue$VoidMultiplexer.lambda$new$0(JsonValue.java:60)
	at org.everit.json.schema.loader.JsonValue$Multiplexer.requireAny(JsonValue.java:47)
	at org.everit.json.schema.loader.ArraySchemaLoader.lambda$load$4(ArraySchemaLoader.java:51)
	at java.base/java.util.Optional.ifPresent(Optional.java:178)
	at org.everit.json.schema.loader.ArraySchemaLoader.load(ArraySchemaLoader.java:48)
	... (stack frames truncated)
```
