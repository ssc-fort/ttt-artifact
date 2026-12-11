package io.github.ssc_fort.experiments.ion;

/**
 * One TTT-instance experiment: a depth-parameterised Ion document generator {@code g(n)} plus the
 * ion-java trigger that loads (materializes) it. The bench runs a sweep for every workload.
 */
public interface Workload {
    String name();
    String targets();
    String instanceDir();
    String inputExtension();
    byte[] generate(int depth) throws Exception;
    void trigger(byte[] input) throws Exception;
}
