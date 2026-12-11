package io.github.ssc_fort.experiments.sods;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/** TTT-instance workloads for com.github.miachm.sods:SODS. */
public final class SodsWorkloads {

    private SodsWorkloads() {}

    public static String libraryLabel() { return "com.github.miachm.sods:SODS:1.10.1"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(wl("columns-repeated", "table:number-columns-repeated=N -> eager cell expansion (OOM)", "01-columns-repeated", SodsGenerators::columnsRepeated));
        ws.add(wl("rows-repeated", "table:number-rows-repeated=N -> eager row expansion (OOM)", "02-rows-repeated", SodsGenerators::rowsRepeated));
        ws.add(wl("repeated-area", "rows-repeated x columns-repeated -> N*N cells (OOM)", "03-repeated-area", SodsGenerators::repeatedArea));
        ws.add(wl("flat-rows", "n real rows (no run-length) -> width, not a bomb (discriminator)", "04-flat-rows", SodsGenerators::flatRows));
        ws.add(wl("flat", "linear control", "_controls", SodsGenerators::flat));
        return ws;
    }

    private static Workload wl(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "ods"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) throws Exception {
        new com.github.miachm.sods.SpreadSheet(new java.io.ByteArrayInputStream(input));
            }
        };
    }
}
