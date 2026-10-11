# odfpy (pypi) — ODF

odfpy — a Python library for OpenDocument (ODF). TTT target: the SAX-driven content.xml parser (odf.opendocument.load) that builds the element tree.

> **Container-format finding:** odfpy's parser is SAX/iterative, so deeply nested valid elements stay **bounded** (verified to depth 5000 — no RecursionError). The real ODF DoS surface is *zip-bomb* (decompression amplification) and *entity expansion*, a different topology from the recursive-descent parsers elsewhere in this corpus. These PoVs record the (bounded) structural-nesting behaviour.
