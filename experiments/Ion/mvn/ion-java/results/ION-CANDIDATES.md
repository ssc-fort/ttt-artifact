# TTT candidate amplifiers in Amazon Ion (ion-java)

> **Provenance.** Source-derived catalogue (from Ion's data model + ion-java's CVE history), not a
> Soot run — this sandbox can't reach Maven Central. Produce the tool's own output with
> `run-ttt.sh` (overwrites `results/findings.json`).

Ion is a richly-typed, self-describing superset of JSON. Its containers (`list`, `struct`, `sexp`)
nest arbitrarily and form a tree; materializing a document into the in-memory `IonValue` model
recurses over that tree. ion-java has a documented DoS: **CVE-2024-21634** (StackOverflow on deeply
nested Ion, fixed in 1.10.5), so the nested-container candidates map to a real CVE.

## 01 — Deeply nested list (loader recursion) — CVE-2024-21634
`[[[ ... 0 ... ]]]` nested n deep. Loading into the `IonValue` model recurses on depth →
StackOverflowError on ion-java < 1.10.5. The fix bounds recursion, so a patched version handles it
quickly (discriminator). Trigger: `IonSystem.getLoader().load`.

## 02 — Deeply nested struct (loader recursion) — CVE-2024-21634
`{a:{a:{ ... a:0 ... }}}`. Same root cause as 01, struct topology. Trigger: `getLoader().load`.

## 03 — Deeply nested s-expression (loader recursion) — CVE-2024-21634
`((( ... 0 ... )))`. Same root cause, Ion-specific `sexp` topology. Trigger: `getLoader().load`.

## 04 — Wide struct (width, not depth)
`{f0:0,f1:0, ... }` with n fields, non-nested. Loads in time linear in size — no nested recursion,
so no StackOverflow. A negative control that isolates the amplifier: it is *depth*, not size, that
drives CVE-2024-21634. Trigger: `getLoader().load`. (Ion also caps some constructs directly — e.g.
a value may carry only a bounded number of annotations — but places no default bound on nesting.)

## What to expect
**01/02/03 blow up (StackOverflow) on the pinned vulnerable version 1.9.5** — three topologies of
the same CVE-2024-21634 recursion. On 1.10.5+ they are bounded (discriminator). **04 is a linear
control (width, not depth).** Also relevant but not implemented here: the binary reader on deeply
nested binary Ion (same recursion, binary encoding).

## Sources
- ion-java: https://github.com/amzn/ion-java
- CVE-2024-21634 (Ion Java StackOverflow): https://github.com/advisories/GHSA-264p-99wq-f4j6
