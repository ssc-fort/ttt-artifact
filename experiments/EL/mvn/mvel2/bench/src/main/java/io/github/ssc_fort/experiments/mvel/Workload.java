package io.github.ssc_fort.experiments.mvel;

/** One TTT-instance experiment: a depth-parameterised generator g(n) plus the mvel2 trigger. */
public interface Workload {
    String name();
    String targets();
    String instanceDir();
    String inputExtension();
    byte[] generate(int depth) throws Exception;
    void trigger(byte[] input) throws Exception;
}
