# experiments/Kryo/mvn/kryo — pipeline wired for Kryo

Mirrors `experiments/poi`. TTT analysis runs once at the root (`results/`); each candidate Kryo
amplifier gets a folder under `instances/` with its generated payload, per-instance analysis, a
self-contained PoV, and a `result-summary.md`. **Target:** `com.esotericsoftware:kryo:5.6.2`.

```
run.sh · run-ttt.sh · run-bench.sh
bench/     Workload + KryoGenerators + KryoWorkloads + Bench
results/   ttt-analysis.txt, findings.json, KRYO-CANDIDATES.md
instances/
  01-nested-collection/  nested List  -> CollectionSerializer.read recursion (StackOverflow)
  02-nested-map/         nested Map   -> MapSerializer.read recursion        (StackOverflow)
  03-object-chain/       Node{next}   -> FieldSerializer.read recursion       (StackOverflow)
  04-hashset-bomb/       SerialDoS    -> recursive HashSet.hashCode() on read (exponential; strong)
  _controls/             n integers (linear)
```

Kryo payloads are **binary** and need the library to produce, so `input/` files are generated at
runtime (by each `Main.generate` and by `KryoGenerators`), not committed — see each
`instances/<id>/input/README.md`. The trigger deserializes via `Kryo.readClassAndObject`, which
drives Kryo's recursive collection/map/field serializers (01–03) or the recursive
`HashSet.hashCode()` during set reconstruction (04). The recursion payloads are serialized on a
large-stack writer thread so the **write** succeeds and the blow-up is on the **read** side (the
realistic vector). Prereq: JDK + Maven with Maven Central. Then `./run.sh`.

**Expect:** `nested-collection`, `nested-map`, `object-chain` StackOverflow on deserialize; Kryo is
explicitly not safe for untrusted data and applies no depth bound by default (`setMaxDepth` is the
mitigation). `hashset-bomb` is the strong candidate — the paper's SerialDoS under a new (Kryo)
trigger — and blows up in time. `findings.json` is a source-derived catalogue until `run-ttt.sh`
overwrites it.
