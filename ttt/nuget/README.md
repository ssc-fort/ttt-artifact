# nuget — the three-T's DoS analysis for .NET

The .NET port of the TTT analysis in this repository (see the top-level [`README.md`](../../README.md)),
which re-implements:

> Shawn Rasheed, Jens Dietrich, Amjed Tahir.
> **Caught in the Web: DoS Vulnerabilities in Parsers for Structured Data.**
> ESORICS 2021, LNCS 12972, pp. 67–85.

Topology, Traversal and Trigger over the IL of the assemblies NuGet restores — the ecosystem's
fifth analyser, after Soot (mvn), PyCG (pypi), Jelly (npm) and SSA/VTA (go).

```
ttt/nuget/
  Ttt.Analysis/      the analyser (Mono.Cecil)
  Ttt.PovRunner/     the shared PoV harness: escalation loop, watchdog, trace protocol
  Ttt.Fixtures/      known-answer calibration targets
  calibrate.sh       publishes the fixtures, runs the analyser, asserts the known answers
```

All projects target `net10.0` (the SDK this was developed and run against is 10.0.402).

## Running all NuGet analyses

The output layout follows Java/Maven's split between static analysis and PoV execution:

| Purpose | Java/Maven runner and output | NuGet runner and output |
|---|---|---|
| Static TTT analysis | `run-all-ttt-mvn.sh` → each package's `results/ttt-analysis.txt` and `results/findings.json` | `run-all-ttt-nuget.sh` → each package's `results/ttt-analysis.txt` and `results/findings.json` |
| PoV execution reports | `run-all-povs-mvn.sh` → `outputs/mvn/<library>--<instance>.md` | `run-all-povs-nuget.sh` → `outputs/nuget/<library>--<instance>.md` |

To generate the Markdown reports, run:

```bash
./run-all-povs-nuget.sh
./run-all-povs-nuget.sh YamlDotNet           # optional path substring filter
./run-all-povs-nuget.sh YamlDotNet --force   # replace existing cached reports
```

Each Markdown report records the PoV path, timestamp, result, runner and a bounded trace, matching
the Maven report format. For example, the nested YAML sequence report is written to
`outputs/nuget/YamlDotNet--01-nested-flow-sequence.md`. Build failures also produce a report with
`build-fail` as the result and the build diagnostics in its trace.

The PoV driver prints its current phase: building, running, then writing the Markdown report.
Restore/build output is visible and has a 60-second external deadline, configurable with
`TTT_BUILD_TIMEOUT_SECONDS`. PoV execution uses the harness's `TTT_TIMEOUT` watchdog (default
60 seconds), plus an external deadline five seconds later to allow the harness to finish its
timeout report. If the harness stalls, the external watchdog kills its process group and records
`timeout` in Markdown; a build timeout records `build-fail` with the diagnostics. Child exit codes
are preserved through trace capture so a stack overflow remains identifiable when its banner is
lost from the bounded trace.

Prerequisites: Bash, Python 3, an active .NET SDK version 10 or newer, and the .NET 10
`Microsoft.NETCore.App` runtime. Check with `dotnet --version` and `dotnet --list-runtimes`.
An SDK 10 installation includes the required runtime. Restore also needs access to the configured
NuGet feeds (normally `https://api.nuget.org/v3/index.json`) unless all pinned packages, including
the analyser's `Mono.Cecil` dependency, are already cached. No separate `nuget` executable or
GNU `timeout` installation is needed.

The package scripts generate projects with `printf`: Homebrew Bash 5.3.8 on macOS can stall
writing larger heredocs before `dotnet` even starts. This avoids that observed stall without
requiring a different shell.

```bash
./run-all-ttt-nuget.sh                  # all packages, 60 seconds per package
./run-all-ttt-nuget.sh YamlDotNet       # optional path substring filter
TTT_TIMEOUT_SECONDS=120 ./run-all-ttt-nuget.sh YamlDotNet
```

