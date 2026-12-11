<?php
declare(strict_types=1);

/**
 * Sweep driver for phpoffice/phpword 1.4.0 (.docx reader).
 *
 * Canonical OOXML/ODF shape menu:
 *   - depth : KEEP the existing driver's zip-bomb case (drivers/phpword/driver.php
 *             finding #18: word/document.xml member inflates past memory_limit ->
 *             uncatchable OOM). Helpers below are copied verbatim from that driver.
 *   - width : ADD `wide-rows` — a VALID .docx whose word/document.xml <w:body> holds
 *             n sibling <w:p> paragraphs. Reader\Word2007\Document::read iterates
 *             getElements('w:body/*') and calls readWPNode once per paragraph, so n
 *             paragraphs = n units of benign width actually walked by the reader.
 *
 * load entry (reused EXACTLY from drivers/phpword/driver.php):
 *   (new PhpOffice\PhpWord\Reader\Word2007())->load($path)
 */

require __DIR__ . '/../../drivers/phpword/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';

use PhpOffice\PhpWord\Reader\Word2007;

/* ---- shared zip builders (copied from drivers/phpword/driver.php) ----------- */

/** A stored (uncompressed) ZIP member. */
function store_member(string $name, string $data): array
{
    return ['name' => $name, 'comp' => $data, 'csize' => strlen($data),
        'usize' => strlen($data), 'crc' => crc32($data), 'method' => 0];
}

/** A deflated ZIP member whose uncompressed size is $uncompressed, built in chunks. */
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

/** Assemble members into a ZIP byte stream (no ZIP64; sizes stay < 4 GiB). */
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

/** The two fixed small parts every .docx package needs for the Word2007 reader. */
function docx_fixed_members(): array
{
    $rels = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        . '<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">'
        . '<Relationship Id="rId1" '
        . 'Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" '
        . 'Target="word/document.xml"/></Relationships>';
    $ct = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        . '<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">'
        . '<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>'
        . '<Default Extension="xml" ContentType="application/xml"/>'
        . '<Override PartName="/word/document.xml" '
        . 'ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>'
        . '</Types>';
    return [store_member('_rels/.rels', $rels), store_member('[Content_Types].xml', $ct)];
}

/* ---- depth (KEPT): word/document.xml inflates to n bytes -> OOM --------------- */
function build_docx_bomb(int $uncompressed): string
{
    $members = docx_fixed_members();
    $members[] = deflate_member_streaming('word/document.xml', $uncompressed);
    return assemble_zip($members);
}

/* ---- width (ADDED): a valid doc whose body has n <w:p> paragraphs ------------- */
function build_docx_wide(int $n): string
{
    $body = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        . '<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">'
        . '<w:body>'
        . str_repeat('<w:p><w:r><w:t>x</w:t></w:r></w:p>', $n)
        . '</w:body></w:document>';
    $members = docx_fixed_members();
    $members[] = store_member('word/document.xml', $body);
    return assemble_zip($members);
}

$load = function (string $zipBytes): void {
    $path = sys_get_temp_dir() . '/phpword_sweep.docx';
    file_put_contents($path, $zipBytes);
    (new Word2007())->load($path);
};

Harness::run([
    // KEEP: depth — deflate-bomb document.xml; OOM once n > ~128MB.
    'zipbomb_document' => [
        'gen'  => fn(int $n) => build_docx_bomb($n),
        'load' => $load,
    ],
    // ADD: width — a valid .docx whose body carries n benign paragraphs.
    'wide-rows' => [
        'gen'  => fn(int $n) => build_docx_wide($n),
        'load' => $load,
    ],
]);
