<?php
declare(strict_types=1);
// setasign/fpdi — canonical PDF shape menu (depth + width).
// Reuses the existing driver's load entry EXACTLY (drivers/fpdi/driver.php):
// PdfParser(StreamReader) -> PdfReader -> getPage(1), which resolves the page
// dict and parses its /MediaBox value via readValue. src/PdfParser has no depth
// counter, so a nested array recurses readValue/PdfArray::parse per level.
require __DIR__ . '/../../drivers/fpdi/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';

use setasign\Fpdi\PdfParser\StreamReader;
use setasign\Fpdi\PdfParser\PdfParser;
use setasign\Fpdi\PdfReader\PdfReader;

/** Minimal PDF: catalog(1) -> pages(2) -> page(3); the page's /MediaBox is $box. */
function build_pdf(string $box): string
{
    $objs = [
        1 => '<< /Type /Catalog /Pages 2 0 R >>',
        2 => '<< /Type /Pages /Kids [3 0 R] /Count 1 >>',
        3 => "<< /Type /Page /Parent 2 0 R /MediaBox $box >>",
    ];

    $body = "%PDF-1.5\n";
    $offsets = [];
    foreach ($objs as $num => $dict) {
        $offsets[$num] = strlen($body);
        $body .= "$num 0 obj\n$dict\nendobj\n";
    }

    $xrefOffset = strlen($body);
    $xref = "xref\n0 4\r\n" . sprintf("%010d %05d f\r\n", 0, 65535);
    for ($i = 1; $i <= 3; $i++) {
        $xref .= sprintf("%010d %05d n\r\n", $offsets[$i], 0);
    }
    $trailer = "trailer\n<< /Size 4 /Root 1 0 R >>\n";

    return $body . $xref . $trailer . "startxref\n$xrefOffset\n%%EOF\n";
}

$load = function (string $s): void {
    $parser = new PdfParser(StreamReader::createByString($s));
    $reader = new PdfReader($parser);   // builds CrossReference from the xref table
    $reader->getPage(1);                // getIndirectObject(page) -> readValue recursion
};

Harness::run([
    // depth: n-deep nested array as /MediaBox -> readValue/PdfArray::parse recursion.
    'nested-array' => [
        'gen'  => fn(int $n) => build_pdf(str_repeat('[', $n) . '0 0 1 1' . str_repeat(']', $n)),
        'load' => $load,
    ],
    // width: one flat PDF array of n elements as /MediaBox (benign-intended; valid,
    // single-level, so it is actually processed rather than rejected).
    'wide-array' => [
        'gen'  => fn(int $n) => build_pdf('[' . str_repeat('0 ', $n) . ']'),
        'load' => $load,
    ],
]);
