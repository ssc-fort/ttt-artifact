# typesetting — composite-glyph DAG (Go)

`github.com/go-text/typesetting/font`, the font stack
[`richardwilkes/pdfview`](https://github.com/richardwilkes/pdfview) uses: `parseSFNTStream` decodes
an untrusted PDF's `FontFile2`/`FontFile3` stream and the glyph loader walks it from there.

The sibling package [`../textlayout`](../textlayout/) is the library this code descends from, with
the same flaw; [`../sfnt`](../sfnt/) is the control that rejects most of these payloads.

## The guard, and what it misses

`font/glyphs.go`, inherited from textlayout's `fonts/truetype/metrics.go` (both adapt HarfBuzz's
`hb-ot-glyf-table.hh`):

```go
const maxCompositeNesting = 20 // protect against malicious fonts

func (f *Font) getPointsForGlyph(gid GID, currentDepth int, allPoints *[]contourPoint) {
    if currentDepth > maxCompositeNesting || int(gid) >= len(f.Glyf) { return }
    ...
    case compositeGlyphData:
        for compIndex, item := range data.glyphs {        // every component, no cap
            f.getPointsForGlyph(item.glyphIndex, currentDepth+1, &compPoints)
            *allPoints = append(*allPoints, compPoints[0:LC-phantomCount]...)
```

The component loop has no count limit, so **depth is capped at 20 and breadth is not capped at
all**. Work is the product of the fan-outs over up to 20 levels, and nothing bounds `allPoints`.

Referencing the same child glyph many times is valid OpenType — it is how stacked diacritics work —
so no cycle exists and cycle detection never fires.

`x/image/font/sfnt` has the same depth idea (`maxCompoundRecursionDepth = 8`) but additionally has
`maxCompoundStackSize = 64` on a stack *shared across the descent*, which constrains the sum of
fan-outs along a path and caps total expansion at 5,314,410. That second bound is what this library
lacks.

## Measured

`sfnt` is shown as the control: it rejects everything past its shared compound stack.

| font | bytes | N | L | expansions | typesetting | sfnt (control) |
|---|---|---|---|---|---|---|
| `dag_N9_L5.ttf` | 1024 | 9 | 5 | 59,049 | 18 MB | 15 MB |
| `dag_N20_L4.ttf` | 1276 | 20 | 4 | 160,000 | 50 MB | **rejected** |
| `deep_N2_L19.ttf` | 1308 | 2 | 19 | 524,288 | 163 MB | **rejected** |
| `dag_N20_L5.ttf` | 1428 | 20 | 5 | 3,200,000 | 982 MB | **rejected** |
| `dag_N50_L4.ttf` | 2236 | 50 | 4 | 6,250,000 | 1.9 GB | **rejected** |
| `dag_N50_L5.ttf` | 2628 | 50 | 5 | 312,500,000 | **>6 GB, growing** | **rejected** |

The last row is aborted by a watchdog, not completed: every accumulated point is reachable from the
slice being built, so the GC reclaims none of it and crossing the cap is terminal. **A 2,628-byte
font exhausts memory.**

`deep_N2_L19.ttf` is the clearest statement of the problem: a fan-out of just **2**, nested 19 deep,
already costs half a million expansions and is accepted — because only depth is checked, and
19 < 20. sfnt rejects the identical file. It is also this library's worst case relative to
textlayout: 163 MB against 79 MB for the same file.

Where the libraries agree, segment counts match exactly (3,645 / 32,805 / 295,245), confirming they
walk the same DAG. Raw numbers in
[`instances/01-composite-glyph-dag/measurements.csv`](instances/01-composite-glyph-dag/measurements.csv).

## Reproduce

```bash
cd instances/01-composite-glyph-dag/pov
go run . -cap 6 ../input/dag_N50_L5.ttf     # measure the pre-built payloads
go run . -escalate                          # generate g(n) in process; shared per-level trace
```

## Status

Not reported upstream. Not yet demonstrated end-to-end through pdfview with a real PDF — these
measurements call the font library directly, and the PDF reachability is established by reading the
consumer's source, not by executing it. That end-to-end step is the remaining work before
disclosure.

Because this library and `benoitkugler/textlayout` share ancestry (and both adapt HarfBuzz), the two
are one flaw with a common origin rather than two independent findings. **HarfBuzz itself should be
checked** before writing anything up — if the missing breadth bound originates there, that is the
actual upstream.
