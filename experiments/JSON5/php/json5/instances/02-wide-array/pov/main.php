<?php
declare(strict_types=1);

/**
 * Sweep driver for colinodell/json5 v3.0.0 (JSON5 parser) — a NEVER-RUN loader
 * (no existing driver). Package lives at php/packages/colinodell-json5-v3.0.0 with no
 * vendor/, so this registers a manual PSR-4 autoloader from its composer.json
 * ("autoload": {"psr-4": {"ColinODell\\Json5\\": "src"}}). The composer "files" entry
 * (src/global.php, the global json5_decode helper) is NOT needed: we call the class
 * entry point directly.
 *
 * Entry point:  \ColinODell\Json5\Json5Decoder::decode($text)
 *
 * NOTE on exercising the library: decode() first tries PHP's native json_decode and
 * only falls back to its own recursive-descent parser when that fails. To put the
 * *library's* recursion (arr()/obj()/value()) under test — not PHP core — each payload
 * is prefixed with a JSON5 line comment ("//5\n"), which native json_decode rejects but
 * the JSON5 parser skips in white(). Both the native path and the JSON5 parser honor the
 * same depth bound (default 512; json5 arr()/obj() throw "Maximum stack depth exceeded"),
 * so the depth case reveals whether that guard holds before a C-stack overflow.
 *
 * Shapes:
 *   - nested-array : depth. "//5\n" + [[[ ... ]]]  -> library arr() recurses per level.
 *   - wide-array   : width (benign). "//5\n" + [0,0,...,0] (n elements) -> library arr()
 *                    loops over n flat elements; VALID and fully processed.
 */

$root = __DIR__ . '/../../../packages/colinodell-json5-v3.0.0';
spl_autoload_register(function (string $c) use ($root): void {
    foreach ([['ColinODell\\Json5\\', 'src/']] as [$pfx, $dir]) {
        if (str_starts_with($c, $pfx)) {
            $f = "$root/$dir" . str_replace('\\', '/', substr($c, strlen($pfx))) . '.php';
            if (is_file($f)) { require $f; }
        }
    }
});

require __DIR__ . '/../../harness_rt.php';

use ColinODell\Json5\Json5Decoder;

$decode = fn(string $s) => Json5Decoder::decode($s);

Harness::run([
    // depth: n nested arrays, routed through the JSON5 parser via a leading comment.
    'nested-array' => [
        'gen'  => fn(int $n) => "//5\n" . str_repeat('[', $n) . str_repeat(']', $n),
        'load' => $decode,
    ],
    // width (benign-intended): a VALID flat array of n elements.
    'wide-array' => [
        'gen'  => function (int $n): string {
            $parts = array_fill(0, $n, '0');
            return "//5\n[" . implode(',', $parts) . ']';
        },
        'load' => $decode,
    ],
]);
