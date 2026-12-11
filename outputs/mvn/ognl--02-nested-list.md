# ognl — 02-nested-list

- **pov**: `EL/mvn/ognl/instances/02-nested-list/pov`
- **timestamp**: 2026-08-12T22:34:33+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.ognl.Main`)

## trace

```
input at level 4,252 is 8,505 bytes, generated in 7ms and consumed in 452ms
input at level 4,253 started
input at level 4,253 is 8,507 bytes, generated in 11ms and consumed in 449ms
input at level 4,254 started
input at level 4,254 is 8,509 bytes, generated in 10ms and consumed in 435ms
input at level 4,255 started
input at level 4,255 is 8,511 bytes, generated in 8ms and consumed in 449ms
input at level 4,256 started
input at level 4,256 is 8,513 bytes, generated in 10ms and consumed in 458ms
input at level 4,257 started
input at level 4,257 is 8,515 bytes, generated in 10ms and consumed in 434ms
input at level 4,258 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at java.base/java.lang.StringUTF16.compress(StringUTF16.java:162)
	at java.base/java.lang.String.<init>(String.java:4768)
	at java.base/java.lang.String.<init>(String.java:303)
	at ognl.JavaCharStream.GetImage(JavaCharStream.java:605)
	at ognl.OgnlParserTokenManager.jjFillToken(OgnlParserTokenManager.java:1274)
	at ognl.OgnlParserTokenManager.getNextToken(OgnlParserTokenManager.java:1392)
	at ognl.OgnlParser.jj_ntk_f(OgnlParser.java:3287)
	at ognl.OgnlParser.primaryExpression(OgnlParser.java:1652)
	at ognl.OgnlParser.navigationChain(OgnlParser.java:1311)
	at ognl.OgnlParser.unaryExpression(OgnlParser.java:1261)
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
	at ognl.OgnlParser.primaryExpression(OgnlParser.java:1677)
	at ognl.OgnlParser.navigationChain(OgnlParser.java:1311)
	... (stack frames truncated)
```
