# apache-poi — 04-ole2-poifs-block-chains

- **pov**: `poi/mvn/poi-ooxml/instances/04-ole2-poifs-block-chains/pov`
- **timestamp**: 2026-08-12T23:46:50+1200
- **result**: other error (java.lang.IllegalStateException)
- **runner**: java (`io.github.ssc_fort.pov.poi.Main`)

## trace

```
input at level 231,259 started
input at level 231,260 started
input at level 231,261 started
input at level 231,262 started
input at level 231,263 started
input at level 231,264 started
input at level 231,265 started
input at level 231,266 started
input at level 231,267 started
input at level 231,268 started
input at level 231,269 started
input at level 231,270 started
...
input at level 231,247 started
input at level 231,248 started
input at level 231,249 started
input at level 231,250 started
input at level 231,251 started
input at level 231,252 started
input at level 231,253 started
input at level 231,254 started
input at level 231,255 started
input at level 231,256 started
input at level 231,257 started
input at level 231,258 started
input at level 231,259 started
input at level 231,260 started
input at level 231,261 started
input at level 231,262 started
timeout reached
input at level 231,263 started
input at level 231,264 started
input at level 231,265 started
reached level 231262
--- other exception stacktrace started here --- 
at input level 1 (consumption)
java.lang.IllegalStateException: Potential loop detected - Block 1 was already claimed but was just requested again
	at org.apache.poi.poifs.filesystem.BlockStore$ChainLoopDetector.claim(BlockStore.java:109)
	at org.apache.poi.poifs.filesystem.POIFSStream$StreamBlockByteBufferIterator.next(POIFSStream.java:211)
	at org.apache.poi.poifs.filesystem.POIFSStream$StreamBlockByteBufferIterator.next(POIFSStream.java:188)
	at org.apache.poi.poifs.property.PropertyTable.<init>(PropertyTable.java:84)
	at org.apache.poi.poifs.property.PropertyTable.<init>(PropertyTable.java:72)
	at org.apache.poi.poifs.filesystem.POIFSFileSystem.readCoreContents(POIFSFileSystem.java:425)
	at org.apache.poi.poifs.filesystem.POIFSFileSystem.<init>(POIFSFileSystem.java:361)
	at io.github.ssc_fort.pov.poi.Main.consume(Main.java:196)
	at io.github.ssc_fort.pov.poi.Main.main(Main.java:109)
--- other exception stacktrace ends here --- 
input at level 231,266 started
input at level 231,267 started
input at level 231,268 started
input at level 231,269 started
input at level 231,270 started
other error: java.lang.IllegalStateException (first seen at level 1, consumption)
--- other exception stacktrace started here --- 
at input level 1 (consumption)
java.lang.IllegalStateException: Potential loop detected - Block 1 was already claimed but was just requested again
	at org.apache.poi.poifs.filesystem.BlockStore$ChainLoopDetector.claim(BlockStore.java:109)
	at org.apache.poi.poifs.filesystem.POIFSStream$StreamBlockByteBufferIterator.next(POIFSStream.java:211)
	at org.apache.poi.poifs.filesystem.POIFSStream$StreamBlockByteBufferIterator.next(POIFSStream.java:188)
	at org.apache.poi.poifs.property.PropertyTable.<init>(PropertyTable.java:84)
	at org.apache.poi.poifs.property.PropertyTable.<init>(PropertyTable.java:72)
	at org.apache.poi.poifs.filesystem.POIFSFileSystem.readCoreContents(POIFSFileSystem.java:425)
	at org.apache.poi.poifs.filesystem.POIFSFileSystem.<init>(POIFSFileSystem.java:361)
	at io.github.ssc_fort.pov.poi.Main.consume(Main.java:196)
	at io.github.ssc_fort.pov.poi.Main.main(Main.java:109)
--- other exception stacktrace ends here --- 
other error: java.lang.IllegalStateException (first seen at level 1, consumption)
```
