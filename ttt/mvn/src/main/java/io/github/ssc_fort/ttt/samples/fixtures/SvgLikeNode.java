package io.github.ssc_fort.ttt.samples.fixtures;

import java.util.ArrayList;
import java.util.List;

/**
 * Self-contained fixture reproducing the <b>Batik / SVG {@code <use>}+{@code <g>}</b>
 * topology (the getCascadedXMLBase vulnerability) in miniature.
 *
 * <ul>
 *   <li><b>Topology</b>: {@link Node} is both container and component — it holds a list of
 *       child {@code Node}s and a parent {@code Node}, so {@code Node} is (trivially) a
 *       subtype of {@code Node}: the self-referential shape of an SVG element tree with
 *       {@code <use>} references.</li>
 *   <li><b>Traversal</b>: {@link SVGOMElement#getCascadedXMLBase} recurses up/down the node
 *       graph, mirroring org.apache.batik.anim.dom.SVGOMElement.</li>
 *   <li><b>Trigger</b>: {@link #main} builds a nested {@code <g>}/{@code <use>} structure and
 *       resolves an element, reaching the traversal.</li>
 * </ul>
 */
public final class SvgLikeNode {

    /** SVG DOM-like node: a container of nodes that is itself a node (component). */
    public static class Node {
        Node parent;
        final List<Node> children = new ArrayList<>();
        Node ref; // models a <use xlink:href="..."> reference to another node
        String xmlBase = "";

        public void addChild(Node n) { n.parent = this; children.add(n); }
        public void setRef(Node n) { this.ref = n; }
    }

    /** Holds the recursive traversal, mirroring Batik's SVGOMElement. */
    public static final class SVGOMElement {
        /** Resolve the cascaded xml:base by walking parents, children and use-references. */
        public String getCascadedXMLBase(Node node) {
            if (node == null) return "";
            String base = node.xmlBase;
            if (node.ref != null) {
                base = getCascadedXMLBase(node.ref);            // follow <use> reference
            }
            for (Node child : node.children) {                  // descend into grouped children
                base = base + getCascadedXMLBase(child);
            }
            if (node.parent != null) {
                base = getCascadedXMLBase(node.parent) + base;   // cascade from ancestors
            }
            return base;
        }
    }

    /** Trigger: nested <g> groups re-used via <use>, then resolve. */
    public static void main(String[] args) {
        Node g0a = new Node();
        Node g0b = new Node();
        Node t1a = new Node();
        Node t1b = new Node();
        g0a.addChild(t1a);
        g0a.addChild(t1b);
        g0b.setRef(t1a);   // <use href="#t1a">
        g0b.setRef(t1b);
        Node root = new Node();
        root.addChild(g0a);
        root.addChild(g0b);
        new SVGOMElement().getCascadedXMLBase(root);
    }

    private SvgLikeNode() {}
}
