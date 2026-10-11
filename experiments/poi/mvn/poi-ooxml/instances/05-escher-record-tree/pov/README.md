# PoV — nested Escher records

Self-contained project (pom.xml + test). The test inlines the generator for `n` nested
`EscherContainerRecord`s and parses them with POI's `DefaultEscherRecordFactory` under a runtime
cap, sweeping depth into the hundreds of thousands. Passes IFF parsing blows up
(`StackOverflowError`) while a shallow blob is fine. Regenerate standalone blobs with
`EscherGenerators` (see `../input/`). Expected on POI 5.5.1: PASS if POI bounds no recursion; FAIL
if it does.
