package io.github.ssc_fort.experiments.commonmark;

import java.nio.charset.StandardCharsets;

/**
 * Depth-parameterised commonmark input generators g(n). Each returns bytes, so no library is
 * needed to generate — the trigger (in CommonmarkWorkloads) is where the recursive work runs.
 */
public final class CommonmarkGenerators {

    private CommonmarkGenerators() {}

    // 01-nested-blockquote: deeply nested blockquote -> block parser recursion
    public static byte[] nestedBlockquote(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        sb.append("");
        for (int i = 0; i < n; i++) sb.append("> ");
        sb.append("");
        for (int i = 0; i < n; i++) sb.append("");
        sb.append("x");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 02-nested-brackets: deeply nested [ ] -> inline link parsing backtracking (quadratic)
    public static byte[] nestedBrackets(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        sb.append("");
        for (int i = 0; i < n; i++) sb.append("[");
        sb.append("a");
        for (int i = 0; i < n; i++) sb.append("]");
        sb.append("");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 03-nested-emphasis: many emphasis delimiters -> delimiter-stack processing (quadratic)
    public static byte[] nestedEmphasis(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        sb.append("");
        for (int i = 0; i < n; i++) sb.append("*");
        sb.append("a");
        for (int i = 0; i < n; i++) sb.append("*");
        sb.append("");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 04-wide-paragraphs: many flat paragraphs -> width, not depth (discriminator)
    public static byte[] wideParagraphs(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append("a

");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // control: linear baseline
    public static byte[] flat(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append("x");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public static void main(String[] args) throws Exception {
        String dir = args.length > 0 ? args[0] : ".";
        int n = args.length > 1 ? Integer.parseInt(args[1]) : 6;
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-blockquote-" + n + ".md"), nestedBlockquote(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-brackets-" + n + ".md"), nestedBrackets(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-emphasis-" + n + ".md"), nestedEmphasis(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "wide-paragraphs-" + n + ".md"), wideParagraphs(n));
        System.out.println("wrote 4 samples at depth " + n);
    }
}
