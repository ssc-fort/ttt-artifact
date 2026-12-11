package io.github.ssc_fort.experiments.poi;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Depth-parameterised generator for the DrawingML group-shape TTT instance (instance 03): a valid
 * PresentationML {@code .pptx} with {@code n} nested {@code <p:grpSp>} groups in the slide's shape
 * tree. Pure JDK — the package is written as raw OOXML (a zip of XML parts), so <b>no POI is needed
 * to generate</b>; POI is used only as the trigger (open + recursive {@code getShapes()}).
 *
 * <p>Validated with {@code python-pptx} (opens the package and walks all nested groups). The
 * minimal package includes the parts POI/PresentationML require: presentation, one slide master,
 * one slide layout, the slide, and a theme, with the relationships linking them.
 */
public final class PptxGenerators {

    private PptxGenerators() {}

    private static final String P = "http://schemas.openxmlformats.org/presentationml/2006/main";
    private static final String A = "http://schemas.openxmlformats.org/drawingml/2006/main";
    private static final String R = "http://schemas.openxmlformats.org/officeDocument/2006/relationships";

    private static final String CONTENT_TYPES =
        "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
        "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">" +
        "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>" +
        "<Default Extension=\"xml\" ContentType=\"application/xml\"/>" +
        "<Override PartName=\"/ppt/presentation.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.presentationml.presentation.main+xml\"/>" +
        "<Override PartName=\"/ppt/slideMasters/slideMaster1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.presentationml.slideMaster+xml\"/>" +
        "<Override PartName=\"/ppt/slideLayouts/slideLayout1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.presentationml.slideLayout+xml\"/>" +
        "<Override PartName=\"/ppt/slides/slide1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.presentationml.slide+xml\"/>" +
        "<Override PartName=\"/ppt/theme/theme1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.theme+xml\"/>" +
        "</Types>";

    private static final String ROOT_RELS =
        "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
        "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
        "<Relationship Id=\"rId1\" Type=\"" + R + "/officeDocument\" Target=\"ppt/presentation.xml\"/>" +
        "</Relationships>";

    private static final String PRESENTATION =
        "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
        "<p:presentation xmlns:a=\"" + A + "\" xmlns:r=\"" + R + "\" xmlns:p=\"" + P + "\">" +
        "<p:sldMasterIdLst><p:sldMasterId id=\"2147483648\" r:id=\"rId1\"/></p:sldMasterIdLst>" +
        "<p:sldIdLst><p:sldId id=\"256\" r:id=\"rId2\"/></p:sldIdLst>" +
        "<p:sldSz cx=\"9144000\" cy=\"6858000\"/><p:notesSz cx=\"6858000\" cy=\"9144000\"/>" +
        "</p:presentation>";

    private static final String PRESENTATION_RELS =
        "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
        "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
        "<Relationship Id=\"rId1\" Type=\"" + R + "/slideMaster\" Target=\"slideMasters/slideMaster1.xml\"/>" +
        "<Relationship Id=\"rId2\" Type=\"" + R + "/slide\" Target=\"slides/slide1.xml\"/>" +
        "<Relationship Id=\"rId3\" Type=\"" + R + "/theme\" Target=\"theme/theme1.xml\"/>" +
        "</Relationships>";

    private static String emptySpTree() {
        return "<p:spTree><p:nvGrpSpPr><p:cNvPr id=\"1\" name=\"\"/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr>" +
               "<p:grpSpPr/></p:spTree>";
    }

    private static final String SLIDE_MASTER =
        "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
        "<p:sldMaster xmlns:a=\"" + A + "\" xmlns:r=\"" + R + "\" xmlns:p=\"" + P + "\">" +
        "<p:cSld>" + emptySpTree() + "</p:cSld>" +
        "<p:clrMap bg1=\"lt1\" tx1=\"dk1\" bg2=\"lt2\" tx2=\"dk2\" accent1=\"accent1\" accent2=\"accent2\" " +
        "accent3=\"accent3\" accent4=\"accent4\" accent5=\"accent5\" accent6=\"accent6\" hlink=\"hlink\" folHlink=\"folHlink\"/>" +
        "<p:sldLayoutIdLst><p:sldLayoutId id=\"2147483649\" r:id=\"rId1\"/></p:sldLayoutIdLst>" +
        "</p:sldMaster>";

    private static final String SLIDE_MASTER_RELS =
        "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
        "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
        "<Relationship Id=\"rId1\" Type=\"" + R + "/slideLayout\" Target=\"../slideLayouts/slideLayout1.xml\"/>" +
        "<Relationship Id=\"rId2\" Type=\"" + R + "/theme\" Target=\"../theme/theme1.xml\"/>" +
        "</Relationships>";

    private static final String SLIDE_LAYOUT =
        "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
        "<p:sldLayout xmlns:a=\"" + A + "\" xmlns:r=\"" + R + "\" xmlns:p=\"" + P + "\" type=\"blank\" preserve=\"1\">" +
        "<p:cSld name=\"Blank\">" + emptySpTree() + "</p:cSld>" +
        "<p:clrMapOvr><a:masterClrMapping/></p:clrMapOvr>" +
        "</p:sldLayout>";

    private static final String SLIDE_LAYOUT_RELS =
        "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
        "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
        "<Relationship Id=\"rId1\" Type=\"" + R + "/slideMaster\" Target=\"../slideMasters/slideMaster1.xml\"/>" +
        "</Relationships>";

    private static final String SLIDE_RELS =
        "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
        "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
        "<Relationship Id=\"rId1\" Type=\"" + R + "/slideLayout\" Target=\"../slideLayouts/slideLayout1.xml\"/>" +
        "</Relationships>";

