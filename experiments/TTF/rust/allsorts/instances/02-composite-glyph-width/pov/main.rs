//! Escalation driver for the `allsorts` crate.
//!
//! Only ONE of the three static-analysis findings is driven here, because the
//! other two require synthesising a far more elaborate (and correct) font
//! binary than is feasible by hand; see the notes at the bottom of this file.
//!
//! Case driven:
//!   colr  COLR v1 paint tree that is a long acyclic chain of distinct
//!         `PaintTranslate` tables ending in a `PaintSolid`
//!         (FINDINGS cycle 14, bounded: no, confidence high).
//!
//! `Paint::visit` only guards against *cycles* (it tracks each sub-paint's
//! resolved address in an `FxHashSet`); there is no depth counter, unlike
//! ttf-parser / skrifa which cap paint depth at 64. A chain of *distinct*
//! paint tables therefore recurses once per link, bounded only by table size.
//!
//! We build a COLR table standalone (`ColrTable` implements `ReadBinary`) plus a
//! minimal CPAL table (needed only to obtain a `Palette` to pass to `visit`),
//! look up base glyph 0, and traverse it. No panics/overflows are caught.

use harness_rt::{run, Case, Load};

use allsorts::binary::read::ReadScope;
use allsorts::error::ParseError;
use allsorts::outline::{OutlineBuilder, OutlineSink};
use allsorts::pathfinder_geometry::line_segment::LineSegment2F;
use allsorts::pathfinder_geometry::transform2d::Transform2F;
use allsorts::pathfinder_geometry::vector::Vector2F;
use allsorts::tables::colr::{
    Color, ColrTable, CompositeMode, ConicGradient, LinearGradient, Painter, RadialGradient,
};
use allsorts::tables::cpal::CpalTable;
use allsorts::tables::variable_fonts::OwnedTuple;
use allsorts::tables::cpal::Palette;

// ---- COLR table bytes for a chain of `n` PaintTranslate tables -------------

fn be16(v: u16) -> [u8; 2] {
    v.to_be_bytes()
}
fn be32(v: u32) -> [u8; 4] {
    v.to_be_bytes()
}

/// Build a COLR v1 table whose base glyph 0 paint is
/// PaintTranslate -> PaintTranslate -> ... (n of them) -> PaintSolid.
fn colr(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut b = Vec::with_capacity(44 + 8 * n + 5);

    // --- COLR header (34 bytes) ---
    b.extend_from_slice(&be16(1)); // version = 1
    b.extend_from_slice(&be16(0)); // numBaseGlyphRecords
    b.extend_from_slice(&be32(0)); // baseGlyphRecordsOffset (NULL)
    b.extend_from_slice(&be32(0)); // layerRecordsOffset (NULL)
    b.extend_from_slice(&be16(0)); // numLayerRecords
    b.extend_from_slice(&be32(34)); // baseGlyphListOffset -> right after header
    b.extend_from_slice(&be32(0)); // layerListOffset (NULL)
    b.extend_from_slice(&be32(0)); // clipListOffset (NULL)
    b.extend_from_slice(&be32(0)); // varIndexMapOffset (NULL)
    b.extend_from_slice(&be32(0)); // itemVariationStoreOffset (NULL)
    debug_assert_eq!(b.len(), 34);

    // --- BaseGlyphList (base offset 34) ---
    b.extend_from_slice(&be32(1)); // numBaseGlyphPaintRecords = 1
    // record: glyphID = 0, paintOffset = 10 (relative to BaseGlyphList start)
    b.extend_from_slice(&be16(0));
    b.extend_from_slice(&be32(10));
    debug_assert_eq!(b.len(), 44); // first paint starts here

    // --- n PaintTranslate tables, each 8 bytes, each pointing 8 bytes ahead ---
    for _ in 0..n {
        b.push(14); // format 14 (PaintTranslate, no var)
        // paintOffset: U24Be = 8 (relative to THIS table's start -> next table)
        b.extend_from_slice(&[0x00, 0x00, 0x08]);
        b.extend_from_slice(&be16(0)); // dx = 0
        b.extend_from_slice(&be16(0)); // dy = 0
    }

    // --- terminal PaintSolid (5 bytes) ---
    b.push(2); // format 2 (PaintSolid, no var)
    b.extend_from_slice(&be16(0)); // paletteIndex = 0
    b.extend_from_slice(&be16(0)); // alpha (F2Dot14) = 0

    b
}

