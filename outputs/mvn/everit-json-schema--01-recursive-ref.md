# everit-json-schema — 01-recursive-ref

- **pov**: `JSONSchema/mvn/erosb/instances/01-recursive-ref/pov`
- **timestamp**: 2026-08-12T22:51:56+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.jsonschema.Main`)

## trace

```
input at level 5,364 is 48,405 bytes, generated in 3,308ms and consumed in 511ms
input at level 5,365 started
input at level 5,365 is 48,414 bytes, generated in 3,369ms and consumed in 515ms
input at level 5,366 started
input at level 5,366 is 48,423 bytes, generated in 3,325ms and consumed in 506ms
input at level 5,367 started
input at level 5,367 is 48,432 bytes, generated in 4,014ms and consumed in 519ms
input at level 5,368 started
input at level 5,368 is 48,441 bytes, generated in 3,376ms and consumed in 519ms
input at level 5,369 started
input at level 5,369 is 48,450 bytes, generated in 3,353ms and consumed in 507ms
input at level 5,370 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at org.everit.json.schema.ObjectSchema.accept(ObjectSchema.java:272)
	at org.everit.json.schema.Visitor.visit(Visitor.java:48)
	at org.everit.json.schema.ValidatingVisitor.visit(ValidatingVisitor.java:59)
	at org.everit.json.schema.ValidatingVisitor.lambda$getFailureOfSchema$2(ValidatingVisitor.java:199)
	at org.everit.json.schema.ValidationFailureReporter.inContextOfSchema(ValidationFailureReporter.java:34)
	at org.everit.json.schema.CollectingFailureReporter.inContextOfSchema(CollectingFailureReporter.java:25)
	at org.everit.json.schema.ValidatingVisitor.getFailureOfSchema(ValidatingVisitor.java:199)
	at org.everit.json.schema.ValidatingVisitor.visitReferenceSchema(ValidatingVisitor.java:139)
	at org.everit.json.schema.ReferenceSchema.accept(ReferenceSchema.java:167)
	at org.everit.json.schema.Visitor.visit(Visitor.java:48)
	at org.everit.json.schema.ValidatingVisitor.visit(ValidatingVisitor.java:59)
	at org.everit.json.schema.ValidatingVisitor.lambda$getFailureOfSchema$2(ValidatingVisitor.java:199)
	at org.everit.json.schema.ValidationFailureReporter.inContextOfSchema(ValidationFailureReporter.java:34)
	at org.everit.json.schema.CollectingFailureReporter.inContextOfSchema(CollectingFailureReporter.java:25)
	at org.everit.json.schema.ValidatingVisitor.getFailureOfSchema(ValidatingVisitor.java:199)
	at org.everit.json.schema.ObjectSchemaValidatingVisitor.visitPropertySchema(ObjectSchemaValidatingVisitor.java:166)
	at org.everit.json.schema.Visitor.visitPropertySchemas(Visitor.java:182)
	at org.everit.json.schema.Visitor.visitObjectSchema(Visitor.java:164)
	at org.everit.json.schema.ObjectSchemaValidatingVisitor.lambda$visitObjectSchema$0(ObjectSchemaValidatingVisitor.java:41)
	at org.everit.json.schema.ValidatingVisitor.ifPassesTypeCheck(ValidatingVisitor.java:246)
	at org.everit.json.schema.ValidatingVisitor.ifPassesTypeCheck(ValidatingVisitor.java:256)
	at org.everit.json.schema.ObjectSchemaValidatingVisitor.visitObjectSchema(ObjectSchemaValidatingVisitor.java:31)
	at org.everit.json.schema.ObjectSchema.accept(ObjectSchema.java:272)
	at org.everit.json.schema.ValidatingVisitor.visitObjectSchema(ValidatingVisitor.java:150)
	... (stack frames truncated)
```
