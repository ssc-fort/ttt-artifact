<?php
declare(strict_types=1);
require __DIR__ . '/../../drivers/meyfa/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';
use SVG\SVG;
$parse = fn(string $s) => SVG::fromString($s);
Harness::run([
    'nested-svg' => [   // depth: n nested <g>
        'gen'  => fn(int $n) => '<svg xmlns="http://www.w3.org/2000/svg">' . str_repeat('<g>', $n) . str_repeat('</g>', $n) . '</svg>',
        'load' => $parse,
    ],
    'wide-rects' => [   // width: n sibling <rect> (benign-intended)
        'gen'  => function (int $n): string {
            $r = str_repeat('<rect width="1" height="1"/>', $n);
            return '<svg xmlns="http://www.w3.org/2000/svg">' . $r . '</svg>';
        },
        'load' => $parse,
    ],
]);
