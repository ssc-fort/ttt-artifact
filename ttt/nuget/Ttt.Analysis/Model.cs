namespace Ttt.Analysis;

using Mono.Cecil;

/// A Composite topology (Definition 4): container <c>Container</c> associates to component
/// <c>Component</c> through <c>Field</c> (optionally via the holder type <c>Intermediate</c>),
/// and <c>Container</c> is a subtype of <c>Component</c>.
public sealed record Composite(
    TypeDefinition Container,
    TypeDefinition Component,
    FieldDefinition? Field,
    TypeDefinition? Intermediate,
    string Kind)
{
    public override string ToString()
    {
        var via = Intermediate == null ? "" : $" via {Intermediate.Name}";
        return $"{Container.FullName} -> {Component.FullName} [{Kind}] ({Types.FieldDisplay(Field)}{via})";
    }
}

/// A Traversal (Definition 5): a recursive method over a composite, optionally with the
/// heap-descent flow confirmed inside the body.
public sealed record Traversal(MethodDefinition Method, TypeDefinition ComponentType, bool FlowConfirmed)
{
    public override string ToString() =>
        $"{Types.MethodSignature(Method)}   (component {ComponentType.FullName}) " +
        $"[{(FlowConfirmed ? "confirmed" : "unconfirmed")}]";
}

/// A Trigger (Definition 6): a traversal reachable from a public entry point, with the witnessing
/// call path.
public sealed record Trigger(MethodDefinition EntryPoint, Traversal Traversal, List<MethodDefinition> CallPath)
{
    public override string ToString() =>
        $"{Types.MethodSignature(Traversal.Method)}   <- entry {Types.MethodSignature(EntryPoint)}";
}
