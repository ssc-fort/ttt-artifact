package io.github.ssc_fort.experiments.saxon;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * TTT-instance workloads for net.sf.saxon:Saxon-HE. Generators are the shared
 * SaxonGenerators; the trigger runs the library on the generated input.
 */
public final class SaxonWorkloads {

    private SaxonWorkloads() {}

    public static String libraryLabel() { return "net.sf.saxon:Saxon-HE:12.5"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(wl("nested-parens", "deeply nested ( ) -> XPath parser recursion", "01-nested-parens", SaxonGenerators::nestedParens));
        ws.add(wl("nested-predicate", "deeply nested predicates a[a[...]] -> XPath parser recursion", "02-nested-predicate", SaxonGenerators::nestedPredicate));
        ws.add(wl("nested-arithmetic", "right-nested arithmetic -> XPath parser recursion", "03-nested-arithmetic", SaxonGenerators::nestedArithmetic));
        ws.add(wl("flat-arithmetic", "flat left-associative arithmetic -> iterative (discriminator)", "04-flat-arithmetic", SaxonGenerators::flatArithmetic));
        ws.add(wl("flat", "linear control", "_controls", SaxonGenerators::flat));
        return ws;
    }

    private static Workload wl(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "xpath"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) throws Exception {
                String s = new String(input, StandardCharsets.UTF_8);
        new net.sf.saxon.s9api.Processor(false).newXPathCompiler().compile(s);
            }
        };
    }
}
