# ognl — 01-nested-parens

- **pov**: `EL/mvn/ognl/instances/01-nested-parens/pov`
- **timestamp**: 2026-08-12T22:34:30+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.ognl.Main`)

## trace

```
input at level 4,110 is 8,221 bytes, generated in 18ms and consumed in 329ms
input at level 4,111 started
input at level 4,111 is 8,223 bytes, generated in 16ms and consumed in 337ms
input at level 4,112 started
input at level 4,112 is 8,225 bytes, generated in 16ms and consumed in 329ms
input at level 4,113 started
input at level 4,113 is 8,227 bytes, generated in 13ms and consumed in 329ms
input at level 4,114 started
input at level 4,114 is 8,229 bytes, generated in 11ms and consumed in 345ms
input at level 4,115 started
input at level 4,115 is 8,231 bytes, generated in 13ms and consumed in 329ms
input at level 4,116 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at java.base/java.lang.String.<init>(String.java:303)
	at ognl.JavaCharStream.GetImage(JavaCharStream.java:605)
	at ognl.OgnlParserTokenManager.jjFillToken(OgnlParserTokenManager.java:1274)
	at ognl.OgnlParserTokenManager.getNextToken(OgnlParserTokenManager.java:1392)
	at ognl.OgnlParser.jj_ntk_f(OgnlParser.java:3287)
	at ognl.OgnlParser.unaryExpression(OgnlParser.java:1138)
	at ognl.OgnlParser.multiplicativeExpression(OgnlParser.java:1027)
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
	at ognl.OgnlParser.additiveExpression(OgnlParser.java:947)
	... (stack frames truncated)
```
