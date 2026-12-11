<?php
declare(strict_types=1);
require __DIR__ . '/../../drivers/spyc/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';
$load = fn(string $s) => (new Spyc())->load($s);
Harness::run([
    'nested-mapping' => [  // depth
        'gen'  => fn(int $n) => 'a: ' . str_repeat('{a: ', $n) . '1' . str_repeat('}', $n) . "\n",
        'load' => $load,
    ],
    'wide-mapping' => [    // width
        'gen'  => function (int $n): string {
            $o = '';
            for ($i = 0; $i < $n; $i++) { $o .= "k$i: $i\n"; }
            return $o;
        },
        'load' => $load,
    ],
    'alias-bomb' => [      // aliasing (billion laughs)
        'gen'  => function (int $n): string {
            $lines = ['a0: &a0 "x"'];
            for ($i = 1; $i <= $n; $i++) { $lines[] = "a$i: &a$i [*a".($i-1).", *a".($i-1)."]"; }
            $lines[] = 'top: *a' . $n;
            return implode("\n", $lines) . "\n";
        },
        'load' => $load,
    ],
]);
