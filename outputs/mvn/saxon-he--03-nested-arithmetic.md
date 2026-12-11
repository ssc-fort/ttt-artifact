# saxon-he — 03-nested-arithmetic

- **pov**: `XSLT-XPath/mvn/saxon-he/instances/03-nested-arithmetic/pov`
- **timestamp**: 2026-08-12T23:36:11+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.saxon.Main`)

## trace

```
input at level 5,362 is 21,449 bytes, generated in 632ms and consumed in 863ms
input at level 5,363 started
input at level 5,363 is 21,453 bytes, generated in 629ms and consumed in 840ms
input at level 5,364 started
input at level 5,364 is 21,457 bytes, generated in 632ms and consumed in 864ms
input at level 5,365 started
input at level 5,365 is 21,461 bytes, generated in 637ms and consumed in 875ms
input at level 5,366 started
input at level 5,366 is 21,465 bytes, generated in 649ms and consumed in 873ms
input at level 5,367 started
input at level 5,367 is 21,469 bytes, generated in 654ms and consumed in 871ms
input at level 5,368 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at net.sf.saxon.expr.parser.Tokenizer.next(Tokenizer.java:270)
	at net.sf.saxon.expr.parser.XPathParser.nextToken(XPathParser.java:272)
	at net.sf.saxon.expr.parser.XPathParser.parseNumericLiteral(XPathParser.java:3432)
	at net.sf.saxon.expr.parser.XPathParser.parseBasicStep(XPathParser.java:3045)
	at net.sf.saxon.expr.parser.XPathParser.parseStepExpression(XPathParser.java:2805)
	at net.sf.saxon.expr.parser.XPathParser.parseRelativePath(XPathParser.java:2726)
	at net.sf.saxon.expr.parser.XPathParser.parsePathExpression(XPathParser.java:2688)
	at net.sf.saxon.expr.parser.XPathParser.parseSimpleMappingExpression(XPathParser.java:2701)
	at net.sf.saxon.expr.parser.XPathParser.parseUnaryExpression(XPathParser.java:2591)
	at net.sf.saxon.expr.parser.XPathParser.parseBinaryExpression(XPathParser.java:1088)
	at net.sf.saxon.expr.parser.XPathParser.parseExprSingle(XPathParser.java:974)
	at net.sf.saxon.expr.parser.XPathParser.parseExpression(XPathParser.java:884)
	at net.sf.saxon.expr.parser.XPathParser.parseParenthesizedExpression(XPathParser.java:3406)
	at net.sf.saxon.expr.parser.XPathParser.parseBasicStep(XPathParser.java:3294)
	at net.sf.saxon.expr.parser.XPathParser.parseStepExpression(XPathParser.java:2805)
	at net.sf.saxon.expr.parser.XPathParser.parseRelativePath(XPathParser.java:2726)
	at net.sf.saxon.expr.parser.XPathParser.parsePathExpression(XPathParser.java:2688)
	at net.sf.saxon.expr.parser.XPathParser.parseSimpleMappingExpression(XPathParser.java:2701)
	at net.sf.saxon.expr.parser.XPathParser.parseUnaryExpression(XPathParser.java:2591)
	at net.sf.saxon.expr.parser.XPathParser.parseBinaryExpression(XPathParser.java:1088)
	at net.sf.saxon.expr.parser.XPathParser.parseExprSingle(XPathParser.java:974)
	at net.sf.saxon.expr.parser.XPathParser.parseExpression(XPathParser.java:884)
	at net.sf.saxon.expr.parser.XPathParser.parseParenthesizedExpression(XPathParser.java:3406)
	at net.sf.saxon.expr.parser.XPathParser.parseBasicStep(XPathParser.java:3294)
	... (stack frames truncated)
```
