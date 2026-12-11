<?php
declare(strict_types=1);

/**
 * Sweep driver for mustache/mustache (Mustache templates).
 *
 * Reuses drivers/mustache/vendor and the existing driver's EXACT load entry:
 * Engine::render($s, []) with no cache dir => tokenize + Parser::buildTree +
 * Compiler::walk in memory each call (the crash site is parse/compile, before the
 * generated-PHP include).
 *
 * Shapes:
 *   - nested-section (depth): nested {{#a}}...{{/a}} -> Parser::buildTree recursion.
 *   - wide-interpolation (width, benign): n flat {{a}} variable tags; with data []
 *     each renders empty, so it is valid -> the tokenizer/parser/compiler walk n
 *     sibling nodes (no nesting).
 *
 * No macros / no recursive shape: Mustache has NO macro construct. Its only reuse
 * mechanism is partials ({{>name}}), which require a partials loader/helper to resolve
 * a name to a body; the existing driver configures none, so a partial reference yields
 * empty text and cannot recurse. Nothing faithful to add here.
 */

require __DIR__ . '/../../drivers/mustache/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';

use Mustache\Engine;

$engine = new Engine();  // no cache dir => compile in memory each call

$render = function (string $s) use ($engine): void {
    $engine->render($s, []);
};

Harness::run([
    // depth: n nested sections -> Parser::buildTree recursion
    'nested-section' => [
        'gen'  => fn(int $n) => str_repeat('{{#a}}', $n) . str_repeat('{{/a}}', $n),
        'load' => $render,
    ],
    // width (benign): n flat variable tags -> n sibling nodes, all valid (empty data)
    'wide-interpolation' => [
        'gen'  => fn(int $n) => str_repeat('{{a}}', $n),
        'load' => $render,
    ],
]);