    private static String theme() {
        String fill = "<a:solidFill><a:schemeClr val=\"phClr\"/></a:solidFill>";
        String line = "<a:ln w=\"9525\" cap=\"flat\" cmpd=\"sng\" algn=\"ctr\">" + fill + "<a:prstDash val=\"solid\"/></a:ln>";
        String font = "<a:latin typeface=\"Calibri\"/><a:ea typeface=\"\"/><a:cs typeface=\"\"/>";
        StringBuilder clr = new StringBuilder();
        String[][] c = {{"dk1","000000"},{"lt1","FFFFFF"},{"dk2","1F497D"},{"lt2","EEECE1"},
                {"accent1","4F81BD"},{"accent2","C0504D"},{"accent3","9BBB59"},{"accent4","8064A2"},
                {"accent5","4BACC6"},{"accent6","F79646"},{"hlink","0000FF"},{"folHlink","800080"}};
        for (String[] e : c) clr.append("<a:").append(e[0]).append("><a:srgbClr val=\"")
                .append(e[1]).append("\"/></a:").append(e[0]).append('>');
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
               "<a:theme xmlns:a=\"" + A + "\" name=\"Office Theme\"><a:themeElements>" +
               "<a:clrScheme name=\"Office\">" + clr + "</a:clrScheme>" +
               "<a:fontScheme name=\"Office\"><a:majorFont>" + font + "</a:majorFont><a:minorFont>" + font + "</a:minorFont></a:fontScheme>" +
               "<a:fmtScheme name=\"Office\">" +
               "<a:fillStyleLst>" + fill + fill + fill + "</a:fillStyleLst>" +
               "<a:lnStyleLst>" + line + line + line + "</a:lnStyleLst>" +
               "<a:effectStyleLst><a:effectStyle><a:effectLst/></a:effectStyle><a:effectStyle><a:effectLst/></a:effectStyle><a:effectStyle><a:effectLst/></a:effectStyle></a:effectStyleLst>" +
               "<a:bgFillStyleLst>" + fill + fill + fill + "</a:bgFillStyleLst>" +
               "</a:fmtScheme></a:themeElements></a:theme>";
    }

    /** {@code n} nested groups; innermost holds a small textbox shape so it is not pruned. */
    private static String nestedGroups(int depth) {
        String node =
            "<p:sp><p:nvSpPr><p:cNvPr id=\"1000\" name=\"tb\"/><p:cNvSpPr/><p:nvPr/></p:nvSpPr>" +
            "<p:spPr><a:xfrm><a:off x=\"0\" y=\"0\"/><a:ext cx=\"100\" cy=\"100\"/></a:xfrm>" +
            "<a:prstGeom prst=\"rect\"><a:avLst/></a:prstGeom></p:spPr>" +
            "<p:txBody><a:bodyPr/><a:p><a:r><a:t>x</a:t></a:r></a:p></p:txBody></p:sp>";
        for (int i = 0; i < depth; i++) {
            int gid = 100 + i;
            node = "<p:grpSp><p:nvGrpSpPr><p:cNvPr id=\"" + gid + "\" name=\"g" + i + "\"/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr>" +
                   "<p:grpSpPr><a:xfrm><a:off x=\"0\" y=\"0\"/><a:ext cx=\"100\" cy=\"100\"/>" +
                   "<a:chOff x=\"0\" y=\"0\"/><a:chExt cx=\"100\" cy=\"100\"/></a:xfrm></p:grpSpPr>" + node + "</p:grpSp>";
        }
        return node;
    }

    private static String slide(int depth) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
               "<p:sld xmlns:a=\"" + A + "\" xmlns:r=\"" + R + "\" xmlns:p=\"" + P + "\">" +
               "<p:cSld><p:spTree><p:nvGrpSpPr><p:cNvPr id=\"1\" name=\"\"/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr>" +
               "<p:grpSpPr/>" + nestedGroups(depth) + "</p:spTree></p:cSld>" +
               "<p:clrMapOvr><a:masterClrMapping/></p:clrMapOvr></p:sld>";
    }

    /** g(n): a .pptx whose single slide contains n nested group shapes. */
    public static byte[] nestedGroupsPptx(int depth) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bos)) {
            put(zip, "[Content_Types].xml", CONTENT_TYPES);
            put(zip, "_rels/.rels", ROOT_RELS);
            put(zip, "ppt/presentation.xml", PRESENTATION);
            put(zip, "ppt/_rels/presentation.xml.rels", PRESENTATION_RELS);
            put(zip, "ppt/slideMasters/slideMaster1.xml", SLIDE_MASTER);
            put(zip, "ppt/slideMasters/_rels/slideMaster1.xml.rels", SLIDE_MASTER_RELS);
            put(zip, "ppt/slideLayouts/slideLayout1.xml", SLIDE_LAYOUT);
            put(zip, "ppt/slideLayouts/_rels/slideLayout1.xml.rels", SLIDE_LAYOUT_RELS);
            put(zip, "ppt/slides/slide1.xml", slide(depth));
            put(zip, "ppt/slides/_rels/slide1.xml.rels", SLIDE_RELS);
            put(zip, "ppt/theme/theme1.xml", theme());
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

    /** Standalone: write nested-<n>.pptx into the directory given as arg. */
    public static void main(String[] args) throws Exception {
        String dir = args.length > 0 ? args[0] : ".";
        int n = args.length > 1 ? Integer.parseInt(args[1]) : 8;
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "group-shapes-" + n + ".pptx"),
                nestedGroupsPptx(n));
        System.out.println("group-shapes(" + n + ") = " + nestedGroupsPptx(n).length + " bytes");
    }
}
