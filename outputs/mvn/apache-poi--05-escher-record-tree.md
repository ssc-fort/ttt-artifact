# apache-poi — 05-escher-record-tree

- **pov**: `poi/mvn/poi-ooxml/instances/05-escher-record-tree/pov`
- **timestamp**: 2026-08-12T23:47:52+1200
- **result**: timeout
- **runner**: java (`io.github.ssc_fort.pov.poi.Main`)

## trace

```
input at level 11,593 started
input at level 11,594 started
input at level 11,595 started
input at level 11,596 started
input at level 11,597 started
input at level 11,598 started
input at level 11,599 started
input at level 11,600 started
input at level 11,601 started
input at level 11,602 started
input at level 11,603 started
input at level 11,604 started
...
timeout reached
reached level 11604
--- other exception stacktrace started here --- 
at input level 1001 (consumption)
java.lang.IllegalStateException: Had more than the limit of 1000 nested child notes
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:97)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	at org.apache.poi.ddf.EscherContainerRecord.fillFields(EscherContainerRecord.java:107)
	... 975 more frame(s)
--- other exception stacktrace ends here --- 
note: java.lang.IllegalStateException first seen at level 1001 (consumption); earlier level(s) consumed cleanly
```
