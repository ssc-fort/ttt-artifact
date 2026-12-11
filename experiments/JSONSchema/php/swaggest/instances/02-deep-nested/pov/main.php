<?php
declare(strict_types=1);

/**
 * Sweep driver for swaggest/json-schema (JSON Schema validation / import).
 * Reuses the existing driver's load entry EXACTLY:
 *   Schema::import(json_decode($schemaJson))->in($data)
 *
 * Canonical JSON Schema shape menu:
 *   - recursive-ref : degenerate self-referential schema {"$ref":"#"} imported and run
 *                     against trivial data -> re-processes the SAME schema with no
 *                     child descent.
 *   - deep-nested   : deep data instance against {"type":"array","items":{"$ref":"#"}}.
 *                     The instance is built natively/iteratively from the payload so the
 *                     validator is the only recursive component under test (PHP's
 *                     json_decode caps nesting at 512 and would otherwise reject it).
 *   - wide          : benign flat object of n properties validated against a matching
 *                     n-property object schema (width, not depth).
 */

require __DIR__ . '/../../drivers/swaggest/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';

use Swaggest\JsonSchema\Schema;

$arraySchemaJson = '{"type":"array","items":{"$ref":"#"}}';

// Build a depth-d native array iteratively (no recursion in the builder).
$nestArray = function (int $d) {
    $x = [];
    for ($i = 0; $i < $d; $i++) { $x = [$x]; }
    return $x;
};

Harness::run([
    // degenerate self-referential schema: reprocesses itself with no child descent.
    'recursive-ref' => [
        'gen'  => fn(int $n) => '0',
        'load' => function (string $s): void {
            $schema = Schema::import(json_decode('{"$ref":"#"}'));
            $schema->in(json_decode($s));
        },
    ],
    // depth: n nested arrays against a tiny self-recursive array schema.
    'deep-nested' => [
        'gen'  => fn(int $n) => str_repeat('[', $n) . str_repeat(']', $n),
        'load' => function (string $s) use ($arraySchemaJson, $nestArray): void {
            $schema = Schema::import(json_decode($arraySchemaJson));
            $schema->in($nestArray(substr_count($s, '[')));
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
            Schema::import($schema)->in($data);
        },
    ],
]);
