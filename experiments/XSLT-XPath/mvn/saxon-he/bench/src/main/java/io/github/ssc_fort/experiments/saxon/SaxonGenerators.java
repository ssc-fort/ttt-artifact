package io.github.ssc_fort.experiments.saxon;

import java.nio.charset.StandardCharsets;

/**
 * Depth-parameterised Saxon-HE input generators g(n). Each returns bytes, so no library is
 * needed to generate — the trigger (in SaxonWorkloads) is where the recursive work runs.
 */
public final class SaxonGenerators {

    private SaxonGenerators() {}

    // 01-nested-parens: deeply nested ( ) -> XPath parser recursion
    public static byte[] nestedParens(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        sb.append("");
        for (int i = 0; i < n; i++) sb.append("(");
        sb.append("1");
        for (int i = 0; i < n; i++) sb.append(")");
        sb.append("");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 02-nested-predicate: deeply nested predicates a[a[...]] -> XPath parser recursion
    public static byte[] nestedPredicate(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder("1");
        for (int i = 0; i < n; i++) { sb.insert(0, "a["); sb.append("]"); }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 03-nested-arithmetic: right-nested arithmetic -> XPath parser recursion
    public static byte[] nestedArithmetic(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder("1");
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
        for (int i = 0; i < n; i++) sb.append("1");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public static void main(String[] args) throws Exception {
        String dir = args.length > 0 ? args[0] : ".";
        int n = args.length > 1 ? Integer.parseInt(args[1]) : 6;
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-parens-" + n + ".xpath"), nestedParens(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-predicate-" + n + ".xpath"), nestedPredicate(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-arithmetic-" + n + ".xpath"), nestedArithmetic(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "flat-arithmetic-" + n + ".xpath"), flatArithmetic(n));
        System.out.println("wrote 4 samples at depth " + n);
    }
}
