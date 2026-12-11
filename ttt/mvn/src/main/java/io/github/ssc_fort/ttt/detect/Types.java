package io.github.ssc_fort.ttt.detect;

import soot.ArrayType;
import soot.RefType;
import soot.Scene;
import soot.SootClass;
import soot.Type;
import soot.tagkit.Tag;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Type-graph helpers: subtype tests and association (component-type) extraction, used by
 * {@link CompositeDetector}. Encapsulates the {@code Esubtype} and {@code Eassoc} edges of
 * Definition 1 of the paper.
 */
public final class Types {

    private Types() {}

    /** True if {@code sub} is a subtype of (assignable to) {@code sup}. Models an
     *  {@code Esubtype} edge {@code (sub -> sup)}. */
    public static boolean isSubtype(SootClass sub, SootClass sup) {
        if (sub == null || sup == null) return false;
        if (sub.equals(sup)) return true;
        try {
            return Scene.v().getOrMakeFastHierarchy().canStoreType(sub.getType(), sup.getType());
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** True if {@code t} is a container type: an array, or a subtype of Collection/Map. */
    public static boolean isContainerType(Type t) {
        if (t instanceof ArrayType) return true;
        if (!(t instanceof RefType)) return false;
        SootClass c = ((RefType) t).getSootClass();
        return isSubtypeName(c, "java.util.Collection") || isSubtypeName(c, "java.util.Map");
    }

    private static boolean isSubtypeName(SootClass c, String superName) {
        if (!Scene.v().containsClass(superName)) return false;
        SootClass sup = Scene.v().getSootClass(superName);
        return isSubtype(c, sup);
    }

    /**
     * The component (association-target) classes of a field type: for an array the element
     * class; for a generic collection the classes named in its generic signature; otherwise
     * the field type's own class. {@code java.lang.Object} is excluded to avoid the trivial
     * "everything is a subtype of Object" match.
     */
    public static List<SootClass> componentClasses(Type fieldType, Tag signatureTag) {
        List<SootClass> out = new ArrayList<>();
        // array element type
        if (fieldType instanceof ArrayType) {
            Type base = ((ArrayType) fieldType).baseType;
            addRef(out, base);
        }
        // generic type arguments from the SignatureTag (survives erasure in bytecode)
        String sig = null;
        if (signatureTag instanceof soot.tagkit.SignatureTag) {
            sig = ((soot.tagkit.SignatureTag) signatureTag).getSignature();
        } else if (signatureTag != null) {
            sig = signatureTag.toString();
        }
        if (sig != null) {
            for (String name : refTypesInSignature(sig)) {
                if (Scene.v().containsClass(name)) out.add(Scene.v().getSootClass(name));
            }
        }
        // the raw field type itself
        addRef(out, fieldType);
        out.removeIf(c -> c == null || c.getName().equals("java.lang.Object"));
        return out;
    }

    private static void addRef(List<SootClass> out, Type t) {
        if (t instanceof RefType) out.add(((RefType) t).getSootClass());
    }

    private static final Pattern REF = Pattern.compile("L([A-Za-z0-9_/$]+);");

    /** Extract fully-qualified reference type names from a JVM generic signature string. */
    static List<String> refTypesInSignature(String sig) {
        List<String> names = new ArrayList<>();
        if (sig == null) return names;
        Matcher m = REF.matcher(sig);
        while (m.find()) {
            names.add(m.group(1).replace('/', '.'));
        }
        return names;
    }
}
