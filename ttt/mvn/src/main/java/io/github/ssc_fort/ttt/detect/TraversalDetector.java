package io.github.ssc_fort.ttt.detect;

import io.github.ssc_fort.ttt.model.Composite;
import io.github.ssc_fort.ttt.model.Traversal;
import soot.Local;
import soot.SootClass;
import soot.SootMethod;
import soot.Type;
import soot.Unit;
import soot.Value;
import soot.jimple.ArrayRef;
import soot.jimple.AssignStmt;
import soot.jimple.CastExpr;
import soot.jimple.InstanceFieldRef;
import soot.jimple.InstanceInvokeExpr;
import soot.jimple.InvokeExpr;
import soot.jimple.Stmt;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Detects Traversals (Definition 5): recursive methods that receive a composite as a
 * parameter and whose recursive call descends into a child reached through a
 * field/collection access of that parameter (a "heap-access path" from parameter to
 * recursive-call argument).
 *
 * <p>The heap-flow check here is intra-procedural and field-insensitive-but-structural: a
 * pragmatic first cut. The interprocedural, field-sensitive points-to formulation of the
 * paper is a documented refinement (swap the CHA call graph for Spark and replace
 * {@link #flowsToRecursiveCall} with a points-to heap-access-path query).
 */
public final class TraversalDetector {

    private final CallGraphModel cgm;
    private final Set<SootClass> compositeTypes = new HashSet<>();

    public TraversalDetector(CallGraphModel cgm, Set<Composite> composites) {
        this.cgm = cgm;
        for (Composite c : composites) {
            compositeTypes.add(c.container());
            compositeTypes.add(c.component());
            if (c.intermediate() != null) compositeTypes.add(c.intermediate());
        }
    }

    /** Object-identity / reflection-triggering methods that produce spurious traversals. */
    private static final Set<String> IDENTITY = new HashSet<>(java.util.Arrays.asList(
            "toString", "hashCode", "equals", "clone", "finalize", "compareTo"));

    public Set<Traversal> detect(Set<SootMethod> methods, Set<Composite> composites) {
        Set<Traversal> out = new LinkedHashSet<>();
        for (SootMethod m : methods) {
            if (IDENTITY.contains(m.getName())) continue;      // #2: drop toString/hashCode/... traversals
            if (Pkg.denied(m.getDeclaringClass())) continue;   // #2: drop JDK-plumbing traversals
            if (!cgm.isRecursive(m)) continue;
            Composite comp = compositeParam(m);
            if (comp == null) continue;
            boolean flow = m.hasActiveBody() || m.isConcrete();
            boolean confirmed = flow && flowsToRecursiveCall(m);
            out.add(new Traversal(m, comp, confirmed));
        }
        return out;
    }

    /** Returns a composite whose container/component/intermediate type matches one of
     *  {@code m}'s parameters (including the receiver), or null. */
    private Composite compositeParam(SootMethod m) {
        // receiver
        if (!m.isStatic() && related(m.getDeclaringClass())) {
            return match(m.getDeclaringClass());
        }
        List<Type> ps = m.getParameterTypes();
        for (Type t : ps) {
            if (t instanceof soot.RefType) {
                SootClass c = ((soot.RefType) t).getSootClass();
                if (related(c)) return match(c);
            }
            if (t instanceof soot.ArrayType && ((soot.ArrayType) t).baseType instanceof soot.RefType) {
                SootClass c = ((soot.RefType) ((soot.ArrayType) t).baseType).getSootClass();
                if (related(c)) return match(c);
            }
        }
        return null;
    }

    private boolean related(SootClass c) {
        return compositeTypes.contains(c);
    }

    private Composite match(SootClass c) {
        // returned only for reporting association; the exact composite is looked up lazily
        return new Composite(c, c, null, null, "PARAM");
    }

    /**
     * True if, inside {@code m}, a value derived (via field loads, array loads, casts,
     * collection accessors, or copies) from one of {@code m}'s composite parameters is used
     * as the receiver or an argument of a recursive call.
     */
    private boolean flowsToRecursiveCall(SootMethod m) {
        if (!m.isConcrete()) return false;
        soot.Body body;
        try {
            body = m.retrieveActiveBody();
        } catch (RuntimeException e) {
            return false;
        }

        Set<Local> tainted = new HashSet<>();
        // seed: composite-typed parameters, plus the receiver iff its type is a composite
        if (!m.isStatic() && related(m.getDeclaringClass())) {
            try { tainted.add(body.getThisLocal()); } catch (RuntimeException ignored) {}
        }
        for (int i = 0; i < m.getParameterCount(); i++) {
            Type t = m.getParameterType(i);
            if (isComposite(t)) {
                try { tainted.add(body.getParameterLocal(i)); } catch (RuntimeException ignored) {}
            }
        }
        if (tainted.isEmpty()) return false;

        // fixpoint propagation over the (unordered) unit set
        boolean changed = true;
        while (changed) {
            changed = false;
            for (Unit u : body.getUnits()) {
                if (u instanceof AssignStmt) {
                    AssignStmt as = (AssignStmt) u;
                    Value lhs = as.getLeftOp();
                    if (!(lhs instanceof Local)) continue;
                    if (tainted.contains(lhs)) continue;
                    if (propagates(as.getRightOp(), tainted)) {
                        changed |= tainted.add((Local) lhs);
                    }
                }
            }
        }

        // recursive call site with tainted receiver/argument
        for (Unit u : body.getUnits()) {
            if (!(u instanceof Stmt)) continue;
            Stmt s = (Stmt) u;
            if (!s.containsInvokeExpr()) continue;
            InvokeExpr ie = s.getInvokeExpr();
            SootMethod callee = safeMethod(ie);
            if (callee == null || !cgm.sameCycle(m, callee)) continue;
            if (ie instanceof InstanceInvokeExpr) {
                Value base = ((InstanceInvokeExpr) ie).getBase();
                if (base instanceof Local && tainted.contains(base)) return true;
            }
            for (Value arg : ie.getArgs()) {
                if (arg instanceof Local && tainted.contains(arg)) return true;
            }
        }
        return false;
    }

    private boolean propagates(Value rhs, Set<Local> tainted) {
        if (rhs instanceof Local) {
            return tainted.contains(rhs);
        }
        if (rhs instanceof CastExpr) {
            Value v = ((CastExpr) rhs).getOp();
            return v instanceof Local && tainted.contains(v);
        }
        if (rhs instanceof InstanceFieldRef) {
            Value base = ((InstanceFieldRef) rhs).getBase();
            return base instanceof Local && tainted.contains(base);   // heap-access path (field load)
        }
        if (rhs instanceof ArrayRef) {
            Value base = ((ArrayRef) rhs).getBase();
            return base instanceof Local && tainted.contains(base);   // array-element load
        }
        if (rhs instanceof InstanceInvokeExpr) {
            // collection accessor: iterator().next(), get(), values(), children(), etc.
            Value base = ((InstanceInvokeExpr) rhs).getBase();
            return base instanceof Local && tainted.contains(base);
        }
        return false;
    }

    private boolean isComposite(Type t) {
        if (t instanceof soot.RefType) return related(((soot.RefType) t).getSootClass());
        if (t instanceof soot.ArrayType && ((soot.ArrayType) t).baseType instanceof soot.RefType) {
            return related(((soot.RefType) ((soot.ArrayType) t).baseType).getSootClass());
        }
        return false;
    }

    private SootMethod safeMethod(InvokeExpr ie) {
        try { return ie.getMethod(); } catch (RuntimeException e) { return null; }
    }
}
