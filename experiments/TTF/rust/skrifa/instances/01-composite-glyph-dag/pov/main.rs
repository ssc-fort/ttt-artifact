//! Escalation driver for the `skrifa` crate.
//!
//! `skrifa::FontRef::new` (re-exported from `read_fonts`) only validates the
//! sfnt directory, so we drive the composite-glyph walk by drawing glyph 0's
//! outline. `skrifa`'s glyf loader recurses over nested components with a cap
//! of `MAX_RECURSION_DEPTH` and a total-edge cap of `MAX_COMPOSITE_EDGES`
//! (src/outline/glyf/mod.rs:235,266), so this crate is expected to be BOUNDED
//! (width DOMAIN-errors at the edge cap; depth terminates at the recursion cap).
//!
//! Cases:
//!   composite-glyph-dag    chain of `d` nested composite glyphs (depth).
//!   composite-glyph-width  one composite glyph with `m` components (width).
//!
//! Parse entry: `skrifa::FontRef::new(bytes)`, then
//! `font.outline_glyphs().get(GlyphId::new(0)).draw(..)` (src/outline/mod.rs),
//! which recurses through `load`/`load_composite` (src/outline/glyf/mod.rs).

use harness_rt::{run, Case, Load};
use skrifa::instance::{LocationRef, Size};
use skrifa::outline::{DrawSettings, OutlinePen};
use skrifa::{FontRef, GlyphId, MetadataProvider};

// ===========================================================================
// font-byte generators (format-level; identical across the font drivers)
// ===========================================================================

fn be16(v: u16) -> [u8; 2] {
    v.to_be_bytes()
}
fn be32(v: u32) -> [u8; 4] {
    v.to_be_bytes()
}

/// A minimal `head` table (54 bytes). `indexToLocFormat = 1` selects long loca.
fn head_table() -> Vec<u8> {
    let mut t = Vec::with_capacity(54);
    t.extend_from_slice(&be32(0x0001_0000)); // version 1.0
    t.extend_from_slice(&be32(0x0001_0000)); // fontRevision
    t.extend_from_slice(&be32(0)); // checkSumAdjustment
    t.extend_from_slice(&be32(0x5F0F_3CF5)); // magicNumber
    t.extend_from_slice(&be16(0)); // flags
    t.extend_from_slice(&be16(1000)); // unitsPerEm (must be 16..=16384)
    t.extend_from_slice(&[0u8; 8]); // created
    t.extend_from_slice(&[0u8; 8]); // modified
    t.extend_from_slice(&be16(0)); // xMin
    t.extend_from_slice(&be16(0)); // yMin
    t.extend_from_slice(&be16(0)); // xMax
    t.extend_from_slice(&be16(0)); // yMax
    t.extend_from_slice(&be16(0)); // macStyle
    t.extend_from_slice(&be16(0)); // lowestRecPPEM
    t.extend_from_slice(&be16(2)); // fontDirectionHint
    t.extend_from_slice(&be16(1)); // indexToLocFormat = long
    t.extend_from_slice(&be16(0)); // glyphDataFormat
    t
}

/// A minimal `hhea` table (36 bytes). `numberOfHMetrics = 0` (no `hmtx`).
fn hhea_table() -> Vec<u8> {
    let mut t = Vec::with_capacity(36);
    t.extend_from_slice(&be32(0x0001_0000)); // version 1.0
    t.extend_from_slice(&be16(0)); // ascender
    t.extend_from_slice(&be16(0)); // descender
    t.extend_from_slice(&be16(0)); // lineGap
    t.extend_from_slice(&[0u8; 22]); // advanceWidthMax .. reserved (through offset 33)
    t.extend_from_slice(&be16(0)); // numberOfHMetrics (offset 34)
    t
}

