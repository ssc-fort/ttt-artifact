# typesafe-config — 04-substitution-cycle

- **pov**: `HOCON/mvn/typesafe-config/instances/04-substitution-cycle/pov`
- **timestamp**: 2026-08-12T22:45:46+1200
- **result**: other error (com.typesafe.config.ConfigException$UnresolvedSubstitution)
- **runner**: java (`io.github.ssc_fort.pov.hocon.Main`)

## trace

```
input at level 2,477 started
input at level 2,478 started
input at level 2,479 started
input at level 2,480 started
input at level 2,481 started
input at level 2,482 started
input at level 2,483 started
input at level 2,484 started
input at level 2,485 started
input at level 2,486 started
input at level 2,487 started
input at level 2,488 started
...
input at level 2,475 started
input at level 2,476 started
input at level 2,477 started
input at level 2,478 started
input at level 2,479 started
input at level 2,480 started
input at level 2,481 started
input at level 2,482 started
input at level 2,483 started
input at level 2,484 started
input at level 2,485 started
input at level 2,486 started
input at level 2,487 started
input at level 2,488 started
timeout reached
reached level 2488
--- other exception stacktrace started here --- 
at input level 1 (consumption)
com.typesafe.config.ConfigException$UnresolvedSubstitution: String: 1: Could not resolve substitution to a value: ${a1} was part of a cycle of substitutions involving ${a0}, ${a1}, ${a0}
	at com.typesafe.config.impl.ConfigReference.resolveSubstitutions(ConfigReference.java:104)
	at com.typesafe.config.impl.ResolveContext.realResolve(ResolveContext.java:183)
	at com.typesafe.config.impl.ResolveContext.resolve(ResolveContext.java:146)
	at com.typesafe.config.impl.ConfigReference.resolveSubstitutions(ConfigReference.java:88)
	at com.typesafe.config.impl.ResolveContext.realResolve(ResolveContext.java:183)
	at com.typesafe.config.impl.ResolveContext.resolve(ResolveContext.java:146)
	at com.typesafe.config.impl.SimpleConfigObject$ResolveModifier.modifyChildMayThrow(SimpleConfigObject.java:380)
	at com.typesafe.config.impl.SimpleConfigObject.modifyMayThrow(SimpleConfigObject.java:313)
	at com.typesafe.config.impl.SimpleConfigObject.resolveSubstitutions(SimpleConfigObject.java:399)
	at com.typesafe.config.impl.ResolveContext.realResolve(ResolveContext.java:183)
	at com.typesafe.config.impl.ResolveContext.resolve(ResolveContext.java:146)
	at com.typesafe.config.impl.ResolveContext.resolve(ResolveContext.java:235)
	at com.typesafe.config.impl.SimpleConfig.resolveWith(SimpleConfig.java:79)
	at com.typesafe.config.impl.SimpleConfig.resolve(SimpleConfig.java:69)
	at com.typesafe.config.impl.SimpleConfig.resolve(SimpleConfig.java:64)
	at com.typesafe.config.impl.SimpleConfig.resolve(SimpleConfig.java:42)
	at io.github.ssc_fort.pov.hocon.Main.consume(Main.java:133)
	at io.github.ssc_fort.pov.hocon.Main.main(Main.java:99)
Caused by: com.typesafe.config.impl.AbstractConfigValue$NotPossibleToResolve: was not possible to resolve
--- other exception stacktrace ends here --- 
other error: com.typesafe.config.ConfigException$UnresolvedSubstitution (first seen at level 1, consumption)
--- other exception stacktrace started here --- 
at input level 1 (consumption)
com.typesafe.config.ConfigException$UnresolvedSubstitution: String: 1: Could not resolve substitution to a value: ${a1} was part of a cycle of substitutions involving ${a0}, ${a1}, ${a0}
	at com.typesafe.config.impl.ConfigReference.resolveSubstitutions(ConfigReference.java:104)
	at com.typesafe.config.impl.ResolveContext.realResolve(ResolveContext.java:183)
	at com.typesafe.config.impl.ResolveContext.resolve(ResolveContext.java:146)
	at com.typesafe.config.impl.ConfigReference.resolveSubstitutions(ConfigReference.java:88)
	at com.typesafe.config.impl.ResolveContext.realResolve(ResolveContext.java:183)
	at com.typesafe.config.impl.ResolveContext.resolve(ResolveContext.java:146)
	at com.typesafe.config.impl.SimpleConfigObject$ResolveModifier.modifyChildMayThrow(SimpleConfigObject.java:380)
	at com.typesafe.config.impl.SimpleConfigObject.modifyMayThrow(SimpleConfigObject.java:313)
	at com.typesafe.config.impl.SimpleConfigObject.resolveSubstitutions(SimpleConfigObject.java:399)
	at com.typesafe.config.impl.ResolveContext.realResolve(ResolveContext.java:183)
	at com.typesafe.config.impl.ResolveContext.resolve(ResolveContext.java:146)
	at com.typesafe.config.impl.ResolveContext.resolve(ResolveContext.java:235)
	at com.typesafe.config.impl.SimpleConfig.resolveWith(SimpleConfig.java:79)
	at com.typesafe.config.impl.SimpleConfig.resolve(SimpleConfig.java:69)
	at com.typesafe.config.impl.SimpleConfig.resolve(SimpleConfig.java:64)
	at com.typesafe.config.impl.SimpleConfig.resolve(SimpleConfig.java:42)
	at io.github.ssc_fort.pov.hocon.Main.consume(Main.java:133)
	at io.github.ssc_fort.pov.hocon.Main.main(Main.java:99)
Caused by: com.typesafe.config.impl.AbstractConfigValue$NotPossibleToResolve: was not possible to resolve
--- other exception stacktrace ends here --- 
other error: com.typesafe.config.ConfigException$UnresolvedSubstitution (first seen at level 1, consumption)
```
