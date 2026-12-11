# saxon-he — 04-flat-arithmetic

- **pov**: `XSLT-XPath/mvn/saxon-he/instances/04-flat-arithmetic/pov`
- **timestamp**: 2026-08-12T23:36:17+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.saxon.Main`)

## trace

```
input at level 12,349 is 24,697 bytes, generated in 13ms and consumed in 1,619ms
input at level 12,350 started
input at level 12,350 is 24,699 bytes, generated in 12ms and consumed in 1,624ms
input at level 12,351 started
input at level 12,351 is 24,701 bytes, generated in 13ms and consumed in 1,621ms
input at level 12,352 started
input at level 12,352 is 24,703 bytes, generated in 14ms and consumed in 1,778ms
input at level 12,353 started
input at level 12,353 is 24,705 bytes, generated in 14ms and consumed in 1,602ms
input at level 12,354 started
input at level 12,354 is 24,707 bytes, generated in 13ms and consumed in 1,711ms
input at level 12,355 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at net.sf.saxon.expr.ArithmeticExpression.typeCheck(ArithmeticExpression.java:116)
	at net.sf.saxon.expr.Operand.typeCheck(Operand.java:224)
	at net.sf.saxon.expr.ArithmeticExpression.typeCheck(ArithmeticExpression.java:102)
	at net.sf.saxon.expr.Operand.typeCheck(Operand.java:224)
	at net.sf.saxon.expr.ArithmeticExpression.typeCheck(ArithmeticExpression.java:102)
	at net.sf.saxon.expr.Operand.typeCheck(Operand.java:224)
	at net.sf.saxon.expr.ArithmeticExpression.typeCheck(ArithmeticExpression.java:102)
	at net.sf.saxon.expr.Operand.typeCheck(Operand.java:224)
	at net.sf.saxon.expr.ArithmeticExpression.typeCheck(ArithmeticExpression.java:102)
	at net.sf.saxon.expr.Operand.typeCheck(Operand.java:224)
	at net.sf.saxon.expr.ArithmeticExpression.typeCheck(ArithmeticExpression.java:102)
	at net.sf.saxon.expr.Operand.typeCheck(Operand.java:224)
	at net.sf.saxon.expr.ArithmeticExpression.typeCheck(ArithmeticExpression.java:102)
	at net.sf.saxon.expr.Operand.typeCheck(Operand.java:224)
	at net.sf.saxon.expr.ArithmeticExpression.typeCheck(ArithmeticExpression.java:102)
	at net.sf.saxon.expr.Operand.typeCheck(Operand.java:224)
	at net.sf.saxon.expr.ArithmeticExpression.typeCheck(ArithmeticExpression.java:102)
	at net.sf.saxon.expr.Operand.typeCheck(Operand.java:224)
	at net.sf.saxon.expr.ArithmeticExpression.typeCheck(ArithmeticExpression.java:102)
	at net.sf.saxon.expr.Operand.typeCheck(Operand.java:224)
	at net.sf.saxon.expr.ArithmeticExpression.typeCheck(ArithmeticExpression.java:102)
	at net.sf.saxon.expr.Operand.typeCheck(Operand.java:224)
	at net.sf.saxon.expr.ArithmeticExpression.typeCheck(ArithmeticExpression.java:102)
	at net.sf.saxon.expr.Operand.typeCheck(Operand.java:224)
	... (stack frames truncated)
```
