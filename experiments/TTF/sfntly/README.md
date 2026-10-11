# experiments/TTF/sfntly — the DAG payload does **not** transfer; a depth payload does

**Target:** Google `sfntly` (archived; upstream `googlefonts/sfntly` @ `a56f578`, code frozen ~2013).
**Verdict on the fontbox finding: NOT vulnerable.** **Separate finding: unguarded recursion depth in
`GlyphCoverage.touchGlyph` → `StackOverflowError`.**

This is the counter-target for the TTF ecosystem row. fontbox and sfntly fail on *opposite axes* of
the same composite-glyph structure, and neither library covers both.

| axis | payload | fontbox 3.0.8 | sfntly |
|---|---|---|---|
| **fan-out** (shared component, Nᴸ paths) | `dag_N50_L4.ttf`, 2,216 B | **70 s CPU**; `dag_N50_L5` OOMs a 2 GB heap | **0.000 s** — immune |
| **depth** (linear chain, fan-out 1) | `chain_L12000.ttf`, 264,636 B | 0.002 s — depth cap fires | **`StackOverflowError`** |

## Why the DAG payload does nothing here

**sfntly has no outline resolution.** There is no `getPath` equivalent, no point flattening, nothing
that expands a composite into contours — it is a table-level read/write library, so the mechanism
that costs fontbox Nᴸ point resolutions has no code to run in.

Every site that touches composite components was checked. Only one recurses:

```java
// tools/sfnttool/GlyphCoverage.java:61
private static void touchGlyph(Font font, Set<Integer> coverage, int glyphId) {
  if (!coverage.contains(glyphId)) {          // <-- visited set, checked before recursing
    coverage.add(glyphId);
    ...
    for (int i = 0; i < composite.numGlyphs(); i++) {
      touchGlyph(font, coverage, composite.glyphIndex(i));
    }
  }
}
```

That is a memoised DFS: cost is O(glyphs), not O(paths), so sharing is counted once and the whole
`dag_N*_L*` family collapses to nothing. `dag_N50_L5.ttf` — 312 M nominal paths, the payload that
exhausts a 2 GB heap in fontbox — closes in 0.000 s and subsets to 2,600 bytes.

The other four sites are single-level iterations over one glyph's component list, with no recursion
at all: `subsetter/GlyphStripper`, `subsetter/GlyphRenumberer`, `conversion/eot/GlyfEncoder`,
`fontinfo/FontInfo.listSubglyphFrequency`. `CompositeGlyph.glyphIndex(i)` is an O(1) lookup into a
`contourIndex` list precomputed once in `initialize()`, so none of them is accidentally quadratic.

This is worth stating positively rather than as an absence: **the visited-set is the guard fontbox is
missing**, and it is the correct one. fontbox has two guards (`beingResolved` re-entrancy,
`initDescriptions` depth cap 10) and both are witness-scoped; sfntly has one and it is node-scoped.

## The depth finding

`touchGlyph` is memoised but **not depth-bounded**, and it recurses on the Java call stack. A font
whose glyphs form a linear composite chain — glyph *k* is a composite naming exactly glyph *k+1*,
fan-out 1, no sharing, no cycle — drives recursion depth equal to the chain length.

| payload | bytes | `GlyphCoverage` closure | full subset |
|---|---|---|---|
| `chain_L500.ttf` | 10,628 | 0.004 s (502 gids) | 0.006 s |
| `chain_L10000.ttf` | 220,636 | 0.003 s (10,002 gids) | 0.020 s |
| `chain_L12000.ttf` | 264,636 | **`StackOverflowError`** | **`StackOverflowError`** |

Threshold is between L=10,000 and L=12,000 on a default JVM thread stack. It propagates out of
`Subsetter.subset()`, so the whole `SfntTool` subsetting path fails, not just the coverage helper.

Honest severity: this is **weaker than the fontbox finding**. It is a linear-cost crash, not
super-linear resource consumption — a 265 KB input to produce one `StackOverflowError`, against
fontbox's 2,277-byte PDF for 80 s of CPU. What makes it worth recording is the *class*: `Error`, not
`Exception`, so a `catch (Exception)` around font handling does not contain it, and the stack may
unwind through library code holding locks. Same bucket as the `stackoverflow (tbc)` rows already in
`analysis-summary.md`.

**Payloads are generated, not committed in full** — `probe/make_chain_ttf.py` writes the family; only
L=500, L=10000 and L=12000 are in `input/` to bracket the threshold. The generator deliberately sets
`recalcBBoxes = False`, because fontTools' own `getCompositeMaxpValues` is *also* unguarded recursion
and blows Python's recursion limit at L≈2000 while writing the file.

## Reachability

Weak, and this should not be oversold. sfntly is **archived** and **was never published to Maven
Central by Google** — the coordinate `com.github.googlei18n:sfntly` named in `analysis-summary.md`
returns zero results. What exists on Central is two third-party republishes:

| coordinate | version | has `tools` (subsetter, `GlyphCoverage`) |
|---|---|---|
| `fr.opensagres.xdocreport.sfntly:sfntly` | 1.0.0 (2013) | yes |
| `com.jaredrummler:sfntly` | 1.0.1 (2016) | **no** — core tables only |

The DAG result is identical on the xdoc jar and on upstream master (`results/probe-output.txt` is the
master run). The `com.jaredrummler` artifact cannot exhibit the depth finding at all, since
`GlyphCoverage` is not in it — the only recursive site in the library ships only in `tools`.

So the realistic consumer surface is server-side *font subsetting* of untrusted uploads via
`SfntTool`/`RenumberingSubsetter`, which is a much narrower and staler population than PDF
rasterisation. Treat this as an ecosystem data point, not a live advisory.

## One unrelated observation

`circular.ttf` (the cycle control) throws `IndexOutOfBoundsException` from `CMapFormat4.idRangeOffset`
during subsetting on upstream master. It is in **cmap, not glyf**, unrelated to composite glyphs, and
fails fast rather than hanging. It is also a regression: the 2013 xdoc jar subsets the same file fine
(616 B out). Not pursued.

## Run

```bash
./probe/run-probe.sh              # clones + builds upstream master, runs both payload families
USE_MAVEN=1 ./probe/run-probe.sh  # probe the Central artifact (fr.opensagres…:1.0.0) instead
python3 probe/make_chain_ttf.py   # regenerate the full chain_L* family
```

Requires a JDK, and git or network access for the source clone. Output in `results/probe-output.txt`.
