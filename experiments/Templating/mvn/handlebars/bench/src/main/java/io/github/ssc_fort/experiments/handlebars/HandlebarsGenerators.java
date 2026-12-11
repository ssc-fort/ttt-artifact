package io.github.ssc_fort.experiments.handlebars;

import java.nio.charset.StandardCharsets;

/**
 * Depth-parameterised handlebars input generators g(n). Each returns text as bytes, so no
 * library is needed to generate — the trigger (in HandlebarsWorkloads) is where the recursive work runs.
 */
public final class HandlebarsGenerators {

    private HandlebarsGenerators() {}

    // 01-nested-if: deeply nested {{#if}} -> template parser recursion
    public static byte[] nestedIf(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        sb.append("");
        for (int i = 0; i < n; i++) sb.append("{{#if a}}");
        sb.append("0");
        for (int i = 0; i < n; i++) sb.append("{{/if}}");
        sb.append("");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 02-nested-each: deeply nested {{#each}} -> template parser recursion
    public static byte[] nestedEach(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        sb.append("");
        for (int i = 0; i < n; i++) sb.append("{{#each a}}");
        sb.append("0");
        for (int i = 0; i < n; i++) sb.append("{{/each}}");
        sb.append("");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 03-nested-subexpression: deeply nested (subexpressions) -> parser recursion
    public static byte[] nestedSubexpression(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        sb.append("{{");
        for (int i = 0; i < n; i++) sb.append("a (");
        sb.append("x");
        for (int i = 0; i < n; i++) sb.append(")");
        sb.append("}}");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 04-wide-mustache: many flat {{a}} -> width, not depth (discriminator)
    public static byte[] wideMustache(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append("{{a}}");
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
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-if-" + n + ".hbs"), nestedIf(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-each-" + n + ".hbs"), nestedEach(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-subexpression-" + n + ".hbs"), nestedSubexpression(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "wide-mustache-" + n + ".hbs"), wideMustache(n));
        System.out.println("wrote 4 samples at depth " + n);
    }
}
