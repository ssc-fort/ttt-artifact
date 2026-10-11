# experiments/MessagePack/pypi/msgpack — new-format Python experiment (msgpack)

A format with **no Java counterpart** in this repo. The PyCG-based TTT analysis is run on the installed `msgpack` source via `run-ttt.sh` (annotation-free `--infer-topology` mode), producing `results/ttt-analysis.txt`; instances traceable to a finding are stamped `ttt`, the rest `manual`.

Run analysis: `./run-ttt.sh`  •  Run a PoV: `python3 instances/01-*/pov/main.py`  •  All PoVs: `./run-all-povs.sh msgpack` (from repo root).

Verdicts in each `result-summary.md` are from real sandbox runs on the pinned version.
