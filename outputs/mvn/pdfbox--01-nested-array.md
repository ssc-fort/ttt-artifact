# pdfbox — 01-nested-array

- **pov**: `PDF/mvn/pdfbox/instances/01-nested-array/pov`
- **timestamp**: 2026-08-12T23:18:32+1200
- **result**: timeout
- **runner**: java (`io.github.ssc_fort.pov.pdf.Main`)

## trace

```
input at level 68,525 started
input at level 68,526 started
input at level 68,527 started
input at level 68,528 started
input at level 68,529 started
input at level 68,530 started
input at level 68,531 started
input at level 68,532 started
input at level 68,533 started
input at level 68,534 started
input at level 68,535 started
input at level 68,536 started
...
timeout reached
reached level 68534
--- other exception stacktrace started here --- 
at input level 249 (consumption)
java.io.IOException: Missing root object specification in trailer.
	at org.apache.pdfbox.pdfparser.PDFParser.initialParse(PDFParser.java:112)
	at org.apache.pdfbox.pdfparser.PDFParser.parse(PDFParser.java:171)
	at org.apache.pdfbox.pdfparser.PDFParser.parse(PDFParser.java:136)
	at org.apache.pdfbox.Loader.loadPDF(Loader.java:235)
	at org.apache.pdfbox.Loader.loadPDF(Loader.java:207)
	at org.apache.pdfbox.Loader.loadPDF(Loader.java:187)
	at org.apache.pdfbox.Loader.loadPDF(Loader.java:170)
	at io.github.ssc_fort.pov.pdf.Main.consume(Main.java:133)
	at io.github.ssc_fort.pov.pdf.Main.main(Main.java:95)
--- other exception stacktrace ends here --- 
note: java.io.IOException first seen at level 249 (consumption); earlier level(s) consumed cleanly
```
