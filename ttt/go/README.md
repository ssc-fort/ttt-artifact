# go-ttt — the three-T's DoS analysis for Go

A Go port of the TTT analysis in this repository (see the top-level [`README.md`](../../README.md)),
which re-implements:

> Shawn Rasheed, Jens Dietrich, Amjed Tahir.
> **Caught in the Web: DoS Vulnerabilities in Parsers for Structured Data.**
> ESORICS 2021, LNCS 12972, pp. 67–85.

Milestone 1: Topology, Traversal and Trigger, plus two predicates that the Java
version does not need and Go does.

## Build and calibrate

Run these commands inside `ttt/go/` (or use `go -C ttt/go` from the repository root).

```bash
go build ./...
go test ./...                                          # known-answer calibration
go run . -pkgs github.com/ssc-fort/go-ttt/fixtures -all
```

Calibration ([`ttt_test.go`](ttt_test.go), [`fixtures/`](fixtures/)) covers two positive
controls and a negative control with the identical recursive shape.

## Analysing a library

The analyser itself has no dependency on its targets. Add a target as a blank import
in [`targets/targets.go`](targets/targets.go), `go mod tidy` there, then:

```bash
go run . -dir targets -pkgs golang.org/x/image/font/sfnt
go run . -dir targets -pkgs golang.org/x/image/font/sfnt -recursive -all -json
```

Flags: `-all` (include FRESH-ONLY and NO-WRITES composites), `-fanout=false` (include
pointer edges that can only build a chain), `-recursive` (list every recursive
in-scope function, composite or not), `-entry` / `-scope` regexps, `-json`.

### The shared CLI

The analyser also takes the CLI the Java, PyCG and JS analysers take, so an experiment's
`run-ttt.sh` reads the same in every ecosystem:

```bash
go-ttt --package <dir> --entry-func Parse --entry-func Decode \
       --emit-json results/findings.json | tee results/ttt-analysis.txt
```

`--package <dir>` implies `-dir <dir> -pkgs ./...` and names `<dir>` as the report's target;
repeated `--entry-func` names compile to an anchored `-entry` regexp (give one or the other,
not both); `--emit-json` writes the findings to a file while the human-readable report still
goes to stdout. `--max-files` is accepted and ignored with a note on stderr — this analysis
works on whole packages, so there is no per-file budget to cap.

`findings.json` carries the shared keys, with the same names and meanings as the other three:

```
target  analysisMillis
composites          [{container, component, intermediate, field, kind}]
traversals          [{method, componentType, flowConfirmed}]
triggeredTraversals [{method, entryPoint, callPathLength}]
```

`kind` is reported in the Java analyser's vocabulary (`FIELD` / `ARRAY` / `COLLECTION` /
`INDIRECT`) so a composite means the same shape across ecosystems. Everything Go-specific is
additive, in keys the other consumers ignore: `topology` (`SELF` / `IFACE` / `INDIRECT`),
`edge`, `aliasing`, `evidence` and `pos` on a composite; `bufferTraversals` and `entryPoints`
at the top level. A triggered *buffer* traversal is listed in `triggeredTraversals` as well,
tagged `"kind": "buffer"` — on a target like `sfnt` it is the only trigger there is, and
leaving it out of the shared key would make the target look clean to everything downstream.

## Design decisions

**Source-based whole-program SSA.** [`main.go`](main.go) loads with `packages.Load` at
`NeedSyntax | NeedTypesInfo | NeedDeps`, and [`callgraph.go`](ttt/callgraph.go) builds
`ssautil.Packages(pkgs, ssa.InstantiateGenerics)`. Export data carries no function
bodies, so nothing below the top package would be analysable without source mode.
`InstantiateGenerics` matters because an uninstantiated generic body hides the
recursive shape the analysis is looking for.

**VTA over CHA for the call graph.** `vta.CallGraph(funcs, cha.CallGraph(prog))` — the
same construction govulncheck uses. CHA alone over-approximates interface dispatch
badly enough to make Trigger reachability meaningless in a language where parsers are
built on interfaces.

