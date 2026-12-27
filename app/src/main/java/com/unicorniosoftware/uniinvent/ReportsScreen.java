package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.ClipData;
import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pestaña Reportes: replica todas las opciones de la app de referencia.
 * Reporte del día, informe semanal, informe diario (PDF, Excel y texto),
 * cierres contables con historial y reapertura, y listado de precios imprimible.
 */
public class ReportsScreen extends MainActivity.BaseScreen {
    private String reportDate = Db.today();
    private String weekBase = Db.today();
    private String dailyDate = Db.today();
    private String closureTipo = "mensual";
    private String closureDate = Db.today();
    private String closureFrom = Db.today().substring(0, 8) + "01";
    private String closureTo = Db.today();
    private String closureObs = "";
    private int reportTab = 0;
    private String priceSearchQuery = "";
    private boolean pendingScan = false;

    private java.util.List<String[]> priceListRows(Db db) {
        java.util.List<String[]> rows = new java.util.ArrayList<>();
        double totalStock = 0.0d;
        double totalPrice = 0.0d;
        for (Db.Product p : db.products("", false)) {
            totalStock += p.stock;
            totalPrice += p.price;
            rows.add(new String[]{p.name, p.barcode == null ? "" : p.barcode, Ui.csvNum(p.stock), money(db, p.price)});
        }
        rows.add(new String[]{"Total general", "", Ui.csvNum(Db.round2(totalStock)), money(db, Db.round2(totalPrice))});
        return rows;
    }

    private int[][] priceListStyles(Db db) {
        List<Db.Product> products = db.products("", false);
        int[][] styles = new int[products.size() + 1][4];
        for (int i = 0; i < products.size(); i++) {
            int level = ReportsCalc.stockLevel(db, products.get(i));
            styles[i][2] = level == 1 ? XlsxWriter.STYLE_RED
                    : (level == 2 ? XlsxWriter.STYLE_GREEN : XlsxWriter.STYLE_DEFAULT);
        }
        int totalRow = products.size();
        styles[totalRow][0] = XlsxWriter.STYLE_BOLD;
        styles[totalRow][1] = XlsxWriter.STYLE_BOLD;
        styles[totalRow][2] = XlsxWriter.STYLE_BOLD;
        styles[totalRow][3] = XlsxWriter.STYLE_BOLD;
        return styles;
    }

    public void showPriceList() {
        reportTab = 2;
        refresh();
    }

    @Override
    public void onBarcodeScanned(String code) {
        if (code == null) return;
        this.priceSearchQuery = code;
        this.pendingScan = false;
        refresh();
    }
    private android.webkit.WebView pdfWebView;

    public ReportsScreen(Activity activity) {
        super(activity);
    }

