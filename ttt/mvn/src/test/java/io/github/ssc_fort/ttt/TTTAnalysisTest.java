package io.github.ssc_fort.ttt;

import io.github.ssc_fort.ttt.model.Composite;
import io.github.ssc_fort.ttt.model.Report;
import io.github.ssc_fort.ttt.model.Traversal;
import io.github.ssc_fort.ttt.model.Trigger;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs the full TTT analysis against the self-contained fixtures compiled into
 * {@code target/classes}, and asserts that for each of the paper's sample vulnerabilities
 * (PDF, SVG, YAML) the analysis reports the expected Composite topology, the recursive
 * Traversal, and a Triggered traversal reachable from the fixture's entry point.
 */
class TTTAnalysisTest {

    private static final String CLASSES = "target/classes";

    private Report run(String entryClass) {
        assertTrue(new File(CLASSES).isDirectory(),
                "compile first: target/classes must exist");
        TTTAnalysis a = new TTTAnalysis();
        a.processDirs = java.util.List.of(CLASSES);
        a.entryClasses = java.util.List.of(entryClass);
        a.extraCp = java.util.List.of();
        a.allClasses = false;
        a.onlyConfirmed = false;
        return a.analyze();
    }

    /** Innermost simple name: Soot's getShortName() splits on '.' only, so a nested class
     *  reports as {@code Outer$Inner}. Strip the enclosing-class prefix for comparison. */
    private static String simple(String shortName) {
        int i = shortName.lastIndexOf('$');
        return i < 0 ? shortName : shortName.substring(i + 1);
    }

    private boolean hasComposite(Report r, String contShort, String compShort) {
        for (Composite c : r.composites()) {
            if (simple(c.container().getShortName()).equals(contShort)
                    && simple(c.component().getShortName()).equals(compShort)) return true;
        }
        return false;
    }

    private boolean hasTraversal(Report r, String methodName) {
        for (Traversal t : r.traversals()) {
            if (t.method().getName().equals(methodName) && t.flowConfirmed()) return true;
        }
        return false;
    }

    private boolean hasTrigger(Report r, String methodName) {
        for (Trigger t : r.triggered()) {
            if (t.traversal().method().getName().equals(methodName)) return true;
        }
        return false;
    }

    @Test
    void pdf_cos_pageTree_isDetected() {
        Report r = run("io.github.ssc_fort.ttt.samples.fixtures.PdfLikeCos");
        System.out.println(r.render());
        assertTrue(hasComposite(r, "COSDictionary", "COSBase"), "COSDictionary/COSBase composite");
        assertTrue(hasTraversal(r, "checkPagesDictionary"), "recursive traversal");
        assertTrue(hasTrigger(r, "checkPagesDictionary"), "triggered traversal");
    }

    @Test
    void svg_node_useGroup_isDetected() {
        Report r = run("io.github.ssc_fort.ttt.samples.fixtures.SvgLikeNode");
        System.out.println(r.render());
        assertTrue(hasComposite(r, "Node", "Node"), "Node/Node composite");
        assertTrue(hasTraversal(r, "getCascadedXMLBase"), "recursive traversal");
        assertTrue(hasTrigger(r, "getCascadedXMLBase"), "triggered traversal");
    }

    @Test
    void yaml_mapping_mergeKey_isDetected() {
        Report r = run("io.github.ssc_fort.ttt.samples.fixtures.YamlLikeMapping");
        System.out.println(r.render());
        // indirect composite: MappingNode reaches Node through NodeTuple
        assertTrue(hasComposite(r, "MappingNode", "Node"), "MappingNode/Node (indirect) composite");
        assertTrue(hasTraversal(r, "flatten"), "recursive traversal");
        assertTrue(hasTrigger(r, "flatten"), "triggered traversal");
    }
}
