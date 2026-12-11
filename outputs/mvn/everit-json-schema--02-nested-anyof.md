# everit-json-schema — 02-nested-anyof

- **pov**: `JSONSchema/mvn/erosb/instances/02-nested-anyof/pov`
- **timestamp**: 2026-08-12T22:52:06+1200
- **result**: other error (org.everit.json.schema.ValidationException)
- **runner**: java (`io.github.ssc_fort.pov.jsonschema.Main`)

## trace

```
input at level 12 started
input at level 13 started
input at level 14 started
input at level 15 started
input at level 16 started
input at level 17 started
input at level 18 started
input at level 19 started
input at level 20 started
input at level 21 started
input at level 22 started
input at level 23 started
...
	at org.everit.json.schema.ValidationException.copy(ValidationException.java:486)
	at org.everit.json.schema.DefaultValidator.performValidation(Validator.java:76)
	at org.everit.json.schema.Schema.validate(Schema.java:152)
	at io.github.ssc_fort.pov.jsonschema.Main.consume(Main.java:144)
	at io.github.ssc_fort.pov.jsonschema.Main.main(Main.java:108)
--- other exception stacktrace ends here --- 
input at level 2 started
input at level 3 started
input at level 4 started
input at level 5 started
input at level 6 started
input at level 7 started
input at level 8 started
input at level 9 started
input at level 10 started
input at level 11 started
input at level 12 started
input at level 13 started
input at level 14 started
input at level 15 started
input at level 16 started
input at level 17 started
input at level 18 started
input at level 19 started
input at level 20 started
input at level 21 started
input at level 22 started
input at level 23 started
timeout reached
reached level 23
--- other exception stacktrace started here --- 
at input level 1 (consumption)
org.everit.json.schema.ValidationException: #: #: no subschema matched out of the total 2 subschemas
	at org.everit.json.schema.ValidationException.copy(ValidationException.java:486)
	at org.everit.json.schema.DefaultValidator.performValidation(Validator.java:76)
	at org.everit.json.schema.Schema.validate(Schema.java:152)
	at io.github.ssc_fort.pov.jsonschema.Main.consume(Main.java:144)
	at io.github.ssc_fort.pov.jsonschema.Main.main(Main.java:108)
--- other exception stacktrace ends here --- 
other error: org.everit.json.schema.ValidationException (first seen at level 1, consumption)
--- other exception stacktrace started here --- 
at input level 1 (consumption)
org.everit.json.schema.ValidationException: #: #: no subschema matched out of the total 2 subschemas
	at org.everit.json.schema.ValidationException.copy(ValidationException.java:486)
	at org.everit.json.schema.DefaultValidator.performValidation(Validator.java:76)
	at org.everit.json.schema.Schema.validate(Schema.java:152)
	at io.github.ssc_fort.pov.jsonschema.Main.consume(Main.java:144)
	at io.github.ssc_fort.pov.jsonschema.Main.main(Main.java:108)
--- other exception stacktrace ends here --- 
other error: org.everit.json.schema.ValidationException (first seen at level 1, consumption)
```
