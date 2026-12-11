<?php
declare(strict_types=1);

/**
 * Sweep driver for symfony/expression-language (NEVER-RUN: no existing driver).
 *
 * Package: php/packages/symfony-expression-language-v8.1.9
 *   (psr-4 "Symfony\Component\ExpressionLanguage\" => "" — package root).
 * Manual PSR-4 autoloader below.
 *
 * MISSING TRANSITIVE DEPS: the spec's entry `(new ExpressionLanguage())->parse()`
 * is NOT runnable as-is here — ExpressionLanguage::__construct type-hints
 * Psr\Cache\CacheItemPoolInterface (psr/cache) and instantiates
 * Symfony\Component\Cache\Adapter\ArrayAdapter (symfony/cache); neither package is
 * present under php/packages/. Those deps are only a result cache around the
 * parser. We therefore drive the exact internal parse path that
 * ExpressionLanguage::parse() runs — `$this->getParser()->parse($this->getLexer()
 * ->tokenize($expr), $names, $flags)` — directly via the Lexer and Parser, which
 * are self-contained in this component (no external deps; Compiler.php's
 * service-contracts use is not on the parse path). This is PARSE only, no eval.
 *
 * NOTE: Parser has a hardening guard MAX_NESTING_LEVEL = 256 — enterNestingLevel()
 * throws SyntaxError (caught -> `domain`) once nesting exceeds 256. It counts BOTH
 * parenthesis nesting AND binary-operator chaining, so both shapes below are
 * expected to be refused past n=256 rather than overflow the stack.
 *
 * Shapes: nested-arithmetic (depth) + flat-arithmetic (width).
 */

$root = __DIR__ . '/../../../packages/symfony-expression-language-v8.1.9';
spl_autoload_register(function (string $c) use ($root): void {
    foreach ([['Symfony\\Component\\ExpressionLanguage\\', '']] as [$pfx, $dir]) {
        if (str_starts_with($c, $pfx)) {
            $f = "$root/$dir" . str_replace('\\', '/', substr($c, strlen($pfx))) . '.php';
            if (is_file($f)) { require $f; }
        }
    }
});

require __DIR__ . '/../../harness_rt.php';

use Symfony\Component\ExpressionLanguage\Lexer;
use Symfony\Component\ExpressionLanguage\Parser;

$lexer  = new Lexer();
$parser = new Parser([]);   // no registered functions; PARSE only
$parse  = function (string $s) use ($lexer, $parser): void {
    // exactly ExpressionLanguage::parse()'s inner path, minus the result cache.
    $parser->parse($lexer->tokenize($s), []);
};

Harness::run([
    // depth: n nested parenthesised sub-expressions around a constant: (((...1...))).
    'nested-arithmetic' => [
        'gen'  => fn(int $n) => str_repeat('(', $n) . '1' . str_repeat(')', $n),
        'load' => $parse,
    ],
    // width: a flat left-associative sum of n+1 constants: 1+1+...+1.
    'flat-arithmetic' => [
        'gen'  => fn(int $n) => '1' . str_repeat('+1', $n),
        'load' => $parse,
    ],
]);
