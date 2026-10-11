# exceljs (npm) — OOXML

exceljs — an OOXML (.xlsx) workbook reader/writer for Node. TTT target: its SAX-based worksheet parser.

> **Container-format note:** exceljs parses XML via a SAX stream (async, iterative), so structural nesting
> is bounded. The real OOXML DoS surface is *zip-bomb* / *shared-strings amplification*. The deep zip/shared-strings
> vectors remain **deferred** to a dedicated container-format harness (see `coverage-gaps.md`). The Jelly
> backend does flag the CSV.read / StringChunk.toBuffer traversals, so `01-wide-csv-rows` probes those.
