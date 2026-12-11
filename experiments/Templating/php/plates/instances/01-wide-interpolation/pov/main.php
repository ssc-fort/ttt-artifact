<?php
declare(strict_types=1);

/**
 * Sweep driver for league/plates (Plates native-PHP templates).  NEVER-RUN loader:
 * package php/packages/league-plates-v3.6.0, no installed vendor, so this file ships a
 * manual PSR-4 autoloader built from the package composer.json (autoload.psr-4:
 * {"League\\Plates\\": "src"}). Plates has no third-party runtime deps (require: php ^8.0).
 *
 * IMPORTANT -- what "parse"/"load" means for Plates: Plates has NO template-syntax
 * parser. A Plates template is a plain PHP file; the engine resolves a template NAME to
 * a file on disk (Name/ResolveTemplatePath -> "<dir>/<name>.php") and `include`s it
 * inside an output buffer (Template::render). The "parsing" of a template is therefore
 * PHP's own compilation of that .php file, and rendering then EXECUTES the PHP. There is
 * no string-parse entry: templates MUST be files. So this driver, as the spec allows for
 * this case, writes each template to a temp file and renders it via Engine::render().
 * (I did not run it; the central controller runs it in the bwrap sandbox.)
 *
 * Shapes:
 *   - wide-interpolation (width, benign, REQUIRED): a single template file holding n
 *     flat Plates interpolations <?= $this->e('x') ?>. gen(n) returns that PHP source;
 *     load writes it to <dir>/wide.php and renders. Exercises PHP's compile of a file
 *     with n sibling echo statements + n Template::escape() calls. No nesting.
 *   - recursive-include (depth / aliasing): Plates' ONE genuine unbounded recursion is
 *     the render -> insert -> render cycle (Template::insert -> Engine::render ->
 *     Template::render -> include), which has NO depth guard. A self-referential
 *     template rec.php includes itself n times (depth bounded by a counter passed in
 *     data), giving C-stack depth n -> expected stack overflow (SIGSEGV) at large n.
 *     gen(n) returns the decimal n; load renders 'rec' with ['n' => n].
 *
 * nested-if / nested-interpolation depth: NOT a Plates concept -- there are no template
 * directives; nesting inside a template is nested *PHP* (handled by PHP's own compiler,
 * not Plates). The engine-level depth construct is the recursive include above.
 */

$root = __DIR__ . '/../../../packages/league-plates-v3.6.0';
spl_autoload_register(function (string $c) use ($root): void {
    foreach ([['League\\Plates\\', 'src/']] as [$pfx, $dir]) {
        if (str_starts_with($c, $pfx)) {
            $f = "$root/$dir" . str_replace('\\', '/', substr($c, strlen($pfx))) . '.php';
            if (is_file($f)) {
                require $f;
            }
        }
    }
});

require __DIR__ . '/../../harness_rt.php';

use League\Plates\Engine;

$dir = sys_get_temp_dir() . '/plates_sweep';
@mkdir($dir, 0777, true);

// Self-referential template for the recursive-include depth shape. Each level includes
// itself with n decremented; Plates' insert->render->include cycle has no depth guard,
// so the PHP C-stack grows with n. (insert() already echoes the rendered output.)
file_put_contents(
    $dir . '/rec.php',
    "<?php if ((\$n ?? 0) > 0): \$this->insert('rec', ['n' => \$n - 1]); endif; ?>\n"
);

$engine = new Engine($dir);  // default template directory + 'php' extension

$renderWide = function (string $s) use ($engine, $dir): void {
    // $s is the full PHP template source; Plates can only render a FILE, so write it.
    file_put_contents($dir . '/wide.php', $s);
    $engine->render('wide');
};

$renderRec = function (string $s) use ($engine): void {
    // $s is the decimal depth; drive the self-include cycle to C-stack depth n.
    $engine->render('rec', ['n' => (int) $s]);
};

Harness::run([
    // width (benign): n flat Plates interpolations in one template file.
    'wide-interpolation' => [
        'gen'  => fn(int $n) => str_repeat("<?= \$this->e('x') ?>", $n),
        'load' => $renderWide,
    ],
    // depth (aliasing): render -> insert -> render self-recursion, depth n.
    'recursive-include' => [
        'gen'  => fn(int $n) => (string) $n,
        'load' => $renderRec,
    ],
]);
