namespace Ttt.Analysis;

using Mono.Cecil;
using Mono.Cecil.Cil;

/// <summary>
/// Detects Traversals (Definition 5): recursive methods that receive a composite (as the receiver
/// or a parameter) and whose recursive call descends into a child reached through a field, array or
/// collection access of that composite — a heap-access path from parameter to recursive-call
/// argument. The .NET counterpart of <c>detect/TraversalDetector.java</c>.
///
/// <para>The heap-flow check is intra-procedural, like the Java one, but IL is a stack machine
/// rather than Jimple's three-address code, so the taint has to be carried on a simulated operand
/// stack as well as in locals and arguments. <see cref="FlowsToRecursiveCall"/> walks the
/// instruction list linearly to a fixpoint over locals/arguments, and clears the simulated stack at
/// every branch target and after every branch, return or throw — the standard conservative
/// approximation that avoids a full CFG with stack merging. Taint that has to survive a block
/// boundary therefore has to pass through a local, which is what the C# compiler emits anyway.</para>
/// </summary>
public sealed class TraversalDetector
{
    private readonly CallGraphModel _cg;
    private readonly HashSet<string> _compositeTypes = new(StringComparer.Ordinal);
    private readonly Dictionary<string, TypeDefinition> _byName = new(StringComparer.Ordinal);

    /// Object-identity / formatting methods that produce spurious traversals.
    private static readonly HashSet<string> Identity = new(StringComparer.Ordinal)
    {
        "ToString", "GetHashCode", "Equals", "Clone", "Finalize", "CompareTo", "Dispose",
        "op_Equality", "op_Inequality",
    };

    public TraversalDetector(CallGraphModel cg, IEnumerable<Composite> composites)
    {
        _cg = cg;
        foreach (var c in composites)
        {
            Remember(c.Container);
            Remember(c.Component);
            if (c.Intermediate != null) Remember(c.Intermediate);
        }
    }

    private void Remember(TypeDefinition t)
    {
        if (_compositeTypes.Add(t.FullName)) _byName[t.FullName] = t;
    }

    public List<Traversal> Detect(IEnumerable<MethodDefinition> methods)
    {
        var outp = new List<Traversal>();
        foreach (var m in methods)
        {
            if (Identity.Contains(m.Name)) continue;
            if (Ns.Denied(m.DeclaringType)) continue;
            if (!_cg.IsRecursive(m)) continue;
            var comp = CompositeParam(m);
            if (comp == null) continue;
            var confirmed = m.HasBody && FlowsToRecursiveCall(m);
            outp.Add(new Traversal(m, comp, confirmed));
        }
        return outp;
    }

    /// Methods whose receiver or a parameter is a composite type (the Table 3
    /// "Methods (composite)" metric).
    public bool HasCompositeParam(MethodDefinition m) => CompositeParam(m) != null;

    private TypeDefinition? CompositeParam(MethodDefinition m)
    {
        if (m.HasThis && Related(m.DeclaringType)) return _byName[m.DeclaringType.FullName];
        foreach (var p in m.Parameters)
        {
            var d = CompositeOf(p.ParameterType);
            if (d != null) return d;
        }
        return null;
    }

    private bool Related(TypeDefinition? t) => t != null && _compositeTypes.Contains(t.FullName);

    /// The composite named by a type, looking through arrays, by-refs and generic arguments —
    /// a `List&lt;Node&gt;` parameter is as much a handle on the composite as a `Node` one.
    private TypeDefinition? CompositeOf(TypeReference t)
    {
        foreach (var c in Types.ComponentTypes(t))
        {
            if (Related(c)) return _byName[c.FullName];
        }
        return null;
    }

    // ------------------------------------------------------------------ IL taint

    private bool FlowsToRecursiveCall(MethodDefinition m)
    {
        MethodBody body;
        try { body = m.Body; } catch { return false; }
        if (body.Instructions.Count == 0) return false;

        var slots = m.Parameters.Count + (m.HasThis ? 1 : 0);
        var argTaint = new bool[Math.Max(slots, 1)];
        var seeded = false;
        if (m.HasThis && Related(m.DeclaringType)) { argTaint[0] = true; seeded = true; }
        for (var i = 0; i < m.Parameters.Count; i++)
        {
            if (CompositeOf(m.Parameters[i].ParameterType) == null) continue;
            argTaint[i + (m.HasThis ? 1 : 0)] = true;
            seeded = true;
        }
        if (!seeded) return false;

        var localTaint = new bool[Math.Max(body.Variables.Count, 1)];
        var resets = ResetPoints(body);

        // Fixpoint over locals/arguments: a linear pass propagates forward, so a backward edge
        // (a loop) needs another pass to see the taint. Five passes is the same bound the JS
        // analyser uses for its own fixpoint, and converges long before that in practice.
        for (var pass = 0; pass < 5; pass++)
        {
            var changed = false;
            if (Walk(m, body, argTaint, localTaint, resets, ref changed)) return true;
            if (!changed) break;
        }
        return false;
    }

