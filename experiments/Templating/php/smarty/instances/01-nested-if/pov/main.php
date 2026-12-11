<?php
declare(strict_types=1);

/**
 * Sweep driver for smarty/smarty (Smarty templates).
 *
 * Reuses drivers/smarty/vendor and the existing driver's EXACT load entry:
 * Smarty::fetch('eval:'.$s) -- 'eval' recompiles the string in memory (force-compile
 * on, caching off, undefined-var warnings muted so bare {$x} is valid).
 *
 * Shapes:
 *   - nested-if (depth): nested {if true}...{/if}. NOTE: per the existing driver's
 *     triage, Smarty's lexer/parser are table-driven and ITERATIVE and {if} nesting
 *     uses the compiler's _tag_stack array (not the PHP C-stack), so this is expected
 *     to be a WEAK/proportional amplifier (time/oom at worst), not a stack overflow.
 *   - wide-interpolation (width, benign): n flat {$x} tags; warnings are muted so each
 *     undefined {$x} renders empty -> the parser walks n sibling output tags.
 *
 * recursive shape: NOT added here. The one genuine unbounded C-stack recursion in
 * Smarty (ParseTree\Template <-> ParseTree\Dq ::to_smarty_php, nested
 * double-quoted-string-in-backtick) is already covered by the MAIN driver's
 * 'nested_dq_backtick' case and is a compile-time construct. Smarty's other recursion
 * vectors -- recursive {function}/{call} and {include} -- are RENDER-time (a self-call
 * is a runtime function call; {include} needs a file/template dir), so they are not
 * cleanly n-parameterizable through a single flat eval payload and are not the parse
 * entry's behaviour. See report.
 */

require __DIR__ . '/../../drivers/smarty/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';

use Smarty\Smarty;

$dir = sys_get_temp_dir() . '/smarty_sweep';
@mkdir($dir . '/compile', 0777, true);
@mkdir($dir . '/cache', 0777, true);

$smarty = new Smarty();
$smarty->setCompileDir($dir . '/compile');
$smarty->setCacheDir($dir . '/cache');
$smarty->setForceCompile(true);
$smarty->setCaching(Smarty::CACHING_OFF);
$smarty->muteUndefinedOrNullWarnings();

$fetch = function (string $s) use ($smarty): void {
    $smarty->fetch('eval:' . $s);
};

Harness::run([
    // depth (expected WEAK -- iterative parser + _tag_stack, not C-stack recursion)
    'nested-if' => [
        'gen'  => fn(int $n) => str_repeat('{if true}', $n) . '1' . str_repeat('{/if}', $n),
        'load' => $fetch,
    ],
    // width (benign): n flat output tags; muted warnings keep each {$x} valid
    'wide-interpolation' => [
        'gen'  => fn(int $n) => str_repeat('{$x}', $n),
        'load' => $fetch,
    ],
]);
