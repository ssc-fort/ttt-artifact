# experiments/HOCON/pypi/pyhocon — Python port (pyhocon)

Python port of the Java `experiments/HOCON/mvn/*` PoVs onto the same-format Python library
`pyhocon`. Each instance ports the Java `generate`/`consume` into a self-contained `pov/main.py`
(no tests). Dependency: `pyhocon==0.3.63`.

```
requirements.txt
instances/
  01-nested-object/          amplifier
  02-nested-array/           amplifier
  03-substitution-bomb/      discriminator
  04-substitution-cycle/     discriminator
```

Run one: `python3 -m venv .venv && . .venv/bin/activate && pip install -r requirements.txt && \
python3 instances/01-nested-object/pov/main.py`
Or from the repo root: `./run-all-povs.sh pyhocon` (dispatched as Python; reports -> `outputs/pypi/`).

Verdicts in each `result-summary.md` are from real sandbox runs on the pinned version.
