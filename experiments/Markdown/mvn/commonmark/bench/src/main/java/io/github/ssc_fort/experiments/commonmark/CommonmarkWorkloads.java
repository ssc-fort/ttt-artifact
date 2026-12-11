package io.github.ssc_fort.experiments.commonmark;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * TTT-instance workloads for org.commonmark:commonmark. Generators are the shared
 * CommonmarkGenerators; the trigger runs the library on the generated input.
 */
public final class CommonmarkWorkloads {

    private CommonmarkWorkloads() {}

    public static String libraryLabel() { return "org.commonmark:commonmark:0.28.0"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(wl("nested-blockquote", "deeply nested blockquote -> block parser recursion", "01-nested-blockquote", CommonmarkGenerators::nestedBlockquote));
        ws.add(wl("nested-brackets", "deeply nested [ ] -> inline link parsing backtracking (quadratic)", "02-nested-brackets", CommonmarkGenerators::nestedBrackets));
        ws.add(wl("nested-emphasis", "many emphasis delimiters -> delimiter-stack processing (quadratic)", "03-nested-emphasis", CommonmarkGenerators::nestedEmphasis));
        ws.add(wl("wide-paragraphs", "many flat paragraphs -> width, not depth (discriminator)", "04-wide-paragraphs", CommonmarkGenerators::wideParagraphs));
        ws.add(wl("flat", "linear control", "_controls", CommonmarkGenerators::flat));
        return ws;
    }

    private static Workload wl(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "md"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) throws Exception {
                String s = new String(input, StandardCharsets.UTF_8);
        org.commonmark.parser.Parser.builder().build().parse(s);
            }
        };
    }
}
