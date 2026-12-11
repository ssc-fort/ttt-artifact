namespace Ttt.Fixtures;

// Known-answer calibration targets for ttt/nuget/Ttt.Analysis, in the spirit of ttt/go/fixtures and the
// Java samples/fixtures: two positive controls (one direct composite, one indirect through a holder
// type) and a negative control with the identical recursive shape but no composite.
//
// ../calibrate.sh publishes this project and asserts the analyser's verdict on each.

// ---------------------------------------------------------------- positive control 1: direct composite
//
// The near-universal parser shape: a node type whose children are a collection of the same type.
// Topology: TreeNode -> TreeNode [COLLECTION] (Children).
public sealed class TreeNode
{
    public List<TreeNode> Children { get; } = new();
    public string? Value { get; set; }
}

public static class TreeWalker
{
    /// Traversal: recursive, takes the composite, and descends through Children to the recursive
    /// call — a heap-access path from parameter to recursive-call argument.
    public static int Walk(TreeNode node)
    {
        var n = 1;
        foreach (var child in node.Children) n += Walk(child);
        return n;
    }
}

public static class TreeParser
{
    /// Trigger: a public entry point that reaches TreeWalker.Walk.
    public static int Parse(string text)
    {
        var root = new TreeNode { Value = text };
        var cur = root;
        foreach (var c in text)
        {
            if (c != '[') continue;
            var child = new TreeNode();
            cur.Children.Add(child);
            cur = child;
        }
        return TreeWalker.Walk(root);
    }
}

// ---------------------------------------------------------------- positive control 2: indirect composite
//
// The SnakeYAML NodeTuple shape: the container's field holds a holder type, and the holder's fields
// reach back to the container's own type. Topology: MapNode -> MapNode [INDIRECT] via NodeTuple.
public sealed class NodeTuple
{
    public MapNode Key;
    public MapNode Value;

    public NodeTuple(MapNode key, MapNode value)
    {
        Key = key;
        Value = value;
    }
}

public sealed class MapNode
{
    private readonly List<NodeTuple> _tuples = new();

    public IReadOnlyList<NodeTuple> Tuples => _tuples;

    public void Add(MapNode key, MapNode value) => _tuples.Add(new NodeTuple(key, value));
}

public static class MapVisitor
{
    /// Traversal through the holder: node.Tuples -> tuple.Key / tuple.Value -> recursive call.
    public static int Visit(MapNode node)
    {
        var n = 1;
        foreach (var tuple in node.Tuples)
        {
            n += Visit(tuple.Key);
            n += Visit(tuple.Value);
        }
        return n;
    }
}

public static class MapParser
{
    /// Trigger for the indirect composite.
    public static int Parse(string text)
    {
        var root = new MapNode();
        var leaf = new MapNode();
        root.Add(leaf, leaf);          // one shared child reached twice: the many-to-many shape
        return MapVisitor.Visit(root);
    }
}

// ---------------------------------------------------------------- negative control
//
// The identical recursive shape — a self-call under a guard — over a value that is not a composite.
// Recursion alone must NOT be reported as a traversal: that is the precision the composite
// precondition buys.
public static class DepthCounter
{
    public static int Count(int n) => n <= 0 ? 0 : 1 + Count(n - 1);
}
