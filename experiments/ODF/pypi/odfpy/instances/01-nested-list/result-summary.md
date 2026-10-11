# 01 — nested-list  (pypi PoV)

> **kind = manual** — hand-crafted for the pypi ODF cell.
> Python PoV on `odfpy` via the standard escalating harness + watchdog. Run `python3 pov/main.py` or `./run-all-povs-pypi.sh odfpy`.

## 1. What it does
Deeply nested `<text:list>` elements in content.xml probe recursion in odfpy's SAX parser (found bounded/iterative).

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** odfpy (`consume`).

## 3. Outcome
Container format: odfpy's SAX parser is iterative, so structural nesting is bounded (timeout, no crash). Verdict in `outputs/pypi/odfpy--01-nested-list.md` after running.
