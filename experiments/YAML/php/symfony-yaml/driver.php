<?php
declare(strict_types=1);
$root = __DIR__ . '/../../../packages/symfony-yaml-v8.1.11';
spl_autoload_register(function (string $class) use ($root): void {
    $prefix = 'Symfony\\Component\\Yaml\\';
    if (str_starts_with($class, $prefix)) {
        $rel = str_replace('\\', '/', substr($class, strlen($prefix)));
        $file = "$root/$rel.php";
        if (is_file($file)) { require $file; }
    }
});
require __DIR__ . '/../../harness_rt.php';
use Symfony\Component\Yaml\Yaml;
$parse = fn(string $s) => Yaml::parse($s);
Harness::run([
    'nested-mapping' => [  // depth (symfony ships DEFAULT_MAX_NESTING_LEVEL -> guarded?)
        'gen'  => function (int $n): string {
            $out = '';
            for ($i = 0; $i < $n; $i++) { $out .= str_repeat('  ', $i) . "k$i:\n"; }
            return $out . str_repeat('  ', $n) . "v\n";
        },
        'load' => $parse,
    ],
    'wide-mapping' => [    // width (benign-intended)
        'gen'  => function (int $n): string {
            $o = '';
            for ($i = 0; $i < $n; $i++) { $o .= "k$i: $i\n"; }
            return $o;
        },
        'load' => $parse,
    ],
]);
