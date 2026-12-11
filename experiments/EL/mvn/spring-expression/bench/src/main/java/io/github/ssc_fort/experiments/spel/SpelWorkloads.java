package io.github.ssc_fort.experiments.spel;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * TTT-instance workloads for org.springframework:spring-expression. Generators are the shared
 * SpelGenerators; the trigger runs the library on the generated text.
 */
public final class SpelWorkloads {

    private SpelWorkloads() {}

    public static String libraryLabel() { return "org.springframework:spring-expression:5.3.39"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(wl("nested-parens", "deeply nested ( ) -> parser recursion", "01-nested-parens", SpelGenerators::nestedParens));
        ws.add(wl("nested-list", "deeply nested list/array literal -> parser recursion", "02-nested-list", SpelGenerators::nestedList));
        ws.add(wl("nested-arithmetic", "right-nested arithmetic -> parser recursion", "03-nested-arithmetic", SpelGenerators::nestedArithmetic));
        ws.add(wl("flat-arithmetic", "flat left-associative arithmetic -> iterative (discriminator)", "04-flat-arithmetic", SpelGenerators::flatArithmetic));
        ws.add(wl("flat", "linear control", "_controls", SpelGenerators::flat));
        return ws;
    }

    private static Workload wl(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "spel"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) throws Exception {
                String s = new String(input, StandardCharsets.UTF_8);
        new org.springframework.expression.spel.standard.SpelExpressionParser().parseExpression(s).getValue();
            }
        };
    }
}
