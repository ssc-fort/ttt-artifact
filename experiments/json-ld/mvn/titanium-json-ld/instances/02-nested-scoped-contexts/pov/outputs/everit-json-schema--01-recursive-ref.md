# everit-json-schema — 01-recursive-ref

- **pov**: `JSONSchema/erosb/instances/01-recursive-ref/pov`
- **timestamp**: 2026-07-28T14:13:08+1200
- **result**: other (rc=1)
- **main**: `io.github.ssc_fort.pov.jsonschema.Main`

## trace

```
input at level 4,928 is 44,481 bytes, generated in 2,782ms and consumed in 655ms
input at level 4,929 is 44,490 bytes, generated in 2,850ms and consumed in 676ms
input at level 4,930 is 44,499 bytes, generated in 2,840ms and consumed in 675ms
input at level 4,931 is 44,508 bytes, generated in 2,983ms and consumed in 692ms
input at level 4,932 is 44,517 bytes, generated in 2,891ms and consumed in 686ms
input at level 4,933 is 44,526 bytes, generated in 3,353ms and consumed in 680ms
input at level 4,934 is 44,535 bytes, generated in 2,821ms and consumed in 670ms
input at level 4,935 is 44,544 bytes, generated in 2,820ms and consumed in 764ms
input at level 4,936 is 44,553 bytes, generated in 2,987ms and consumed in 704ms
input at level 4,937 is 44,562 bytes, generated in 2,798ms and consumed in 657ms
input at level 4,938 is 44,571 bytes, generated in 2,806ms and consumed in 686ms
input at level 4,939 is 44,580 bytes, generated in 2,834ms and consumed in 964ms
...
	at org.everit.json.schema.Visitor.visitObjectSchema(Visitor.java:164)
	at org.everit.json.schema.ObjectSchemaValidatingVisitor.lambda$visitObjectSchema$0(ObjectSchemaValidatingVisitor.java:41)
	at org.everit.json.schema.ValidatingVisitor.ifPassesTypeCheck(ValidatingVisitor.java:246)
	at org.everit.json.schema.ValidatingVisitor.ifPassesTypeCheck(ValidatingVisitor.java:256)
	at org.everit.json.schema.ObjectSchemaValidatingVisitor.visitObjectSchema(ObjectSchemaValidatingVisitor.java:31)
	at org.everit.json.schema.ObjectSchema.accept(ObjectSchema.java:272)
	at org.everit.json.schema.ValidatingVisitor.visitObjectSchema(ValidatingVisitor.java:150)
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
	at org.everit.json.schema.ObjectSchema.accept(ObjectSchema.java:272)
	at org.everit.json.schema.Visitor.visit(Visitor.java:48)
	at org.everit.json.schema.ValidatingVisitor.visit(ValidatingVisitor.java:59)
	at org.everit.json.schema.ValidatingVisitor.lambda$getFailureOfSchema$2(ValidatingVisitor.java:199)
	at org.everit.json.schema.ValidationFailureReporter.inContextOfSchema(ValidationFailureReporter.java:34)
	at org.everit.json.schema.CollectingFailureReporter.inContextOfSchema(CollectingFailureReporter.java:25)
	at org.everit.json.schema.ValidatingVisitor.getFailureOfSchema(ValidatingVisitor.java:199)
	at org.everit.json.schema.ValidatingVisitor.visitReferenceSchema(ValidatingVisitor.java:139)
	at org.everit.json.schema.ReferenceSchema.accept(ReferenceSchema.java:167)
```
