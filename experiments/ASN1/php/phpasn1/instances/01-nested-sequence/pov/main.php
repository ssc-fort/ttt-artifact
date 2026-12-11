<?php
declare(strict_types=1);
// Sweep driver for fgrosse/phpasn1 (ASN.1 DER): canonical shapes depth + width + declared-length.
// Reuses the existing driver's vendor + entry (drivers/phpasn1/driver.php).
// Entry (ASNObject.php:204): ASNObject::fromBinary(&$binaryData) — by reference,
// so the payload must be assigned to a variable first.
// NOTE: fgrosse does NOT support indefinite length, so nesting uses DEFINITE-length
// SEQUENCEs with exact length octets (matching the existing driver).
require __DIR__ . '/../../drivers/phpasn1/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';

use FG\ASN1\ASNObject;

/** Minimal DER length octets: short form < 128, else long form. */
function der_len(int $len): string
{
    if ($len < 0x80) { return chr($len); }
    $bytes = '';
    for ($v = $len; $v > 0; $v >>= 8) { $bytes = chr($v & 0xff) . $bytes; }
    return chr(0x80 | strlen($bytes)) . $bytes;
}

$decode = function (string $s): void {
    $data = $s;                    // by-ref param: must be a variable
    ASNObject::fromBinary($data);
};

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
