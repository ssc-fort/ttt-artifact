# flexmark — 03-nested-emphasis

- **pov**: `Markdown/mvn/flexmark/instances/03-nested-emphasis/pov`
- **timestamp**: 2026-08-12T23:07:57+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.flexmark.Main`)

## trace

```
input at level 5,606 is 11,213 bytes, generated in 7ms and consumed in 457ms
input at level 5,607 started
input at level 5,607 is 11,215 bytes, generated in 6ms and consumed in 455ms
input at level 5,608 started
input at level 5,608 is 11,217 bytes, generated in 7ms and consumed in 449ms
input at level 5,609 started
input at level 5,609 is 11,219 bytes, generated in 7ms and consumed in 458ms
input at level 5,610 started
input at level 5,610 is 11,221 bytes, generated in 7ms and consumed in 448ms
input at level 5,611 started
input at level 5,611 is 11,223 bytes, generated in 7ms and consumed in 448ms
input at level 5,612 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at com.vladsch.flexmark.util.sequence.SubSequence.charAt(SubSequence.java:113)
	at java.base/java.util.regex.Pattern$BmpCharPropertyGreedy.match(Pattern.java:4502)
	at java.base/java.util.regex.Pattern$BmpCharProperty.match(Pattern.java:4134)
	at java.base/java.util.regex.Pattern$GroupHead.match(Pattern.java:4969)
	at java.base/java.util.regex.Pattern$Loop.match(Pattern.java:5078)
	at java.base/java.util.regex.Pattern$GroupTail.match(Pattern.java:5000)
	at java.base/java.util.regex.Pattern$BmpCharPropertyGreedy.match(Pattern.java:4509)
	at java.base/java.util.regex.Pattern$BmpCharProperty.match(Pattern.java:4134)
	at java.base/java.util.regex.Pattern$GroupHead.match(Pattern.java:4969)
	at java.base/java.util.regex.Pattern$Loop.match(Pattern.java:5078)
	at java.base/java.util.regex.Pattern$GroupTail.match(Pattern.java:5000)
	at java.base/java.util.regex.Pattern$BmpCharPropertyGreedy.match(Pattern.java:4509)
	at java.base/java.util.regex.Pattern$BmpCharProperty.match(Pattern.java:4134)
	at java.base/java.util.regex.Pattern$GroupHead.match(Pattern.java:4969)
	at java.base/java.util.regex.Pattern$Loop.match(Pattern.java:5078)
	at java.base/java.util.regex.Pattern$GroupTail.match(Pattern.java:5000)
	at java.base/java.util.regex.Pattern$BmpCharPropertyGreedy.match(Pattern.java:4509)
	at java.base/java.util.regex.Pattern$BmpCharProperty.match(Pattern.java:4134)
	at java.base/java.util.regex.Pattern$GroupHead.match(Pattern.java:4969)
	at java.base/java.util.regex.Pattern$Loop.match(Pattern.java:5078)
	at java.base/java.util.regex.Pattern$GroupTail.match(Pattern.java:5000)
	at java.base/java.util.regex.Pattern$BmpCharPropertyGreedy.match(Pattern.java:4509)
	at java.base/java.util.regex.Pattern$BmpCharProperty.match(Pattern.java:4134)
	at java.base/java.util.regex.Pattern$GroupHead.match(Pattern.java:4969)
	... (stack frames truncated)
```
