// Package ttfgen builds the composite-glyph DAG payloads in process, so a PoV can
// generate g(n) at each level the way the Java, Python and JavaScript PoVs do
// rather than reading pre-built files from disk. It is a Go port of
// pov/sfnt-compound-dag/pov/make_dag_ttf.py and make_fatleaf_ttf.py, which need
// Python and fontTools; nothing here needs anything outside the standard library.
//
// The payload: glyph 0 is .notdef, glyph 1 is a leaf of `squares` disjoint squares,
// and glyphs 2..levels+1 are compound glyphs, each naming its predecessor `fanout`
// times. Naming the same child more than once is valid OpenType — it is how stacked
// diacritics work — so no cycle exists and cycle detection never fires. A renderer
// that expands the chain does fanout^levels leaf resolutions from a file that grows
// by about 8 bytes per additional component.
package ttfgen

import (
	"encoding/binary"
	"sort"
)

// Font parameters. Levels is the DAG's depth, Fanout the number of times each
// compound glyph names its child, and Squares the number of 4-point contours in the
// leaf — the factor sfnt's compound guards do not bound.
type Font struct {
	Fanout  int
	Levels  int
	Squares int
}

// Segments is the number of path segments a renderer produces for the top glyph:
// each square decodes to a MoveTo, three LineTos and a ClosePath.
func (f Font) Segments() int {
	return f.Expansions() * f.Squares * 5
}

// Expansions is the number of times the leaf is resolved: fanout^levels.
func (f Font) Expansions() int {
	n := 1
	for i := 0; i < f.Levels; i++ {
		n *= f.Fanout
	}
	return n
}

// DAG builds the font. The top compound glyph is mapped to 'A' and the leaf to 'B',
// so a consumer reaches the whole chain through one GlyphIndex('A') + LoadGlyph.
func DAG(fanout, levels, squares int) []byte {
	if fanout < 1 {
		fanout = 1
	}
	if levels < 1 {
		levels = 1
	}
	if squares < 1 {
		squares = 1
	}
	f := Font{Fanout: fanout, Levels: levels, Squares: squares}

	numGlyphs := levels + 2 // .notdef, leaf, level1..levelL
	top := uint16(levels + 1)

	glyf, loca := buildGlyf(f)
	tables := map[string][]byte{
		"head": buildHead(f),
		"hhea": buildHhea(numGlyphs),
		"maxp": buildMaxp(f, numGlyphs),
		"hmtx": buildHmtx(numGlyphs),
		"cmap": buildCmap(top, 1),
		"loca": loca,
		"glyf": glyf,
		"name": {0, 0, 0, 0, 0, 6}, // format 0, zero records, strings start at 6
		"post": buildPost(),
		"OS/2": buildOS2(),
	}
	return assemble(tables)
}

// ---------------------------------------------------------------------------- glyf

const (
	argsAreWords    = 0x0001
	argsAreXY       = 0x0002
	moreComponents  = 0x0020
	onCurvePoint    = 0x01
	squareSide      = 8
	squarePitch     = 12
	squaresPerRow   = 64
	componentStride = 10 // x offset between a compound glyph's components
)

// buildGlyf lays out every glyph and the long-format loca index over them. Each
// entry is padded to four bytes, which loca's offsets absorb.
func buildGlyf(f Font) (glyf, loca []byte) {
	entries := [][]byte{
		nil,     // .notdef: no contours, so a zero-length entry
		leaf(f), // glyph 1
	}
	for lvl := 1; lvl <= f.Levels; lvl++ {
		child := uint16(1) // level 1 names the leaf
		if lvl > 1 {
			child = uint16(lvl) // level n names level n-1, which is glyph n
		}
		entries = append(entries, compound(f.Fanout, child))
	}

	var off uint32
	for _, e := range entries {
		loca = be32(loca, off)
		glyf = append(glyf, e...)
		for len(glyf)%4 != 0 {
			glyf = append(glyf, 0)
		}
		off = uint32(len(glyf))
	}
	loca = be32(loca, off) // loca holds numGlyphs+1 offsets
	return glyf, loca
}

