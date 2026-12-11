<?php
declare(strict_types=1);

namespace Ttt;

/**
 * Turns the Index's unresolved call descriptors into a directed call graph, then
 * finds its recursion cycles with Tarjan's strongly-connected-components algorithm.
 *
 * Resolution prefers the class hierarchy (this/self/static/parent) and only falls
 * back to class-hierarchy-analysis by method name for genuinely unknown receivers,
 * which keeps over-approximation (and false cycles) in check. External calls — into
 * the standard library or vendor deps we did not parse — resolve to nothing and
 * simply drop out of the graph, the way the Rust analysis stayed within one crate.
 */
final class CallGraph
{
    /** @var array<string,string[]> unit key => callee keys */
    public array $edges = [];
    /** @var array<string,array> records how each edge was resolved, for the report */
    public array $sites = [];

    public function __construct(private Index $index)
    {
        foreach ($index->units as $key => $_) {
            $this->edges[$key] = [];
        }
        foreach ($index->units as $key => $unit) {
            foreach ($unit['calls'] as $call) {
                foreach ($this->resolve($unit, $call) as $target) {
                    if (isset($index->units[$target]) && !in_array($target, $this->edges[$key], true)) {
                        $this->edges[$key][] = $target;
                        $this->sites[] = ['from' => $key, 'to' => $target, 'line' => $call['line'], 'kind' => $call['kind']];
                    }
                }
            }
        }
    }

    /** @return string[] candidate callee keys for one call descriptor */
    private function resolve(array $unit, array $call): array
    {
        $cls = $unit['class'];
        $name = $call['name'];
        $idx = $this->index;

        if ($call['kind'] === 'func') {
            return $idx->functionsByName[$name] ?? [];
        }
        if ($call['kind'] === 'new') {
            $t = $idx->methodInHierarchy($call['class'] ?? '', '__construct');
            return $t ? [$t] : [];
        }
        // static:: and ->method()
        return match ($call['recv']) {
            'self', 'typed' => $this->inHierarchy($call['class'] ?? $cls, $name),
            'parent'        => $this->inAncestors($cls, $name),
            'static'        => $this->lateBound($cls, $name),
            'this'          => $this->onThis($cls, $name),
            default         => $name === null ? [] : ($idx->methodsByName[$name] ?? []),  // unknown receiver, known name: CHA
        };
    }

    private function inHierarchy(?string $cls, ?string $name): array
    {
        if ($cls === null || $name === null) { return []; }
        $t = $this->index->methodInHierarchy($cls, $name);
        return $t ? [$t] : [];
    }

    private function inAncestors(?string $cls, ?string $name): array
    {
        if ($cls === null || $name === null) { return []; }
        foreach ($this->index->ancestors($cls) as $a) {
            if (isset($this->index->units["$a::$name"])) { return ["$a::$name"]; }
        }
        return [];
    }

    private function lateBound(?string $cls, ?string $name): array
    {
        if ($cls === null || $name === null) { return []; }
        $keys = $this->inHierarchy($cls, $name);
        foreach ($this->index->descendants($cls) as $d) {
            if (isset($this->index->units["$d::$name"])) { $keys[] = "$d::$name"; }
        }
        return array_values(array_unique($keys));
    }

    /** `$this->name()` resolves in the hierarchy; a dynamic `$this->{...}()` fans out within the class. */
    private function onThis(?string $cls, ?string $name): array
    {
        if ($cls === null) { return []; }
        if ($name === null) {
            return $this->index->methodsInWholeClass($cls);   // computed dispatch (e.g. Parsedown)
        }
        $t = $this->inHierarchy($cls, $name);
        if ($t) { return $t; }
        // a trait/mixin method the hierarchy pass missed: narrow CHA to same class's methods by name
        return array_values(array_intersect($this->index->methodsByName[$name] ?? [], $this->index->methodsInWholeClass($cls)));
    }

    /**
     * Tarjan SCC. Returns components (lists of unit keys) that are real cycles:
     * more than one member, or a single member that calls itself.
     * @return array<int,string[]>
     */
    public function cycles(): array
    {
        $index = [];
        $low = [];
        $onStack = [];
        $stack = [];
        $counter = 0;
        $out = [];

        // iterative Tarjan to survive deep call graphs without blowing PHP's own stack
        foreach (array_keys($this->edges) as $start) {
            if (isset($index[$start])) { continue; }
            $work = [[$start, 0]];
            while ($work) {
                [$v, $pi] = end($work);
                if ($pi === 0) {
                    $index[$v] = $low[$v] = $counter++;
                    $stack[] = $v; $onStack[$v] = true;
                }
                $recursed = false;
                $succ = $this->edges[$v];
                for ($i = $pi; $i < count($succ); $i++) {
                    $w = $succ[$i];
                    if (!isset($index[$w])) {
                        $work[count($work) - 1] = [$v, $i + 1];
                        $work[] = [$w, 0];
                        $recursed = true;
                        break;
                    } elseif (!empty($onStack[$w])) {
                        $low[$v] = min($low[$v], $index[$w]);
                    }
                }
                if ($recursed) { continue; }
                if ($low[$v] === $index[$v]) {
                    $comp = [];
                    do { $w = array_pop($stack); $onStack[$w] = false; $comp[] = $w; } while ($w !== $v);
                    if (count($comp) > 1 || in_array($v, $this->edges[$v], true)) {
                        $out[] = $comp;
                    }
                }
                array_pop($work);
                if ($work) {
                    [$pv] = end($work);
                    $low[$pv] = min($low[$pv], $low[$v]);
                }
            }
        }
        return $out;
    }
}
