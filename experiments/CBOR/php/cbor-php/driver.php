<?php
declare(strict_types=1);

/**
 * Sweep driver for spomky-labs/cbor-php (NEVER-RUN: no existing driver).
 *
 * Package: php/packages/spomky-labs-cbor-php-3.4.2 (psr-4 "CBOR\" => "src/").
 * A manual PSR-4 autoloader is wired up below; no transitive deps are needed to
 * decode these payloads — brick/math is only touched for Big-Number tags (2/3,
 * absent here; Utils::binToInt handles our <=8-byte lengths without it) and
 * symfony/polyfill-php81 only backfills functions that PHP 8.2+ already provides.
 *
 * Entry: \CBOR\Decoder::create()->decode(new \CBOR\StringStream($bytes))
 *   -> Decoder::process(), which recurses one frame per nesting level
 *   (process($stream, false, $depth + 1)) with a maxDepth default of 1000.
 *
 * CBOR byte generators reused from php/harness/sweep-drivers/2tvenom/driver.php.
 * Shapes: nested-array (depth) + flat-array (width) + big-length-string (declared length).
 */

$root = __DIR__ . '/../../../packages/spomky-labs-cbor-php-3.4.2';
spl_autoload_register(function (string $c) use ($root): void {
    foreach ([['CBOR\\', 'src/']] as [$pfx, $dir]) {
        if (str_starts_with($c, $pfx)) {
            $f = "$root/$dir" . str_replace('\\', '/', substr($c, strlen($pfx))) . '.php';
            if (is_file($f)) { require $f; }
        }
    }
});

require __DIR__ . '/../../harness_rt.php';

use CBOR\Decoder;
use CBOR\StringStream;

$decode = function (string $s): void {
    Decoder::create()->decode(new StringStream($s));
};

Harness::run([
    // depth: n nested 1-element arrays (0x81 = array of 1), terminal 0x00.
    'nested-array' => [
        'gen'  => fn(int $n) => str_repeat("\x81", $n) . "\x00",
        'load' => $decode,
    ],
    // width: one array of n small ints. 0x9a = major type 4, 4-byte count, then n*0x00.
    'flat-array' => [
        'gen'  => fn(int $n): string => "\x9a" . pack('N', $n) . str_repeat("\x00", $n),
        'load' => $decode,
    ],
    // declared length: byte string (0x5b, 8-byte length) claiming 2^50 bytes, few bytes supplied.
    'big-length-string' => [
        'gen'  => fn(int $n): string => "\x5b" . pack('J', 1 << 50) . str_repeat('A', min($n, 1024)),
        'load' => $decode,
    ],
]);
