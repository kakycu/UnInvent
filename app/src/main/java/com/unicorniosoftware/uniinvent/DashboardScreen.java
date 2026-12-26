package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class DashboardScreen extends MainActivity.BaseScreen {
    private int chartMode = 0; // 0 semana, 1 mes, 2 año
    private String specificDate = null;
    private int pendingScrollY = -1;
    public DashboardScreen(Activity activity) {
        super(activity);
    }

    private void switchChartMode(int mode) {
        if (getChildCount() > 0 && getChildAt(0) instanceof ScrollView) {
            this.pendingScrollY = ((ScrollView) getChildAt(0)).getScrollY();
        }
        this.chartMode = mode;
        refresh();
    }

    @Override // com.unicorniosoftware.uniinvent.MainActivity.BaseScreen
    public void refresh() {
        removeAllViews();
        MainActivity mainActivityActivity = activity();
        Db db = Db.get(mainActivityActivity);
        double[] dArr = db.totalsAll();
        double[] dArr2 = db.totalsForDate(Db.today());
        List<Db.Product> listProducts = db.products(null, true);
        ScrollView scrollView = new ScrollView(mainActivityActivity);
        scrollView.setFillViewport(true);
        scrollView.setClipToPadding(false);
        LinearLayout column = Ui.column(mainActivityActivity);
        column.setPadding(Ui.dp(mainActivityActivity, 2.0f), Ui.dp(mainActivityActivity, 2.0f), Ui.dp(mainActivityActivity, 2.0f), Ui.dp(mainActivityActivity, 28.0f));
        boolean dark = Ui.isDark(mainActivityActivity);
        LinearLayout column2 = Ui.column(mainActivityActivity);
        column2.setBackground(Ui.gradient(mainActivityActivity,
                dark ? 0xFF176738 : 0xFF1D4ED8,
                dark ? 0xFF146030 : 0xFF3B82F6, 18.0f));
        column2.setPadding(Ui.dp(mainActivityActivity, 26.0f), Ui.dp(mainActivityActivity, 22.0f), Ui.dp(mainActivityActivity, 26.0f), Ui.dp(mainActivityActivity, 22.0f));
        column2.setClickable(true);
        LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
        linearLayoutRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
        TextView textViewTv = Ui.tv(mainActivityActivity, "VENTAS DE HOY", 13.0f, 0xD9FFFFFF, true);
        textViewTv.setLetterSpacing(0.1f);
        linearLayoutRow.addView(textViewTv, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewDetail = Ui.tv(mainActivityActivity, "Ver detalle", 13.5f, 0xE6FFFFFF, true);
        Ui.iconText(textViewDetail, "\uf06e", "Ver detalle");
        linearLayoutRow.addView(textViewDetail);
        column2.addView(linearLayoutRow);
        // Fila del monto con icono delante
        LinearLayout amountRow = Ui.row(mainActivityActivity);
        amountRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
        TextView amountIcon = Ui.faIcon(mainActivityActivity, "\uf81d", 0xEBFFFFFF, 28.0f);
        amountRow.addView(amountIcon);
        TextView amountTv = Ui.tv(mainActivityActivity, Ui.money(mainActivityActivity, dArr2[1]), 40.0f, Ui.ON_DARK, true);
        LinearLayout.LayoutParams amountLp = new LinearLayout.LayoutParams(-2, -2);
        amountLp.leftMargin = Ui.dp(mainActivityActivity, 10.0f);
        amountRow.addView(amountTv, amountLp);
        column2.addView(amountRow, topMargin(mainActivityActivity, 4));
        column2.addView(Ui.tv(mainActivityActivity, Ui.qty(dArr2[0]) + (dArr2[0] == 1.0d ? " venta" : " ventas") + " - ganancia " + Ui.money(mainActivityActivity, dArr2[2]) + " - recuperado " + Ui.money(mainActivityActivity, dArr2[4]), 14.5f, 0xD9FFFFFF, false), topMargin(mainActivityActivity, 3));
        column2.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DashboardScreen.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                DashboardScreen.this.activity().goToSalesList();
            }
        });
        column.addView(column2, topMargin(mainActivityActivity, 16));
        LinearLayout linearLayoutRow2 = Ui.row(mainActivityActivity);
        TextView textViewButton = Ui.button(mainActivityActivity, "Registrar venta", true, 48.0f);
        textViewButton.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DashboardScreen.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                DashboardScreen.this.activity().goToSales();
            }
        });
        TextView textViewButton2 = Ui.button(mainActivityActivity, "Nuevo producto", false, 48.0f);
        textViewButton2.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DashboardScreen.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                DashboardScreen.this.activity().newProduct();
            }
        });
        linearLayoutRow2.addView(textViewButton, weight(mainActivityActivity, 1.0f, 0, 6));
        linearLayoutRow2.addView(textViewButton2, weight(mainActivityActivity, 1.0f, 6, 0));
        column.addView(linearLayoutRow2, topMargin(mainActivityActivity, 12));
        LinearLayout linearLayoutRow3 = Ui.row(mainActivityActivity);
        linearLayoutRow3.addView(Ui.section(mainActivityActivity, "Resumen general"), new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutRow3.addView(Ui.pill(mainActivityActivity, db.productCount() == 1 ? "1 producto" : Ui.qty(db.productCount()) + " productos", Ui.DIM));
        column.addView(linearLayoutRow3, topMargin(mainActivityActivity, 24));
        LinearLayout linearLayoutRow4 = Ui.row(mainActivityActivity);
        linearLayoutRow4.addView(metric("Ingresos totales", Ui.money(mainActivityActivity, dArr[1]), dark ? -1 : 0xFF1D4ED8, dArr[0] == 1.0d ? "1 venta registrada" : Ui.qty(dArr[0]) + " ventas registradas", 0), weight(mainActivityActivity, 1.0f, 0, 6));
        linearLayoutRow4.addView(metric("Ganancia total", Ui.money(mainActivityActivity, dArr[2]), dark ? Ui.GREEN : 0xFF15803D, "beneficio acumulado", 1), weight(mainActivityActivity, 1.0f, 6, 0));
        column.addView(linearLayoutRow4, topMargin(mainActivityActivity, 10));
        LinearLayout linearLayoutRow5 = Ui.row(mainActivityActivity);
        linearLayoutRow5.addView(metric("Inversión recuperada", Ui.money(mainActivityActivity, dArr[4]), dark ? Ui.AMBER : 0xFFB45309, "costo de lo vendido", 2), weight(mainActivityActivity, 1.0f, 0, 6));
        linearLayoutRow5.addView(metric("Inversión en stock", Ui.money(mainActivityActivity, db.stockValue()), dark ? Ui.ACCENT : 0xFF1D4ED8, "capital en productos", 3), weight(mainActivityActivity, 1.0f, 6, 0));
        column.addView(linearLayoutRow5, topMargin(mainActivityActivity, 10));
        double d = db.totalReceivable();
        int iOpenDebtCount = db.openDebtCount();
        LinearLayout linearLayoutRow6 = Ui.row(mainActivityActivity);
        int debtBg = d > 0.0d ? (dark ? 0xFF231A0B : 0xFFFFF7E6) : Ui.CARD;
        int debtBorder = d > 0.0d ? (dark ? 0x66F59E0B : 0xFFE9BE6A) : Ui.HAIR;
        int debtMain = d > 0.0d ? (dark ? Ui.AMBER : 0xFFB45309) : Ui.DIM;
        int debtIcon = d > 0.0d ? (dark ? Ui.AMBER : 0xFFD97706) : Ui.DIM;
        int debtSub = d > 0.0d ? (dark ? Ui.ON_DARK_DIM : 0xFF7A5A1E) : Ui.DIM;
        linearLayoutRow6.setBackground(Ui.rippleOutline(mainActivityActivity, debtBg, debtBorder, 16.0f, 1));
        linearLayoutRow6.setPadding(Ui.dp(mainActivityActivity, 14.0f), Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 14.0f), Ui.dp(mainActivityActivity, 12.0f));
        linearLayoutRow6.addView(Ui.faIcon(mainActivityActivity, "\uf4c0", debtIcon, 26.0f));
        LinearLayout linearLayoutColumn2 = Ui.column(mainActivityActivity);
        linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, "DEUDAS POR COBRAR", 10.0f, debtMain, true));
        linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, Ui.money(mainActivityActivity, d), 20.0f, d > 0.0d ? debtMain : -1, true), topMargin(mainActivityActivity, 3));
        linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, iOpenDebtCount == 0 ? "Sin saldos pendientes" : iOpenDebtCount + (iOpenDebtCount == 1 ? " deuda pendiente" : " deudas pendientes"), 10.0f, debtSub, false), topMargin(mainActivityActivity, 2));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = Ui.dp(mainActivityActivity, 12.0f);
        linearLayoutRow6.addView(linearLayoutColumn2, layoutParams);
        TextView textViewSee = Ui.tv(mainActivityActivity, "Ver", 12.0f, Ui.ACCENT, true);
        Ui.iconText(textViewSee, "\uf06e", "Ver");
        linearLayoutRow6.addView(textViewSee);
        linearLayoutRow6.setClickable(true);
        linearLayoutRow6.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DashboardScreen.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                DashboardScreen.this.activity().goToDebts();
            }
        });
        column.addView(linearLayoutRow6, topMargin(mainActivityActivity, 10));
        column.addView(Ui.section(mainActivityActivity, "Avisos de stock"), topMargin(mainActivityActivity, 24));
        LinearLayout linearLayoutCard;
        if (listProducts.isEmpty()) {
            linearLayoutCard = Ui.card(mainActivityActivity);
            linearLayoutCard.setBackground(Ui.stroke(mainActivityActivity, dark ? 0xFF111A15 : 0xFFF0FDF4, dark ? 0x1422C55E : 0xFF86EFAC, 18.0f, 1.0f));
            LinearLayout linearLayoutRow7 = Ui.row(mainActivityActivity);
            linearLayoutRow7.addView(Ui.faIcon(mainActivityActivity, "\uf058", dark ? Ui.GREEN : 0xFF15803D, 20.0f));
            linearLayoutRow7.addView(Ui.tv(mainActivityActivity, "Todo en orden", 16.0f, dark ? Ui.GREEN : 0xFF15803D, true), marginLeft(mainActivityActivity, 8));
            linearLayoutCard.addView(linearLayoutRow7);
            linearLayoutCard.addView(Ui.tv(mainActivityActivity, "Ningún producto está por debajo de su mínimo.", 12.0f, dark ? Ui.ON_DARK_DIM : 0xFF166534, false), topMargin(mainActivityActivity, 4));
        } else {
            linearLayoutCard = Ui.card(mainActivityActivity);
            linearLayoutCard.setBackground(Ui.stroke(mainActivityActivity, dark ? 0xFF231619 : 0xFFFEF2F2, dark ? 0x15EF4444 : 0xFFFCA5A5, 18.0f, 1.0f));
            linearLayoutCard.addView(Ui.tv(mainActivityActivity, listProducts.size() + (listProducts.size() == 1 ? " producto con stock bajo" : " productos con stock bajo"), 16.0f, dark ? Ui.RED : 0xFFB91C1C, true));
            int i = 0;
            for (final Db.Product product : listProducts) {
                if (i >= 4) {
                    break;
                }
                LinearLayout linearLayoutRow8 = Ui.row(mainActivityActivity);
                LinearLayout linearLayoutColumn3 = Ui.column(mainActivityActivity);
                linearLayoutColumn3.addView(Ui.tv(mainActivityActivity, product.name, 14.0f, dark ? Ui.ON_DARK : Ui.TEXT, false));
                int i2 = i;
                linearLayoutColumn3.addView(Ui.tv(mainActivityActivity, "quedan " + Ui.qty(product.stock) + "  -  mínimo " + Ui.qty(product.minStock > 0.0d ? product.minStock : db.defaultMinStock()), 11.0f, dark ? Ui.RED : 0xFFB91C1C, false), topMargin(mainActivityActivity, 2));
                linearLayoutRow8.addView(linearLayoutColumn3, new LinearLayout.LayoutParams(0, -2, 1.0f));
                TextView textViewTv2 = Ui.tv(mainActivityActivity, "Reponer", 12.0f, Ui.ACCENT, true);
                Ui.iconText(textViewTv2, "\uf2f1", "Reponer");
                textViewTv2.setGravity(17);
                textViewTv2.setBackground(Ui.ripple(mainActivityActivity, (Ui.ACCENT & 0x00FFFFFF) | 0x1F000000, 10.0f, 587202559));
                textViewTv2.setPadding(Ui.dp(mainActivityActivity, 14.0f), Ui.dp(mainActivityActivity, 7.0f), Ui.dp(mainActivityActivity, 14.0f), Ui.dp(mainActivityActivity, 7.0f));
                textViewTv2.setClickable(true);
                textViewTv2.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DashboardScreen.5
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        DashboardScreen.this.activity().restock(product.id);
                    }
                });
                linearLayoutRow8.addView(textViewTv2);
                linearLayoutCard.addView(linearLayoutRow8, topMargin(mainActivityActivity, 10));
                i = i2 + 1;
            }
            if (listProducts.size() > i) {
                String str = "y " + (listProducts.size() - i) + " más...";
                linearLayoutCard.addView(Ui.tv(mainActivityActivity, str, 12.0f, dark ? Ui.ON_DARK_DIM : Ui.DIM, false), topMargin(mainActivityActivity, 6));
            }
            TextView textViewButton3 = Ui.button(mainActivityActivity, "Ver todos los avisos", false, 42.0f);
            textViewButton3.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DashboardScreen.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    DashboardScreen.this.activity().goToInventory(true);
                }
            });
            linearLayoutCard.addView(textViewButton3, topMargin(mainActivityActivity, 12));
        }
        column.addView(linearLayoutCard, topMargin(mainActivityActivity, 10));
        column.addView(Ui.section(mainActivityActivity, "Últimas ventas"), topMargin(mainActivityActivity, 24));
        LinearLayout card = Ui.card(mainActivityActivity);
        List<Db.Sale> listAllSales = db.allSales();
        if (listAllSales.isEmpty()) {
            card.addView(Ui.tv(mainActivityActivity, "Todavía no hay ventas registradas.", 13.0f, Ui.DIM, false));
            card.addView(Ui.tv(mainActivityActivity, "Toca \"Registrar venta\" para empezar.", 11.0f, Ui.DIM, false), topMargin(mainActivityActivity, 3));
        } else {
            int iMin = Math.min(4, listAllSales.size());
            for (int i3 = 0; i3 < iMin; i3++) {
                Db.Sale sale = listAllSales.get(i3);
                if (i3 > 0) {
                    View viewDivider = Ui.divider(mainActivityActivity);
                    LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, Ui.dp(mainActivityActivity, 1.0f));
                    layoutParams2.topMargin = Ui.dp(mainActivityActivity, 9.0f);
                    layoutParams2.bottomMargin = Ui.dp(mainActivityActivity, 9.0f);
                    card.addView(viewDivider, layoutParams2);
                }
                LinearLayout linearLayoutRow9 = Ui.row(mainActivityActivity);
                LinearLayout linearLayoutColumn4 = Ui.column(mainActivityActivity);
                linearLayoutColumn4.addView(Ui.tv(mainActivityActivity, sale.productName, 14.0f, Ui.TEXT, true));
                linearLayoutColumn4.addView(Ui.tv(mainActivityActivity, Ui.qty(sale.qty) + " x " + Ui.money(mainActivityActivity, sale.unitPrice) + "  -  " + shortDate(sale.date), 11.0f, Ui.DIM, false), topMargin(mainActivityActivity, 2));
                linearLayoutRow9.addView(linearLayoutColumn4, new LinearLayout.LayoutParams(0, -2, 1.0f));
                linearLayoutRow9.addView(Ui.tv(mainActivityActivity, Ui.money(mainActivityActivity, sale.total), 14.0f, Ui.TEXT, true));
                card.addView(linearLayoutRow9);
            }
        }
        column.addView(card, topMargin(mainActivityActivity, 10));
        // Reporte grafico de ventas
        final java.util.Calendar nowCal = java.util.Calendar.getInstance();
        String monthName = new java.text.SimpleDateFormat("MMMM", new java.util.Locale("es", "ES")).format(new java.util.Date());
        monthName = monthName.substring(0, 1).toUpperCase(new java.util.Locale("es", "ES")) + monthName.substring(1);
        LinearLayout chartHeader = Ui.row(mainActivityActivity);
        String[] modeLabels = {"Última Semana", "Mes", "Año"};
        final String scopeText;
        if (this.specificDate != null) {
            scopeText = "Reporte de Ventas del Día: " + Ui.prettyShortDate(this.specificDate);
        } else if (this.chartMode == 0) {
            scopeText = "Reporte de Ventas de la Última Semana:";
        } else if (this.chartMode == 1) {
            scopeText = "Reportes de Ventas del Mes: " + monthName + " " + nowCal.get(java.util.Calendar.YEAR);
        } else {
            scopeText = "Reportes de Ventas del año: " + nowCal.get(java.util.Calendar.YEAR);
        }
        TextView chartTitle = Ui.section(mainActivityActivity, "Reporte de ventas");
        chartHeader.addView(chartTitle, new LinearLayout.LayoutParams(0, -2, 1.0f));

        final LinearLayout dropdown = new LinearLayout(mainActivityActivity);
        dropdown.setOrientation(LinearLayout.VERTICAL);
        dropdown.setGravity(android.view.Gravity.END);

        final LinearLayout trigger = new LinearLayout(mainActivityActivity);
        trigger.setOrientation(LinearLayout.HORIZONTAL);
        trigger.setGravity(android.view.Gravity.CENTER_VERTICAL);
        trigger.setBackground(Ui.ripple(mainActivityActivity, Ui.ACCENT, 14.0f, 1157627903));
        trigger.setPadding(Ui.dp(mainActivityActivity, 14), Ui.dp(mainActivityActivity, 8), Ui.dp(mainActivityActivity, 12), Ui.dp(mainActivityActivity, 8));
        trigger.setClickable(true);
        trigger.setFocusable(true);
        TextView triggerLabel = Ui.tv(mainActivityActivity, modeLabels[this.chartMode], 13.0f, -1, true);
        TextView triggerChevron = Ui.tv(mainActivityActivity, "\uf078", 11.0f, -1, true);
        triggerChevron.setTypeface(Ui.fa(mainActivityActivity));
        triggerChevron.setPadding(Ui.dp(mainActivityActivity, 14), 0, 0, 0);
        trigger.addView(triggerLabel);
        trigger.addView(triggerChevron);
        dropdown.addView(trigger, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 142), -2));

        final LinearLayout options = new LinearLayout(mainActivityActivity);
        options.setOrientation(LinearLayout.VERTICAL);
        options.setBackground(Ui.stroke(mainActivityActivity, Ui.CARD, Ui.HAIR, 12.0f, 1.0f));
        options.setVisibility(View.GONE);
        for (int mi = 0; mi < modeLabels.length; mi++) {
            final int mode = mi;
            TextView opt = Ui.tv(mainActivityActivity, modeLabels[mi], 13.0f, Ui.TEXT, (mode == this.chartMode));
            opt.setPadding(Ui.dp(mainActivityActivity, 12), Ui.dp(mainActivityActivity, 10), Ui.dp(mainActivityActivity, 12), Ui.dp(mainActivityActivity, 10));
            opt.setClickable(true);
            opt.setFocusable(true);
            opt.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (mode != DashboardScreen.this.chartMode || DashboardScreen.this.specificDate != null) {
                        DashboardScreen.this.specificDate = null;
                        DashboardScreen.this.switchChartMode(mode);
                    } else {
                        options.setVisibility(View.GONE);
                        triggerChevron.animate().rotation(0f).setDuration(180).start();
                    }
                }
            });
            options.addView(opt, new LinearLayout.LayoutParams(-1, -2));
        }
        dropdown.addView(options, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 142), -2));

        final boolean[] open = {false};
        trigger.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                open[0] = !open[0];
                if (open[0]) {
                    options.setVisibility(View.VISIBLE);
                    triggerChevron.animate().rotation(180f).setDuration(180).start();
                } else {
                    options.setVisibility(View.GONE);
                    triggerChevron.animate().rotation(0f).setDuration(180).start();
                }
            }
        });

        chartHeader.addView(dropdown, new LinearLayout.LayoutParams(-2, -2));
        column.addView(chartHeader, topMargin(mainActivityActivity, 24));

        TextView scopeView = Ui.tv(mainActivityActivity, scopeText, 13.0f, Ui.TEXT, true);
        column.addView(scopeView, topMargin(mainActivityActivity, 4));

        final LinearLayout dateDropdown = Ui.row(mainActivityActivity);
        dateDropdown.setBackground(Ui.rippleOutline(mainActivityActivity, Ui.CARD, Ui.HAIR, 12.0f, 587202559));
        dateDropdown.setPadding(Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 9.0f), Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 9.0f));
        dateDropdown.setClickable(true);
        dateDropdown.setFocusable(true);
        dateDropdown.setContentDescription("buscar_fecha");
        dateDropdown.addView(Ui.faIcon(mainActivityActivity, "\uf073", Ui.ACCENT, 15.0f));
        TextView datePickText = Ui.tv(mainActivityActivity, this.specificDate == null ? "Buscar fecha específica" : ("Fecha: " + Ui.prettyShortDate(this.specificDate)), 12.5f, Ui.TEXT, true);
        LinearLayout.LayoutParams datePickLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        datePickLp.leftMargin = Ui.dp(mainActivityActivity, 8.0f);
        dateDropdown.addView(datePickText, datePickLp);
        dateDropdown.addView(Ui.faIcon(mainActivityActivity, "\uf078", Ui.DIM, 12.0f));
        dateDropdown.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.pickDate(mainActivityActivity, DashboardScreen.this.specificDate == null ? Db.today() : DashboardScreen.this.specificDate, new Ui.DatePickListener() {
                    @Override
                    public void onDatePicked(String picked) {
                        DashboardScreen.this.pendingScrollY = ((ScrollView) getChildAt(0)).getScrollY();
                        DashboardScreen.this.specificDate = picked;
                        DashboardScreen.this.refresh();
                    }
                });
            }
        });
        column.addView(dateDropdown, topMargin(mainActivityActivity, 8));

        List<String> chartLabels = new java.util.ArrayList<>();
        List<Double> chartVals = new java.util.ArrayList<>();
        if (this.specificDate != null) {
            double[] t = db.totalsForDate(this.specificDate);
            String dayLabel = this.specificDate.length() >= 10 ? this.specificDate.substring(8, 10) : this.specificDate;
            try {
                dayLabel = String.valueOf(Integer.parseInt(dayLabel));
            } catch (Exception ignored) {
            }
            chartLabels.add(dayLabel);
            chartVals.add(t[1]);
            column.addView(Ui.tv(mainActivityActivity, "Ventas: " + Ui.money(mainActivityActivity, t[1]) + "  ·  Ganancia: " + Ui.money(mainActivityActivity, t[2]) + "  ·  Unidades: " + Ui.qty(t[3]), 12.0f, Ui.DIM, false), topMargin(mainActivityActivity, 6));
        } else if (this.chartMode == 0) {
            java.util.Calendar c = java.util.Calendar.getInstance();
            for (int i = 6; i >= 0; i--) {
                java.util.Calendar day = (java.util.Calendar) c.clone();
                day.add(java.util.Calendar.DAY_OF_MONTH, -i);
                String ds = String.format("%04d-%02d-%02d", day.get(java.util.Calendar.YEAR), day.get(java.util.Calendar.MONTH) + 1, day.get(java.util.Calendar.DAY_OF_MONTH));
                chartLabels.add(String.valueOf(day.get(java.util.Calendar.DAY_OF_MONTH)));
                chartVals.add(db.totalsForDate(ds)[1]);
            }
        } else if (this.chartMode == 1) {
            java.util.Calendar c = java.util.Calendar.getInstance();
            int year = c.get(java.util.Calendar.YEAR);
            int month = c.get(java.util.Calendar.MONTH) + 1;
            int lastDay = c.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
            for (int dayNum = 1; dayNum <= lastDay; dayNum++) {
                String ds = String.format("%04d-%02d-%02d", year, month, dayNum);
                chartLabels.add(String.valueOf(dayNum));
                chartVals.add(db.totalsForDate(ds)[1]);
            }
        } else {
            java.util.Calendar c = java.util.Calendar.getInstance();
            int year = c.get(java.util.Calendar.YEAR);
            String[] monthShort = {"Ene","Feb","Mar","Abr","May","Jun","Jul","Ago","Sep","Oct","Nov","Dic"};
            for (int m = 1; m <= 12; m++) {
                String key = String.format("%04d-%02d", year, m);
                chartLabels.add(monthShort[m-1]);
                chartVals.add(db.totalsForMonth(key)[1]);
            }
        }
        BarChartView chart = new BarChartView(mainActivityActivity);
        chart.setData(chartLabels, chartVals);
        int chartHeight = this.specificDate != null ? 180 : ((this.chartMode == 1) ? 260 : (this.chartMode == 2 ? 200 : 180));
        LinearLayout.LayoutParams chartLp = new LinearLayout.LayoutParams(-1, Ui.dp(mainActivityActivity, chartHeight));
        chartLp.topMargin = Ui.dp(mainActivityActivity, 8);
        column.addView(chart, chartLp);

        scrollView.addView(column);
        final int restoreY = this.pendingScrollY;
        this.pendingScrollY = -1;
        if (restoreY >= 0) {
            scrollView.post(new Runnable() {
                @Override
                public void run() {
                    scrollView.scrollTo(0, restoreY);
                }
            });
        }
        addView(scrollView, new LinearLayout.LayoutParams(-1, -1));
    }

    private LinearLayout metric(String str, String str2, int i, String str3, int tone) {
        MainActivity mainActivityActivity = activity();
        boolean dark = Ui.isDark(mainActivityActivity);
        int cardBg;
        int cardBorder;
        if (tone == 0) {
            cardBg = dark ? 0xFF12243D : 0xFFF0F6FE;
            cardBorder = dark ? 0xFF264B75 : 0xFFC6DBF5;
        } else if (tone == 1) {
            cardBg = dark ? 0xFF0F261B : 0xFFEDF8F1;
            cardBorder = dark ? 0xFF1F5A3B : 0xFFB8E0C8;
        } else if (tone == 2) {
            cardBg = dark ? 0xFF2A2110 : 0xFFFFF6E5;
            cardBorder = dark ? 0xFF6A4C17 : 0xFFF2D59A;
        } else {
            cardBg = dark ? 0xFF102832 : 0xFFEAF4FB;
            cardBorder = dark ? 0xFF1F5568 : 0xFFB7D8EC;
        }
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setBackground(Ui.stroke(mainActivityActivity, cardBg, cardBorder, 16.0f, 1.0f));
        linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 14.0f), Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 14.0f), Ui.dp(mainActivityActivity, 12.0f));
        TextView textViewTv = Ui.tv(mainActivityActivity, str.toUpperCase(Locale.US), 10.0f, Ui.DIM, true);
        textViewTv.setLetterSpacing(0.1f);
        linearLayoutColumn.addView(textViewTv);
        linearLayoutColumn.addView(Ui.tv(mainActivityActivity, str2, str2.length() > 12 ? 17.0f : 21.0f, i, true), topMargin(mainActivityActivity, 6));
        TextView textViewTv2 = Ui.tv(mainActivityActivity, str3, 10.0f, Ui.DIM, false);
        textViewTv2.setSingleLine(true);
        textViewTv2.setEllipsize(TextUtils.TruncateAt.END);
        linearLayoutColumn.addView(textViewTv2, topMargin(mainActivityActivity, 3));
        return linearLayoutColumn;
    }

    private static String shortDate(String str) {
        try {
            return new SimpleDateFormat("d MMM yyyy", new Locale("es", "ES")).format(new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(str));
        } catch (Exception e) {
            return str;
        }
    }

    private LinearLayout.LayoutParams weight(Activity activity, float f, int i, int i2) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, f);
        layoutParams.setMargins(Ui.dp(activity, i), 0, Ui.dp(activity, i2), 0);
        return layoutParams;
    }

    private LinearLayout.LayoutParams marginLeft(Activity activity, int i) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = Ui.dp(activity, i);
        return layoutParams;
    }

    private LinearLayout.LayoutParams topMargin(Activity activity, int i) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = Ui.dp(activity, i);
        return layoutParams;
    }

    private static String prettyDate(String str) {
        try {
            String str2 = new SimpleDateFormat("EEEE d 'de' MMMM 'de' yyyy", new Locale("es", "ES")).format(new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(str));
            return str2.substring(0, 1).toUpperCase(new Locale("es", "ES")) + str2.substring(1);
        } catch (Exception e) {
            return str;
        }
    }
}
