package io.github.ssc_fort.experiments.handlebars;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * TTT-instance workloads for com.github.jknack:handlebars. Generators are the shared
 * HandlebarsGenerators; the trigger runs the library on the generated text.
 */
public final class HandlebarsWorkloads {

    private HandlebarsWorkloads() {}
    static final com.github.jknack.handlebars.Handlebars HB = new com.github.jknack.handlebars.Handlebars();

    public static String libraryLabel() { return "com.github.jknack:handlebars:4.3.1"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(wl("nested-if", "deeply nested {{#if}} -> template parser recursion", "01-nested-if", HandlebarsGenerators::nestedIf));
        ws.add(wl("nested-each", "deeply nested {{#each}} -> template parser recursion", "02-nested-each", HandlebarsGenerators::nestedEach));
        ws.add(wl("nested-subexpression", "deeply nested (subexpressions) -> parser recursion", "03-nested-subexpression", HandlebarsGenerators::nestedSubexpression));
        ws.add(wl("wide-mustache", "many flat {{a}} -> width, not depth (discriminator)", "04-wide-mustache", HandlebarsGenerators::wideMustache));
        ws.add(wl("flat", "linear control", "_controls", HandlebarsGenerators::flat));
        return ws;
    }

    private static Workload wl(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "hbs"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) throws Exception {
                String s = new String(input, StandardCharsets.UTF_8);
        HB.compileInline(s).apply(new Object());
            }
        };
    }
}
