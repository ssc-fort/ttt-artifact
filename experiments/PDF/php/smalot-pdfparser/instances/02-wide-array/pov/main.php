<?php
declare(strict_types=1);
// smalot/pdfparser — canonical PDF shape menu (depth + width).
// Reuses the existing driver's load entry EXACTLY (drivers/smalot-pdfparser):
// (new Parser())->parseContent($s). Top-level containers are bounded by
// Config::getMaxNestingDepth(), so the nesting lives inside an uncompressed
// object stream (/Type /ObjStm): parseObject slices the sub-object out of the
// raw stream and hands it to Header::parse -> ElementStruct/ElementArray::parse,
// which carry NO depth counter. The same ObjStm envelope carries the width
// payload (one flat array) so it, too, is really parsed.
require __DIR__ . '/../../drivers/smalot-pdfparser/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';

use Smalot\PdfParser\Parser;

/**
 * Minimal PDF whose only in-use object is an uncompressed object stream
 * (/Type /ObjStm) containing one sub-object = $inner. parseObject routes
 * $inner through Header::parse.
 */
function build_pdf(string $inner): string
{
    $content = '3 0 ' . $inner;   // one index pair "3 0 " then the sub-object
    $len = strlen($content);

    $head = "%PDF-1.5\n";
    $obj = "1 0 obj\n"
         . "<< /Type /ObjStm /N 1 /First 4 /Length $len >>\n"
         . "stream\n" . $content . "\nendstream\nendobj\n";
    $objOffset = strlen($head);
    $body = $head . $obj;

    $xrefOffset = strlen($body);
    $xref = "xref\n0 2\n"
          . sprintf("%010d %05d f \n", 0, 65535)
          . sprintf("%010d %05d n \n", $objOffset, 0);
    $trailer = "trailer\n<< /Size 2 /Root 2 0 R >>\n";
    $tail = "startxref\n$xrefOffset\n%%EOF";

    return $body . $xref . $trailer . $tail;
}

$parse = fn(string $s) => (new Parser())->parseContent($s);

Harness::run([
    // depth: n-deep nested array inside the ObjStm -> ElementArray::parse recursion.
    'nested-array' => [
        'gen'  => fn(int $n) => build_pdf(str_repeat('[', $n) . '1' . str_repeat(']', $n)),
        'load' => $parse,
    ],
    // width: one flat PDF array of n elements inside the ObjStm (benign-intended;
    // valid and single-level, so every element is actually parsed).
    'wide-array' => [
        'gen'  => fn(int $n) => build_pdf('[' . str_repeat('1 ', $n) . ']'),
        'load' => $parse,
    ],
]);
