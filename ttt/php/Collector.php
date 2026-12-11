<?php
declare(strict_types=1);

namespace Ttt;

use PhpParser\Node;
use PhpParser\NodeVisitorAbstract;
use PhpParser\PrettyPrinter\Standard;

/**
 * Walks one file's AST (after NameResolver) and fills the shared Index:
 * class/interface/trait definitions, function and method units, and — per unit —
 * its call sites and its guard-like conditions.
 *
 * Call sites are kept as unresolved descriptors; CallGraph turns them into edges
 * once every file has been collected and the class hierarchy is known.
 */
final class Collector extends NodeVisitorAbstract
{
    private Standard $printer;
    /** stack of FQCN for the class we are inside */
    private array $classStack = [];
    /** stack of unit keys for the function/method we are inside */
    private array $unitStack = [];
    /** parallel stack of per-unit variable-type maps: varName => FQCN (new X() / typed param) */
    private array $varStack = [];

    public function __construct(private Index $index, private string $file)
    {
        $this->printer = new Standard();
    }

    public function enterNode(Node $node)
    {
        if ($node instanceof Node\Stmt\ClassLike) {
            $this->enterClass($node);
        } elseif ($node instanceof Node\Stmt\ClassMethod) {
            $this->enterUnit($node, 'method');
        } elseif ($node instanceof Node\Stmt\Function_) {
            $this->enterUnit($node, 'function');
        } elseif ($this->unitStack) {
            $this->recordInsideUnit($node);
        }
        return null;
    }

    public function leaveNode(Node $node)
    {
        if ($node instanceof Node\Stmt\ClassLike && $node->name !== null) {
            array_pop($this->classStack);
        } elseif ($node instanceof Node\Stmt\ClassMethod || $node instanceof Node\Stmt\Function_) {
            array_pop($this->unitStack);
            array_pop($this->varStack);
        }
        return null;
    }

    private function fq(?Node\Name $n): ?string
    {
        return $n === null ? null : '\\' . ltrim($n->toString(), '\\');
    }

    private function enterClass(Node\Stmt\ClassLike $node): void
    {
        if ($node->name === null) {           // anonymous class: skip, keep context honest
            $this->classStack[] = '\\@anon';
            return;
        }
        $fqcn = '\\' . ltrim(($node->namespacedName ?? $node->name)->toString(), '\\');
        $extends = [];
        $implements = [];
        if ($node instanceof Node\Stmt\Class_) {
            if ($node->extends) { $extends[] = $this->fq($node->extends); }
            foreach ($node->implements as $i) { $implements[] = $this->fq($i); }
        } elseif ($node instanceof Node\Stmt\Interface_) {
            foreach ($node->extends as $i) { $extends[] = $this->fq($i); }
        }
        $traits = [];
        foreach ($node->getTraitUses() as $use) {
            foreach ($use->traits as $t) { $traits[] = $this->fq($t); }
        }
        $props = [];
        foreach ($node->getProperties() as $p) {
            $type = $this->typeString($p->type);
            foreach ($p->props as $pp) { $props[] = ['name' => $pp->name->toString(), 'type' => $type]; }
        }
        $this->index->classes[$fqcn] = [
            'name' => $fqcn, 'kind' => $this->classKind($node),
            'extends' => array_filter($extends), 'implements' => array_filter($implements),
            'traits' => array_filter($traits), 'props' => $props, 'methods' => [],
        ];
        $this->classStack[] = $fqcn;
    }

    private function classKind(Node\Stmt\ClassLike $n): string
    {
        return match (true) {
            $n instanceof Node\Stmt\Interface_ => 'interface',
            $n instanceof Node\Stmt\Trait_ => 'trait',
            default => 'class',
        };
    }

    private function enterUnit(Node\FunctionLike $node, string $kind): void
    {
        $name = $node->name->toString();
        if ($kind === 'method') {
            $class = end($this->classStack) ?: '\\@global';
            $key = "$class::$name";
            $public = $node->isPublic();
        } else {
            $class = null;
            $key = '\\' . ltrim(($node->namespacedName ?? $node->name)->toString(), '\\');
            $public = true;
        }
        $params = [];
        foreach ($node->getParams() as $p) {
            $params[] = ['name' => $p->var instanceof Node\Expr\Variable ? (string) $p->var->name : '?',
                         'type' => $this->typeString($p->type)];
        }
        $this->index->addUnit([
            'key' => $key, 'name' => $name, 'class' => $class, 'kind' => $kind,
            'public' => $public, 'params' => $params,
            'takes_input' => $this->takesInput($params, $name, $public),
            'file' => $this->file, 'line' => $node->getStartLine(),
            'conditions' => [], 'calls' => [],
        ]);
        if ($class !== null && isset($this->index->classes[$class])) {
            $this->index->classes[$class]['methods'][] = $key;
        }
        // seed local variable types from class-typed parameters (e.g. render(Node $n))
        $vars = [];
        foreach ($node->getParams() as $p) {
            if ($p->var instanceof Node\Expr\Variable && is_string($p->var->name)) {
                $t = $this->typeString($p->type);
                if (str_starts_with(ltrim($t, '?'), '\\')) { $vars[$p->var->name] = ltrim($t, '?'); }
            }
        }
        $this->unitStack[] = $key;
        $this->varStack[] = $vars;
    }