// leaf is a simple glyph of `squares` disjoint 8x8 squares laid out in rows. Every
// point is on-curve and every coordinate is a 16-bit delta — larger than the
// shortest possible encoding, and far simpler to be sure of.
func leaf(f Font) []byte {
	n := f.Squares
	pts := make([][2]int16, 0, 4*n)
	var xMax, yMax int16
	for i := 0; i < n; i++ {
		x := int16((i % squaresPerRow) * squarePitch)
		y := int16((i / squaresPerRow) * squarePitch)
		pts = append(pts,
			[2]int16{x, y},
			[2]int16{x + squareSide, y},
			[2]int16{x + squareSide, y + squareSide},
			[2]int16{x, y + squareSide})
		if x+squareSide > xMax {
			xMax = x + squareSide
		}
		if y+squareSide > yMax {
			yMax = y + squareSide
		}
	}

	var b []byte
	b = be16(b, uint16(int16(n))) // numberOfContours
	b = be16(b, 0)                // xMin
	b = be16(b, 0)                // yMin
	b = be16(b, uint16(xMax))
	b = be16(b, uint16(yMax))
	for i := 1; i <= n; i++ {
		b = be16(b, uint16(4*i-1)) // endPtsOfContours
	}
	b = be16(b, 0) // instructionLength
	for range pts {
		b = append(b, onCurvePoint)
	}
	var prevX, prevY int16
	for _, p := range pts {
		b = be16(b, uint16(p[0]-prevX))
		prevX = p[0]
	}
	for _, p := range pts {
		b = be16(b, uint16(p[1]-prevY))
		prevY = p[1]
	}
	return b
}

// compound names `child` fanout times, offset along x so the components do not sit
// exactly on top of one another.
func compound(fanout int, child uint16) []byte {
	var b []byte
	b = be16(b, s16(-1)) // numberOfContours < 0 marks a compound glyph
	b = be16(b, 0)       // xMin
	b = be16(b, 0)       // yMin
	b = be16(b, uint16(int16(squareSide+(fanout-1)*componentStride)))
	b = be16(b, uint16(int16(squareSide)))
	for i := 0; i < fanout; i++ {
		flags := uint16(argsAreWords | argsAreXY)
		if i < fanout-1 {
			flags |= moreComponents
		}
		b = be16(b, flags)
		b = be16(b, child)
		b = be16(b, uint16(int16(i*componentStride))) // x offset
		b = be16(b, 0)                                // y offset
	}
	return b
}

// ------------------------------------------------------------------- other tables

func buildHead(f Font) []byte {
	var b []byte
	b = be32(b, 0x00010000) // version
	b = be32(b, 0x00010000) // fontRevision
	b = be32(b, 0)          // checkSumAdjustment, patched in assemble
	b = be32(b, 0x5F0F3CF5) // magicNumber
	b = be16(b, 0x0003)     // flags
	b = be16(b, 1000)       // unitsPerEm
	b = be32(b, 0)          // created  (LONGDATETIME, epoch 1904)
	b = be32(b, 0)
	b = be32(b, 0) // modified
	b = be32(b, 0)
	b = be16(b, 0) // xMin
	b = be16(b, 0) // yMin
	b = be16(b, uint16(int16(squareSide+(f.Fanout-1)*componentStride)))
	b = be16(b, uint16(int16(squareSide)))
	b = be16(b, 0) // macStyle
	b = be16(b, 3) // lowestRecPPEM
	b = be16(b, 2) // fontDirectionHint
	b = be16(b, 1) // indexToLocFormat: long, so loca is uint32
	b = be16(b, 0) // glyphDataFormat
	return b
}

