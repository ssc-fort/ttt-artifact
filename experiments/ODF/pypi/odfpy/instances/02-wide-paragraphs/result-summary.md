# 02 — wide-paragraphs  (pypi PoV)

> **kind = manual** — hand-crafted for the pypi ODF cell.
> Python PoV on `odfpy` via the standard escalating harness + watchdog. Run `python3 pov/main.py` or `./run-all-povs-pypi.sh odfpy`.

## 1. What it does
Many sibling `<text:p>` paragraphs (wide, not nested) -> bounded.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** odfpy (`consume`).

## 3. Outcome
Container format: odfpy's SAX parser is iterative, so structural nesting is bounded (timeout, no crash). Verdict in `outputs/pypi/odfpy--02-wide-paragraphs.md` after running.
