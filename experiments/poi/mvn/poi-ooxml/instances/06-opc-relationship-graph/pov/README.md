# PoV — cyclic OPC relationships

Self-contained project (pom.xml + test). The payload `src/test/resources/opc-cycle-4.xlsx` is a
valid workbook whose custom parts reference each other in a cycle. The test opens it with
`OPCPackage` and follows related parts without a visited set under a runtime cap; passes IFF the
walk does not terminate. NOTE: this is a hazard for relationship-walking client code, not a loop
inside POI's parser. Regenerate other cycle lengths with `OpcGenerators`.
