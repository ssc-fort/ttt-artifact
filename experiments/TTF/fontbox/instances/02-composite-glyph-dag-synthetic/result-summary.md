# 02 — Composite-glyph DAG synthesised from the analysis output alone

> **Status: PoV GENERATED ✅; DoS verdict CONFIRMED ✅ on `org.apache.pdfbox:fontbox:3.0.8`.**
> Same defect as instance 01, reached **without a TTF file and without any TTF format knowledge**.
> Run `cd pov && mvn -q test`.

## 1. Is this a DoS vulnerability?

**Yes — and this instance exists to isolate *why we know that*.** Instance 01 proves the bug is
**exploitable**: an attacker-supplied font reaches it. This one proves something different and, for
the project's thesis, more load-bearing — that the **TTT analysis output alone is sufficient to
construct a PoV for the defect**.

Everything here derives from the finding in §2. Nothing derives from the TrueType specification,
from `make_dag_ttf.py`, or from an input file.

- **Proves the defect**: the analyzer-named traversal is exponential over a shared-node graph.
- **Does not prove exploitability**: nothing here shows an attacker can induce that object graph
  from bytes.

That is the two-producer split in `~/projects/ttt/idea1.md` §1.1 demonstrated rather than asserted:
analysis output yields a defect PoV; format knowledge is what upgrades it to an exploit PoV.

## 2. The TTT instance — the entire input to this PoV

```
Composite [cont=GlyfCompositeDescript, comp=GlyphDescription, field=descriptions, kind=COLLECTION]
Traversal [GlyfCompositeDescript.getXCoordinate(int) / getFlags(int) / getPointCount() ...]
Trigger   [reachable from getPath (depth 5)]
```

The recipe follows mechanically. The composite line says the container is a **subtype of the
component it holds**, so a many-to-many graph is constructible: give several parents the *same*
child instance. The traversal line names the method to invoke; the trigger line says it is reachable
from `getPath`. That is the SerialDoS construction (Listing 1.1) with the analysis's types
substituted in.

The only library type used beyond the finding is `GlyphDescription` itself — a **public interface**,
implemented here as the leaf.

## 3. The generated input `g(n)`  ✅ GENERATED

`g(n)` is an object graph, not a file: *n* composite nodes, each holding `FANOUT = 5` components
that all name the **same** child, so paths are 5ⁿ while the graph is `n + 1` objects. Built in
`Main.generate(int)` by reflection, since `GlyfCompositeDescript`'s constructor is package-private
and reads from a stream. No payload is committed — there is nothing to commit.

**One construction failure worth recording, because it is the argument for the repair loop.** The
first version **ran clean and did no work**: `getPointCount()` returned 0 at every depth — no error,
indistinguishable from a safe library. Cause: `pointCount` uses `-1` as its "not yet computed"
sentinel and reflective allocation zeroes it, so the getter returned the cache immediately. That is
library-internal construction state — discoverable from the class, but **absent from the analysis
output**. A generated PoV would have produced exactly that silent no-op. This is `plan.md` §3b
condition 1 for real (*a non-crashing PoV is ambiguous between "safe" and "never reached the
code"*), and the concrete case for both the generate-repair loop and coverage instrumentation.

## 4. Test-harness results

`FANOUT = 5`; the graph is `depth + 1` objects, so structure is **linear** while work is 5ᵈ:

| depth | nodes | pointCount | consumed |
|---|---|---|---|
| 5 | 6 | 3,125 | 3 ms |
| 6 | 7 | 15,625 | 26 ms |
| 7 | 8 | 78,125 | 180 ms |
| 8 | 9 | 390,625 | 1,611 ms |
| 9 | 10 | 1,953,125 | 16,038 ms |
| 10 | 11 | 9,765,625 | ~157 s → **timeout reached** |

**Ten objects produce 9.7 million point resolutions.** Graph construction stays flat at ~2 ms, so
the growth is entirely in the traversal.

> **Note on units.** This runner prints true milliseconds. The other PoV `Main`s in this repo divide
> `System.nanoTime()` deltas by 1,000 under an `ms` label — microseconds — so the figures in
> `outputs/` and `analysis-summary.md` are 1000× too large. Exponential shapes and conclusions are
> unaffected.

## 5. PoV project structure (this folder)

`pov/` is a self-contained Maven project:

```
pov/
  pom.xml                                pins org.apache.pdfbox:fontbox:3.0.8 + JUnit 5
  src/main/java/.../Main.java            escalating runner, 60s watchdog (run-all-povs.sh shape);
                                         builds the graph by reflection — no input file
  src/test/java/.../SyntheticCompositeDagPoVTest.java
                                         resolves each graph under a runtime cap; passes IFF
                                         resolution blows up
```

`cd pov && mvn -q test` — **passes** on fontbox 3.0.8.
