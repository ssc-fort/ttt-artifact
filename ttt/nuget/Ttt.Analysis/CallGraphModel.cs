namespace Ttt.Analysis;

using Mono.Cecil;
using Mono.Cecil.Cil;

/// <summary>
/// A CHA call graph over IL, plus the two questions the traversal and trigger detectors ask of it:
/// (1) is a method recursive (does it lie on a call-graph cycle), and (2) is a method reachable
/// from an entry point (and by what path). The .NET counterpart of
/// <c>detect/CallGraphModel.java</c> — except that there is no Soot here to build the graph, so
/// this class builds it as well as queries it.
///
/// <para>Edges come from every <c>call</c>/<c>callvirt</c>/<c>newobj</c> operand in a method body,
/// plus <c>ldftn</c>/<c>ldvirtftn</c> operands, which is the cheapest sound-enough approximation of
/// a delegate or event invocation: the method whose address is taken is assumed to be called. For a
/// virtual or interface callee, CHA adds every override of it among the relevant types.</para>
///
/// <para>Recursion is membership in a non-trivial strongly-connected component, or a direct
/// self-edge, via an iterative Tarjan — the same construction, unchanged, as the Java side.</para>
/// </summary>
public sealed class CallGraphModel
{
    private readonly HashSet<MethodDefinition> _relevant;
    private readonly Dictionary<MethodDefinition, List<MethodDefinition>> _adj = new();
    private readonly Dictionary<MethodDefinition, int> _sccId = new();
    private readonly Dictionary<int, int> _sccSize = new();
    private readonly HashSet<MethodDefinition> _selfRecursive = new();

    /// name|arity|paramTypes -> every relevant method with that shape, for CHA dispatch.
    private readonly Dictionary<string, List<MethodDefinition>> _bySignature = new(StringComparer.Ordinal);
    private readonly Dictionary<MethodDefinition, List<MethodDefinition>> _chaCache = new();

    public int EdgeCount { get; private set; }

    public CallGraphModel(IEnumerable<MethodDefinition> relevant)
    {
        _relevant = new HashSet<MethodDefinition>(relevant);
        foreach (var m in _relevant)
        {
            var key = SignatureKey(m);
            if (!_bySignature.TryGetValue(key, out var list)) _bySignature[key] = list = new List<MethodDefinition>();
            list.Add(m);
        }
        Build();
        ComputeSccs();
        ComputeSelfEdges();
    }

    public IReadOnlyCollection<MethodDefinition> Methods => _relevant;

    // ---------------------------------------------------------------- construction

    private static string SignatureKey(MethodReference m)
    {
        // The simple name: an explicit interface implementation is named "Ns.IFace.Method" in IL,
        // and CHA has to match it against the interface's own "Method".
        var name = m.Name;
        var dot = name.LastIndexOf('.');
        if (dot >= 0 && dot < name.Length - 1) name = name.Substring(dot + 1);
        var ps = string.Join(",", m.Parameters.Select(p => p.ParameterType.FullName));
        return $"{name}|{m.Parameters.Count}|{ps}";
    }

    private void Build()
    {
        foreach (var m in _relevant)
        {
            if (!m.HasBody) continue;
            MethodBody body;
            try { body = m.Body; } catch { continue; }

            List<MethodDefinition>? outs = null;
            foreach (var ins in body.Instructions)
            {
                if (ins.Operand is not MethodReference mref) continue;
                var code = ins.OpCode.Code;
                var isCall = code is Code.Call or Code.Callvirt or Code.Newobj or Code.Ldftn or Code.Ldvirtftn;
                if (!isCall) continue;

                var callee = Types.Resolve(mref);
                if (callee == null) continue;

                outs ??= Edges(m);
                if (_relevant.Contains(callee)) AddEdge(outs, callee);

                // CHA: a virtual/interface call may land on any override among the relevant types.
                if (code is Code.Callvirt or Code.Ldvirtftn && (callee.IsVirtual || callee.DeclaringType.IsInterface))
                {
                    foreach (var impl in ChaTargets(callee)) AddEdge(outs, impl);
                }
            }
        }
    }

    private List<MethodDefinition> Edges(MethodDefinition m)
    {
        if (!_adj.TryGetValue(m, out var list)) _adj[m] = list = new List<MethodDefinition>();
        return list;
    }

    private void AddEdge(List<MethodDefinition> outs, MethodDefinition target)
    {
        if (outs.Contains(target)) return;
        outs.Add(target);
        EdgeCount++;
    }

    /// Every relevant override/implementation of <paramref name="baseMethod"/>.
    private List<MethodDefinition> ChaTargets(MethodDefinition baseMethod)
    {
        if (_chaCache.TryGetValue(baseMethod, out var cached)) return cached;
        var outp = new List<MethodDefinition>();
        if (_bySignature.TryGetValue(SignatureKey(baseMethod), out var candidates))
        {
            var declaring = baseMethod.DeclaringType;
            foreach (var c in candidates)
            {
                if (c == baseMethod) continue;
                if (c.IsStatic != baseMethod.IsStatic) continue;
                if (c.ReturnType.FullName != baseMethod.ReturnType.FullName) continue;
                if (Types.IsSubtype(c.DeclaringType, declaring)) outp.Add(c);
            }
        }
        _chaCache[baseMethod] = outp;
        return outp;
    }

