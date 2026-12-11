# Java / Maven TTT analysis

This directory contains the Soot-based Java analyser, the shared Java harness, sample fixtures,
payload resources and JUnit tests. See the [repository README](../../README.md) for the TTT model,
CLI examples and design notes.

Requires Maven and JDK 17 or newer. From the repository root:

```bash
mvn -f ttt/mvn/pom.xml test
mvn -f ttt/mvn/pom.xml package
mvn -f ttt/mvn/pom.xml install -DskipTests
```

The runnable analyser is `ttt/mvn/target/ttt-analysis.jar`. Installing it makes the existing
`io.github.ssc_fort:ttt-analysis:1.0.0` artifact available to experiment benches that use the shared
harness. You can also run Maven directly inside this directory with `mvn test` or `mvn package`.

```text
ttt/mvn/
  pom.xml
  src/main/java/io/github/ssc_fort/ttt/   analyser, harness, generators and fixtures
  src/main/resources/payloads/           sample payloads
  src/test/java/io/github/ssc_fort/ttt/   JUnit tests
  target/                               generated build output
```

Per-library experiments remain under `experiments/<format>/mvn/<library>/`. Their analysis
scripts build and run the analyser from this directory. Repository-level orchestration remains:

```bash
./run-all-ttt-mvn.sh              # static findings in each experiment's results/
./run-all-povs-mvn.sh             # Markdown reports in outputs/mvn/
```

Those two commands run from the repository root. The shared Python payload generator also stays
at `tools/gen_payloads.py`; its default destination is `ttt/mvn/src/main/resources/payloads/`.
