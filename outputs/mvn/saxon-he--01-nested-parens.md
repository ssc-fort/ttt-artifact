# saxon-he — 01-nested-parens

- **pov**: `XSLT-XPath/mvn/saxon-he/instances/01-nested-parens/pov`
- **timestamp**: 2026-08-12T23:35:06+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.saxon.Main`)

## trace

```
input at level 8,817 is 17,635 bytes, generated in 11ms and consumed in 289ms
input at level 8,818 started
input at level 8,818 is 17,637 bytes, generated in 12ms and consumed in 292ms
input at level 8,819 started
input at level 8,819 is 17,639 bytes, generated in 12ms and consumed in 290ms
input at level 8,820 started
input at level 8,820 is 17,641 bytes, generated in 13ms and consumed in 309ms
input at level 8,821 started
input at level 8,821 is 17,643 bytes, generated in 13ms and consumed in 304ms
input at level 8,822 started
input at level 8,822 is 17,645 bytes, generated in 15ms and consumed in 291ms
input at level 8,823 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at net.sf.saxon.expr.parser.Tokenizer.next(Tokenizer.java:270)
	at net.sf.saxon.expr.parser.XPathParser.nextToken(XPathParser.java:272)
	at net.sf.saxon.expr.parser.XPathParser.parseNumericLiteral(XPathParser.java:3432)
	at net.sf.saxon.expr.parser.XPathParser.parseExprSingle(XPathParser.java:925)
	at net.sf.saxon.expr.parser.XPathParser.parseExpression(XPathParser.java:884)
	at net.sf.saxon.expr.parser.XPathParser.parseParenthesizedExpression(XPathParser.java:3406)
	at net.sf.saxon.expr.parser.XPathParser.parseBasicStep(XPathParser.java:3294)
	at net.sf.saxon.expr.parser.XPathParser.parseStepExpression(XPathParser.java:2805)
	at net.sf.saxon.expr.parser.XPathParser.parseRelativePath(XPathParser.java:2726)
	at net.sf.saxon.expr.parser.XPathParser.parsePathExpression(XPathParser.java:2688)
	at net.sf.saxon.expr.parser.XPathParser.parseSimpleMappingExpression(XPathParser.java:2701)
	at net.sf.saxon.expr.parser.XPathParser.parseUnaryExpression(XPathParser.java:2591)
	at net.sf.saxon.expr.parser.XPathParser.parseExprSingle(XPathParser.java:974)
	at net.sf.saxon.expr.parser.XPathParser.parseExpression(XPathParser.java:884)
	at net.sf.saxon.expr.parser.XPathParser.parseParenthesizedExpression(XPathParser.java:3406)
	at net.sf.saxon.expr.parser.XPathParser.parseBasicStep(XPathParser.java:3294)
	at net.sf.saxon.expr.parser.XPathParser.parseStepExpression(XPathParser.java:2805)
	at net.sf.saxon.expr.parser.XPathParser.parseRelativePath(XPathParser.java:2726)
	at net.sf.saxon.expr.parser.XPathParser.parsePathExpression(XPathParser.java:2688)
	at net.sf.saxon.expr.parser.XPathParser.parseSimpleMappingExpression(XPathParser.java:2701)
	at net.sf.saxon.expr.parser.XPathParser.parseUnaryExpression(XPathParser.java:2591)
	at net.sf.saxon.expr.parser.XPathParser.parseExprSingle(XPathParser.java:974)
	at net.sf.saxon.expr.parser.XPathParser.parseExpression(XPathParser.java:884)
	at net.sf.saxon.expr.parser.XPathParser.parseParenthesizedExpression(XPathParser.java:3406)
	... (stack frames truncated)
```
