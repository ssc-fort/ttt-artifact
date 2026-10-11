# Provenance Recording

For each instance found, provenance is recorded in a `provenance.json` file in the instance folder,
with a `kind` and a `param` (and optional `match`/`note`).

## `kind`

- `ttt` — the instance can be traced to (at least partially) a finding of the static TTT analysis
  (a composite / traversal / triggered-traversal in the library's `results/ttt-analysis.txt`).
- `ported` — the instance was ported from an instance obtained for another language / toolchain
  (e.g. a Python PoV translated from the corresponding Java PoV).
- `manual` — the instance was hand-designed from the TTT model (prior work) plus
  format/CVE domain knowledge, and could not be traced to a finding of the static
  analysis. (Many of these predate the analysis being run.)

## `param`

- for `kind = ttt`: the repo-relative path of the **analysis file**, e.g.
  `experiments/ASN1/mvn/bouncycastle/results/ttt-analysis.txt`
- for `kind = ported`: the repo-relative path of the **source instance folder** it was ported from,
  e.g. `experiments/CBOR/mvn/jackson-cbor/instances/01-nested-array`
- for `kind = manual`: `null` (see `note`).

## Optional fields

- `match` (for `ttt`): the specific analysis finding the instance relates to (e.g. the composite
  or traversal), so the provenance is traceable to the exact pattern rather than just the file.
- `note` (for `manual`): a short human-readable origin.
