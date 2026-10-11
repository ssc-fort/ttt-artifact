# 02 — composite-glyph-width  (MVN PoV)

> **kind = ttt** — same finding as `01-composite-glyph-dag`, traceable to
> `experiments/TTF/mvn/fontbox/results/ttt-analysis.txt`; see `provenance.json`.
> Java PoV on `org.apache.pdfbox:fontbox:3.0.8` via the shared escalation harness: killer thread,
> watchdog, `generate`/`consume` + escalating loop. Run `mvn -q compile exec:java` or
> `./run-all-povs-mvn.sh fontbox`.

## 1. What it does

The **breadth control** for `01-composite-glyph-dag`. Depth is pinned at `LEVELS = 4` and the
escalation varies the number of components per composite glyph instead. Same generator
(`TtfGen.java`), opposite axis.

Cost is `fanout^4` — polynomial of degree 4 in a quantity the library never limits.

## 2. The instance

- **Kind:** amplifier — polynomial (degree 4), linear payload (+32 bytes per level).
- **Trigger:** `TrueTypeFont.getPath("uni0041")` (`consume`), the trigger the analysis names.
- **Topology / Traversal / Trigger path:** identical to 01 —
  `Composite[cont=GlyfCompositeDescript, comp=GlyphDescription, field=descriptions, kind=COLLECTION]`,
  `GlyfCompositeDescript.<init> / resolve() / initDescriptions`, reached via
  `getPath -> getGlyph -> getGlyph -> getGlyphData -> initData -> <init>`.

## 3. Why this instance exists

fontbox ships two guards on this path and **both are aimed elsewhere**:

| guard | bounds | why it misses |
| --- | --- | --- |
| `GlyphTable.getGlyphData` vs `maxp.getMaxComponentDepth()` | depth | depth is pinned at 4 here — unremarkable for a real font, and far under any plausible cap. The guard has nothing to object to. |
| `GlyfCompositeDescript.beingResolved` | true cycles | the payload is acyclic, so it never fires. |

Nothing bounds `maxp.maxComponentElements`. 01 shows the cost is exponential when depth moves; this
instance shows it is *already* unbounded with depth frozen at a value no guard questions — which is
the distinction (`breadth, not depth`) the disclosure's whole argument rests on.

## 4. The input

`input/composite-glyph-width-N.ttf` — g(1..10), 648 to 936 bytes. The escalating run generates the
same family in process, past the committed levels.

## 5. Outcome

- **Observed:** `timeout` (see `outputs/mvn/fontbox--02-composite-glyph-width.md`), reached level 32.
- **Growth:** per-level `getPath` cost, JDK, macOS arm64, heap pinned by the run script:

  | level (fanout) | bytes | expansions | one getPath |
  | ---: | ---: | ---: | ---: |
  | 26 | 1,448 | 456,976 | 3.71 s |
  | 27 | 1,480 | 531,441 | 4.44 s |
  | 28 | 1,512 | 614,656 | 5.29 s |
  | 29 | 1,544 | 707,281 | 6.27 s |
  | 30 | 1,576 | 810,000 | 7.34 s |
  | 31 | 1,608 | 923,521 | 8.63 s |

  (Per-level figures are printed in **microseconds** under an `ms` label — see caveat 3 in
  `experiments/YAML/npm/yaml/instances/06-wide-mapping/result-summary.md` — and converted here.)

  Fitting the endpoints: `log(8.63/3.71) / log(31/26) = 4.8`, so cost ~ fanout^4.8 against the
  fanout^4 the expansion count predicts — the excess is the same path-accumulation and GC term 01
  shows.
- **Contrast with 01.** 01 reaches 12.4 s at level 8 from a 1,016-byte font; this one needs level 31
  and 1,608 bytes to reach 8.6 s. Breadth is the slower axis, as a degree-4 polynomial should be —
  but it is the *unguarded* one, so an attacker who is blocked on depth still has it.
