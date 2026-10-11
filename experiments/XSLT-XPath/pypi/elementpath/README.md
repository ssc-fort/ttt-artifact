# experiments/XSLT-XPath/pypi/elementpath — Python port (elementpath)

Python port of the Java `experiments/XSLT-XPath/mvn/saxon-he/*` PoVs onto the same-format Python library `elementpath`. Each instance ports the Java `generate`/`consume` into a self-contained `pov/main.py` (no tests). Dependency in `requirements.txt`.

Run one: `python3 -m venv .venv && . .venv/bin/activate && pip install -r requirements.txt && python3 instances/01-*/pov/main.py`  •  or from repo root: `./run-all-povs.sh elementpath`.

Verdicts in each `result-summary.md` are from real sandbox runs on the pinned version.
