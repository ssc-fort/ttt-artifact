namespace Ttt.Analysis;

using Mono.Cecil;

/// <summary>
/// Namespace-based noise filters that keep the TTT analysis focused on the library under test.
/// The .NET counterpart of <c>detect/Pkg.java</c>.
///
/// <para>Two filters:</para>
/// <list type="bullet">
///   <item><see cref="Denied"/> — BCL/runtime plumbing that should never be treated as a composite
///   (exceptions, reflection metadata, I/O, threading, …). <c>System.Collections.*</c> is
///   deliberately KEPT, because collection nesting is a legitimate TTT composite topology — the
///   same exception the Java side makes for <c>java.util.*</c>.</item>
///   <item><see cref="Reflective"/> — reflection / expression-tree machinery that call-path search
///   must not wander into, which is what fabricates <c>ToString() -&gt; GetType() -&gt; …</c>
///   witnesses.</item>
/// </list>
/// </summary>
public static class Ns
{
    /// Namespaces kept despite living under System.* — the collection analogue of java.util.*.
    private static readonly string[] Keep =
    {
        "System.Collections",
    };

    /// BCL/runtime plumbing namespaces that are never interesting composites.
    private static readonly string[] Deny =
    {
        "System", "Microsoft", "Internal", "Interop", "FxResources", "<CppImplementationDetails>",
    };

    /// Reflection / expression-tree / dynamic machinery — do not follow call edges into these.
    private static readonly string[] Reflect =
    {
        "System.Reflection", "System.Linq.Expressions", "System.Runtime.CompilerServices",
        "System.Runtime.Serialization", "System.ComponentModel", "System.Dynamic",
    };

    private static bool Under(string ns, string[] prefixes)
    {
        foreach (var p in prefixes)
        {
            if (ns == p || ns.StartsWith(p + ".", StringComparison.Ordinal)) return true;
        }
        return false;
    }

    /// Namespace of a type, walking out of any nesting (a nested type carries the outer namespace).
    public static string NamespaceOf(TypeDefinition? t)
    {
        while (t != null && t.IsNested && t.DeclaringType != null) t = t.DeclaringType;
        return t?.Namespace ?? string.Empty;
    }

    /// True if <paramref name="t"/> is BCL/runtime plumbing that should not be a composite
    /// (System.Collections.* excepted).
    public static bool Denied(TypeDefinition? t)
    {
        if (t == null) return false;
        var ns = NamespaceOf(t);
        if (Under(ns, Keep)) return false;      // keep collections — legitimate composites
        return Under(ns, Deny);
    }

    /// True if <paramref name="t"/> is reflection machinery to prune from call-path search.
    public static bool Reflective(TypeDefinition? t)
    {
        if (t == null) return true;             // unresolved target -> treat as opaque
        return Under(NamespaceOf(t), Reflect);
    }

    /// True if the assembly is part of the runtime/BCL rather than the library under analysis.
    public static bool FrameworkAssembly(string name) =>
        name is "mscorlib" or "netstandard" or "WindowsBase"
        || name.StartsWith("System", StringComparison.Ordinal)
        || name.StartsWith("Microsoft.", StringComparison.Ordinal)
        || name.StartsWith("Internal.", StringComparison.Ordinal);
}
