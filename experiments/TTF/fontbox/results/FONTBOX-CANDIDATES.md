# TTT candidate composites in fontbox 3.0.8

Produced by `run-ttt.sh` (entry class `org.apache.fontbox.ttf.TrueTypeFont`). Unlike the other
experiments in this repo, this catalogue is **tool output, not source-derived** — the analyzer ran
and its report is in `ttt-analysis.txt`.

Without `--all-classes` the run reports **8 composites and 27 traversals**, all application types
with call paths printed. (The 632/821 noise in the POI run came from that flag, not the detector.)

## Ranked

1. **`GlyfCompositeDescript` / `GlyphDescription` via `descriptions` (COLLECTION)** — **CONFIRMED
   VULNERABLE**, see `../instances/01-…` and `../instances/02-…`. Container is a subtype of the
   component it holds; the per-point accessors recurse over it with no memoization.
2. `TTCDataStream` / `TTFDataStream` via `stream` (FIELD) — a decorator chain, one level deep in
   practice. Seven traversals matched on it; no sharing mechanism in the format. Not pursued.
3. `EmbeddedCharset` / `CFFCharset` via `charset` (FIELD) — three traversals, all flow unconfirmed.
   Worth a look: CFF charsets are offset-addressed, so the encoded-edge caveat applies.
4. `CFFCIDFont` / `CFFType1Font` ↔ `PrivateType1CharStringReader` (INDIRECT) — inner-class
   `this$0` back-references. Bookkeeping, not a data structure. Discard.
5. `Type1Font` / `Type1CharStringReader` via `charStringCache` (INDIRECT) — a cache, not a
   traversable composite. Discard.

## The one that got away

CFF **local/global subrs** are index-addressed and callable from charstrings, which is the same
shape as composite glyphs but in the Type 2 charstring interpreter rather than `glyf`. `plan.md`
§2b lists "OpenType CFF subrs" as near-zero marginal cost. Nothing in this report names it, because
subr references are integers into an index — the **encoded-edge blind spot** (`idea1.md` §4.3),
same as CFB directory indices and POI `RefPtg` addresses. Worth probing by hand.