func buildHhea(numGlyphs int) []byte {
	var b []byte
	b = be32(b, 0x00010000)
	b = be16(b, 800)       // ascender
	b = be16(b, s16(-200)) // descender
	b = be16(b, 0)         // lineGap
	b = be16(b, 1000)      // advanceWidthMax
	b = be16(b, 0)         // minLeftSideBearing
	b = be16(b, 0)         // minRightSideBearing
	b = be16(b, 1000)      // xMaxExtent
	b = be16(b, 1)         // caretSlopeRise
	b = be16(b, 0)         // caretSlopeRun
	b = be16(b, 0)         // caretOffset
	b = be16(b, 0)         // reserved x4
	b = be16(b, 0)
	b = be16(b, 0)
	b = be16(b, 0)
	b = be16(b, 0)                 // metricDataFormat
	b = be16(b, uint16(numGlyphs)) // numberOfHMetrics
	return b
}

func buildMaxp(f Font, numGlyphs int) []byte {
	// maxCompositePoints and maxCompositeContours are the true expanded counts,
	// which overflow uint16 for anything interesting. fontTools clamps them and so
	// do we: the field is advisory, and no consumer here allocates from it.
	var b []byte
	b = be32(b, 0x00010000)
	b = be16(b, uint16(numGlyphs))
	b = be16(b, uint16(clamp(4*f.Squares))) // maxPoints
	b = be16(b, uint16(clamp(f.Squares)))   // maxContours
	b = be16(b, 0xFFFF)                     // maxCompositePoints (clamped)
	b = be16(b, 0xFFFF)                     // maxCompositeContours (clamped)
	b = be16(b, 2)                          // maxZones
	b = be16(b, 0)                          // maxTwilightPoints
	b = be16(b, 0)                          // maxStorage
	b = be16(b, 0)                          // maxFunctionDefs
	b = be16(b, 0)                          // maxInstructionDefs
	b = be16(b, 0)                          // maxStackElements
	b = be16(b, 0)                          // maxSizeOfInstructions
	b = be16(b, uint16(clamp(f.Fanout)))    // maxComponentElements
	b = be16(b, uint16(clamp(f.Levels)))    // maxComponentDepth
	return b
}

func buildHmtx(numGlyphs int) []byte {
	var b []byte
	for i := 0; i < numGlyphs; i++ {
		b = be16(b, 1000) // advanceWidth
		b = be16(b, 0)    // leftSideBearing
	}
	return b
}

// buildCmap maps 'A' to the top compound glyph and 'B' to the leaf, in a
// two-segment format 4 subtable under a (3,1) encoding record.
func buildCmap(top, leafGlyph uint16) []byte {
	var sub []byte
	sub = be16(sub, 4)  // format
	sub = be16(sub, 32) // length, filled in below
	sub = be16(sub, 0)  // language
	sub = be16(sub, 4)  // segCountX2 (2 segments)
	sub = be16(sub, 4)  // searchRange
	sub = be16(sub, 1)  // entrySelector
	sub = be16(sub, 0)  // rangeShift
	sub = be16(sub, 'B')
	sub = be16(sub, 0xFFFF) // endCode
	sub = be16(sub, 0)      // reservedPad
	sub = be16(sub, 'A')
	sub = be16(sub, 0xFFFF) // startCode
	sub = be16(sub, 0)
	sub = be16(sub, 1) // idDelta
	// idRangeOffset[0] counts bytes from its own address to glyphIdArray[0]: the
	// two-entry idRangeOffset array is 4 bytes wide.
	sub = be16(sub, 4)
	sub = be16(sub, 0)
	sub = be16(sub, top)       // glyphIdArray: 'A'
	sub = be16(sub, leafGlyph) // glyphIdArray: 'B'
	binary.BigEndian.PutUint16(sub[2:], uint16(len(sub)))

	var b []byte
	b = be16(b, 0) // version
	b = be16(b, 1) // numTables
	b = be16(b, 3) // platformID: Windows
	b = be16(b, 1) // encodingID: Unicode BMP
	b = be32(b, 12)
	return append(b, sub...)
}

