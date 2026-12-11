<?php
declare(strict_types=1);

/**
 * Sweep driver for twig/twig (Twig templates).
 *
 * Reuses drivers/twig/vendor and the existing driver's EXACT load entry:
 * Environment::compileSource(Source) -- tokenize + parse + compile, no cache. The
 * template name must be registered on the ArrayLoader so getCacheKey('t') resolves
 * (the compiled code is still the AST of $s).
 *
 * Shapes:
 *   - nested-if (depth): nested {% if x %}...{% endif %} -> Parser::subparse recursion.
 *   - wide-interpolation (width, benign): n flat {{ x }} print tags (autoescape off);
 *     each is a valid sibling print node, so the parser/compiler walk n siblings with
 *     no nesting.
 *
 * recursive-macro: NOT added. Twig HAS macros ({% macro %}/{% import %}) and
 * {% include %}, but their recursion is RENDER-time -- a macro that calls itself
 * compiles to a method-call node (compiled once, no compile recursion) and only
 * recurses when the rendered template is executed. This driver, like the existing one,
 * stops at compileSource (parse/compile) and never renders, so a recursive-macro shape
 * would not exercise recursion at this entry. The genuine compile-time recursion is the
 * nested-if depth shape. See report.
 */

require __DIR__ . '/../../drivers/twig/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';

use Twig\Environment;
use Twig\Loader\ArrayLoader;
use Twig\Source;

$loader = new ArrayLoader();
$env = new Environment($loader, ['cache' => false, 'autoescape' => false]);

$compile = function (string $s) use ($env, $loader): void {
    $loader->setTemplate('t', $s);
    $env->compileSource(new Source($s, 't'));
};

Harness::run([
    // depth: n nested body-bearing block tags -> Parser::subparse recursion
    'nested-if' => [
        'gen'  => fn(int $n) => str_repeat('{% if x %}', $n) . '1' . str_repeat('{% endif %}', $n),
        'load' => $compile,
    ],
    // width (benign): n flat, valid print tags -> n sibling print nodes
    'wide-interpolation' => [
        'gen'  => fn(int $n) => str_repeat('{{ x }}', $n),
        'load' => $compile,
    ],
]);
