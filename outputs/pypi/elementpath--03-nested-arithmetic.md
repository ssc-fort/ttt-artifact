# elementpath — 03-nested-arithmetic

- **pov**: `XSLT-XPath/pypi/elementpath/instances/03-nested-arithmetic/pov`
- **timestamp**: 2026-10-19T08:12:24+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/bin/python`)

## trace

```
input at level 242 is 969 bytes, generated in 0ms and consumed in 1,606ms
input at level 243 started
input at level 243 is 973 bytes, generated in 0ms and consumed in 1,520ms
input at level 244 started
input at level 244 is 977 bytes, generated in 0ms and consumed in 1,501ms
input at level 245 started
input at level 245 is 981 bytes, generated in 0ms and consumed in 1,509ms
input at level 246 started
input at level 246 is 985 bytes, generated in 1ms and consumed in 1,513ms
input at level 247 started
input at level 247 is 989 bytes, generated in 0ms and consumed in 1,516ms
input at level 248 started
...
	... (earlier stack frames truncated)
    left = self.token.led(left)
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/tdop.py", line 788, in led
    self[:] = left, self.parser.expression(rbp=bp)
                    ~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/tdop.py", line 623, in expression
    left = self.token.nud()
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath2/_xpath2_operators.py", line 452, in nud__parenthesized_expression
    self[:] = self.parser.expression(),
              ~~~~~~~~~~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/tdop.py", line 626, in expression
    left = self.token.led(left)
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/tdop.py", line 788, in led
    self[:] = left, self.parser.expression(rbp=bp)
                    ~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^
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
