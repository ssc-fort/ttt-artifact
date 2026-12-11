# ognl — 03-nested-arithmetic

- **pov**: `EL/mvn/ognl/instances/03-nested-arithmetic/pov`
- **timestamp**: 2026-08-12T22:34:36+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.ognl.Main`)

## trace

```
input at level 3,737 is 14,949 bytes, generated in 337ms and consumed in 8,724ms
input at level 3,738 started
input at level 3,738 is 14,953 bytes, generated in 359ms and consumed in 8,889ms
input at level 3,739 started
input at level 3,739 is 14,957 bytes, generated in 354ms and consumed in 8,566ms
input at level 3,740 started
input at level 3,740 is 14,961 bytes, generated in 355ms and consumed in 8,594ms
input at level 3,741 started
input at level 3,741 is 14,965 bytes, generated in 354ms and consumed in 8,703ms
input at level 3,742 started
input at level 3,742 is 14,969 bytes, generated in 374ms and consumed in 8,906ms
input at level 3,743 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at ognl.OgnlParser.additiveExpression(OgnlParser.java:947)
	at ognl.OgnlParser.shiftExpression(OgnlParser.java:793)
	at ognl.OgnlParser.relationalExpression(OgnlParser.java:536)
	at ognl.OgnlParser.equalityExpression(OgnlParser.java:426)
	at ognl.OgnlParser.andExpression(OgnlParser.java:370)
	at ognl.OgnlParser.exclusiveOrExpression(OgnlParser.java:314)
	at ognl.OgnlParser.inclusiveOrExpression(OgnlParser.java:258)
	at ognl.OgnlParser.logicalAndExpression(OgnlParser.java:202)
	at ognl.OgnlParser.logicalOrExpression(OgnlParser.java:146)
	at ognl.OgnlParser.conditionalTestExpression(OgnlParser.java:106)
	at ognl.OgnlParser.assignmentExpression(OgnlParser.java:68)
	at ognl.OgnlParser.expression(OgnlParser.java:26)
	at ognl.OgnlParser.primaryExpression(OgnlParser.java:1642)
	at ognl.OgnlParser.navigationChain(OgnlParser.java:1311)
	at ognl.OgnlParser.unaryExpression(OgnlParser.java:1261)
	at ognl.OgnlParser.multiplicativeExpression(OgnlParser.java:1027)
	at ognl.OgnlParser.additiveExpression(OgnlParser.java:967)
	at ognl.OgnlParser.shiftExpression(OgnlParser.java:793)
	at ognl.OgnlParser.relationalExpression(OgnlParser.java:536)
	at ognl.OgnlParser.equalityExpression(OgnlParser.java:426)
	at ognl.OgnlParser.andExpression(OgnlParser.java:370)
	at ognl.OgnlParser.exclusiveOrExpression(OgnlParser.java:314)
	at ognl.OgnlParser.inclusiveOrExpression(OgnlParser.java:258)
	at ognl.OgnlParser.logicalAndExpression(OgnlParser.java:202)
	... (stack frames truncated)
```
