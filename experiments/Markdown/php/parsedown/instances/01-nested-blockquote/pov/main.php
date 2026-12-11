<?php
declare(strict_types=1);
// Sweep driver for erusev/parsedown (Markdown): canonical shapes depth + width.
require __DIR__ . '/../../../packages/erusev-parsedown-1.8.0/Parsedown.php';
require __DIR__ . '/../../harness_rt.php';

$parse = function (string $s): void { (new Parsedown())->text($s); };

Harness::run([
    'nested-blockquote' => [          // depth (failure shape)
        'gen'  => fn(int $n) => str_repeat('> ', $n) . "x\n",
        'load' => $parse,
    ],
    'wide-paragraphs' => [            // width (benign)
        'gen'  => function (int $n): string {
            $parts = [];
            for ($i = 0; $i < $n; $i++) { $parts[] = "para $i text"; }
            return implode("\n\n", $parts) . "\n";
        },
        'load' => $parse,
    ],
]);
