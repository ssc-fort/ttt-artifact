# snakeyaml — 02-nested-mapping

- **pov**: `YAML/mvn/snakeyaml/instances/02-nested-mapping/pov`
- **timestamp**: 2026-08-12T23:37:32+1200
- **result**: timeout
- **runner**: java (`io.github.ssc_fort.pov.yaml.Main`)

## trace

```
input at level 210,588 started
input at level 210,589 started
input at level 210,590 started
input at level 210,591 started
input at level 210,592 started
input at level 210,593 started
input at level 210,594 started
input at level 210,595 started
input at level 210,596 started
input at level 210,597 started
input at level 210,598 started
input at level 210,599 started
...
timeout reached
reached level 210592
--- other exception stacktrace started here --- 
at input level 51 (consumption)
org.yaml.snakeyaml.error.YAMLException: Nesting Depth exceeded max 50
	at org.yaml.snakeyaml.composer.Composer.increaseNestingDepth(Composer.java:404)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:211)
	at org.yaml.snakeyaml.composer.Composer.composeKeyNode(Composer.java:386)
	at org.yaml.snakeyaml.composer.Composer.composeMappingChildren(Composer.java:357)
	at org.yaml.snakeyaml.composer.Composer.composeMappingNode(Composer.java:329)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:218)
	at org.yaml.snakeyaml.composer.Composer.composeValueNode(Composer.java:396)
	at org.yaml.snakeyaml.composer.Composer.composeMappingChildren(Composer.java:361)
	at org.yaml.snakeyaml.composer.Composer.composeMappingNode(Composer.java:329)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:218)
	at org.yaml.snakeyaml.composer.Composer.composeValueNode(Composer.java:396)
	at org.yaml.snakeyaml.composer.Composer.composeMappingChildren(Composer.java:361)
	at org.yaml.snakeyaml.composer.Composer.composeMappingNode(Composer.java:329)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:218)
	at org.yaml.snakeyaml.composer.Composer.composeValueNode(Composer.java:396)
	at org.yaml.snakeyaml.composer.Composer.composeMappingChildren(Composer.java:361)
	at org.yaml.snakeyaml.composer.Composer.composeMappingNode(Composer.java:329)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:218)
	at org.yaml.snakeyaml.composer.Composer.composeValueNode(Composer.java:396)
	at org.yaml.snakeyaml.composer.Composer.composeMappingChildren(Composer.java:361)
	at org.yaml.snakeyaml.composer.Composer.composeMappingNode(Composer.java:329)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:218)
	at org.yaml.snakeyaml.composer.Composer.composeValueNode(Composer.java:396)
	at org.yaml.snakeyaml.composer.Composer.composeMappingChildren(Composer.java:361)
	at org.yaml.snakeyaml.composer.Composer.composeMappingNode(Composer.java:329)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:218)
	at org.yaml.snakeyaml.composer.Composer.composeValueNode(Composer.java:396)
	at org.yaml.snakeyaml.composer.Composer.composeMappingChildren(Composer.java:361)
	at org.yaml.snakeyaml.composer.Composer.composeMappingNode(Composer.java:329)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:218)
	... 183 more frame(s)
--- other exception stacktrace ends here --- 
note: org.yaml.snakeyaml.error.YAMLException first seen at level 51 (consumption); earlier level(s) consumed cleanly
```
