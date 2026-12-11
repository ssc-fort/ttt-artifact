package io.github.ssc_fort.experiments.poi;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Depth-parameterised generators {@code g(n)} for the POI experiment (docs/AUTOMATION_STRATEGY.md
 * §4). Each produces a valid OOXML {@code .docx} (a WordprocessingML package) as a byte array.
 *
 * <p>The hypothesis, derived from the TTT analysis of {@code poi-ooxml}: the WordprocessingML
 * document model is a composite (a table contains cells, a cell is itself an {@code IBody} that
 * can contain tables), and {@code XWPFDocument} builds that model recursively on load. So a
 * <b>nested-tables</b> document is the recursion-inducing input; a <b>flat</b> document with the
 * same number of tables side-by-side is the linear control.
 *
 * <p>Pure JDK (no POI needed to <em>generate</em> — only to parse in the bench), so the generator
 * can be unit-checked independently.
 */
public final class PoiGenerators {

    private PoiGenerators() {}

    private static final String CONTENT_TYPES =
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
            "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">" +
            "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>" +
            "<Default Extension=\"xml\" ContentType=\"application/xml\"/>" +
            "<Override PartName=\"/word/document.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml\"/>" +
            "</Types>";

    private static final String ROOT_RELS =
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
            "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
            "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"word/document.xml\"/>" +
            "</Relationships>";

    private static final String W_NS =
            "http://schemas.openxmlformats.org/wordprocessingml/2006/main";

    /** Nested tables of depth {@code n}: table -> cell -> table -> ... (recursion candidate). */
    public static byte[] nestedTablesDocx(int depth) {
        StringBuilder inner = new StringBuilder("<w:p/>");           // innermost cell content
        for (int i = 0; i < depth; i++) {
            inner = new StringBuilder(table(inner.toString()));      // wrap in one more table
        }
        return docx(inner.toString());
    }

    /** {@code n} sibling tables, no nesting (linear control). */
    public static byte[] flatTablesDocx(int count) {
        StringBuilder body = new StringBuilder();
        for (int i = 0; i < count; i++) body.append(table("<w:p/>"));
        return docx(body.toString());
    }

    /** One single-cell table whose cell contains {@code cellContent}. */
    private static String table(String cellContent) {
        return "<w:tbl><w:tblPr><w:tblW w:w=\"0\" w:type=\"auto\"/></w:tblPr>" +
               "<w:tr><w:tc><w:tcPr><w:tcW w:w=\"0\" w:type=\"auto\"/></w:tcPr>" +
               cellContent +
               "</w:tc></w:tr></w:tbl>";
    }

    private static byte[] docx(String bodyContent) {
        String document =
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
                "<w:document xmlns:w=\"" + W_NS + "\"><w:body>" +
                bodyContent +
                "<w:sectPr/></w:body></w:document>";
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bos)) {
            put(zip, "[Content_Types].xml", CONTENT_TYPES);
            put(zip, "_rels/.rels", ROOT_RELS);
            put(zip, "word/document.xml", document);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return bos.toByteArray();
    }

    private static void put(ZipOutputStream zip, String name, String content) throws Exception {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(content.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    /** Standalone check: write a couple of files to a directory given as arg. */
    public static void main(String[] args) throws Exception {
        String dir = args.length > 0 ? args[0] : ".";
        int n = args.length > 1 ? Integer.parseInt(args[1]) : 8;
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-" + n + ".docx"), nestedTablesDocx(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "flat-" + n + ".docx"), flatTablesDocx(n));
        System.out.println("nested(" + n + ")=" + nestedTablesDocx(n).length +
                " bytes, flat(" + n + ")=" + flatTablesDocx(n).length + " bytes");
    }
}
