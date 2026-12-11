package io.github.ssc_fort.experiments.jsonld;

/**
 * One TTT-instance experiment: a depth-parameterised JSON-LD generator {@code g(n)} plus the
 * titanium trigger that expands/frames it. The bench runs a sweep for every workload, so input
 * generation is attempted for each candidate JSON-LD amplifier (results/JSONLD-CANDIDATES.md), and
 * each workload's artifacts land in its own instance folder.
 */
public interface Workload {

    /** Short id, also the CSV file suffix. */
    String name();

    /** The candidate amplifier this targets (matches results/JSONLD-CANDIDATES.md). */
    String targets();

    /** Instance folder under experiments/json-ld/mvn/titanium-json-ld/instances/, or "_controls" for baselines. */
    String instanceDir();

    /** File extension for a saved sample input. */
    String inputExtension();

    /** g(n): a valid JSON-LD document of depth n, as bytes. */
    byte[] generate(int depth) throws Exception;

    /** Trigger: expand/frame the input with titanium. Let StackOverflowError/OutOfMemoryError escape. */
    void trigger(byte[] input) throws Exception;
}
