package io.github.ssc_fort.experiments.graphql;

/**
 * One TTT-instance experiment: a depth-parameterised GraphQL query generator {@code g(n)} plus the
 * graphql-java trigger that parses or executes it. The bench runs a sweep for every workload.
 */
public interface Workload {
    String name();
    String targets();
    String instanceDir();
    String inputExtension();
    byte[] generate(int depth) throws Exception;
    void trigger(byte[] input) throws Exception;
}