The driver checks SDK/runtime availability before running experiments. The deadline covers each
package's restore, publish, analyser build and analysis together; on timeout it stops the process
group, including child processes (with up to one second for termination before a forced kill),
reports `TIMEOUT`, and continues with the remaining packages. SDK/runtime queries are also bounded.
Restore/build diagnostics and phase labels are visible, with a progress reminder every ten seconds.
The final exit status is nonzero if any package fails or times out. An analyser exit status of 1
is accepted only with a fresh, readable `findings.json`; results from an earlier run do not count.
If `dotnet` is absent, the driver retains the ecosystem scripts' convention of skipping with exit 0.

If restore stops at `Determining projects to restore...` even though the NuGet feed is reachable,
the vulnerability-audit lookup can be another source of delay. For a research run you can disable
that lookup for the invocation (this disables NuGet's dependency vulnerability audit):

```bash
NuGetAudit=false ./run-all-ttt-nuget.sh System.Formats.Asn1
```

Audit remains enabled by default. This workaround allowed the ASN.1 experiment to complete in
testing after its normal restore exceeded the deadline.

The Regex and XSLT/XPath experiments read assemblies from the installed .NET 10 runtime, located
using `dotnet --list-runtimes` so symlinked installations work as well. The SixLabors.Fonts analysis
reads the restored package DLL directly; building/running its PoV has a separate license requirement
described in that experiment.

Run the orchestration regression checks with:

```bash
python3 -m unittest discover -s ttt/nuget -p 'test_*.py' -v
```

## Build and calibrate

```bash
dotnet build ttt/nuget/Ttt.Analysis/Ttt.Analysis.csproj
./ttt/nuget/calibrate.sh                   # known-answer calibration
```

Calibration ([`calibrate.sh`](calibrate.sh), [`Ttt.Fixtures/`](Ttt.Fixtures/)) covers two positive
controls — a direct composite (`TreeNode` holding a `List<TreeNode>`) and a one-hop indirect one
(the `NodeTuple` shape) — and a negative control with the identical recursive shape over a
non-composite.

## Analysing a library

The analyser has no dependency on its targets. An experiment's `run-ttt.sh` generates a one-line
project that pins the library as a `PackageReference`, publishes it, and points the analyser at the
publish directory:

```bash
dotnet run --project ttt/nuget/Ttt.Analysis -c Release -- \
    --package experiments/YAML/nuget/YamlDotNet/target/publish --assembly YamlDotNet \
    --entry-func Deserialize --entry-func Load \
    --emit-json results/findings.json | tee results/ttt-analysis.txt
```

### The shared CLI

The analyser takes the CLI the Java, PyCG, Jelly and Go analysers take, so an experiment's
`run-ttt.sh` reads the same in every ecosystem: `--package <dir>`, repeated `--entry-func`,
`--emit-json <file>`, and `--max-files` accepted-and-ignored with a note on stderr (this analysis
works on whole assemblies, so there is no per-file budget to cap). Exit code 1 means "triggered
traversals found" — a result, not a failure.

Two options are .NET-specific: `--assembly <name>` picks which assemblies in the publish directory
are the library (default: every non-framework one), and `--target <label>` names the target in the
report (the experiments pass `Package@Version`).

`findings.json` carries the shared keys, with the same names and meanings as the other four:

```
target  analysisMillis
composites          [{container, component, intermediate, field, kind}]
traversals          [{method, componentType, flowConfirmed}]
triggeredTraversals [{method, entryPoint, callPathLength}]
```

`kind` is reported in the Java analyser's vocabulary (`FIELD` / `ARRAY` / `COLLECTION` /
`INDIRECT`) so a composite means the same shape across ecosystems. Everything .NET-specific is
additive, in keys the other consumers ignore: `backend`, `assemblies`, `callGraph` and
`compositeParamMethods`.

## Design decisions

**IL, not source.** A NuGet package ships assemblies, so the analysis reads IL with Mono.Cecil and
no target is ever built from source. This is the Maven side's position (Soot over `.class` files),
not the npm/pypi/go one, and it is what makes a target a two-line `PackageReference` rather than a
clone-and-build.

