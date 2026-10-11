# experiments/json-ld — the full pipeline, wired for titanium-json-ld

Mirrors `experiments/poi`. The **TTT static analysis** runs **once at the root** (`results/`); then
**each candidate JSON-LD amplifier gets its own folder** under `instances/`, holding its generated
input, per-instance analysis (harness CSV + verdict), a self-contained PoV project, and a
`result-summary.md`.

```
experiments/json-ld/mvn/titanium-json-ld/
  run.sh            end-to-end: root analysis, then per-instance generate + evaluate
  run-ttt.sh        root analysis: TTT on titanium-json-ld -> results/{ttt-analysis.txt, findings.json}
  run-bench.sh      per-instance: sweep every workload with titanium under the harness
  bench/            shared engine: Workload + JsonLdGenerators + JsonLdWorkloads + Bench
  results/          ROOT analysis: ttt-analysis.txt, findings.json, JSONLD-CANDIDATES.md
  instances/
    01-nested-node-expansion/    deep node objects -> expansion recursion (stack)      (generator)
    02-nested-scoped-contexts/   scoped @context recursion                              (generator)
    03-term-definition-chain/    recursive term definition (prefix chain)               (generator)
    04-framing-cycle/            framing over a cyclic node graph (many-to-many)        (generator)
    _controls/                   flat document (linear baseline)
```

Each `instances/<id>/result-summary.md` answers: (1) is it a DoS, (2) the TTT instance
(composite/traversal/trigger), (3) the generated input, (4) the harness results, (5) the PoV project
structure. Folders map 1:1 to the sections of `results/JSONLD-CANDIDATES.md`.

## Prerequisites

A JDK (8/11/17) and Maven **with Maven Central access** (to resolve Soot and to fetch titanium).
Titanium is a JSON-P client, so a Jakarta JSON provider is on the classpath
(`org.glassfish:jakarta.json:2.0.1`, paired with titanium `1.4.0`). Then:

```bash
cd experiments/json-ld
./run.sh            # or: ./run.sh 20 8000 3   (MAX_DEPTH, CAP_MS, REPEATS)
```

## One generator per candidate

`JsonLdWorkloads` maps each candidate to a depth-parameterised generator `g(n)` and a titanium
trigger. **All inputs are plain JSON-LD text**, so they are generated with no library and are
committed under each instance's `input/`.

| Workload | Amplifier | g(n) | trigger |
|----------|-----------|------|---------|
| `nested-node` | node-object expansion (tree) | `{"http://ex.org/p":{…}}` n deep | `JsonLd.expand` |
| `scoped-context` | scoped `@context` recursion | term `p → {@id,@context:{p→…}}` n deep | `JsonLd.expand` |
| `term-chain` | recursive term definition | `@context:{t0:"t1:",…,tN:"IRI"}` | `JsonLd.expand` |
| `framing-cycle` | framing over a cyclic graph | `@graph` of `n0→…→n(k)→n0` + frame | `JsonLd.frame` |
| `flat` | linear control | n sibling properties | `JsonLd.expand` |

## How to read the result

`Bench` prints a trial table + verdict per workload and a one-row-per-candidate summary. Modern
titanium implements the JSON-LD 1.1 algorithms with the spec's cycle guards, so **02–04 are likely
bounded** (the oracle acts as a discriminator) and **01 (deep nesting) is the most likely to blow
up** via `StackOverflowError` at large depth. A clean negative is still a result.

## Provenance / honesty

`results/findings.json` is a **source-derived candidate catalogue** until you run `run-ttt.sh`
(which overwrites it with the analyzer's real output). Inputs were generated and validated as JSON
in-repo; the titanium triggers run on your machine (Maven Central needed). Follow responsible
disclosure for anything reproduced against a current release.
