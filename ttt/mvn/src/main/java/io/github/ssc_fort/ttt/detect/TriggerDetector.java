package io.github.ssc_fort.ttt.detect;

import io.github.ssc_fort.ttt.model.Traversal;
import io.github.ssc_fort.ttt.model.Trigger;
import soot.SootMethod;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Detects Triggers (Definition 6): traversal methods that are reachable from a program
 * entry point via the call graph. A reachable traversal is a <em>triggered traversal</em>,
 * the final and most actionable output of the analysis (Table 3, last column).
 */
public final class TriggerDetector {

    private final CallGraphModel cgm;
    private final Collection<SootMethod> entryPoints;

    public TriggerDetector(CallGraphModel cgm, Collection<SootMethod> entryPoints) {
        this.cgm = cgm;
        this.entryPoints = entryPoints;
    }

    public Set<Trigger> detect(Set<Traversal> traversals) {
        Set<Trigger> out = new LinkedHashSet<>();
        for (Traversal t : traversals) {
            for (SootMethod ep : entryPoints) {
                List<SootMethod> path = cgm.pathFrom(ep, t.method());
                if (path != null) {
                    out.add(new Trigger(ep, t, path));
                    break; // one witnessing entry point is enough
                }
            }
        }
        return out;
    }
}
