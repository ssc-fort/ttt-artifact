# experiments/Markdown/pypi/markdown-it-py — Python port (markdown-it-py)

Python port of the Java `experiments/Markdown/mvn/commonmark/*` PoVs onto the same-format Python library `markdown-it-py`. Each instance ports the Java `generate`/`consume` into a self-contained `pov/main.py` (no tests). Dependency in `requirements.txt`.

Run one: `python3 -m venv .venv && . .venv/bin/activate && pip install -r requirements.txt && python3 instances/01-*/pov/main.py`  •  or from repo root: `./run-all-povs.sh markdown-it-py`.

Verdicts in each `result-summary.md` are from real sandbox runs on the pinned version.
