# spring-expression — 04-flat-arithmetic

- **pov**: `EL/mvn/spring-expression/instances/04-flat-arithmetic/pov`
- **timestamp**: 2026-08-12T22:40:00+1200
- **result**: timeout
- **runner**: java (`io.github.ssc_fort.pov.spel.Main`)

## trace

```
input at level 282,957 started
input at level 282,958 started
input at level 282,959 started
input at level 282,960 started
input at level 282,961 started
input at level 282,962 started
input at level 282,963 started
input at level 282,964 started
input at level 282,965 started
input at level 282,966 started
input at level 282,967 started
input at level 282,968 started
...
timeout reached
reached level 282959
--- other exception stacktrace started here --- 
at input level 5001 (consumption)
org.springframework.expression.spel.SpelEvaluationException: EL1079E: SpEL expression is too long, exceeding the threshold of '10,000' characters
	at org.springframework.expression.spel.standard.InternalSpelExpressionParser.checkExpressionLength(InternalSpelExpressionParser.java:160)
	at org.springframework.expression.spel.standard.InternalSpelExpressionParser.doParseExpression(InternalSpelExpressionParser.java:133)
	at org.springframework.expression.spel.standard.SpelExpressionParser.doParseExpression(SpelExpressionParser.java:64)
	at org.springframework.expression.spel.standard.SpelExpressionParser.doParseExpression(SpelExpressionParser.java:35)
	at org.springframework.expression.common.TemplateAwareExpressionParser.parseExpression(TemplateAwareExpressionParser.java:63)
	at org.springframework.expression.common.TemplateAwareExpressionParser.parseExpression(TemplateAwareExpressionParser.java:52)
	at io.github.ssc_fort.pov.spel.Main.consume(Main.java:132)
	at io.github.ssc_fort.pov.spel.Main.main(Main.java:99)
--- other exception stacktrace ends here --- 
note: org.springframework.expression.spel.SpelEvaluationException first seen at level 5001 (consumption); earlier level(s) consumed cleanly
```
