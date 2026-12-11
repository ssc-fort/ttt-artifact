# TTT analysers and shared harnesses

Language-specific analysis implementations live together in this directory. Per-library
experiments stay in `experiments/<format>/<ecosystem>/<library>/`, and recorded PoV reports stay
in `outputs/<ecosystem>/`. Repository-level `run-all-ttt-*.sh` and `run-all-povs-*.sh` scripts
remain at the repository root.

| Directory | Implementation |
| --- | --- |
| [`mvn/`](mvn/README.md) | Java/Soot analyser, payload generators, shared Java harness and JUnit fixtures |
| [`npm/`](npm/) | JavaScript/Jelly analyser and shared Node PoV runner |
| [`pypi/`](pypi/README.md) | Python AST/PyCG analyser |
| [`go/`](go/README.md) | Go SSA/VTA analyser, shared escalation harness and generators |
| [`nuget/`](nuget/README.md) | .NET/Cecil analyser, fixtures and shared PoV harness |
| [`rust/`](rust/) | Rust compiler/MIR analysis driver |
| [`php/`](php/) | PHP topology, call-graph, traversal and trigger analysis components |

Examples from the repository root:

```bash
mvn -f ttt/mvn/pom.xml test
python3 ttt/pypi/ttt_pycg.py --help
go -C ttt/go test ./...
./ttt/nuget/calibrate.sh
```

Install the JavaScript analyser's dependencies with `npm --prefix ttt/npm install`.
The Rust driver uses `rustc_private` and needs the matching compiler development toolchain used by
the study. The PHP files are analysis components; the experiment scripts document their external
study-driver requirement.

The Go module identity remains `github.com/ssc-fort/go-ttt`, and existing command/package names
are preserved. Local Go PoV replacements resolve that module to `ttt/go`; NuGet projects reference
`ttt/nuget/Ttt.PovRunner`, and Node PoVs find `ttt/npm/pov-runner.js` by walking to the repository.
