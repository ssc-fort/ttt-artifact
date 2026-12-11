<?php
declare(strict_types=1);
// Sweep driver for michelf/php-markdown (Markdown): canonical shapes depth + width.
// Reuses the existing driver's vendor + entry (drivers/michelf/driver.php).
require __DIR__ . '/../../drivers/michelf/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';

use Michelf\Markdown;

$transform = function (string $s): void {
    Markdown::defaultTransform($s);
};

Harness::run([
    'nested-blockquote' => [          // depth (failure shape): "> > > … > x"
        'gen'  => fn(int $n) => str_repeat('> ', $n) . "x\n",
        'load' => $transform,
    ],
    'wide-paragraphs' => [            // width (benign): n blank-line-separated paragraphs
        'gen'  => function (int $n): string {
            $parts = [];
            for ($i = 0; $i < $n; $i++) { $parts[] = "para $i text"; }
            return implode("\n\n", $parts) . "\n";
        },
        'load' => $transform,
    ],
]);