**Reified generics, so no erasure to undo.** A field's element types are in its own
`GenericInstanceType` signature, so component extraction is exact —
[`Types.cs`](Ttt.Analysis/Types.cs) needs no analogue of the Java side's `SignatureTag` parsing.
This is the one place .NET is structurally ahead of the JVM port.

**CHA for the call graph.** [`CallGraphModel.cs`](Ttt.Analysis/CallGraphModel.cs) adds an edge for
every `call`/`callvirt`/`newobj` operand, plus `ldftn`/`ldvirtftn` (the cheapest sound-enough
approximation of a delegate or event invocation), and resolves a virtual or interface callee to
every override among the relevant types. That matches the Java driver's default. There is no
turnkey points-to analysis for .NET comparable to Soot's Spark, so — as in Go — CHA is the
practical ceiling, and the same over-approximation caveat applies to Trigger reachability.

**Stack-machine taint.** IL has no three-address form, so the heap-descent check in
[`TraversalDetector.cs`](Ttt.Analysis/TraversalDetector.cs) carries taint on a simulated operand
stack as well as in locals and arguments: a `ldfld`/`ldelem`/accessor-call off a tainted base stays
tainted, and the pass reaches a fixpoint over locals so a loop's back edge is seen. The simulated
stack is cleared at every branch target and after every branch, return or throw — the standard
conservative approximation that avoids a full CFG with stack merging. Taint that must survive a
block boundary has to pass through a local, which is what the C# compiler emits anyway (a `foreach`
stages the enumerator and the current element in locals).

**System.Collections is kept, the rest of the BCL is not.** [`Ns.cs`](Ttt.Analysis/Ns.cs) is the
`Pkg.java` filter transposed: collection nesting is a legitimate composite topology, everything
else under `System.*`/`Microsoft.*` is plumbing, and call-path search never routes through
reflection or expression trees.

## Port map

Descriptive correspondence with the Java implementation; the reasoning behind each choice is above.

| TTT component | Java (Soot) | .NET (Cecil) |
|---|---|---|
| Type graph | `Scene` + `FastHierarchy`, `SignatureTag` parsed to undo erasure | `TypeDefinition` base chain + interfaces; generics reified |
| Subtype (`Esubtype`) | `canStoreType` | `Types.IsSubtype` (transitive base + interface closure) |
| Call graph | CHA | CHA over IL call/callvirt/newobj/ldftn |
| Recursion | Tarjan SCC | same, unchanged |
| Heap flow | Jimple taint over locals | IL taint over a simulated operand stack + locals |
| Points-to refinement | Spark, turnkey | no equivalent |

## The PoV harness

[`Ttt.PovRunner`](Ttt.PovRunner/) is the .NET analogue of `ttt/npm/pov-runner.js`, `ttt/go/escalate` and
the Java `harness/BoundedRunner`: it emits the same escalating trace, so
`run-all-povs-nuget.sh` and the unmodified `build-analysis-summary.py` classify a .NET run like any
other.

```
input at level N started
input at level N is B bytes, generated in Xms and consumed in Yms
```

The loop runs on a thread with a pinned 1 MB stack (so the recursion limit is reproducible) and the
main thread is the watchdog, because a synchronous `consume()` cannot be interrupted on the thread
it runs on — the same split as the Node harness and its worker. Failure modes map across:

| failure | Node | .NET |
|---|---|---|
| stack exhaustion | `RangeError: Maximum call stack size exceeded` | `Stack overflow.` — uncatchable by design; the runtime aborts the process |
| heap exhaustion | `JavaScript heap out of memory` | `OutOfMemoryException`, rethrown rather than escalated |
| deadline | `timeout reached` | `timeout reached` |

The heap is pinned from outside, by `DOTNET_GCHeapHardLimit` (set by `run-all-povs-nuget.sh` from
`TTT_DOTNET_HEAP_MB`, default 8192), the counterpart of node's `--max-old-space-size`, so an
out-of-memory verdict fires at a fixed threshold regardless of physical RAM.

## Findings

The PoVs live in `experiments/`, like every other ecosystem's — this directory holds only the
analyser and the harness.

