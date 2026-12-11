package io.github.ssc_fort.ttt.model;

import soot.SootMethod;

import java.util.Objects;

/**
 * A <em>Traversal</em> in the sense of Definition 5 of the paper: a method that is
 * (a) recursive in the call graph (lies on a cycle / strongly-connected component), and
 * (b) has a parameter (including the receiver {@code this}) of a {@link Composite}
 * component type, and (c) contains a heap-access path from that parameter to the argument
 * passed at the recursive call site (i.e. the recursion descends into a child of the
 * composite).
 *
 * <p>This is the second T (<b>Traversal</b>): the recursive method that, given the
 * many-to-many topology, performs redundant work exponential in the nesting depth.
 * Examples: {@code COSParser.checkPagesDictionary} (PDFBox),
 * {@code SVGOMElement.getCascadedXMLBase} (Batik), the {@code <<} merge handling in
 * SnakeYAML.
 */
public final class Traversal {

    private final SootMethod method;
    private final Composite composite;
    private final boolean flowConfirmed; // heap-access path parameter -> recursive-call argument

    public Traversal(SootMethod method, Composite composite, boolean flowConfirmed) {
        this.method = method;
        this.composite = composite;
        this.flowConfirmed = flowConfirmed;
    }

    public SootMethod method() { return method; }
    public Composite composite() { return composite; }

    /** True when a field/collection flow from a composite parameter to the recursive
     *  call-site argument was found (Definition 5, third clause). */
    public boolean flowConfirmed() { return flowConfirmed; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Traversal)) return false;
        Traversal t = (Traversal) o;
        return Objects.equals(method, t.method) && Objects.equals(composite, t.composite);
    }

    @Override
    public int hashCode() {
        return Objects.hash(method, composite);
    }

    @Override
    public String toString() {
        return String.format("Traversal[%s  on %s%s]",
                method.getSignature(), composite.component().getShortName(),
                flowConfirmed ? "" : " (flow unconfirmed)");
    }
}
