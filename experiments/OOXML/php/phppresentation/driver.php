<?php
declare(strict_types=1);

/**
 * Sweep driver for phpoffice/phppresentation 1.2.0 (.pptx reader).
 *
 * Canonical OOXML/ODF shape menu:
 *   - depth : KEEP the existing driver's zip-bomb case (drivers/phppresentation/driver.php
 *             finding #11: ppt/presentation.xml member inflates past memory_limit ->
 *             uncatchable OOM). Helpers below are copied verbatim from that driver.
 *   - width : ADD `wide-shapes` — a VALID .pptx with ONE slide whose spTree holds n
 *             sibling <p:sp> shapes. Reader\PowerPoint2007::loadSlide reads
 *             getElements('/p:sld/p:cSld/p:spTree/*') and loadSlideShapes dispatches each
 *             <p:sp> to loadShapeRichText (createRichTextShape), so n shapes = n units of
 *             benign width actually walked by the reader.
 *
 *             Only a single slide + its rels are needed: presentation.xml deliberately
 *             omits <p:sldMasterIdLst>, so loadMasterSlides finds nothing and no
 *             master/layout/theme parts are required (the layout lookup in loadSlide
 *             simply finds no matching layout and is skipped — no throw). This stays
 *             within the existing zip helper: the package is just more <p:sp> siblings
 *             in one valid slide part, not a hand-forged master/layout/theme graph.
 *
 * load entry (reused EXACTLY from drivers/phppresentation/driver.php):
 *   (new PhpOffice\PhpPresentation\Reader\PowerPoint2007())->load($path)
 */

require __DIR__ . '/../../drivers/phppresentation/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';

use PhpOffice\PhpPresentation\Reader\PowerPoint2007;

/* ---- shared zip builders (copied from drivers/phppresentation/driver.php) ----- */

function store_member(string $name, string $data): array
{
    return ['name' => $name, 'comp' => $data, 'csize' => strlen($data),
        'usize' => strlen($data), 'crc' => crc32($data), 'method' => 0];
}

function deflate_member_streaming(string $name, int $uncompressed): array
{
    $ctx = deflate_init(ZLIB_ENCODING_RAW, ['level' => 9]);
    $crc = hash_init('crc32b');
    $comp = '';
    $chunkSize = 1 << 16;
    $chunk = str_repeat('A', $chunkSize);
    $remaining = $uncompressed;
    while ($remaining > 0) {
        $piece = $remaining >= $chunkSize ? $chunk : str_repeat('A', $remaining);
        hash_update($crc, $piece);
        $comp .= deflate_add($ctx, $piece, ZLIB_NO_FLUSH);
        $remaining -= strlen($piece);
    }
    $comp .= deflate_add($ctx, '', ZLIB_FINISH);
    return ['name' => $name, 'comp' => $comp, 'csize' => strlen($comp),
        'usize' => $uncompressed, 'crc' => hexdec(hash_final($crc)), 'method' => 8];
}

function assemble_zip(array $members): string
{
    $out = '';
    $central = '';
    $offset = 0;
    foreach ($members as $m) {
        $name = $m['name'];
        $local = pack('V', 0x04034b50) . pack('v', 20) . pack('v', 0)
            . pack('v', $m['method']) . pack('v', 0) . pack('v', 0x21)
            . pack('V', $m['crc']) . pack('V', $m['csize']) . pack('V', $m['usize'])
            . pack('v', strlen($name)) . pack('v', 0) . $name;
        $out .= $local . $m['comp'];
        $central .= pack('V', 0x02014b50) . pack('v', 20) . pack('v', 20) . pack('v', 0)
            . pack('v', $m['method']) . pack('v', 0) . pack('v', 0x21)
            . pack('V', $m['crc']) . pack('V', $m['csize']) . pack('V', $m['usize'])
            . pack('v', strlen($name)) . pack('v', 0) . pack('v', 0) . pack('v', 0)
            . pack('v', 0) . pack('V', 0) . pack('V', $offset) . $name;
        $offset += strlen($local) + strlen($m['comp']);
    }
    $eocd = pack('V', 0x06054b50) . pack('v', 0) . pack('v', 0)
        . pack('v', count($members)) . pack('v', count($members))
        . pack('V', strlen($central)) . pack('V', $offset) . pack('v', 0);
    return $out . $central . $eocd;
}

