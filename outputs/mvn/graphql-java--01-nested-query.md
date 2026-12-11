# graphql-java — 01-nested-query

- **pov**: `GraphQL/mvn/graphql-java/instances/01-nested-query/pov`
- **timestamp**: 2026-08-12T22:41:02+1200
- **result**: timeout
- **runner**: java (`io.github.ssc_fort.pov.graphql.Main`)

## trace

```
input at level 15,552 started
input at level 15,553 started
input at level 15,554 started
input at level 15,555 started
input at level 15,556 started
input at level 15,557 started
input at level 15,558 started
input at level 15,559 started
input at level 15,560 started
input at level 15,561 started
input at level 15,562 started
input at level 15,563 started
...
timeout reached
reached level 15563
--- other exception stacktrace started here --- 
at input level 165 (consumption)
graphql.parser.exceptions.ParseCancelledTooDeepException: More than 500 deep 'grammar' rules have been entered. To prevent Denial Of Service attacks, parsing has been cancelled.
	at graphql.parser.Parser.throwIfTokenProblems(Parser.java:409)
	at graphql.parser.Parser$2.enterEveryRule(Parser.java:346)
	at graphql.org.antlr.v4.runtime.Parser.triggerEnterRuleEvent(Parser.java:396)
	at graphql.org.antlr.v4.runtime.Parser.enterRule(Parser.java:630)
	at graphql.parser.antlr.GraphqlParser.field(GraphqlParser.java:5401)
	at graphql.parser.antlr.GraphqlParser.selection(GraphqlParser.java:5333)
	at graphql.parser.antlr.GraphqlParser.selectionSet(GraphqlParser.java:5270)
	at graphql.parser.antlr.GraphqlParser.field(GraphqlParser.java:5444)
	at graphql.parser.antlr.GraphqlParser.selection(GraphqlParser.java:5333)
	at graphql.parser.antlr.GraphqlParser.selectionSet(GraphqlParser.java:5270)
	at graphql.parser.antlr.GraphqlParser.field(GraphqlParser.java:5444)
	at graphql.parser.antlr.GraphqlParser.selection(GraphqlParser.java:5333)
	at graphql.parser.antlr.GraphqlParser.selectionSet(GraphqlParser.java:5270)
	at graphql.parser.antlr.GraphqlParser.field(GraphqlParser.java:5444)
	at graphql.parser.antlr.GraphqlParser.selection(GraphqlParser.java:5333)
	at graphql.parser.antlr.GraphqlParser.selectionSet(GraphqlParser.java:5270)
	at graphql.parser.antlr.GraphqlParser.field(GraphqlParser.java:5444)
	at graphql.parser.antlr.GraphqlParser.selection(GraphqlParser.java:5333)
	at graphql.parser.antlr.GraphqlParser.selectionSet(GraphqlParser.java:5270)
	at graphql.parser.antlr.GraphqlParser.field(GraphqlParser.java:5444)
	at graphql.parser.antlr.GraphqlParser.selection(GraphqlParser.java:5333)
	at graphql.parser.antlr.GraphqlParser.selectionSet(GraphqlParser.java:5270)
	at graphql.parser.antlr.GraphqlParser.field(GraphqlParser.java:5444)
	at graphql.parser.antlr.GraphqlParser.selection(GraphqlParser.java:5333)
	at graphql.parser.antlr.GraphqlParser.selectionSet(GraphqlParser.java:5270)
	at graphql.parser.antlr.GraphqlParser.field(GraphqlParser.java:5444)
	at graphql.parser.antlr.GraphqlParser.selection(GraphqlParser.java:5333)
	at graphql.parser.antlr.GraphqlParser.selectionSet(GraphqlParser.java:5270)
	at graphql.parser.antlr.GraphqlParser.field(GraphqlParser.java:5444)
	at graphql.parser.antlr.GraphqlParser.selection(GraphqlParser.java:5333)
	... 482 more frame(s)
--- other exception stacktrace ends here --- 
note: graphql.parser.exceptions.ParseCancelledTooDeepException first seen at level 165 (consumption); earlier level(s) consumed cleanly
```
