<?php
declare(strict_types=1);
// Sweep driver for phpseclib/phpseclib (ASN.1 BER/DER): depth + width + declared-length.
// NEVER-RUN loader: no vendor. Manual PSR-4 autoloader from the package's
// composer.json ("autoload":{"psr-4":{"phpseclib4\\":"phpseclib/"}}). decodeBER
// pulls phpseclib4\File\ASN1\{Constructed,Element,...} and the NULL/SEQUENCE Types
// lazily; the single-prefix autoloader resolves them all. Running on PHP 8.1+ the
// symfony/polyfill-php82 and paragonie deps are not needed for the decodeBER path
// (Strings is only touched by encode/time helpers, never reached by these inputs).
$root = __DIR__ . '/../../../packages/phpseclib-phpseclib-4.0.4';
spl_autoload_register(function (string $c) use ($root): void {
    foreach ([['phpseclib4\\', '/phpseclib/']] as [$pfx, $dir]) {
        if (str_starts_with($c, $pfx)) {
            $f = $root . $dir . str_replace('\\', '/', substr($c, strlen($pfx))) . '.php';
            if (is_file($f)) { require $f; }
        }
    }
});
require __DIR__ . '/../../harness_rt.php';

use phpseclib4\File\ASN1;

/** Minimal DER length octets: short form < 128, else long form. */
function der_len(int $len): string
{
    if ($len < 0x80) { return chr($len); }
    $bytes = '';
    for ($v = $len; $v > 0; $v >>= 8) { $bytes = chr($v & 0xff) . $bytes; }
    return chr(0x80 | strlen($bytes)) . $bytes;
}

// Entry (ASN1.php:335): ASN1::decodeBER(string $encoded): array — static, by value.
// decodeBER -> Constructed recurses one PHP frame per nested SEQUENCE child.
$decode = function (string $s): void { ASN1::decodeBER($s); };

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
