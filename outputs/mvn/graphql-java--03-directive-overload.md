# graphql-java — 03-directive-overload

- **pov**: `GraphQL/mvn/graphql-java/instances/03-directive-overload/pov`
- **timestamp**: 2026-08-12T22:43:06+1200
- **result**: timeout
- **runner**: java (`io.github.ssc_fort.pov.graphql.Main`)

## trace

```
input at level 59,645 started
input at level 59,646 started
input at level 59,647 started
input at level 59,648 started
input at level 59,649 started
input at level 59,650 started
input at level 59,651 started
input at level 59,652 started
input at level 59,653 started
input at level 59,654 started
input at level 59,655 started
input at level 59,656 started
...
timeout reached
reached level 59653
--- other exception stacktrace started here --- 
at input level 7498 (consumption)
graphql.parser.exceptions.ParseCancelledException: More than 15,000 'grammar' tokens have been presented. To prevent Denial Of Service attacks, parsing has been cancelled.
	at graphql.parser.Parser.throwIfTokenProblems(Parser.java:411)
	at graphql.parser.Parser.lambda$getSafeTokenSource$4(Parser.java:322)
	at graphql.parser.SafeTokenSource.callbackIfMaxExceeded(SafeTokenSource.java:61)
	at graphql.parser.SafeTokenSource.nextToken(SafeTokenSource.java:53)
	at graphql.org.antlr.v4.runtime.BufferedTokenStream.fetch(BufferedTokenStream.java:169)
	at graphql.org.antlr.v4.runtime.BufferedTokenStream.sync(BufferedTokenStream.java:152)
	at graphql.org.antlr.v4.runtime.BufferedTokenStream.consume(BufferedTokenStream.java:136)
	at graphql.org.antlr.v4.runtime.Parser.consume(Parser.java:571)
	at graphql.org.antlr.v4.runtime.Parser.match(Parser.java:205)
	at graphql.parser.antlr.GraphqlParser.selectionSet(GraphqlParser.java:5278)
	at graphql.parser.antlr.GraphqlParser.operationDefinition(GraphqlParser.java:5065)
	at graphql.parser.antlr.GraphqlParser.definition(GraphqlParser.java:261)
	at graphql.parser.antlr.GraphqlParser.document(GraphqlParser.java:194)
	at graphql.parser.Parser.lambda$parseDocumentImpl$0(Parser.java:168)
	at graphql.parser.Parser.parseImpl(Parser.java:238)
	at graphql.parser.Parser.parseDocumentImpl(Parser.java:172)
	at graphql.parser.Parser.parseDocument(Parser.java:147)
	at graphql.parser.Parser.parse(Parser.java:86)
	at io.github.ssc_fort.pov.graphql.Main.consume(Main.java:136)
	at io.github.ssc_fort.pov.graphql.Main.main(Main.java:104)
--- other exception stacktrace ends here --- 
note: graphql.parser.exceptions.ParseCancelledException first seen at level 7498 (consumption); earlier level(s) consumed cleanly
```
