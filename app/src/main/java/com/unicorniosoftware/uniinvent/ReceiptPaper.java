package com.unicorniosoftware.uniinvent;

import android.content.Context;
import android.content.SharedPreferences;
import android.print.PrintAttributes;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Preferencia de papel y generacion del comprobante para impresoras termicas. */
public final class ReceiptPaper {
    public static final String A4 = "a4";
    public static final String T80 = "80mm";
    public static final String T58 = "58mm";
    private static final String PREFS = "uniinvent_prefs";
    private static final String KEY = "receipt_paper";

    private ReceiptPaper() {
    }

    public static String get(Context c) {
        String v = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, A4);
        return (T80.equals(v) || T58.equals(v)) ? v : A4;
    }

    public static void set(Context c, String v) {
        if (!T80.equals(v) && !T58.equals(v)) {
            v = A4;
        }
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, v).apply();
    }

    public static boolean isThermal(Context c) {
        return !A4.equals(get(c));
    }

    public static String label(Context c) {
        String p = get(c);
        if (T80.equals(p)) return "Ticket 80mm (Impresora T\u00e9rmica)";
        if (T58.equals(p)) return "Ticket 58mm (Impresora T\u00e9rmica)";
        return "Carta / A4";
    }

    public static PrintAttributes.MediaSize mediaSize(Context c, Db.SaleGroup sg) {
        String p = get(c);
        if (A4.equals(p)) {
            return PrintAttributes.MediaSize.ISO_A4;
        }
        boolean narrow = T58.equals(p);
        Db db = Db.get(c);
        int contact = 0;
        if (notEmpty(db.address())) contact++;
        if (notEmpty(db.phone())) contact++;
        if (notEmpty(db.email())) contact++;
        if (notEmpty(db.whatsapp())) contact++;
        int itemLines = 0;
        int perLine = narrow ? 24 : 36;
        if (sg != null) {
            for (Db.Sale s : sg.lines) {
                int chars = 22 + (s.productName == null ? 0 : s.productName.length());
                itemLines += Math.max(1, (chars + perLine - 1) / perLine) + 1;
            }
            if (sg.hasAdjustments()) itemLines += 3;
            if (sg.debtId > 0) itemLines += 4;
            itemLines += 1;
        }
        int layout = db.receiptLayout();
        int copies = layout == 0 ? 1 : 2;
        double mm = 52.0 + contact * 4.5 + itemLines * 4.8;
        if (narrow) mm *= 1.15;
        mm = mm * copies + 14.0;
        mm = Math.max(narrow ? 75.0 : 80.0, Math.min(mm, 600.0));
        int widthMils = narrow ? 2283 : 3150;
        int heightMils = (int) Math.ceil(mm * 1000.0 / 25.4);
        return new PrintAttributes.MediaSize(p, narrow ? "Ticket 58mm" : "Ticket 80mm", widthMils, heightMils);
    }

    public static String buildThermalHtml(Context ctx, Db.SaleGroup sg, String business, int layout) {
        String p = get(ctx);
        boolean narrow = T58.equals(p);
        String body;
        if (layout == 1) {
            body = buildTicket(ctx, sg, business, "Copia cliente") + buildTicket(ctx, sg, business, "Copia negocio");
        } else if (layout == 2) {
            body = buildTicket(ctx, sg, business, "") + buildTicket(ctx, sg, business, "");
        } else {
            body = buildTicket(ctx, sg, business, "");
        }
        String css = "@page { size: " + (narrow ? "58mm auto" : "80mm auto") + "; margin: 0; }"
            + "*{box-sizing:border-box}"
            + "html,body{margin:0;padding:0;background:#fff;color:#000;font-family:\"Courier New\",Courier,monospace;-webkit-print-color-adjust:exact;print-color-adjust:exact;}"
            + ".page{padding:2mm 2mm 3mm;}"
            + ".ticket{width:100%;background:#fff;color:#000;font-size:9pt;line-height:1.35;}"
            + ".ticket+.ticket{margin-top:5mm;}"
            + ".shop{font-size:13pt;font-weight:700;text-align:center;word-wrap:break-word;}"
            + ".contact{text-align:center;font-size:8pt;line-height:1.3;}"
            + ".doc{text-align:center;font-weight:700;font-size:10pt;letter-spacing:.5px;}"
            + ".copy{text-align:center;font-size:8pt;font-weight:700;}"
            + ".sep{border-top:1px dashed #000;margin:2mm 0;}"
            + ".row{display:flex;justify-content:space-between;align-items:flex-start;}"
            + ".row span:last-child{padding-left:2mm;white-space:nowrap;text-align:right;}"
            + ".item{margin:0 0 1.5mm;}"
            + ".desc{flex:1;word-wrap:break-word;overflow-wrap:anywhere;}"
            + ".unit{font-size:7.5pt;padding-left:4mm;}"
            + ".total{font-size:12pt;font-weight:700;border-top:1px solid #000;border-bottom:1px solid #000;padding:1mm 0;margin:1mm 0;}"
            + ".seller{font-size:8pt;line-height:1.35;margin:0 0 1mm;}"
            + ".seller .seller-name{font-weight:700;}"
            + ".thanks{text-align:center;font-weight:700;font-size:10pt;margin-top:2mm;}"
            + ".footer{text-align:center;font-size:7.5pt;margin-top:1mm;}"
            + ".narrow .ticket{font-size:7.5pt;line-height:1.3;}"
            + ".narrow .shop{font-size:10.5pt;}"
            + ".narrow .doc{font-size:9pt;}"
            + ".narrow .total{font-size:10pt;}"
            + ".narrow .contact{font-size:7pt;}"
            + ".narrow .thanks{font-size:9pt;}"
            + ".narrow .seller{font-size:7pt;}";
        return "<!DOCTYPE html><html lang=\"es\"><head><meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\"><title>Comprobante de venta</title><style>"
            + css
            + "</style></head><body class=\"" + (narrow ? "narrow" : "wide") + "\"><div class=\"page\">"
            + body
            + "</div></body></html>";
    }

    private static String buildTicket(Context ctx, Db.SaleGroup sg, String business, String copyLabel) {
        if (sg == null) return "";
        Db db = Db.get(ctx);
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"ticket\">");
        sb.append("<div class=\"shop\">").append(esc(business)).append("</div>");
        String contact = contactHtml(db);
        if (!contact.isEmpty()) sb.append("<div class=\"contact\">").append(contact).append("</div>");
        sb.append("<div class=\"sep\"></div>");
        sb.append("<div class=\"doc\">COMPROBANTE DE VENTA</div>");
        if (copyLabel != null && !copyLabel.trim().isEmpty()) {
            sb.append("<div class=\"copy\">").append(esc(copyLabel)).append("</div>");
        }
        sb.append("<div class=\"sep\"></div>");
        row(sb, "Folio", "#" + sg.groupId);
        row(sb, "Fecha", dateText(sg.date));
        row(sb, "Hora", timeText(sg.createdAt));
        row(sb, "Art\u00edculos", sg.lines.size() + " \u00b7 " + Ui.qty(sg.units()) + " uds.");
        sb.append("<div class=\"sep\"></div>");
        for (Db.Sale s : sg.lines) {
            sb.append("<div class=\"item\"><div class=\"row\"><span class=\"desc\">")
                .append(esc(Ui.qty(s.qty) + " x " + (s.productName == null ? "" : s.productName)))
                .append("</span><span>").append(esc(Ui.money(ctx, s.subtotal()))).append("</span></div>")
                .append("<div class=\"unit\">@ ").append(esc(Ui.money(ctx, s.unitPrice))).append(" c/u</div></div>");
        }
        sb.append("<div class=\"sep\"></div>");
        row(sb, "Subtotal", Ui.money(ctx, sg.subtotal));
        if (sg.hasAdjustments()) {
            if (sg.discount > 0.005d) row(sb, "Descuento", "-" + Ui.money(ctx, sg.discount));
            if (sg.tax > 0.005d) row(sb, "Impuesto", Ui.money(ctx, sg.tax));
            if (sg.tip > 0.005d) row(sb, "Propina", Ui.money(ctx, sg.tip));
            if (Math.abs(sg.rounding) > 0.005d) row(sb, "Redondeo", (sg.rounding < 0 ? "-" : "+") + Ui.money(ctx, Math.abs(sg.rounding)));
        }
        sb.append("<div class=\"row total\"><span>TOTAL</span><span>").append(esc(Ui.money(ctx, sg.total))).append("</span></div>");
        sb.append("<div class=\"seller\">Venta Realizada Por: <strong class=\"seller-name\">").append(esc(sg.sellerName())).append("</strong></div>");
        row(sb, "Pago", paymentLabel(sg.payment));
        if (sg.paymentReference != null && !sg.paymentReference.trim().isEmpty()) row(sb, "Referencia de pago", sg.paymentReference.trim());
        if ("fiado".equals(Db.normalizePaymentKey(sg.payment))) row(sb, "Estado", "Fiado");
        if (sg.debtId > 0) {
            Db.Debt debt = db.debt(sg.debtId);
            if (debt != null) {
                boolean paid = debt.paid >= debt.amount - 0.005d;
                sb.append("<div class=\"sep\"></div>");
                row(sb, "Cliente", debt.customerName == null || debt.customerName.trim().isEmpty() ? "Cliente" : debt.customerName.trim());
                row(sb, "Estado", paid ? "Pagada" : "Pendiente");
                if (!paid && notEmpty(debt.dueDate)) row(sb, "Vence", Ui.prettyShortDate(debt.dueDate));
            }
        }
        sb.append("<div class=\"sep\"></div>");
        sb.append("<div class=\"thanks\">\u00a1Gracias por su compra!</div>");
        sb.append("<div class=\"footer\">Conserve este recibo para cualquier aclaraci\u00f3n o cambio.</div>");
        sb.append("</div>");
        return sb.toString();
    }

    private static String contactHtml(Db db) {
        StringBuilder sb = new StringBuilder();
        addContact(sb, "Direcci\u00f3n", db.address());
        addContact(sb, "Tel.", db.phone());
        addContact(sb, "Correo", db.email());
        addContact(sb, "WhatsApp", db.whatsapp());
        return sb.toString();
    }

    private static void addContact(StringBuilder sb, String label, String value) {
        if (!notEmpty(value)) return;
        if (sb.length() > 0) sb.append("<br>");
        sb.append(esc(label)).append(": ").append(esc(value.trim()));
    }

    private static void row(StringBuilder sb, String k, String v) {
        sb.append("<div class=\"row\"><span>").append(esc(k)).append("</span><span>").append(esc(v)).append("</span></div>");
    }

    private static String paymentLabel(String key) {
        return Db.paymentLabel(key);
    }

    private static String dateText(String raw) {
        if (!notEmpty(raw)) return "";
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(raw.trim());
            return new SimpleDateFormat("d MMM yyyy", new Locale("es", "ES")).format(d);
        } catch (Exception e) {
            return raw;
        }
    }

    private static String timeText(long millis) {
        if (millis <= 0) return "";
        try {
            return new SimpleDateFormat("hh:mm a", new Locale("es", "ES")).format(new Date(millis));
        } catch (Exception e) {
            return "";
        }
    }

    private static boolean notEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
}
