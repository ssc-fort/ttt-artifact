# 03 — shared-string-backrefs

> **Status: PoV GENERATED; DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/CBOR/mvn/jackson-smile/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: memory amplification (the requested back-reference vector).** With Smile's shared-string-value feature, repeated short strings are written as 2-byte back-references, so a small stream materializes into n string nodes. This is a *constant-factor* amplification (not exponential); at scale the materialized tree exhausts memory. Honest caveat: because building the source list also costs O(n), the asymmetry is modest — it demonstrates the back-reference feature rather than a tiny-input bomb.

## 2. The TTT instance
- **Amplifier / traversal:** shared-string back-references -> small stream expands to many materialized nodes.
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
  src/test/java/.../SharedStringBackrefsPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
