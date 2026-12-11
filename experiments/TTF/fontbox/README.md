# experiments/TTF/fontbox — the analysis→PoV loop, closed on a confirmed finding

**Target:** `org.apache.pdfbox:fontbox:3.0.8` (current release). **Verdict: vulnerable.**

TrueType composite glyphs reference components by index, and several components may name the same
one. Outline resolution expands **per path**, so a font linear in *(N, L)* costs Nᴸ. A 2,216-byte
font burns 70 s of CPU; a 2,608-byte font exhausts a 2 GB heap.

```
run-ttt.sh
results/    ttt-analysis.txt, findings.json, FONTBOX-CANDIDATES.md
instances/
  01-composite-glyph-dag/            file payload   -> proves EXPLOITABILITY
  02-composite-glyph-dag-synthetic/  analysis only  -> proves the DEFECT
```

## Why two instances

This is the only target in the corpus with **two independent payload routes for one finding**, and
having them side by side is the point:

| instance | payload from | proves |
|---|---|---|
| **01** | `~/foo/ttf/dag_N*_L*.ttf` (format knowledge, `make_dag_ttf.py`) | an attacker-supplied *file* reaches the traversal |
| **02** | the TTT finding alone — no file, no TTF spec | the analyzer-named traversal *is* exponential over a shared-node graph |

Neither is sufficient alone, which is the two-producer argument in `~/projects/ttt/idea1.md` §1.1
demonstrated rather than asserted: analysis output yields a defect PoV, and format knowledge is
what upgrades it to an exploit PoV.

## The finding

```
Composite [cont=GlyfCompositeDescript, comp=GlyphDescription, field=descriptions, kind=COLLECTION]
Traversal [GlyfCompositeDescript.getXCoordinate(int) / getFlags(int) / getPointCount() ...]
Trigger   [reachable from getPath (depth 5)]
```

Recovered by the analyzer against `fontbox-3.0.8.jar`. Two caveats worth carrying:

- **The entry class is load-bearing.** With `--entry-class …ttf.TTFParser` the analysis reports 17
  traversals and misses this completely — fontbox parses lazily, so outline resolution is not
  reachable from `parse`. With `…ttf.TrueTypeFont` (which exposes `getPath`) it is found. A wrong
  entry class produces a confident negative, not an error. The same mistake explains the POI/CFB
  miss (`poi-ooxml` + `XWPFDocument`, when POIFS lives in the `poi` base jar).
- **`resolve()` comes out `(flow unconfirmed)`**, so `--only-confirmed` would discard the finding.
  The `descriptions` map is populated in a separate method (`initDescriptions`), which the
  intra-procedural flow check cannot follow — `plan.md` Refinement 2.

Without `--all-classes` the report is **8 composites and 27 traversals** — entirely readable, with
call paths printed. The 632/821 noise in the POI run came from that flag, not from the detector.

## Two guards present; neither covers the mechanism

fontbox's authors clearly considered this class:

- **re-entrancy** — `GlyfCompositeDescript.beingResolved`
- **depth cap** — `initDescriptions` throws `composite glyph maximum level (10) reached`

Both are **witness-scoped**. The DAG payloads sit at L ≤ 6, under the cap, with no cycle — every
visit is structurally legitimate and sharing is never counted. Profile: insensitive to cycle,
insensitive to depth, **sensitive to fan-out**. This is `plan.md` §1.2b in one library, and it is a
sharper instance than CFB because here *two* guards were written and both miss.

## Ecosystem row

Same payload family as tracker entries 5 and 6 (`fontkit`, `opentype.js` — DAG composite bomb).
Those fall to **both** cycle and DAG; fontbox defends the cycle and falls to the DAG. That makes
TTF a genuine multi-implementation, multi-language row for `plan.md` §2b, alongside CFB and ICC.

## Reachability — CONFIRMED through PDFBox

fontbox ships inside PDFBox, and the realistic vector works: a PDF with the font embedded, rendered
by `PDFRenderer`. `PDType0Font.load(…, subset=false)` accepts the font without complaint.

| embedded font | **PDF size** | render | outcome |
|---|---|---|---|
| `dag_N5_L4` (625 paths) | 1,891 B | 0.096 s | ok |
| `dag_N20_L5` (3.2 M) | 2,062 B | **37.1 s** | ok |
| `dag_N50_L4` (6.25 M) | 2,277 B | **79.8 s** | ok |
| `dag_N50_L5` (312 M) | 2,386 B | 0.094 s | **OutOfMemoryError** (`-Xmx2g`) |

Every PDF sits between 1.9 KB and 2.4 KB — a 26 % spread in input spanning 0.1 s to heap
exhaustion.

**Only the render path reaches it.** `PDFTextStripper.getText` is flat at ~0.074 s on every payload,
including the one that OOMs the renderer: text extraction resolves cmap and widths, never outlines.
That **excludes Apache Tika, Solr and Elasticsearch ingest-attachment**, which extract rather than
render — an earlier draft claimed those and was wrong.

The real surface is **rasterisation of untrusted PDFs**: thumbnail and preview generation, PDF→image
conversion (`pdfbox-tools PDFToImage`), render-then-OCR, and upload pipelines that build previews.
Unauthenticated and remote, but narrower than "anything that parses a PDF". Reproduce with
`instances/01-composite-glyph-dag/analysis/EmbedProbe.java`.

## Run

```bash
./run-ttt.sh                                              # analysis -> results/
cd instances/01-composite-glyph-dag/pov       && mvn -q test   # file route
cd instances/02-composite-glyph-dag-synthetic/pov && mvn -q test   # analysis-only route
```

Both pass on fontbox 3.0.8. Requires a JDK and Maven with Maven Central access.
