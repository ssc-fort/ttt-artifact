<?php
declare(strict_types=1);

/**
 * Sweep driver for webonyx/graphql-php (NEVER-RUN: no existing driver).
 *
 * Package: php/packages/webonyx-graphql-php-v15.39.0 (psr-4 "GraphQL\" => "src/").
 * Manual PSR-4 autoloader below; only ext-json / ext-mbstring are required (PHP
 * extensions, not composer packages) — no transitive package deps for parsing.
 *
 * Entry: \GraphQL\Language\Parser::parse($queryString)
 *   -> recursive descent (parseSelectionSet / parseField, etc.).
 *   NOTE: the Parser enforces DEFAULT_RECURSION_LIMIT (parseWrapped / the
 *   recursionDepth counter) and throws SyntaxError "Recursion depth limit ...
 *   exceeded" (caught -> `domain`), so the depth shape is expected to hit that
 *   bound rather than overflow the stack.
 *
 * Shapes: nested-query (depth) + wide-fields (width).
 */

$root = __DIR__ . '/../../../packages/webonyx-graphql-php-v15.39.0';
spl_autoload_register(function (string $c) use ($root): void {
    foreach ([['GraphQL\\', 'src/']] as [$pfx, $dir]) {
        if (str_starts_with($c, $pfx)) {
            $f = "$root/$dir" . str_replace('\\', '/', substr($c, strlen($pfx))) . '.php';
            if (is_file($f)) { require $f; }
        }
    }
});

require __DIR__ . '/../../harness_rt.php';

use GraphQL\Language\Parser;

$parse = function (string $s): void {
    Parser::parse($s);
};

Harness::run([
    // depth: nested selection sets {a{a{...a}}} — one parse recursion per level.
    'nested-query' => [
        'gen'  => fn(int $n) => str_repeat('{a', $n) . str_repeat('}', $n),
        'load' => $parse,
    ],
    // width: one selection set with n sibling fields: {a a a ... a} (flat).
    'wide-fields' => [
        'gen'  => fn(int $n) => '{' . str_repeat('a ', $n) . '}',
        'load' => $parse,
    ],
]);
