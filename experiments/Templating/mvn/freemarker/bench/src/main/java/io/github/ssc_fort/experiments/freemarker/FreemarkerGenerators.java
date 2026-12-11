package io.github.ssc_fort.experiments.freemarker;

import java.nio.charset.StandardCharsets;

/**
 * Depth-parameterised freemarker input generators g(n). Each returns text as bytes, so no
 * library is needed to generate — the trigger (in FreemarkerWorkloads) is where the recursive work runs.
 */
public final class FreemarkerGenerators {

    private FreemarkerGenerators() {}

    // 01-nested-directives: deeply nested <#if> -> template parser recursion
    public static byte[] nestedDirectives(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        sb.append("");
        for (int i = 0; i < n; i++) sb.append("<#if true>");
        sb.append("0");
        for (int i = 0; i < n; i++) sb.append("</#if>");
        sb.append("");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 02-nested-interpolation: deeply nested ${(((...)))} -> expression parser recursion
    public static byte[] nestedInterpolation(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        sb.append("${");
        for (int i = 0; i < n; i++) sb.append("(");
        sb.append("0");
        for (int i = 0; i < n; i++) sb.append(")");
        sb.append("}");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 03-recursive-macro: self-recursive macro -> runtime recursion (no depth bound)
    public static byte[] recursiveMacro(int depth) {
        int n = Math.max(1, depth);
        return ("<#macro m n><#if (n > 0)><@m n=n-1/></#if></#macro><@m n=" + n + "/>")
                .getBytes(StandardCharsets.UTF_8);
    }

    // 04-wide-interpolation: many flat interpolations -> width, not depth (discriminator)
    public static byte[] wideInterpolation(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append("${0}");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // control: linear baseline
    public static byte[] flat(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append("0");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public static void main(String[] args) throws Exception {
        String dir = args.length > 0 ? args[0] : ".";
        int n = args.length > 1 ? Integer.parseInt(args[1]) : 6;
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-directives-" + n + ".ftl"), nestedDirectives(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-interpolation-" + n + ".ftl"), nestedInterpolation(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "recursive-macro-" + n + ".ftl"), recursiveMacro(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "wide-interpolation-" + n + ".ftl"), wideInterpolation(n));
        System.out.println("wrote 4 samples at depth " + n);
    }
}
