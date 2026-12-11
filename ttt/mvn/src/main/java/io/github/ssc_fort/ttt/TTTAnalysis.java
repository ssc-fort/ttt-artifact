package io.github.ssc_fort.ttt;

import io.github.ssc_fort.ttt.detect.CallGraphModel;
import io.github.ssc_fort.ttt.detect.CompositeDetector;
import io.github.ssc_fort.ttt.detect.TraversalDetector;
import io.github.ssc_fort.ttt.detect.TriggerDetector;
import io.github.ssc_fort.ttt.detect.Types;
import io.github.ssc_fort.ttt.model.Composite;
import io.github.ssc_fort.ttt.model.Report;
import io.github.ssc_fort.ttt.model.Traversal;
import io.github.ssc_fort.ttt.model.Trigger;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import soot.PhaseOptions;
import soot.Scene;
import soot.SootClass;
import soot.SootMethod;
import soot.Type;
import soot.jimple.toolkits.callgraph.CHATransformer;
import soot.jimple.toolkits.callgraph.CallGraph;
import soot.options.Options;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;

/**
 * Command-line driver of the TTT analysis. Configures Soot for a whole-program, CHA-based
 * analysis of a target library, then runs the three detectors (Topology, Traversal, Trigger)
 * and prints a report shaped like Table&nbsp;3 of the paper.
 *
 * <pre>
 *   java -jar ttt-analysis.jar \
 *        --process-dir path/to/library-classes-or.jar \
 *        --entry-class fully.qualified.DriverOrCli \
 *        [--extra-cp deps.jar:more.jar] [--all-classes]
 * </pre>
 *
 * Reference: Rasheed, Dietrich, Tahir. "Caught in the Web: DoS Vulnerabilities in Parsers
 * for Structured Data." ESORICS 2021, LNCS 12972, pp. 67-85.
 */
@Command(name = "ttt-analysis", mixinStandardHelpOptions = true, version = "TTT 1.0.0",
        description = "Detect TTT (Topology/Traversal/Trigger) DoS vulnerabilities in Java parsers.")
public final class TTTAnalysis implements Callable<Integer> {

    @Option(names = {"-p", "--process-dir"}, required = true, split = ":",
            description = "Directories/jars of the library under analysis (': '-separated).")
    List<String> processDirs;

    @Option(names = {"-e", "--entry-class"},
            description = "Entry-point class (its main + public methods become triggers). " +
                    "Repeatable: pass --entry-class more than once to analyse the union of several " +
                    "entry classes in ONE run (topology/traversal are computed once). " +
                    "If omitted, all public methods of the processed classes are entry points.")
    List<String> entryClasses = new ArrayList<>();

    @Option(names = {"-c", "--extra-cp"}, split = ":",
            description = "Extra classpath entries needed to resolve the library's dependencies.")
    List<String> extraCp = new ArrayList<>();

    @Option(names = {"--all-classes"},
            description = "Search all classes (incl. dependencies) for composites, not just " +
                    "the processed application classes.")
    boolean allClasses = false;

    @Option(names = {"--only-confirmed"},
            description = "Report only traversals with a confirmed composite heap-flow.")
    boolean onlyConfirmed = false;

    @Option(names = {"--emit-json"},
            description = "Write machine-readable findings (for the automation loop) to this file.")
    String emitJson;

    public static void main(String[] args) {
        int code = new CommandLine(new TTTAnalysis()).execute(args);
        System.exit(code);
    }

    @Override
    public Integer call() {
        Report report = analyze();
        System.out.print(report.render());
        System.out.println(report.summaryRow());
        if (emitJson != null) {
            try {
                java.nio.file.Files.write(java.nio.file.Paths.get(emitJson),
                        report.toJson().getBytes(java.nio.charset.StandardCharsets.UTF_8));
                System.out.println("wrote findings JSON to " + emitJson);
            } catch (java.io.IOException e) {
                System.err.println("could not write JSON: " + e.getMessage());
            }
        }
        return report.triggered().isEmpty() ? 0 : 1;
    }

