# 01 — nested-groups-compile  (pypi PoV)

> **kind = manual** — hand-crafted for the net-new Regex format.
> Python PoV on the builtin `re` engine via the standard escalating harness + watchdog. Run `python3 pov/main.py` or `./run-all-povs-pypi.sh Regex/pypi`.

## 1. What it does
Deeply nested regex groups `(((...)))` recurse in `re.compile`'s recursive-descent pattern parser -> RecursionError (stack-overflow analog).

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** re.compile (`consume`).

## 3. Outcome
Expected stackoverflow (RecursionError at nesting depth ~500). Verdict in `outputs/pypi/re--01-nested-groups-compile.md` after running.
