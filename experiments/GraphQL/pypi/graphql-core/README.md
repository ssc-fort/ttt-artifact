# experiments/GraphQL/pypi/graphql-core — Python port (graphql-core)

Python port of the Java `experiments/GraphQL/mvn/*` PoVs onto the same-format Python library
`graphql-core`. Each instance ports the Java `generate`/`consume` into a self-contained `pov/main.py`
(no tests). Dependency: `graphql-core==3.2.11`.

```
requirements.txt
instances/
  01-nested-query/           amplifier
  02-nested-fragments/       discriminator
  03-directive-overload/     discriminator
  04-fragment-cycle/         amplifier
```

Run one: `python3 -m venv .venv && . .venv/bin/activate && pip install -r requirements.txt && \
python3 instances/01-nested-query/pov/main.py`
Or from the repo root: `./run-all-povs.sh graphql-core` (dispatched as Python; reports -> `outputs/pypi/`).

Verdicts in each `result-summary.md` are from real sandbox runs on the pinned version.