/// width: COLR v1 whose base glyph 0 paint is a single `PaintColrLayers`
/// (format 1) fanning out to `m = min(n, 255)` sibling `PaintSolid` leaves via
/// a `LayerList`. `visit` iterates the m layers (one `fill` each) at constant
/// depth — a benign, flat fan-out, in contrast to the deep `colr` chain.
///
/// numLayers in PaintColrLayers is a uint8, so the fan-out saturates at 255;
/// beyond that the payload is constant and the escalation simply terminates at
/// the schedule's upper bound. (COLR cannot express an unbounded flat fan-out.)
///
/// Layout (byte offsets from table start):
///   0   header (34 bytes); baseGlyphListOffset=34, layerListOffset=50
///   34  BaseGlyphList: numRecords=1, {glyphID=0, paintOffset=10 -> 44}
///   44  PaintColrLayers: format=1, numLayers=m, firstLayerIndex=0  (6 bytes)
///   50  LayerList: numLayers=m (u32), then m * Offset32 (rel. to LayerList)
///   ..  m * PaintSolid (5 bytes each); layer i at LayerList-rel 4 + 4m + 5i
fn colr_wide(n: u64) -> Vec<u8> {
    let m = (n as usize).clamp(1, 255);
    let mut b = Vec::with_capacity(50 + 4 + 4 * m + 5 * m);

    // --- COLR header (34 bytes) ---
    b.extend_from_slice(&be16(1)); // version = 1
    b.extend_from_slice(&be16(0)); // numBaseGlyphRecords
    b.extend_from_slice(&be32(0)); // baseGlyphRecordsOffset (NULL)
    b.extend_from_slice(&be32(0)); // layerRecordsOffset (NULL)
    b.extend_from_slice(&be16(0)); // numLayerRecords
    b.extend_from_slice(&be32(34)); // baseGlyphListOffset -> right after header
    b.extend_from_slice(&be32(50)); // layerListOffset -> after PaintColrLayers
    b.extend_from_slice(&be32(0)); // clipListOffset (NULL)
    b.extend_from_slice(&be32(0)); // varIndexMapOffset (NULL)
    b.extend_from_slice(&be32(0)); // itemVariationStoreOffset (NULL)
    debug_assert_eq!(b.len(), 34);

    // --- BaseGlyphList (base offset 34) ---
    b.extend_from_slice(&be32(1)); // numBaseGlyphPaintRecords = 1
    b.extend_from_slice(&be16(0)); // glyphID = 0
    b.extend_from_slice(&be32(10)); // paintOffset = 10 -> 44 (PaintColrLayers)
    debug_assert_eq!(b.len(), 44);

    // --- PaintColrLayers (format 1) ---
    b.push(1); // format = 1
    b.push(m as u8); // numLayers
    b.extend_from_slice(&be32(0)); // firstLayerIndex = 0
    debug_assert_eq!(b.len(), 50);

    // --- LayerList (base offset 50) ---
    b.extend_from_slice(&be32(m as u32)); // numLayers
    for i in 0..m {
        // paint offset relative to LayerList start (50): offsets array is
        // 4 + 4*m bytes, then the i-th 5-byte PaintSolid.
        let off = (4 + 4 * m + 5 * i) as u32;
        b.extend_from_slice(&be32(off));
    }

    // --- m terminal PaintSolid tables (5 bytes each) ---
    for _ in 0..m {
        b.push(2); // format 2 (PaintSolid, no var)
        b.extend_from_slice(&be16(0)); // paletteIndex = 0
        b.extend_from_slice(&be16(0)); // alpha (F2Dot14) = 0
    }

    b
}

/// A minimal valid CPAL v0 table with one palette of one color.
fn cpal_bytes() -> Vec<u8> {
    let mut b = Vec::new();
    b.extend_from_slice(&be16(0)); // version = 0
    b.extend_from_slice(&be16(1)); // numPaletteEntries = 1
    b.extend_from_slice(&be16(1)); // numPalettes = 1
    b.extend_from_slice(&be16(1)); // numColorRecords = 1
    b.extend_from_slice(&be32(14)); // colorRecordsArrayOffset
    b.extend_from_slice(&be16(0)); // colorRecordIndices[0] = 0  (offset 12)
    b.extend_from_slice(&[0x00, 0x00, 0x00, 0xFF]); // ColorRecord b,g,r,a (offset 14)
    b
}

// ---- trivial Painter / glyph source (never exercised by a pure translate chain) ----

struct NullPainter;

impl OutlineSink for NullPainter {
    fn move_to(&mut self, _to: Vector2F) {}
    fn line_to(&mut self, _to: Vector2F) {}
    fn quadratic_curve_to(&mut self, _ctrl: Vector2F, _to: Vector2F) {}
    fn cubic_curve_to(&mut self, _ctrl: LineSegment2F, _to: Vector2F) {}
    fn close(&mut self) {}
}

impl Painter for NullPainter {
    type Layer = ();
    type Error = ParseError;

