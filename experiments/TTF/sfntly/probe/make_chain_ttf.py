"""Linear composite chain: L composite glyphs, each naming exactly the next.

Fan-out N=1, so there is no combinatorial blow-up -- the only cost is recursion
DEPTH. Complementary to the dag_N*_L* family: those probe fan-out, this probes
depth, which is what a memoised visited-set closure is still exposed to.
"""
import os, sys
from fontTools.fontBuilder import FontBuilder
from fontTools.pens.ttGlyphPen import TTGlyphPen
from fontTools.ttLib.tables._g_l_y_f import Glyph as TTGlyph, GlyphComponent
import fontTools.ttLib.tables._g_l_y_f as glyf_mod


def build_chain_ttf(L, output_path):
    names = ['.notdef', 'leaf'] + [f'level{i}' for i in range(1, L + 1)]
    top = names[-1]

    fb = FontBuilder(1000, isTTF=True)
    fb.font.recalcBBoxes = False          # skip fontTools' own recursive maxp recalc
    fb.setupGlyphOrder(names)
    fb.setupCharacterMap({0x0041: top, 0x0042: 'leaf'})
    fb.setupHorizontalMetrics({n: (1000, 0) for n in names})

    glyphs = {}
    g = TTGlyph()
    g.numberOfContours = 0
    g.coordinates = glyf_mod.GlyphCoordinates([])
    g.flags, g.endPtsOfContours = [], []
    g.xMin = g.yMin = g.xMax = g.yMax = 0
    glyphs['.notdef'] = g

    pen = TTGlyphPen(None)
    pen.moveTo((0, 0)); pen.lineTo((200, 0)); pen.lineTo((200, 200)); pen.lineTo((0, 200))
    pen.closePath()
    leaf = pen.glyph()
    leaf.xMin, leaf.yMin, leaf.xMax, leaf.yMax = 0, 0, 200, 200
    glyphs['leaf'] = leaf

    for lvl in range(1, L + 1):
        child = 'leaf' if lvl == 1 else f'level{lvl - 1}'
        c = TTGlyph()
        c.numberOfContours = -1
        comp = GlyphComponent()
        comp.glyphName, comp.flags, comp.x, comp.y = child, 0, 0, 0
        c.components = [comp]
        c.xMin, c.yMin, c.xMax, c.yMax = 0, 0, 200, 200
        glyphs[f'level{lvl}'] = c

    fb.setupGlyf(glyphs, calcGlyphBounds=False)
    fb.setupHorizontalHeader(ascent=800, descent=-200)
    fb.setupNameTable({'familyName': f'Chain-L{L}', 'styleName': 'Regular'})
    fb.setupOS2(sTypoAscender=800, sTypoDescender=-200, sTypoLineGap=0,
                usWinAscent=800, usWinDescent=200)
    fb.setupPost(keepGlyphNames=False)
    fb.setupHead(unitsPerEm=1000)
    fb.font.save(output_path)
    print(f'L={L:>6}  {os.path.getsize(output_path):>8} B  {output_path}')


if __name__ == '__main__':
    os.makedirs('chain', exist_ok=True)
    for L in (500, 2000, 5000, 10000, 20000, 40000):
        build_chain_ttf(L, f'chain/chain_L{L}.ttf')
