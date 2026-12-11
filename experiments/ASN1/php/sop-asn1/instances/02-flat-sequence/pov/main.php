<?php
declare(strict_types=1);
// Sweep driver for sop/asn1 (ASN.1 DER/BER): canonical shapes depth + width + declared-length.
// Reuses the existing driver's vendor + entry (drivers/sop-asn1/driver.php).
// Entry (Element.php:201): Element::fromDER(string $data) — by value.
require __DIR__ . '/../../drivers/sop-asn1/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';

use Sop\ASN1\Element;

/** Minimal DER length octets: short form < 128, else long form. */
function der_len(int $len): string
{
    if ($len < 0x80) { return chr($len); }
    $bytes = '';
    for ($v = $len; $v > 0; $v >>= 8) { $bytes = chr($v & 0xff) . $bytes; }
    return chr(0x80 | strlen($bytes)) . $bytes;
}

$decode = fn(string $s) => Element::fromDER($s);

Harness::run([
    // depth: n nested definite-length SEQUENCEs (0x30 LEN) around a NULL leaf (0x05 0x00).
    'nested-sequence' => [
        'gen'  => function (int $n): string {
            $payload = "\x05\x00";
            for ($i = 0; $i < $n; $i++) {
                $payload = "\x30" . der_len(strlen($payload)) . $payload;
            }
            return $payload;
        },
        'load' => $decode,
    ],
    // width: one SEQUENCE containing n NULL elements — flat, fully valid.
    'flat-sequence' => [
        'gen'  => function (int $n): string {
            $content = str_repeat("\x05\x00", $n);
            return "\x30" . der_len(strlen($content)) . $content;
        },
        'load' => $decode,
    ],
    // declared-length: a SEQUENCE whose long-form length header claims a huge size
    // (2^50) but only a handful of content bytes follow.
    'big-length' => [
        'gen'  => fn(int $n) => "\x30" . der_len(1 << 50) . str_repeat("\x05\x00", min($n, 8)),
        'load' => $decode,
    ],
]);
