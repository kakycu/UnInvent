package com.unicorniosoftware.uniinvent;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Vista previa nativa del comprobante de venta (sin WebView).
 * Replica el diseño del HTML original: ticket blanco con bordes festoneados,
 * tipografía y columnas del recibo, código de barras CODE_128 y QR de WhatsApp.
 */
public final class ReceiptPreview {
    private static final int C_TEXT = 0xFF2B2F36;
    private static final int C_CONTACT = 0xFF555D68;
    private static final int C_LABEL = 0xFF7A828D;
    private static final int C_STARS = 0xFF3A3F47;
    private static final int C_COPY = 0xFF6B7280;
    private static final int C_SUB = 0xFF4B515A;
    private static final int C_META_LINE = 0xFFECEFF3;
    private static final int C_ITEM_LINE = 0xFFF0F2F5;
    private static final int C_NOTE_TITLE = 0xFF6B7280;
    private static final int C_NOTE_BORDER = 0xFFC9CED6;
    private static final int C_WHITE = 0xFFFFFFFF;

    private ReceiptPreview() {
    }

    /** Construye el contenido completo (todas las copias) para mostrarlo dentro de un Modal con scroll. */
    public static LinearLayout build(Context context, Db.SaleGroup saleGroup) {
        Db db = Db.get(context);
        String business = db.business();
        if (business == null || business.trim().isEmpty()) {
            business = "Mi negocio";
        }
        return build(context, db, saleGroup, business.trim(), db.receiptLayout());
    }

