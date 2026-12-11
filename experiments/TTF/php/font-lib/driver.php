<?php
declare(strict_types=1);
// dompdf/php-font-lib (phenx) — canonical TTF composite-glyph shape menu.
//
// The depth/width vector here is the `glyf` composite-glyph graph, NOT the cmap
// format-12 range used by the base driver (that one is an unrelated OOM finding).
// OutlineComposite::getGlyphIDs() (src/FontLib/Glyph/OutlineComposite.php) walks
// each component and, for every referenced glyph, recurses into that glyph's
// getGlyphIDs() with NO depth counter and no visited-set — one PHP stack frame
// per nesting level. We therefore synthesise a minimally valid SFNT font
// (sfnt header + head/maxp/loca/glyf) and ask glyph 0 for its component ids.
//
// Load entry: Font::load($path)->parse() (same as the base driver), then
// getTableObject('glyf')->getGlyphIDs([0]) to trigger the composite walk.
// Font::load wants a path, so the crafted bytes are materialised in /tmp (the
// only writable mount in the sandbox), exactly like the base font-lib driver.
//
// Byte generators ported 1:1 from the Rust font sweep driver
// (rust/harness/sweep-drivers/ttf-parser/src/main.rs): composite_glyph_dag /
// composite_glyph_width over a shared build_font().
require __DIR__ . '/../../drivers/font-lib/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';

use FontLib\Font;

// --- font-byte generators (format-level) ------------------------------------

/** Minimal `head` table (54 bytes). indexToLocFormat = 1 selects long loca. */
function head_table(): string
{
    return pack('N', 0x00010000)   // version 1.0
         . pack('N', 0x00010000)   // fontRevision
         . pack('N', 0)            // checkSumAdjustment
         . pack('N', 0x5F0F3CF5)   // magicNumber
         . pack('n', 0)            // flags
         . pack('n', 1000)         // unitsPerEm (16..=16384)
         . str_repeat("\0", 8)     // created
         . str_repeat("\0", 8)     // modified
         . pack('n', 0)            // xMin
         . pack('n', 0)            // yMin
         . pack('n', 0)            // xMax
         . pack('n', 0)            // yMax
         . pack('n', 0)            // macStyle
         . pack('n', 0)            // lowestRecPPEM
         . pack('n', 2)            // fontDirectionHint
         . pack('n', 1)            // indexToLocFormat = long
         . pack('n', 0);           // glyphDataFormat
}

/** Minimal `maxp` v1.0 table (32 bytes) declaring $num_glyphs glyphs. */
function maxp_table(int $num_glyphs): string
{
    return pack('N', 0x00010000)   // version 1.0
         . pack('n', $num_glyphs)  // numGlyphs
         . pack('n', 4)            // maxPoints
         . pack('n', 1)            // maxContours
         . pack('n', 4)            // maxCompositePoints
         . pack('n', 1)            // maxCompositeContours
         . pack('n', 2)            // maxZones
         . pack('n', 0)            // maxTwilightPoints
         . pack('n', 0)            // maxStorage
         . pack('n', 0)            // maxFunctionDefs
         . pack('n', 0)            // maxInstructionDefs
         . pack('n', 0)            // maxStackElements
         . pack('n', 0)            // maxSizeOfInstructions
         . pack('n', 0xFFFF)       // maxComponentElements
         . pack('n', 0xFFFF);      // maxComponentDepth (not enforced by font-lib)
}

/** A real simple leaf glyph (numberOfContours >= 0 -> OutlineSimple, terminates
 *  the getGlyphIDs recursion because the base getGlyphIDs returns []). */
function leaf_glyph(): string
{
    return pack('n', 1)            // numberOfContours = 1 (simple glyph)
         . str_repeat("\0", 8)     // bbox
         . pack('n', 0)            // endPtsOfContours[0] = 0 (1 point)
         . pack('n', 0)            // instructionLength = 0
         . "\x01"                  // flags: ON_CURVE; x,y are deltas
         . pack('n', 0)            // x delta
         . pack('n', 0);           // y delta
}

