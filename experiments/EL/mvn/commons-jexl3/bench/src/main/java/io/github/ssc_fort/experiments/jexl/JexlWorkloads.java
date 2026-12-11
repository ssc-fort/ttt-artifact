package io.github.ssc_fort.experiments.jexl;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * TTT-instance workloads for org.apache.commons:commons-jexl3. Generators are the shared
 * JexlGenerators; the trigger runs the library on the generated text.
 */
public final class JexlWorkloads {

    private JexlWorkloads() {}

    public static String libraryLabel() { return "org.apache.commons:commons-jexl3:3.3"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(wl("nested-parens", "deeply nested ( ) -> parser recursion", "01-nested-parens", JexlGenerators::nestedParens));
        ws.add(wl("nested-list", "deeply nested list/array literal -> parser recursion", "02-nested-list", JexlGenerators::nestedList));
        ws.add(wl("nested-arithmetic", "right-nested arithmetic -> parser recursion", "03-nested-arithmetic", JexlGenerators::nestedArithmetic));
        ws.add(wl("flat-arithmetic", "flat left-associative arithmetic -> iterative (discriminator)", "04-flat-arithmetic", JexlGenerators::flatArithmetic));
        ws.add(wl("flat", "linear control", "_controls", JexlGenerators::flat));
        return ws;
    }

    private static Workload wl(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "jexl"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) throws Exception {
                String s = new String(input, StandardCharsets.UTF_8);
        org.apache.commons.jexl3.JexlEngine jexl = new org.apache.commons.jexl3.JexlBuilder().create();
        jexl.createExpression(s).evaluate(new org.apache.commons.jexl3.MapContext());
            }
        };
    }
}
