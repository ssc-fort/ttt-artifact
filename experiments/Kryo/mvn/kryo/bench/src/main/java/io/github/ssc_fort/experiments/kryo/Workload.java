package io.github.ssc_fort.experiments.kryo;

/**
 * One TTT-instance experiment: a depth-parameterised object-graph generator {@code g(n)} that Kryo
 * serializes to bytes, plus the Kryo trigger that deserializes them. The bench runs a sweep for
 * every workload.
 */
public interface Workload {
    String name();
    String targets();
    String instanceDir();
    String inputExtension();
    byte[] generate(int depth) throws Exception;
    void trigger(byte[] input) throws Exception;
}
