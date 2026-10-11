# experiments/json-ld/pypi/pyld — Python port (PyLD)

Python port of the Java `experiments/json-ld/mvn/*` PoVs onto the same-format Python library
`PyLD`. Each instance ports the Java `generate`/`consume` into a self-contained `pov/main.py`
(no tests). Dependency: `PyLD==3.1.0`.

```
requirements.txt
instances/
  01-nested-node-expansion/  amplifier
  02-nested-scoped-contexts/ amplifier
  03-term-definition-chain/  discriminator
  04-framing-cycle/          discriminator
```

Run one: `python3 -m venv .venv && . .venv/bin/activate && pip install -r requirements.txt && \
python3 instances/01-nested-node-expansion/pov/main.py`
Or from the repo root: `./run-all-povs.sh pyld` (dispatched as Python; reports -> `outputs/pypi/`).

Verdicts in each `result-summary.md` are from real sandbox runs on the pinned version.
