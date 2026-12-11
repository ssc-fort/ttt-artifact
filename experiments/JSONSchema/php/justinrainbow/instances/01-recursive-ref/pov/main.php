<?php
declare(strict_types=1);

/**
 * Sweep driver for justinrainbow/json-schema (JSON Schema validation).
 * Reuses the existing driver's load entry EXACTLY:
 *   (new Validator())->validate($data, $schema)   with $schema = json_decode(...)
 *
 * Canonical JSON Schema shape menu:
 *   - recursive-ref : degenerate self-referential schema {"$ref":"#"} re-validating
 *                     the SAME trivial data against itself (no child descent).
 *   - deep-nested   : deep data instance against {"type":"array","items":{"$ref":"#"}}.
 *                     The instance is built natively/iteratively from the payload
 *                     (what json_decode would yield, with no builder recursion) so the
 *                     *validator* is the only recursive component under test; PHP's
 *                     json_decode caps nesting at 512 and would otherwise reject it.
 *   - wide          : benign flat object of n properties validated against a matching
 *                     n-property object schema (width, not depth) — exercises the
 *                     validator's per-property loop on a VALID instance.
 */

require __DIR__ . '/../../drivers/justinrainbow/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';

use JsonSchema\Validator;

$arraySchema = json_decode('{"type":"array","items":{"$ref":"#"}}');

// Build a depth-d native array iteratively (no recursion in the builder).
$nestArray = function (int $d) {
    $x = [];
    for ($i = 0; $i < $d; $i++) { $x = [$x]; }
    return $x;
};

Harness::run([
    // degenerate self-referential schema: unbounded regardless of data depth.
    'recursive-ref' => [
        'gen'  => fn(int $n) => '0',
        'load' => function (string $s): void {
            $data   = json_decode($s);
            $schema = json_decode('{"$ref":"#"}');
            (new Validator())->validate($data, $schema);
        },
    ],
    // depth: n nested arrays validated against a tiny self-recursive array schema.
    'deep-nested' => [
        'gen'  => fn(int $n) => str_repeat('[', $n) . str_repeat(']', $n),
        'load' => function (string $s) use ($arraySchema, $nestArray): void {
            $data = $nestArray(substr_count($s, '['));
            (new Validator())->validate($data, $arraySchema);
        },
    ],
    // width (benign-intended): a VALID flat object of n integer properties validated
    // against a matching n-property object schema.
    'wide' => [
        'gen'  => function (int $n): string {
            $parts = [];
            for ($i = 0; $i < $n; $i++) { $parts[] = '"p' . $i . '":0'; }
            return '{' . implode(',', $parts) . '}';
        },
        'load' => function (string $s): void {
            $data   = json_decode($s);
            $schema = new stdClass();
            $schema->type = 'object';
            $schema->properties = new stdClass();
            foreach (get_object_vars($data) as $k => $_) {
                $p = new stdClass();
                $p->type = 'integer';
                $schema->properties->{$k} = $p;
            }
            (new Validator())->validate($data, $schema);
        },
    ],
]);
