package io.github.ssc_fort.experiments.poi;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Crafts an OOXML (.xlsx) package for the OPC relationship-graph TTT instance (instance 06): a
 * valid minimal workbook plus {@code n} custom parts whose relationships form a <b>cycle</b>
 * ({@code part1 -> part2 -> ... -> partN -> part1}).
 *
 * <p>OPC parts reference parts via {@code _rels} relationship parts. {@code OPCPackage.open} reads
 * the package, but resolving <em>related parts</em> is a graph walk: client code that follows
 * {@code getRelatedPart} recursively without a visited set loops forever on such a cycle. So this
 * is a latent hazard for relationship-walking code rather than a parser-internal loop — the trigger
 * exercises exactly that walk.
 *
 * <p>Pure JDK (raw zip of XML parts). Validated with {@code openpyxl} (the workbook opens) and by
 * checking the relationship cycle is present.
 */
public final class OpcGenerators {

    private OpcGenerators() {}

    private static final String CT_NS = "http://schemas.openxmlformats.org/package/2006/content-types";
    private static final String REL_NS = "http://schemas.openxmlformats.org/package/2006/relationships";
    private static final String OFFICE_REL = "http://schemas.openxmlformats.org/officeDocument/2006/relationships";
    private static final String SML = "http://schemas.openxmlformats.org/spreadsheetml/2006/main";
    private static final String NEXT = "http://example.com/ttt/next";   // custom relationship type

    /** A .xlsx whose {@code n} custom parts reference each other in a cycle. n &gt;= 1. */
    public static byte[] cyclicRelationshipsXlsx(int n) {
        if (n < 1) n = 1;
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bos)) {
            put(zip, "[Content_Types].xml", contentTypes(n));
            put(zip, "_rels/.rels",
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
                "<Relationships xmlns=\"" + REL_NS + "\">" +
                "<Relationship Id=\"rId1\" Type=\"" + OFFICE_REL + "/officeDocument\" Target=\"xl/workbook.xml\"/>" +
                "</Relationships>");
            put(zip, "xl/workbook.xml",
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
                "<workbook xmlns=\"" + SML + "\" xmlns:r=\"" + OFFICE_REL + "\">" +
                "<sheets><sheet name=\"S\" sheetId=\"1\" r:id=\"rId1\"/></sheets></workbook>");
            put(zip, "xl/_rels/workbook.xml.rels",
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
                "<Relationships xmlns=\"" + REL_NS + "\">" +
                "<Relationship Id=\"rId1\" Type=\"" + OFFICE_REL + "/worksheet\" Target=\"worksheets/sheet1.xml\"/>" +
                "<Relationship Id=\"rId2\" Type=\"" + NEXT + "\" Target=\"parts/part1.xml\"/>" +   // seed the cycle
                "</Relationships>");
            put(zip, "xl/worksheets/sheet1.xml",
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
                "<worksheet xmlns=\"" + SML + "\"><sheetData/></worksheet>");
            for (int i = 1; i <= n; i++) {
                put(zip, "xl/parts/part" + i + ".xml", "<?xml version=\"1.0\" encoding=\"UTF-8\"?><p/>");
                int next = (i < n) ? (i + 1) : 1;                 // partN -> part1 closes the cycle
                put(zip, "xl/parts/_rels/part" + i + ".xml.rels",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
                    "<Relationships xmlns=\"" + REL_NS + "\">" +
                    "<Relationship Id=\"rId1\" Type=\"" + NEXT + "\" Target=\"part" + next + ".xml\"/>" +
                    "</Relationships>");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return bos.toByteArray();
    }

    private static String contentTypes(int n) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n")
          .append("<Types xmlns=\"").append(CT_NS).append("\">")
          .append("<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>")
          .append("<Default Extension=\"xml\" ContentType=\"application/xml\"/>")
          .append("<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>")
          .append("<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>")
          .append("</Types>");
        return sb.toString();
    }

    private static void put(ZipOutputStream zip, String name, String content) throws Exception {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(content.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    /** Standalone: write opc-cycle-<n>.xlsx into the directory given as arg. */
    public static void main(String[] args) throws Exception {
        String dir = args.length > 0 ? args[0] : ".";
        int n = args.length > 1 ? Integer.parseInt(args[1]) : 4;
        byte[] data = cyclicRelationshipsXlsx(n);
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "opc-cycle-" + n + ".xlsx"), data);
        System.out.println("opc-cycle(" + n + ") = " + data.length + " bytes");
    }
}
