package io.github.ssc_fort.experiments.velocity;

import java.nio.charset.StandardCharsets;

/**
 * Depth-parameterised velocity-engine-core input generators g(n). Each returns text as bytes, so no
 * library is needed to generate — the trigger (in VelocityWorkloads) is where the recursive work runs.
 */
public final class VelocityGenerators {

    private VelocityGenerators() {}

    // 01-nested-if: deeply nested #if -> template parser recursion
    public static byte[] nestedIf(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        sb.append("");
        for (int i = 0; i < n; i++) sb.append("#if(true)");
        sb.append("0");
        for (int i = 0; i < n; i++) sb.append("#end");
        sb.append("");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 02-nested-foreach: deeply nested #foreach -> template parser recursion
    public static byte[] nestedForeach(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        sb.append("");
        for (int i = 0; i < n; i++) sb.append("#foreach($x in [1])");
        sb.append("0");
        for (int i = 0; i < n; i++) sb.append("#end");
        sb.append("");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 03-nested-parens: deeply nested ( ) in a condition -> expression parser recursion
    public static byte[] nestedParens(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        sb.append("#if(");
        for (int i = 0; i < n; i++) sb.append("(");
        sb.append("true");
        for (int i = 0; i < n; i++) sb.append(")");
        sb.append(")#end");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // 04-recursive-macro: self-recursive #macro -> velocimacro.max.depth cap (discriminator)
    public static byte[] recursiveMacro(int depth) {
        int n = Math.max(1, depth);
        return ("#macro(m $n)#if($n > 0)#m($n - 1)#end#end\n#m(" + n + ")")
                .getBytes(StandardCharsets.UTF_8);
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
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-if-" + n + ".vm"), nestedIf(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-foreach-" + n + ".vm"), nestedForeach(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-parens-" + n + ".vm"), nestedParens(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "recursive-macro-" + n + ".vm"), recursiveMacro(n));
        System.out.println("wrote 4 samples at depth " + n);
    }
}
