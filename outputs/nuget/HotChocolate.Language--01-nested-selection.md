# HotChocolate.Language — 01-nested-selection

- **pov**: `GraphQL/nuget/HotChocolate.Language/instances/01-nested-selection/pov`
- **timestamp**: 2026-12-08T13:30:57+1300
- **result**: timeout
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
input at level 152592 started
input at level 152593 started
input at level 152594 started
input at level 152595 started
input at level 152596 started
input at level 152597 started
input at level 152598 started
input at level 152599 started
input at level 152600 started
input at level 152601 started
input at level 152602 started
input at level 152603 started
...
timeout reached
reached level 152601
consumer rejected generated inputs; first at level 200: SyntaxException
--- other exception stacktrace started here --- 
at input level 200 (consumption)
HotChocolate.Language.SyntaxException: Document exceeds the maximum allowed recursion depth of 200. Parsing aborted.
   at HotChocolate.Language.Utf8GraphQLParser.ParseSelectionSet()
   at HotChocolate.Language.Utf8GraphQLParser.ParseField()
   at HotChocolate.Language.Utf8GraphQLParser.ParseSelection()
   at HotChocolate.Language.Utf8GraphQLParser.ParseSelectionSet()
   at HotChocolate.Language.Utf8GraphQLParser.ParseField()
   at HotChocolate.Language.Utf8GraphQLParser.ParseSelection()
   at HotChocolate.Language.Utf8GraphQLParser.ParseSelectionSet()
   at HotChocolate.Language.Utf8GraphQLParser.ParseField()
   at HotChocolate.Language.Utf8GraphQLParser.ParseSelection()
   at HotChocolate.Language.Utf8GraphQLParser.ParseSelectionSet()
   at HotChocolate.Language.Utf8GraphQLParser.ParseField()
   at HotChocolate.Language.Utf8GraphQLParser.ParseSelection()
   at HotChocolate.Language.Utf8GraphQLParser.ParseSelectionSet()
   at HotChocolate.Language.Utf8GraphQLParser.ParseField()
   at HotChocolate.Language.Utf8GraphQLParser.ParseSelection()
   at HotChocolate.Language.Utf8GraphQLParser.ParseSelectionSet()
   at HotChocolate.Language.Utf8GraphQLParser.ParseField()
   at HotChocolate.Language.Utf8GraphQLParser.ParseSelection()
   at HotChocolate.Language.Utf8GraphQLParser.ParseSelectionSet()
   at HotChocolate.Language.Utf8GraphQLParser.ParseField()
   at HotChocolate.Language.Utf8GraphQLParser.ParseSelection()
   at HotChocolate.Language.Utf8GraphQLParser.ParseSelectionSet()
   at HotChocolate.Language.Utf8GraphQLParser.ParseField()
   at HotChocolate.Language.Utf8GraphQLParser.ParseSelection()
   at HotChocolate.Language.Utf8GraphQLParser.ParseSelectionSet()
   at HotChocolate.Language.Utf8GraphQLParser.ParseField()
   at HotChocolate.Language.Utf8GraphQLParser.ParseSelection()
   at HotChocolate.Language.Utf8GraphQLParser.ParseSelectionSet()
   at HotChocolate.Language.Utf8GraphQLParser.ParseField()
--- other exception stacktrace ends here --- 
note: SyntaxException first seen at level 200 (consumption); earlier level(s) consumed cleanly
```