| experiment | target | topology / traversals / triggered | instance | verdict |
|---|---|---|---|---|
| [`YAML/nuget/YamlDotNet`](../../experiments/YAML/nuget/YamlDotNet/) | `YamlDotNet@18.1.0` | 19 / 113 / 70 | `01-nested-flow-sequence` (`ttt`) | guarded — `MaximumRecursionLevelReachedException` from level 131 |
| | | | `03-alias-bomb` (`ported`) | **does not reproduce** — aliases are shared, not copied; 198 KB in 16–20 ms at level 6756 |
| [`Markdown/nuget/Markdig`](../../experiments/Markdown/nuget/Markdig/) | `Markdig@1.4.1` | 17 / 25 / 18 | `01-nested-blockquote` (`ttt`) | guarded — depth-limit `ArgumentException` from level 128 |
| [`TOML/nuget/Tomlyn`](../../experiments/TOML/nuget/Tomlyn/) | `Tomlyn@2.10.1` | 53 / 56 / 53 | `01-nested-array` (`ported`) | guarded — `TomlException`, `MaxDepth` 64 (configurable) |

All four PoVs classify as `timeout` in `analysis-summary.md`: the escalation keeps going past the
guard until the watchdog. The `consumer rejected generated inputs; first at level N: <Type>` line
the harness prints at the deadline is what distinguishes a guarded run from a stalled one, and the
alias-bomb's *absence* of that line — with clean per-level consumption times — is what marks a PoV
that does not reproduce at all.

Two of the three instances the analysis covers are stamped `ttt`: Markdig's
`RendererBase.WriteChildren(ContainerBlock)` is reported triggered and flow-confirmed, and
YamlDotNet's `NodeValueDeserializer.DeserializeValue` is reported triggered (flow unconfirmed — the
descent is through `IParser`, not a field of the composite) and is the frame the PoV's own
stacktrace recurses through. Tomlyn stays `ported`: the analysis reports the syntax-tree composite
(`ArraySyntax.Accept`, `SyntaxNode.WriteToInternal`, confirmed) while the PoV takes the streaming
`TomlSerializer` converter path, which the CHA call graph does not join — a precision gap worth
chasing, not a different payload.

Each follows the repo's shared layout, so a NuGet instance carries the same four artifacts as a
Maven, PyPI, npm or Go one:

```
experiments/<format>/nuget/<library>/
  README.md                          the write-up
  run-ttt.sh                         generates target/, publishes it, runs the analyser
  results/{ttt-analysis.txt,findings.json}
  instances/01-<name>/
    input/                           the payload files
    pov/                             the PoV program — its own project, referencing the library
                                     and Ttt.PovRunner
    provenance.json                  kind (ttt | ported | manual) + what the instance traces back to
    result-summary.md                the verdict and the three T's for this instance
```

The payload families come from the npm, Maven, PyPI and Go instances of those names, retargeted at
the .NET API; an instance is stamped `ttt` where this library's own `results/ttt-analysis.txt`
names the traversal the PoV exercises, and `ported` otherwise.

## Next

- Every target in the pilot is depth-guarded, so the interesting follow-on is the *wide* payload
  families (`04-flat-sequence`, `06-wide-mapping`, `03-wide-table`) that the other ecosystems carry
  and this one does not yet, plus a Tomlyn run with `TomlSerializerOptions.MaxDepth` raised — the
  guard is configurable, so the traversal is only one option away.
- Widen the corpus: the formats already covered for the other four ecosystems that have a canonical
  NuGet counterpart — `System.Text.Json` / `Newtonsoft.Json` (JSON Schema via `NJsonSchema`),
  `MessagePack`, `protobuf-net`, `PdfPig`, `SvgNet`, `ClosedXML` (OOXML), `Dahomey.Cbor`.
- Delegate and `async` state machines are followed only through `ldftn`/`ldvirtftn`; an iterator or
  `async` method's recursion is split across a compiler-generated `MoveNext`, which the CHA graph
  joins only if the state machine type is in scope. Confirming that on a real target is the first
  precision follow-on.
