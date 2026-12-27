package com.unicorniosoftware.uniinvent;

import android.content.Context;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* Generador unico del texto del comprobante. Lo usan WhatsApp, correo y PDF. */
public final class ReceiptText {
    private ReceiptText() {
    }

    public static String build(Context ctx, Db.SaleGroup sg) {
        if (ctx == null || sg == null) {
            return "";
        }
        Db db = Db.get(ctx);
        StringBuilder sb = new StringBuilder();
        sb.append("🧾 Comprobante de venta #").append(sg.groupId).append("\n");
        sb.append("📅 ").append(Ui.prettyShortDate(sg.date));
        String t = timeText(sg.createdAt);
        if (!t.isEmpty()) {
            sb.append("  ⏰ ").append(t);
        }
        sb.append("\n");
        sb.append("🏪 ").append(safe(db.business())).append("\n");
        for (Db.Sale line : sg.lines) {
            sb.append("• ").append(line.productName).append(" x").append(Ui.qty(line.qty))
               .append("  ").append(Ui.money(ctx, line.total)).append("\n");
        }
        sb.append("Subtotal: ").append(Ui.money(ctx, sg.subtotal)).append("\n");
        if (sg.hasAdjustments()) {
            if (sg.discount > 0.005d) {
                sb.append("Descuento: -").append(Ui.money(ctx, sg.discount)).append("\n");
            }
            if (sg.tax > 0.005d) {
                sb.append("Impuesto: ").append(Ui.money(ctx, sg.tax)).append("\n");
            }
            if (sg.tip > 0.005d) {
                sb.append("Propina: ").append(Ui.money(ctx, sg.tip)).append("\n");
            }
            if (Math.abs(sg.rounding) > 0.005d) {
                sb.append("Redondeo: ").append(Ui.money(ctx, sg.rounding)).append("\n");
            }
        }
        sb.append("TOTAL: ").append(Ui.money(ctx, sg.total)).append("\n");
        sb.append("Venta Realizada Por: ").append(sg.sellerName()).append("\n");
        sb.append("Pago: ").append(sg.paymentLabel()).append("\n");
        if (sg.paymentReference != null && !sg.paymentReference.trim().isEmpty()) {
            sb.append("Referencia de Pago: ").append(sg.paymentReference.trim()).append("\n");
        }
        if ("fiado".equals(Db.normalizePaymentKey(sg.payment))) {
            sb.append("Estado: Fiado\n");
        }
        sb.append("¡Gracias por su compra! 🙏");
        return sb.toString();
    }

    private static String safe(String s) {
        return s == null ? "" : s.trim();
    }

    private static String timeText(long j) {
        if (j <= 0) {
            return "";
        }
        try {
            return new SimpleDateFormat("hh:mm:ss a", Locale.US).format(new Date(j));
        } catch (Exception e) {
            return "";
        }
    }
}
