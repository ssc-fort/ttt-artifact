# spring-expression — 02-nested-list

- **pov**: `EL/mvn/spring-expression/instances/02-nested-list/pov`
- **timestamp**: 2026-08-12T22:37:56+1200
- **result**: timeout
- **runner**: java (`io.github.ssc_fort.pov.spel.Main`)

## trace

```
input at level 179,945 started
input at level 179,946 started
input at level 179,947 started
input at level 179,948 started
input at level 179,949 started
input at level 179,950 started
input at level 179,951 started
input at level 179,952 started
input at level 179,953 started
input at level 179,954 started
input at level 179,955 started
input at level 179,956 started
...
timeout reached
reached level 179949
--- other exception stacktrace started here --- 
input at level 179,952 started
at input level 5000 (consumption)
org.springframework.expression.spel.SpelEvaluationException: EL1079E: SpEL expression is too long, exceeding the threshold of '10,000' characters
	at org.springframework.expression.spel.standard.InternalSpelExpressionParser.checkExpressionLength(InternalSpelExpressionParser.java:160)
	at org.springframework.expression.spel.standard.InternalSpelExpressionParser.doParseExpression(InternalSpelExpressionParser.java:133)
	at org.springframework.expression.spel.standard.SpelExpressionParser.doParseExpression(SpelExpressionParser.java:64)
	at org.springframework.expression.spel.standard.SpelExpressionParser.doParseExpression(SpelExpressionParser.java:35)
	at org.springframework.expression.common.TemplateAwareExpressionParser.parseExpression(TemplateAwareExpressionParser.java:63)
	at org.springframework.expression.common.TemplateAwareExpressionParser.parseExpression(TemplateAwareExpressionParser.java:52)
	at io.github.ssc_fort.pov.spel.Main.consume(Main.java:136)
	at io.github.ssc_fort.pov.spel.Main.main(Main.java:99)
--- other exception stacktrace ends here --- 
note: org.springframework.expression.spel.SpelEvaluationException first seen at level 5000 (consumption); earlier level(s) consumed cleanly
```
