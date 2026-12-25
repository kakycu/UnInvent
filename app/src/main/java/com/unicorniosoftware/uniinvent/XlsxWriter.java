package com.unicorniosoftware.uniinvent;

import android.content.Context;
import java.io.OutputStream;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Generador mínimo de archivos XLSX sin dependencias externas. */
public final class XlsxWriter {
    private XlsxWriter() {}

    public static void write(OutputStream out, String sheetName, String[] headers, List<String[]> rows) throws Exception {
        ZipOutputStream zos = new ZipOutputStream(out);
        // [Content_Types].xml
        zos.putNextEntry(new ZipEntry("[Content_Types].xml"));
        zos.write(("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
                + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
                + "</Types>").getBytes("UTF-8"));
        zos.closeEntry();
        // _rels/.rels
        zos.putNextEntry(new ZipEntry("_rels/.rels"));
        zos.write(("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                + "</Relationships>").getBytes("UTF-8"));
        zos.closeEntry();
        // xl/workbook.xml
        zos.putNextEntry(new ZipEntry("xl/workbook.xml"));
        zos.write(("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
                + "<sheets><sheet name=\"" + esc(sheetName) + "\" sheetId=\"1\" r:id=\"rId1\"/></sheets>"
                + "</workbook>").getBytes("UTF-8"));
        zos.closeEntry();
        // xl/_rels/workbook.xml.rels
        zos.putNextEntry(new ZipEntry("xl/_rels/workbook.xml.rels"));
        zos.write(("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
                + "</Relationships>").getBytes("UTF-8"));
        zos.closeEntry();
        // xl/worksheets/sheet1.xml
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        sb.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetData>");
        // header row
        sb.append("<row r=\"1\">");
        for (int i = 0; i < headers.length; i++) {
            sb.append("<c r=\"").append(colName(i + 1)).append("1\" t=\"inlineStr\"><is><t>").append(escXml(headers[i])).append("</t></is></c>");
        }
        sb.append("</row>");
        int r = 2;
        for (String[] row : rows) {
            sb.append("<row r=\"").append(r).append("\">");
            for (int i = 0; i < row.length; i++) {
                sb.append("<c r=\"").append(colName(i + 1)).append(r).append("\" t=\"inlineStr\"><is><t>").append(escXml(row[i])).append("</t></is></c>");
            }
            sb.append("</row>");
            r++;
        }
        sb.append("</sheetData></worksheet>");
        zos.putNextEntry(new ZipEntry("xl/worksheets/sheet1.xml"));
        zos.write(sb.toString().getBytes("UTF-8"));
        zos.closeEntry();
        zos.finish();
        zos.close();
    }

    private static String colName(int n) {
        StringBuilder s = new StringBuilder();
        while (n > 0) {
            int rem = (n - 1) % 26;
            s.insert(0, (char) ('A' + rem));
            n = (n - 1) / 26;
        }
        return s.toString();
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    private static String escXml(String s) {
        return esc(s);
    }
}