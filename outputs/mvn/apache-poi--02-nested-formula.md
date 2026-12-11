# apache-poi — 02-nested-formula

- **pov**: `poi/mvn/poi-ooxml/instances/02-nested-formula/pov`
- **timestamp**: 2026-08-12T23:44:54+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.poi.Main`)

## trace

```
input at level 13,714 is 3,403 bytes, generated in 2,694ms and consumed in 4,255ms
input at level 13,715 started
input at level 13,715 is 3,403 bytes, generated in 2,603ms and consumed in 4,364ms
input at level 13,716 started
input at level 13,716 is 3,403 bytes, generated in 2,572ms and consumed in 4,344ms
input at level 13,717 started
input at level 13,717 is 3,403 bytes, generated in 3,804ms and consumed in 4,396ms
input at level 13,718 started
input at level 13,718 is 3,403 bytes, generated in 2,658ms and consumed in 4,472ms
input at level 13,719 started
input at level 13,719 is 3,403 bytes, generated in 2,646ms and consumed in 4,406ms
input at level 13,720 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at java.base/java.util.regex.Pattern$GroupTail.match(Pattern.java:5000)
	at java.base/java.util.regex.Pattern$BmpCharPropertyGreedy.match(Pattern.java:4509)
	at java.base/java.util.regex.Pattern$Ques.match(Pattern.java:4410)
	at java.base/java.util.regex.Pattern$GroupHead.match(Pattern.java:4969)
	at java.base/java.util.regex.Pattern$Branch.match(Pattern.java:4914)
	at java.base/java.util.regex.Pattern$Branch.match(Pattern.java:4912)
	at java.base/java.util.regex.Matcher.match(Matcher.java:1794)
	at java.base/java.util.regex.Matcher.matches(Matcher.java:754)
	at org.apache.poi.ss.formula.FormulaParser.parseSimpleRangePart(FormulaParser.java:1066)
	at org.apache.poi.ss.formula.FormulaParser.parseRangeable(FormulaParser.java:478)
	at org.apache.poi.ss.formula.FormulaParser.parseRangeExpression(FormulaParser.java:327)
	at org.apache.poi.ss.formula.FormulaParser.parseSimpleFactor(FormulaParser.java:1579)
	at org.apache.poi.ss.formula.FormulaParser.percentFactor(FormulaParser.java:1537)
	at org.apache.poi.ss.formula.FormulaParser.powerFactor(FormulaParser.java:1524)
	at org.apache.poi.ss.formula.FormulaParser.Term(FormulaParser.java:1898)
	at org.apache.poi.ss.formula.FormulaParser.additiveExpression(FormulaParser.java:2025)
	at org.apache.poi.ss.formula.FormulaParser.concatExpression(FormulaParser.java:2009)
	at org.apache.poi.ss.formula.FormulaParser.comparisonExpression(FormulaParser.java:1966)
	at org.apache.poi.ss.formula.FormulaParser.intersectionExpression(FormulaParser.java:1939)
	at org.apache.poi.ss.formula.FormulaParser.Arguments(FormulaParser.java:1510)
	at org.apache.poi.ss.formula.FormulaParser.function(FormulaParser.java:1383)
	at org.apache.poi.ss.formula.FormulaParser.parseNonRange(FormulaParser.java:927)
	at org.apache.poi.ss.formula.FormulaParser.parseRangeable(FormulaParser.java:583)
	at org.apache.poi.ss.formula.FormulaParser.parseRangeExpression(FormulaParser.java:327)
	... (stack frames truncated)
```
