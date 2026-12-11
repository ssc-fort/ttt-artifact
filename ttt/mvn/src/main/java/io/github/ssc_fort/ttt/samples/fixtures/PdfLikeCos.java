package io.github.ssc_fort.ttt.samples.fixtures;

import java.util.HashMap;
import java.util.Map;

/**
 * Self-contained fixture reproducing the <b>PDFBox / COS Page Tree</b> topology
 * (CVE-2018-11797) in miniature, so the TTT analysis can be exercised without the real
 * (large) Apache PDFBox dependency.
 *
 * <ul>
 *   <li><b>Topology</b>: {@link COSDictionary} (container) holds a {@code Map<COSName,COSBase>}
 *       and is itself a subtype of {@link COSBase} (component) — the self-referential
 *       many-to-many shape, exactly like a PDF Page Tree whose nodes point to Page Trees.</li>
 *   <li><b>Traversal</b>: {@link COSParser#checkPagesDictionary} recurses over child
 *       dictionaries reached through the parent's map.</li>
 *   <li><b>Trigger</b>: {@link #main} parses a crafted structure, reaching the traversal.</li>
 * </ul>
 */
public final class PdfLikeCos {

    /** Component role. */
    public abstract static class COSBase { }

    /** A leaf name/key. */
    public static final class COSName extends COSBase {
        final String name;
        COSName(String name) { this.name = name; }
        static final COSName KIDS = new COSName("Kids");
    }

    /** Container role: a dictionary that can contain other dictionaries. */
    public static final class COSDictionary extends COSBase {
        final Map<COSName, COSBase> items = new HashMap<>();
        public void put(COSName key, COSBase value) { items.put(key, value); }
        public COSBase get(COSName key) { return items.get(key); }
    }

    /** Holds the recursive traversal, mirroring org.apache.pdfbox.pdfparser.COSParser. */
    public static final class COSParser {
        /** Recurses into child page-tree dictionaries — the vulnerable traversal. */
        public void checkPagesDictionary(COSDictionary pagesDict) {
            COSBase kids = pagesDict.get(COSName.KIDS);          // heap-access path from the parameter
            if (kids instanceof COSDictionary) {
                checkPagesDictionary((COSDictionary) kids);      // recursive descent into a child
            }
            for (COSBase child : pagesDict.items.values()) {     // collection traversal of children
                if (child instanceof COSDictionary) {
                    checkPagesDictionary((COSDictionary) child);
                }
            }
        }
    }

    /** Trigger: build a small many-to-many page tree and parse it. */
    public static void main(String[] args) {
        COSDictionary root = new COSDictionary();
        COSDictionary a = new COSDictionary();
        COSDictionary b = new COSDictionary();
        COSDictionary shared = new COSDictionary();
        root.put(COSName.KIDS, a);
        root.put(new COSName("K2"), b);
        a.put(COSName.KIDS, shared);   // shared child, referenced by both a and b
        b.put(COSName.KIDS, shared);   // -> many-to-many (acyclic DAG)
        new COSParser().checkPagesDictionary(root);
    }

    private PdfLikeCos() {}
}
