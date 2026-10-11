# Composite-glyph DAG in golang.org/x/image/font/sfnt

`sfnt` decodes glyphs into a flat `[]Segment` and resolves a composite glyph's components by
re-reading the `glyf` table at each named glyph index. Nothing on the heap points at anything — the
DAG lives in the file format, not the object graph. A compound glyph may name the same child N times
(valid per the OpenType spec; it is how stacked diacritics work), so L chained compound glyphs cost
N^L expansions, and because no cycle exists, cycle detection never fires.

Same payload family as the [fontbox disclosure](../../../../disclosures/fontbox/01-composite-glyph-dag/)
and the two PDF font stacks ([textlayout](../textlayout/README.md), [typesetting](../typesetting/README.md)) — the DAG is in the format, so it
reproduces across independent implementations.

## The guards, and what they miss

sfnt bounds the *compound structure* with `maxCompoundRecursionDepth = 8` and
`maxCompoundStackSize = 64`, the latter shared across the descent, so a payload is accepted iff
`L < 8` and the fan-outs along a path sum to `<= 64`. Maximising the product under those constraints
caps the expansion at **5,314,410** leaf resolutions (fan-outs `9,9,9,9,9,9,10`). `N=20, L=5` is
correctly rejected. Of the three font libraries measured in this repo, sfnt is the only one with that
second bound — textlayout and typesetting cap depth alone.

With a minimal 4-point leaf, that cap holds the damage to ~1.2 GB:

| font | bytes | expansions | load | live heap | segments |
|---|---|---|---|---|---|
| `dag_N9_L5.ttf` | 1024 | 59,049 | 12 ms | 14.7 MB | 295,245 |
| `dag_N9_L6.ttf` | 1108 | 531,441 | 74 ms | 135.6 MB | 2,657,205 |
| `dag_N9_L7.ttf` | 1180 | 4,782,969 | 609 ms | 1.2 GB | 23,914,845 |
| `dag_N20_L5.ttf` | 1428 | — | 1 µs | — | rejected by the stack guard |

**But the guards bound the wrong quantity.** The compound stack budget counts *components*; it says
nothing about how many points the leaf glyph has. The cost is

```
total segments  =  N^L  x  segments(leaf)
                   ^^^^     ^^^^^^^^^^^^^
                   capped   NOT capped
```

and the second factor is limited only by `maxGlyphDataLength` = 64 KiB for one glyph's data — roughly
4,680 contours, ~23,400 segments. Holding the expansion fixed and sweeping the leaf confirms the
product exactly (every predicted segment count was hit on the nose):

| font | bytes | expansions | leaf segs | load | live heap | segments |
|---|---|---|---|---|---|---|
| `fat_N9_L4_S1.ttf` | 948 | 6,561 | 5 | 1 ms | 2.8 MB | 32,805 |
| `fat_N9_L4_S100.ttf` | 2036 | 6,561 | 500 | 59 ms | 169.4 MB | 3,280,500 |
| `fat_N9_L4_S500.ttf` | 6444 | 6,561 | 2,500 | 273 ms | 1.1 GB | 16,402,500 |
| `fat_N9_L5_S4000.ttf` | 45,068 | 59,049 | 20,000 | — | **>4 GB, still growing** | >1,180,980,000 |

The last row is aborted by a watchdog, not completed — every segment is reachable from the slice sfnt
is building, so the GC can reclaim none of it and crossing the cap is terminal. And that payload is
`L=5`, not the maximum. At `L=7` with a full 64 KiB leaf the ceiling is ~1.24x10^11 segments, on the
order of **3.6 TiB**, from a font of roughly 70 KB.

So the amplification is not bounded at 1.2 GB — that figure was an artefact of using a 4-point leaf.
`LoadGlyph` on a ~45 KB untrusted font exhausts available memory, and in Go an OOM is process death,
not a recoverable error.

## Reproduce

```bash
cd pov                            # the PoV is its own module; payloads land in ../input/
python3 make_dag_ttf.py           # capped-expansion payloads (needs fontTools)
python3 make_fatleaf_ttf.py       # leaf-parameterised payloads
go run . ../input/dag_N9_*.ttf
go run . -cap 4 ../input/fat_N9_L5_S4000.ttf   # watchdog; aborts rather than OOMing
go run . -escalate                             # generate g(n) in process; shared per-level trace
```

Raw numbers in [`measurements.csv`](measurements.csv).

## Status

Not reported upstream. This measures `LoadGlyph` directly; it is not an end-to-end demonstration
against a service that renders untrusted fonts. Two guards are present and working as designed — the
gap is that they bound the compound structure while the leaf glyph, which multiplies against it, is
unbounded. A published search found no prior report of this.
