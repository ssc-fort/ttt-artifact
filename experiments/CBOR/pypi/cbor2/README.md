# experiments/CBOR/pypi/cbor2 — Python port (cbor2)

Python port of the Java `experiments/CBOR/mvn/*` PoVs onto the same-format Python library
`cbor2`. Each instance ports the Java `generate`/`consume` into a self-contained `pov/main.py`
(no tests). Dependency: `cbor2==6.1.3`.

> cbor2 is **hardened**: it enforces a max container nesting depth (400) and reads strings incrementally, so none of the ported Java amplifiers reproduce here — a clean contrast to the Java jackson-dataformat-cbor 2.11.0 (CVE-2020-28491).

```
requirements.txt
instances/
  01-nested-array/           discriminator
  02-nested-map/             discriminator
  03-big-length-string/      discriminator
  04-flat-array/             discriminator
```

Run one: `python3 -m venv .venv && . .venv/bin/activate && pip install -r requirements.txt && \
python3 instances/01-nested-array/pov/main.py`
Or from the repo root: `./run-all-povs.sh cbor2` (dispatched as Python; reports -> `outputs/pypi/`).

Verdicts in each `result-summary.md` are from real sandbox runs on the pinned version.