/** A composite glyph referencing each id in $children (ARGS_ARE_XY_VALUES, two
 *  i8 placement bytes). MORE_COMPONENTS (0x0020) set on all but the last. */
function composite_glyph(array $children): string
{
    $g = pack('n', 0xFFFF)         // numberOfContours = -1 (composite)
       . str_repeat("\0", 8);      // bbox
    $last = count($children) - 1;
    foreach ($children as $i => $child) {
        $flags = 0x0002 | ($i !== $last ? 0x0020 : 0);
        $g .= pack('n', $flags)
            . pack('n', $child)
            . "\x00"               // arg1 (dx), i8
            . "\x00";              // arg2 (dy), i8
    }
    return $g;
}

/** Assemble a single-face SFNT font from the glyph bodies (glyph id == index).
 *  Emits glyf + long loca + minimal head/maxp with a table directory. */
function build_font(int $num_glyphs, array $glyphs): string
{
    $glyf = '';
    $loca = '';
    foreach ($glyphs as $g) {
        $loca .= pack('N', strlen($glyf));
        $glyf .= $g;
    }
    $loca .= pack('N', strlen($glyf)); // trailing offset

    // Ascending tag order: glyf < head < loca < maxp.
    $tables = [
        'glyf' => $glyf,
        'head' => head_table(),
        'loca' => $loca,
        'maxp' => maxp_table($num_glyphs),
    ];

    $num_tables = count($tables);
    // Offset table (12 bytes). searchRange/entrySelector/rangeShift left 0
    // (font-lib does not validate them), matching the base font-lib driver.
    $font = pack('N', 0x00010000)  // sfnt version (TrueType)
          . pack('n', $num_tables)
          . pack('n', 0)
          . pack('n', 0)
          . pack('n', 0);

    $data_offset = 12 + $num_tables * 16;
    $body = '';
    $records = '';
    foreach ($tables as $tag => $data) {
        $len = strlen($data);
        $records .= $tag . pack('N', 0) . pack('N', $data_offset) . pack('N', $len);
        $body .= $data;
        $pad = (4 - ($len % 4)) % 4;
        $body .= str_repeat("\0", $pad);
        $data_offset += $len + $pad;
    }

    return $font . $records . $body;
}

/** depth: glyph 0 -> glyph 1 -> ... -> glyph d (leaf); a chain of d nested
 *  single-component composites. num_glyphs = d + 1, capped to the u16 limit. */
function composite_glyph_dag(int $n): string
{
    $depth = max(1, min($n, 65533));
    $num_glyphs = $depth + 1;
    $glyphs = [];
    for ($i = 0; $i < $depth; $i++) {
        $glyphs[] = composite_glyph([$i + 1]); // references the next glyph
    }
    $glyphs[] = leaf_glyph();                   // deepest glyph is a real simple glyph
    return build_font($num_glyphs, $glyphs);
}

/** width: glyph 0 is one composite with m components, all referencing glyph 1
 *  (a leaf). A flat fan-out of width m. num_glyphs = 2. */
function composite_glyph_width(int $n): string
{
    $m = max(1, $n);
    $children = array_fill(0, $m, 1);
    return build_font(2, [composite_glyph($children), leaf_glyph()]);
}

// --- crate-specific load ----------------------------------------------------

$load = function (string $s): void {
    $path = tempnam(sys_get_temp_dir(), 'ttf');
    file_put_contents($path, $s);
    try {
        $font = Font::load($path);
        if ($font !== null) {
            $font->parse();                       // builds the glyf Outline objects
            $glyf = $font->getTableObject('glyf');
            if ($glyf !== null) {
                $glyf->getGlyphIDs([0]);          // walk glyph 0's composite tree
            }
        }
    } finally {
        @unlink($path);
    }
};

Harness::run([
    // depth: chain of n nested composite glyphs -> getGlyphIDs recursion depth n.
    'composite-glyph-dag'   => ['gen' => fn(int $n) => composite_glyph_dag($n),   'load' => $load],
    // width: one composite glyph with n components (flat fan-out, benign-intended).
    'composite-glyph-width' => ['gen' => fn(int $n) => composite_glyph_width($n), 'load' => $load],
]);
