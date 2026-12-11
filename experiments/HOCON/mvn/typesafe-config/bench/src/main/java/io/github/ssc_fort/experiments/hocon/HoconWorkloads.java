package io.github.ssc_fort.experiments.hocon;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * TTT-instance workloads for com.typesafe:config. Generators are the shared
 * HoconGenerators; the trigger runs the library on the generated text.
 */
public final class HoconWorkloads {

    private HoconWorkloads() {}

    public static String libraryLabel() { return "com.typesafe:config:1.4.3"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(wl("nested-object", "deeply nested object -> HOCON parser recursion", "01-nested-object", HoconGenerators::nestedObject));
        ws.add(wl("nested-array", "deeply nested array -> HOCON parser recursion", "02-nested-array", HoconGenerators::nestedArray));
        ws.add(wl("substitution-bomb", "self-referential substitutions -> exponential resolve (billion-laughs)", "03-substitution-bomb", HoconGenerators::substitutionBomb));
        ws.add(wl("substitution-cycle", "substitution cycle -> cycle detection (discriminator)", "04-substitution-cycle", HoconGenerators::substitutionCycle));
        ws.add(wl("flat", "linear control", "_controls", HoconGenerators::flat));
        return ws;
    }

    private static Workload wl(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "conf"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) throws Exception {
                String s = new String(input, StandardCharsets.UTF_8);
        com.typesafe.config.ConfigFactory.parseString(s).resolve();
            }
        };
    }
}
