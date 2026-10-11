# 04 — flat-array

> **Status: PoV GENERATED; DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/CBOR/mvn/jackson-smile/run.sh`; result in `analysis/verdict.txt`.

> Note: the standalone `Main` escalates forever looking for a crash; a discriminator never
> crashes, so the run ends via the 60s watchdog (`timeout reached`) with flat per-level times.

## 1. Is this a DoS vulnerability?
**Predicted: bounded / linear (discriminator).** A single flat Smile array of n distinct integers deserializes in linear time.

## 2. The TTT instance
- **Amplifier / traversal:** one flat Smile array of n ints -> width, not depth (discriminator).
- **Trigger:** jackson-dataformat-smile (ObjectMapper(SmileFactory).readTree).

## 3. The generated input `g(n)`
Binary Smile — produced at runtime by `Main.generate` / `SmileGenerators` (needs the library; not
committed). See `input/README.md`.

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins com.fasterxml.jackson.dataformat:jackson-dataformat-smile:2.11.0 + jackson-databind + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../FlatArrayPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
