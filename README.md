# TTT artifact

Code and data for the Topology–Traversal–Trigger (TTT) analysis of denial-of-service behavior in parsers.

- `experiments/`: per-format and per-library experiments, PoVs, inputs, pinned dependencies and analysis results.
- `ttt/`: language-specific analyses and shared harnesses for Java/Maven, JavaScript/npm, Python, Go, .NET/NuGet, Rust and PHP.
- `outputs/`: recorded PoV execution reports and traces.
- `classification.md`: outcome classification guidelines.
- `reviewed.csv`: recorded classifications and review metadata.
- `review_app.py`: desktop application for inspecting reports and reviewing classifications.
- `build-analysis-summary.py`: shared report classifier required by the review application.
- `run-*.sh`: batch scripts for the available analyses and PoV runners; run them from this directory.

To inspect the recorded reports:

```bash
python3 review_app.py --selftest
python3 review_app.py
```

The review GUI requires Python 3 with Tkinter. Re-running experiments requires the corresponding language toolchains and dependencies; see the experiment scripts and `ttt/README.md`. Generated build caches, dependency installations and local virtual environments are excluded from this artifact.

Disclosure information is withheld during the double-blind review phase.
