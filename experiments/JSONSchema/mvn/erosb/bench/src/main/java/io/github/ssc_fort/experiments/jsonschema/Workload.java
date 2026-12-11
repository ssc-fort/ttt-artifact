package io.github.ssc_fort.experiments.jsonschema;

/**
 * One TTT-instance experiment: a depth-parameterised generator {@code g(n)} (a
 * {@code {"schema":…,"instance":…}} envelope) plus the trigger that loads the schema and validates
 * the instance with the library under test. The bench runs a sweep for every workload.
 */
public interface Workload {
    String name();
    String targets();
    String instanceDir();
    String inputExtension();
    byte[] generate(int depth) throws Exception;
    void trigger(byte[] input) throws Exception;
}