    /// One linear pass. Returns true as soon as a tainted value reaches the receiver or an argument
    /// of a call that continues the recursion.
    private bool Walk(MethodDefinition m, MethodBody body, bool[] argTaint, bool[] localTaint,
                      HashSet<Instruction> resets, ref bool changed)
    {
        var stack = new List<bool>();

        bool Pop()
        {
            if (stack.Count == 0) return false;        // underflow at a merge point: unknown -> clean
            var v = stack[^1];
            stack.RemoveAt(stack.Count - 1);
            return v;
        }
        void Push(bool v) => stack.Add(v);
        void PopN(int n) { for (var i = 0; i < n; i++) Pop(); }

        foreach (var ins in body.Instructions)
        {
            if (resets.Contains(ins)) stack.Clear();

            switch (ins.OpCode.Code)
            {
                // ---- argument loads
                case Code.Ldarg_0: Push(Arg(argTaint, 0)); break;
                case Code.Ldarg_1: Push(Arg(argTaint, 1)); break;
                case Code.Ldarg_2: Push(Arg(argTaint, 2)); break;
                case Code.Ldarg_3: Push(Arg(argTaint, 3)); break;
                case Code.Ldarg:
                case Code.Ldarg_S:
                case Code.Ldarga:
                case Code.Ldarga_S:
                    Push(Arg(argTaint, ArgSlot(m, ins)));
                    break;
                case Code.Starg:
                case Code.Starg_S:
                {
                    var slot = ArgSlot(m, ins);
                    var v = Pop();
                    if (v && slot >= 0 && slot < argTaint.Length && !argTaint[slot]) { argTaint[slot] = true; changed = true; }
                    break;
                }

                // ---- local loads/stores
                case Code.Ldloc_0: Push(Local(localTaint, 0)); break;
                case Code.Ldloc_1: Push(Local(localTaint, 1)); break;
                case Code.Ldloc_2: Push(Local(localTaint, 2)); break;
                case Code.Ldloc_3: Push(Local(localTaint, 3)); break;
                case Code.Ldloc:
                case Code.Ldloc_S:
                case Code.Ldloca:
                case Code.Ldloca_S:
                    Push(Local(localTaint, VarSlot(ins)));
                    break;
                case Code.Stloc_0: Store(localTaint, 0, Pop(), ref changed); break;
                case Code.Stloc_1: Store(localTaint, 1, Pop(), ref changed); break;
                case Code.Stloc_2: Store(localTaint, 2, Pop(), ref changed); break;
                case Code.Stloc_3: Store(localTaint, 3, Pop(), ref changed); break;
                case Code.Stloc:
                case Code.Stloc_S:
                    Store(localTaint, VarSlot(ins), Pop(), ref changed);
                    break;

                // ---- heap-access path: a field load off a tainted base stays tainted
                case Code.Ldfld:
                case Code.Ldflda:
                    Push(Pop());
                    break;
                case Code.Stfld: PopN(2); break;
                case Code.Ldsfld:
                case Code.Ldsflda:
                    Push(false);
                    break;
                case Code.Stsfld: PopN(1); break;

                // ---- array-element load off a tainted array stays tainted
                case Code.Ldelem_Any:
                case Code.Ldelem_I:
                case Code.Ldelem_I1:
                case Code.Ldelem_I2:
                case Code.Ldelem_I4:
                case Code.Ldelem_I8:
                case Code.Ldelem_R4:
                case Code.Ldelem_R8:
                case Code.Ldelem_Ref:
                case Code.Ldelem_U1:
                case Code.Ldelem_U2:
                case Code.Ldelem_U4:
                case Code.Ldelema:
                {
                    Pop();                 // index
                    Push(Pop());           // array taint flows to the element
                    break;
                }

                // ---- taint-preserving conversions
                case Code.Castclass:
                case Code.Isinst:
                case Code.Unbox:
                case Code.Unbox_Any:
                case Code.Box:
                case Code.Dup:
                {
                    if (ins.OpCode.Code == Code.Dup)
                    {
                        var v = Pop(); Push(v); Push(v);
                    }
                    else Push(Pop());
                    break;
                }

                // ---- calls
                case Code.Call:
                case Code.Callvirt:
                case Code.Newobj:
                {
                    if (ins.Operand is not MethodReference mref) { PopN(1); break; }
                    var isNew = ins.OpCode.Code == Code.Newobj;
                    var hasThis = !isNew && mref.HasThis;
                    var argc = mref.Parameters.Count;

                    var args = new bool[argc];
                    for (var i = argc - 1; i >= 0; i--) args[i] = Pop();
                    var receiver = hasThis && Pop();

                    var callee = Types.Resolve(mref);
                    if (callee != null && !isNew && _cg.SameCycle(m, callee))
                    {
                        // the recursive call: a tainted receiver or argument is the heap descent
                        if (receiver || args.Any(a => a)) return true;
                    }

                    var returns = isNew || mref.ReturnType.FullName != "System.Void";
                    if (returns) Push(ResultTaint(mref, isNew, receiver, args));
                    break;
                }
                case Code.Calli:
                    stack.Clear();
                    break;

                default:
                {
                    var pop = PopCount(ins, m, out var clearAll);
                    if (clearAll) stack.Clear(); else PopN(pop);
                    var push = PushCount(ins);
                    for (var i = 0; i < push; i++) Push(false);
                    break;
                }
            }

            switch (ins.OpCode.FlowControl)
            {
                case FlowControl.Branch:
                case FlowControl.Return:
                case FlowControl.Throw:
                    stack.Clear();
                    break;
            }
        }
        return false;
    }

