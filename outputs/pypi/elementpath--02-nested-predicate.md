# elementpath — 02-nested-predicate

- **pov**: `XSLT-XPath/pypi/elementpath/instances/02-nested-predicate/pov`
- **timestamp**: 2026-10-19T08:12:23+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/bin/python`)

## trace

```
input at level 490 is 1,471 bytes, generated in 0ms and consumed in 1,436ms
input at level 491 started
input at level 491 is 1,474 bytes, generated in 0ms and consumed in 1,565ms
input at level 492 started
input at level 492 is 1,477 bytes, generated in 1ms and consumed in 1,449ms
input at level 493 started
input at level 493 is 1,480 bytes, generated in 0ms and consumed in 1,444ms
input at level 494 started
input at level 494 is 1,483 bytes, generated in 0ms and consumed in 1,461ms
input at level 495 started
input at level 495 is 1,486 bytes, generated in 0ms and consumed in 1,457ms
input at level 496 started
...
	... (earlier stack frames truncated)
    left = self.token.led(left)
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath1/_xpath1_operators.py", line 400, in led__predicate
    self[:] = left, self.parser.expression()
                    ~~~~~~~~~~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/tdop.py", line 626, in expression
    left = self.token.led(left)
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath1/_xpath1_operators.py", line 400, in led__predicate
    self[:] = left, self.parser.expression()
                    ~~~~~~~~~~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/tdop.py", line 626, in expression
    left = self.token.led(left)
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath1/_xpath1_operators.py", line 400, in led__predicate
    self[:] = left, self.parser.expression()
                    ~~~~~~~~~~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/tdop.py", line 626, in expression
    left = self.token.led(left)
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath1/_xpath1_operators.py", line 400, in led__predicate
    self[:] = left, self.parser.expression()
                    ~~~~~~~~~~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/tdop.py", line 622, in expression
    self.advance()
    ~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath2/xpath2_parser.py", line 220, in advance
    super(XPath2Parser, self).advance(*symbols, message=message)
    ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^
RecursionError: maximum recursion depth exceeded
```
