# snakeyaml — 01-nested-sequence

- **pov**: `YAML/mvn/snakeyaml/instances/01-nested-sequence/pov`
- **timestamp**: 2026-08-12T23:36:30+1200
- **result**: timeout
- **runner**: java (`io.github.ssc_fort.pov.yaml.Main`)

## trace

```
input at level 17,100 started
input at level 17,101 started
input at level 17,102 started
input at level 17,103 started
input at level 17,104 started
input at level 17,105 started
input at level 17,106 started
input at level 17,107 started
input at level 17,108 started
input at level 17,109 started
input at level 17,110 started
input at level 17,111 started
...
timeout reached
reached level 17110
--- other exception stacktrace started here --- 
at input level 52 (consumption)
org.yaml.snakeyaml.error.YAMLException: Nesting Depth exceeded max 50
	at org.yaml.snakeyaml.composer.Composer.increaseNestingDepth(Composer.java:404)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:211)
	at org.yaml.snakeyaml.composer.Composer.composeSequenceNode(Composer.java:284)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:216)
	at org.yaml.snakeyaml.composer.Composer.composeSequenceNode(Composer.java:284)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:216)
	at org.yaml.snakeyaml.composer.Composer.composeSequenceNode(Composer.java:284)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:216)
	at org.yaml.snakeyaml.composer.Composer.composeSequenceNode(Composer.java:284)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:216)
	at org.yaml.snakeyaml.composer.Composer.composeSequenceNode(Composer.java:284)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:216)
	at org.yaml.snakeyaml.composer.Composer.composeSequenceNode(Composer.java:284)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:216)
	at org.yaml.snakeyaml.composer.Composer.composeSequenceNode(Composer.java:284)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:216)
	at org.yaml.snakeyaml.composer.Composer.composeSequenceNode(Composer.java:284)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:216)
	at org.yaml.snakeyaml.composer.Composer.composeSequenceNode(Composer.java:284)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:216)
	at org.yaml.snakeyaml.composer.Composer.composeSequenceNode(Composer.java:284)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:216)
	at org.yaml.snakeyaml.composer.Composer.composeSequenceNode(Composer.java:284)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:216)
	at org.yaml.snakeyaml.composer.Composer.composeSequenceNode(Composer.java:284)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:216)
	at org.yaml.snakeyaml.composer.Composer.composeSequenceNode(Composer.java:284)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:216)
	at org.yaml.snakeyaml.composer.Composer.composeSequenceNode(Composer.java:284)
	at org.yaml.snakeyaml.composer.Composer.composeNode(Composer.java:216)
	... 81 more frame(s)
--- other exception stacktrace ends here --- 
note: org.yaml.snakeyaml.error.YAMLException first seen at level 52 (consumption); earlier level(s) consumed cleanly
```
