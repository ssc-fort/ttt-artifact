# 01 — composite-glyph DAG  (Go PoV)

> **Go PoV** (kind = **ttt**) on `golang.org/x/image/font/sfnt` (TrueType/TTF). `pov/main.go` measures
> `LoadGlyph` over the payloads in `input/`; the payload generators are `pov/make_dag_ttf.py` and
> `pov/make_fatleaf_ttf.py` (need fontTools). Verdict below is from **real runs** — raw numbers in
> [`measurements.csv`](measurements.csv). Run `cd pov && go run . ../input/dag_N9_*.ttf`.

## 1. Is this a DoS vulnerability?

**Yes — memory exhaustion, and in Go an OOM is process death, not a recoverable error.** A ~45 KB
font drives live heap past 4 GB and still growing (`fat_N9_L5_S4000.ttf`, aborted by the PoV's own
watchdog, not by the library). The ceiling within sfnt's own guards is ~1.24×10¹¹ segments — order
3.6 TiB — from a font of roughly 70 KB.

Two guards are present and working as designed: `maxCompoundRecursionDepth = 8` bounds the chain and
`maxCompoundStackSize = 64`, shared across the descent, bounds the summed fan-outs, together capping
expansion at 5,314,410. **They bound the wrong quantity.** Cost is `N^L × segments(leaf)`; the first
factor is capped and the second is limited only by `maxGlyphDataLength` = 64 KiB (~23,400 segments).
Holding the expansion fixed and sweeping the leaf confirms the product exactly.

## 2. The instance

- **Kind:** exploit (not a discriminator — the library does not reject these inputs).
- **Topology:** none on the heap. The many-to-many graph is in the *file*: a compound glyph names its
  components by glyph index, so N components can all name the same child (valid OpenType — it is how
  stacked diacritics work), and no cycle exists, so cycle detection never fires.
- **Traversal:** `sfnt.loadGlyf` / `sfnt.loadCompoundGlyf`, reported by go-ttt as **buffer
  traversals** — recursion driven by the input bytes, re-reading the `glyf` table at each index.
- **Trigger:** `(*sfnt.Font).LoadGlyph` — what this PoV calls.
- **Provenance:** `ttt` — see [`provenance.json`](provenance.json) and
  [`results/ttt-analysis.txt`](../../results/ttt-analysis.txt), produced from `go-ttt/` with:

  ```bash
  # from go-ttt/
  OUT=../experiments/TTF/go/sfnt/results
  go run . -dir targets -pkgs golang.org/x/image/font/sfnt \
      -emit-json "$OUT/findings.json" | tee "$OUT/ttt-analysis.txt"
  ```

## 3. The input `g(N, L)`

`input/dag_N{N}_L{L}.ttf` — a chain of L compound glyphs, each naming its successor N times; the top
glyph is mapped to `'A'`. Leaf resolutions = `N^L` while the file stays about a kilobyte. Feasible
against sfnt's guards iff `L < 8` and the fan-outs along a path sum to ≤ 64, so the reachable worst
case is `N=9, L=7`. `dag_N20_L5.ttf` is included as the negative control: correctly **rejected** by
the stack guard.

`input/fat_N9_L*_S{S}.ttf` holds the expansion fixed and sweeps the *leaf* glyph's point count — the
uncapped factor.

## 4. Output format

`pov/main.go` prints one line per font: `FONT BYTES LOAD ALLOCATED LIVE-HEAP SEGMENTS`, or
`rejected: <err>` when the library refuses the payload. With `-cap <GB>` a watchdog aborts a trial
whose live heap crosses the cap and prints `WATCHDOG: live heap passed <N> GB and is still growing ->
would OOM`, exiting 3 — every segment is reachable from the slice sfnt is building, so the GC can
reclaim none of it and crossing the cap is terminal.

With **`-escalate`** it instead generates g(n) in process (`ttfgen.DAG(N, level, S)`) and prints the
escalating trace the Java/Python/JS PoVs print, which `run-all-povs-*.sh` classifies:

```bash
cd pov && go run . -escalate            # N=9, leaf=1; -fanout / -squares to vary
```

The sweep ends by itself: at level 8 sfnt's `maxCompoundRecursionDepth` rejects every further
payload, so after three refusals the run stops escalating and idles until the 60s watchdog — which
keeps levels 1–7, the whole growth curve, inside `run-all-povs`' 6,000-line tail cap. Fed to the
unmodified `build-analysis-summary.py`, that trace classifies as:

```
time-blowout (combinatorial time explosion, ~5.9x/level); consumer rejected inputs from level 8
(unsupported-compound-glyph)
```

`measurements.csv` remains the machine-readable form of the fixed-payload sweep, and `go-ttt
-classify` reads it directly:

```bash
go-ttt -classify experiments/TTF/go/sfnt/instances/01-composite-glyph-dag/measurements.csv -match dag_N9_L
```

## 5. Status

Not reported upstream. This measures `LoadGlyph` directly; it is not an end-to-end demonstration
against a service that renders untrusted fonts. A published search found no prior report. Full write-up
in [`../../README.md`](../../README.md).
