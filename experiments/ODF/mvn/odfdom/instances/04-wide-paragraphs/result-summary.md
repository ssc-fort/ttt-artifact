# 04 — wide-paragraphs

> **Status: input GENERATED (see input/); DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/ODF/mvn/odfdom/run.sh`; result in `analysis/verdict.txt`.

> Note: the standalone `Main` escalates forever looking for a crash; a discriminator never
> crashes, so the run ends via the 60s watchdog (`timeout reached`) with flat per-level times.

## 1. Is this a DoS vulnerability?
**Predicted: bounded / linear (discriminator).** Many flat paragraphs parse in linear time.

## 2. The TTT instance
- **Amplifier / traversal:** many flat <text:p> -> width, not depth (discriminator).
- **Trigger:** odfdom-java (org.odftoolkit.odfdom.doc.OdfDocument).

## 3. The generated input `g(n)`
Binary ODF package (`.odt` = ZIP of mimetype + content.xml + manifest), committed under `input/`
and built by pure construction (no library needed).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins org.odftoolkit:odfdom-java:0.12.0 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../WideParagraphsPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