    fn fill(&mut self, _color: Color) -> Result<(), Self::Error> {
        Ok(())
    }
    fn linear_gradient(
        &mut self,
        _g: LinearGradient<'_>,
        _p: Palette<'_, '_>,
    ) -> Result<(), Self::Error> {
        Ok(())
    }
    fn radial_gradient(
        &mut self,
        _g: RadialGradient<'_>,
        _p: Palette<'_, '_>,
    ) -> Result<(), Self::Error> {
        Ok(())
    }
    fn conic_gradient(
        &mut self,
        _g: ConicGradient<'_>,
        _p: Palette<'_, '_>,
    ) -> Result<(), Self::Error> {
        Ok(())
    }
    fn clip(&mut self) -> Result<(), Self::Error> {
        Ok(())
    }
    fn new_path(&mut self) -> Result<(), Self::Error> {
        Ok(())
    }
    fn begin_layer(&mut self) -> Result<(), Self::Error> {
        Ok(())
    }
    fn end_layer(&mut self) -> Result<Self::Layer, Self::Error> {
        Ok(())
    }
    fn compose_layers(
        &mut self,
        _backdrop: Self::Layer,
        _source: Self::Layer,
        _mode: CompositeMode,
    ) -> Result<(), Self::Error> {
        Ok(())
    }
    fn push_state(&mut self) -> Result<(), Self::Error> {
        Ok(())
    }
    fn pop_state(&mut self) -> Result<(), Self::Error> {
        Ok(())
    }
    fn transform(&mut self, _t: Transform2F) -> Result<(), Self::Error> {
        Ok(())
    }
    fn translate(&mut self, _dx: i16, _dy: i16) -> Result<(), Self::Error> {
        Ok(())
    }
    fn scale(&mut self, _sx: f32, _sy: f32, _center: Option<(i16, i16)>) -> Result<(), Self::Error> {
        Ok(())
    }
    fn rotate(&mut self, _angle: f32, _center: Option<(i16, i16)>) -> Result<(), Self::Error> {
        Ok(())
    }
    fn skew(
        &mut self,
        _ax: f32,
        _ay: f32,
        _center: Option<(i16, i16)>,
    ) -> Result<(), Self::Error> {
        Ok(())
    }
}

struct NullGlyphs;

impl OutlineBuilder for NullGlyphs {
    type Error = ParseError;
    type Output = ();

    fn visit<S: OutlineSink>(
        &mut self,
        _glyph_index: u16,
        _tuple: Option<&OwnedTuple>,
        _sink: &mut S,
    ) -> Result<Self::Output, Self::Error> {
        Ok(())
    }
}

fn load(bytes: &[u8]) -> Load {
    let cpal_data = cpal_bytes();

    let colr = match ReadScope::new(bytes).read::<ColrTable<'_>>() {
        Ok(t) => t,
        Err(e) => return Load::Domain(format!("colr parse: {e:?}")),
    };
    let cpal = match ReadScope::new(&cpal_data).read::<CpalTable<'_>>() {
        Ok(t) => t,
        Err(e) => return Load::Domain(format!("cpal parse: {e:?}")),
    };
    let Some(palette) = cpal.palette(0) else {
        return Load::Domain("no palette".into());
    };
    let glyph = match colr.lookup(0) {
        Ok(Some(g)) => g,
        Ok(None) => return Load::Domain("glyph 0 not a COLR glyph".into()),
        Err(e) => return Load::Domain(format!("lookup: {e:?}")),
    };

    let mut painter = NullPainter;
    let mut glyphs = NullGlyphs;
    // Traverses the paint tree; recurses once per PaintTranslate link.
    match glyph.visit(&mut painter, &mut glyphs, palette) {
        Ok(()) => Load::Parsed,
        Err(e) => Load::Domain(format!("visit: {e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "composite-glyph-dag", gen: colr, load },
        Case { name: "composite-glyph-width", gen: colr_wide, load },
    ]);
}

// --- Findings NOT driven here (documented, deliberately skipped) ------------
//
// cycle 5  (CFF seac self-reference): reaching `CFFOutlines::visit` requires a
//   complete CFF (Type2) font: Header + Name INDEX + Top DICT INDEX (with
//   CharStrings/charset/Private/Encoding offsets) + String INDEX + Global Subr
//   INDEX + CharStrings INDEX + charset + Private DICT. The trigger is a glyph
//   whose charstring is `0 0 65 65 endchar` (seac with base = StandardEncoding
//   code 65 = 'A') where 'A' maps (via charset/encoding) to that same glyph, so
//   the seac base is itself. visit_impl's seac branch recurses on the base
//   charstring with depth+1 but never checks depth there (src/cff/charstring.rs
//   :826,834). Hand-building a byte-correct CFF with a self-referential
//   StandardEncoding mapping is extensive and error-prone; skipped to avoid
//   emitting a payload that might fail parse validation and give a false signal.
//
// cycle 17 (composite-glyph bbox during instancing): reaching
//   `allsorts::variations::instance` requires a full variable TrueType font:
//   head, maxp, hhea, hmtx, loca, glyf (with two composite glyphs 1->2 and
//   2->1), fvar (>=1 axis) and gvar (>=1 tuple). apply_gvar ->
//   CompositeGlyph::calculate_bounding_box (src/tables/glyf/variation.rs:193)
//   recurses into each component with no depth limit or visited set; a 2-cycle
//   not involving the glyph being processed recurses forever. Correct loca/glyf
//   framing plus a parseable fvar+gvar is a large, fragile binary; skipped for
//   the same reason.
