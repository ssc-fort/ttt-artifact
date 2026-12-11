# typesafe-config — 03-substitution-bomb

- **pov**: `HOCON/mvn/typesafe-config/instances/03-substitution-bomb/pov`
- **timestamp**: 2026-08-12T22:45:43+1200
- **result**: out-of-memory
- **runner**: java (`io.github.ssc_fort.pov.hocon.Main`)

## trace

```
input at level 25 is 469 bytes, generated in 6ms and consumed in 7,174ms
input at level 26 started
input at level 26 is 488 bytes, generated in 8ms and consumed in 17,107ms
input at level 27 started
input at level 27 is 507 bytes, generated in 12ms and consumed in 24,251ms
input at level 28 started
input at level 28 is 526 bytes, generated in 9ms and consumed in 57,520ms
input at level 29 started
input at level 29 is 545 bytes, generated in 112ms and consumed in 104,015ms
input at level 30 started
input at level 30 is 564 bytes, generated in 12ms and consumed in 251,115ms
input at level 31 started
...
terminal exception: java.lang.OutOfMemoryError
java.lang.OutOfMemoryError: Required array length 1073741824 + 1073741824 is too large
	at java.base/jdk.internal.util.ArraysSupport.hugeLength(ArraysSupport.java:752)
	at java.base/jdk.internal.util.ArraysSupport.newLength(ArraysSupport.java:745)
	at java.base/java.lang.AbstractStringBuilder.newCapacity(AbstractStringBuilder.java:263)
	at java.base/java.lang.AbstractStringBuilder.ensureCapacityInternal(AbstractStringBuilder.java:243)
	at java.base/java.lang.AbstractStringBuilder.append(AbstractStringBuilder.java:587)
	at java.base/java.lang.StringBuilder.append(StringBuilder.java:179)
	at com.typesafe.config.impl.ConfigConcatenation.join(ConfigConcatenation.java:130)
	at com.typesafe.config.impl.ConfigConcatenation.consolidate(ConfigConcatenation.java:161)
	at com.typesafe.config.impl.ConfigConcatenation.resolveSubstitutions(ConfigConcatenation.java:218)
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
	at io.github.ssc_fort.pov.hocon.Main.consume(Main.java:134)
	at io.github.ssc_fort.pov.hocon.Main.main(Main.java:99)
```
