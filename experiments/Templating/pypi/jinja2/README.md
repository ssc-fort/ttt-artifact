# experiments/Templating/pypi/jinja2 — Python port (jinja2)

Python port of the Java `experiments/Templating/mvn/freemarker/*` PoVs onto the same-format Python library `jinja2`. Each instance ports the Java `generate`/`consume` into a self-contained `pov/main.py` (no tests). Dependency in `requirements.txt`.

Run one: `python3 -m venv .venv && . .venv/bin/activate && pip install -r requirements.txt && python3 instances/01-*/pov/main.py`  •  or from repo root: `./run-all-povs.sh jinja2`.

Verdicts in each `result-summary.md` are from real sandbox runs on the pinned version.
