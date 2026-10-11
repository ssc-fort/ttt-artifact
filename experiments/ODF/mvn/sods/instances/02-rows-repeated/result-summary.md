# 02 — rows-repeated

> **Status: input GENERATED (see input/); DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/ODF/mvn/sods/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: OutOfMemory.** A single row with a huge `number-rows-repeated` expands into N rows -> OOM.

## 2. The TTT instance
- **Amplifier / traversal:** table:number-rows-repeated=N -> eager row expansion (OOM).
- **Trigger:** SODS (com.github.miachm.sods.SpreadSheet).

## 3. The generated input `g(n)`
Binary ODF package (`.ods` = ZIP of mimetype + content.xml + manifest), committed under `input/`
and built by pure construction (no library needed).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins com.github.miachm.sods:SODS:1.10.1 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../RowsRepeatedPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
