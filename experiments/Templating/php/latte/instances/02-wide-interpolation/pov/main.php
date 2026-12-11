<?php
declare(strict_types=1);

/**
 * Sweep driver for latte/latte (Latte templates).
 *
 * Reuses drivers/latte/vendor and the existing driver's EXACT load entry:
 * Engine::compile($s) with a StringLoader (compile = parse + passes + generate; no
 * cache dir, so it runs fully in memory). StringLoader returns the name as the
 * template body, so compile($payload) compiles $payload itself.
 *
 * Shapes:
 *   - nested-if  (depth): nested {if}...{/if} -> parseLatteStatement recursion.
 *   - wide-interpolation (width, benign): n flat {=1} print tags, all valid -> the
 *     parser walks n sibling statement nodes (no nesting), so this is the proportional
 *     width shape, not a depth bomb.
 *
 * recursive-include/macro: NOT added. Latte's {include}/{import} and {define}/{block}
 * recursion is a RENDER-time construct (compiled to runtime createTemplate/block calls);
 * compile() does not inline or recurse into them, so a recursive-include shape would not
 * exercise recursion at this (compile) entry. The genuine compile-time recursion is the
 * nested-if / nested-tag depth shape above. See report.
 */

require __DIR__ . '/../../drivers/latte/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';

use Latte\Engine;
use Latte\Loaders\StringLoader;

$engine = new Engine();
$engine->setLoader(new StringLoader());  // null templates => getContent($name) returns $name

$compile = function (string $s) use ($engine): void {
    $engine->compile($s);
};

Harness::run([
    // depth: n nested Latte block tags -> parseLatteStatement recursion
    'nested-if' => [
        'gen'  => fn(int $n) => str_repeat('{if true}', $n) . str_repeat('{/if}', $n),
        'load' => $compile,
    ],
    // width (benign): n flat, valid print tags -> n sibling statement nodes
    'wide-interpolation' => [
        'gen'  => fn(int $n) => str_repeat('{=1}', $n),
        'load' => $compile,
    ],
]);
