# apache-poi — 06-opc-relationship-graph

- **pov**: `poi/mvn/poi-ooxml/instances/06-opc-relationship-graph/pov`
- **timestamp**: 2026-10-07T08:26:31+1300
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.poi.Main`)

## trace

```
input at level 1 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at java.base/java.lang.RuntimeException.<init>(RuntimeException.java:52)
	at java.base/java.lang.IllegalArgumentException.<init>(IllegalArgumentException.java:40)
	at java.base/java.util.regex.PatternSyntaxException.<init>(PatternSyntaxException.java:58)
	at java.base/java.util.regex.Pattern.error(Pattern.java:2204)
	at java.base/java.util.regex.Pattern.<init>(Pattern.java:1578)
	at java.base/java.util.regex.Pattern.compile(Pattern.java:1101)
	at java.base/java.lang.String.replaceAll(String.java:3058)
	at org.apache.poi.openxml4j.opc.PackagePartName.throwExceptionIfPartNameHaveInvalidSegments(PackagePartName.java:265)
	at org.apache.poi.openxml4j.opc.PackagePartName.throwExceptionIfInvalidPartUri(PackagePartName.java:187)
	at org.apache.poi.openxml4j.opc.PackagePartName.<init>(PackagePartName.java:82)
	at org.apache.poi.openxml4j.opc.PackagingURIHelper.createPartName(PackagingURIHelper.java:483)
	at org.apache.poi.openxml4j.opc.PackagePart.getRelatedPart(PackagePart.java:486)
	at io.github.ssc_fort.pov.poi.Main.walk(Main.java:207)
	at io.github.ssc_fort.pov.poi.Main.walk(Main.java:210)
	at io.github.ssc_fort.pov.poi.Main.walk(Main.java:210)
	at io.github.ssc_fort.pov.poi.Main.walk(Main.java:210)
	at io.github.ssc_fort.pov.poi.Main.walk(Main.java:210)
	at io.github.ssc_fort.pov.poi.Main.walk(Main.java:210)
	at io.github.ssc_fort.pov.poi.Main.walk(Main.java:210)
	at io.github.ssc_fort.pov.poi.Main.walk(Main.java:210)
	at io.github.ssc_fort.pov.poi.Main.walk(Main.java:210)
	at io.github.ssc_fort.pov.poi.Main.walk(Main.java:210)
	at io.github.ssc_fort.pov.poi.Main.walk(Main.java:210)
	at io.github.ssc_fort.pov.poi.Main.walk(Main.java:210)
	... (stack frames truncated)
```
