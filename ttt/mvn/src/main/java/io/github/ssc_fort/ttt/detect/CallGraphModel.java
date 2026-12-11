package io.github.ssc_fort.ttt.detect;

import soot.SootMethod;
import soot.jimple.toolkits.callgraph.CallGraph;
import soot.jimple.toolkits.callgraph.Edge;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Wraps a Soot {@link CallGraph} to answer the two questions the traversal and trigger
 * detectors need: (1) is a method recursive (does it lie on a call-graph cycle), and
 * (2) is a method reachable from an entry point (and by what path).
 *
 * <p>Recursion is computed as membership in a non-trivial strongly-connected component, or
 * a direct self-edge, via Tarjan's algorithm over a relevant sub-graph.
 */
public final class CallGraphModel {

    private final CallGraph cg;
    private final Set<SootMethod> relevant;
    private final Map<SootMethod, Integer> sccId = new HashMap<>();
    private final Set<SootMethod> selfRecursive = new HashSet<>();
    private final Map<Integer, Integer> sccSize = new HashMap<>();

    public CallGraphModel(CallGraph cg, Set<SootMethod> relevant) {
        this.cg = cg;
        this.relevant = relevant;
        computeSccs();
        computeSelfEdges();
    }

    /** Successors of {@code m} restricted to the relevant set. */
    private List<SootMethod> succ(SootMethod m) {
        List<SootMethod> out = new ArrayList<>();
        Iterator<Edge> it = cg.edgesOutOf(m);
        while (it.hasNext()) {
            SootMethod t = it.next().tgt();
            if (relevant.contains(t)) out.add(t);
        }
        return out;
    }

    private void computeSelfEdges() {
        for (SootMethod m : relevant) {
            for (SootMethod t : succ(m)) {
                if (t.equals(m)) { selfRecursive.add(m); break; }
            }
        }
    }

    /** A method is recursive iff it self-calls or sits in an SCC of size &gt; 1. */
    public boolean isRecursive(SootMethod m) {
        if (selfRecursive.contains(m)) return true;
        Integer id = sccId.get(m);
        return id != null && sccSize.getOrDefault(id, 1) > 1;
    }

    /** True if {@code callee} is part of the same recursive component as {@code caller}
     *  (i.e. calling it continues the recursion). */
    public boolean sameCycle(SootMethod caller, SootMethod callee) {
        if (caller.equals(callee)) return true;
        Integer a = sccId.get(caller), b = sccId.get(callee);
        return a != null && a.equals(b) && sccSize.getOrDefault(a, 1) > 1;
    }

    /** BFS over the full call graph from {@code entry}; returns a call path
     *  {@code entry ... target} or {@code null} if unreachable. */
    public List<SootMethod> pathFrom(SootMethod entry, SootMethod target) {
        if (entry == null) return null;
        Map<SootMethod, SootMethod> parent = new HashMap<>();
        Set<SootMethod> seen = new HashSet<>();
        Deque<SootMethod> q = new ArrayDeque<>();
        q.add(entry); seen.add(entry);
        while (!q.isEmpty()) {
            SootMethod m = q.poll();
            if (m.equals(target)) return rebuild(parent, entry, target);
            Iterator<Edge> it = cg.edgesOutOf(m);
            while (it.hasNext()) {
                SootMethod t = it.next().tgt();
                // #2: never route call paths through reflection / class-file machinery (unless the
                // target itself is there) — this is what fabricates toString()->reflection witnesses.
                if (!t.equals(target) && Pkg.reflective(t.getDeclaringClass())) continue;
                if (seen.add(t)) { parent.put(t, m); q.add(t); }
            }
        }
        return null;
    }

    private List<SootMethod> rebuild(Map<SootMethod, SootMethod> parent, SootMethod entry, SootMethod target) {
        List<SootMethod> path = new ArrayList<>();
        SootMethod cur = target;
        while (cur != null && !cur.equals(entry)) { path.add(0, cur); cur = parent.get(cur); }
        path.add(0, entry);
        return path;
    }

    // ---- Tarjan's strongly-connected-components over the relevant sub-graph ----

    private int index = 0;
    private int nextScc = 0;

    private void computeSccs() {
        Map<SootMethod, Integer> idx = new HashMap<>();
        Map<SootMethod, Integer> low = new HashMap<>();
        Set<SootMethod> onStack = new HashSet<>();
        Deque<SootMethod> stack = new ArrayDeque<>();
        // iterative Tarjan to avoid stack overflow on large graphs
        for (SootMethod m : relevant) {
            if (!idx.containsKey(m)) tarjan(m, idx, low, onStack, stack);
        }
    }

    private void tarjan(SootMethod root, Map<SootMethod, Integer> idx, Map<SootMethod, Integer> low,
                        Set<SootMethod> onStack, Deque<SootMethod> stack) {
        Deque<SootMethod> work = new ArrayDeque<>();
        Deque<Iterator<SootMethod>> iters = new ArrayDeque<>();
        work.push(root); iters.push(succ(root).iterator());
        idx.put(root, index); low.put(root, index); index++;
        stack.push(root); onStack.add(root);

        while (!work.isEmpty()) {
            SootMethod v = work.peek();
            Iterator<SootMethod> it = iters.peek();
            boolean descended = false;
            while (it.hasNext()) {
                SootMethod w = it.next();
                if (!idx.containsKey(w)) {
                    idx.put(w, index); low.put(w, index); index++;
                    stack.push(w); onStack.add(w);
                    work.push(w); iters.push(succ(w).iterator());
                    descended = true;
                    break;
                } else if (onStack.contains(w)) {
                    low.put(v, Math.min(low.get(v), idx.get(w)));
                }
            }
            if (descended) continue;

            if (low.get(v).equals(idx.get(v))) {
                int id = nextScc++;
                int size = 0;
                SootMethod w;
                do {
                    w = stack.pop(); onStack.remove(w);
                    sccId.put(w, id); size++;
                } while (!w.equals(v));
                sccSize.put(id, size);
            }
            work.pop(); iters.pop();
            if (!work.isEmpty()) {
                SootMethod parent = work.peek();
                low.put(parent, Math.min(low.get(parent), low.get(v)));
            }
        }
    }

    public Set<SootMethod> recursiveMethods() {
        Set<SootMethod> out = new LinkedHashSet<>();
        for (SootMethod m : relevant) if (isRecursive(m)) out.add(m);
        return out;
    }
}
