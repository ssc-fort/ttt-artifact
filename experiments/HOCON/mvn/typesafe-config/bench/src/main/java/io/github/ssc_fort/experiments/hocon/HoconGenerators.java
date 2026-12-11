package io.github.ssc_fort.experiments.hocon;

import java.nio.charset.StandardCharsets;

/**
 * Depth-parameterised config input generators g(n). Each returns text as bytes, so no
 * library is needed to generate — the trigger (in HoconWorkloads) is where the recursive work runs.
 */
public final class HoconGenerators {

    private HoconGenerators() {}

    // 01-nested-object: deeply nested object -> HOCON parser recursion
    public static byte[] nestedObject(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        sb.append("");
        for (int i = 0; i < n; i++) sb.append("{a:");
        sb.append("0");
        for (int i = 0; i < n; i++) sb.append("}");
        sb.append("");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 02-nested-array: deeply nested array -> HOCON parser recursion
    public static byte[] nestedArray(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        sb.append("");
        for (int i = 0; i < n; i++) sb.append("[");
        sb.append("0");
        for (int i = 0; i < n; i++) sb.append("]");
        sb.append("");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 03-substitution-bomb: self-referential substitutions -> exponential resolve (billion-laughs)
    public static byte[] substitutionBomb(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder("a0 : \"x\"\n");
        for (int k = 1; k <= n; k++)
            sb.append('a').append(k).append(" : ${a").append(k - 1).append("}${a").append(k - 1).append("}\n");
        sb.append("root : ${a").append(n).append("}\n");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 04-substitution-cycle: substitution cycle -> cycle detection (discriminator)
    public static byte[] substitutionCycle(int depth) {
        int n = Math.max(2, depth);
        StringBuilder sb = new StringBuilder();
        for (int k = 0; k < n; k++)
            sb.append('a').append(k).append(" : ${a").append((k + 1) % n).append("}\n");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // control: linear baseline
    public static byte[] flat(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < n; i++) { if (i > 0) sb.append(','); sb.append('a').append(i).append(":0"); }
        sb.append('}');
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public static void main(String[] args) throws Exception {
        String dir = args.length > 0 ? args[0] : ".";
        int n = args.length > 1 ? Integer.parseInt(args[1]) : 6;
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-object-" + n + ".conf"), nestedObject(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-array-" + n + ".conf"), nestedArray(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "substitution-bomb-" + n + ".conf"), substitutionBomb(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "substitution-cycle-" + n + ".conf"), substitutionCycle(n));
        System.out.println("wrote 4 samples at depth " + n);
    }
}
