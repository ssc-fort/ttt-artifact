package io.github.ssc_fort.experiments.poi;

/**
 * One TTT-instance experiment: a depth-parameterised input generator {@code g(n)} plus the POI
 * trigger that parses/evaluates it. The bench runs a sweep for <em>every</em> workload, so input
 * generation is attempted for each TTT instance in the candidate catalogue
 * (results/TTT-POI-CANDIDATES.md), and each workload's artifacts land in its own instance folder.
 */
public interface Workload {

    /** Short id, also the CSV file suffix. */
    String name();

    /** The TTT instance this targets (matches a composite in results/findings.json). */
    String targets();

    /** Instance folder under experiments/poi/mvn/poi-ooxml/instances/ (e.g. "01-formula-dependency-graph"),
     *  or "_controls" for the linear baselines that are not candidate vulnerabilities. */
    String instanceDir();

    /** File extension for a saved sample input (xlsx / pptx / docx). */
    String inputExtension();

    /** g(n): a valid input of depth n, as bytes. May throw if the format/schema is unavailable. */
    byte[] generate(int depth) throws Exception;

    /** Trigger: parse/evaluate the input with POI. Let StackOverflowError/OutOfMemoryError escape. */
    void trigger(byte[] input) throws Exception;
}
