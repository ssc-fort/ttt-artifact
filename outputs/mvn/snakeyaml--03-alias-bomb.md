# snakeyaml — 03-alias-bomb

- **pov**: `YAML/mvn/snakeyaml/instances/03-alias-bomb/pov`
- **timestamp**: 2026-08-12T23:38:34+1200
- **result**: timeout
- **runner**: java (`io.github.ssc_fort.pov.yaml.Main`)

## trace

```
input at level 62,347 started
input at level 62,348 started
input at level 62,349 started
input at level 62,350 started
input at level 62,351 started
input at level 62,352 started
input at level 62,353 started
input at level 62,354 started
input at level 62,355 started
input at level 62,356 started
input at level 62,357 started
input at level 62,358 started
...
timeout reached
reached level 62357
--- other exception stacktrace started here --- 
at input level 26 (consumption)
org.yaml.snakeyaml.error.YAMLException: Number of aliases for non-scalar nodes exceeds the specified max=50
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:199)
	at org.yaml.snakeyaml.composer.Composer.composeValueNode(Composer.java:396)
	at org.yaml.snakeyaml.composer.Composer.composeMappingChildren(Composer.java:361)
	at org.yaml.snakeyaml.composer.Composer.composeMappingNode(Composer.java:329)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:218)
	at org.yaml.snakeyaml.composer.Composer.getNode(Composer.java:141)
	at org.yaml.snakeyaml.composer.Composer.getSingleNode(Composer.java:167)
	at org.yaml.snakeyaml.constructor.BaseConstructor.getSingleData(BaseConstructor.java:179)
	at org.yaml.snakeyaml.Yaml.loadFromReader(Yaml.java:508)
	at org.yaml.snakeyaml.Yaml.load(Yaml.java:437)
	at io.github.ssc_fort.pov.yaml.Main.consume(Main.java:129)
	at io.github.ssc_fort.pov.yaml.Main.main(Main.java:95)
--- other exception stacktrace ends here --- 
note: org.yaml.snakeyaml.error.YAMLException first seen at level 26 (consumption); earlier level(s) consumed cleanly
```
