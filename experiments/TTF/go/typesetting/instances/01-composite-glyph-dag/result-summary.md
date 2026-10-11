# 01 — composite-glyph DAG  (Go PoV)

> **Go PoV** (kind = **ported**) on `typesetting` (TrueType/TTF). `pov/main.go` loads the payloads in
> `input/` and, with `-escalate`, generates them in process. Verdict below is from **real runs** —
> raw numbers in [`measurements.csv`](measurements.csv), full write-up in
> [`../../README.md`](../../README.md). Run `cd pov && go run . -escalate`.

## 1. Is this a DoS vulnerability?

**Yes — memory exhaustion, from a 2,628-byte font.** `dag_N50_L5.ttf` drives live heap past 6 GB and
still growing (aborted by the PoV's watchdog); `sfnt` rejects the identical file. The guard —
`maxCompositeNesting = 20` — caps depth but not breadth, and nothing bounds the accumulated point
slice. `deep_N2_L19.ttf` shows it plainly: fan-out **2**, nested 19 deep, half a million expansions,
accepted at 163 MB, because only depth is checked and 19 < 20.

## 2. The instance

- **Kind:** exploit, with `sfnt` as a built-in control — it rejects the payloads this library expands.
- **Topology:** none on the heap. The many-to-many graph is in the *file*: a compound glyph names its
  components by glyph index, so N components can all name the same child. No cycle exists, so cycle
  detection never fires.
- **Traversal:** `getPointsForGlyph`, recursive over the composite components.
- **Trigger:** `GlyphData`, reached from an untrusted PDF's `FontFile2` stream in
  `richardwilkes/pdfview` — established by reading the consumer's source, not by executing it.
- **Provenance:** `ported` — see [`provenance.json`](provenance.json). The library has since been run
  through go-ttt ([`../../results/ttt-analysis.txt`](../../results/ttt-analysis.txt)), and the
  recursion above — `(*font.Face).getPointsForGlyphRec`, `font/glyphs.go:59` — is **not** among the
  findings: typesetting parses `glyf` up front into `[]tables.Glyph`, so a component is a `GlyphID`
  index into that slice rather than a pointer, leaving no composite edge for a heap traversal and no
  raw-buffer index for a buffer traversal. Unlike its sibling `textlayout`, this instance is still
  not traceable to a static finding.

## 3. The input

`input/dag_N{N}_L{L}.ttf` — a chain of L compound glyphs, each naming its successor N times, top
glyph mapped to `'A'`; expansions = `N^L` while the file stays a couple of kilobytes. The
`dag_*` files are byte-identical copies from the
[fontbox disclosure](../../../../../disclosures/fontbox/01-composite-glyph-dag/), because the DAG
lives in the file format rather than in any one implementation. `deep_N2_L19.ttf` is specific to
this instance: it targets the depth-only guard.

## 4. Output format

By default `pov/main.go` prints one line per font — `FONT BYTES LIBRARY LOAD LIVE-HEAP` — or the
rejection message when the library refuses the payload.

With **`-escalate`** it generates g(n) in process and prints the escalating trace the
Java/Python/JS PoVs print, which `run-all-povs-*.sh` classifies. Nothing stops that sweep from
within — that is the finding — so it ends at the heap cap (default 4 GB, `-cap`) with:

```
watchdog: live heap passed 4.0 GB and is still growing -> would OOM
```

standing in for the OOM that would otherwise take the machine down; in Go an out-of-memory is
process death, not a recoverable error. A runner should read that line as `out-of-memory`.

## 5. Status

Not reported upstream, and not yet demonstrated end-to-end through `richardwilkes/pdfview` with a real
PDF — that is the remaining work before disclosure. This library and its sibling share HarfBuzz
ancestry, so the two are one flaw with a common origin; HarfBuzz should be checked first.
