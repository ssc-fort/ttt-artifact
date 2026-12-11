<?php
declare(strict_types=1);

namespace Ttt;

/**
 * The symbol table the whole analysis is built on.
 *
 * A "unit" is one callable: a free function or a class method. Its key is
 *   \Namespace\func         for a function
 *   \Namespace\Class::method  for a method
 * Edges, cycles, entry points and conditions are all keyed by these strings.
 *
 * Collector fills this; CallGraph and Analysis read it.
 */
final class Index
{
    /** @var array<string,array> key => unit {key,name,class,kind,public,params,takes_input,file,line,conditions,calls} */
    public array $units = [];

    /** @var array<string,array> FQCN => {name,extends,implements,traits,methods:[key],props:[{name,type}]} */
    public array $classes = [];

    /** @var array<string,string[]> short method name => [unit keys] (for CHA on dynamic calls) */
    public array $methodsByName = [];

    /** @var array<string,string[]> function name => [unit keys] */
    public array $functionsByName = [];

    public function addUnit(array $u): void
    {
        $this->units[$u['key']] = $u;
        if ($u['kind'] === 'method') {
            $this->methodsByName[$u['name']][] = $u['key'];
        } else {
            $this->functionsByName[$u['name']][] = $u['key'];
        }
    }

    /** All ancestor FQCNs of a class (extends + implements + traits), transitively, within the package. */
    public function ancestors(string $fqcn, array $seen = []): array
    {
        $out = [];
        foreach (['extends', 'implements', 'traits'] as $rel) {
            foreach ($this->classes[$fqcn][$rel] ?? [] as $parent) {
                if (isset($seen[$parent])) {
                    continue;
                }
                $seen[$parent] = true;
                $out[] = $parent;
                $out = array_merge($out, $this->ancestors($parent, $seen));
            }
        }
        return $out;
    }

    /** Descendants: classes that have $fqcn among their ancestors (for static:: late binding). */
    public function descendants(string $fqcn): array
    {
        $out = [];
        foreach ($this->classes as $c => $_) {
            if (in_array($fqcn, $this->ancestors($c), true)) {
                $out[] = $c;
            }
        }
        return $out;
    }

    /** The method key for `$method` as seen from class $fqcn: itself or the nearest ancestor that defines it. */
    public function methodInHierarchy(string $fqcn, string $method): ?string
    {
        foreach (array_merge([$fqcn], $this->ancestors($fqcn)) as $c) {
            $key = "$c::$method";
            if (isset($this->units[$key])) {
                return $key;
            }
        }
        return null;
    }

    /** Every method named $method defined anywhere in class $fqcn's own hierarchy (self + ancestors + descendants). */
    public function methodsInWholeClass(string $fqcn): array
    {
        $keys = [];
        foreach (array_merge([$fqcn], $this->ancestors($fqcn), $this->descendants($fqcn)) as $c) {
            foreach ($this->classes[$c]['methods'] ?? [] as $k) {
                $keys[$k] = true;
            }
        }
        return array_keys($keys);
    }
}