    /** Runs the full pipeline and returns the report. Reusable from tests. */
    public Report analyze() {
        long start = System.currentTimeMillis();
        configureSoot();

        Scene.v().loadNecessaryClasses();
        List<SootMethod> entryPoints = resolveEntryPoints();
        Scene.v().setEntryPoints(entryPoints);

        // Call graph (CHA — pragmatic; swap for Spark to refine).
        CHATransformer.v().transform();
        CallGraph cg = Scene.v().getCallGraph();

        String target = String.join(",", processDirs);
        Report report = new Report(target);

        // --- Topology ---
        CompositeDetector cd = new CompositeDetector(!allClasses);
        Set<Composite> composites = cd.detect();
        composites.forEach(report::addComposite);

        // methods that take a composite as a parameter (Table 3 "Methods (composite)")
        Set<SootClass> compTypes = new LinkedHashSet<>();
        for (Composite c : composites) {
            compTypes.add(c.container());
            compTypes.add(c.component());
            if (c.intermediate() != null) compTypes.add(c.intermediate());
        }
        Set<SootMethod> relevant = relevantMethods(cg, compTypes, report);

        // --- Traversal ---
        CallGraphModel cgm = new CallGraphModel(cg, relevant);
        TraversalDetector td = new TraversalDetector(cgm, composites);
        Set<Traversal> traversals = td.detect(relevant, composites);
        if (onlyConfirmed) traversals.removeIf(t -> !t.flowConfirmed());
        traversals.forEach(report::addTraversal);

        // --- Trigger ---
        TriggerDetector trg = new TriggerDetector(cgm, entryPoints);
        Set<Trigger> triggered = trg.detect(traversals);
        triggered.forEach(report::addTrigger);

        report.setAnalysisMillis(System.currentTimeMillis() - start);
        return report;
    }

    /** Methods worth analysing for recursion: application methods plus any method whose
     *  declaring class or a parameter type is a composite type. Also records the
     *  "methods with a composite parameter" metric. */
    private Set<SootMethod> relevantMethods(CallGraph cg, Set<SootClass> compTypes, Report report) {
        Set<SootMethod> relevant = new LinkedHashSet<>();
        for (SootClass c : Scene.v().getApplicationClasses()) {
            for (SootMethod m : c.getMethods()) relevant.add(m);
        }
        // include methods of composite classes (may live in dependencies) and record the metric
        Set<SootClass> scan = new LinkedHashSet<>(compTypes);
        for (SootClass c : Scene.v().getApplicationClasses()) scan.add(c);
        for (SootClass c : scan) {
            if (c.isPhantom()) continue;
            for (SootMethod m : c.getMethods()) {
                relevant.add(m);
                if (hasCompositeParam(m, compTypes)) report.addCompositeParamMethod(m.getSignature());
            }
        }
        return relevant;
    }

    private boolean hasCompositeParam(SootMethod m, Set<SootClass> compTypes) {
        if (!m.isStatic() && compTypes.contains(m.getDeclaringClass())) return true;
        for (Type t : m.getParameterTypes()) {
            SootClass c = classOf(t);
            if (c != null && compTypes.contains(c)) return true;
        }
        return false;
    }

    private SootClass classOf(Type t) {
        if (t instanceof soot.RefType) return ((soot.RefType) t).getSootClass();
        if (t instanceof soot.ArrayType && ((soot.ArrayType) t).baseType instanceof soot.RefType) {
            return ((soot.RefType) ((soot.ArrayType) t).baseType).getSootClass();
        }
        return null;
    }

    private List<SootMethod> resolveEntryPoints() {
        List<SootMethod> eps = new ArrayList<>();
        for (String entryClass : entryClasses) {                         // #5: union of all entry classes
            if (entryClass != null && Scene.v().containsClass(entryClass)) {
                SootClass ec = Scene.v().getSootClass(entryClass);
                ec.setApplicationClass();
                for (SootMethod m : ec.getMethods()) {
                    if (m.isConcrete() && (m.isPublic() || m.getName().equals("main"))) eps.add(m);
                }
            }
        }
        if (eps.isEmpty()) {
            for (SootClass c : Scene.v().getApplicationClasses()) {
                for (SootMethod m : c.getMethods()) {
                    if (m.isConcrete() && m.isPublic()) eps.add(m);
                }
            }
        }
        return eps.isEmpty() ? Collections.emptyList() : eps;
    }

    private void configureSoot() {
        soot.G.reset();
        Options.v().set_whole_program(true);
        Options.v().set_allow_phantom_refs(true);   // tolerate missing library dependencies
        Options.v().set_no_bodies_for_excluded(true);
        Options.v().set_prepend_classpath(true);     // resolve JDK classes from the running JVM
        Options.v().set_output_format(Options.output_format_none);
        Options.v().set_keep_line_number(false);
        Options.v().set_process_dir(processDirs);
        if (!extraCp.isEmpty()) {
            Options.v().set_soot_classpath(String.join(java.io.File.pathSeparator, extraCp));
        }
        // CHA call graph (pragmatic-first). To refine, enable Spark instead:
        //   Options.v().setPhaseOption("cg.spark", "enabled:true");
        Options.v().setPhaseOption("cg", "enabled:true");
        Options.v().setPhaseOption("cg.cha", "enabled:true");
        PhaseOptions.v().setPhaseOption("jb", "use-original-names:true");
    }
}
