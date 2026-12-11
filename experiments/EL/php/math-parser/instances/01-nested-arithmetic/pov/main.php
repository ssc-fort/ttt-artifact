<?php
declare(strict_types=1);
require __DIR__ . '/../../drivers/math-parser/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';
use MathParser\StdMathParser;
use MathParser\Interpreting\Evaluator;
Harness::run([
    'nested-arithmetic' => [  // depth: deep chain then evaluate (recursive AST walk)
        'gen'  => fn(int $n) => 'x' . str_repeat('+x', $n),
        'load' => function (string $s): void {
            $ast = (new StdMathParser())->parse($s);
            $ast->accept(new Evaluator(['x' => 1]));
        },
    ],
    'flat-arithmetic' => [    // width (benign-intended): parse only, no evaluate
        'gen'  => fn(int $n) => 'x' . str_repeat('+x', $n),
        'load' => fn(string $s) => (new StdMathParser())->parse($s),
    ],
]);
