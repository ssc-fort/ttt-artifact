<?php
declare(strict_types=1);

/**
 * Sweep driver for rybakit/msgpack (NEVER-RUN: no existing driver).
 *
 * Package: php/packages/rybakit-msgpack-v0.11.3 (psr-4 "MessagePack\" => "src/").
 * Manual PSR-4 autoloader below; no transitive runtime deps are needed for these
 * payloads (ext-decimal / ext-gmp only matter for overflowed-integer conversion,
 * which none of these shapes trigger).
 *
 * Entry: (new \MessagePack\BufferUnpacker($bytes))->unpack()
 *   -> recursive descent over the buffer. NOTE: BufferUnpacker has a built-in
 *   DEFAULT_MAX_DEPTH = 128 guard (decrements on every array/map descent and
 *   throws UnpackingFailedException::maximumNestingDepthExceeded), so the depth
 *   shape is expected to hit that bound (caught -> `domain`) rather than overflow.
 *
 * Shapes: nested-array (depth) + big-length-array (declared count) + flat-array (width).
 */

$root = __DIR__ . '/../../../packages/rybakit-msgpack-v0.11.3';
spl_autoload_register(function (string $c) use ($root): void {
    foreach ([['MessagePack\\', 'src/']] as [$pfx, $dir]) {
        if (str_starts_with($c, $pfx)) {
            $f = "$root/$dir" . str_replace('\\', '/', substr($c, strlen($pfx))) . '.php';
            if (is_file($f)) { require $f; }
        }
    }
});

require __DIR__ . '/../../harness_rt.php';

use MessagePack\BufferUnpacker;

$unpack = function (string $s): void {
    (new BufferUnpacker($s))->unpack();
};

Harness::run([
    // depth: n nested 1-element arrays (0x91 = fixarray of 1), terminal 0x00 (fixint 0).
    'nested-array' => [
        'gen'  => fn(int $n) => str_repeat("\x91", $n) . "\x00",
        'load' => $unpack,
    ],
    // declared count: array32 header (0xdd + u32) claiming a huge element count,
    // but only one item supplied -> the read loop runs past the buffer
    // (InsufficientDataException) without pre-sizing; tests declared-vs-actual.
    'big-length-array' => [
        'gen'  => fn(int $n): string => "\xdd" . pack('N', 0xFFFFFFFF) . "\x00",
        'load' => $unpack,
    ],
    // width: a real array of n items. 0xdd = array32, u32 count, then n*0x00.
    'flat-array' => [
        'gen'  => fn(int $n): string => "\xdd" . pack('N', $n) . str_repeat("\x00", $n),
        'load' => $unpack,
    ],
]);
