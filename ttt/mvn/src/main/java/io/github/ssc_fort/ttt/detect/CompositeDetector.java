package io.github.ssc_fort.ttt.detect;

import io.github.ssc_fort.ttt.model.Composite;
import soot.Scene;
import soot.SootClass;
import soot.SootField;
import soot.tagkit.Tag;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Detects Composite topologies (Definition 4). A composite is a container class
 * {@code cont} that has an association (a field, an array element, or a generic collection
 * element) to a component class {@code comp}, such that {@code cont} is a subtype of
 * {@code comp}. That self-referential shape is what makes a many-to-many object graph — and
 * therefore a SerialDoS-style payload — possible.
 *
 * <p>Both a direct association and a one-hop indirect association (through an intermediate
 * holder type such as SnakeYAML's {@code NodeTuple}) are recognised.
 */
public final class CompositeDetector {

    /** Only consider classes in these packages as "interesting" containers when
     *  {@code appOnly} is set — keeps results focused on the library under analysis. */
    private final boolean appOnly;

    public CompositeDetector(boolean appOnly) {
        this.appOnly = appOnly;
    }

    public Set<Composite> detect() {
        Set<Composite> result = new LinkedHashSet<>();
        Iterable<SootClass> classes = appOnly
                ? Scene.v().getApplicationClasses()
                : Scene.v().getClasses();

        for (SootClass cont : classes) {
            if (cont.isPhantom() || cont.isInterface()) continue;
            if (Pkg.denied(cont)) continue;   // #1: skip JVM/JDK plumbing (keeps java.util collections)
            for (SootField f : cont.getFields()) {
                if (f.isStatic()) continue;
                Tag sig = f.getTag("SignatureTag");
                List<SootClass> comps = Types.componentClasses(f.getType(), sig);

                for (SootClass comp : comps) {
                    if (Pkg.denied(comp)) continue;   // #1: skip JDK/plumbing component types
                    // Direct composite: cont has field of (collection of) comp, and cont <: comp.
                    if (Types.isSubtype(cont, comp)) {
                        result.add(new Composite(cont, comp, f, null, kind(f)));
                    } else {
                        // One-hop indirect: field holds an intermediate holder type whose
                        // own fields reach a comp2 with cont <: comp2 (e.g. NodeTuple -> Node).
                        Composite indirect = indirect(cont, comp, f);
                        if (indirect != null) result.add(indirect);
                    }
                }
            }
        }
        return result;
    }

    private Composite indirect(SootClass cont, SootClass mid, SootField viaField) {
        if (mid.isPhantom() || Pkg.denied(mid)) return null;   // #1: skip JDK intermediate holders
        for (SootField mf : mid.getFields()) {
            if (mf.isStatic()) continue;
            Tag sig = mf.getTag("SignatureTag");
            for (SootClass comp2 : Types.componentClasses(mf.getType(), sig)) {
                if (Pkg.denied(comp2)) continue;
                if (Types.isSubtype(cont, comp2)) {
                    return new Composite(cont, comp2, viaField, mid, "INDIRECT");
                }
            }
        }
        return null;
    }

    private static String kind(SootField f) {
        if (f.getType() instanceof soot.ArrayType) return "ARRAY";
        if (Types.isContainerType(f.getType())) return "COLLECTION";
        return "FIELD";
    }
}
