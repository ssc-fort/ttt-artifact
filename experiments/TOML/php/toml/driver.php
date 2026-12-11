<?php
declare(strict_types=1);
require __DIR__ . '/../../drivers/toml/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';
use Yosymfony\Toml\Toml;
$parse = fn(string $s) => Toml::parse($s);
Harness::run([
    'nested-array' => [  // depth
        'gen'  => fn(int $n) => 'a = ' . str_repeat('[', $n) . str_repeat(']', $n) . "\n",
        'load' => $parse,
    ],
    'wide-table' => [    // width (benign-intended): n flat key=value pairs
        'gen'  => function (int $n): string {
            $o = '';
            for ($i = 0; $i < $n; $i++) { $o .= "k$i = $i\n"; }
            return $o;
        },
        'load' => $parse,
    ],
]);
