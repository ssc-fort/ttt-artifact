# apache-poi — 02-nested-formula

- **pov**: `poi/instances/02-nested-formula/pov`
- **timestamp**: 2026-07-28T14:24:05+1200
- **result**: other (rc=1)
- **main**: `io.github.ssc_fort.pov.poi.Main`

## trace

```
input at level 13,709 is 3,403 bytes, generated in 2,872ms and consumed in 4,739ms
input at level 13,710 is 3,403 bytes, generated in 3,088ms and consumed in 5,009ms
input at level 13,711 is 3,403 bytes, generated in 3,117ms and consumed in 4,586ms
input at level 13,712 is 3,403 bytes, generated in 2,896ms and consumed in 5,918ms
input at level 13,713 is 3,403 bytes, generated in 2,891ms and consumed in 4,739ms
input at level 13,714 is 3,403 bytes, generated in 3,085ms and consumed in 4,673ms
input at level 13,715 is 3,403 bytes, generated in 2,935ms and consumed in 4,568ms
input at level 13,716 is 3,403 bytes, generated in 2,807ms and consumed in 4,563ms
input at level 13,717 is 3,403 bytes, generated in 2,803ms and consumed in 4,724ms
input at level 13,718 is 3,403 bytes, generated in 2,825ms and consumed in 4,629ms
input at level 13,719 is 3,403 bytes, generated in 2,799ms and consumed in 4,634ms
input at level 13,720 is 3,403 bytes, generated in 2,790ms and consumed in 4,657ms
...
	at org.apache.poi.ss.formula.FormulaParser.parseRangeable(FormulaParser.java:583)
	at org.apache.poi.ss.formula.FormulaParser.parseRangeExpression(FormulaParser.java:327)
	at org.apache.poi.ss.formula.FormulaParser.parseSimpleFactor(FormulaParser.java:1579)
	at org.apache.poi.ss.formula.FormulaParser.percentFactor(FormulaParser.java:1537)
	at org.apache.poi.ss.formula.FormulaParser.powerFactor(FormulaParser.java:1524)
	at org.apache.poi.ss.formula.FormulaParser.Term(FormulaParser.java:1898)
	at org.apache.poi.ss.formula.FormulaParser.additiveExpression(FormulaParser.java:2025)
	at org.apache.poi.ss.formula.FormulaParser.concatExpression(FormulaParser.java:2009)
	at org.apache.poi.ss.formula.FormulaParser.comparisonExpression(FormulaParser.java:1966)
	at org.apache.poi.ss.formula.FormulaParser.intersectionExpression(FormulaParser.java:1939)
	at org.apache.poi.ss.formula.FormulaParser.Arguments(FormulaParser.java:1510)
	at org.apache.poi.ss.formula.FormulaParser.function(FormulaParser.java:1383)
	at org.apache.poi.ss.formula.FormulaParser.parseNonRange(FormulaParser.java:927)
	at org.apache.poi.ss.formula.FormulaParser.parseRangeable(FormulaParser.java:583)
	at org.apache.poi.ss.formula.FormulaParser.parseRangeExpression(FormulaParser.java:327)
	at org.apache.poi.ss.formula.FormulaParser.parseSimpleFactor(FormulaParser.java:1579)
	at org.apache.poi.ss.formula.FormulaParser.percentFactor(FormulaParser.java:1537)
	at org.apache.poi.ss.formula.FormulaParser.powerFactor(FormulaParser.java:1524)
	at org.apache.poi.ss.formula.FormulaParser.Term(FormulaParser.java:1898)
	at org.apache.poi.ss.formula.FormulaParser.additiveExpression(FormulaParser.java:2025)
	at org.apache.poi.ss.formula.FormulaParser.concatExpression(FormulaParser.java:2009)
	at org.apache.poi.ss.formula.FormulaParser.comparisonExpression(FormulaParser.java:1966)
	at org.apache.poi.ss.formula.FormulaParser.intersectionExpression(FormulaParser.java:1939)
	at org.apache.poi.ss.formula.FormulaParser.Arguments(FormulaParser.java:1510)
	at org.apache.poi.ss.formula.FormulaParser.function(FormulaParser.java:1383)
	at org.apache.poi.ss.formula.FormulaParser.parseNonRange(FormulaParser.java:927)
	at org.apache.poi.ss.formula.FormulaParser.parseRangeable(FormulaParser.java:583)
	at org.apache.poi.ss.formula.FormulaParser.parseRangeExpression(FormulaParser.java:327)
	at org.apache.poi.ss.formula.FormulaParser.parseSimpleFactor(FormulaParser.java:1579)
	at org.apache.poi.ss.formula.FormulaParser.percentFactor(FormulaParser.java:1537)
	at org.apache.poi.ss.formula.FormulaParser.powerFactor(FormulaParser.java:1524)
	at org.apache.poi.ss.formula.FormulaParser.Term(FormulaParser.java:1898)
	at org.apache.poi.ss.formula.FormulaParser.additiveExpression(FormulaParser.java:2025)
	at org.apache.poi.ss.formula.FormulaParser.concatExpression(FormulaParser.java:2009)
	at org.apache.poi.ss.formula.FormulaParser.comparisonExpression(FormulaParser.java:1966)
	at org.apache.poi.ss.formula.FormulaParser.intersectionExpression(FormulaParser.java:1939)
	at org.apache.poi.ss.formula.FormulaParser.Arguments(FormulaParser.java:1510)
	at org.apache.poi.ss.formula.FormulaParser.function(FormulaParser.java:1383)
	at org.apache.poi.ss.formula.FormulaParser.parseNonRange(FormulaParser.java:927)
	at org.apache.poi.ss.formula.FormulaParser.parseRangeable(FormulaParser.java:583)
```
