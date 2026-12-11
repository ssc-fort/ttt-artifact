# 01 — composite-glyph-dag  (MVN PoV)

> **kind = ttt** — all three T's traceable to `experiments/TTF/mvn/fontbox/results/ttt-analysis.txt`;
> see `provenance.json`.
> Java PoV on `org.apache.pdfbox:fontbox:3.0.8` via the shared escalation harness: killer thread,
> watchdog, `generate`/`consume` + escalating loop. Run `mvn -q compile exec:java` or
> `./run-all-povs-mvn.sh fontbox`.

## 1. What it does

Each level mints a TrueType font whose composite glyph names the same component **5 times**, nested
`depth` deep — a shared-node DAG, not a tree. `generate(depth)` builds the font in process
(`TtfGen.java`, a Java port of `ttt/go/ttfgen/ttfgen.go`), so nothing needs Python or fontTools.

Naming the same child more than once is valid OpenType — it is how stacked diacritics are built — so
the graph is acyclic and no cycle guard fires. fontbox expands the outline **per path** rather than
per node, so a font linear in (N, depth) costs N^depth to resolve.

## 2. The instance

- **Kind:** amplifier — exponential in depth, linear payload (+60 bytes per level).
- **Trigger:** `TrueTypeFont.getPath("uni0041")` (`consume`) — the public API call the analysis names
  as the trigger. Parsing alone is not enough: fontbox reads glyphs lazily, so opening the font is
  cheap and asking for an outline is the whole surface.
- **Topology:** `Composite[cont=GlyfCompositeDescript, comp=GlyphDescription, field=descriptions,
  kind=COLLECTION]`.
- **Traversal:** `GlyfCompositeDescript.<init>` / `.resolve()` / `.initDescriptions(int)`.
- **Trigger path (from the analysis):**
  `getPath -> getGlyph -> getGlyph -> getGlyphData -> initData -> <init>`.

### Why the two guards miss

- `GlyphTable.getGlyphData` caps **depth** against `maxp.getMaxComponentDepth()` — but that limit is
  read from the font's own `maxp` table, so it is attacker-declared up to `uint16`. The payload
  declares its true depth and never approaches it. Nothing bounds `maxComponentElements`.
- `GlyfCompositeDescript.beingResolved` stops re-entrancy on a **true cycle**. The payload is
  acyclic, so it never fires.

## 3. The input

`input/composite-glyph-dag-N.ttf` — g(1..10). The escalating run generates the same family in
process, past the committed levels. At n = 10 the font is **1,136 bytes** and names **9,765,625**
leaf resolutions.

## 4. Outcome

- **Observed:** `timeout` (see `outputs/mvn/fontbox--01-composite-glyph-dag.md`), reached level 9 —
  level 8 completed and level 9 was still resolving when the watchdog fired.
- **Growth:** per-level `getPath` cost from the escalating run, JDK, macOS arm64, heap pinned by the
  run script:

  | level | bytes | expansions | one getPath | ×/level |
  | ---: | ---: | ---: | ---: | ---: |
  | 3 | 716 | 125 | 1.7 ms | — |
  | 4 | 776 | 625 | 7.5 ms | 4.5 |
  | 5 | 836 | 3,125 | 26.2 ms | 3.5 |
  | 6 | 896 | 15,625 | 163.0 ms | 6.2 |
  | 7 | 956 | 78,125 | 1.28 s | 7.9 |
  | 8 | 1,016 | 390,625 | 12.41 s | 9.7 |

  (Per-level figures are printed in **microseconds** under an `ms` label — see caveat 3 in
  `experiments/YAML/npm/yaml/instances/06-wide-mapping/result-summary.md` — and converted here.)

  60 more bytes multiplies the work by 5 in expansion count, and the *measured* ratio climbs from
  4.5 to 9.7 as path accumulation and GC pressure add a factor on top of the N^depth term. So the
  cost is at least exponential in depth and empirically worse.
- **The verdict understates it.** `timeout` here means "exponential, still running" — the same
  one-word verdict a healthy library earns by escalating harmlessly until the clock runs out. The
  disclosure's headline failure is an **OutOfMemoryError** (2.4 KB PDF, 2 GB heap), which this
  instance would reach a few levels further on; the 60 s watchdog fires first.

## 5. Relation to the disclosure

Reported 2026-07-31 to `security@apache.org` as `disclosures/fontbox/01-composite-glyph-dag`, and
**fixed upstream** as [PDFBOX-6231](https://issues.apache.org/jira/browse/PDFBOX-6231) (fix versions
2.0.38, 3.0.9, 4.0.0 — committed, not yet released; 3.0.8 is still latest on Maven Central, so the
pinned version is still vulnerable).

The disclosure's reproducer drives the **PDFBox render path** (`Loader.loadPDF` +
`PDFRenderer.renderImageWithDPI`), because the report is about exploitability from a file and about
the vector a real consumer exposes. This instance drives **fontbox directly**, because the pinned
library here is `org.apache.pdfbox:fontbox` and `getPath` is what the analysis names as the trigger.
Same defect, one layer down.
