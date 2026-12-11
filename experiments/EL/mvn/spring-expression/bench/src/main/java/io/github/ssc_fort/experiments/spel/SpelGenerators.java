package io.github.ssc_fort.experiments.spel;

import java.nio.charset.StandardCharsets;

/**
 * Depth-parameterised spring-expression input generators g(n). Each returns text as bytes, so no
 * library is needed to generate — the trigger (in SpelWorkloads) is where the recursive work runs.
 */
public final class SpelGenerators {

    private SpelGenerators() {}

    // 01-nested-parens: deeply nested ( ) -> parser recursion
    public static byte[] nestedParens(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        sb.append("");
        for (int i = 0; i < n; i++) sb.append("(");
        sb.append("0");
        for (int i = 0; i < n; i++) sb.append(")");
        sb.append("");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 02-nested-list: deeply nested list/array literal -> parser recursion
    public static byte[] nestedList(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        sb.append("");
        for (int i = 0; i < n; i++) sb.append("{");
        sb.append("0");
        for (int i = 0; i < n; i++) sb.append("}");
        sb.append("");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 03-nested-arithmetic: right-nested arithmetic -> parser recursion
    public static byte[] nestedArithmetic(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder("0");
        for (int i = 0; i < n; i++) { sb.insert(0, "(1+"); sb.append(")"); }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 04-flat-arithmetic: flat left-associative arithmetic -> iterative (discriminator)
    public static byte[] flatArithmetic(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) { if (i > 0) sb.append('+'); sb.append('1'); }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // control: linear baseline
    public static byte[] flat(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        sb.append("");
        for (int i = 0; i < n; i++) sb.append("");
        sb.append("0");
        for (int i = 0; i < n; i++) sb.append("");
        sb.append("");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public static void main(String[] args) throws Exception {
        String dir = args.length > 0 ? args[0] : ".";
        int n = args.length > 1 ? Integer.parseInt(args[1]) : 6;
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-parens-" + n + ".spel"), nestedParens(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-list-" + n + ".spel"), nestedList(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-arithmetic-" + n + ".spel"), nestedArithmetic(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "flat-arithmetic-" + n + ".spel"), flatArithmetic(n));
        System.out.println("wrote 4 samples at depth " + n);
    }
}