    // ---------------------------------------------------------------- queries

    private List<MethodDefinition> Succ(MethodDefinition m) =>
        _adj.TryGetValue(m, out var l) ? l : new List<MethodDefinition>(0);

    private void ComputeSelfEdges()
    {
        foreach (var m in _relevant)
        {
            if (Succ(m).Contains(m)) _selfRecursive.Add(m);
        }
    }

    /// A method is recursive iff it self-calls or sits in an SCC of size &gt; 1.
    public bool IsRecursive(MethodDefinition m)
    {
        if (_selfRecursive.Contains(m)) return true;
        return _sccId.TryGetValue(m, out var id) && _sccSize.GetValueOrDefault(id, 1) > 1;
    }

    /// True if calling <paramref name="callee"/> from <paramref name="caller"/> continues the recursion.
    public bool SameCycle(MethodDefinition caller, MethodDefinition callee)
    {
        if (caller == callee) return true;
        if (!_sccId.TryGetValue(caller, out var a) || !_sccId.TryGetValue(callee, out var b)) return false;
        return a == b && _sccSize.GetValueOrDefault(a, 1) > 1;
    }

    public List<MethodDefinition> RecursiveMethods() => _relevant.Where(IsRecursive).ToList();

    /// BFS from <paramref name="entry"/>; returns a call path <c>entry … target</c> or null.
    public List<MethodDefinition>? PathFrom(MethodDefinition entry, MethodDefinition target)
    {
        var parent = new Dictionary<MethodDefinition, MethodDefinition?> { [entry] = null };
        var q = new Queue<MethodDefinition>();
        q.Enqueue(entry);
        while (q.Count > 0)
        {
            var m = q.Dequeue();
            if (m == target) return Rebuild(parent, target);
            foreach (var t in Succ(m))
            {
                // Never route a call path through reflection machinery unless the target itself
                // lives there — that is what fabricates ToString() -> reflection witnesses.
                if (t != target && Ns.Reflective(t.DeclaringType)) continue;
                if (parent.ContainsKey(t)) continue;
                parent[t] = m;
                q.Enqueue(t);
            }
        }
        return null;
    }

    private static List<MethodDefinition> Rebuild(
        Dictionary<MethodDefinition, MethodDefinition?> parent, MethodDefinition target)
    {
        var path = new List<MethodDefinition>();
        MethodDefinition? cur = target;
        while (cur != null)
        {
            path.Add(cur);
            cur = parent.TryGetValue(cur, out var p) ? p : null;
        }
        path.Reverse();
        return path;
    }

    // ---------------------------------------------------------------- Tarjan (iterative)

    private int _index;
    private int _nextScc;

    private void ComputeSccs()
    {
        var idx = new Dictionary<MethodDefinition, int>();
        var low = new Dictionary<MethodDefinition, int>();
        var onStack = new HashSet<MethodDefinition>();
        var stack = new Stack<MethodDefinition>();
        foreach (var m in _relevant)
        {
            if (!idx.ContainsKey(m)) Tarjan(m, idx, low, onStack, stack);
        }
    }

    private void Tarjan(MethodDefinition root,
                        Dictionary<MethodDefinition, int> idx,
                        Dictionary<MethodDefinition, int> low,
                        HashSet<MethodDefinition> onStack,
                        Stack<MethodDefinition> stack)
    {
        var work = new Stack<MethodDefinition>();
        var iters = new Stack<IEnumerator<MethodDefinition>>();
        work.Push(root);
        iters.Push(Succ(root).GetEnumerator());
        idx[root] = _index; low[root] = _index; _index++;
        stack.Push(root); onStack.Add(root);

        while (work.Count > 0)
        {
            var v = work.Peek();
            var it = iters.Peek();
            var descended = false;
            while (it.MoveNext())
            {
                var w = it.Current;
                if (!idx.ContainsKey(w))
                {
                    idx[w] = _index; low[w] = _index; _index++;
                    stack.Push(w); onStack.Add(w);
                    work.Push(w); iters.Push(Succ(w).GetEnumerator());
                    descended = true;
                    break;
                }
                if (onStack.Contains(w)) low[v] = Math.Min(low[v], idx[w]);
            }
            if (descended) continue;

            if (low[v] == idx[v])
            {
                var id = _nextScc++;
                var size = 0;
                MethodDefinition w;
                do
                {
                    w = stack.Pop(); onStack.Remove(w);
                    _sccId[w] = id; size++;
                } while (w != v);
                _sccSize[id] = size;
            }
            work.Pop(); iters.Pop();
            if (work.Count > 0)
            {
                var p = work.Peek();
                low[p] = Math.Min(low[p], low[v]);
            }
        }
    }
}