/* ---- depth (KEPT): ppt/presentation.xml inflates to n bytes -> OOM ------------- */
function build_pptx_bomb(int $uncompressed): string
{
    $ct = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        . '<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">'
        . '<Default Extension="xml" ContentType="application/xml"/>'
        . '<Override PartName="/ppt/presentation.xml" '
        . 'ContentType="application/vnd.openxmlformats-officedocument.presentationml.presentation.main+xml"/>'
        . '</Types>';
    return assemble_zip([
        store_member('[Content_Types].xml', $ct),
        deflate_member_streaming('ppt/presentation.xml', $uncompressed),
    ]);
}

/* ---- width (ADDED): one valid slide whose spTree has n <p:sp> shapes ----------- */
function build_pptx_wide(int $n): string
{
    $NS_P = 'http://schemas.openxmlformats.org/presentationml/2006/main';
    $NS_A = 'http://schemas.openxmlformats.org/drawingml/2006/main';
    $NS_R = 'http://schemas.openxmlformats.org/officeDocument/2006/relationships';

    $ct = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        . '<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">'
        . '<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>'
        . '<Default Extension="xml" ContentType="application/xml"/>'
        . '<Override PartName="/ppt/presentation.xml" '
        . 'ContentType="application/vnd.openxmlformats-officedocument.presentationml.presentation.main+xml"/>'
        . '<Override PartName="/ppt/slides/slide1.xml" '
        . 'ContentType="application/vnd.openxmlformats-officedocument.presentationml.slide+xml"/>'
        . '</Types>';

    // presentation.xml: one slide, NO sldMasterIdLst (so no master/layout required).
    $presentation = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        . '<p:presentation xmlns:p="' . $NS_P . '" xmlns:r="' . $NS_R . '">'
        . '<p:sldIdLst><p:sldId id="256" r:id="rId1"/></p:sldIdLst>'
        . '</p:presentation>';

    $presRels = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        . '<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">'
        . '<Relationship Id="rId1" '
        . 'Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slide" '
        . 'Target="slides/slide1.xml"/></Relationships>';

    // One shape: minimal <p:sp> with a text body. All sub-elements are optional for
    // the reader (each is guarded by instanceof DOMElement), so this is the smallest
    // shape loadShapeRichText accepts.
    $shape = '<p:sp><p:nvSpPr><p:cNvPr id="0" name="s"/><p:cNvSpPr/><p:nvPr/></p:nvSpPr>'
        . '<p:spPr/><p:txBody><a:bodyPr/><a:p><a:r><a:t>x</a:t></a:r></a:p></p:txBody></p:sp>';

    $slide = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        . '<p:sld xmlns:p="' . $NS_P . '" xmlns:a="' . $NS_A . '" xmlns:r="' . $NS_R . '">'
        . '<p:cSld><p:spTree>'
        . str_repeat($shape, $n)
        . '</p:spTree></p:cSld></p:sld>';

    // Slide rels: one slideLayout entry so arrayRels[slideRels] is populated (the
    // layout part itself is absent, so the reader's lookup simply finds no match).
    $slideRels = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        . '<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">'
        . '<Relationship Id="rId1" '
        . 'Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout" '
        . 'Target="../slideLayouts/slideLayout1.xml"/></Relationships>';

    return assemble_zip([
        store_member('[Content_Types].xml', $ct),
        store_member('ppt/presentation.xml', $presentation),
        store_member('ppt/_rels/presentation.xml.rels', $presRels),
        store_member('ppt/slides/slide1.xml', $slide),
        store_member('ppt/slides/_rels/slide1.xml.rels', $slideRels),
    ]);
}

$load = function (string $zipBytes): void {
    $path = sys_get_temp_dir() . '/phppresentation_sweep.pptx';
    file_put_contents($path, $zipBytes);
    (new PowerPoint2007())->load($path);
};

Harness::run([
    // KEEP: depth — deflate-bomb presentation.xml; OOM once n > ~128MB.
    'zipbomb_presentation' => [
        'gen'  => fn(int $n) => build_pptx_bomb($n),
        'load' => $load,
    ],
    // ADD: width — one valid slide carrying n benign <p:sp> shapes.
    'wide-shapes' => [
        'gen'  => fn(int $n) => build_pptx_wide($n),
        'load' => $load,
    ],
]);