    private static LinearLayout build(Context context, Db db, Db.SaleGroup saleGroup,
                                      String business, int layout) {
        LinearLayout page = new LinearLayout(context);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFFF7F8FA, 0xFFE9EDF2, 0xFFDFE4EA}));
        int padH = dp(context, 8.0f);
        int padV = dp(context, 10.0f);
        page.setPadding(padH, padV, padH, padV);
        if (saleGroup == null) {
            return page;
        }

        // El Modal reserva 20dp a cada lado; el ticket respeta el ancho original de 88mm
        // cuando la pantalla es suficientemente ancha y se adapta en teléfonos estrechos.
        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        int modalWidth = Math.max(1, screenWidth - dp(context, 40.0f));
        int available = Math.max(1, modalWidth - padH * 2);
        int ticketWidth = Math.min(mm(context, 88.0f), available);

        String[] labels;
        if (layout == 1) {
            labels = new String[]{"Copia cliente", "Copia negocio"};
        } else if (layout == 2) {
            labels = new String[]{"", ""};
        } else {
            labels = new String[]{""};
        }

        for (int i = 0; i < labels.length; i++) {
            if (i > 0) {
                android.view.View gap = new android.view.View(context);
                page.addView(gap, new LinearLayout.LayoutParams(-1, mm(context, 6.0f)));
            }
            LinearLayout wrapper = new LinearLayout(context);
            wrapper.setOrientation(LinearLayout.HORIZONTAL);
            wrapper.setGravity(Gravity.CENTER_HORIZONTAL);
            wrapper.setClipChildren(false);
            wrapper.addView(buildTicket(context, db, saleGroup, business, labels[i], ticketWidth),
                    new LinearLayout.LayoutParams(ticketWidth, -2));
            page.addView(wrapper, new LinearLayout.LayoutParams(-1, -2));
        }
        return page;
    }

    private static LinearLayout buildTicket(Context context, Db db, Db.SaleGroup sg,
                                            String business, String copyLabel, int ticketWidth) {
        int hPad = mm(context, 7.0f);
        int contentWidth = Math.max(1, ticketWidth - hPad * 2);
        int scallopInset = mm(context, 2.55f);
        int scallopSpacing = Math.max(1, mm(context, 3.6f));
        int scallopRadius = Math.max(1, mm(context, 1.75f));

        LinearLayout ticket = new LinearLayout(context);
        ticket.setOrientation(LinearLayout.VERTICAL);
        ticket.setPadding(hPad, scallopInset + mm(context, 10.0f), hPad, scallopInset + mm(context, 9.0f));
        ticket.setBackground(new ScallopedTicketDrawable(scallopInset, scallopInset, scallopSpacing, scallopRadius));
        ticket.setElevation(dp(context, 3.0f));

        // Nombre del negocio
        TextView shop = text(context, upper(business), pt(20.0f), C_TEXT, true);
        shop.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        shop.setGravity(Gravity.CENTER_HORIZONTAL);
        shop.setLetterSpacing(0.055f);
        shop.setLineSpacing(0, 1.08f);
        ticket.addView(shop, matchWrap());

        // Bloque de contacto
        LinearLayout contact = new LinearLayout(context);
        contact.setOrientation(LinearLayout.VERTICAL);
        contact.setGravity(Gravity.CENTER_HORIZONTAL);
        addContactLine(context, contact, "Dirección", db.address());
        addContactLine(context, contact, "Tel.", db.phone());
        addContactLine(context, contact, "Correo", db.email());
        addContactLine(context, contact, "WhatsApp", db.whatsapp());
        if (contact.getChildCount() > 0) {
            LinearLayout.LayoutParams clp = matchWrap();
            clp.topMargin = mm(context, 2.5f);
            ticket.addView(contact, clp);
        }

        addStars(context, ticket, contentWidth);

        // Título del documento
        TextView doc = text(context, "RECIBO DE VENTA", pt(12.0f), C_TEXT, true);
        doc.setGravity(Gravity.CENTER_HORIZONTAL);
        doc.setLetterSpacing(0.156f);
        ticket.addView(doc, matchWrap());
        if (copyLabel != null && !copyLabel.trim().isEmpty()) {
            TextView copy = text(context, upper(copyLabel.trim()), pt(7.5f), C_COPY, true);
            copy.setGravity(Gravity.CENTER_HORIZONTAL);
            copy.setLetterSpacing(0.12f);
            LinearLayout.LayoutParams clp = matchWrap();
            clp.topMargin = mm(context, 1.0f);
            ticket.addView(copy, clp);
        }

        addStars(context, ticket, contentWidth);

        // Meta en dos columnas: Folio/Fecha y Hora/Artículos
        LinearLayout meta = new LinearLayout(context);
        meta.setOrientation(LinearLayout.VERTICAL);
        LinearLayout metaRow1 = new LinearLayout(context);
        metaRow1.setOrientation(LinearLayout.HORIZONTAL);
        addMetaCell(context, metaRow1, "Folio", "#" + sg.groupId, true);
        addMetaCell(context, metaRow1, "Fecha", receiptDate(sg), false);
        meta.addView(metaRow1, matchWrap());
        LinearLayout metaRow2 = new LinearLayout(context);
        metaRow2.setOrientation(LinearLayout.HORIZONTAL);
        addMetaCell(context, metaRow2, "Hora", receiptTime(sg), true);
        addMetaCell(context, metaRow2, "Artículos",
                sg.lines.size() + " · " + Ui.qty(sg.units()) + " uds.", false);
        LinearLayout.LayoutParams mr2lp = matchWrap();
        mr2lp.topMargin = mm(context, 1.0f);
        meta.addView(metaRow2, mr2lp);
        LinearLayout.LayoutParams metaLp = matchWrap();
        metaLp.bottomMargin = mm(context, 2.5f);
        ticket.addView(meta, metaLp);

        // Cabecera de artículos
        LinearLayout head = new LinearLayout(context);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.BOTTOM);
        head.setPadding(0, 0, 0, mm(context, 1.5f));
        head.setBackground(new BottomLineDrawable(C_TEXT, Math.max(1, dp(context, 0.8f))));
        addItemCells(context, head, "Cant", "Producto", "P. Unit", "Total", true);
        ticket.addView(head, matchWrap());

        // Filas de artículos
        LinearLayout items = new LinearLayout(context);
        items.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < sg.lines.size(); i++) {
            Db.Sale sale = sg.lines.get(i);
            LinearLayout item = new LinearLayout(context);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.TOP);
            item.setPadding(0, mm(context, 1.6f), 0, mm(context, 1.6f));
            if (i < sg.lines.size() - 1) {
                item.setBackground(new BottomLineDrawable(C_ITEM_LINE, Math.max(1, dp(context, 0.8f))));
            }
            addItemCells(context, item,
                    Ui.qty(sale.qty),
                    sale.productName == null ? "" : sale.productName,
                    Ui.money(context, sale.unitPrice),
                    Ui.money(context, sale.subtotal()),
                    false);
            items.addView(item, matchWrap());
        }
        ticket.addView(items, matchWrap());

        addStars(context, ticket, contentWidth);

        // Desglose: solo aparece si hay ajustes, igual que en el HTML original.
        if (sg.hasAdjustments()) {
            addSummaryRow(context, ticket, "Subtotal", Ui.money(context, sg.subtotal), false);
            if (sg.discount > 0.005d) {
                addSummaryRow(context, ticket, "Descuento", "- " + Ui.money(context, sg.discount), false);
            }
            if (sg.taxRate > 0.005d || sg.tax > 0.005d) {
                addSummaryRow(context, ticket, "Impuesto (" + Ui.qty(sg.taxRate) + "%)",
                        "+ " + Ui.money(context, sg.tax), false);
            }
            if (sg.tip > 0.005d) {
                addSummaryRow(context, ticket, "Propina", "+ " + Ui.money(context, sg.tip), false);
            }
            if (Math.abs(sg.rounding) > 0.005d) {
                addSummaryRow(context, ticket, "Redondeo",
                        (sg.rounding >= 0.0d ? "+ " : "- ") + Ui.money(context, Math.abs(sg.rounding)), false);
            }
        }

        // Total
        LinearLayout totalRow = new LinearLayout(context);
        totalRow.setOrientation(LinearLayout.HORIZONTAL);
        totalRow.setGravity(Gravity.BOTTOM);
        totalRow.setPadding(0, mm(context, 1.0f), 0, mm(context, 2.0f));
        TextView totalLabel = text(context, "Total", pt(15.0f), C_TEXT, true);
        totalLabel.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        totalRow.addView(totalLabel, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView totalValue = text(context, Ui.money(context, sg.total), pt(16.0f), C_TEXT, true);
        totalValue.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        totalValue.setGravity(Gravity.END);
        totalValue.setSingleLine(true);
        totalRow.addView(totalValue, new LinearLayout.LayoutParams(-2, -2));
        ticket.addView(totalRow, matchWrap());

        // Vendedor
        TextView seller = text(context, "", pt(9.0f), C_SUB, false);
        SpannableStringBuilder sellerText = new SpannableStringBuilder("Venta Realizada Por: ");
        int sellerStart = sellerText.length();
        sellerText.append(sg.sellerName());
        sellerText.setSpan(new StyleSpan(Typeface.BOLD), sellerStart, sellerText.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sellerText.setSpan(new ForegroundColorSpan(C_TEXT), sellerStart, sellerText.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        seller.setText(sellerText);
        seller.setLineSpacing(0, 1.15f);
        LinearLayout.LayoutParams sellerLp = matchWrap();
        sellerLp.bottomMargin = mm(context, 1.5f);
        ticket.addView(seller, sellerLp);

        // Forma de pago
        addSummaryRow(context, ticket, "Forma de pago", Db.paymentLabel(sg.payment), false);
        if (sg.paymentReference != null && !sg.paymentReference.trim().isEmpty()) {
            addSummaryRow(context, ticket, "Referencia de Pago", sg.paymentReference.trim(), false);
        }

        // Caja de venta a crédito
        if (sg.debtId > 0) {
            Db.Debt debt = db.debt(sg.debtId);
            if (debt != null) {
                addDebtBox(context, ticket, debt);
            }
        }

        // Código de barras y QR de WhatsApp
        addCodes(context, ticket, sg, business, contentWidth);

        // Agradecimiento y nota al pie
        TextView thanks = text(context, "¡Gracias por su compra!", pt(12.0f), C_TEXT, true);
        thanks.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        thanks.setGravity(Gravity.CENTER_HORIZONTAL);
        thanks.setLetterSpacing(0.094f);
        LinearLayout.LayoutParams thanksLp = matchWrap();
        thanksLp.topMargin = mm(context, 4.5f);
        ticket.addView(thanks, thanksLp);

        TextView footer = text(context, "Conserve este recibo para cualquier aclaración o cambio.",
                pt(8.0f), C_LABEL, false);
        footer.setGravity(Gravity.CENTER_HORIZONTAL);
        footer.setLineSpacing(0, 1.5f);
        LinearLayout.LayoutParams footerLp = matchWrap();
        footerLp.topMargin = mm(context, 1.5f);
        ticket.addView(footer, footerLp);

        return ticket;
    }

    private static void addContactLine(Context context, LinearLayout parent, String label, String value) {
        if (value == null || value.trim().isEmpty()) {
            return;
        }
        SpannableStringBuilder ssb = new SpannableStringBuilder();
        int start = ssb.length();
        ssb.append(label).append(":");
        ssb.setSpan(new StyleSpan(Typeface.BOLD), start, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ssb.setSpan(new ForegroundColorSpan(C_LABEL), start, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ssb.append(" ").append(value.trim());
        TextView line = text(context, ssb, pt(8.5f), C_CONTACT, false);
        line.setGravity(Gravity.CENTER_HORIZONTAL);
        line.setLineSpacing(0, 1.55f);
        parent.addView(line, matchWrap());
    }

    private static void addStars(Context context, LinearLayout parent, int contentWidth) {
        TextView stars = text(context, "* * * * * * * * * * * * * * * * * *", pt(10.0f), C_STARS, true);
        stars.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        stars.setGravity(Gravity.CENTER_HORIZONTAL);
        stars.setSingleLine(true);
        float measured = stars.getPaint().measureText(stars.getText().toString());
        if (measured > contentWidth && measured > 0) {
            stars.setTextScaleX((contentWidth / measured) * 0.98f);
        }
        LinearLayout.LayoutParams lp = matchWrap();
        lp.topMargin = mm(context, 3.2f);
        lp.bottomMargin = mm(context, 3.2f);
        parent.addView(stars, lp);
    }

    private static void addMetaCell(Context context, LinearLayout row, String key, String value, boolean first) {
        int gap = mm(context, 3.0f);
        LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        if (first) {
            cellLp.rightMargin = gap;
        } else {
            cellLp.leftMargin = gap;
        }
        LinearLayout cell = new LinearLayout(context);
        cell.setOrientation(LinearLayout.HORIZONTAL);
        cell.setGravity(Gravity.BOTTOM);
        cell.setPadding(0, mm(context, 0.7f), 0, mm(context, 0.8f));
        cell.setBackground(new BottomLineDrawable(C_META_LINE, Math.max(1, dp(context, 0.8f))));

        TextView k = text(context, upper(key), pt(7.5f), C_LABEL, true);
        k.setLetterSpacing(0.05f);
        k.setSingleLine(true);
        LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(-2, -2);
        klp.rightMargin = mm(context, 1.5f);
        cell.addView(k, klp);

        TextView v = text(context, value == null ? "" : value, pt(8.5f), C_TEXT, true);
        v.setGravity(Gravity.END);
        v.setLineSpacing(0, 1.1f);
        cell.addView(v, new LinearLayout.LayoutParams(0, -2, 1.0f));
        row.addView(cell, cellLp);
    }

    private static void addItemCells(Context context, LinearLayout row, String qty, String desc,
                                     String unit, String total, boolean header) {
        float size = header ? 7.5f : 8.5f;
        TextView q = text(context, qty, pt(size), C_TEXT, header);
        q.setGravity(Gravity.CENTER_HORIZONTAL);
        q.setSingleLine(true);
        row.addView(q, new LinearLayout.LayoutParams(0, -2, 10.0f));

        TextView d = text(context, desc, pt(size), C_TEXT, header);
        d.setGravity(Gravity.START);
        d.setPadding(mm(context, 1.5f), 0, mm(context, 1.5f), 0);
        d.setLineSpacing(0, 1.35f);
        row.addView(d, new LinearLayout.LayoutParams(0, -2, 50.0f));

        TextView u = text(context, unit, pt(size), C_TEXT, header);
        u.setGravity(Gravity.END);
        u.setSingleLine(true);
        row.addView(u, new LinearLayout.LayoutParams(0, -2, 20.0f));

        TextView t = text(context, total, pt(size), C_TEXT, true);
        t.setGravity(Gravity.END);
        t.setSingleLine(true);
        row.addView(t, new LinearLayout.LayoutParams(0, -2, 20.0f));
    }

    private static void addSummaryRow(Context context, LinearLayout parent, String label,
                                      String value, boolean noteStyle) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int vPad = mm(context, noteStyle ? 0.6f : 1.0f);
        row.setPadding(0, vPad, 0, vPad);

        float size = noteStyle ? 8.5f : 9.5f;
        TextView k = text(context, label, pt(size), C_SUB, false);
        LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        klp.rightMargin = mm(context, noteStyle ? 2.0f : 4.0f);
        row.addView(k, klp);

        TextView v = text(context, value == null ? "" : value, pt(size), C_TEXT, true);
        v.setGravity(Gravity.END);
        row.addView(v, new LinearLayout.LayoutParams(-2, -2));
        parent.addView(row, matchWrap());
    }

    private static void addDebtBox(Context context, LinearLayout parent, Db.Debt debt) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.TRANSPARENT);
        bg.setCornerRadius(mm(context, 1.5f));
        bg.setStroke(Math.max(1, dp(context, 0.8f)), C_NOTE_BORDER,
                mm(context, 2.0f), mm(context, 1.5f));
        box.setBackground(bg);
        box.setPadding(mm(context, 3.0f), mm(context, 2.5f), mm(context, 3.0f), mm(context, 2.5f));

        TextView title = text(context, "VENTA A CRÉDITO", pt(7.0f), C_NOTE_TITLE, true);
        title.setLetterSpacing(0.10f);
        LinearLayout.LayoutParams titleLp = matchWrap();
        titleLp.bottomMargin = mm(context, 1.0f);
        box.addView(title, titleLp);

        String name = debt.customerName == null || debt.customerName.trim().isEmpty()
                ? "Cliente" : debt.customerName.trim();
        TextView customer = text(context, name, pt(10.5f), C_TEXT, true);
        LinearLayout.LayoutParams nameLp = matchWrap();
        nameLp.bottomMargin = mm(context, 1.5f);
        box.addView(customer, nameLp);

        addSummaryRow(context, box, "Estado", debt.isPaid() ? "Pagada" : "Pendiente", true);
        if (!debt.isPaid()) {
            addSummaryRow(context, box, "Saldo pendiente", Ui.money(context, debt.balance()), true);
        }
        if (debt.dueDate != null && !debt.dueDate.trim().isEmpty()) {
            addSummaryRow(context, box, "Vence", Ui.prettyShortDate(debt.dueDate), true);
        }

        LinearLayout.LayoutParams boxLp = matchWrap();
        boxLp.topMargin = mm(context, 2.0f);
        boxLp.bottomMargin = mm(context, 2.0f);
        parent.addView(box, boxLp);
    }

    private static void addCodes(Context context, LinearLayout parent, Db.SaleGroup sg,
                                 String business, int contentWidth) {
        LinearLayout codes = new LinearLayout(context);
        codes.setOrientation(LinearLayout.HORIZONTAL);
        codes.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);

        String whatsapp = Db.get(context).whatsapp();
        String digits = whatsapp == null ? "" : whatsapp.replaceAll("[^0-9]", "");
        boolean hasQr = !digits.isEmpty();

        int desired = mm(context, 48.0f) + (hasQr ? mm(context, 5.0f) + mm(context, 18.0f) : 0);
        float scale = desired > contentWidth ? ((float) contentWidth / (float) desired) : 1.0f;

        Bitmap barcodeBitmap = encode("UNI-" + sg.groupId, BarcodeFormat.CODE_128, 900, 240);
        if (barcodeBitmap != null) {
            int bw = Math.round(mm(context, 48.0f) * scale);
            int bh = Math.max(1, Math.round(bw * 13.0f / 48.0f));
            addCodeBox(context, codes, barcodeBitmap, bw, bh, "Folio #" + sg.groupId);
        }

        if (hasQr) {
            String waText = Uri.encode("Hola, consulta sobre el recibo #" + sg.groupId + " de " + business);
            String qrValue = "https://wa.me/" + digits + "?text=" + waText;
            Bitmap qrBitmap = encode(qrValue, BarcodeFormat.QR_CODE, 500, 500);
            if (qrBitmap != null) {
                int qrSize = Math.round(mm(context, 18.0f) * scale);
                int gap = Math.round(mm(context, 5.0f) * scale);
                addCodeBox(context, codes, qrBitmap, qrSize, qrSize, "WhatsApp", gap);
            }
        }

        if (codes.getChildCount() > 0) {
            LinearLayout.LayoutParams lp = matchWrap();
            lp.topMargin = mm(context, 4.0f);
            parent.addView(codes, lp);
        }
    }

    private static void addCodeBox(Context context, LinearLayout parent, Bitmap bitmap,
                                   int width, int height, String caption) {
        addCodeBox(context, parent, bitmap, width, height, caption, 0);
    }

    private static void addCodeBox(Context context, LinearLayout parent, Bitmap bitmap,
                                   int width, int height, String caption, int leftMargin) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);

        ImageView image = new ImageView(context);
        image.setImageBitmap(bitmap);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setBackgroundColor(C_WHITE);
        box.addView(image, new LinearLayout.LayoutParams(width, height));

        TextView cap = text(context, upper(caption), pt(6.0f), C_COPY, true);
        cap.setGravity(Gravity.CENTER_HORIZONTAL);
        cap.setLetterSpacing(0.10f);
        LinearLayout.LayoutParams capLp = new LinearLayout.LayoutParams(-2, -2);
        capLp.topMargin = mm(context, 1.2f);
        box.addView(cap, capLp);

        LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(-2, -2);
        if (parent.getChildCount() > 0) {
            boxLp.leftMargin = leftMargin > 0 ? leftMargin : mm(context, 5.0f);
        }
        parent.addView(box, boxLp);
    }

    private static Bitmap encode(String content, BarcodeFormat format, int width, int height) {
        try {
            BitMatrix matrix = new MultiFormatWriter().encode(content, format, width, height);
            int[] pixels = new int[width * height];
            for (int y = 0; y < height; y++) {
                int offset = y * width;
                for (int x = 0; x < width; x++) {
                    pixels[offset + x] = matrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF;
                }
            }
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
            return bitmap;
        } catch (Exception e) {
            return null;
        }
    }

    private static String receiptDate(Db.SaleGroup sg) {
        if (sg.createdAt > 0) {
            try {
                return new SimpleDateFormat("d MMM yyyy", new Locale("es", "ES"))
                        .format(new Date(sg.createdAt));
            } catch (Exception e) {
                // se intenta con la fecha de texto
            }
        }
        if (sg.date == null || sg.date.trim().isEmpty()) {
            return "";
        }
        try {
            Date parsed = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(sg.date.trim());
            if (parsed != null) {
                return new SimpleDateFormat("d MMM yyyy", new Locale("es", "ES")).format(parsed);
            }
        } catch (Exception ignored) {
        }
        return sg.date;
    }

    private static String receiptTime(Db.SaleGroup sg) {
        if (sg.createdAt <= 0) {
            return "-";
        }
        try {
            return new SimpleDateFormat("hh:mm a", Locale.US).format(new Date(sg.createdAt));
        } catch (Exception e) {
            return "";
        }
    }

    private static String upper(String value) {
        return value == null ? "" : value.toUpperCase(new Locale("es", "ES"));
    }

    private static TextView text(Context context, CharSequence value, float ptSize,
                                 int color, boolean bold) {
        TextView tv = new TextView(context);
        tv.setText(value == null ? "" : value);
        tv.setIncludeFontPadding(false);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, pt(ptSize));
        tv.setTextColor(color);
        tv.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        return tv;
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

    /** Convierte milímetros CSS a dp aproximados (96dpi -> 160dpi). */
    private static int mm(Context context, float value) {
        return Ui.dp(context, value * 3.7795276f);
    }

    /** Convierte puntos CSS a sp (1pt = 1.333px). */
    private static float pt(float value) {
        return value * 1.3333334f;
    }

    private static int dp(Context context, float value) {
        return Ui.dp(context, value);
    }

    /** Fondo blanco del ticket con bordes festoneados arriba y abajo. */
    private static final class ScallopedTicketDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float topInset;
        private final float bottomInset;
        private final float spacing;
        private final float radius;

        ScallopedTicketDrawable(float topInset, float bottomInset, float spacing, float radius) {
            this.topInset = topInset;
            this.bottomInset = bottomInset;
            this.spacing = spacing;
            this.radius = radius;
            this.paint.setColor(C_WHITE);
            this.paint.setStyle(Paint.Style.FILL);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float bodyTop = b.top + this.topInset;
            float bodyBottom = b.bottom - this.bottomInset;
            if (bodyBottom > bodyTop) {
                canvas.drawRect(b.left, bodyTop, b.right, bodyBottom, this.paint);
            }
            float cx = b.left + this.spacing * 0.5f;
            while (cx < b.right) {
                canvas.drawCircle(cx, bodyTop, this.radius, this.paint);
                canvas.drawCircle(cx, bodyBottom, this.radius, this.paint);
                cx += this.spacing;
            }
        }

        @Override
        public void setAlpha(int alpha) {
            this.paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            this.paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** Línea inferior tenue para filas de meta e items. */
    private static final class BottomLineDrawable extends Drawable {
        private final Paint paint = new Paint();
        private final int height;

        BottomLineDrawable(int color, int height) {
            this.paint.setColor(color);
            this.paint.setStyle(Paint.Style.FILL);
            this.height = Math.max(1, height);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            canvas.drawRect(b.left, b.bottom - this.height, b.right, b.bottom, this.paint);
        }

        @Override
        public void setAlpha(int alpha) {
            this.paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            this.paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
