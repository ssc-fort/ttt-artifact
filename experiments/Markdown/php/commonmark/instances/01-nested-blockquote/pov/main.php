<?php
declare(strict_types=1);
// Sweep driver for league/commonmark (Markdown): canonical shapes depth + width.
// Reuses the existing driver's vendor + entry (drivers/commonmark/driver.php).
require __DIR__ . '/../../drivers/commonmark/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';

use League\CommonMark\CommonMarkConverter;

$convert = function (string $s): void {
    (new CommonMarkConverter())->convert($s);
};

Harness::run([
    'nested-blockquote' => [          // depth (failure shape): "> > > … > x"
        'gen'  => fn(int $n) => str_repeat('> ', $n) . "x\n",
        'load' => $convert,
    ],
    'wide-paragraphs' => [            // width (benign): n blank-line-separated paragraphs
        'gen'  => function (int $n): string {
            $parts = [];
            for ($i = 0; $i < $n; $i++) { $parts[] = "para $i text"; }
            return implode("\n\n", $parts) . "\n";
        },
        'load' => $convert,
    ],
]);
