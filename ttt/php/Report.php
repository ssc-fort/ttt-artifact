<?php
declare(strict_types=1);

namespace Ttt;

/** Writes one package's result as <name>.json (machine) and <name>.txt (human). */
final class Report
{
    public function __construct(
        private string $package,
        private Index $index,
        private CallGraph $graph,
        private Analysis $analysis,
        private array $parseErrors,
    ) {}

    public function toArray(): array
    {
        return [
            'package' => $this->package,
            'stats' => [
                'classes' => count($this->index->classes),
                'units' => count($this->index->units),
                'edges' => array_sum(array_map('count', $this->graph->edges)),
                'entry_points' => count($this->analysis->entries),
                'input_reachable_cycles' => count($this->analysis->findings),
                'kindC_candidates' => count($this->analysis->kindC),
                'parse_errors' => count($this->parseErrors),
            ],
            'findings' => array_map(fn($f) => [
                'id' => $f['id'],
                'traversal' => $f['kind'],
                'self_recursive' => $f['self_recursive'],
                'members' => array_map(fn($k) => $this->loc($k), $f['members']),
                'entry_points' => array_map(fn($k) => $this->loc($k), $f['entry_points']),
                'conditions' => $f['conditions'],
            ], $this->analysis->findings),
            'kindC' => $this->analysis->kindC,
            'parse_errors' => $this->parseErrors,
        ];
    }

    private function loc(string $key): array
    {
        $u = $this->index->units[$key] ?? null;
        return ['unit' => $key, 'file' => $u['file'] ?? '?', 'line' => $u['line'] ?? 0];
    }

    public function write(string $jsonPath, string $txtPath): void
    {
        file_put_contents($jsonPath, json_encode($this->toArray(), JSON_PRETTY_PRINT | JSON_UNESCAPED_SLASHES));
        file_put_contents($txtPath, $this->text());
    }

    private function text(): string
    {
        $a = $this->analysis;
        $s = $this->toArray()['stats'];
        $out = [];
        $out[] = "TTT static analysis: {$this->package}";
        $out[] = str_repeat('=', 40);
        $out[] = sprintf("%d classes, %d callables, %d call edges, %d entry points",
            $s['classes'], $s['units'], $s['edges'], $s['entry_points']);
        $out[] = sprintf("%d input-reachable recursion cycles, %d Kind-C candidate types",
            $s['input_reachable_cycles'], $s['kindC_candidates']);
        if ($s['parse_errors']) { $out[] = "({$s['parse_errors']} files failed to parse)"; }
        $out[] = "";

        foreach ($a->findings as $f) {
            $out[] = sprintf("CYCLE #%d  [%s]  %s  (%d members)", $f['id'], $f['kind'],
                $f['self_recursive'] ? 'self-recursive' : 'mutual recursion', $f['size']);
            foreach (array_slice($f['members'], 0, 8) as $m) {
                $u = $this->index->units[$m];
                $out[] = sprintf("    %s   (%s:%d)", $m, basename($u['file']), $u['line']);
            }
            if (count($f['members']) > 8) { $out[] = "    ... +" . (count($f['members']) - 8) . " more"; }
            $out[] = "  reachable from: " . implode(', ', array_slice($f['entry_points'], 0, 4));
            $guards = array_filter($f['conditions'], fn($c) => $c['guardish']);
            if ($guards) {
                $out[] = "  guard-like conditions:";
                foreach (array_slice($guards, 0, 6) as $c) {
                    $out[] = sprintf("    L%d: %s", $c['line'], $c['text']);
                }
            } else {
                $out[] = "  guard-like conditions: none found";
            }
            $out[] = "";
        }

        if ($a->kindC) {
            $out[] = "KIND C — recursive data structures (recursive free / __destruct can overflow):";
            foreach ($a->kindC as $k) {
                $props = implode(', ', array_map(fn($p) => "{$p['prop']}:{$p['type']}", $k['props']));
                $out[] = sprintf("    %s  { %s }%s", $k['class'], $props, $k['has_destruct'] ? '  [has __destruct]' : '');
            }
            $out[] = "";
        }
        return implode("\n", $out) . "\n";
    }
}
