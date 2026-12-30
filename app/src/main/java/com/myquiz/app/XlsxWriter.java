package com.myquiz.app;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Tiny dependency-free .xlsx writer: multiple sheets, bold header row, column widths. Cells: String or Number. */
public class XlsxWriter {
    private final List<String> names = new ArrayList<>();
    private final List<List<Object[]>> data = new ArrayList<>();
    private final List<int[]> widths = new ArrayList<>();

    /** First row of rows is treated as the header (bold). */
    public XlsxWriter addSheet(String name, List<Object[]> rows, int[] colWidths) {
        names.add(name);
        data.add(rows);
        widths.add(colWidths);
        return this;
    }

    public void write(OutputStream os) throws Exception {
        ZipOutputStream z = new ZipOutputStream(os);
        int n = names.size();

        StringBuilder ct = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
                + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>");
        for (int i = 1; i <= n; i++)
            ct.append("<Override PartName=\"/xl/worksheets/sheet").append(i)
              .append(".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>");
        ct.append("</Types>");
        put(z, "[Content_Types].xml", ct.toString());

        put(z, "_rels/.rels", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                + "</Relationships>");

        StringBuilder wb = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
                + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"><sheets>");
        StringBuilder rel = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">");
        for (int i = 1; i <= n; i++) {
            wb.append("<sheet name=\"").append(esc(names.get(i - 1))).append("\" sheetId=\"").append(i)
              .append("\" r:id=\"rId").append(i).append("\"/>");
            rel.append("<Relationship Id=\"rId").append(i)
               .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet")
               .append(i).append(".xml\"/>");
        }
        wb.append("</sheets></workbook>");
        rel.append("<Relationship Id=\"rId").append(n + 1)
           .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/></Relationships>");
        put(z, "xl/workbook.xml", wb.toString());
        put(z, "xl/_rels/workbook.xml.rels", rel.toString());

        put(z, "xl/styles.xml", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                + "<fonts count=\"2\"><font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><sz val=\"11\"/><color rgb=\"FFFFFFFF\"/><name val=\"Calibri\"/></font></fonts>"
                + "<fills count=\"3\"><fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill>"
                + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFC2410C\"/><bgColor indexed=\"64\"/></patternFill></fill></fills>"
                + "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>"
                + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
                + "<cellXfs count=\"2\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
                + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\"/></cellXfs>"
                + "<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>"
                + "</styleSheet>");

        for (int s = 0; s < n; s++) {
            StringBuilder sh = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                    + "<sheetViews><sheetView workbookViewId=\"0\"><pane ySplit=\"1\" topLeftCell=\"A2\" activePane=\"bottomLeft\" state=\"frozen\"/></sheetView></sheetViews>");
            int[] w = widths.get(s);
            if (w != null) {
                sh.append("<cols>");
                for (int c = 0; c < w.length; c++)
                    sh.append("<col min=\"").append(c + 1).append("\" max=\"").append(c + 1)
                      .append("\" width=\"").append(w[c]).append("\" customWidth=\"1\"/>");
                sh.append("</cols>");
            }
            sh.append("<sheetData>");
            List<Object[]> rows = data.get(s);
            for (int r = 0; r < rows.size(); r++) {
                sh.append("<row r=\"").append(r + 1).append("\">");
                Object[] row = rows.get(r);
                for (int c = 0; c < row.length; c++) {
                    String ref = col(c) + (r + 1);
                    String st = r == 0 ? " s=\"1\"" : "";
                    Object v = row[c];
                    if (v instanceof Number) {
                        sh.append("<c r=\"").append(ref).append("\"").append(st).append("><v>").append(v).append("</v></c>");
                    } else {
                        sh.append("<c r=\"").append(ref).append("\"").append(st).append(" t=\"inlineStr\"><is><t xml:space=\"preserve\">")
                          .append(esc(v == null ? "" : v.toString())).append("</t></is></c>");
                    }
                }
                sh.append("</row>");
            }
            sh.append("</sheetData>");
            if (!rows.isEmpty() && rows.get(0).length > 0)
                sh.append("<autoFilter ref=\"A1:").append(col(rows.get(0).length - 1)).append(rows.size()).append("\"/>");
            sh.append("</worksheet>");
            put(z, "xl/worksheets/sheet" + (s + 1) + ".xml", sh.toString());
        }
        z.finish();
    }

    private static void put(ZipOutputStream z, String name, String content) throws Exception {
        z.putNextEntry(new ZipEntry(name));
        z.write(content.getBytes(StandardCharsets.UTF_8));
        z.closeEntry();
    }

    private static String col(int i) {
        String s = "";
        for (i++; i > 0; i = (i - 1) / 26) s = (char) ('A' + (i - 1) % 26) + s;
        return s;
    }

    private static String esc(String s) {
        StringBuilder b = new StringBuilder();
        for (char ch : s.toCharArray()) {
            if (ch == '&') b.append("&amp;");
            else if (ch == '<') b.append("&lt;");
            else if (ch == '>') b.append("&gt;");
            else if (ch == '"') b.append("&quot;");
            else if (ch < 0x20 && ch != '\t' && ch != '\n' && ch != '\r') continue;
            else b.append(ch);
        }
        return b.toString();
    }
}
