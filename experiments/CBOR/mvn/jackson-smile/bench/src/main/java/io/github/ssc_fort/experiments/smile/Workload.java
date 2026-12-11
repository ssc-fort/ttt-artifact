package io.github.ssc_fort.experiments.smile;

/** One TTT-instance experiment: a depth-parameterised generator g(n) plus the jackson-dataformat-smile trigger. */
public interface Workload {
    String name();
    String targets();
    String instanceDir();
    String inputExtension();
    byte[] generate(int depth) throws Exception;
    void trigger(byte[] input) throws Exception;
}