func buildPost() []byte {
	var b []byte
	b = be32(b, 0x00030000) // version 3.0: no glyph names
	b = be32(b, 0)          // italicAngle
	b = be16(b, s16(-100))  // underlinePosition
	b = be16(b, 50)         // underlineThickness
	for i := 0; i < 5; i++ {
		b = be32(b, 0)
	}
	return b
}

func buildOS2() []byte {
	b := make([]byte, 96)                         // version 4, all-zero apart from the fields below
	binary.BigEndian.PutUint16(b[0:], 4)          // version
	binary.BigEndian.PutUint16(b[4:], 400)        // usWeightClass
	binary.BigEndian.PutUint16(b[6:], 5)          // usWidthClass
	copy(b[58:], "NONE")                          // achVendID
	binary.BigEndian.PutUint16(b[64:], 0x40)      // fsSelection: REGULAR
	binary.BigEndian.PutUint16(b[66:], 'A')       // usFirstCharIndex
	binary.BigEndian.PutUint16(b[68:], 'B')       // usLastCharIndex
	binary.BigEndian.PutUint16(b[70:], 800)       // sTypoAscender
	binary.BigEndian.PutUint16(b[72:], s16(-200)) // sTypoDescender
	binary.BigEndian.PutUint16(b[76:], 800)       // usWinAscent
	binary.BigEndian.PutUint16(b[78:], 200)       // usWinDescent
	return b
}

// -------------------------------------------------------------------- container

// assemble writes the table directory and the tables, four-byte aligned, then
// patches head.checkSumAdjustment with the whole-file checksum.
func assemble(tables map[string][]byte) []byte {
	tags := make([]string, 0, len(tables))
	for t := range tables {
		tags = append(tags, t)
	}
	sort.Strings(tags) // the directory must be sorted by tag

	n := len(tags)
	entrySelector := 0
	for 1<<(entrySelector+1) <= n {
		entrySelector++
	}
	searchRange := 16 * (1 << entrySelector)

	var out []byte
	out = be32(out, 0x00010000) // sfntVersion: TrueType outlines
	out = be16(out, uint16(n))
	out = be16(out, uint16(searchRange))
	out = be16(out, uint16(entrySelector))
	out = be16(out, uint16(16*n-searchRange))

	offset := 12 + 16*n
	dirAt := make(map[string]int, n)
	for _, tag := range tags {
		dirAt[tag] = len(out)
		out = append(out, tag...)
		out = be32(out, checksum(tables[tag]))
		out = be32(out, uint32(offset))
		out = be32(out, uint32(len(tables[tag])))
		offset += align4(len(tables[tag]))
	}
	headAt := 0
	for _, tag := range tags {
		if tag == "head" {
			headAt = len(out)
		}
		out = append(out, tables[tag]...)
		for len(out)%4 != 0 {
			out = append(out, 0)
		}
	}

	binary.BigEndian.PutUint32(out[headAt+8:], 0xB1B0AFBA-checksum(out))
	_ = dirAt
	return out
}

func checksum(b []byte) uint32 {
	var sum uint32
	for i := 0; i+3 < len(b); i += 4 {
		sum += binary.BigEndian.Uint32(b[i:])
	}
	if r := len(b) % 4; r != 0 { // the tail is padded with zeros
		var last [4]byte
		copy(last[:], b[len(b)-r:])
		sum += binary.BigEndian.Uint32(last[:])
	}
	return sum
}

func align4(n int) int { return (n + 3) &^ 3 }

func clamp(n int) int {
	if n > 0xFFFF || n < 0 {
		return 0xFFFF
	}
	return n
}

// s16 encodes a negative value as its two's-complement uint16. Written as a
// function because Go rejects uint16(int16(-1)) as a constant expression.
func s16(v int) uint16 { return uint16(int16(v)) }

func be16(b []byte, v uint16) []byte { return binary.BigEndian.AppendUint16(b, v) }
func be32(b []byte, v uint32) []byte { return binary.BigEndian.AppendUint32(b, v) }
