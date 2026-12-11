package io.github.ssc_fort.ttt.detect;

import soot.SootClass;

/**
 * Package-based noise filters used to keep the TTT analysis focused on the library under test.
 *
 * <p>Two filters:
 * <ul>
 *   <li>{@link #denied(SootClass)} — JVM/JDK plumbing types that should never be treated as
 *       composites (Throwable, Class, Thread, class-file/reflection internals, I/O, …).
 *       {@code java.util.*} collections are deliberately KEPT, because collection nesting is a
 *       legitimate TTT composite topology (the paper's HashSet SerialDoS).</li>
 *   <li>{@link #reflective(SootClass)} — reflection / class-file machinery that call-path search
 *       must not wander into (this is what produces the {@code toString() -> getDeclaredFields() ->
 *       jdk.internal.classfile.*} noise).</li>
 * </ul>
 */
public final class Pkg {

    private Pkg() {}

    /** JVM/JDK plumbing packages that are never interesting composites (java.util.* is kept). */
    private static final String[] DENY = {
            "jdk.", "sun.", "com.sun.",
            "java.lang.", "java.io.", "java.net.", "java.nio.", "java.security.",
            "java.lang.ref.", "java.awt.", "javax.swing.",
    };

    /** Reflection / class-file / method-handle machinery — do not follow call edges into these. */
    private static final String[] REFLECT = {
            "java.lang.reflect.", "java.lang.invoke.",
            "jdk.internal.reflect.", "jdk.internal.classfile.", "sun.reflect.",
    };

    private static boolean startsWithAny(String n, String[] ps) {
        for (String p : ps) if (n.startsWith(p)) return true;
        return false;
    }

    /** True if {@code c} is JVM/JDK plumbing that should not be a composite (java.util.* excepted). */
    public static boolean denied(SootClass c) {
        if (c == null) return false;
        String n = c.getName();
        if (n.startsWith("java.util.")) return false;   // keep collections — legitimate composites
        return startsWithAny(n, DENY);
    }

    /** True if {@code c} is reflection / class-file machinery to prune from call-path search. */
    public static boolean reflective(SootClass c) {
        if (c == null) return true;                     // unresolved target -> treat as opaque
        return startsWithAny(c.getName(), REFLECT);
    }
}
