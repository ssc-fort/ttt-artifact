package io.github.ssc_fort.ttt.model;

import soot.SootMethod;

import java.util.List;
import java.util.Objects;

/**
 * A <em>Trigger</em> in the sense of Definition 6 of the paper: a method reachable from a
 * program entry point from which there is a call-graph path to a {@link Traversal} method,
 * with a composite instance flowing in as an argument. In practice this is the public API
 * method that parses/loads external data (e.g. the parser entry point or a library CLI),
 * and whose invocation activates the recursive traversal.
 *
 * <p>This is the third T (<b>Trigger</b>). A traversal that is reachable from the entry
 * point is a <em>triggered traversal</em> — the column reported in Table&nbsp;3 of the paper.
 */
public final class Trigger {

    private final SootMethod entryPoint;
    private final Traversal traversal;
    private final List<SootMethod> callPath; // entryPoint ... -> traversal.method()

    public Trigger(SootMethod entryPoint, Traversal traversal, List<SootMethod> callPath) {
        this.entryPoint = entryPoint;
        this.traversal = traversal;
        this.callPath = callPath;
    }

    public SootMethod entryPoint() { return entryPoint; }
    public Traversal traversal() { return traversal; }
    public List<SootMethod> callPath() { return callPath; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Trigger)) return false;
        Trigger t = (Trigger) o;
        return Objects.equals(entryPoint, t.entryPoint) && Objects.equals(traversal, t.traversal);
    }

    @Override
    public int hashCode() {
        return Objects.hash(entryPoint, traversal);
    }

    @Override
    public String toString() {
        return String.format("TriggeredTraversal[%s  reachable from %s  (depth %d)]",
                traversal.method().getSignature(), entryPoint.getName(),
                callPath == null ? -1 : callPath.size());
    }
}
