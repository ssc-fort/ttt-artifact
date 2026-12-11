# `ttt/pypi/` — Python TTT analyzer

`ttt_pycg.py` runs the TTT (Topology / Traversal / Trigger) analysis on an installed Python package,
writing `results/ttt-analysis.txt` and `results/findings.json` for each `experiments/<format>/pypi/<pkg>`.
It is the Python counterpart of `ttt/npm/ttt_js.js` (JavaScript) and the Soot-based Java analyzer.

Invoked by each `experiments/<format>/pypi/<pkg>/run-ttt.sh` and batched by `run-all-ttt-pypi.sh`:

```
python ttt_pycg.py --package <installed-src-dir> --infer-topology \
       --entry-func <name> [--entry-func <name> ...] --emit-json results/findings.json
```

**Provenance note.** The original analyzer source was lost (it lived in an untracked `spikes/python/`
that was deleted). This file is a **reconstruction** that implements the same model and emits the same
report layout and `findings.json` schema (`composites` / `traversals` / `triggeredTraversals`). It is a
self-contained `ast`-based analyzer; when **PyCG** (`pip install pycg==0.0.7`) is importable on the
running interpreter it augments the call graph, otherwise it falls back to the AST call graph alone.
Because the pre-loss `findings.json` files were produced by the original tool, re-running this
reconstruction may yield slightly different counts — re-run TTT (and regenerate the TTT-informed PoVs)
to refresh them.
