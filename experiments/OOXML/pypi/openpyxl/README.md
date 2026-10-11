# openpyxl (pypi) — OOXML

openpyxl — the de-facto Python library for OOXML spreadsheets (.xlsx). TTT target: the streaming
worksheet reader (load_workbook -> WorksheetReader) over the zipped XML parts.

> **Container-format note:** like odfpy, openpyxl parses XML via iterative `iterparse`, so structural
> nesting is bounded (no recursion overflow). The real OOXML DoS surface is *zip-bomb* (decompression
> amplification) and *shared-strings / entity expansion* — a different topology from the recursive-descent
> parsers elsewhere in this corpus. **PoVs deferred** to a dedicated zip-bomb/entity harness (see
> `coverage-gaps.md`); this dir ships the `run-ttt.sh` analysis wiring.
