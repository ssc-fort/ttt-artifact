package io.github.ssc_fort.ttt.model;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The result of a TTT analysis run: the composites (topology), the methods that take a
 * composite as a parameter, the confirmed traversals and the triggered traversals.
 * Mirrors the columns of Table&nbsp;3 in the paper.
 */
public final class Report {

    private final String target;
    private final Set<Composite> composites = new LinkedHashSet<>();
    private final Set<String> compositeParamMethods = new LinkedHashSet<>();
    private final Set<Traversal> traversals = new LinkedHashSet<>();
    private final Set<Trigger> triggered = new LinkedHashSet<>();
    private long analysisMillis;

    public Report(String target) { this.target = target; }

    public void addComposite(Composite c) { composites.add(c); }
    public void addCompositeParamMethod(String sig) { compositeParamMethods.add(sig); }
    public void addTraversal(Traversal t) { traversals.add(t); }
    public void addTrigger(Trigger t) { triggered.add(t); }
    public void setAnalysisMillis(long ms) { this.analysisMillis = ms; }

    public String target() { return target; }
    public Set<Composite> composites() { return composites; }
    public Set<String> compositeParamMethods() { return compositeParamMethods; }
    public Set<Traversal> traversals() { return traversals; }
    public Set<Trigger> triggered() { return triggered; }
    public long analysisMillis() { return analysisMillis; }

    /** A one-line summary in the shape of a Table 3 row. */
    public String summaryRow() {
        return String.format("%-24s time=%5.1fs  topology=%-4d  methods(composite)=%-4d  traversals=%-3d  triggered=%-3d",
                target, analysisMillis / 1000.0,
                composites.size(), compositeParamMethods.size(),
                traversals.size(), triggered.size());
    }

    public String render() {
        StringBuilder sb = new StringBuilder();
        sb.append("==================================================================\n");
        sb.append("TTT analysis report: ").append(target).append('\n');
        sb.append("time: ").append(String.format("%.1f", analysisMillis / 1000.0)).append(" s\n");
        sb.append("==================================================================\n\n");

        sb.append("TOPOLOGY  — composites (self-referential many-to-many types)  [")
          .append(composites.size()).append("]\n");
        for (Composite c : composites) sb.append("  ").append(c).append('\n');

        sb.append("\nMETHODS with a composite-typed parameter  [")
          .append(compositeParamMethods.size()).append("]\n");
        List<String> m = new ArrayList<>(compositeParamMethods);
        for (int i = 0; i < Math.min(m.size(), 50); i++) sb.append("  ").append(m.get(i)).append('\n');
        if (m.size() > 50) sb.append("  ... (").append(m.size() - 50).append(" more)\n");

        sb.append("\nTRAVERSAL — recursive methods over a composite (flow-confirmed)  [")
          .append(traversals.size()).append("]\n");
        for (Traversal t : traversals) sb.append("  ").append(t).append('\n');

        sb.append("\nTRIGGER   — traversals reachable from the entry point  [")
          .append(triggered.size()).append("]\n");
        for (Trigger t : triggered) {
            sb.append("  ").append(t).append('\n');
            if (t.callPath() != null && !t.callPath().isEmpty()) {
                sb.append("      path: ");
                for (int i = 0; i < t.callPath().size(); i++) {
                    if (i > 0) sb.append(" -> ");
                    sb.append(t.callPath().get(i).getName());
                }
                sb.append('\n');
            }
        }
        sb.append('\n');
        return sb.toString();
    }

    /**
     * Machine-readable findings for the automation loop (docs/AUTOMATION_STRATEGY.md §3): the
     * composites, confirmed traversals and triggered traversals, with the concrete type/method
     * names an input generator needs to bind format constructs to. Hand-rolled JSON (no deps).
     */
    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"target\": ").append(q(target)).append(",\n");
        sb.append("  \"analysisMillis\": ").append(analysisMillis).append(",\n");

        sb.append("  \"composites\": [\n");
        List<Composite> cs = new ArrayList<>(composites);
        for (int i = 0; i < cs.size(); i++) {
            Composite c = cs.get(i);
            sb.append("    {\"container\": ").append(q(c.container().getName()))
              .append(", \"component\": ").append(q(c.component().getName()))
              .append(", \"intermediate\": ").append(c.intermediate() == null ? "null" : q(c.intermediate().getName()))
              .append(", \"field\": ").append(c.viaField() == null ? "null" : q(c.viaField().getName()))
              .append(", \"kind\": ").append(q(c.associationKind())).append("}")
              .append(i < cs.size() - 1 ? "," : "").append("\n");
        }
        sb.append("  ],\n");

        sb.append("  \"traversals\": [\n");
        List<Traversal> ts = new ArrayList<>(traversals);
        for (int i = 0; i < ts.size(); i++) {
            Traversal t = ts.get(i);
            sb.append("    {\"method\": ").append(q(t.method().getSignature()))
              .append(", \"componentType\": ").append(q(t.composite().component().getName()))
              .append(", \"flowConfirmed\": ").append(t.flowConfirmed()).append("}")
              .append(i < ts.size() - 1 ? "," : "").append("\n");
        }
        sb.append("  ],\n");

        sb.append("  \"triggeredTraversals\": [\n");
        List<Trigger> gs = new ArrayList<>(triggered);
        for (int i = 0; i < gs.size(); i++) {
            Trigger g = gs.get(i);
            sb.append("    {\"method\": ").append(q(g.traversal().method().getSignature()))
              .append(", \"entryPoint\": ").append(q(g.entryPoint().getSignature()))
              .append(", \"callPathLength\": ").append(g.callPath() == null ? 0 : g.callPath().size())
              .append("}").append(i < gs.size() - 1 ? "," : "").append("\n");
        }
        sb.append("  ]\n");
        sb.append("}\n");
        return sb.toString();
    }

    private static String q(String s) {
        if (s == null) return "null";
        StringBuilder b = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case '"':  b.append("\\\""); break;
                case '\\': b.append("\\\\"); break;
                case '\n': b.append("\\n");  break;
                case '\t': b.append("\\t");  break;
                default:   b.append(ch);
            }
        }
        return b.append('"').toString();
    }
}