/// A minimal `maxp` v1.0 table (32 bytes) declaring `num_glyphs` glyphs.
fn maxp_table(num_glyphs: u16) -> Vec<u8> {
    let mut t = Vec::with_capacity(32);
    t.extend_from_slice(&be32(0x0001_0000)); // version 1.0
    t.extend_from_slice(&be16(num_glyphs)); // numGlyphs
    t.extend_from_slice(&be16(4)); // maxPoints
    t.extend_from_slice(&be16(1)); // maxContours
    t.extend_from_slice(&be16(4)); // maxCompositePoints
    t.extend_from_slice(&be16(1)); // maxCompositeContours
    t.extend_from_slice(&be16(2)); // maxZones
    t.extend_from_slice(&be16(0)); // maxTwilightPoints
    t.extend_from_slice(&be16(0)); // maxStorage
    t.extend_from_slice(&be16(0)); // maxFunctionDefs
    t.extend_from_slice(&be16(0)); // maxInstructionDefs
    t.extend_from_slice(&be16(0)); // maxStackElements
    t.extend_from_slice(&be16(0)); // maxSizeOfInstructions
    t.extend_from_slice(&be16(0xFFFF)); // maxComponentElements
    t.extend_from_slice(&be16(0xFFFF)); // maxComponentDepth
    t
}

/// A real (non-empty) simple leaf glyph: one contour, one on-curve point.
fn leaf_glyph() -> Vec<u8> {
    let mut g = Vec::new();
    g.extend_from_slice(&be16(1)); // numberOfContours = 1 (simple glyph)
    g.extend_from_slice(&[0u8; 8]); // bbox (xMin,yMin,xMax,yMax)
    g.extend_from_slice(&be16(0)); // endPtsOfContours[0] = 0  (1 point)
    g.extend_from_slice(&be16(0)); // instructionLength = 0
    g.push(0x01); // flags: ON_CURVE; x,y are 16-bit deltas
    g.extend_from_slice(&be16(0)); // x delta
    g.extend_from_slice(&be16(0)); // y delta
    g
}

/// A composite glyph referencing each id in `children` (each a 2-byte xy
/// placement component). `MORE_COMPONENTS` is set on every component but the
/// last. `children` must be non-empty.
fn composite_glyph(children: &[u16]) -> Vec<u8> {
    let mut g = Vec::new();
    g.extend_from_slice(&be16(0xFFFF)); // numberOfContours = -1 (composite)
    g.extend_from_slice(&[0u8; 8]); // bbox
    let last = children.len() - 1;
    for (i, &child) in children.iter().enumerate() {
        // ARGS_ARE_XY_VALUES (0x0002) + MORE_COMPONENTS (0x0020) if not last.
        let flags = 0x0002u16 | if i != last { 0x0020 } else { 0 };
        g.extend_from_slice(&be16(flags));
        g.extend_from_slice(&be16(child));
        g.push(0); // arg1 (dx), i8
        g.push(0); // arg2 (dy), i8
    }
    g
}

