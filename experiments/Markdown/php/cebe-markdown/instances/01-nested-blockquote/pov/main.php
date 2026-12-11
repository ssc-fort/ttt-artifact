<?php
declare(strict_types=1);
// Sweep driver for cebe/markdown (Markdown): canonical shapes depth + width.
// NEVER-RUN loader: no vendor. Manual PSR-4 autoloader from the package's
// composer.json ("autoload":{"psr-4":{"cebe\\markdown\\":""}} -> prefix maps to
// the package root). The Markdown class pulls its block/inline traits
// (cebe\markdown\block\*, cebe\markdown\inline\*) at class-definition time; the
// single-prefix autoloader resolves all of them.
$root = __DIR__ . '/../../../packages/cebe-markdown-1.2.1';
spl_autoload_register(function (string $c) use ($root): void {
    foreach ([['cebe\\markdown\\', '/']] as [$pfx, $dir]) {
        if (str_starts_with($c, $pfx)) {
            $f = $root . $dir . str_replace('\\', '/', substr($c, strlen($pfx))) . '.php';
            if (is_file($f)) { require $f; }
        }
    }
});
require __DIR__ . '/../../harness_rt.php';

// Entry: base Parser::parse($text) (cebe\markdown\Parser), inherited by Markdown.
// Markdown includes block\QuoteTrait, so "> > > … x" nests one block gamut frame
// per level. Confirmed Parser.php:48 `public function parse($text)`.
$parse = function (string $s): void {
    (new \cebe\markdown\Markdown())->parse($s);
};

Harness::run([
    'nested-blockquote' => [          // depth (failure shape): "> > > … > x"
        'gen'  => fn(int $n) => str_repeat('> ', $n) . "x\n",
        'load' => $parse,
    ],
    'wide-paragraphs' => [            // width (benign): n blank-line-separated paragraphs
        'gen'  => function (int $n): string {
            $parts = [];
            for ($i = 0; $i < $n; $i++) { $parts[] = "para $i text"; }
            return implode("\n\n", $parts) . "\n";
        },
        'load' => $parse,
    ],
]);
