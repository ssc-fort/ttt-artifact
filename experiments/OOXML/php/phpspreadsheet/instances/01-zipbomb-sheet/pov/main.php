<?php
declare(strict_types=1);

/**
 * Sweep driver for phpoffice/phpspreadsheet 5.12.0 (.xlsx reader).
 *
 * NOTE ON PROVENANCE: unlike phpword / phppresentation, phpspreadsheet has NO
 * existing driver under drivers/phpspreadsheet/ — only the installed vendor
 * (drivers/phpspreadsheet/vendor) and composer files. Its triaged finding
 * (analysis/.../FINDINGS.md CYCLE #64) is a STACK OVERFLOW in the legacy binary
 * .xls Escher reader (OLE compound file, not zip+xml) — out of scope for this
 * OOXML/ODF zip+xml sweep and not synthesizable with the shared zip helper. So
 * there is no pre-existing zip+xml depth case to "keep"; the cases below are
 * built from the same shared zip helper the sibling office drivers use.
 *
 * Canonical OOXML/ODF shape menu (xlsx):
 *   - depth : `zipbomb-sheet` — a valid xlsx whose xl/worksheets/sheet1.xml member
 *             is a deflate bomb. FINDINGS: the Xlsx reader's getFromZipArchive()
 *             enforces `statName(size) > maxLength (= memory_limit/4)` and throws
 *             "expands to N bytes, over the limit" (Xlsx.php:550). So this is a
 *             BOUNDED/guarded case (escalating `domain`), mirroring the sibling
 *             drivers' zip-bomb depth probe; it documents the guard rather than
 *             expecting a crash.
 *   - width : `wide-rows` — a valid xlsx whose single worksheet's <sheetData> has n
 *             <row> elements, each with one inlineStr <c>. The reader loops
 *             `foreach ($xmlSheetNS->sheetData->row as $row) foreach ($row->c ...)`
 *             (Xlsx.php:2116) and parseRichText($c->is) per inline cell, so n rows =
 *             n units of benign width actually walked by the reader.
 *
 * load entry (the documented reader entry; FINDINGS "Entry call"):
 *   (new PhpOffice\PhpSpreadsheet\Reader\Xlsx())->load($path)
 */

require __DIR__ . '/../../drivers/phpspreadsheet/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';

use PhpOffice\PhpSpreadsheet\Reader\Xlsx;

/* ---- shared zip builders (same idiom as the sibling office drivers) ----------- */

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

/** The fixed small parts a minimal .xlsx needs for the Xlsx reader (no $sheetXml). */
function xlsx_fixed_members(): array
{
    $NS_REL = 'http://schemas.openxmlformats.org/package/2006/relationships';
    $NS_MAIN = 'http://schemas.openxmlformats.org/spreadsheetml/2006/main';
    $NS_OFFDOC = 'http://schemas.openxmlformats.org/officeDocument/2006/relationships';

    $ct = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        . '<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">'
        . '<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>'
        . '<Default Extension="xml" ContentType="application/xml"/>'
        . '<Override PartName="/xl/workbook.xml" '
        . 'ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>'
        . '<Override PartName="/xl/worksheets/sheet1.xml" '
        . 'ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>'
        . '</Types>';

    $rels = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        . '<Relationships xmlns="' . $NS_REL . '">'
        . '<Relationship Id="rId1" Type="' . $NS_OFFDOC . '/officeDocument" '
        . 'Target="xl/workbook.xml"/></Relationships>';

    $workbook = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        . '<workbook xmlns="' . $NS_MAIN . '" xmlns:r="' . $NS_OFFDOC . '">'
        . '<sheets><sheet name="Sheet1" sheetId="1" r:id="rId1"/></sheets></workbook>';

    $wbRels = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        . '<Relationships xmlns="' . $NS_REL . '">'
        . '<Relationship Id="rId1" Type="' . $NS_OFFDOC . '/worksheet" '
        . 'Target="worksheets/sheet1.xml"/></Relationships>';

    return [
        store_member('[Content_Types].xml', $ct),
        store_member('_rels/.rels', $rels),
        store_member('xl/workbook.xml', $workbook),
        store_member('xl/_rels/workbook.xml.rels', $wbRels),
    ];
}

/* ---- depth (guard probe): bomb worksheet -> maxLength throw (bounded) ---------- */
function build_xlsx_bomb(int $uncompressed): string
{
    $members = xlsx_fixed_members();
    $members[] = deflate_member_streaming('xl/worksheets/sheet1.xml', $uncompressed);
    return assemble_zip($members);
}

/* ---- width: a valid worksheet with n inlineStr rows --------------------------- */
function build_xlsx_wide(int $n): string
{
    $NS_MAIN = 'http://schemas.openxmlformats.org/spreadsheetml/2006/main';
    $rows = '';
    for ($i = 1; $i <= $n; $i++) {
        $rows .= '<row r="' . $i . '"><c r="A' . $i . '" t="inlineStr"><is><t>x</t></is></c></row>';
    }
    $sheet = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        . '<worksheet xmlns="' . $NS_MAIN . '"><sheetData>' . $rows . '</sheetData></worksheet>';

    $members = xlsx_fixed_members();
    $members[] = store_member('xl/worksheets/sheet1.xml', $sheet);
    return assemble_zip($members);
}

$load = function (string $zipBytes): void {
    $path = sys_get_temp_dir() . '/phpspreadsheet_sweep.xlsx';
    file_put_contents($path, $zipBytes);
    (new Xlsx())->load($path);
};

Harness::run([
    // depth (guard probe) — deflate-bomb worksheet; reader's maxLength check throws
    // "expands to N bytes, over the limit" => bounded/domain, not a crash.
    'zipbomb-sheet' => [
        'gen'  => fn(int $n) => build_xlsx_bomb($n),
        'load' => $load,
    ],
    // width — a valid worksheet whose sheetData carries n benign inlineStr rows.
    'wide-rows' => [
        'gen'  => fn(int $n) => build_xlsx_wide($n),
        'load' => $load,
    ],
]);
