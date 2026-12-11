<?php
declare(strict_types=1);
// enshrined/svg-sanitize (NEVER-RUN: no installed vendor, manual PSR-4 autoload).
// Entry: (new \enshrined\svgSanitize\Sanitizer())->sanitize($svg). sanitize()
// hands the document to libxml (DOMDocument::loadXML) and then walks the DOM to
// clean it; nested <g> drives the node-tree recursion, n sibling <rect/> drives
// the flat per-node width path. sanitize() catches \Throwable and returns false
// (benign guard), but an uncatchable stack overflow / OOM aborts the process and
// the runner classifies from stderr.
require __DIR__ . '/../../harness_rt.php';

// Manual PSR-4 autoloader for the never-installed package. composer.json maps a
// single prefix: "enshrined\\svgSanitize\\" => "src". The package needs only
// ext-dom / ext-libxml (both standard), so no other deps to autoload.
$root = __DIR__ . '/../../../packages/enshrined-svg-sanitize-1.1.1';
spl_autoload_register(function (string $c) use ($root): void {
    foreach ([['enshrined\\svgSanitize\\', 'src/']] as [$pfx, $dir]) {
        if (str_starts_with($c, $pfx)) {
            $f = "$root/$dir" . str_replace('\\', '/', substr($c, strlen($pfx))) . '.php';
            if (is_file($f)) {
                require $f;
            }
        }
    }
});

$sanitize = fn(string $s) => (new \enshrined\svgSanitize\Sanitizer())->sanitize($s);

Harness::run([
    // depth: n nested <g> -> DOM node-tree recursion while cleaning.
    'nested-svg' => [
        'gen'  => fn(int $n) => '<svg xmlns="http://www.w3.org/2000/svg">'
            . str_repeat('<g>', $n) . str_repeat('</g>', $n) . '</svg>',
        'load' => $sanitize,
    ],
    // width: n sibling <rect/> (benign-intended; one flat selection of nodes).
    'wide-rects' => [
        'gen'  => fn(int $n) => '<svg xmlns="http://www.w3.org/2000/svg">'
            . str_repeat('<rect width="1" height="1"/>', $n) . '</svg>',
        'load' => $sanitize,
    ],
]);
