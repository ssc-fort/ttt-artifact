<?php
declare(strict_types=1);

namespace Ttt;

/**
 * The Trigger half of TTT, plus traversal classification and the Kind-C detector.
 *
 *  - Entry points: public units that accept untrusted input (stringy/arrayish/object).
 *  - A recursion cycle is *input-reachable* when some entry point can reach a member
 *    of it through the call graph — that is the finding the paper cares about.
 *  - Kind A/B classify how the cycle recurses (walking a built structure vs. recursive
 *    descent over text). Kind C is different in nature: not a call-graph cycle at all,
 *    but a self-referential data structure whose recursive free / __destruct walks the
 *    stack. We detect those from the type graph, as the Rust study treats Drop.
 */
final class Analysis
{
    public array $entries;              // unit keys that take input
    /** @var array<int,array> input-reachable cycles with metadata */
    public array $findings = [];
    /** @var array<int,array> Kind-C candidate recursive data structures */
    public array $kindC = [];

    public function __construct(private Index $index, private CallGraph $graph)
    {
        $this->entries = array_keys(array_filter($index->units, fn($u) => $u['takes_input']));
        $origin = $this->reachFrom($this->entries);
        foreach ($graph->cycles() as $i => $comp) {
            $hit = array_values(array_filter($comp, fn($k) => isset($origin[$k])));
            if (!$hit) { continue; }                       // not reachable from any input entry
            $triggers = array_values(array_unique(array_map(fn($k) => $origin[$k], $hit)));
            $this->findings[] = [
                'id' => $i,
                'members' => $comp,
                'size' => count($comp),
                'kind' => $this->traversalKind($comp),
                'entry_points' => array_slice($triggers, 0, 6),
                'conditions' => $this->conditionsOf($comp),
                'self_recursive' => count($comp) === 1,
            ];
        }
        $this->kindC = $this->recursiveTypes();
        usort($this->findings, fn($a, $b) => $b['size'] <=> $a['size']);
    }

    /** Multi-source forward BFS; returns node key => the entry point that first reached it. */
    private function reachFrom(array $sources): array
    {
        $origin = [];
        $queue = [];
        foreach ($sources as $s) { $origin[$s] = $s; $queue[] = $s; }
        for ($i = 0; $i < count($queue); $i++) {
            $v = $queue[$i];
            foreach ($this->graph->edges[$v] ?? [] as $w) {
                if (!isset($origin[$w])) { $origin[$w] = $origin[$v]; $queue[] = $w; }
            }
        }
        return $origin;
    }

    /** Heuristic Kind A vs B from the parameter types the cycle's members accept. */
    private function traversalKind(array $comp): string
    {
        $structured = 0; $textual = 0;
        foreach ($comp as $k) {
            foreach ($this->index->units[$k]['params'] as $p) {
                $t = ltrim(strtolower($p['type']), '?');
                if (in_array($t, ['array', 'iterable', 'object', 'self', 'static'], true) || str_starts_with($t, '\\')) {
                    $structured++;
                } elseif (str_contains($t, 'string') || $t === 'mixed') {
                    $textual++;
                }
            }
        }
        return $structured > $textual ? 'A (structure walk)' : 'B (recursive descent)';
    }

    private function conditionsOf(array $comp): array
    {
        $out = [];
        foreach ($comp as $k) {
            foreach ($this->index->units[$k]['conditions'] as $c) {
                $out[] = ['unit' => $k, 'line' => $c['line'], 'text' => $c['text'], 'guardish' => $c['guardish']];
            }
        }
        usort($out, fn($a, $b) => ($b['guardish'] <=> $a['guardish']));
        return array_slice($out, 0, 20);
    }

    /**
     * Kind C: self-referential data structures. Build a graph over package classes where
     * A -> B means A has a property whose type is B (or array/iterable of nodes), then any
     * class on a type cycle (or with a self/base-typed property) holds unbounded nesting
     * whose recursive free / __destruct can overflow the stack.
     */
    private function recursiveTypes(): array
    {
        $out = [];
        foreach ($this->index->classes as $fqcn => $c) {
            if ($c['kind'] !== 'class') { continue; }
            $selfish = [];
            foreach ($c['props'] as $p) {
                $t = ltrim($p['type'], '?');
                foreach (explode('|', $t) as $alt) {
                    $alt = trim($alt);
                    $isSelf = in_array(strtolower($alt), ['self', 'static'], true) || $alt === $fqcn;
                    $isKin = str_starts_with($alt, '\\') && in_array($alt, array_merge([$fqcn], $this->index->ancestors($fqcn)), true);
                    $refsPackageClass = isset($this->index->classes[$alt]) && $this->typeReaches($alt, $fqcn);
                    // A bare `array`/`iterable` property is NOT counted: PHP arrays are
                    // untyped, so we cannot tell a node list from any other array. Only a
                    // property typed as the class itself, an ancestor it extends/implements,
                    // or part of a class-type cycle is a sound self-referential structure.
                    if ($isSelf || $isKin || $refsPackageClass) {
                        $selfish[] = ['prop' => $p['name'], 'type' => $p['type'], 'reason' => $isSelf ? 'self-typed' : 'cyclic type'];
                    }
                }
            }
            if ($selfish) {
                $hasDestruct = isset($this->index->units["$fqcn::__destruct"]);
                $out[] = ['class' => $fqcn, 'props' => $selfish, 'has_destruct' => $hasDestruct];
            }
        }
        return $out;
    }

    /** Does the property-type graph lead from class $a back to $target (a type cycle)? */
    private function typeReaches(string $a, string $target, array $seen = []): bool
    {
        if (isset($seen[$a])) { return false; }
        $seen[$a] = true;
        foreach ($this->index->classes[$a]['props'] ?? [] as $p) {
            foreach (explode('|', ltrim($p['type'], '?')) as $alt) {
                $alt = trim($alt);
                if ($alt === $target) { return true; }
                if (isset($this->index->classes[$alt]) && $this->typeReaches($alt, $target, $seen)) { return true; }
            }
        }
        return false;
    }
}
