<?php
declare(strict_types=1);

/**
 * Sweep driver for ml/json-ld (JSON-LD processor).
 * Reuses the existing driver's load entry EXACTLY:  JsonLD::expand($decodedStructure)
 * (a string arg would be treated as a document URL, so expand() must receive an
 * already-decoded PHP structure.)
 *
 * Canonical JSON-LD shape menu:
 *   - nested-node-expansion : depth. n nested objects, each a full-IRI property
 *     {"http://e/p":{"http://e/p": ... }}. The structure is built natively/iteratively
 *     (json_decode would cap nesting at 512) so Processor::expand's own recursion is the
 *     only recursive component under test.
 *   - term-definition-chain : aliasing. An @context whose terms form a chain
 *     t0 -> t1 -> ... -> leaf IRI; createTermDefinition resolves each term through its
 *     successor. This targets the one shipped recursion bound
 *     (CONTEXT_MAX_IRI_RECURSIONS = 10, bounded:partial). The chain doc is shallow, so
 *     json_decode is safe here.
 */

require __DIR__ . '/../../drivers/json-ld/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';

use ML\JsonLD\JsonLD;

// Build the depth-d decoded document iteratively (no recursion in the builder).
$nestObject = function (int $d) {
    $x = 'x';
    for ($i = 0; $i < $d; $i++) { $o = new stdClass(); $o->{'http://e/p'} = $x; $x = $o; }
    return $x;
};

Harness::run([
    // depth: n nested objects with a full-IRI property.
    'nested-node-expansion' => [
        'gen'  => function (int $n): string {
            $o = '"x"';
            for ($i = 0; $i < $n; $i++) { $o = '{"http://e/p":' . $o . '}'; }
            return $o;
        },
        'load' => function (string $s) use ($nestObject): void {
            JsonLD::expand($nestObject(substr_count($s, '{')));
        },
    ],
    // aliasing: a chained @context (t0 -> t1 -> ... -> leaf IRI). Shallow doc, so the
    // string is parsed with json_decode and handed to expand() as a structure.
    'term-definition-chain' => [
        'gen'  => function (int $n): string {
            $parts = [];
            for ($i = 0; $i < $n; $i++) {
                $target = ($i < $n - 1) ? ('t' . ($i + 1)) : 'http://example.com/leaf';
                $parts[] = '"t' . $i . '":"' . $target . '"';
            }
            $ctx = '{' . implode(',', $parts) . '}';
            return '{"@context":' . $ctx . ',"t0":"value"}';
        },
        'load' => function (string $s): void {
            JsonLD::expand(json_decode($s));
        },
    ],
]);
