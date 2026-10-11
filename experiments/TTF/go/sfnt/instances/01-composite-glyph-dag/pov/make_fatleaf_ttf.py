"""
Variant of make_dag_ttf.py that parameterises the *leaf* glyph's point count.

make_dag_ttf.py uses a 4-point square as the leaf, which makes the total segment
count N^L * 5. sfnt's guards bound N and L (maxCompoundRecursionDepth=8,
maxCompoundStackSize=64 shared across the descent, so sum(N_i) <= 64 along a path),
which caps the expansion at 5,314,410 leaf resolutions.

Nothing in those guards constrains the leaf. The compound stack budget counts
*components*, not the points of a simple glyph, so the leaf's segment count is a
free multiplier on top of the capped expansion. The only limit on it is
maxGlyphDataLength = 64 KiB for a single glyph's data.

  total segments  =  N^L  *  segments(leaf)
                     ^^^^     ^^^^^^^^^^^^^
                     capped   not capped

Usage:  python3 make_fatleaf_ttf.py
"""
from fontTools.fontBuilder import FontBuilder
from fontTools.pens.ttGlyphPen import TTGlyphPen
from fontTools.ttLib.tables._g_l_y_f import Glyph as TTGlyph, GlyphComponent
import fontTools.ttLib.tables._g_l_y_f as glyf_mod
from fontTools.ttLib.tables import _m_a_x_p as maxp_mod
from fontTools.misc import sstruct
import os

def _clamped_maxp_compile(self, ttFont):
    """fontTools expands the whole composite tree to compute maxComposite*; the
    values overflow uint16 for large N^L. Clamp them so the file can be written."""
    # self.recalc() walks the entire expanded composite tree in Python, which is
    # itself O(N^L) — the same blow-up, in the font builder. Skip it and write
    # clamped values directly.
    for attr, val in (('maxPoints', 0xFFFF), ('maxContours', 0xFFFF),
                      ('maxCompositePoints', 0xFFFF), ('maxCompositeContours', 0xFFFF),
                      ('maxComponentElements', 0xFFFF), ('maxComponentDepth', 7),
                      ('maxZones', 1), ('maxTwilightPoints', 0), ('maxStorage', 0),
                      ('maxFunctionDefs', 0), ('maxInstructionDefs', 0),
                      ('maxStackElements', 0), ('maxSizeOfInstructions', 0)):
        setattr(self, attr, val)
    for attr in ('maxCompositePoints', 'maxCompositeContours'):
        if getattr(self, attr, 0) > 65535:
            setattr(self, attr, 65535)
    self.numGlyphs = len(ttFont.getGlyphOrder())
    if self.tableVersion != 0x00005000:
        self.tableVersion = 0x00010000
    data = sstruct.pack(maxp_mod.maxpFormat_0_5, self)
    if self.tableVersion == 0x00010000:
        data = data + sstruct.pack(maxp_mod.maxpFormat_1_0_add, self)
    return data


maxp_mod.table__m_a_x_p.compile = _clamped_maxp_compile


def build_fatleaf_ttf(N, L, leaf_squares, output_path):
    names = ['.notdef', 'leaf'] + [f'level{i}' for i in range(1, L + 1)]
    top = names[-1]

    fb = FontBuilder(1000, isTTF=True)
    fb.setupGlyphOrder(names)
    fb.setupCharacterMap({0x0041: top, 0x0042: 'leaf'})
    fb.setupHorizontalMetrics({n: (1000, 0) for n in names})

    glyphs = {}

    g_notdef = TTGlyph()
    g_notdef.numberOfContours = 0
    g_notdef.coordinates = glyf_mod.GlyphCoordinates([])
    g_notdef.flags = []
    g_notdef.endPtsOfContours = []
    g_notdef.xMin = g_notdef.yMin = g_notdef.xMax = g_notdef.yMax = 0
    glyphs['.notdef'] = g_notdef

    # leaf: many small disjoint squares. Each contour is 4 points and yields 5
    # segments (MoveTo + 3 LineTo + ClosePath) when sfnt decodes it.
    pen = TTGlyphPen(None)
    for i in range(leaf_squares):
        x = (i % 64) * 12
        y = (i // 64) * 12
        pen.moveTo((x, y))
        pen.lineTo((x + 8, y))
        pen.lineTo((x + 8, y + 8))
        pen.lineTo((x, y + 8))
        pen.closePath()
    glyphs['leaf'] = pen.glyph()

    for lvl in range(1, L + 1):
        child = 'leaf' if lvl == 1 else f'level{lvl - 1}'
        g = TTGlyph()
        g.numberOfContours = -1
        g.components = []
        for i in range(N):
            comp = GlyphComponent()
            comp.glyphName = child
            comp.flags = 0
            comp.x = i * 10
            comp.y = 0
            g.components.append(comp)
        g.xMin, g.yMin = 0, 0
        g.xMax, g.yMax = 1000, 1000
        glyphs[names[lvl + 1]] = g

    # fontTools recomputes composite bounding boxes by expanding the whole tree,
    # which is the same O(N^L) blow-up in Python. The composites carry explicit
    # bboxes above, so turn recalculation off.
    fb.font.recalcBBoxes = False
    fb.setupGlyf(glyphs)
    fb.setupHorizontalHeader(ascent=800, descent=-200)
    fb.setupNameTable({"familyName": "DagFatLeaf", "styleName": "Regular"})
    fb.setupOS2()
    fb.setupPost()
    fb.font.save(output_path)

    size = os.path.getsize(output_path)
    leaf_segs = leaf_squares * 5
    total = (N ** L) * leaf_segs
    print(f'N={N:2d} L={L} leaf_pts={leaf_squares*4:6d} '
          f'({leaf_segs:>7,} segs)  expansions={N**L:>10,}  '
          f'predicted_segments={total:>15,}  {size:>7} B  {output_path}')


if __name__ == '__main__':
    # ../input relative to THIS FILE, not to the caller's cwd, so the payloads land
    # in the instance's input/ whether this is run from pov/ or from the instance root.
    INPUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'input')
    os.makedirs(INPUT, exist_ok=True)
    # Hold the capped expansion modest and sweep the *uncapped* leaf, to show the
    # leaf is a free multiplier. Predicted memory is kept under ~1.5 GB.
    for squares in (1, 25, 100, 250, 500):
        build_fatleaf_ttf(9, 4, squares, os.path.join(INPUT, f'fat_N9_L4_S{squares}.ttf'))
    build_fatleaf_ttf(9, 5, 25, os.path.join(INPUT, 'fat_N9_L5_S25.ttf'))
    # Worst case within the guards: maximal expansion, maximal leaf.
    build_fatleaf_ttf(9, 7, 4000, os.path.join(INPUT, 'fat_N9_L7_S4000.ttf'))
