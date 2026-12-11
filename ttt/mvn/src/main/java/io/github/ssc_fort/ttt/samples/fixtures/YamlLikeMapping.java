package io.github.ssc_fort.ttt.samples.fixtures;

import java.util.ArrayList;
import java.util.List;

/**
 * Self-contained fixture reproducing the <b>SnakeYAML merge-key ({@code <<})</b> topology in
 * miniature. It exercises the analysis's <em>indirect</em> composite detection: the container
 * reaches its self-typed component through an intermediate holder ({@code NodeTuple}).
 *
 * <ul>
 *   <li><b>Topology</b>: {@link MappingNode} (container) holds a {@code List<NodeTuple>};
 *       each {@link NodeTuple} holds {@link Node}s; and {@code MappingNode} is a subtype of
 *       {@code Node} (the component). Composite via the intermediate {@code NodeTuple}.</li>
 *   <li><b>Traversal</b>: {@link MergeResolver#flatten} recurses over nested mapping nodes,
 *       mirroring SnakeYAML's merge handling.</li>
 *   <li><b>Trigger</b>: {@link #main} builds nested merges/aliases and flattens them.</li>
 * </ul>
 */
public final class YamlLikeMapping {

    /** Component role. */
    public abstract static class Node { }

    public static final class ScalarNode extends Node {
        final String value;
        ScalarNode(String value) { this.value = value; }
    }

    /** Container role: a mapping is a list of key/value tuples. */
    public static final class MappingNode extends Node {
        final List<NodeTuple> value = new ArrayList<>();
        public void add(NodeTuple t) { value.add(t); }
    }

    public static final class SequenceNode extends Node {
        final List<Node> items = new ArrayList<>();
        public void add(Node n) { items.add(n); }
    }

    /** Intermediate holder linking the container to self-typed components. */
    public static final class NodeTuple {
        final Node keyNode;
        final Node valueNode;
        public NodeTuple(Node keyNode, Node valueNode) { this.keyNode = keyNode; this.valueNode = valueNode; }
    }

    /** Holds the recursive traversal (the {@code <<} merge implementation). */
    public static final class MergeResolver {
        public void flatten(MappingNode node) {
            for (NodeTuple tuple : node.value) {           // node.value -> tuple  (heap-access path)
                Node valueNode = tuple.valueNode;          // tuple.valueNode -> child
                if (valueNode instanceof MappingNode) {
                    flatten((MappingNode) valueNode);      // recursive descent
                } else if (valueNode instanceof SequenceNode) {
                    for (Node item : ((SequenceNode) valueNode).items) {
                        if (item instanceof MappingNode) {
                            flatten((MappingNode) item);
                        }
                    }
                }
            }
        }
    }

    /** Trigger: nested merge maps sharing children -> many-to-many. */
    public static void main(String[] args) {
        ScalarNode k = new ScalarNode("key");
        MappingNode shared = new MappingNode();
        shared.add(new NodeTuple(k, new ScalarNode("value")));

        MappingNode outer = new MappingNode();
        outer.add(new NodeTuple(new ScalarNode("<<"), shared));
        outer.add(new NodeTuple(new ScalarNode("<<2"), shared)); // shared -> two parents

        MappingNode root = new MappingNode();
        root.add(new NodeTuple(new ScalarNode("<<"), outer));
        new MergeResolver().flatten(root);
    }

    private YamlLikeMapping() {}
}