**No points-to analysis.** `x/tools/go/pointer` is legacy and unmaintained, so VTA is
the practical ceiling. This is the one place the Java side is ahead: Soot's Spark is
turnkey and there is no Go equivalent to port.

**`go/types` for the type graph, unmodified.** Element types live in the type system,
so component extraction is exact and there is no erasure to undo — Soot needs
`SignatureTag` parsing for the same information.

**The analyser does not depend on its targets.** Targets are blank imports in a
separate module under [`targets/`](targets/), so analysing a library never puts it on
the analyser's own dependency graph.

### Topology means something weaker in Go

Definition 4 leans on inheritance: a container that is a subtype of its component.
Go has none, so the shape splits three ways — `SELF` (`type Node struct { Kids
[]*Node }`), `IFACE` (a struct in a slice of an interface it implements), and
`INDIRECT` (one hop through a holder type, the `NodeTuple` shape). `SELF` is
near-universal in Go parsers, so **Topology alone is not a usable signal here.**

Two predicates recover the precision:

**1. Aliasing** ([`ttt/alias.go`](ttt/alias.go)). A parser that allocates a fresh node
per input token can only build a tree, whose size is linear in the input — deep
recursion, but no exponential blow-up. The many-to-many graph needs *sharing*, and
sharing needs a child pointer written from something that is not a fresh allocation:
a table lookup (YAML anchors, PDF indirect objects, JSON `$ref`, font glyph indices),
a parameter, or a global. Every write to a composite's child edge is classified
`FRESH` / `ALIASED` / `UNKNOWN` / `NO-WRITES`, which requires unpacking SSA's variadic
`append` lowering and an interprocedural "does this callee only ever return fresh
allocations" summary — without the latter, a recursive tree builder is
indistinguishable from a lookup.

**2. Buffer traversal** ([`ttt/buffer.go`](ttt/buffer.go)). Go parsers written for
speed often never build the object graph at all: they keep the input as a `[]byte`
and follow references by re-reading it at an offset named in the data. The DAG is
then in the *file format*, not the heap, and the type-graph Topology check is blind
to it. Detected as a taint from a `[]byte` parameter to an argument of the recursive
call — interprocedural, and field-sensitive-but-object-insensitive, because parsers
stage decoded indices through shared scratch buffers.

## Port map

Descriptive correspondence with the Java implementation; the reasoning behind each
choice is above.

| TTT component | Java (Soot) | Go |
|---|---|---|
| Type graph | `Scene` + `FastHierarchy`, `SignatureTag` parsed to undo erasure | `go/types` |
| Subtype (`Esubtype`) | `canStoreType` | `types.Implements`; embedding is subsumed via method promotion |
| Call graph | CHA | VTA over CHA (`callgraph/vta`) |
| Recursion | Tarjan SCC | same, unchanged |
| Heap flow | Jimple taint | SSA taint (`FieldAddr`/`IndexAddr`/`Lookup`/`UnOp`) |
| Points-to refinement | Spark, turnkey | no equivalent |

## What it recovers on a real target

On `golang.org/x/image/font/sfnt` the analysis reports **no composite**, and recovers
the vulnerable components as a buffer traversal instead:

```
BUFFER TRAVERSAL — recursion driven by the input, not the heap
  sfnt.loadCompoundGlyf  input-derived index  triggered  truetype.go:304
  sfnt.loadGlyf          input buffer         triggered  truetype.go:120
    resolves via (*Font).viewGlyphData (slice index) at sfnt.go:1407
    resolves via (*Font).viewGlyphData (slice index) at sfnt.go:1408
    resolves via findXYIndexes (slice index) at truetype.go:184     <- false positive
    resolves via findXYIndexes (slice index) at truetype.go:190     <- false positive

TRIGGER PATHS (-paths)
  (*Font).LoadGlyph -> loadGlyf -> loadCompoundGlyf
```

Against the three T's, with the code the analysis names for each:

