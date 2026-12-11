# elementpath — 04-flat-arithmetic

- **pov**: `XSLT-XPath/pypi/elementpath/instances/04-flat-arithmetic/pov`
- **timestamp**: 2026-10-19T08:12:25+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/bin/python`)

## trace

```
input at level 243 is 487 bytes, generated in 1ms and consumed in 970ms
input at level 244 started
input at level 244 is 489 bytes, generated in 0ms and consumed in 981ms
input at level 245 started
input at level 245 is 491 bytes, generated in 0ms and consumed in 993ms
input at level 246 started
input at level 246 is 493 bytes, generated in 0ms and consumed in 1,005ms
input at level 247 started
input at level 247 is 495 bytes, generated in 1ms and consumed in 1,002ms
input at level 248 started
input at level 248 is 497 bytes, generated in 2ms and consumed in 985ms
input at level 249 started
...
	... (earlier stack frames truncated)
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath_tokens/base.py", line 600, in get_operands
    op1 = self.get_argument(context, cls=cls)
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath_tokens/base.py", line 332, in get_argument
    for k, result in enumerate(token.select(copy(context))):
                     ~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath_tokens/base.py", line 197, in select
    item = self.evaluate(context)
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath1/_xpath1_operators.py", line 116, in evaluate__plus_operator
    op1, op2 = self.get_operands(context, cls=ArithmeticProxy)
               ~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath_tokens/base.py", line 600, in get_operands
    op1 = self.get_argument(context, cls=cls)
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath_tokens/base.py", line 332, in get_argument
    for k, result in enumerate(token.select(copy(context))):
                     ~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath_tokens/base.py", line 197, in select
    item = self.evaluate(context)
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath1/_xpath1_operators.py", line 116, in evaluate__plus_operator
    op1, op2 = self.get_operands(context, cls=ArithmeticProxy)
               ~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath_tokens/base.py", line 600, in get_operands
    op1 = self.get_argument(context, cls=cls)
  File "/Users/rasheesh/projects/ttt2.0/experiments/XSLT-XPath/pypi/elementpath/.venv/lib/python3.13/site-packages/elementpath/xpath_tokens/base.py", line 328, in get_argument
    if token.is_reference():
       ~~~~~~~~~~~~~~~~~~^^
RecursionError: maximum recursion depth exceeded
```