/// Assemble a single-face SFNT font from the given glyph bodies (glyph id ==
/// index). Emits `glyf`, long `loca`, plus minimal `head`/`hhea`/`maxp`, with a
/// table directory whose records are in ascending tag order.
fn build_font(num_glyphs: u16, glyphs: &[Vec<u8>]) -> Vec<u8> {
    // glyf body + long loca offsets.
    let mut glyf = Vec::new();
    let mut loca = Vec::new();
    for g in glyphs {
        loca.extend_from_slice(&be32(glyf.len() as u32));
        glyf.extend_from_slice(g);
    }
    loca.extend_from_slice(&be32(glyf.len() as u32)); // trailing offset

    let head = head_table();
    let hhea = hhea_table();
    let maxp = maxp_table(num_glyphs);

    // Ascending tag order: glyf < head < hhea < loca < maxp.
    let tables: [(&[u8; 4], &[u8]); 5] = [
        (b"glyf", &glyf),
        (b"head", &head),
        (b"hhea", &hhea),
        (b"loca", &loca),
        (b"maxp", &maxp),
    ];

    let num_tables = tables.len() as u16;
    let mut font = Vec::new();

    // Offset table (12 bytes).
    font.extend_from_slice(&be32(0x0001_0000)); // sfnt version (TrueType)
    font.extend_from_slice(&be16(num_tables));
    let entry_selector = 15u16 - num_tables.leading_zeros() as u16; // floor(log2)
    let search_range = (1u16 << entry_selector) * 16;
    let range_shift = num_tables * 16 - search_range;
    font.extend_from_slice(&be16(search_range));
    font.extend_from_slice(&be16(entry_selector));
    font.extend_from_slice(&be16(range_shift));

    // Lay out each table 4-byte aligned, right after the directory.
    let mut data_offset = 12 + num_tables as usize * 16;
    let mut body = Vec::new();
    let mut records = Vec::new();
    for (tag, data) in tables.iter() {
        records.push((**tag, data_offset as u32, data.len() as u32));
        body.extend_from_slice(data);
        let pad = (4 - (data.len() % 4)) % 4;
        body.extend(std::iter::repeat(0u8).take(pad));
        data_offset += data.len() + pad;
    }
    for (tag, off, len) in &records {
        font.extend_from_slice(tag);
        font.extend_from_slice(&be32(0)); // checksum (parsers do not verify it)
        font.extend_from_slice(&be32(*off));
        font.extend_from_slice(&be32(*len));
    }
    font.extend_from_slice(&body);
    font
}

/// depth: glyph 0 -> glyph 1 -> ... -> glyph d (leaf); a chain of `d` nested
/// composite glyphs. `num_glyphs = d + 1`, capped to the u16 glyph-id limit.
fn composite_glyph_dag(n: u64) -> Vec<u8> {
    let depth = n.clamp(1, 65_533) as u16;
    let num_glyphs = depth + 1;
    let mut glyphs: Vec<Vec<u8>> = Vec::with_capacity(num_glyphs as usize);
    for i in 0..depth {
        glyphs.push(composite_glyph(&[i + 1])); // references the next glyph
    }
    glyphs.push(leaf_glyph()); // deepest glyph is a real simple glyph
    build_font(num_glyphs, &glyphs)
}

/// width: glyph 0 is one composite glyph with `m` components, all referencing
/// glyph 1 (a leaf). A flat fan-out of width `m`. `num_glyphs = 2`.
fn composite_glyph_width(n: u64) -> Vec<u8> {
    let m = n.max(1) as usize;
    let children = vec![1u16; m];
    let g0 = composite_glyph(&children);
    let g1 = leaf_glyph();
    build_font(2, &[g0, g1])
}


// ===========================================================================
// crate-specific load
// ===========================================================================

struct NullPen;

impl OutlinePen for NullPen {
    fn move_to(&mut self, _x: f32, _y: f32) {}
    fn line_to(&mut self, _x: f32, _y: f32) {}
    fn quad_to(&mut self, _cx0: f32, _cy0: f32, _x: f32, _y: f32) {}
    fn curve_to(&mut self, _cx0: f32, _cy0: f32, _cx1: f32, _cy1: f32, _x: f32, _y: f32) {}
    fn close(&mut self) {}
}

fn load(bytes: &[u8]) -> Load {
    let font = match FontRef::new(bytes) {
        Ok(f) => f,
        Err(e) => return Load::Domain(format!("{e:?}")),
    };
    let glyphs = font.outline_glyphs();
    let Some(glyph) = glyphs.get(GlyphId::new(0)) else {
        return Load::Domain("no outline for glyph 0".into());
    };
    // Draw glyph 0, recursing over its composite component tree.
    let mut pen = NullPen;
    let settings = DrawSettings::unhinted(Size::unscaled(), LocationRef::default());
    match glyph.draw(settings, &mut pen) {
        Ok(_) => Load::Parsed,
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "composite-glyph-dag", gen: composite_glyph_dag, load },
        Case { name: "composite-glyph-width", gen: composite_glyph_width, load },
    ]);
}
