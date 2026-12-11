# graphql-core — 01-nested-query

- **pov**: `GraphQL/pypi/graphql-core/instances/01-nested-query/pov`
- **timestamp**: 2026-10-19T08:12:33+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/GraphQL/pypi/graphql-core/.venv/bin/python`)

## trace

```
input at level 240 is 728 bytes, generated in 23ms and consumed in 10,274ms
input at level 241 started
input at level 241 is 731 bytes, generated in 21ms and consumed in 10,271ms
input at level 242 started
input at level 242 is 734 bytes, generated in 22ms and consumed in 10,224ms
input at level 243 started
input at level 243 is 737 bytes, generated in 22ms and consumed in 13,122ms
input at level 244 started
input at level 244 is 740 bytes, generated in 22ms and consumed in 10,300ms
input at level 245 started
input at level 245 is 743 bytes, generated in 22ms and consumed in 10,369ms
input at level 246 started
...
	... (earlier stack frames truncated)
    selections=self.many(
               ~~~~~~~~~^
        TokenKind.BRACE_L, self.parse_selection, TokenKind.BRACE_R
        ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
    ),
    ^
  File "/Users/rasheesh/projects/ttt2.0/experiments/GraphQL/pypi/graphql-core/.venv/lib/python3.13/site-packages/graphql/language/parser.py", line 1329, in many
    self.expect_token(open_kind)
    ~~~~~~~~~~~~~~~~~^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/GraphQL/pypi/graphql-core/.venv/lib/python3.13/site-packages/graphql/language/parser.py", line 1223, in expect_token
    self.advance_lexer()
    ~~~~~~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/GraphQL/pypi/graphql-core/.venv/lib/python3.13/site-packages/graphql/language/parser.py", line 1358, in advance_lexer
    token = self._lexer.advance()
  File "/Users/rasheesh/projects/ttt2.0/experiments/GraphQL/pypi/graphql-core/.venv/lib/python3.13/site-packages/graphql/language/lexer.py", line 38, in advance
    token = self.token = self.lookahead()
                         ~~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/GraphQL/pypi/graphql-core/.venv/lib/python3.13/site-packages/graphql/language/lexer.py", line 50, in lookahead
    next_token = self.read_next_token(token.end)
  File "/Users/rasheesh/projects/ttt2.0/experiments/GraphQL/pypi/graphql-core/.venv/lib/python3.13/site-packages/graphql/language/lexer.py", line 139, in read_next_token
    return self.read_name(position)
           ~~~~~~~~~~~~~~^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/GraphQL/pypi/graphql-core/.venv/lib/python3.13/site-packages/graphql/language/lexer.py", line 450, in read_name
    if not is_name_continue(char):
           ~~~~~~~~~~~~~~~~^^^^^^
RecursionError: maximum recursion depth exceeded
```
