<?php
declare(strict_types=1);
require __DIR__ . '/../../drivers/2tvenom/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';
use CBOR\CBOREncoder;
$decode = function (string $s): void { $b = $s; CBOREncoder::decode($b); };
Harness::run([
    'nested-array' => [   // depth: n nested 1-element arrays
        'gen'  => fn(int $n) => str_repeat("\x81", $n) . "\x00",
        'load' => $decode,
    ],
    'flat-array' => [     // width: one array of n small ints (0x1a header = array of n via 4-byte count)
        'gen'  => function (int $n): string {
            // major type 4 (array), 4-byte count 0x9a + n, then n items of 0x00
            return "\x9a" . pack('N', $n) . str_repeat("\x00", $n);
        },
        'load' => $decode,
    ],
    'big-length-string' => [  // declared-length: byte string claiming 2^53 bytes, little data
        'gen'  => function (int $n): string {
            // 0x5b = byte string, 8-byte length; claim a huge length, supply few bytes
            return "\x5b" . pack('J', 1 << 50) . str_repeat('A', min($n, 1024));
        },
        'load' => $decode,
    ],
]);