    /// Taint of a call's result. A value read out of a tainted container is tainted — that is how a
    /// collection accessor (`List&lt;T&gt;.get_Item`, `IEnumerator.get_Current`, `Dictionary.TryGetValue`'s
    /// enumerators, a LINQ operator) continues a heap-access path.
    private static bool ResultTaint(MethodReference mref, bool isNew, bool receiver, bool[] args)
    {
        if (receiver) return true;
        if (!args.Any(a => a)) return false;
        var declaring = Types.Resolve(mref.DeclaringType);
        if (declaring == null) return false;
        var ns = Ns.NamespaceOf(declaring);
        var collectionish = ns.StartsWith("System.Collections", StringComparison.Ordinal)
                            || ns.StartsWith("System.Linq", StringComparison.Ordinal);
        // `new List<Node>(children)` / `children.Select(...)`: the wrapper inherits the taint.
        return collectionish || (isNew && Types.IsContainerType(mref.DeclaringType));
    }

    private static bool Arg(bool[] argTaint, int slot) =>
        slot >= 0 && slot < argTaint.Length && argTaint[slot];

    private static bool Local(bool[] localTaint, int slot) =>
        slot >= 0 && slot < localTaint.Length && localTaint[slot];

    private static void Store(bool[] localTaint, int slot, bool v, ref bool changed)
    {
        if (!v || slot < 0 || slot >= localTaint.Length || localTaint[slot]) return;
        localTaint[slot] = true;
        changed = true;
    }

    private static int ArgSlot(MethodDefinition m, Instruction ins) =>
        ins.Operand is ParameterDefinition p ? p.Index + (m.HasThis ? 1 : 0) : -1;

    private static int VarSlot(Instruction ins) =>
        ins.Operand is VariableDefinition v ? v.Index : -1;

    /// Instructions where the operand stack has to be treated as unknown: branch targets and
    /// exception-handler entry points.
    private static HashSet<Instruction> ResetPoints(MethodBody body)
    {
        var resets = new HashSet<Instruction>();
        foreach (var ins in body.Instructions)
        {
            switch (ins.Operand)
            {
                case Instruction t: resets.Add(t); break;
                case Instruction[] ts: foreach (var t in ts) resets.Add(t); break;
            }
        }
        foreach (var h in body.ExceptionHandlers)
        {
            if (h.TryStart != null) resets.Add(h.TryStart);
            if (h.HandlerStart != null) resets.Add(h.HandlerStart);
            if (h.FilterStart != null) resets.Add(h.FilterStart);
        }
        return resets;
    }

    /// Generic operand-stack arithmetic for everything not handled above, read off the opcode's
    /// declared stack behaviour so the long tail of IL does not have to be enumerated.
    private static int PopCount(Instruction ins, MethodDefinition m, out bool clearAll)
    {
        clearAll = false;
        switch (ins.OpCode.StackBehaviourPop)
        {
            case StackBehaviour.Pop0: return 0;
            case StackBehaviour.Pop1:
            case StackBehaviour.Popi:
            case StackBehaviour.Popref:
                return 1;
            case StackBehaviour.Pop1_pop1:
            case StackBehaviour.Popi_pop1:
            case StackBehaviour.Popi_popi:
            case StackBehaviour.Popi_popi8:
            case StackBehaviour.Popi_popr4:
            case StackBehaviour.Popi_popr8:
            case StackBehaviour.Popref_pop1:
            case StackBehaviour.Popref_popi:
                return 2;
            case StackBehaviour.Popi_popi_popi:
            case StackBehaviour.Popref_popi_popi:
            case StackBehaviour.Popref_popi_popi8:
            case StackBehaviour.Popref_popi_popr4:
            case StackBehaviour.Popref_popi_popr8:
            case StackBehaviour.Popref_popi_popref:
                return 3;
            case StackBehaviour.PopAll:
                clearAll = true;
                return 0;
            case StackBehaviour.Varpop:
                // `ret` is the only Varpop left here (call/calli are handled above).
                return m.ReturnType.FullName == "System.Void" ? 0 : 1;
            default:
                return 0;
        }
    }

    private static int PushCount(Instruction ins) => ins.OpCode.StackBehaviourPush switch
    {
        StackBehaviour.Push0 => 0,
        StackBehaviour.Push1 or StackBehaviour.Pushi or StackBehaviour.Pushi8
            or StackBehaviour.Pushr4 or StackBehaviour.Pushr8 or StackBehaviour.Pushref => 1,
        StackBehaviour.Push1_push1 => 2,
        _ => 0,
    };
}
