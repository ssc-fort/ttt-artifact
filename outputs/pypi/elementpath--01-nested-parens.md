# elementpath — 01-nested-parens

- **pov**: `XSLT-XPath/pypi/elementpath/instances/01-nested-parens/pov`
- **timestamp**: 2026-10-19T08:12:22+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/bin/python`)

## trace

```
input at level 490 is 981 bytes, generated in 0ms and consumed in 945ms
input at level 491 started
input at level 491 is 983 bytes, generated in 0ms and consumed in 945ms
input at level 492 started
input at level 492 is 985 bytes, generated in 1ms and consumed in 951ms
input at level 493 started
input at level 493 is 987 bytes, generated in 0ms and consumed in 983ms
input at level 494 started
input at level 494 is 989 bytes, generated in 0ms and consumed in 955ms
input at level 495 started
input at level 495 is 991 bytes, generated in 0ms and consumed in 959ms
input at level 496 started
...
	... (earlier stack frames truncated)
    left = self.token.nud()
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath2/_xpath2_operators.py", line 452, in nud__parenthesized_expression
    self[:] = self.parser.expression(),
              ~~~~~~~~~~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/tdop.py", line 623, in expression
    left = self.token.nud()
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath2/_xpath2_operators.py", line 452, in nud__parenthesized_expression
    self[:] = self.parser.expression(),
              ~~~~~~~~~~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/tdop.py", line 623, in expression
    left = self.token.nud()
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath2/_xpath2_operators.py", line 452, in nud__parenthesized_expression
    self[:] = self.parser.expression(),
              ~~~~~~~~~~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/tdop.py", line 623, in expression
    left = self.token.nud()
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath2/_xpath2_operators.py", line 452, in nud__parenthesized_expression
    self[:] = self.parser.expression(),
              ~~~~~~~~~~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/tdop.py", line 622, in expression
    self.advance()
    ~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath2/xpath2_parser.py", line 220, in advance
    super(XPath2Parser, self).advance(*symbols, message=message)
    ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^
RecursionError: maximum recursion depth exceeded
```
