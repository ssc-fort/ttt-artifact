# graphql — 01-nested-query

- **pov**: `GraphQL/npm/graphql/instances/01-nested-query/pov`
- **timestamp**: 2026-08-17T10:19:36+1200
- **result**: stackoverflow
- **runner**: node

## trace

```
input at level 2974 is 8930 bytes, generated in 36ms and consumed in 256ms
input at level 2975 started
input at level 2975 is 8933 bytes, generated in 37ms and consumed in 253ms
input at level 2976 started
input at level 2976 is 8936 bytes, generated in 37ms and consumed in 254ms
input at level 2977 started
input at level 2977 is 8939 bytes, generated in 37ms and consumed in 255ms
input at level 2978 started
input at level 2978 is 8942 bytes, generated in 37ms and consumed in 257ms
input at level 2979 started
input at level 2979 is 8945 bytes, generated in 36ms and consumed in 257ms
input at level 2980 started
...
RangeError: Maximum call stack size exceeded
    at Parser.parseSelectionSet (/Users/jens/Development/TTT2.0/experiments/GraphQL/npm/graphql/node_modules/graphql/language/parser.js:470:20)
    at Parser.parseField (/Users/jens/Development/TTT2.0/experiments/GraphQL/npm/graphql/node_modules/graphql/language/parser.js:522:16)
    at Parser.parseSelection (/Users/jens/Development/TTT2.0/experiments/GraphQL/npm/graphql/node_modules/graphql/language/parser.js:492:14)
```