    @Override
    public void refresh() {
        int restoreScroll = -1;
        if (isShown() && getChildCount() > 0 && getChildAt(0) instanceof ScrollView) {
            restoreScroll = ((ScrollView) getChildAt(0)).getScrollY();
        }
        removeAllViews();
        final MainActivity a = activity();
        final Db db = Db.get(a);
        ScrollView scrollView = new ScrollView(a);
        scrollView.setFillViewport(true);
        scrollView.setClipToPadding(false);
        LinearLayout col = Ui.column(a);
        col.setPadding(Ui.dp(a, 2.0f), Ui.dp(a, 2.0f), Ui.dp(a, 2.0f), Ui.dp(a, 28.0f));

        TextView title = Ui.title(a, "Reportes");
        Ui.iconText(title, "\uf201", "Reportes");
        col.addView(title);
        col.addView(Ui.tv(a, "Reporte del día, informes, cierres contables y listado de precios.", 12.0f, Ui.DIM, false), top(a, 2));

        // Pestañas Informes / Cierres contables
        LinearLayout tabs = Ui.row(a);
        tabs.setPadding(0, Ui.dp(a, 4.0f), 0, Ui.dp(a, 4.0f));
        TextView tInf = Ui.button(a, "Informes", reportTab == 0, 40.0f);
        Ui.iconText(tInf, "\uf201", "Informes");
        tInf.setTextSize(2, 12.0f);
        tInf.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { reportTab = 0; refresh(); } });
        tabs.addView(tInf, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView tCie = Ui.button(a, "Cierres", reportTab == 1, 40.0f);
        Ui.iconText(tCie, "\uf023", "Cierres");
        tCie.setTextSize(2, 12.0f);
        tCie.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { reportTab = 1; refresh(); } });
        tabs.addView(tCie, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView tLis = Ui.button(a, "Listado", reportTab == 2, 40.0f);
        Ui.iconText(tLis, "\uf02c", "Listado");
        tLis.setTextSize(2, 12.0f);
        tLis.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { reportTab = 2; refresh(); } });
        tabs.addView(tLis, new LinearLayout.LayoutParams(0, -2, 1.0f));
        col.addView(tabs, top(a, 8));

        if (reportTab == 0) {
            LinearLayout c1 = (LinearLayout) buildDayCard(a, db); makeCollapsible("day", c1); col.addView(c1, top(a, 12));
            LinearLayout c2 = (LinearLayout) buildWeekCard(a, db); makeCollapsible("week", c2); col.addView(c2, top(a, 12));
            LinearLayout c3 = (LinearLayout) buildDailyCard(a, db); makeCollapsible("daily", c3); col.addView(c3, top(a, 12));
            LinearLayout c4 = (LinearLayout) buildSalesReportCard(a, db); makeCollapsible("sales_report", c4); col.addView(c4, top(a, 12));
            LinearLayout c5 = (LinearLayout) buildMarginCard(a, db); makeCollapsible("margin", c5); col.addView(c5, top(a, 12));
        } else if (reportTab == 1) {
            LinearLayout c6 = (LinearLayout) buildClosureCard(a, db); makeCollapsible("closure", c6); col.addView(c6, top(a, 12));
        } else {
            LinearLayout c7 = (LinearLayout) buildPriceCard(a, db); makeCollapsible("price", c7); col.addView(c7, top(a, 12));
        }

        scrollView.addView(col);
        addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        final int target = restoreScroll;
        if (target > 0) {
            scrollView.post(new Runnable() {
                @Override
                public void run() {
                    scrollView.scrollTo(0, target);
                }
            });
        }
    }

    /** Tarjetas expandidas por el usuario; solo la primera apertura quedan todas colapsadas. */
    private final java.util.Set<String> expandedCards = new java.util.HashSet<>();

    private void makeCollapsible(final String cardKey, final LinearLayout card) {
        if (card == null || card.getChildCount() == 0) return;
        final MainActivity a = (MainActivity) card.getContext();
        final View titleView = card.getChildAt(0);
        card.removeView(titleView);
        final LinearLayout body = new LinearLayout(a);
        body.setOrientation(LinearLayout.VERTICAL);
        while (card.getChildCount() > 0) {
            View v = card.getChildAt(0);
            card.removeView(v);
            body.addView(v);
        }
        LinearLayout header = Ui.row(a);
        header.setGravity(android.view.Gravity.CENTER_VERTICAL);
        header.setClickable(true);
        header.setFocusable(true);
        header.addView(titleView, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final TextView chevron = Ui.faIcon(a, "\uf078", Ui.DIM, 14.0f);
        chevron.setPadding(Ui.dp(a, 8.0f), 0, 0, 0);
        header.addView(chevron);
        final boolean[] expanded = {expandedCards.contains(cardKey)};
        body.setVisibility(expanded[0] ? View.VISIBLE : View.GONE);
        chevron.setRotation(expanded[0] ? 180f : 0f);
        header.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                expanded[0] = !expanded[0];
                if (expanded[0]) {
                    expandedCards.add(cardKey);
                } else {
                    expandedCards.remove(cardKey);
                }
                body.setVisibility(expanded[0] ? View.VISIBLE : View.GONE);
                chevron.animate().rotation(expanded[0] ? 180f : 0f).setDuration(180).start();
            }
        });
        card.addView(header);
        card.addView(body);
    }

    // ==================== REPORTE DEL DÍA ====================

    private View buildDayCard(final MainActivity a, final Db db) {
        LinearLayout card = Ui.card(a);
        card.addView(sectionTitle(a, "\uf201", "Reporte del día"));
        card.addView(Ui.tv(a, "Fecha", 11.0f, Ui.DIM, false), top(a, 10));
        card.addView(dateButton(a, reportDate, new Ui.DatePickListener() {
            @Override
            public void onDatePicked(String picked) {
                ReportsScreen.this.reportDate = picked;
                ReportsScreen.this.refresh();
            }
        }), top(a, 5));

        final ReportsCalc.DayData d = ReportsCalc.dayData(db, reportDate);
        int netColor = d.net < 0.0d ? Ui.RED : Ui.TEXT;
        addKpiPair(card, a,
                kpi(a, "Ventas", money(db, d.sales), Ui.TEXT, ""),
                kpi(a, "# Ventas", String.valueOf(d.salesCount), Ui.TEXT, ""));
        addKpiPair(card, a,
                kpi(a, "Costo vendido", money(db, d.cost), Ui.TEXT, ""),
                kpi(a, "Ganancia bruta", money(db, d.gross), Ui.TEXT, ""));
        addKpiPair(card, a,
                kpi(a, "Gastos", money(db, d.expenses), Ui.TEXT, ""),
                kpi(a, "Ganancia neta", money(db, d.net), netColor, ""));
        addKpiPair(card, a,
                kpi(a, "Efectivo", money(db, d.cash), Ui.TEXT, ""),
                kpi(a, "Transferencias", money(db, d.transfers), Ui.TEXT, d.transfersDetail));

        card.addView(sectionTitle(a, "\uf466", "Productos vendidos"), top(a, 16));
        if (d.products.isEmpty()) {
            card.addView(Ui.tv(a, "Sin ventas este día.", 12.0f, Ui.DIM, false), top(a, 6));
        } else {
            for (Db.ProductStat p : d.products) {
                LinearLayout row = Ui.column(a);
                row.setPadding(0, Ui.dp(a, 5.0f), 0, Ui.dp(a, 5.0f));
                row.addView(Ui.tv(a, p.name, 12.5f, Ui.TEXT, true));
                String line = "Cant. " + Ui.qty(p.qty) + " · Total " + money(db, p.total)
                        + " · Costo " + money(db, p.cost) + " · Ganancia " + money(db, p.profit);
                row.addView(Ui.tv(a, line, 10.5f, Ui.DIM, false), top(a, 1));
                card.addView(row);
            }
        }
        return card;
    }

    // ==================== INFORME SEMANAL ====================

    private View buildWeekCard(final MainActivity a, final Db db) {
        LinearLayout card = Ui.card(a);
        card.addView(sectionTitle(a, "\uf073", "Informe semanal"));
        final ReportsCalc.WeekData w = ReportsCalc.weekData(db, weekBase, true);

        LinearLayout nav = Ui.row(a);
        TextView prev = Ui.faIcon(a, "\uf053", Ui.TEXT, 14.0f);
        prev.setGravity(17);
        prev.setBackground(Ui.ripple(a, Ui.CARD2, 10.0f, 587202559));
        prev.setClickable(true);
        prev.setContentDescription("semana_anterior");
        prev.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ReportsScreen.this.weekBase = Db.shiftDate(ReportsScreen.this.weekBase, -7);
                ReportsScreen.this.refresh();
            }
        });
        nav.addView(prev, new LinearLayout.LayoutParams(Ui.dp(a, 38.0f), Ui.dp(a, 38.0f)));
        String lbl = w.monday.substring(8) + "/" + w.monday.substring(5, 7) + " al "
                + w.sunday.substring(8) + "/" + w.sunday.substring(5, 7);
        TextView center = Ui.tv(a, lbl, 13.0f, Ui.TEXT, true);
        center.setGravity(17);
        nav.addView(center, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView next = Ui.faIcon(a, "\uf054", Ui.TEXT, 14.0f);
        next.setGravity(17);
        next.setBackground(Ui.ripple(a, Ui.CARD2, 10.0f, 587202559));
        next.setClickable(true);
        next.setContentDescription("semana_siguiente");
        next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ReportsScreen.this.weekBase = Db.shiftDate(ReportsScreen.this.weekBase, 7);
                ReportsScreen.this.refresh();
            }
        });
        nav.addView(next, new LinearLayout.LayoutParams(Ui.dp(a, 38.0f), Ui.dp(a, 38.0f)));
        TextView todayBtn = Ui.tv(a, "Hoy", 12.0f, Ui.ACCENT, true);
        todayBtn.setGravity(17);
        todayBtn.setPadding(Ui.dp(a, 10.0f), 0, Ui.dp(a, 6.0f), 0);
        todayBtn.setBackground(Ui.ripple(a, Ui.accentTint(0x1F), 10.0f, 587202559));
        todayBtn.setClickable(true);
        todayBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ReportsScreen.this.weekBase = Db.today();
                ReportsScreen.this.refresh();
            }
        });
        LinearLayout.LayoutParams todayLp = new LinearLayout.LayoutParams(-2, Ui.dp(a, 38.0f));
        todayLp.leftMargin = Ui.dp(a, 4.0f);
        nav.addView(todayBtn, todayLp);
        card.addView(nav, top(a, 10));

        if (w.salesCount == 0) {
            card.addView(Ui.tv(a, "Sin ventas esta semana.", 12.0f, Ui.DIM, false), top(a, 8));
            TextView sendBtn = Ui.button(a, "Enviar informe", false, 44.0f);
            Ui.iconText(sendBtn, "\uf1d8", "Enviar informe");
            sendBtn.setTextSize(2, 13.0f);
            sendBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    shareText(a, ReportsCalc.weekReportText(Db.get(a), ReportsScreen.this.weekBase), "Compartir informe semanal");
                }
            });
            card.addView(sendBtn, top(a, 10));
            return card;
        }

        addKpiPair(card, a,
                kpi(a, "Ventas", money(db, w.sales), Ui.TEXT, ""),
                kpi(a, "# Ventas", String.valueOf(w.salesCount), Ui.TEXT, ""));
        addKpiPair(card, a,
                kpi(a, "Ganancia bruta", money(db, w.gross), Ui.TEXT, ""),
                null);

        card.addView(Ui.tv(a, "Lo más vendido", 13.0f, Ui.TEXT, true), top(a, 12));
        for (int i = 0; i < w.top.size(); i++) {
            Db.ProductStat p = w.top.get(i);
            LinearLayout row = Ui.row(a);
            row.setPadding(0, Ui.dp(a, 3.0f), 0, Ui.dp(a, 3.0f));
            row.addView(Ui.tv(a, (i + 1) + ". " + p.name, 12.0f, Ui.TEXT, false), new LinearLayout.LayoutParams(0, -2, 1.0f));
            row.addView(Ui.tv(a, Ui.qty(p.qty) + " · " + money(db, p.total), 12.0f, Ui.TEXT, true));
            card.addView(row);
        }

        card.addView(Ui.tv(a, "Ventas por día", 13.0f, Ui.TEXT, true), top(a, 12));
        double maxDay = 0.0d;
        for (double v : w.byDay) if (v > maxDay) maxDay = v;
        for (int i = 0; i < 7; i++) {
            card.addView(barRow(a, ReportsCalc.DIAS[i], w.byDay[i], maxDay, 34), top(a, 3));
        }

        card.addView(Ui.tv(a, "Ventas por horario", 13.0f, Ui.TEXT, true), top(a, 12));
        double maxBlock = 0.0d;
        for (double v : w.byBlock) if (v > maxBlock) maxBlock = v;
        String[] blocks = {"Madrugada 0–6h", "Mañana 6–12h", "Tarde 12–18h", "Noche 18–24h"};
        for (int i = 0; i < 4; i++) {
            card.addView(barRow(a, blocks[i], w.byBlock[i], maxBlock, 88), top(a, 3));
        }

        if (!w.suggestions.isEmpty()) {
            card.addView(Ui.tv(a, "Sugerencias", 13.0f, Ui.TEXT, true), top(a, 12));
            for (String s : w.suggestions) {
                card.addView(Ui.tv(a, "• " + s, 11.5f, Ui.TEXT, false), top(a, 4));
            }
        }
        LinearLayout weekBtnRow = Ui.row(a);
        TextView pdfBtn = Ui.button(a, "PDF", false, 44.0f);
        Ui.iconText(pdfBtn, "\uf1c1", "PDF");
        pdfBtn.setTextSize(2, 13.0f);
        pdfBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sharePdf(a, "informe-semanal-" + ReportsScreen.this.weekBase, ReportsCalc.weekReportHtml(Db.get(a), ReportsScreen.this.weekBase), "Enviar informe semanal");
            }
        });
        TextView csvBtn = Ui.button(a, "Excel", false, 44.0f);
        Ui.iconText(csvBtn, "\uf1c3", "Excel");
        csvBtn.setTextSize(2, 13.0f);
        csvBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareCsv(a, "informe-semanal-" + ReportsScreen.this.weekBase, ReportsCalc.weekReportCsv(Db.get(a), ReportsScreen.this.weekBase), "Enviar informe semanal");
            }
        });
        TextView textBtn = Ui.button(a, "Enviar", false, 44.0f);
        Ui.iconText(textBtn, "\uf1d8", "Enviar");
        textBtn.setTextSize(2, 13.0f);
        textBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareText(a, ReportsCalc.weekReportText(Db.get(a), ReportsScreen.this.weekBase), "Compartir informe semanal");
            }
        });
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        wlp.rightMargin = Ui.dp(a, 4.0f);
        LinearLayout.LayoutParams wlp2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        wlp2.leftMargin = Ui.dp(a, 4.0f);
        weekBtnRow.addView(pdfBtn, wlp);
        weekBtnRow.addView(csvBtn, wlp);
        weekBtnRow.addView(textBtn, wlp2);
        card.addView(weekBtnRow, top(a, 12));
        return card;
    }

    private TextView weekSendButton(final MainActivity a) {
        final Db db = Db.get(a);
        TextView btn = Ui.button(a, "Enviar informe", false, 44.0f);
        Ui.iconText(btn, "\uf1d8", "Enviar informe");
        btn.setTextSize(2, 13.0f);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareText(a, ReportsCalc.weekReportText(db, ReportsScreen.this.weekBase), "Compartir informe semanal");
            }
        });
        return btn;
    }

    // ==================== INFORME DIARIO ====================

    private View buildDailyCard(final MainActivity a, final Db db) {
        LinearLayout card = Ui.card(a);
        card.addView(sectionTitle(a, "\uf15c", "Informe diario"));
        card.addView(Ui.tv(a, "El día completo: ventas por vendedor y forma de pago, gastos, caja y cuadre, inventario bajo/agotado y balance. Se genera en el teléfono y se envía como archivo o texto.", 11.0f, Ui.DIM, false), top(a, 6));
        card.addView(Ui.tv(a, "Fecha", 11.0f, Ui.DIM, false), top(a, 10));
        card.addView(dateButton(a, dailyDate, new Ui.DatePickListener() {
            @Override
            public void onDatePicked(String picked) {
                ReportsScreen.this.dailyDate = picked;
                ReportsScreen.this.refresh();
            }
        }), top(a, 5));

        final ReportsCalc.DayData d = ReportsCalc.dayData(db, dailyDate);
        addKpiPair(card, a,
                kpi(a, "Ventas", money(db, d.sales), Ui.TEXT, ""),
                kpi(a, "Gastos", money(db, d.expenses), Ui.TEXT, ""));
        addKpiPair(card, a,
                kpi(a, "Ganancia estimada", money(db, d.net), d.net < 0.0d ? Ui.RED : Ui.TEXT, ""),
                null);

        List<Db.CashExpense> expenses = db.expensesForDate(dailyDate);
        List<Db.Product> low = db.products("", true);
        int zero = 0;
        for (Db.Product p : low) {
            if (p.stock <= 0.0d) zero++;
        }
        String summary = d.salesCount + " ventas · " + expenses.size() + " gastos · "
                + zero + " agotados · " + (low.size() - zero) + " bajos";
        card.addView(Ui.tv(a, summary, 11.0f, Ui.DIM, false), top(a, 8));

        LinearLayout fileRow = Ui.row(a);
        TextView pdfBtn = Ui.button(a, "PDF", false, 44.0f);
        Ui.iconText(pdfBtn, "\uf1c1", "PDF");
        pdfBtn.setTextSize(2, 13.0f);
        pdfBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sharePdf(a, "informe-diario-" + ReportsScreen.this.dailyDate,
                        ReportsCalc.dailyReportHtml(Db.get(a), ReportsScreen.this.dailyDate),
                        "Enviar informe diario");
            }
        });
        TextView csvBtn = Ui.button(a, "Excel", false, 44.0f);
        Ui.iconText(csvBtn, "\uf1c3", "Excel");
        csvBtn.setTextSize(2, 13.0f);
        csvBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareCsv(a, "informe-diario-" + ReportsScreen.this.dailyDate,
                        ReportsCalc.dailyReportCsv(Db.get(a), ReportsScreen.this.dailyDate),
                        "Enviar informe diario");
            }
        });
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        lp1.rightMargin = Ui.dp(a, 4.0f);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        lp2.leftMargin = Ui.dp(a, 4.0f);
        fileRow.addView(pdfBtn, lp1);
        fileRow.addView(csvBtn, lp2);
        card.addView(fileRow, top(a, 10));

        TextView textBtn = Ui.button(a, "Enviar como texto", false, 44.0f);
        Ui.iconText(textBtn, "\uf1d8", "Enviar como texto");
        textBtn.setTextSize(2, 13.0f);
        textBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareText(a, ReportsCalc.dailyFullText(Db.get(a), ReportsScreen.this.dailyDate), "Compartir informe diario");
            }
        });
        card.addView(textBtn, top(a, 8));
        return card;
    }

    // ==================== REPORTE DE VENTAS (desde Ajustes) ====================

    private View buildSalesReportCard(final MainActivity a, final Db db) {
        LinearLayout card = Ui.card(a);
        card.addView(sectionTitle(a, "\uf201", "Reporte de ventas"));
        card.addView(Ui.tv(a, "Ventas por día, mes o año con gráfico de barras, como en Ajustes.", 11.0f, Ui.DIM, false), top(a, 6));
        TextView btn = Ui.button(a, "Abrir reporte de ventas", false, 44.0f);
        Ui.iconText(btn, "\uf201", "Abrir reporte de ventas");
        btn.setTextSize(2, 13.0f);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                a.getSettingsScreen().showSalesReport(1);
            }
        });
        card.addView(btn, top(a, 10));
        return card;
    }

    // ==================== MARGEN POR CATEGORÍA ====================

    private static class MarginRow {
        String category;
        int count;
        double avg;
    }

    private List<MarginRow> marginRows(Db db) {
        java.util.Map<String, double[]> map = new java.util.HashMap<>();
        for (Db.Product p : db.products("", false)) {
            String cat = (p.category == null || p.category.isEmpty()) ? "General" : p.category;
            if (!map.containsKey(cat)) {
                map.put(cat, new double[]{0.0, 0.0});
            }
            double[] v = map.get(cat);
            v[0] += 1.0;
            if (p.price > 0.0) {
                v[1] += (p.price - p.cost) / p.price * 100.0;
            }
        }
        List<MarginRow> rows = new ArrayList<>();
        for (java.util.Map.Entry<String, double[]> e : map.entrySet()) {
            MarginRow r = new MarginRow();
            r.category = e.getKey();
            r.count = (int) e.getValue()[0];
            r.avg = e.getValue()[0] > 0 ? e.getValue()[1] / e.getValue()[0] : 0.0;
            rows.add(r);
        }
        java.util.Collections.sort(rows, new java.util.Comparator<MarginRow>() {
            @Override
            public int compare(MarginRow a, MarginRow b) {
                return Double.compare(b.avg, a.avg);
            }
        });
        return rows;
    }

    private View buildMarginCard(final MainActivity a, final Db db) {
        LinearLayout card = Ui.card(a);
        card.addView(sectionTitle(a, "\uf571", "Margen por categoría"));
        List<MarginRow> rows = marginRows(db);
        if (rows.isEmpty()) {
            card.addView(Ui.tv(a, "Sin productos.", 12.0f, Ui.DIM, false), top(a, 6));
        } else {
            double max = 0.0d;
            for (MarginRow r : rows) if (r.avg > max) max = r.avg;
            if (max <= 0.0d) max = 1.0d;
            for (MarginRow r : rows) {
                LinearLayout row = Ui.row(a);
                row.setPadding(0, Ui.dp(a, 3.0f), 0, Ui.dp(a, 3.0f));
                TextView lbl = Ui.tv(a, r.category + " (" + r.count + ")", 11.0f, Ui.DIM, false);
                lbl.setSingleLine(true);
                row.addView(lbl, new LinearLayout.LayoutParams(Ui.dp(a, 110.0f), -2));
                LinearLayout track = new LinearLayout(a);
                track.setOrientation(LinearLayout.HORIZONTAL);
                track.setBackground(Ui.bg(a, Ui.CARD2, 4.0f));
                int barHeight = Ui.dp(a, 8.0f);
                double ratio = r.avg / max;
                if (ratio < 0.0d) ratio = 0.0d;
                if (ratio > 1.0d) ratio = 1.0d;
                if (ratio > 0.0d) {
                    View bar = new View(a);
                    bar.setBackground(Ui.bg(a, Ui.ACCENT, 4.0f));
                    track.addView(bar, new LinearLayout.LayoutParams(0, barHeight, (float) ratio));
                }
                if (ratio < 1.0d) {
                    View rest = new View(a);
                    track.addView(rest, new LinearLayout.LayoutParams(0, barHeight, (float) (1.0d - ratio)));
                }
                LinearLayout.LayoutParams trackLp = new LinearLayout.LayoutParams(0, barHeight, 1.0f);
                trackLp.leftMargin = Ui.dp(a, 6.0f);
                trackLp.rightMargin = Ui.dp(a, 6.0f);
                row.addView(track, trackLp);
                row.addView(Ui.tv(a, String.format(java.util.Locale.getDefault(), "%.1f", r.avg) + "%", 11.0f, Ui.TEXT, true));
                card.addView(row, top(a, 3));
            }
        }

        LinearLayout btnRow = Ui.row(a);
        TextView pdfBtn = Ui.button(a, "PDF", false, 44.0f);
        Ui.iconText(pdfBtn, "\uf1c1", "PDF");
        pdfBtn.setTextSize(2, 13.0f);
        pdfBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sharePdf(a, "margen-categoria", ReportsCalc.marginReportHtml(Db.get(a)), "Margen por categoría");
            }
        });
        TextView csvBtn = Ui.button(a, "Excel", false, 44.0f);
        Ui.iconText(csvBtn, "\uf1c3", "Excel");
        csvBtn.setTextSize(2, 13.0f);
        csvBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareCsv(a, "margen-categoria", ReportsCalc.marginReportCsv(Db.get(a)), "Margen por categoría");
            }
        });
        TextView textBtn = Ui.button(a, "Enviar", false, 44.0f);
        Ui.iconText(textBtn, "\uf1d8", "Enviar");
        textBtn.setTextSize(2, 13.0f);
        textBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareText(a, ReportsCalc.marginReportText(Db.get(a)), "Margen por categoría");
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        lp.rightMargin = Ui.dp(a, 4.0f);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        lp2.leftMargin = Ui.dp(a, 4.0f);
        btnRow.addView(pdfBtn, lp);
        btnRow.addView(csvBtn, lp);
        btnRow.addView(textBtn, lp2);
        card.addView(btnRow, top(a, 10));
        return card;
    }

    // ==================== CIERRES CONTABLES ====================

    private View buildClosureCard(final MainActivity a, final Db db) {
        LinearLayout card = Ui.card(a);
        card.addView(sectionTitle(a, "\uf571", "Cierres contables"));
        card.addView(Ui.tv(a, "Cierre formal diario, semanal (lun–dom), mensual, trimestral, anual o personalizado: ventas, costo, gastos, ganancia neta, comparación con el período anterior, gráficos y alertas. Al cerrar, los totales quedan congelados en el historial; reabrir pide confirmación y motivo.", 11.0f, Ui.DIM, false), top(a, 6));

        card.addView(Ui.tv(a, "Tipo de cierre", 11.0f, Ui.DIM, false), top(a, 12));
        card.addView(selectorButton(a, ReportsCalc.tipoLabel(closureTipo), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.builder(a).setTitle("Tipo de cierre").setItems(ReportsCalc.TIPO_LABELS, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        ReportsScreen.this.closureTipo = ReportsCalc.TIPOS[which];
                        ReportsScreen.this.refresh();
                    }
                }).setNegativeButton("Cerrar", (DialogInterface.OnClickListener) null).show();
            }
        }), top(a, 5));

        if ("personalizado".equals(closureTipo)) {
            card.addView(Ui.tv(a, "Desde", 11.0f, Ui.DIM, false), top(a, 10));
            card.addView(dateButton(a, closureFrom, new Ui.DatePickListener() {
                @Override
                public void onDatePicked(String picked) {
                    ReportsScreen.this.closureFrom = picked;
                    ReportsScreen.this.refresh();
                }
            }), top(a, 5));
            card.addView(Ui.tv(a, "Hasta", 11.0f, Ui.DIM, false), top(a, 10));
            card.addView(dateButton(a, closureTo, new Ui.DatePickListener() {
                @Override
                public void onDatePicked(String picked) {
                    ReportsScreen.this.closureTo = picked;
                    ReportsScreen.this.refresh();
                }
            }), top(a, 5));
            card.addView(Ui.tv(a, "Rango libre: por ejemplo del 1 de enero al 30 de abril para cerrar 4 meses.", 10.5f, Ui.DIM, false), top(a, 5));
        } else {
            card.addView(Ui.tv(a, "Fecha dentro del período", 11.0f, Ui.DIM, false), top(a, 10));
            card.addView(dateButton(a, closureDate, new Ui.DatePickListener() {
                @Override
                public void onDatePicked(String picked) {
                    ReportsScreen.this.closureDate = picked;
                    ReportsScreen.this.refresh();
                }
            }), top(a, 5));
        }

        final ReportsCalc.Range range = ReportsCalc.rangeFor(closureTipo, closureDate, closureFrom, closureTo);
        final Db.ReportClosure existing = db.reportClosureByKey(range.tipo, range.clave);
        final boolean frozen = existing != null && existing.isClosed();
        final ReportsCalc.ClosureData data = frozen ? ReportsCalc.closureFromJson(existing.totales) : ReportsCalc.closureData(db, range);

        String estadoText;
        if (existing == null) {
            estadoText = "Sin cerrar (vista previa)";
        } else if (frozen) {
            estadoText = "Cerrado el " + formatMillis(existing.fechaCierre)
                    + (existing.responsable == null || existing.responsable.trim().isEmpty() ? "" : " por " + existing.responsable.trim());
        } else {
            estadoText = "Reabierto (totales de la vista previa, sin congelar)";
        }
        card.addView(Ui.tv(a, range.etiqueta + " · " + estadoText, 12.5f, Ui.TEXT, true), top(a, 12));

        addKpiPair(card, a,
                kpi(a, "Ventas", money(db, data.sales), Ui.TEXT, ""),
                kpi(a, "Costo de ventas", money(db, data.cost), Ui.TEXT, ""));
        addKpiPair(card, a,
                kpi(a, "Ganancia bruta", money(db, data.gross), Ui.TEXT, ""),
                kpi(a, "Gastos", money(db, data.expenses), Ui.TEXT, ""));
        addKpiPair(card, a,
                kpi(a, "Ganancia neta estimada", money(db, data.net), data.net < 0.0d ? Ui.RED : Ui.TEXT, ""),
                null);
        if (data.prevLabel != null && !data.prevLabel.isEmpty()) {
            card.addView(Ui.tv(a, "Frente a " + data.prevLabel + ": ventas " + pctText(data.salesPct)
                    + " · neta " + pctText(data.netPct), 11.5f, Ui.DIM, false), top(a, 8));
        }

        if (!data.series.isEmpty()) {
            card.addView(Ui.tv(a, "Ventas vs gastos por subperíodo", 13.0f, Ui.TEXT, true), top(a, 12));
            List<String> labels = new ArrayList<>();
            List<Double> netValues = new ArrayList<>();
            for (ReportsCalc.SeriesPoint p : data.series) {
                labels.add(p.label);
                netValues.add(Double.valueOf(Math.max(0.0d, p.net)));
                LinearLayout row = Ui.column(a);
                row.setPadding(0, Ui.dp(a, 3.0f), 0, Ui.dp(a, 3.0f));
                row.addView(Ui.tv(a, p.label, 11.5f, Ui.TEXT, true));
                row.addView(Ui.tv(a, "Ventas " + money(db, p.sales) + " · Gastos " + money(db, p.expenses)
                        + " · Neta " + money(db, p.net), 10.5f, p.net < 0.0d ? Ui.RED : Ui.DIM, false), top(a, 1));
                card.addView(row);
            }
            if (labels.size() > 1) {
                card.addView(Ui.tv(a, "Ganancia neta por subperíodo", 13.0f, Ui.TEXT, true), top(a, 12));
                BarChartView chart = new BarChartView(a);
                chart.setData(labels, netValues);
                LinearLayout.LayoutParams chartLp = new LinearLayout.LayoutParams(-1, Ui.dp(a, 160.0f));
                chartLp.topMargin = Ui.dp(a, 6.0f);
                card.addView(chart, chartLp);
            }
        }

        if (!data.alerts.isEmpty()) {
            card.addView(Ui.tv(a, "Alertas", 13.0f, Ui.TEXT, true), top(a, 12));
            for (ReportsCalc.AlertItem al : data.alerts) {
                card.addView(Ui.tv(a, "• " + al.text, 11.5f, "rojo".equals(al.level) ? Ui.RED : Ui.AMBER, false), top(a, 4));
            }
        }

        card.addView(Ui.tv(a, "Observaciones del cierre", 11.0f, Ui.DIM, false), top(a, 12));
        final EditText obsInput = Ui.textArea(a, "Ej: semana de feria, faltó mercancía dos días...", closureObs);
        obsInput.setMinLines(2);
        obsInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                ReportsScreen.this.closureObs = s == null ? "" : s.toString();
            }
        });
        card.addView(obsInput, top(a, 5));

        TextView closeBtn = Ui.button(a, "Cerrar período", true, 48.0f);
        Ui.iconText(closeBtn, "\uf023", "Cerrar período");
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmClosure(a, db, range, frozen);
            }
        });
        card.addView(closeBtn, top(a, 10));

        LinearLayout exportRow = Ui.row(a);
        TextView pdfBtn = Ui.button(a, "PDF", false, 44.0f);
        Ui.iconText(pdfBtn, "\uf1c1", "PDF");
        pdfBtn.setTextSize(2, 13.0f);
        pdfBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                exportCurrentClosure(a, db, range, existing, "pdf");
            }
        });
        TextView csvBtn = Ui.button(a, "Excel", false, 44.0f);
        Ui.iconText(csvBtn, "\uf1c3", "Excel");
        csvBtn.setTextSize(2, 13.0f);
        csvBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                exportCurrentClosure(a, db, range, existing, "csv");
            }
        });
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        lp1.rightMargin = Ui.dp(a, 4.0f);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        lp2.leftMargin = Ui.dp(a, 4.0f);
        exportRow.addView(pdfBtn, lp1);
        exportRow.addView(csvBtn, lp2);
        card.addView(exportRow, top(a, 8));

        card.addView(Ui.tv(a, "Historial de cierres", 14.0f, Ui.TEXT, true), top(a, 18));
        List<Db.ReportClosure> closures = db.reportClosures();
        if (closures.isEmpty()) {
            card.addView(Ui.tv(a, "Aún no hay cierres registrados.", 12.0f, Ui.DIM, false), top(a, 6));
        } else {
            for (final Db.ReportClosure rec : closures) {
                LinearLayout row = Ui.row(a);
                row.setPadding(0, Ui.dp(a, 8.0f), 0, Ui.dp(a, 8.0f));
                LinearLayout info = Ui.column(a);
                info.addView(Ui.tv(a, rec.etiqueta, 12.5f, Ui.TEXT, true));
                String estadoRec = rec.isClosed() ? "cerrado" : "reabierto";
                String sub = ReportsCalc.tipoLabel(rec.tipo) + " · " + estadoRec
                        + (rec.fechaCierre > 0 ? " el " + formatMillis(rec.fechaCierre) : "")
                        + (rec.responsable == null || rec.responsable.trim().isEmpty() ? "" : " por " + rec.responsable.trim());
                info.addView(Ui.tv(a, sub, 10.0f, Ui.DIM, false), top(a, 2));
                ReportsCalc.ClosureData rd = ReportsCalc.closureFromJson(rec.totales);
                info.addView(Ui.tv(a, "Ventas " + money(db, rd.sales) + " · Neta estimada " + money(db, rd.net), 10.5f, Ui.TEXT, false), top(a, 2));
                if (rec.observaciones != null && !rec.observaciones.trim().isEmpty()) {
                    info.addView(Ui.tv(a, "Nota: " + rec.observaciones.trim(), 10.0f, Ui.DIM, false), top(a, 2));
                }
                row.addView(info, new LinearLayout.LayoutParams(0, -2, 1.0f));
                LinearLayout btns = Ui.row(a);
                btns.addView(miniIconButton(a, "\uf1c1", "exportar_cierre_pdf", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        exportClosureRecord(a, db, rec, "pdf");
                    }
                }));
                btns.addView(miniIconButton(a, "\uf1c3", "exportar_cierre_excel", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        exportClosureRecord(a, db, rec, "csv");
                    }
                }));
                if (rec.isClosed()) {
                    btns.addView(miniIconButton(a, "\uf09c", "reabrir_cierre", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            showReopenDialog(db, rec);
                        }
                    }));
                }
                row.addView(btns);
                card.addView(row, top(a, 2));
            }
        }
        return card;
    }

    private void confirmClosure(final MainActivity a, final Db db, final ReportsCalc.Range range, boolean frozen) {
        if (frozen) {
            Ui.toast(a, "Ese período ya está cerrado. Para corregirlo, reábrelo primero desde el historial.");
            return;
        }
        final ReportsCalc.ClosureData d = ReportsCalc.closureData(db, range);
        final String obs = closureObs == null ? "" : closureObs.trim();
        StringBuilder msg = new StringBuilder();
        msg.append("Cerrar el período ").append(range.etiqueta).append(".\n");
        msg.append("Ventas: ").append(money(db, d.sales)).append("\n");
        msg.append("Ganancia neta estimada: ").append(money(db, d.net)).append("\n");
        msg.append("Los totales quedan congelados en el historial.");
        if (!obs.isEmpty()) {
            msg.append("\nObservaciones: ").append(obs);
        }
        if (range.hasta.compareTo(Db.today()) > 0) {
            msg.append("\nEl período aún no termina.");
        }
        if (!d.alerts.isEmpty()) {
            msg.append("\nHay ").append(d.alerts.size()).append(" alerta(s) en este cierre.");
        }
        msg.append("\n¿Confirmar el cierre?");
        Ui.builder(a).setTitle("Cerrar período").setMessage(msg.toString())
                .setPositiveButton("Confirmar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        org.json.JSONObject json = ReportsCalc.closureToJson(d);
                        long id = db.saveReportClosure(range.tipo, range.clave, range.etiqueta, range.desde, range.hasta,
                                json.toString(), userName(a), obs);
                        if (id <= 0) {
                            Ui.toast(a, "No se pudo guardar el cierre");
                            return;
                        }
                        ReportsScreen.this.closureObs = "";
                        Ui.toast(a, "Período cerrado y registrado en el historial.");
                        ReportsScreen.this.refresh();
                    }
                })
                .setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null)
                .show();
    }

    private void showReopenDialog(final Db db, final Db.ReportClosure rec) {
        final MainActivity a = activity();
        LinearLayout col = Ui.column(a);
        col.setPadding(Ui.dp(a, 18.0f), Ui.dp(a, 4.0f), Ui.dp(a, 18.0f), 0);
        col.addView(Ui.tv(a, rec.etiqueta, 13.5f, Ui.TEXT, true));
        col.addView(Ui.tv(a, "La reapertura queda registrada en el historial con fecha, responsable y motivo. Los totales congelados se conservan hasta que vuelvas a cerrar.", 11.0f, Ui.DIM, false), top(a, 4));
        col.addView(Ui.tv(a, "Motivo de la reapertura", 11.0f, Ui.DIM, false), top(a, 10));
        final EditText motivo = Ui.textArea(a, "Ej: faltó registrar una venta", "");
        motivo.setMinLines(2);
        col.addView(motivo, top(a, 5));
        final Modal dialog = Ui.builder(a).setTitle("Reabrir cierre").setView(col)
                .setPositiveButton("Confirmo reabrir", (DialogInterface.OnClickListener) null)
                .setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null)
                .create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface d) {
                dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String m = motivo.getText().toString().trim();
                        if (m.isEmpty()) {
                            Ui.toast(a, "Escribe el motivo de la reapertura");
                            return;
                        }
                        boolean ok = db.reopenReportClosure(rec.id, m, userName(a));
                        dialog.dismiss();
                        if (!ok) {
                            Ui.toast(a, "Ese cierre no está cerrado.");
                            return;
                        }
                        Ui.toast(a, "Cierre reabierto. Quedó constancia en el historial.");
                        ReportsScreen.this.refresh();
                    }
                });
            }
        });
        dialog.show();
        Ui.decorateDialog(dialog);
    }

    private void exportCurrentClosure(final MainActivity a, final Db db, final ReportsCalc.Range range,
                                      final Db.ReportClosure existing, final String kind) {
        ReportsCalc.ClosureData d;
        String etiqueta;
        String tipo;
        String estado;
        String responsable;
        String fecha;
        String obs;
        if (existing != null && existing.isClosed()) {
            d = ReportsCalc.closureFromJson(existing.totales);
            etiqueta = existing.etiqueta;
            tipo = existing.tipo;
            estado = "cerrado";
            responsable = existing.responsable;
            fecha = formatMillis(existing.fechaCierre);
            obs = existing.observaciones;
        } else {
            d = ReportsCalc.closureData(db, range);
            etiqueta = range.etiqueta;
            tipo = range.tipo;
            estado = existing == null ? "vista previa" : "reabierto";
            responsable = userName(a);
            fecha = "";
            obs = closureObs;
        }
        if ("pdf".equals(kind)) {
            String html = ReportsCalc.closureHtml(db, etiqueta, tipo, estado, responsable, fecha, obs, d);
            sharePdf(a, "cierre-" + safeName(range.clave), html, "Compartir cierre contable");
        } else {
            String csv = ReportsCalc.closureCsv(db, etiqueta, tipo, estado, responsable, fecha, obs, d);
            shareCsv(a, "cierre-" + safeName(range.clave), csv, "Compartir cierre contable");
        }
    }

    private void exportClosureRecord(final MainActivity a, final Db db, final Db.ReportClosure rec, final String kind) {
        ReportsCalc.ClosureData d = ReportsCalc.closureFromJson(rec.totales);
        String estado = rec.isClosed() ? "cerrado" : "reabierto";
        String fecha = rec.fechaCierre > 0 ? formatMillis(rec.fechaCierre) : "";
        if ("pdf".equals(kind)) {
            String html = ReportsCalc.closureHtml(db, rec.etiqueta, rec.tipo, estado, rec.responsable, fecha, rec.observaciones, d);
            sharePdf(a, "cierre-" + safeName(rec.clave), html, "Compartir cierre contable");
        } else {
            String csv = ReportsCalc.closureCsv(db, rec.etiqueta, rec.tipo, estado, rec.responsable, fecha, rec.observaciones, d);
            shareCsv(a, "cierre-" + safeName(rec.clave), csv, "Compartir cierre contable");
        }
    }

    // ==================== LISTADO DE PRECIOS ====================

    private View buildPriceCard(final MainActivity a, final Db db) {
        LinearLayout card = Ui.card(a);
        card.addView(sectionTitle(a, "\uf02c", "Listado de precios"));
        // Fila de busqueda con icono, X y escanear
        LinearLayout searchRow = Ui.row(a);
        final EditText searchBox = Ui.input(a, "Buscar por nombre o código", "");
        searchBox.setText(this.priceSearchQuery);
        Drawable searchIcon = a.getResources().getDrawable(R.drawable.ic_search);
        searchIcon.setColorFilter(Ui.DIM, PorterDuff.Mode.SRC_IN);
        searchBox.setCompoundDrawablesWithIntrinsicBounds(searchIcon, (Drawable) null, (Drawable) null, (Drawable) null);
        searchBox.setCompoundDrawablePadding(Ui.dp(a, 10.0f));
        searchRow.addView(searchBox, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final TextView clearBtn = Ui.faIcon(a, "\uf00d", Ui.DIM, 14.0f);
        clearBtn.setPadding(Ui.dp(a, 10.0f), Ui.dp(a, 8.0f), Ui.dp(a, 10.0f), Ui.dp(a, 8.0f));
        clearBtn.setBackground(Ui.ripple(a, Ui.CARD2, 10.0f, 587202559));
        clearBtn.setClickable(true);
        clearBtn.setFocusable(true);
        clearBtn.setVisibility(this.priceSearchQuery.length() > 0 ? View.VISIBLE : View.GONE);
        clearBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                searchBox.setText("");
            }
        });
        searchRow.addView(clearBtn, new LinearLayout.LayoutParams(Ui.dp(a, 38.0f), Ui.dp(a, 38.0f)));
        TextView scanBtn = Ui.faIcon(a, "\uf02a", Ui.DIM, 14.0f);
        scanBtn.setPadding(Ui.dp(a, 10.0f), Ui.dp(a, 8.0f), Ui.dp(a, 10.0f), Ui.dp(a, 8.0f));
        scanBtn.setBackground(Ui.ripple(a, Ui.CARD2, 10.0f, 587202559));
        scanBtn.setClickable(true);
        scanBtn.setFocusable(true);
        scanBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ReportsScreen.this.pendingScan = true;
                a.requestCamera(new Runnable() {
                    @Override
                    public void run() {
                        new com.google.zxing.integration.android.IntentIntegrator(a).initiateScan();
                    }
                });
            }
        });
        searchRow.addView(scanBtn, new LinearLayout.LayoutParams(Ui.dp(a, 38.0f), Ui.dp(a, 38.0f)));
        card.addView(searchRow, top(a, 6));
        final LinearLayout listContainer = Ui.column(a);
        card.addView(listContainer, top(a, 4));
        renderPriceListRows(a, db, listContainer, this.priceSearchQuery);
        searchBox.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a2) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override public void afterTextChanged(Editable e) {
                ReportsScreen.this.priceSearchQuery = e.toString();
                clearBtn.setVisibility(e.length() > 0 ? View.VISIBLE : View.GONE);
                renderPriceListRows(a, db, listContainer, e.toString());
            }
        });
        LinearLayout btnRow = Ui.row(a);
        TextView printBtn = Ui.button(a, "Imprimir", false, 44.0f);
        Ui.iconText(printBtn, "\uf02f", "Imprimir");
        printBtn.setTextSize(2, 12.0f);
        printBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                printHtml(a, ReportsCalc.priceListHtml(Db.get(a), a), "Listado de precios");
            }
        });
        TextView pdfBtn = Ui.button(a, "PDF", false, 44.0f);
        Ui.iconText(pdfBtn, "\uf1c1", "PDF");
        pdfBtn.setTextSize(2, 12.0f);
        pdfBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sharePdf(a, "listado-precios", ReportsCalc.priceListHtml(Db.get(a), a), "Listado de precios");
            }
        });
        TextView xlsxBtn = Ui.button(a, "Excel", false, 44.0f);
        Ui.iconText(xlsxBtn, "\uf1c3", "Excel");
        xlsxBtn.setTextSize(2, 12.0f);
        xlsxBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareXlsx(a, "listado-precios", "Listado de precios", new String[]{"Producto", "Código", "Existencia", "Precio"}, priceListRows(Db.get(a)), priceListStyles(Db.get(a)), "Listado de precios");
            }
        });
        TextView waBtn = Ui.button(a, "WhatsApp", false, 44.0f);
        Ui.iconText(waBtn, "\uf1d8", "WhatsApp");
        waBtn.setTextSize(2, 12.0f);
        waBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareText(a, ReportsCalc.priceListText(Db.get(a)), "Listado de precios");
            }
        });
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        bp.rightMargin = Ui.dp(a, 4.0f);
        LinearLayout.LayoutParams bp2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        btnRow.addView(printBtn, bp);
        btnRow.addView(pdfBtn, bp);
        btnRow.addView(xlsxBtn, bp);
        btnRow.addView(waBtn, bp2);
        card.addView(btnRow, top(a, 10));
        return card;
    }

    private void renderPriceListRows(MainActivity a, Db db, LinearLayout container, String query) {
        container.removeAllViews();
        List<Db.Product> products = db.products("", false);
        String q = query == null ? "" : query.trim().toLowerCase();
        if (!q.isEmpty()) {
            List<Db.Product> filtered = new ArrayList<>();
            for (Db.Product p : products) {
                String name = p.name == null ? "" : p.name.toLowerCase();
                String code = p.barcode == null ? "" : p.barcode.toLowerCase();
                if (name.contains(q) || code.contains(q)) filtered.add(p);
            }
            products = filtered;
        }
        if (products.isEmpty()) {
            container.addView(Ui.tv(a, "No hay productos.", 12.0f, Ui.DIM, false), top(a, 6));
            return;
        }
        LinearLayout head = Ui.row(a);
        head.setPadding(0, Ui.dp(a, 4.0f), 0, Ui.dp(a, 4.0f));
        head.addView(Ui.tv(a, "Producto", 10.0f, Ui.DIM, true), priceColParams(a, 1.4f, 0.0f));
        head.addView(Ui.tv(a, "Código", 10.0f, Ui.DIM, true), priceColParams(a, 1.1f, 4.0f));
        head.addView(Ui.tv(a, "Existencia", 10.0f, Ui.DIM, true), priceColParams(a, 0.9f, 4.0f));
        TextView priceHead = Ui.tv(a, "Precio", 10.0f, Ui.DIM, true);
        priceHead.setGravity(android.view.Gravity.END);
        head.addView(priceHead, priceColParams(a, 0.8f, 4.0f));
        container.addView(head);
        double totalStock = 0.0d;
        double totalPrice = 0.0d;
        for (Db.Product p : products) {
            LinearLayout row = Ui.row(a);
            row.setPadding(0, Ui.dp(a, 4.0f), 0, Ui.dp(a, 4.0f));
            row.addView(Ui.tv(a, p.name == null ? "" : p.name, 11.5f, Ui.TEXT, false),
                    priceColParams(a, 1.4f, 0.0f));
            row.addView(Ui.tv(a, p.barcode == null ? "" : p.barcode.trim(), 11.0f, Ui.DIM, false),
                    priceColParams(a, 1.1f, 4.0f));
            int level = ReportsCalc.stockLevel(db, p);
            int stockColor = level == 1 ? Ui.RED : (level == 2 ? Ui.GREEN : Ui.TEXT);
            TextView stockView = Ui.tv(a, Ui.qty(p.stock), 11.5f, stockColor, level != 0);
            stockView.setGravity(android.view.Gravity.END);
            row.addView(stockView, priceColParams(a, 0.9f, 4.0f));
            TextView priceView = Ui.tv(a, money(db, p.price), 11.5f, Ui.TEXT, true);
            priceView.setGravity(android.view.Gravity.END);
            row.addView(priceView, priceColParams(a, 0.8f, 4.0f));
            container.addView(row);
            totalStock += p.stock;
            totalPrice += p.price;
        }
        LinearLayout totalRow = Ui.row(a);
        totalRow.setPadding(0, Ui.dp(a, 4.0f), 0, Ui.dp(a, 4.0f));
        totalRow.addView(Ui.tv(a, "Total", 11.5f, Ui.TEXT, true), priceColParams(a, 1.4f, 0.0f));
        totalRow.addView(Ui.tv(a, "", 11.0f, Ui.DIM, false), priceColParams(a, 1.1f, 4.0f));
        TextView totalStockView = Ui.tv(a, Ui.qty(Db.round2(totalStock)), 11.5f, Ui.TEXT, true);
        totalStockView.setGravity(android.view.Gravity.END);
        totalRow.addView(totalStockView, priceColParams(a, 0.9f, 4.0f));
        TextView totalPriceView = Ui.tv(a, money(db, Db.round2(totalPrice)), 11.5f, Ui.TEXT, true);
        totalPriceView.setGravity(android.view.Gravity.END);
        totalRow.addView(totalPriceView, priceColParams(a, 0.8f, 4.0f));
        container.addView(totalRow);
    }

    private LinearLayout.LayoutParams priceColParams(MainActivity a, float weight, float leftMarginDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, weight);
        lp.leftMargin = Ui.dp(a, leftMarginDp);
        return lp;
    }

    // ==================== COMPONENTES ====================

    private TextView sectionTitle(MainActivity a, String glyph, String text) {
        TextView tv = Ui.tv(a, text, 15.0f, Ui.TEXT, true);
        Ui.iconText(tv, glyph, text);
        return tv;
    }

    private LinearLayout kpi(MainActivity a, String label, String value, int valueColor, String detail) {
        LinearLayout box = Ui.column(a);
        box.setBackground(Ui.bg(a, Ui.CARD2, 12.0f));
        box.setPadding(Ui.dp(a, 11.0f), Ui.dp(a, 9.0f), Ui.dp(a, 11.0f), Ui.dp(a, 9.0f));
        box.addView(Ui.tv(a, label, 10.5f, Ui.DIM, false));
        box.addView(Ui.tv(a, value, 16.0f, valueColor, true), top(a, 2));
        if (detail != null && !detail.isEmpty()) {
            box.addView(Ui.tv(a, detail, 9.0f, Ui.DIM, false), top(a, 2));
        }
        return box;
    }

    private void addKpiPair(LinearLayout parent, MainActivity a, LinearLayout left, LinearLayout right) {
        LinearLayout row = Ui.row(a);
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        lp1.rightMargin = Ui.dp(a, 4.0f);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        lp2.leftMargin = Ui.dp(a, 4.0f);
        row.addView(left, lp1);
        if (right != null) {
            row.addView(right, lp2);
        } else {
            row.addView(new View(a), lp2);
        }
        parent.addView(row, top(a, 6));
    }

    private View dateButton(final MainActivity a, final String value, final Ui.DatePickListener listener) {
        LinearLayout row = Ui.row(a);
        row.setBackground(Ui.rippleOutline(a, Ui.CARD2, Ui.HAIR, 12.0f, 587202559));
        row.setPadding(Ui.dp(a, 12.0f), Ui.dp(a, 9.0f), Ui.dp(a, 12.0f), Ui.dp(a, 9.0f));
        row.setClickable(true);
        row.setFocusable(true);
        row.addView(Ui.faIcon(a, "\uf073", Ui.ACCENT, 15.0f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        lp.leftMargin = Ui.dp(a, 10.0f);
        row.addView(Ui.tv(a, value, 13.0f, Ui.TEXT, true), lp);
        row.addView(Ui.faIcon(a, "\uf078", Ui.DIM, 12.0f));
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.pickDate(a, value, listener);
            }
        });
        return row;
    }

    private View selectorButton(final MainActivity a, final String value, View.OnClickListener listener) {
        LinearLayout row = Ui.row(a);
        row.setBackground(Ui.rippleOutline(a, Ui.CARD2, Ui.HAIR, 12.0f, 587202559));
        row.setPadding(Ui.dp(a, 12.0f), Ui.dp(a, 9.0f), Ui.dp(a, 12.0f), Ui.dp(a, 9.0f));
        row.setClickable(true);
        row.setFocusable(true);
        row.addView(Ui.tv(a, value, 13.0f, Ui.TEXT, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        row.addView(Ui.faIcon(a, "\uf078", Ui.DIM, 12.0f));
        row.setOnClickListener(listener);
        return row;
    }

    private View barRow(MainActivity a, String label, double value, double max, int labelWidthDp) {
        LinearLayout row = Ui.row(a);
        TextView lbl = Ui.tv(a, label, 11.0f, Ui.DIM, false);
        lbl.setSingleLine(true);
        row.addView(lbl, new LinearLayout.LayoutParams(Ui.dp(a, labelWidthDp), -2));
        LinearLayout track = new LinearLayout(a);
        track.setOrientation(LinearLayout.HORIZONTAL);
        track.setBackground(Ui.bg(a, Ui.CARD2, 4.0f));
        int barHeight = Ui.dp(a, 8.0f);
        double ratio = max > 0.0d ? value / max : 0.0d;
        if (ratio < 0.0d) ratio = 0.0d;
        if (ratio > 1.0d) ratio = 1.0d;
        if (ratio > 0.0d) {
            View bar = new View(a);
            bar.setBackground(Ui.bg(a, Ui.ACCENT, 4.0f));
            track.addView(bar, new LinearLayout.LayoutParams(0, barHeight, (float) ratio));
        }
        if (ratio < 1.0d) {
            View rest = new View(a);
            track.addView(rest, new LinearLayout.LayoutParams(0, barHeight, (float) (1.0d - ratio)));
        }
        LinearLayout.LayoutParams trackLp = new LinearLayout.LayoutParams(0, barHeight, 1.0f);
        trackLp.leftMargin = Ui.dp(a, 6.0f);
        trackLp.rightMargin = Ui.dp(a, 6.0f);
        row.addView(track, trackLp);
        row.addView(Ui.tv(a, money(Db.get(a), value), 11.0f, Ui.TEXT, true));
        return row;
    }

    private TextView miniIconButton(MainActivity a, String glyph, String description, View.OnClickListener listener) {
        TextView b = Ui.faIcon(a, glyph, Ui.TEXT, 13.0f);
        b.setGravity(17);
        b.setContentDescription(description);
        b.setBackground(Ui.ripple(a, Ui.CARD2, 9.0f, 587202559));
        b.setClickable(true);
        b.setFocusable(true);
        b.setOnClickListener(listener);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Ui.dp(a, 38.0f), Ui.dp(a, 38.0f));
        lp.leftMargin = Ui.dp(a, 6.0f);
        b.setLayoutParams(lp);
        return b;
    }

    // ==================== COMPARTIR E IMPRIMIR ====================

    private String userName(MainActivity a) {
        UserStore.User u = UserStore.currentUser(a);
        return u != null && u.name != null ? u.name : "";
    }

    private String money(Db db, double value) {
        return ReportsCalc.money(db, value);
    }

    private String pctText(Double pct) {
        if (pct == null) return "—";
        return (pct.doubleValue() > 0 ? "+" : "") + Ui.qty(pct.doubleValue()) + "%";
    }

    private String formatMillis(long ms) {
        if (ms <= 0) return "";
        return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(new Date(ms));
    }

    private String safeName(String s) {
        return (s == null ? "cierre" : s).replaceAll("[^A-Za-z0-9._-]", "-");
    }

    public void shareText(Activity a, String text, String title) {
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_SUBJECT, title);
            intent.putExtra(Intent.EXTRA_TEXT, text);
            a.startActivity(Intent.createChooser(intent, title));
        } catch (Exception e) {
            Ui.toast(a, "No se pudo compartir: " + e.getMessage());
        }
    }

    private File getReportFile(Activity a, String baseName, String ext) {
        File dir = new File(a.getCacheDir(), "receipts");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return new File(dir, safeName(baseName) + "." + ext);
    }

    private void shareFile(Activity a, File file, String mime, String title) {
        try {
            Uri uri = androidx.core.content.FileProvider.getUriForFile(a, a.getPackageName() + ".fileprovider", file);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType(mime);
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.putExtra(Intent.EXTRA_SUBJECT, title);
            intent.setClipData(ClipData.newRawUri(title, uri));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            a.startActivity(Intent.createChooser(intent, title));
        } catch (Exception e) {
            Ui.toast(a, "No se pudo compartir: " + e.getMessage());
        }
    }

    public void shareCsv(final Activity a, String baseName, String csv, final String title) {
        try {
            File file = getReportFile(a, baseName, "csv");
            FileOutputStream out = new FileOutputStream(file);
            try {
                out.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
                out.write((csv == null ? "" : csv).getBytes(StandardCharsets.UTF_8));
                out.flush();
            } finally {
                out.close();
            }
            shareFile(a, file, "text/csv", title);
        } catch (Exception e) {
            Ui.toast(a, "No se pudo generar el archivo: " + e.getMessage());
        }
    }

    private void shareXlsx(final Activity a, String baseName, String sheetName, String[] headers, java.util.List<String[]> rows, final String title) {
        shareXlsx(a, baseName, sheetName, headers, rows, null, title);
    }

    private void shareXlsx(final Activity a, String baseName, String sheetName, String[] headers, java.util.List<String[]> rows, int[][] cellStyles, final String title) {
        try {
            File file = getReportFile(a, baseName, "xlsx");
            FileOutputStream out = new FileOutputStream(file);
            try {
                XlsxWriter.write(out, sheetName, headers, rows, cellStyles);
                out.flush();
            } finally {
                out.close();
            }
            shareFile(a, file, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", title);
        } catch (Exception e) {
            Ui.toast(a, "No se pudo generar el archivo: " + e.getMessage());
        }
    }

    private interface PdfResult {
        void onFinished(File file, String error);
    }

    public void sharePdf(final Activity a, final String baseName, final String html, final String title) {
        final File outFile = getReportFile(a, baseName, "pdf");
        generatePdf(a, html, outFile, new PdfResult() {
            @Override
            public void onFinished(final File file, final String error) {
                a.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (error != null || file == null) {
                            Ui.toast(a, "No se pudo generar PDF: " + (error == null ? "desconocido" : error));
                            return;
                        }
                        shareFile(a, file, "application/pdf", title);
                    }
                });
            }
        });
    }

    private void generatePdf(final Activity a, final String html, final File outFile, final PdfResult callback) {
        try {
            File parent = outFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            if (this.pdfWebView != null) {
                try {
                    ((ViewGroup) a.findViewById(android.R.id.content)).removeView(this.pdfWebView);
                } catch (Exception ignored) {
                }
                this.pdfWebView = null;
            }
            final android.webkit.WebView webView = new android.webkit.WebView(a);
            this.pdfWebView = webView;
            webView.setVisibility(View.INVISIBLE);
            final ViewGroup root = (ViewGroup) a.findViewById(android.R.id.content);
            root.addView(webView, new ViewGroup.LayoutParams(1, 1));
            webView.setWebViewClient(new android.webkit.WebViewClient() {
                @Override
                public void onPageFinished(final android.webkit.WebView view, String url) {
                    view.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                final android.print.PrintDocumentAdapter adapter = view.createPrintDocumentAdapter("Reporte");
                                android.print.PrintAttributes attrs = new android.print.PrintAttributes.Builder()
                                        .setMediaSize(android.print.PrintAttributes.MediaSize.NA_LETTER)
                                        .setResolution(new android.print.PrintAttributes.Resolution("pdf", "pdf", 300, 300))
                                        .setMinMargins(android.print.PrintAttributes.Margins.NO_MARGINS)
                                        .build();
                                final android.os.CancellationSignal cancel = new android.os.CancellationSignal();
                                adapter.onLayout(null, attrs, cancel, new android.print.PdfLayoutCallback() {
                                    @Override
                                    public void onLayoutFinished(android.print.PrintDocumentInfo info, boolean changed) {
                                        android.os.ParcelFileDescriptor pfd = null;
                                        try {
                                            pfd = android.os.ParcelFileDescriptor.open(outFile,
                                                    android.os.ParcelFileDescriptor.MODE_CREATE
                                                            | android.os.ParcelFileDescriptor.MODE_READ_WRITE
                                                            | android.os.ParcelFileDescriptor.MODE_TRUNCATE);
                                            final android.os.ParcelFileDescriptor finalPfd = pfd;
                                            adapter.onWrite(new android.print.PageRange[]{android.print.PageRange.ALL_PAGES},
                                                    finalPfd, cancel, new android.print.PdfWriteCallback() {
                                                        @Override
                                                        public void onWriteFinished(android.print.PageRange[] pages) {
                                                            try { finalPfd.close(); } catch (Exception ignored) {}
                                                            cleanupPdfWebView(root, view);
                                                            callback.onFinished(outFile, null);
                                                        }

                                                        @Override
                                                        public void onWriteFailed(CharSequence error) {
                                                            try { finalPfd.close(); } catch (Exception ignored) {}
                                                            cleanupPdfWebView(root, view);
                                                            callback.onFinished(null, error == null ? "Error al escribir PDF" : error.toString());
                                                        }
                                                    });
                                        } catch (Exception e) {
                                            if (pfd != null) {
                                                try { pfd.close(); } catch (Exception ignored) {}
                                            }
                                            cleanupPdfWebView(root, view);
                                            callback.onFinished(null, e.getMessage() == null ? "Error al generar PDF" : e.getMessage());
                                        }
                                    }

                                    @Override
                                    public void onLayoutFailed(CharSequence error) {
                                        cleanupPdfWebView(root, view);
                                        callback.onFinished(null, error == null ? "Error de diseño PDF" : error.toString());
                                    }
                                }, null);
                            } catch (Exception e) {
                                cleanupPdfWebView(root, view);
                                callback.onFinished(null, e.getMessage() == null ? "Error al generar PDF" : e.getMessage());
                            }
                        }
                    }, 500);
                }
            });
            webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
        } catch (Exception e) {
            callback.onFinished(null, e.getMessage() == null ? "Error al generar PDF" : e.getMessage());
        }
    }

    private void cleanupPdfWebView(ViewGroup root, android.webkit.WebView view) {
        try {
            root.removeView(view);
        } catch (Exception ignored) {
        }
        if (this.pdfWebView == view) {
            this.pdfWebView = null;
        }
    }

    private void printHtml(final Activity a, final String html, final String jobName) {
        try {
            final android.webkit.WebView webView = new android.webkit.WebView(a);
            webView.setVisibility(View.INVISIBLE);
            final ViewGroup root = (ViewGroup) a.findViewById(android.R.id.content);
            root.addView(webView, new ViewGroup.LayoutParams(1, 1));
            webView.setWebViewClient(new android.webkit.WebViewClient() {
                @Override
                public void onPageFinished(final android.webkit.WebView view, String url) {
                    view.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                final android.print.PrintManager pm = (android.print.PrintManager) a.getSystemService(Context.PRINT_SERVICE);
                                if (pm == null) {
                                    cleanupPrintWebView(root, view);
                                    Ui.toast(a, "No se pudo abrir la impresión");
                                    return;
                                }
                                android.print.PrintAttributes attrs = new android.print.PrintAttributes.Builder()
                                        .setMediaSize(android.print.PrintAttributes.MediaSize.NA_LETTER)
                                        .setMinMargins(android.print.PrintAttributes.Margins.NO_MARGINS)
                                        .build();
                                pm.print(jobName, view.createPrintDocumentAdapter(jobName), attrs);
                                root.postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        cleanupPrintWebView(root, view);
                                    }
                                }, 120000L);
                            } catch (Exception e) {
                                cleanupPrintWebView(root, view);
                                Ui.toast(a, "No se pudo imprimir: " + e.getMessage());
                            }
                        }
                    }, 500);
                }
            });
            webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
        } catch (Exception e) {
            Ui.toast(a, "No se pudo imprimir: " + e.getMessage());
        }
    }

    public void printBarcodeLabels() {
        final Activity a = activity();
        Db db = Db.get(a);
        StringBuilder sb = new StringBuilder();
        sb.append("<html><head><meta charset='UTF-8'><style>")
            .append("body{font-family:Arial,sans-serif;margin:10mm;} .grid{display:flex;flex-wrap:wrap;gap:8mm;} .card{width:45mm;text-align:center;border:1px solid #ccc;padding:4mm;border-radius:4mm;break-inside:avoid;page-break-inside:avoid;} .name{font-size:10pt;font-weight:bold;margin-bottom:2mm;} .code{font-size:9pt;color:#555;margin-top:2mm;} img{width:40mm;height:12mm;} .title{font-size:14pt;font-weight:bold;margin-bottom:8mm;}")
            .append("</style></head><body><div class='title'>Códigos de barras de productos</div><div class='grid'>");
        for (Db.Product p : db.products("", false)) {
            String bc = p.barcode == null ? "" : p.barcode.trim();
            if (bc.isEmpty()) continue;
            String data = matrixDataUri(bc, BarcodeFormat.CODE_128, 600, 180);
            sb.append("<div class='card'><div class='name'>").append(escapeHtml(p.name)).append("</div>");
            if (!data.isEmpty()) sb.append("<img src='").append(data).append("' alt='barcode'>");
            sb.append("<div class='code'>").append(escapeHtml(bc)).append("</div></div>");
        }
        sb.append("</div></body></html>");
        printHtml(a, sb.toString(), "Codigos de barras");
    }

    private String matrixDataUri(String value, BarcodeFormat format, int width, int height) {
        try {
            BitMatrix matrix = new MultiFormatWriter().encode(value, format, width, height);
            int[] pixels = new int[width * height];
            for (int y = 0; y < height; y++) {
                int offset = y * width;
                for (int x = 0; x < width; x++) {
                    pixels[offset + x] = matrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF;
                }
            }
            android.graphics.Bitmap bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out);
            bitmap.recycle();
            return "data:image/png;base64," + android.util.Base64.encodeToString(out.toByteArray(), android.util.Base64.NO_WRAP);
        } catch (Exception e) {
            return "";
        }
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    private void cleanupPrintWebView(ViewGroup root, android.webkit.WebView view) {
        try {
            root.removeView(view);
        } catch (Exception ignored) {
        }
        try {
            view.destroy();
        } catch (Exception ignored) {
        }
    }

    private LinearLayout.LayoutParams top(Activity a, int dp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = Ui.dp(a, dp);
        return lp;
    }
}
