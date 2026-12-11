# input/ — generated at runtime

Kryo payloads are **binary** and require the Kryo library to produce, so they are not committed here
(the analysis sandbox has no Maven Central access). They are created on demand:

- `Main.generate(depth)` builds and serializes the payload each time the standalone runner escalates;
- `bench` (`KryoGenerators`) writes `.kryo` files into this folder when you run `../../run-bench.sh`
  (or `java ... io.github.ssc_fort.experiments.kryo.KryoGenerators <dir> <depth>`).