| | recovered | component |
|---|---|---|
| Topology | **partially** | no type; the sharing mechanism is named as the loca-table lookup at `sfnt.go:1407-1408`, but only as a resolution site, not as a first-class composite |
| Traversal | yes | `loadGlyf` / `loadCompoundGlyf`, with the recursive descent at `truetype.go:304` |
| Trigger | yes | `(*Font).LoadGlyph`, confirmed by an explicit call path, and the same API the PoV harness calls |

The two `findXYIndexes` hits are false positives: those index point data within one
glyph, not a child reference. `resolutionSites` reports any input-derived index into
any table, and does not check that the indexed table is the one the recursion reads
from — so the sites are a lead to confirm by hand, not a verdict.

## Findings

The PoVs live in `experiments/`, like every other ecosystem's — this directory holds only the
analyser.

| PoV | target | provenance | status |
|---|---|---|---|
| [`TTF/go/sfnt`](../../experiments/TTF/go/sfnt/) | `golang.org/x/image/font/sfnt` | `ttt` | measured, not reported |
| [`TTF/go/textlayout`](../../experiments/TTF/go/textlayout/) | `benoitkugler/textlayout` | `ported` | measured, not reported |
| [`TTF/go/typesetting`](../../experiments/TTF/go/typesetting/) | `go-text/typesetting` | `ported` | measured, not reported |

Each follows the repo's shared layout, so a Go instance carries the same four artifacts as a Maven,
PyPI or npm one:

```
experiments/TTF/go/<library>/
  README.md                          the write-up
  results/{ttt-analysis.txt,findings.json}
  instances/01-composite-glyph-dag/
    input/                           the payload files
    pov/                             the PoV program — its own Go module, requiring this one
    provenance.json                  kind (ttt | ported | manual) + what the instance traces back to
    result-summary.md                the verdict and the three T's for this instance
    measurements.csv                 raw numbers, and what `go-ttt -classify` reads
```

The PoV modules reach `ttfgen` and `escalate` through a `replace` directive back to this directory,
so analysing or exercising a library never puts it on the analyser's dependency graph.

Each PoV has two modes. By default it measures the pre-built payloads in `input/` and prints a
table. With **`-escalate`** it generates g(n) in process and prints the same escalating trace the
Java, Python and JavaScript PoVs print — `input at level N is B bytes, generated in Xms and
consumed in Yms` — which is what `run-all-povs-*.sh` classifies and what
`build-analysis-summary.py` regresses to decide whether a timeout is a combinatorial time
explosion. Two dependency-free packages make that possible:

| package | role | Java counterpart |
|---|---|---|
| [`ttfgen/`](ttfgen/) | builds the composite-glyph DAG payload in process, so `generate(n)` needs no Python or fontTools | `gen/Generators.java` |
| [`escalate/`](escalate/) | the escalation loop, the watchdog and the exact trace protocol | `harness/BoundedRunner.java` |

Run against the unmodified `build-analysis-summary.py`, the sfnt PoV's trace classifies as
`time-blowout (combinatorial time explosion, ~5.9x/level); consumer rejected inputs from level 8
(unsupported-compound-glyph)` — the exponential curve up to sfnt's depth guard, and then the guard.

The repository-level [`run-all-ttt-go.sh`](../../run-all-ttt-go.sh) and
[`run-all-povs-go.sh`](../../run-all-povs-go.sh) run these experiments and write PoV reports into
`outputs/go/`. The shared [`build-analysis-summary.py`](../../build-analysis-summary.py) consumes
those reports using the same trace protocol.

## Next

- Aliasing currently reports `UNKNOWN` for dynamic calls; interface dispatch is
  common in Go parsers, so resolving those through the VTA call graph would firm up
  the verdicts.
- Buffer traversal has no analogue of the aliasing filter yet — every
  index-driven recursion is reported, with no attempt to tell a bounded one from an
  unbounded one. Extracting the guard constants (as `maxCompoundStackSize` had to be
  read by hand here) is the obvious follow-on.
- Run the ranked target list across ecosystems; formats already covered in
  [`experiments/`](../../experiments/) for Maven and PyPI would give a three-ecosystem
  comparison of the same format-level flaw.