    private function recordInsideUnit(Node $node): void
    {
        $key = end($this->unitStack);
        // track `$var = new Class(...)` so a later `$var->m()` resolves precisely
        if ($node instanceof Node\Expr\Assign
            && $node->var instanceof Node\Expr\Variable && is_string($node->var->name)
            && $node->expr instanceof Node\Expr\New_ && $node->expr->class instanceof Node\Name) {
            $this->varStack[count($this->varStack) - 1][$node->var->name] = $this->fq($node->expr->class);
            return;
        }
        if ($node instanceof Node\Expr\MethodCall || $node instanceof Node\Expr\NullsafeMethodCall) {
            [$recv, $recvClass] = $this->receiver($node->var);
            $this->index->units[$key]['calls'][] = [
                'kind' => 'method',
                'name' => $node->name instanceof Node\Identifier ? $node->name->toString() : null,
                'recv' => $recv, 'class' => $recvClass, 'line' => $node->getStartLine(),
            ];
        } elseif ($node instanceof Node\Expr\StaticCall) {
            $recv = $this->staticReceiver($node->class);
            // only a real class name is a target class; self/static/parent resolve
            // against the ENCLOSING class (keeping 'class' null makes resolve() use it).
            $class = ($recv === 'typed' && $node->class instanceof Node\Name) ? $this->fq($node->class) : null;
            $this->index->units[$key]['calls'][] = [
                'kind' => 'static', 'recv' => $recv, 'class' => $class,
                'name' => $node->name instanceof Node\Identifier ? $node->name->toString() : null,
                'line' => $node->getStartLine(),
            ];
        } elseif ($node instanceof Node\Expr\FuncCall && $node->name instanceof Node\Name) {
            $this->index->units[$key]['calls'][] = [
                'kind' => 'func', 'name' => $node->name->toString(),
                'recv' => 'none', 'class' => null, 'line' => $node->getStartLine(),
            ];
        } elseif ($node instanceof Node\Expr\New_ && $node->class instanceof Node\Name) {
            $this->index->units[$key]['calls'][] = [
                'kind' => 'new', 'name' => '__construct',
                'recv' => 'typed', 'class' => $this->fq($node->class), 'line' => $node->getStartLine(),
            ];
        } elseif ($node instanceof Node\Stmt\If_ || $node instanceof Node\Stmt\ElseIf_) {
            $this->recordCondition($key, $node->cond, $node->getStartLine());
        } elseif ($node instanceof Node\Stmt\While_ || $node instanceof Node\Stmt\Do_) {
            $this->recordCondition($key, $node->cond, $node->getStartLine());
        }
    }

    /** Record an if/while condition, flagging the depth/size guards the LLM should weigh. */
    private function recordCondition(string $key, Node\Expr $cond, int $line): void
    {
        $text = $this->printer->prettyPrintExpr($cond);
        $guardish = (bool) preg_match('/\b(depth|level|nest|limit|max|count|strlen|mb_strlen|sizeof|recursion|steps?|budget|remaining)\b/i', $text);
        $this->index->units[$key]['conditions'][] = [
            'line' => $line, 'text' => mb_substr($text, 0, 200), 'guardish' => $guardish,
        ];
    }

    /** @return array{0:string,1:?string} [receiver kind, receiver FQCN if known] */
    private function receiver(Node\Expr $var): array
    {
        if ($var instanceof Node\Expr\Variable && $var->name === 'this') { return ['this', null]; }
        // `(new Foo())->m()` — the receiver type is known, so resolve precisely and
        // avoid the self-loop that global name-based CHA would otherwise invent.
        if ($var instanceof Node\Expr\New_ && $var->class instanceof Node\Name) {
            return ['typed', $this->fq($var->class)];
        }
        // `$var->m()` where $var was `new Foo()` or a Foo-typed parameter
        if ($var instanceof Node\Expr\Variable && is_string($var->name)) {
            $known = $this->varStack[count($this->varStack) - 1][$var->name] ?? null;
            if ($known !== null) { return ['typed', $known]; }
        }
        return ['unknown', null];
    }

    private function staticReceiver(Node $class): string
    {
        if ($class instanceof Node\Name) {
            return match ($class->toString()) { 'self' => 'self', 'static' => 'static', 'parent' => 'parent', default => 'typed' };
        }
        return 'unknown';
    }

    private function typeString(?Node $type): string
    {
        return match (true) {
            $type === null => 'mixed',
            $type instanceof Node\Identifier => $type->toString(),
            $type instanceof Node\Name => '\\' . ltrim($type->toString(), '\\'),
            $type instanceof Node\NullableType => '?' . $this->typeString($type->type),
            $type instanceof Node\UnionType, $type instanceof Node\IntersectionType =>
                implode($type instanceof Node\UnionType ? '|' : '&',
                    array_map(fn($t) => $this->typeString($t), $type->types)),
            default => 'mixed',
        };
    }

    /** Does this unit accept untrusted input: an entry point for the Trigger check? */
    private function takesInput(array $params, string $name, bool $public): bool
    {
        if (!$public) { return false; }
        $apiName = (bool) preg_match('/^(parse|load|decode|unserial|read|render|convert|from|format|eval|compile|lint|validate|process|transform|interpret|run|scan|tokeniz|lex)/i', $name);
        foreach ($params as $p) {
            $base = ltrim(strtolower($p['type']), '?');
            foreach (explode('|', $base) as $alt) {
                if (in_array($alt, ['mixed', 'string', 'array', 'iterable', 'object', '\\stringable', 'self', 'static'], true)
                    || str_starts_with($alt, '\\')) {
                    return true;   // stringy / arrayish / object input surface
                }
            }
        }
        return $apiName && $params !== [];
    }
}
