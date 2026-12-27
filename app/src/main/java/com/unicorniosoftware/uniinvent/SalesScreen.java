package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class SalesScreen extends MainActivity.BaseScreen {
    private Modal currentSaleDetailDialog;
    private Db.SaleGroup pendingPdfGroup;
    private android.webkit.WebView pdfWebView;
    private static final int MODE_CART = 1;
    private static final int MODE_LIST = 0;
    private static final int VIEW_DAY = 0;
    private static final int VIEW_MONTH = 1;
    private static final int VIEW_YEAR = 2;
    private static final int HISTORY_PAGE_SIZE = 10;
    private static final int PRODUCT_PAGE_SIZE = 20;
    private final HashMap<Long, TextView> badges;
    private int calMonth;
    private int calYear;
    private final List<CartLine> cart;
    private LinearLayout cartBox;
    private String cartQuery;
    private String searchQuery = "";
    private String filterSeller = "";
    private String filterPayment = "";
    private int viewMode = VIEW_DAY;
    private String date;
    private LinearLayout gridBox;
    private List<Db.Product> gridProducts = new ArrayList();
    private String gridKey = "";
    private int productPage = 0;
    private int historyPage = 0;
    private String historyKey = "";
    private ScrollView listScrollView;
    private ScrollView cartScrollView;
    private TextView mCheckout;
    private TextView mCount;
    private TextView mTotal;
    private int mode;
    private String payment;
    private boolean showCalendar;

    private static class CartLine {
        double price;
        Db.Product product;
        double qty;

        private CartLine() {
            this.qty = 1.0d;
            this.price = 0.0d;
        }
    }

    public SalesScreen(Activity activity) {
        super(activity);
        this.date = Db.today();
        this.mode = 0;
        this.showCalendar = true;
        this.cart = new ArrayList();
        this.cartQuery = "";
        this.payment = "efectivo";
        this.badges = new HashMap<>();
        Calendar calendar = Calendar.getInstance();
        this.calYear = calendar.get(MODE_CART);
        this.calMonth = calendar.get(2);
    }

    public void openList() {
        this.mode = 0;
    }

    public boolean handleBack() {
        if (this.mode != MODE_CART) {
            return false;
        }
        this.mode = 0;
        refresh();
        return true;
    }

    public void openCart() {
        this.mode = MODE_CART;
    }

    public void openCartWith(long j) {
        this.mode = MODE_CART;
        Db.Product product = Db.get(getContext()).product(j);
        if (product != null) {
            addLine(product);
        }
    }

    @Override
    public void onBarcodeScanned(String code) {
        Db.Product product = Db.get(activity()).productByBarcode(code);
        if (product != null) {
            openCartWith(product.id);
            Ui.toast(activity(), "Producto agregado: " + product.name);
        } else {
            Ui.toast(activity(), "No se encontró producto con código " + code);
        }
    }

    @Override // com.unicorniosoftware.uniinvent.MainActivity.BaseScreen
    public void refresh() {
        removeAllViews();
        this.cartBox = null;
        this.gridBox = null;
        this.listScrollView = null;
        this.cartScrollView = null;
        this.mTotal = null;
        this.mCount = null;
        this.mCheckout = null;
        this.badges.clear();
        if (this.mode == MODE_CART) {
            buildCart();
        } else {
            buildList();
        }
    }

    private void buildList() {
        MainActivity mainActivityActivity = activity();
        Db db = Db.get(mainActivityActivity);
        ScrollView scrollView = new ScrollView(mainActivityActivity);
        this.listScrollView = scrollView;
        scrollView.setFillViewport(true);
        scrollView.setClipToPadding(false);
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 2.0f), Ui.dp(mainActivityActivity, 2.0f), Ui.dp(mainActivityActivity, 2.0f), Ui.dp(mainActivityActivity, 24.0f));
        LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
        LinearLayout linearLayoutColumn2 = Ui.column(mainActivityActivity);
        TextView titleSales = Ui.title(mainActivityActivity, "Ventas");
        Ui.iconText(titleSales, "\uf07a", "Ventas");
        linearLayoutColumn2.addView(titleSales);
        linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, "Historial y registro de ventas", 12.0f, Ui.DIM, false));
        linearLayoutRow.addView(linearLayoutColumn2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView newSaleBtn = Ui.button(mainActivityActivity, "+ Nueva venta", true, 40.0f);
        newSaleBtn.setMinWidth(Ui.dp(mainActivityActivity, 110f));
        newSaleBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SalesScreen.this.mode = SalesScreen.MODE_CART;
                SalesScreen.this.refresh();
            }
        });
        linearLayoutRow.addView(newSaleBtn);
        linearLayoutColumn.addView(linearLayoutRow);
        Db.CashSession openToday = db.openSessionForDate(Db.today());
        TextView cajaStatus = Ui.tv(mainActivityActivity, openToday != null ? "Caja abierta" : "Caja cerrada: no se puede vender", 11.5f, openToday != null ? Ui.GREEN : Ui.RED, true);
        linearLayoutColumn.addView(cajaStatus, marginTop(mainActivityActivity, 6));
        linearLayoutColumn.addView(calendarCard(), marginTop(mainActivityActivity, 12));
        // Busqueda por producto/cliente
        final EditText searchBox = Ui.input(mainActivityActivity, "Buscar por producto", "");
        searchBox.setText(this.searchQuery);
        searchBox.setContentDescription("buscar_venta");
        Drawable searchIcon = mainActivityActivity.getResources().getDrawable(R.drawable.ic_search);
        searchIcon.setColorFilter(Ui.DIM, PorterDuff.Mode.SRC_IN);
        searchBox.setCompoundDrawablesWithIntrinsicBounds(searchIcon, (Drawable) null, (Drawable) null, (Drawable) null);
        searchBox.setCompoundDrawablePadding(Ui.dp(mainActivityActivity, 10.0f));
        LinearLayout searchHistoryRow = Ui.row(mainActivityActivity);
        searchHistoryRow.addView(searchBox, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final TextView clearHistorySearch = Ui.faIcon(mainActivityActivity, "\uf00d", Ui.DIM, 14.0f);
        clearHistorySearch.setContentDescription("limpiar_filtro");
        clearHistorySearch.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f));
        clearHistorySearch.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
        clearHistorySearch.setClickable(true);
        clearHistorySearch.setVisibility(this.searchQuery.length() > 0 ? View.VISIBLE : View.GONE);
        clearHistorySearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                searchBox.setText("");
            }
        });
        searchHistoryRow.addView(clearHistorySearch, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 38.0f), Ui.dp(mainActivityActivity, 38.0f)));
        final LinearLayout saleHistoryResults = Ui.column(mainActivityActivity);
        searchBox.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable e) {
                SalesScreen.this.searchQuery = e.toString();
                clearHistorySearch.setVisibility(e.length() > 0 ? View.VISIBLE : View.GONE);
                SalesScreen.this.renderSaleHistory(saleHistoryResults);
            }
        });
        linearLayoutColumn.addView(searchHistoryRow, marginTop(mainActivityActivity, 8));
        // Filtros por vendedor y forma de pago
        LinearLayout filterRow = Ui.row(mainActivityActivity);
        TextView sellerBtn = Ui.button(mainActivityActivity, "Vendedor: " + (filterSeller.isEmpty() ? "Todos" : filterSeller), false, 38.0f);
        sellerBtn.setTextSize(2, 12.0f);
        sellerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                List<String> sellers = Db.get(mainActivityActivity).sellers();
                String[] items = new String[sellers.size() + 1];
                items[0] = "Todos";
                for (int i = 0; i < sellers.size(); i++) items[i + 1] = sellers.get(i);
                Ui.builder(mainActivityActivity).setTitle("Filtrar por vendedor").setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        SalesScreen.this.filterSeller = (which == 0) ? "" : sellers.get(which - 1);
                        SalesScreen.this.refresh();
                    }
                }).setNegativeButton("Cerrar", (DialogInterface.OnClickListener) null).show();
            }
        });
        TextView payBtn = Ui.button(mainActivityActivity, "Pago: " + (filterPayment.isEmpty() ? "Todos" : Db.paymentLabel(filterPayment)), false, 38.0f);
        payBtn.setTextSize(2, 12.0f);
        payBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String[] labels = {"Todos", "Efectivo", "Transfermóvil", "EnZona", "Cheque", "Pago en Línea", "Fiado"};
                Ui.builder(mainActivityActivity).setTitle("Filtrar por forma de pago").setItems(labels, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String[] keys = {"", "efectivo", "transfermovil", "enzona", "cheque", "pago en linea", "fiado"};
                        SalesScreen.this.filterPayment = keys[which];
                        SalesScreen.this.refresh();
                    }
                }).setNegativeButton("Cerrar", (DialogInterface.OnClickListener) null).show();
            }
        });
        LinearLayout.LayoutParams lpF1 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        lpF1.rightMargin = Ui.dp(mainActivityActivity, 4.0f);
        LinearLayout.LayoutParams lpF2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        lpF2.leftMargin = Ui.dp(mainActivityActivity, 4.0f);
        filterRow.addView(sellerBtn, lpF1);
        filterRow.addView(payBtn, lpF2);
        linearLayoutColumn.addView(filterRow, marginTop(mainActivityActivity, 8));
        // Selector de modo con botones de opción y marca de verificación
        LinearLayout modeRow = Ui.row(mainActivityActivity);
        final TextView modeDay = Ui.button(mainActivityActivity, "Hoy", this.viewMode == VIEW_DAY, 38.0f);
        Ui.iconText(modeDay, this.viewMode == VIEW_DAY ? "\uf00c" : "\uf111", "Hoy");
        modeDay.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (SalesScreen.this.viewMode != VIEW_DAY) {
                    SalesScreen.this.viewMode = VIEW_DAY;
                    SalesScreen.this.refresh();
                }
            }
        });
        final TextView modeMonth = Ui.button(mainActivityActivity, "Mes", this.viewMode == VIEW_MONTH, 38.0f);
        Ui.iconText(modeMonth, this.viewMode == VIEW_MONTH ? "\uf00c" : "\uf111", "Mes");
        modeMonth.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (SalesScreen.this.viewMode != VIEW_MONTH) {
                    SalesScreen.this.viewMode = VIEW_MONTH;
                    SalesScreen.this.refresh();
                }
            }
        });
        final TextView modeYear = Ui.button(mainActivityActivity, "Año", this.viewMode == VIEW_YEAR, 38.0f);
        Ui.iconText(modeYear, this.viewMode == VIEW_YEAR ? "\uf00c" : "\uf111", "Año");
        modeYear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (SalesScreen.this.viewMode != VIEW_YEAR) {
                    SalesScreen.this.viewMode = VIEW_YEAR;
                    SalesScreen.this.refresh();
                }
            }
        });
        modeRow.addView(modeDay, new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout.LayoutParams modeMonthLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        modeMonthLp.leftMargin = Ui.dp(mainActivityActivity, 6.0f);
        modeRow.addView(modeMonth, modeMonthLp);
        LinearLayout.LayoutParams modeYearLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        modeYearLp.leftMargin = Ui.dp(mainActivityActivity, 6.0f);
        modeRow.addView(modeYear, modeYearLp);
        linearLayoutColumn.addView(modeRow, marginTop(mainActivityActivity, 6));

        final LinearLayout dateDropdown = Ui.row(mainActivityActivity);
        dateDropdown.setBackground(Ui.rippleOutline(mainActivityActivity, Ui.CARD, Ui.HAIR, 12.0f, 587202559));
        dateDropdown.setPadding(Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 9.0f), Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 9.0f));
        dateDropdown.setClickable(true);
        dateDropdown.setFocusable(true);
        dateDropdown.setContentDescription("buscar_fecha");
        dateDropdown.addView(Ui.faIcon(mainActivityActivity, "\uf073", Ui.ACCENT, 15.0f));
        TextView datePickLabel = Ui.tv(mainActivityActivity, "Fecha específica: " + Ui.prettyShortDate(this.date), 12.5f, Ui.TEXT, true);
        LinearLayout.LayoutParams datePickLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        datePickLp.leftMargin = Ui.dp(mainActivityActivity, 8.0f);
        dateDropdown.addView(datePickLabel, datePickLp);
        dateDropdown.addView(Ui.faIcon(mainActivityActivity, "\uf078", Ui.DIM, 12.0f));
        dateDropdown.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.pickDate(mainActivityActivity, SalesScreen.this.date, new Ui.DatePickListener() {
                    @Override
                    public void onDatePicked(String picked) {
                        SalesScreen.this.date = picked;
                        SalesScreen.this.viewMode = VIEW_DAY;
                        SalesScreen.this.syncCalendarToDate();
                        SalesScreen.this.refresh();
                    }
                });
            }
        });
        linearLayoutColumn.addView(dateDropdown, marginTop(mainActivityActivity, 8));

        String label;
        if (this.viewMode == VIEW_YEAR) {
            label = "Año " + this.calYear;
        } else if (this.viewMode == VIEW_MONTH) {
            label = "Mes " + monthLabel();
        } else {
            label = dateText();
        }
        LinearLayout dateSummaryRow = Ui.row(mainActivityActivity);
        dateSummaryRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
        dateSummaryRow.addView(Ui.tv(mainActivityActivity, label, 12.0f, Ui.DIM, false));
        String countLabel;
        int count;
        if (this.viewMode == VIEW_YEAR) {
            count = db.saleGroupsForYear(String.valueOf(this.calYear)).size();
            countLabel = "(" + count + (count == 1 ? " Venta en el año" : " Ventas en el año") + ")";
        } else if (this.viewMode == VIEW_MONTH) {
            count = db.saleGroupsForMonth(String.format("%04d-%02d", this.calYear, this.calMonth + 1)).size();
            countLabel = "(" + count + (count == 1 ? " Venta en el mes" : " Ventas en el mes") + ")";
        } else {
            count = db.saleGroupsForDate(this.date).size();
            countLabel = "(" + count + (count == 1 ? " Venta en el día" : " Ventas en el día") + ")";
        }
        TextView dateSaleCount = Ui.tv(mainActivityActivity, countLabel, 12.0f, Ui.ACCENT, true);
        LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(-2, -2);
        countLp.leftMargin = Ui.dp(mainActivityActivity, 6.0f);
        dateSaleCount.setTag("ventas_periodo");
        dateSummaryRow.addView(dateSaleCount, countLp);
        linearLayoutColumn.addView(dateSummaryRow, marginTop(mainActivityActivity, 8));
        linearLayoutColumn.addView(saleHistoryResults);
        renderSaleHistory(saleHistoryResults);
        scrollView.addView(linearLayoutColumn);
        addView(scrollView, new LinearLayout.LayoutParams(-1, -1));
    }

    private void renderSaleHistory(final LinearLayout container) {
        if (container == null) {
            return;
        }
        MainActivity mainActivityActivity = activity();
        Db db = Db.get(mainActivityActivity);
        container.removeAllViews();
        String key = this.viewMode + "|" + this.date + "|" + this.calYear + "|" + this.calMonth + "|" + this.searchQuery + "|" + this.filterSeller + "|" + this.filterPayment;
        if (!key.equals(this.historyKey)) {
            this.historyKey = key;
            this.historyPage = 0;
        }
        List<Db.SaleGroup> listSaleGroupsForDate;
        if (this.viewMode == VIEW_YEAR) {
            String yk = String.valueOf(this.calYear);
            listSaleGroupsForDate = db.saleGroupsForYear(yk);
        } else if (this.viewMode == VIEW_MONTH) {
            String mk = String.format("%04d-%02d", this.calYear, this.calMonth + 1);
            listSaleGroupsForDate = db.saleGroupsForMonth(mk);
        } else {
            listSaleGroupsForDate = db.saleGroupsForDate(this.date);
        }
        // Filtro por busqueda
        if (this.searchQuery.trim().length() > 0) {
            String q = this.searchQuery.toLowerCase();
            List<Db.SaleGroup> filtered = new ArrayList();
            for (Db.SaleGroup g : listSaleGroupsForDate) {
                boolean match = false;
                for (Db.Sale s : g.lines) {
                    if (s.productName != null && s.productName.toLowerCase().contains(q)) { match = true; break; }
                }
                if (match) filtered.add(g);
            }
            listSaleGroupsForDate = filtered;
        }
        // Filtros por vendedor y forma de pago
        if (!this.filterSeller.isEmpty() || !this.filterPayment.isEmpty()) {
            List<Db.SaleGroup> filtered = new ArrayList();
            for (Db.SaleGroup g : listSaleGroupsForDate) {
                boolean okSeller = this.filterSeller.isEmpty() || this.filterSeller.equals(g.sellerName());
                String payKey = Db.normalizePaymentKey(g.payment);
                String filterKey = Db.normalizePaymentKey(this.filterPayment);
                boolean okPay;
                if (this.filterPayment.isEmpty()) {
                    okPay = true;
                } else if (filterKey.equals("enzona")) {
                    okPay = payKey.equals("enzona") || payKey.equals("pago en linea");
                } else {
                    okPay = filterKey.equals(payKey);
                }
                if (okSeller && okPay) filtered.add(g);
            }
            listSaleGroupsForDate = filtered;
        }
        double ingresos = 0.0d, ganancia = 0.0d, costo = 0.0d;
        for (Db.SaleGroup g : listSaleGroupsForDate) {
            ingresos += g.total;
            ganancia += g.profit;
            for (Db.Sale s : g.lines) {
                costo += s.unitCost * s.qty;
            }
        }
        double[] dArr = new double[]{0.0d, ingresos, ganancia, 0.0d, costo};
        LinearLayout linearLayoutCard = Ui.card(mainActivityActivity);
        linearLayoutCard.setOrientation(0);
        linearLayoutCard.addView(stat("Ingresos", Ui.money(mainActivityActivity, dArr[MODE_CART]), -1), weight(mainActivityActivity, 1.0f));
        linearLayoutCard.addView(stat("Ganancia", Ui.money(mainActivityActivity, dArr[2]), Ui.GREEN), weight(mainActivityActivity, 1.0f));
        linearLayoutCard.addView(stat("Recuperado", Ui.money(mainActivityActivity, dArr[4]), Ui.AMBER), weight(mainActivityActivity, 1.0f));
        linearLayoutCard.addView(stat("Ventas", String.valueOf(listSaleGroupsForDate.size()), Ui.ACCENT), weight(mainActivityActivity, 1.0f));
        container.addView(linearLayoutCard, marginTop(mainActivityActivity, 8));
        container.addView(Ui.section(mainActivityActivity, "Reporte de ventas"), marginTop(mainActivityActivity, 18));
        container.addView(Ui.tv(mainActivityActivity, reportScopeText(), 13.0f, Ui.TEXT, true), marginTop(mainActivityActivity, 4));
        if (!listSaleGroupsForDate.isEmpty()) {
            container.addView(Ui.tv(mainActivityActivity, "Toca una venta para ver el detalle; mantén pulsada para eliminarla.", 10.0f, Ui.DIM, false), marginTop(mainActivityActivity, 4));
        }
        if (listSaleGroupsForDate.isEmpty()) {
            LinearLayout linearLayoutCard2 = Ui.card(mainActivityActivity);
            boolean searching = this.searchQuery.trim().length() > 0;
            String emptyTitle;
            String emptyHint;
            if (searching) {
                emptyTitle = "Sin resultados";
                emptyHint = "Prueba con otro nombre de producto.";
            } else if (this.viewMode == VIEW_YEAR) {
                emptyTitle = "Sin ventas este año";
                emptyHint = "Elige otro año con las flechas o registra una nueva venta.";
            } else if (this.viewMode == VIEW_MONTH) {
                emptyTitle = "Sin ventas este mes";
                emptyHint = "Elige otro mes en el calendario o registra una nueva venta.";
            } else {
                emptyTitle = "Sin ventas este día";
                emptyHint = "Elige otro día en el calendario, usa la fecha específica o registra una nueva venta.";
            }
            linearLayoutCard2.addView(Ui.tv(mainActivityActivity, emptyTitle, 14.0f, Ui.DIM, true));
            linearLayoutCard2.addView(Ui.tv(mainActivityActivity, emptyHint, 11.0f, Ui.DIM, false), marginTop(mainActivityActivity, 3));
            container.addView(linearLayoutCard2, marginTop(mainActivityActivity, 8));
        } else {
            final int totalSales = listSaleGroupsForDate.size();
            int totalPages = Math.max(1, (totalSales + HISTORY_PAGE_SIZE - 1) / HISTORY_PAGE_SIZE);
            if (this.historyPage >= totalPages) {
                this.historyPage = totalPages - 1;
            }
            if (this.historyPage < 0) {
                this.historyPage = 0;
            }
            Ui.PageListener historyPageListener = new Ui.PageListener() {
                @Override
                public void onPageSelected(int newPage) {
                    SalesScreen.this.historyPage = newPage;
                    SalesScreen.this.renderSaleHistory(container);
                    final ScrollView sv = SalesScreen.this.listScrollView;
                    if (sv != null) {
                        sv.post(new Runnable() {
                            @Override
                            public void run() {
                                sv.smoothScrollTo(0, container.getTop());
                            }
                        });
                    }
                }
            };
            View topPager = Ui.pager(mainActivityActivity, this.historyPage, totalSales, HISTORY_PAGE_SIZE, historyPageListener);
            if (topPager != null) {
                container.addView(topPager, marginTop(mainActivityActivity, 8));
            }
            int start = this.historyPage * HISTORY_PAGE_SIZE;
            int end = Math.min(totalSales, start + HISTORY_PAGE_SIZE);
            for (int i = start; i < end; i++) {
                container.addView(groupCard(listSaleGroupsForDate.get(i)), marginTop(mainActivityActivity, 8));
            }
            View bottomPager = Ui.pager(mainActivityActivity, this.historyPage, totalSales, HISTORY_PAGE_SIZE, historyPageListener);
            if (bottomPager != null) {
                container.addView(bottomPager, marginTop(mainActivityActivity, 10));
            }
        }
    }

    private View groupCard(final Db.SaleGroup saleGroup) {
        MainActivity mainActivityActivity = activity();
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setBackground(Ui.rippleOutline(mainActivityActivity, Ui.CARD, Ui.HAIR, 14.0f, 352321535));
        linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 14.0f), Ui.dp(mainActivityActivity, 11.0f), Ui.dp(mainActivityActivity, 14.0f), Ui.dp(mainActivityActivity, 11.0f));
        LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
        LinearLayout linearLayoutColumn2 = Ui.column(mainActivityActivity);
        String strTimeText = timeText(saleGroup.createdAt);
        if (strTimeText.length() == 0) {
            strTimeText = "Venta";
        }
        boolean z = true;
        linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, strTimeText, 14.0f, Ui.TEXT, true));
        linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, saleGroup.lines.size() + (saleGroup.lines.size() == MODE_CART ? " producto" : " productos") + "  -  " + Ui.qty(saleGroup.units()) + " unidades", 10.0f, Ui.DIM, false), marginTop(mainActivityActivity, 2));
        linearLayoutRow.addView(linearLayoutColumn2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout linearLayoutColumn3 = Ui.column(mainActivityActivity);
        linearLayoutColumn3.setGravity(8388613);
        linearLayoutColumn3.addView(Ui.tv(mainActivityActivity, Ui.money(mainActivityActivity, saleGroup.total), 16.0f, Ui.TEXT, true));
        String payKey = Db.normalizePaymentKey(saleGroup.payment);
        boolean zEquals = "fiado".equals(payKey);
        int paymentColor = zEquals ? Ui.AMBER : ("efectivo".equals(payKey) ? Ui.GREEN : Ui.ACCENT);
        int i = 3;
        linearLayoutColumn3.addView(Ui.pill(mainActivityActivity, saleGroup.paymentLabel().toUpperCase(java.util.Locale.US), paymentColor), marginTop(mainActivityActivity, 3));
        linearLayoutRow.addView(linearLayoutColumn3);
        linearLayoutColumn.addView(linearLayoutRow);
        int i2 = 0;
        for (Db.Sale sale : saleGroup.lines) {
            if (i2 >= i) {
                break;
            }
            LinearLayout linearLayoutRow2 = Ui.row(mainActivityActivity);
            linearLayoutRow2.setPadding(0, Ui.dp(mainActivityActivity, 4.0f), 0, 0);
            TextView textViewTv = Ui.tv(mainActivityActivity, Ui.qty(sale.qty) + " x " + sale.productName, 11.0f, Ui.DIM, false);
            textViewTv.setSingleLine(z);
            textViewTv.setEllipsize(TextUtils.TruncateAt.END);
            linearLayoutRow2.addView(textViewTv, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayoutRow2.addView(Ui.tv(mainActivityActivity, Ui.money(mainActivityActivity, sale.subtotal()), 11.0f, Ui.DIM, false));
            linearLayoutColumn.addView(linearLayoutRow2);
            i2 += MODE_CART;
            z = true;
            i = 3;
        }
        if (saleGroup.lines.size() > i2) {
            linearLayoutColumn.addView(Ui.tv(mainActivityActivity, "y " + (saleGroup.lines.size() - i2) + " más...", 10.0f, Ui.DIM, false), marginTop(mainActivityActivity, 4));
        }
        LinearLayout linearLayoutRow3 = Ui.row(mainActivityActivity);
        linearLayoutRow3.setPadding(0, Ui.dp(mainActivityActivity, 6.0f), 0, 0);
        linearLayoutRow3.addView(Ui.tv(mainActivityActivity, "Ganancia " + (saleGroup.profit >= 0.0d ? "+" : "") + Ui.money(mainActivityActivity, saleGroup.profit), 10.0f, saleGroup.profit >= 0.0d ? Ui.GREEN : Ui.RED, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView reprintButton = Ui.tv(mainActivityActivity, "Reimprimir", 10.0f, Ui.ACCENT, true);
        Ui.iconText(reprintButton, "\uf1c1", "Reimprimir");
        reprintButton.setPadding(Ui.dp(mainActivityActivity, 6.0f), Ui.dp(mainActivityActivity, 2.0f), Ui.dp(mainActivityActivity, 6.0f), Ui.dp(mainActivityActivity, 2.0f));
        reprintButton.setClickable(true);
        reprintButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SalesScreen.this.generateReceiptPdf(saleGroup);
            }
        });
        LinearLayout.LayoutParams reprintLp = new LinearLayout.LayoutParams(-2, -2);
        reprintLp.rightMargin = Ui.dp(mainActivityActivity, 8.0f);
        linearLayoutRow3.addView(reprintButton, reprintLp);
        TextView textViewDetail = Ui.tv(mainActivityActivity, "Ver detalle", 10.0f, Ui.ACCENT, true);
        Ui.iconText(textViewDetail, "\uf06e", "Ver detalle");
        linearLayoutRow3.addView(textViewDetail);
        linearLayoutColumn.addView(linearLayoutRow3);
        linearLayoutColumn.setClickable(true);
        linearLayoutColumn.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SalesScreen.this.groupDetail(saleGroup);
            }
        });
        linearLayoutColumn.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.4
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View view) {
                SalesScreen.this.confirmDeleteGroup(saleGroup);
                return true;
            }
        });
        return linearLayoutColumn;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void groupDetail(final Db.SaleGroup saleGroup) {
        Db.Debt debt;
        MainActivity mainActivityActivity = activity();
        Db db = Db.get(mainActivityActivity);
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 20.0f), Ui.dp(mainActivityActivity, 4.0f), Ui.dp(mainActivityActivity, 20.0f), 0);
        LinearLayout linearLayoutCard = Ui.card(mainActivityActivity);
        int i = -1;
        boolean z = true;
        linearLayoutCard.addView(Ui.tv(mainActivityActivity, Ui.money(mainActivityActivity, saleGroup.total), 26.0f, Ui.TEXT, true));
        float f = 12.0f;
        StringBuilder detailInfo = new StringBuilder();
        detailInfo.append("Fecha: ").append(Ui.prettyShortDate(saleGroup.date));
        if (timeText(saleGroup.createdAt).length() > 0) {
            detailInfo.append("  -  ").append(timeText(saleGroup.createdAt));
        }
        if (saleGroup.hasAdjustments()) {
            detailInfo.append("\nSubtotal: ").append(Ui.money(mainActivityActivity, saleGroup.subtotal));
            if (saleGroup.discount > 0.005d) {
                detailInfo.append("\nDescuento: -").append(Ui.money(mainActivityActivity, saleGroup.discount));
            }
            if (saleGroup.taxRate > 0.005d || saleGroup.tax > 0.005d) {
                detailInfo.append("\nImpuesto (").append(Ui.qty(saleGroup.taxRate)).append("%): +").append(Ui.money(mainActivityActivity, saleGroup.tax));
            }
            if (saleGroup.tip > 0.005d) {
                detailInfo.append("\nPropina: +").append(Ui.money(mainActivityActivity, saleGroup.tip));
            }
            if (Math.abs(saleGroup.rounding) > 0.005d) {
                detailInfo.append("\nRedondeo: ").append(saleGroup.rounding >= 0.0d ? "+" : "-").append(Ui.money(mainActivityActivity, Math.abs(saleGroup.rounding)));
            }
        }
        detailInfo.append("\nForma de pago: ").append(paymentLabel(saleGroup.payment));
        detailInfo.append("\nGanancia: ").append(Ui.money(mainActivityActivity, saleGroup.profit));
        linearLayoutCard.addView(Ui.tv(mainActivityActivity, detailInfo.toString(), 12.0f, Ui.DIM, false), marginTop(mainActivityActivity, 6));
        linearLayoutColumn.addView(linearLayoutCard);
        linearLayoutColumn.addView(Ui.section(mainActivityActivity, "Productos"), marginTop(mainActivityActivity, 14));
        for (Db.Sale sale : saleGroup.lines) {
            LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
            linearLayoutRow.setBackground(Ui.rippleOutline(mainActivityActivity, Ui.CARD, Ui.HAIR, f, 352321535));
            linearLayoutRow.setPadding(Ui.dp(mainActivityActivity, f), Ui.dp(mainActivityActivity, 9.0f), Ui.dp(mainActivityActivity, f), Ui.dp(mainActivityActivity, 9.0f));
            LinearLayout linearLayoutColumn2 = Ui.column(mainActivityActivity);
            linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, sale.productName, 13.0f, i, z));
            linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, Ui.qty(sale.qty) + " x " + Ui.money(mainActivityActivity, sale.unitPrice) + "  -  costo " + Ui.money(mainActivityActivity, sale.unitCost), 10.0f, Ui.DIM, false), marginTop(mainActivityActivity, 2));
            linearLayoutRow.addView(linearLayoutColumn2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayoutRow.addView(Ui.tv(mainActivityActivity, Ui.money(mainActivityActivity, sale.subtotal()), 13.0f, Ui.TEXT, true));
            linearLayoutColumn.addView(linearLayoutRow, marginTop(mainActivityActivity, 6));
            f = 12.0f;
            i = -1;
            z = true;
        }
        if (saleGroup.debtId > 0 && (debt = db.debt(saleGroup.debtId)) != null) {
            boolean darkDebt = Ui.isDark(mainActivityActivity);
            LinearLayout linearLayoutCard2 = Ui.card(mainActivityActivity);
            linearLayoutCard2.setBackground(Ui.stroke(mainActivityActivity,
                    darkDebt ? 0xFF231A0B : 0xFFFFF7E6,
                    darkDebt ? 0x16F59E0B : 0xFFE9BE6A, 14.0f, 1.0f));
            int i2 = darkDebt ? Ui.AMBER : 0xFFB45309;
            linearLayoutCard2.addView(Ui.tv(mainActivityActivity, "Deuda asociada", 11.0f, i2, true));
            linearLayoutCard2.addView(Ui.tv(mainActivityActivity, debt.customerName + "  -  saldo " + Ui.money(mainActivityActivity, debt.balance()), 14.0f, darkDebt ? Ui.ON_DARK : 0xFF1B2A3D, true), marginTop(mainActivityActivity, 3));
            String str = debt.isPaid() ? "Pagada" : "Pendiente";
            if (debt.isPaid()) {
                i2 = Ui.GREEN;
            }
            linearLayoutCard2.addView(Ui.tv(mainActivityActivity, str, 10.0f, i2, false), marginTop(mainActivityActivity, 2));
            linearLayoutColumn.addView(linearLayoutCard2, marginTop(mainActivityActivity, 12));
        }
        final TextView formatButton = Ui.tv(mainActivityActivity, "Recibo: " + receiptLayoutLabel(db.receiptLayout()), 12.0f, Ui.ACCENT, true);
        Ui.iconText(formatButton, "\uf1c1", "Recibo: " + receiptLayoutLabel(db.receiptLayout()));
        formatButton.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 6.0f), Ui.dp(mainActivityActivity, 8.0f));
        final LinearLayout formatRow = Ui.row(mainActivityActivity);
        formatRow.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
        formatRow.setClickable(true);
        formatRow.setContentDescription("Recibo: " + receiptLayoutLabel(db.receiptLayout()));
        TextView formatChevron = Ui.faIcon(mainActivityActivity, "\uf078", Ui.DIM, 12.0f);
        formatRow.addView(formatButton, new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout.LayoutParams formatChevronLp = new LinearLayout.LayoutParams(-2, -2);
        formatChevronLp.rightMargin = Ui.dp(mainActivityActivity, 12.0f);
        formatRow.addView(formatChevron, formatChevronLp);
        formatRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Ui.builder(mainActivityActivity).setTitle("Formato del recibo").setItems(new String[]{"Un recibo por página", "Copia cliente + copia negocio (2 por página)", "Dos recibos iguales por página"}, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int which) {
                        db.setReceiptLayout(which);
                        Ui.iconText(formatButton, "\uf1c1", "Recibo: " + receiptLayoutLabel(which));
                        formatRow.setContentDescription("Recibo: " + receiptLayoutLabel(which));
                    }
                }).setNegativeButton("Cerrar", (DialogInterface.OnClickListener) null).show();
            }
        });
        linearLayoutColumn.addView(formatRow, marginTop(mainActivityActivity, 10));
        TextView pdfButton = Ui.button(mainActivityActivity, "Reimprimir / guardar PDF", false, 46.0f);
        pdfButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SalesScreen.this.generateReceiptPdf(saleGroup);
            }
        });
        linearLayoutColumn.addView(pdfButton, marginTop(mainActivityActivity, 8));
        TextView previewButton = Ui.button(mainActivityActivity, "Mostrar comprobante", false, 46.0f);
        Ui.iconText(previewButton, "\uf06e", "Mostrar comprobante");
        previewButton.setContentDescription("mostrar_comprobante");
        previewButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SalesScreen.this.showReceiptPreview(saleGroup);
            }
        });
        linearLayoutColumn.addView(previewButton, marginTop(mainActivityActivity, 8));
        LinearLayout shareRow = Ui.row(mainActivityActivity);
        TextView whatsappButton = Ui.button(mainActivityActivity, "WhatsApp", false, 44.0f);
        whatsappButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SalesScreen.this.promptWhatsAppShare(saleGroup);
            }
        });
        TextView emailButton = Ui.button(mainActivityActivity, "Correo", false, 44.0f);
        emailButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SalesScreen.this.shareReceiptPdf(saleGroup, "email");
            }
        });
        LinearLayout.LayoutParams waLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        waLp.rightMargin = Ui.dp(mainActivityActivity, 5.0f);
        shareRow.addView(whatsappButton, waLp);
        LinearLayout.LayoutParams mailLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        mailLp.leftMargin = Ui.dp(mainActivityActivity, 5.0f);
        shareRow.addView(emailButton, mailLp);
        linearLayoutColumn.addView(shareRow, marginTop(mainActivityActivity, 8));
        TextView textViewButton = Ui.button(mainActivityActivity, "Anular venta", false, 46.0f);
        textViewButton.setTextColor(Ui.RED);
        textViewButton.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SalesScreen.this.confirmDeleteGroup(saleGroup);
            }
        });
        linearLayoutColumn.addView(textViewButton, marginTop(mainActivityActivity, 16));
        ScrollView scrollView = new ScrollView(mainActivityActivity);
        scrollView.addView(linearLayoutColumn);
        this.currentSaleDetailDialog = Ui.builder(mainActivityActivity).setTitle("Detalle de la venta").setView(scrollView).setFooterText(Ui.boldSuffix("Venta Realizada Por: ", saleGroup.sellerName())).setNegativeButton("Cerrar", (DialogInterface.OnClickListener) null).create();
        this.currentSaleDetailDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                SalesScreen.this.currentSaleDetailDialog = null;
            }
        });
        this.currentSaleDetailDialog.show();
    }

    private void showReceiptPreview(final Db.SaleGroup saleGroup) {
        try {
            final MainActivity a = activity();
            Db db = Db.get(a);
            String business = db.business();
            if (business == null || business.trim().isEmpty()) {
                business = "Mi negocio";
            }
            int layout = db.receiptLayout();
            final String[] copyLabels;
            if (layout == 1) {
                copyLabels = new String[]{"Copia cliente", "Copia negocio"};
            } else if (layout == 2) {
                copyLabels = new String[]{"", ""};
            } else {
                copyLabels = new String[]{""};
            }
            LinearLayout container = Ui.column(a);
            container.setPadding(Ui.dp(a, 10.0f), Ui.dp(a, 6.0f), Ui.dp(a, 10.0f), Ui.dp(a, 6.0f));
            container.addView(Ui.tv(a, "Comprobante listo para imprimir o guardar. Desliza para ver todas las copias.", 11.0f, Ui.DIM, false));
            LinearLayout stack = Ui.column(a);
            stack.setPadding(0, Ui.dp(a, 4.0f), 0, Ui.dp(a, 6.0f));
            for (int i = 0; i < copyLabels.length; i++) {
                if (i > 0) {
                    View gap = new View(a);
                    stack.addView(gap, new LinearLayout.LayoutParams(-1, Ui.dp(a, 10.0f)));
                }
                stack.addView(buildReceiptPreviewTicket(a, db, saleGroup, business.trim(), copyLabels[i]),
                        new LinearLayout.LayoutParams(-1, -2));
            }
            ScrollView scroll = new ScrollView(a);
            scroll.setFillViewport(false);
            scroll.addView(stack);
            int previewHeight = Math.max(Ui.dp(a, 260.0f), (int) (a.getResources().getDisplayMetrics().heightPixels * 0.58f));
            container.addView(scroll, new LinearLayout.LayoutParams(-1, previewHeight));
            Modal preview = Ui.builder(a).setTitle("Comprobante de venta").setView(container)
                    .setNegativeButton("Cerrar", (DialogInterface.OnClickListener) null).create();
            preview.show();
        } catch (Exception e) {
            Ui.toast(activity(), "No se pudo mostrar el comprobante");
        }
    }

    /** Vista previa nativa del comprobante (sin WebView para evitar cierres en equipos antiguos). */
    private LinearLayout buildReceiptPreviewTicket(MainActivity a, Db db, Db.SaleGroup sg, String business, String copyLabel) {
        LinearLayout ticket = Ui.card(a);
        ticket.setPadding(Ui.dp(a, 14.0f), Ui.dp(a, 14.0f), Ui.dp(a, 14.0f), Ui.dp(a, 14.0f));
        TextView shop = Ui.tv(a, business, 16.0f, Ui.TEXT, true);
        shop.setGravity(Gravity.CENTER_HORIZONTAL);
        ticket.addView(shop);
        addReceiptPreviewContact(a, ticket, "Dirección", db.address());
        addReceiptPreviewContact(a, ticket, "Tel.", db.phone());
        addReceiptPreviewContact(a, ticket, "Correo", db.email());
        addReceiptPreviewContact(a, ticket, "WhatsApp", db.whatsapp());
        addReceiptPreviewDivider(a, ticket);
        TextView doc = Ui.tv(a, "COMPROBANTE DE VENTA", 12.5f, Ui.TEXT, true);
        doc.setGravity(Gravity.CENTER_HORIZONTAL);
        ticket.addView(doc, previewTop(a, 8));
        if (copyLabel != null && !copyLabel.trim().isEmpty()) {
            TextView copy = Ui.tv(a, copyLabel.trim(), 10.5f, Ui.DIM, true);
            copy.setGravity(Gravity.CENTER_HORIZONTAL);
            ticket.addView(copy, previewTop(a, 3));
        }
        addReceiptPreviewDivider(a, ticket);
        addReceiptPreviewRow(a, ticket, "Folio", "#" + sg.groupId);
        addReceiptPreviewRow(a, ticket, "Fecha", receiptDate(sg));
        addReceiptPreviewRow(a, ticket, "Hora", receiptTime(sg));
        addReceiptPreviewRow(a, ticket, "Artículos", sg.lines.size() + " · " + Ui.qty(sg.units()) + " uds.");
        addReceiptPreviewDivider(a, ticket);
        for (Db.Sale s : sg.lines) {
            TextView line = Ui.tv(a, Ui.qty(s.qty) + " x " + (s.productName == null ? "" : s.productName), 11.5f, Ui.TEXT, false);
            ticket.addView(line, previewTop(a, 5));
            LinearLayout row = Ui.row(a);
            row.addView(Ui.tv(a, "@ " + Ui.money(a, s.unitPrice) + " c/u", 10.0f, Ui.DIM, false), new LinearLayout.LayoutParams(0, -2, 1.0f));
            row.addView(Ui.tv(a, Ui.money(a, s.subtotal()), 11.5f, Ui.TEXT, true));
            ticket.addView(row, previewTop(a, 1));
        }
        addReceiptPreviewDivider(a, ticket);
        addReceiptPreviewRow(a, ticket, "Subtotal", Ui.money(a, sg.subtotal));
        if (sg.hasAdjustments()) {
            if (sg.discount > 0.005d) addReceiptPreviewRow(a, ticket, "Descuento", "-" + Ui.money(a, sg.discount));
            if (sg.tax > 0.005d) addReceiptPreviewRow(a, ticket, "Impuesto", Ui.money(a, sg.tax));
            if (sg.tip > 0.005d) addReceiptPreviewRow(a, ticket, "Propina", Ui.money(a, sg.tip));
            if (Math.abs(sg.rounding) > 0.005d) {
                addReceiptPreviewRow(a, ticket, "Redondeo", (sg.rounding < 0 ? "-" : "+") + Ui.money(a, Math.abs(sg.rounding)));
            }
        }
        addReceiptPreviewDivider(a, ticket);
        LinearLayout totalRow = Ui.row(a);
        totalRow.addView(Ui.tv(a, "TOTAL", 14.0f, Ui.TEXT, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        totalRow.addView(Ui.tv(a, Ui.money(a, sg.total), 14.0f, Ui.TEXT, true));
        ticket.addView(totalRow, previewTop(a, 8));
        addReceiptPreviewDivider(a, ticket);
        ticket.addView(Ui.tv(a, "Venta Realizada Por: " + sg.sellerName(), 11.5f, Ui.TEXT, false), previewTop(a, 6));
        addReceiptPreviewRow(a, ticket, "Pago", Db.paymentLabel(sg.payment));
        if ("fiado".equals(Db.normalizePaymentKey(sg.payment))) {
            addReceiptPreviewRow(a, ticket, "Estado", "Fiado");
        }
        if (sg.debtId > 0) {
            Db.Debt debt = db.debt(sg.debtId);
            if (debt != null) {
                addReceiptPreviewDivider(a, ticket);
                addReceiptPreviewRow(a, ticket, "Cliente", debt.customerName == null || debt.customerName.trim().isEmpty() ? "Cliente" : debt.customerName.trim());
                boolean paid = debt.paid >= debt.amount - 0.005d;
                addReceiptPreviewRow(a, ticket, "Estado", paid ? "Pagada" : "Pendiente");
                if (!paid) addReceiptPreviewRow(a, ticket, "Saldo pendiente", Ui.money(a, debt.balance()));
                if (debt.dueDate != null && !debt.dueDate.trim().isEmpty()) {
                    addReceiptPreviewRow(a, ticket, "Vence", Ui.prettyShortDate(debt.dueDate));
                }
            }
        }
        addReceiptPreviewDivider(a, ticket);
        TextView thanks = Ui.tv(a, "¡Gracias por su compra!", 12.0f, Ui.TEXT, true);
        thanks.setGravity(Gravity.CENTER_HORIZONTAL);
        ticket.addView(thanks, previewTop(a, 8));
        TextView note = Ui.tv(a, "Conserve este recibo para cualquier aclaración o cambio.", 10.0f, Ui.DIM, false);
        note.setGravity(Gravity.CENTER_HORIZONTAL);
        ticket.addView(note, previewTop(a, 3));
        return ticket;
    }

    private void addReceiptPreviewContact(MainActivity a, LinearLayout parent, String label, String value) {
        if (value == null || value.trim().isEmpty()) {
            return;
        }
        TextView tv = Ui.tv(a, label + ": " + value.trim(), 10.5f, Ui.DIM, false);
        tv.setGravity(Gravity.CENTER_HORIZONTAL);
        parent.addView(tv, previewTop(a, 2));
    }

    private void addReceiptPreviewRow(MainActivity a, LinearLayout parent, String label, String value) {
        LinearLayout row = Ui.row(a);
        row.setPadding(0, Ui.dp(a, 3.0f), 0, Ui.dp(a, 3.0f));
        row.addView(Ui.tv(a, label, 11.5f, Ui.DIM, false), new LinearLayout.LayoutParams(0, -2, 1.0f));
        row.addView(Ui.tv(a, value == null ? "" : value, 11.5f, Ui.TEXT, true));
        parent.addView(row);
    }

    private void addReceiptPreviewDivider(MainActivity a, LinearLayout parent) {
        View divider = Ui.divider(a);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Ui.dp(a, 1.0f));
        lp.topMargin = Ui.dp(a, 7.0f);
        lp.bottomMargin = Ui.dp(a, 7.0f);
        parent.addView(divider, lp);
    }

    private LinearLayout.LayoutParams previewTop(MainActivity a, int dp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = Ui.dp(a, dp);
        return lp;
    }

    private void buildCart() {
        MainActivity mainActivityActivity = activity();
        final Db db = Db.get(mainActivityActivity);
        LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
        TextView textViewTv = Ui.faIcon(mainActivityActivity, "\uf060", -1, 18.0f);
        textViewTv.setContentDescription("volver");
        textViewTv.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 12.0f, 587202559));
        textViewTv.setClickable(true);
        textViewTv.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SalesScreen.this.mode = 0;
                SalesScreen.this.refresh();
            }
        });
        linearLayoutRow.addView(textViewTv, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 42.0f), Ui.dp(mainActivityActivity, 42.0f)));
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.addView(Ui.tv(mainActivityActivity, "Nueva venta", 18.0f, Ui.TEXT, true));
        TextView textViewTv2 = Ui.tv(mainActivityActivity, "", 11.0f, Ui.DIM, false);
        this.mCount = textViewTv2;
        linearLayoutColumn.addView(textViewTv2);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = Ui.dp(mainActivityActivity, 12.0f);
        linearLayoutRow.addView(linearLayoutColumn, layoutParams);
        TextView textViewTv3 = Ui.tv(mainActivityActivity, "Vaciar", 13.0f, Ui.RED, true);
        Ui.iconText(textViewTv3, "\uf51a", "Vaciar");
        textViewTv3.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 10.0f));
        textViewTv3.setClickable(true);
        textViewTv3.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (SalesScreen.this.cart.isEmpty()) {
                    return;
                }
                SalesScreen.this.cart.clear();
                SalesScreen.this.refresh();
            }
        });
        linearLayoutRow.addView(textViewTv3);
        addView(linearLayoutRow);
        EditText editTextInput = Ui.input(mainActivityActivity, "Buscar producto para agregar", this.cartQuery);
        editTextInput.setContentDescription("buscar_producto");
        Drawable drawable = mainActivityActivity.getResources().getDrawable(R.drawable.ic_search);
        drawable.setColorFilter(Ui.DIM, PorterDuff.Mode.SRC_IN);
        editTextInput.setCompoundDrawablesWithIntrinsicBounds(drawable, (Drawable) null, (Drawable) null, (Drawable) null);
        editTextInput.setCompoundDrawablePadding(Ui.dp(mainActivityActivity, 10.0f));
        LinearLayout searchRow = Ui.row(mainActivityActivity);
        searchRow.addView(editTextInput, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final TextView clearSearch = Ui.faIcon(mainActivityActivity, "\uf00d", Ui.DIM, 14.0f);
        clearSearch.setContentDescription("limpiar_filtro");
        clearSearch.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f));
        clearSearch.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
        clearSearch.setClickable(true);
        clearSearch.setVisibility(editTextInput.getText().length() > 0 ? View.VISIBLE : View.GONE);
        clearSearch.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.8b
            @Override
            public void onClick(View view) {
                editTextInput.setText("");
            }
        });
        searchRow.addView(clearSearch, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 38.0f), Ui.dp(mainActivityActivity, 38.0f)));
        TextView scanButton = Ui.faIcon(mainActivityActivity, "\uf02a", Ui.DIM, 14.0f);
        scanButton.setContentDescription("escanear_codigo");
        scanButton.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f));
        scanButton.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
        scanButton.setClickable(true);
        scanButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                activity().requestCamera(new Runnable() {
                    @Override
                    public void run() {
                        new com.google.zxing.integration.android.IntentIntegrator(activity()).initiateScan();
                    }
                });
            }
        });
        searchRow.addView(scanButton, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 38.0f), Ui.dp(mainActivityActivity, 38.0f)));
        editTextInput.addTextChangedListener(new TextWatcher() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.8
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                SalesScreen.this.cartQuery = editable.toString();
                clearSearch.setVisibility(editable.length() > 0 ? View.VISIBLE : View.GONE);
                SalesScreen salesScreen = SalesScreen.this;
                salesScreen.refreshGrid(db.products(salesScreen.cartQuery, false));
            }
        });
        addView(searchRow, marginTop(mainActivityActivity, 10));
        ScrollView scrollView = new ScrollView(mainActivityActivity);
        this.cartScrollView = scrollView;
        scrollView.setFillViewport(false);
        scrollView.setClipToPadding(false);
        LinearLayout linearLayoutColumn2 = Ui.column(mainActivityActivity);
        linearLayoutColumn2.setPadding(0, 0, 0, Ui.dp(mainActivityActivity, 12.0f));
        LinearLayout linearLayoutColumn3 = Ui.column(mainActivityActivity);
        this.cartBox = linearLayoutColumn3;
        linearLayoutColumn2.addView(linearLayoutColumn3, marginTop(mainActivityActivity, 12));
        LinearLayout linearLayoutRow2 = Ui.row(mainActivityActivity);
        linearLayoutRow2.addView(Ui.section(mainActivityActivity, "Productos"), new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewTv4 = Ui.tv(mainActivityActivity, "Nuevo", 11.0f, Ui.ACCENT, true);
        Ui.iconText(textViewTv4, "\uf067", "Nuevo");
        textViewTv4.setPadding(Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 4.0f), Ui.dp(mainActivityActivity, 4.0f), Ui.dp(mainActivityActivity, 4.0f));
        textViewTv4.setClickable(true);
        textViewTv4.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.9
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SalesScreen.this.activity().newProduct();
            }
        });
        linearLayoutRow2.addView(textViewTv4);
        linearLayoutColumn2.addView(linearLayoutRow2, marginTop(mainActivityActivity, 18));
        LinearLayout linearLayoutColumn4 = Ui.column(mainActivityActivity);
        this.gridBox = linearLayoutColumn4;
        linearLayoutColumn2.addView(linearLayoutColumn4, marginTop(mainActivityActivity, 8));
        scrollView.addView(linearLayoutColumn2);
        addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        View view = new View(mainActivityActivity);
        view.setBackgroundColor(Ui.LINE);
        addView(view, new LinearLayout.LayoutParams(-1, Ui.dp(mainActivityActivity, 1.0f)));
        LinearLayout linearLayoutRow3 = Ui.row(mainActivityActivity);
        linearLayoutRow3.setPadding(0, Ui.dp(mainActivityActivity, 10.0f), 0, Ui.dp(mainActivityActivity, 12.0f));
        LinearLayout linearLayoutColumn5 = Ui.column(mainActivityActivity);
        linearLayoutColumn5.addView(Ui.tv(mainActivityActivity, "TOTAL", 10.0f, Ui.DIM, true));
        TextView textViewTv5 = Ui.tv(mainActivityActivity, Ui.money(mainActivityActivity, 0.0d), 22.0f, Ui.TEXT, true);
        this.mTotal = textViewTv5;
        linearLayoutColumn5.addView(textViewTv5);
        linearLayoutRow3.addView(linearLayoutColumn5, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewButton = Ui.button(mainActivityActivity, "Cobrar", true, 52.0f);
        this.mCheckout = textViewButton;
        textViewButton.setPadding(Ui.dp(mainActivityActivity, 26.0f), 0, Ui.dp(mainActivityActivity, 26.0f), 0);
        this.mCheckout.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                SalesScreen.this.checkoutDialog();
            }
        });
        linearLayoutRow3.addView(this.mCheckout);
        addView(linearLayoutRow3);
        refreshCart();
        refreshGrid(db.products(this.cartQuery, false));
        updateBottom();
    }

    private void refreshCart() {
        if (this.cartBox == null) {
            return;
        }
        MainActivity mainActivityActivity = activity();
        this.cartBox.removeAllViews();
        LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
        linearLayoutRow.addView(Ui.section(mainActivityActivity, "Carrito"), new LinearLayout.LayoutParams(0, -2, 1.0f));
        if (!this.cart.isEmpty()) {
            linearLayoutRow.addView(Ui.pill(mainActivityActivity, this.cart.size() + (this.cart.size() == MODE_CART ? " producto" : " productos"), Ui.ACCENT));
        }
        this.cartBox.addView(linearLayoutRow);
        if (this.cart.isEmpty()) {
            LinearLayout linearLayoutCard = Ui.card(mainActivityActivity);
            linearLayoutCard.addView(Ui.tv(mainActivityActivity, "El carrito está vacío", 14.0f, Ui.DIM, true));
            linearLayoutCard.addView(Ui.tv(mainActivityActivity, "Toca un producto de abajo para agregarlo. El precio se toma del producto o de su categoría.", 11.0f, Ui.DIM, false), marginTop(mainActivityActivity, 3));
            this.cartBox.addView(linearLayoutCard, marginTop(mainActivityActivity, 7));
            return;
        }
        for (int i = 0; i < this.cart.size(); i += MODE_CART) {
            this.cartBox.addView(cartRow(this.cart.get(i)), marginTop(mainActivityActivity, 7));
        }
        TextView textViewTv = Ui.tv(mainActivityActivity, "Vaciar carrito", 11.0f, Ui.RED, true);
        Ui.iconText(textViewTv, "\uf51a", "Vaciar carrito");
        textViewTv.setPadding(Ui.dp(mainActivityActivity, 4.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 4.0f), Ui.dp(mainActivityActivity, 4.0f));
        textViewTv.setClickable(true);
        textViewTv.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.11
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SalesScreen.this.cart.clear();
                SalesScreen.this.refresh();
            }
        });
        this.cartBox.addView(textViewTv);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshGrid(List<Db.Product> list) {
        if (this.gridBox == null) {
            return;
        }
        MainActivity mainActivityActivity = activity();
        this.gridBox.removeAllViews();
        this.badges.clear();
        if (list.isEmpty()) {
            LinearLayout linearLayoutCard = Ui.card(mainActivityActivity);
            linearLayoutCard.addView(Ui.tv(mainActivityActivity, this.cartQuery.trim().isEmpty() ? "No hay productos" : "Sin resultados", 14.0f, Ui.DIM, true));
            linearLayoutCard.addView(Ui.tv(mainActivityActivity, this.cartQuery.trim().isEmpty() ? "Crea un producto para empezar a vender." : "Prueba con otro nombre o categoría.", 11.0f, Ui.DIM, false), marginTop(mainActivityActivity, 3));
            this.gridBox.addView(linearLayoutCard);
            return;
        }
        String key = this.cartQuery == null ? "" : this.cartQuery;
        if (!key.equals(this.gridKey)) {
            this.gridKey = key;
            this.productPage = 0;
        }
        this.gridProducts = list;
        int total = list.size();
        int totalPages = Math.max(1, (total + PRODUCT_PAGE_SIZE - 1) / PRODUCT_PAGE_SIZE);
        if (this.productPage >= totalPages) {
            this.productPage = totalPages - 1;
        }
        if (this.productPage < 0) {
            this.productPage = 0;
        }
        Ui.PageListener productPageListener = new Ui.PageListener() {
            @Override
            public void onPageSelected(int newPage) {
                SalesScreen.this.productPage = newPage;
                SalesScreen.this.refreshGrid(SalesScreen.this.gridProducts);
                final ScrollView sv = SalesScreen.this.cartScrollView;
                if (sv != null) {
                    sv.post(new Runnable() {
                        @Override
                        public void run() {
                            sv.smoothScrollTo(0, SalesScreen.this.gridBox != null ? SalesScreen.this.gridBox.getTop() : 0);
                        }
                    });
                }
            }
        };
        View topPager = Ui.pager(mainActivityActivity, this.productPage, total, PRODUCT_PAGE_SIZE, productPageListener);
        if (topPager != null) {
            this.gridBox.addView(topPager);
        }
        int start = this.productPage * PRODUCT_PAGE_SIZE;
        int end = Math.min(total, start + PRODUCT_PAGE_SIZE);
        int i = start;
        while (i < end) {
            LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
            linearLayoutRow.addView(productCard(list.get(i)), weight(mainActivityActivity, 1.0f, 0, 5));
            int i2 = i + MODE_CART;
            if (i2 < end) {
                linearLayoutRow.addView(productCard(list.get(i2)), weight(mainActivityActivity, 1.0f, 5, 0));
            } else {
                linearLayoutRow.addView(new View(mainActivityActivity), weight(mainActivityActivity, 1.0f, 5, 0));
            }
            this.gridBox.addView(linearLayoutRow, marginTop(mainActivityActivity, i == start ? (topPager != null ? 8 : 0) : 8));
            i += 2;
        }
        View bottomPager = Ui.pager(mainActivityActivity, this.productPage, total, PRODUCT_PAGE_SIZE, productPageListener);
        if (bottomPager != null) {
            this.gridBox.addView(bottomPager, marginTop(mainActivityActivity, 8));
        }
        updateBadges();
    }

    private View productCard(final Db.Product product) {
        MainActivity mainActivityActivity = activity();
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setBackground(Ui.rippleOutline(mainActivityActivity, Ui.CARD, Ui.HAIR, 14.0f, 352321535));
        linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 10.0f));
        android.widget.ImageView saleThumb = new android.widget.ImageView(mainActivityActivity);
        saleThumb.setContentDescription("venta_imagen_" + product.id);
        saleThumb.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
        saleThumb.setVisibility(View.GONE);
        ProductImages.show(mainActivityActivity, saleThumb, product.imagePath);
        LinearLayout.LayoutParams saleThumbLp = new LinearLayout.LayoutParams(-1, Ui.dp(mainActivityActivity, 84.0f));
        saleThumbLp.bottomMargin = Ui.dp(mainActivityActivity, 8.0f);
        linearLayoutColumn.addView(saleThumb, saleThumbLp);
        linearLayoutColumn.setClickable(true);
        LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
        TextView textViewTv = Ui.tv(mainActivityActivity, product.name, 13.0f, Ui.TEXT, true);
        textViewTv.setMaxLines(2);
        textViewTv.setEllipsize(TextUtils.TruncateAt.END);
        linearLayoutRow.addView(textViewTv, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewTv2 = Ui.tv(mainActivityActivity, "0", 10.0f, Ui.ON_DARK, true);
        textViewTv2.setGravity(17);
        textViewTv2.setBackground(Ui.bg(mainActivityActivity, Ui.ACCENT, 9.0f));
        textViewTv2.setMinWidth(Ui.dp(mainActivityActivity, 20.0f));
        textViewTv2.setPadding(Ui.dp(mainActivityActivity, 5.0f), Ui.dp(mainActivityActivity, 1.0f), Ui.dp(mainActivityActivity, 5.0f), Ui.dp(mainActivityActivity, 1.0f));
        textViewTv2.setVisibility(8);
        this.badges.put(Long.valueOf(product.id), textViewTv2);
        linearLayoutRow.addView(textViewTv2);
        linearLayoutColumn.addView(linearLayoutRow);
        linearLayoutColumn.addView(Ui.tv(mainActivityActivity, ((product.category == null || product.category.trim().isEmpty()) ? "General" : product.category) + "  -  stock " + Ui.qty(product.stock), 9.5f, Ui.DIM, false), marginTop(mainActivityActivity, 3));
        LinearLayout linearLayoutRow2 = Ui.row(mainActivityActivity);
        linearLayoutRow2.setPadding(0, Ui.dp(mainActivityActivity, 7.0f), 0, 0);
        linearLayoutRow2.addView(Ui.tv(mainActivityActivity, Ui.money(mainActivityActivity, defaultPrice(product)), 14.0f, Ui.ACCENT, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewTv3 = Ui.faIcon(mainActivityActivity, "\uf067", Ui.ON_DARK, 16.0f);
        textViewTv3.setContentDescription("agregar_" + product.id);
        textViewTv3.setBackground(Ui.ripple(mainActivityActivity, Ui.ACCENT, 9.0f, 1157627903));
        textViewTv3.setClickable(true);
        linearLayoutRow2.addView(textViewTv3, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 28.0f), Ui.dp(mainActivityActivity, 28.0f)));
        linearLayoutColumn.addView(linearLayoutRow2);
        View.OnClickListener onClickListener = new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.12
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SalesScreen.this.addLine(product);
            }
        };
        linearLayoutColumn.setOnClickListener(onClickListener);
        textViewTv3.setOnClickListener(onClickListener);
        return linearLayoutColumn;
    }

    private LinearLayout cartRow(final CartLine cartLine) {
        MainActivity mainActivityActivity = activity();
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setBackground(Ui.stroke(mainActivityActivity, Ui.CARD, Ui.HAIR, 14.0f, 1.0f));
        linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 10.0f));
        final TextView textViewTv = Ui.tv(mainActivityActivity, Ui.money(mainActivityActivity, Db.round2(cartLine.qty * cartLine.price)), 14.0f, Ui.TEXT, true);
        LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
        TextView textViewTv2 = Ui.tv(mainActivityActivity, cartLine.product.name, 14.0f, Ui.TEXT, true);
        textViewTv2.setSingleLine(true);
        textViewTv2.setEllipsize(TextUtils.TruncateAt.END);
        linearLayoutRow.addView(textViewTv2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutRow.addView(textViewTv);
        TextView textViewTv3 = Ui.tv(mainActivityActivity, "x", 15.0f, Ui.DIM, true);
        textViewTv3.setGravity(17);
        textViewTv3.setBackground(Ui.ripple(mainActivityActivity, 0, 10.0f, 587202559));
        textViewTv3.setClickable(true);
        textViewTv3.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.13
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SalesScreen.this.cart.remove(cartLine);
                SalesScreen.this.refresh();
            }
        });
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 32.0f), Ui.dp(mainActivityActivity, 32.0f));
        layoutParams.leftMargin = Ui.dp(mainActivityActivity, 4.0f);
        linearLayoutRow.addView(textViewTv3, layoutParams);
        linearLayoutColumn.addView(linearLayoutRow);
        LinearLayout linearLayoutRow2 = Ui.row(mainActivityActivity);
        linearLayoutRow2.setPadding(0, Ui.dp(mainActivityActivity, 8.0f), 0, 0);
        TextView textViewStepButton = stepButton("-");
        TextView textViewStepButton2 = stepButton("+");
        final EditText editText = new EditText(mainActivityActivity);
        editText.setText(Ui.qty(cartLine.qty));
        editText.setTextSize(2, 14.0f);
        editText.setTextColor(Ui.TEXT);
        editText.setGravity(17);
        editText.setBackground(Ui.bg(mainActivityActivity, 0, 10.0f));
        editText.setSingleLine(true);
        editText.setSelectAllOnFocus(true);
        editText.setInputType(8194);
        editText.setContentDescription("cantidad_" + cartLine.product.id);
        textViewStepButton.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.14
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                CartLine cartLine2 = cartLine;
                cartLine2.qty = Math.max(1.0d, cartLine2.qty - 1.0d);
                editText.setText(Ui.qty(cartLine.qty));
                EditText editText2 = editText;
                editText2.setSelection(editText2.getText().length());
                SalesScreen.this.updateLineTotal(cartLine, textViewTv);
            }
        });
        textViewStepButton2.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.15
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                cartLine.qty += 1.0d;
                editText.setText(Ui.qty(cartLine.qty));
                EditText editText2 = editText;
                editText2.setSelection(editText2.getText().length());
                SalesScreen.this.updateLineTotal(cartLine, textViewTv);
            }
        });
        linearLayoutRow2.addView(textViewStepButton, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 32.0f), Ui.dp(mainActivityActivity, 36.0f)));
        linearLayoutRow2.addView(editText, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 44.0f), Ui.dp(mainActivityActivity, 36.0f)));
        linearLayoutRow2.addView(textViewStepButton2, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 32.0f), Ui.dp(mainActivityActivity, 36.0f)));
        TextView textViewTv4 = Ui.tv(mainActivityActivity, Db.get(mainActivityActivity).currency(), 14.0f, Ui.DIM, true);
        textViewTv4.setGravity(17);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, Ui.dp(mainActivityActivity, 36.0f));
        layoutParams2.leftMargin = Ui.dp(mainActivityActivity, 10.0f);
        layoutParams2.rightMargin = Ui.dp(mainActivityActivity, 2.0f);
        linearLayoutRow2.addView(textViewTv4, layoutParams2);
        final EditText editText2 = new EditText(mainActivityActivity);
        editText2.setText(Ui.num(cartLine.price));
        editText2.setHint("0");
        editText2.setHintTextColor(Ui.DIM);
        editText2.setTextSize(2, 15.0f);
        editText2.setTextColor(Ui.TEXT);
        editText2.setGravity(16);
        editText2.setBackground(Ui.bg(mainActivityActivity, Ui.CARD2, 10.0f));
        editText2.setPadding(Ui.dp(mainActivityActivity, 10.0f), 0, Ui.dp(mainActivityActivity, 10.0f), 0);
        editText2.setSingleLine(true);
        editText2.setSelectAllOnFocus(true);
        editText2.setInputType(8194);
        editText2.setContentDescription("precio_" + cartLine.product.id);
        linearLayoutRow2.addView(editText2, new LinearLayout.LayoutParams(0, Ui.dp(mainActivityActivity, 36.0f), 1.0f));
        linearLayoutColumn.addView(linearLayoutRow2);
        LinearLayout linearLayoutRow3 = Ui.row(mainActivityActivity);
        linearLayoutRow3.setPadding(0, Ui.dp(mainActivityActivity, 7.0f), 0, 0);
        linearLayoutRow3.addView(Ui.tv(mainActivityActivity, "stock " + Ui.qty(cartLine.product.stock), 10.0f, Ui.DIM, false));
        final double dDefaultPrice = defaultPrice(cartLine.product);
        if (dDefaultPrice > 0.0d && Math.abs(dDefaultPrice - cartLine.price) > 0.005d) {
            TextView textViewTv5 = Ui.tv(mainActivityActivity, "usar " + Ui.money(mainActivityActivity, dDefaultPrice), 10.0f, Ui.ACCENT, true);
            Ui.iconText(textViewTv5, "\uf02b", "usar " + Ui.money(mainActivityActivity, dDefaultPrice));
            textViewTv5.setBackground(Ui.ripple(mainActivityActivity, Ui.accentTint(0x1F), 8.0f, 587202559));
            textViewTv5.setPadding(Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 4.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 4.0f));
            textViewTv5.setClickable(true);
            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-2, -2);
            layoutParams3.leftMargin = Ui.dp(mainActivityActivity, 10.0f);
            textViewTv5.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.16
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    cartLine.price = dDefaultPrice;
                    editText2.setText(Ui.num(dDefaultPrice));
                    EditText editText3 = editText2;
                    editText3.setSelection(editText3.getText().length());
                    SalesScreen.this.updateLineTotal(cartLine, textViewTv);
                }
            });
            linearLayoutRow3.addView(textViewTv5, layoutParams3);
        }
        linearLayoutColumn.addView(linearLayoutRow3);
        editText.addTextChangedListener(new TextWatcher() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.17
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                cartLine.qty = Math.max(0.0d, Ui.parse(editable.toString()));
                SalesScreen.this.updateLineTotal(cartLine, textViewTv);
            }
        });
        editText2.addTextChangedListener(new TextWatcher() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.18
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                cartLine.price = Math.max(0.0d, Ui.parse(editable.toString()));
                SalesScreen.this.updateLineTotal(cartLine, textViewTv);
            }
        });
        return linearLayoutColumn;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateLineTotal(CartLine cartLine, TextView textView) {
        textView.setText(Ui.money(activity(), Db.round2(cartLine.qty * cartLine.price)));
        updateBottom();
        updateBadges();
    }

    private void updateBottom() {
        TextView textView = this.mTotal;
        if (textView != null) {
            textView.setText(Ui.money(activity(), cartTotal()));
        }
        if (this.mCount != null) {
            if (this.cart.isEmpty()) {
                this.mCount.setText("Toca un producto para agregarlo");
            } else {
                this.mCount.setText(this.cart.size() + (this.cart.size() == MODE_CART ? " producto  -  " : " productos  -  ") + Ui.qty(cartUnits()) + (cartUnits() == 1.0d ? " unidad" : " unidades"));
            }
        }
        TextView textView2 = this.mCheckout;
        if (textView2 != null) {
            textView2.setText(this.cart.isEmpty() ? "Cobrar" : "Cobrar " + Ui.money(activity(), cartTotal()));
            Ui.applyButtonIcon(textView2);
            this.mCheckout.setAlpha(this.cart.isEmpty() ? 0.55f : 1.0f);
        }
    }

    private void updateBadges() {
        for (Map.Entry<Long, TextView> entry : this.badges.entrySet()) {
            long jLongValue = entry.getKey().longValue();
            double d = 0.0d;
            for (CartLine cartLine : this.cart) {
                if (cartLine.product.id == jLongValue) {
                    d += cartLine.qty;
                }
            }
            TextView value = entry.getValue();
            if (d > 0.0d) {
                value.setText(Ui.qty(d));
                value.setVisibility(0);
            } else {
                value.setVisibility(8);
            }
        }
    }

    private TextView stepButton(String str) {
        MainActivity mainActivityActivity = activity();
        TextView textViewTv = Ui.tv(mainActivityActivity, str, 20.0f, Ui.TEXT, true);
        textViewTv.setGravity(17);
        textViewTv.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
        textViewTv.setClickable(true);
        return textViewTv;
    }

    private double defaultPrice(Db.Product product) {
        if (product == null) {
            return 0.0d;
        }
        Db.Category category = Db.get(activity()).category(product.category);
        return (category == null || category.price <= 0.0d) ? product.price : category.price;
    }

    private double cartTotal() {
        double d = 0.0d;
        for (CartLine cartLine : this.cart) {
            d += Db.round2(cartLine.qty * cartLine.price);
        }
        return Db.round2(d);
    }

    private double cartUnits() {
        Iterator<CartLine> it = this.cart.iterator();
        double d = 0.0d;
        while (it.hasNext()) {
            d += it.next().qty;
        }
        return d;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addLine(Db.Product product) {
        CartLine next;
        Iterator<CartLine> it = this.cart.iterator();
        do {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
        } while (next.product.id != product.id);
        if (next != null) {
            next.qty += 1.0d;
        } else {
            CartLine cartLine = new CartLine();
            cartLine.product = product;
            cartLine.qty = 1.0d;
            cartLine.price = defaultPrice(product);
            this.cart.add(cartLine);
        }
        refreshCart();
        updateBottom();
        updateBadges();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkoutDialog() {
        final MainActivity a = activity();
        if (Db.get(a).openSessionForDate(Db.today()) == null) {
            Db.CashSession otra = Db.get(a).openSession();
            String extra = otra != null
                    ? "Hay una caja abierta del " + otra.date + ". Ciérrala en la pestaña Caja y abre la caja de hoy para poder vender."
                    : "";
            CashClosedNoticeDialog.show(a, extra, new Runnable() {
                @Override
                public void run() {
                    SalesScreen.this.activity().show(1);
                }
            });
            return;
        }
        if (this.cart.isEmpty()) {
            Ui.toast(a, "El carrito está vacío");
            return;
        }
        for (CartLine cartLine : this.cart) {
            if (cartLine.qty <= 0.0d) {
                Ui.toast(a, "La cantidad de " + cartLine.product.name + " debe ser mayor que 0");
                return;
            }
        }
        final double dCartTotal = cartTotal();
        if (dCartTotal <= 0.0d) {
            Ui.toast(a, "Escribe el precio de venta de los productos");
            return;
        }
        final String[] strArr = {"efectivo"};
        final long[] jArr = {0};
        LinearLayout linearLayoutColumn = Ui.column(a);
        linearLayoutColumn.setPadding(Ui.dp(a, 20.0f), Ui.dp(a, 4.0f), Ui.dp(a, 20.0f), 0);
        LinearLayout linearLayoutCard = Ui.card(a);
        for (CartLine cartLine2 : this.cart) {
            LinearLayout linearLayoutRow = Ui.row(a);
            TextView textViewTv = Ui.tv(a, Ui.qty(cartLine2.qty) + " x " + cartLine2.product.name, 12.0f, Ui.DIM, false);
            textViewTv.setSingleLine(true);
            textViewTv.setEllipsize(TextUtils.TruncateAt.END);
            linearLayoutRow.addView(textViewTv, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayoutRow.addView(Ui.tv(a, Ui.money(a, Db.round2(cartLine2.qty * cartLine2.price)), 12.0f, Ui.TEXT, true));
            linearLayoutCard.addView(linearLayoutRow, marginTop(a, 4));
        }
        View viewDivider = Ui.divider(a);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, Ui.dp(a, 1.0f));
        layoutParams.topMargin = Ui.dp(a, 9.0f);
        linearLayoutCard.addView(viewDivider, layoutParams);
        LinearLayout linearLayoutRow2 = Ui.row(a);
        linearLayoutRow2.setPadding(0, Ui.dp(a, 9.0f), 0, 0);
        linearLayoutRow2.addView(Ui.tv(a, "SUBTOTAL", 11.0f, Ui.DIM, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutRow2.addView(Ui.tv(a, Ui.money(a, dCartTotal), 18.0f, Ui.TEXT, true));
        linearLayoutCard.addView(linearLayoutRow2);
        linearLayoutColumn.addView(linearLayoutCard);

        final Db db = Db.get(a);
        String currency = db.currency() == null ? "" : db.currency();
        linearLayoutColumn.addView(Ui.section(a, "Descuento, impuesto y propina"), marginTop(a, 16));
        LinearLayout adjustCard = Ui.card(a);
        final EditText discountInput = Ui.number(a, "0.00", "");
        final EditText taxInput = Ui.number(a, "0", "");
        final EditText tipInput = Ui.number(a, "0.00", "");
        field(adjustCard, "Descuento (" + currency + ")", discountInput);
        field(adjustCard, "Impuesto (%)", taxInput);
        field(adjustCard, "Propina (" + currency + ")", tipInput);
        final android.widget.Switch roundSwitch = new android.widget.Switch(a);
        roundSwitch.setText("Redondear el total al entero");
        roundSwitch.setTextColor(Ui.TEXT);
        roundSwitch.setTextSize(2, 12.0f);
        Ui.styleSwitch(roundSwitch);
        roundSwitch.setPadding(0, Ui.dp(a, 4.0f), 0, Ui.dp(a, 4.0f));
        adjustCard.addView(roundSwitch, marginTop(a, 10));
        linearLayoutColumn.addView(adjustCard, marginTop(a, 7));

        LinearLayout summaryCard = Ui.card(a);
        TextView subtotalLabel = Ui.tv(a, "Subtotal", 12.0f, Ui.DIM, false);
        final TextView subtotalValue = Ui.tv(a, Ui.money(a, dCartTotal), 12.0f, Ui.TEXT, true);
        summaryCard.addView(chargeLine(a, subtotalLabel, subtotalValue));
        final TextView discountLabel = Ui.tv(a, "Descuento", 12.0f, Ui.DIM, false);
        final TextView discountValue = Ui.tv(a, "", 12.0f, Ui.RED, true);
        final LinearLayout discountRow = chargeLine(a, discountLabel, discountValue);
        summaryCard.addView(discountRow);
        final TextView taxLabel = Ui.tv(a, "Impuesto", 12.0f, Ui.DIM, false);
        final TextView taxValue = Ui.tv(a, "", 12.0f, Ui.TEXT, true);
        final LinearLayout taxRow = chargeLine(a, taxLabel, taxValue);
        summaryCard.addView(taxRow);
        final TextView tipLabel = Ui.tv(a, "Propina", 12.0f, Ui.DIM, false);
        final TextView tipValue = Ui.tv(a, "", 12.0f, Ui.TEXT, true);
        final LinearLayout tipRow = chargeLine(a, tipLabel, tipValue);
        summaryCard.addView(tipRow);
        final TextView roundingLabel = Ui.tv(a, "Redondeo", 12.0f, Ui.DIM, false);
        final TextView roundingValue = Ui.tv(a, "", 12.0f, Ui.TEXT, true);
        final LinearLayout roundingRow = chargeLine(a, roundingLabel, roundingValue);
        summaryCard.addView(roundingRow);
        View summaryDivider = Ui.divider(a);
        LinearLayout.LayoutParams summaryDividerLp = new LinearLayout.LayoutParams(-1, Ui.dp(a, 1.0f));
        summaryDividerLp.topMargin = Ui.dp(a, 7.0f);
        summaryCard.addView(summaryDivider, summaryDividerLp);
        LinearLayout totalRow = Ui.row(a);
        totalRow.setPadding(0, Ui.dp(a, 9.0f), 0, 0);
        totalRow.addView(Ui.tv(a, "TOTAL A COBRAR", 11.0f, Ui.DIM, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        final TextView totalValue = Ui.tv(a, Ui.money(a, dCartTotal), 22.0f, Ui.TEXT, true);
        totalRow.addView(totalValue);
        summaryCard.addView(totalRow);
        linearLayoutColumn.addView(summaryCard, marginTop(a, 7));

        linearLayoutColumn.addView(Ui.section(a, "Forma de pago"), marginTop(a, 16));
        final String[] paymentKeys = {"efectivo", "transferencia", "cheque", "pago en linea", "fiado"};
        final String[] paymentLabels = {"Efectivo", "Transferencia", "Cheque", "Pago en Línea", "Fiado"};
        final TextView paymentButton = Ui.tv(a, "Forma de pago: Efectivo", 13.0f, Ui.TEXT, true);
        Ui.iconText(paymentButton, "\uf155", "Forma de pago: Efectivo");
        paymentButton.setPadding(Ui.dp(a, 12.0f), Ui.dp(a, 10.0f), Ui.dp(a, 12.0f), Ui.dp(a, 10.0f));
        paymentButton.setBackground(Ui.ripple(a, Ui.CARD2, 10.0f, 587202559));
        paymentButton.setClickable(true);
        linearLayoutColumn.addView(paymentButton, marginTop(a, 7));
        final LinearLayout cashBox = Ui.column(a);
        final EditText cashInput = Ui.number(a, "Opcional", "");
        final TextView changeView = Ui.tv(a, "Cambio: —", 12.0f, Ui.DIM, true);
        field(cashBox, "Efectivo recibido", cashInput);
        LinearLayout exactRow = Ui.row(a);
        final TextView exactButton = Ui.tv(a, "Exacto", 11.0f, Ui.ACCENT, true);
        Ui.iconText(exactButton, "\uf058", "Exacto (" + Ui.money(a, dCartTotal) + ")");
        exactButton.setPadding(Ui.dp(a, 10.0f), Ui.dp(a, 6.0f), Ui.dp(a, 10.0f), Ui.dp(a, 6.0f));
        exactButton.setBackground(Ui.ripple(a, Ui.accentTint(0x1F), 10.0f, 587202559));
        exactButton.setClickable(true);
        exactRow.addView(exactButton);
        cashBox.addView(exactRow, marginTop(a, 6));
        cashBox.addView(changeView, marginTop(a, 8));
        linearLayoutColumn.addView(cashBox, marginTop(a, 4));
        final LinearLayout fiadoBox = Ui.column(a);
        final EditText customerInput = Ui.input(a, "Nombre del cliente", "");
        final EditText dueInput = Ui.input(a, "Opcional: AAAA-MM-DD", "");
        LinearLayout dueRow = Ui.row(a);
        dueRow.addView(dueInput, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView calBtn = Ui.faIcon(a, "\uf073", Ui.ACCENT, 16.0f);
        calBtn.setPadding(Ui.dp(a, 10.0f), Ui.dp(a, 8.0f), Ui.dp(a, 10.0f), Ui.dp(a, 8.0f));
        calBtn.setBackground(Ui.ripple(a, Ui.CARD2, 10.0f, 587202559));
        calBtn.setClickable(true);
        calBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Ui.openDatePicker(a, dueInput);
            }
        });
        dueRow.addView(calBtn, new LinearLayout.LayoutParams(Ui.dp(a, 40.0f), Ui.dp(a, 40.0f)));
        final EditText noteInput = Ui.input(a, "Ej: fiado de la semana", "");
        customerInput.setContentDescription("campo_cliente_venta");
        LinearLayout customerRow = Ui.row(a);
        customerRow.addView(customerInput, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView customerBtn = Ui.faIcon(a, "\uf078", Ui.DIM, 14.0f);
        customerBtn.setPadding(Ui.dp(a, 10.0f), Ui.dp(a, 8.0f), Ui.dp(a, 10.0f), Ui.dp(a, 8.0f));
        customerBtn.setBackground(Ui.ripple(a, Ui.CARD2, 10.0f, 587202559));
        customerBtn.setClickable(true);
        customerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                List<Db.Customer> customers = Db.get(a).customers();
                if (customers.isEmpty()) {
                    Ui.toast(a, "No hay clientes");
                    return;
                }
                String[] names = new String[customers.size()];
                for (int i = 0; i < customers.size(); i++) {
                    names[i] = customers.get(i).name;
                }
                Ui.builder(a).setTitle("Seleccionar cliente").setItems(names, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        Db.Customer c = customers.get(i);
                        jArr[0] = c.id;
                        customerInput.setText(c.name);
                        customerInput.setSelection(customerInput.getText().length());
                    }
                }).setNegativeButton("Cerrar", (DialogInterface.OnClickListener) null).show();
            }
        });
        customerRow.addView(customerBtn, new LinearLayout.LayoutParams(Ui.dp(a, 40.0f), Ui.dp(a, 40.0f)));
        field(fiadoBox, "Cliente", customerRow);
        fiadoBox.addView(customerChips(customerInput, jArr), marginTop(a, 7));
        field(fiadoBox, "Vence (opcional)", dueRow);
        field(fiadoBox, "Nota (opcional)", noteInput);
        fiadoBox.setVisibility(View.GONE);
        linearLayoutColumn.addView(fiadoBox, marginTop(a, 4));

        final double[] totalNow = {dCartTotal};
        final Runnable updateChange = new Runnable() {
            @Override
            public void run() {
                double received = Ui.parse(cashInput.getText().toString());
                double total = totalNow[0];
                if (received <= 0.0d) {
                    changeView.setTextColor(Ui.DIM);
                    changeView.setText("Cambio: —");
                } else if (0.005d + received >= total) {
                    changeView.setTextColor(Ui.GREEN);
                    changeView.setText("Cambio: " + Ui.money(a, Db.round2(received - total)));
                } else {
                    changeView.setTextColor(Ui.RED);
                    changeView.setText(Ui.boldPrefix("Falta: ", Ui.money(a, Db.round2(total - received))));
                }
            }
        };
        final Runnable recalc = new Runnable() {
            @Override
            public void run() {
                double discount = Math.max(0.0d, Ui.parse(discountInput.getText().toString()));
                double taxRate = Math.max(0.0d, Ui.parse(taxInput.getText().toString()));
                double tip = Math.max(0.0d, Ui.parse(tipInput.getText().toString()));
                Db.Charges charges = Db.calculateCharges(dCartTotal, discount, taxRate, tip, roundSwitch.isChecked());
                totalNow[0] = charges.total;
                subtotalValue.setText(Ui.money(a, charges.subtotal));
                if (charges.discount > 0.005d) {
                    discountRow.setVisibility(View.VISIBLE);
                    discountValue.setText("- " + Ui.money(a, charges.discount));
                } else {
                    discountRow.setVisibility(View.GONE);
                }
                if (charges.taxRate > 0.005d || charges.tax > 0.005d) {
                    taxRow.setVisibility(View.VISIBLE);
                    taxLabel.setText("Impuesto (" + Ui.qty(charges.taxRate) + "%)");
                    taxValue.setText("+ " + Ui.money(a, charges.tax));
                } else {
                    taxRow.setVisibility(View.GONE);
                }
                if (charges.tip > 0.005d) {
                    tipRow.setVisibility(View.VISIBLE);
                    tipValue.setText("+ " + Ui.money(a, charges.tip));
                } else {
                    tipRow.setVisibility(View.GONE);
                }
                if (Math.abs(charges.rounding) > 0.005d) {
                    roundingRow.setVisibility(View.VISIBLE);
                    roundingValue.setText((charges.rounding >= 0.0d ? "+ " : "- ") + Ui.money(a, Math.abs(charges.rounding)));
                } else {
                    roundingRow.setVisibility(View.GONE);
                }
                totalValue.setText(Ui.money(a, charges.total));
                Ui.iconText(exactButton, "\uf058", "Exacto (" + Ui.money(a, charges.total) + ")");
                updateChange.run();
            }
        };
        final TextWatcher chargesWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                recalc.run();
            }
        };
        discountInput.addTextChangedListener(chargesWatcher);
        taxInput.addTextChangedListener(chargesWatcher);
        tipInput.addTextChangedListener(chargesWatcher);
        roundSwitch.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                recalc.run();
            }
        });
        cashInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                updateChange.run();
            }
        });
        exactButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                cashInput.setText(Ui.num(totalNow[0]));
                cashInput.setSelection(cashInput.getText().length());
            }
        });
        final Runnable paymentRunnable = new Runnable() {
            @Override
            public void run() {
                boolean isFiado = "fiado".equals(strArr[0]);
                cashBox.setVisibility(isFiado ? View.GONE : View.VISIBLE);
                fiadoBox.setVisibility(isFiado ? View.VISIBLE : View.GONE);
                String label = strArr[0];
                if ("transfermovil".equals(strArr[0])) {
                    label = "Transferencia · Transfermóvil";
                } else if ("enzona".equals(strArr[0])) {
                    label = "Transferencia · EnZona";
                } else {
                    for (int i = 0; i < paymentKeys.length; i++) {
                        if (paymentKeys[i].equals(strArr[0])) {
                            label = paymentLabels[i];
                            break;
                        }
                    }
                }
                String payGlyph = "\uf0d6";
                if ("efectivo".equals(strArr[0])) {
                    payGlyph = "\uf155";
                } else if ("transferencia".equals(strArr[0]) || "transfermovil".equals(strArr[0]) || "enzona".equals(strArr[0])) {
                    payGlyph = "\uf362";
                } else if ("cheque".equals(strArr[0])) {
                    payGlyph = "\uf53c";
                } else if ("pago en linea".equals(strArr[0])) {
                    payGlyph = "\uf09d";
                } else if ("fiado".equals(strArr[0])) {
                    payGlyph = "\uf4c0";
                }
                Ui.iconText(paymentButton, payGlyph, "Forma de pago: " + label);
            }
        };
        paymentButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Ui.builder(a).setTitle("Forma de pago").setItems(paymentLabels, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        if ("transferencia".equals(paymentKeys[i])) {
                            Ui.builder(a).setTitle("Medio de transferencia").setItems(new String[]{"Transfermóvil", "EnZona"}, new android.content.DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface d, int which) {
                                    strArr[0] = (which == 0) ? "transfermovil" : "enzona";
                                    paymentRunnable.run();
                                }
                            }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
                        } else {
                            strArr[0] = paymentKeys[i];
                            paymentRunnable.run();
                        }
                    }
                }).setNegativeButton("Cerrar", (DialogInterface.OnClickListener) null).show();
            }
        });
        paymentRunnable.run();
        recalc.run();

        ScrollView scrollView = new ScrollView(a);
        scrollView.addView(linearLayoutColumn);
        final Modal alertDialogCreate = Ui.builder(a).setTitle("Cobrar venta").setView(scrollView).setPositiveButton("Registrar venta", (DialogInterface.OnClickListener) null).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).create();
        alertDialogCreate.setOnShowListener(new android.content.DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                alertDialogCreate.getButton(-1).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        boolean zEquals = "fiado".equals(strArr[0]);
                        String customerName = customerInput.getText().toString().trim();
                        String dueDate = dueInput.getText().toString().trim();
                        if (zEquals && customerName.isEmpty()) {
                            Ui.toast(a, "Escribe el nombre del cliente");
                            return;
                        }
                        if (zEquals && !dueDate.isEmpty() && !Ui.validDate(dueDate)) {
                            Ui.toast(a, "Vencimiento inválido (AAAA-MM-DD)");
                            return;
                        }
                        if (zEquals && !dueDate.isEmpty() && dueDate.compareTo(Db.today()) < 0) {
                            Ui.toast(a, "El vencimiento no puede ser anterior a la fecha de la venta");
                            return;
                        }
                        double discount = Ui.parse(discountInput.getText().toString());
                        if (discount < 0.0d) {
                            Ui.toast(a, "El descuento no puede ser negativo");
                            return;
                        }
                        if (discount > dCartTotal + 0.005d) {
                            Ui.toast(a, "El descuento no puede superar el subtotal");
                            return;
                        }
                        double taxRate = Ui.parse(taxInput.getText().toString());
                        if (taxRate < 0.0d || taxRate > 100.0d) {
                            Ui.toast(a, "El impuesto debe estar entre 0 y 100");
                            return;
                        }
                        double tip = Ui.parse(tipInput.getText().toString());
                        if (tip < 0.0d) {
                            Ui.toast(a, "La propina no puede ser negativa");
                            return;
                        }
                        boolean roundOn = roundSwitch.isChecked();
                        Db.Charges charges = Db.calculateCharges(dCartTotal, discount, taxRate, tip, roundOn);
                        long j = jArr[0];
                        long j2 = 0;
                        Db.Customer customer = j > 0 ? Db.get(a).customer(j) : null;
                        if (customer != null && customer.name.equalsIgnoreCase(customerName)) {
                            j2 = j;
                        }
                        ArrayList<Db.SaleItem> arrayList = new ArrayList<>();
                        for (CartLine cartLine3 : SalesScreen.this.cart) {
                            arrayList.add(new Db.SaleItem(cartLine3.product.id, cartLine3.qty, cartLine3.price));
                        }
                        UserStore.User currentUser = UserStore.currentUser(a);
                        String sellerName = currentUser != null && currentUser.name != null ? currentUser.name : "";
                        Db.SaleResult saleResultRegisterSale = Db.get(a).registerSale(arrayList, strArr[0], j2, customerName, dueDate, noteInput.getText().toString(), discount, taxRate, tip, roundOn, sellerName);
                        if (saleResultRegisterSale.error != null) {
                            Ui.toast(a, saleResultRegisterSale.error);
                            return;
                        }
                        alertDialogCreate.dismiss();
                        int size = SalesScreen.this.cart.size();
                        SalesScreen.this.cart.clear();
                        SalesScreen.this.cartQuery = "";
                        SalesScreen.this.payment = "efectivo";
                        SalesScreen.this.mode = 0;
                        String str2 = "Venta registrada: " + Ui.money(a, charges.total);
                        if (size > SalesScreen.MODE_CART) {
                            str2 = str2 + " (" + size + " productos)";
                        }
                        if (zEquals) {
                            str2 = str2 + " - fiada a " + customerName;
                        }
                        Ui.toast(a, str2);
                        SalesScreen.this.activity().refreshAll();
                    }
                });
            }
        });
        alertDialogCreate.show();
        Ui.decorateDialog(alertDialogCreate);
    }

    private LinearLayout chargeLine(MainActivity a, TextView label, TextView value) {
        LinearLayout linearLayoutRow = Ui.row(a);
        linearLayoutRow.setPadding(0, Ui.dp(a, 3.0f), 0, Ui.dp(a, 3.0f));
        linearLayoutRow.addView(label, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutRow.addView(value);
        return linearLayoutRow;
    }

    private TextView payChip(String str, boolean z, String glyph) {
        MainActivity mainActivityActivity = activity();
        int color = "Efectivo".equals(str) ? Ui.GREEN : Ui.AMBER;
        TextView textViewTv = Ui.tv(mainActivityActivity, str, 14.0f, z ? -1 : color, true);
        Ui.iconText(textViewTv, glyph, str);
        textViewTv.setGravity(17);
        textViewTv.setPadding(0, Ui.dp(mainActivityActivity, 12.0f), 0, Ui.dp(mainActivityActivity, 12.0f));
        paintPayChip(textViewTv, z, color);
        textViewTv.setClickable(true);
        return textViewTv;
    }

    /* JADX INFO: Access modifiers changed from: private */
    private String paymentLabel(String key) {
        return Db.paymentLabel(key);
    }

    public void paintPayChip(TextView textView, boolean z, int color) {
        MainActivity mainActivityActivity = activity();
        textView.setTextColor(z ? -1 : color);
        textView.setBackground(z ? Ui.ripple(mainActivityActivity, color, 12.0f, 0x33FFFFFF) : Ui.ripple(mainActivityActivity, Ui.CARD2, 12.0f, 587202559));
    }

    private View customerChips(final EditText editText, final long[] jArr) {
        MainActivity mainActivityActivity = activity();
        List<Db.Customer> listCustomers = Db.get(mainActivityActivity).customers();
        if (listCustomers.isEmpty()) {
            return Ui.tv(mainActivityActivity, "Aún no hay clientes: escribe el nombre y se guardará solo.", 10.0f, Ui.DIM, false);
        }
        HorizontalScrollView horizontalScrollView = new HorizontalScrollView(mainActivityActivity);
        horizontalScrollView.setHorizontalScrollBarEnabled(false);
        LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
        for (final Db.Customer customer : listCustomers) {
            TextView textViewTv = Ui.tv(mainActivityActivity, customer.name + (customer.balance > 0.0d ? "  " + Ui.money(mainActivityActivity, customer.balance) : ""), 11.0f, customer.balance > 0.0d ? Ui.AMBER : -1, false);
            Ui.iconText(textViewTv, "\uf007", customer.name + (customer.balance > 0.0d ? "  " + Ui.money(mainActivityActivity, customer.balance) : ""));
            textViewTv.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 14.0f, 587202559));
            textViewTv.setPadding(Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 7.0f), Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 7.0f));
            textViewTv.setClickable(true);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.rightMargin = Ui.dp(mainActivityActivity, 8.0f);
            textViewTv.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.25
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    jArr[0] = customer.id;
                    editText.setText(customer.name);
                    EditText editText2 = editText;
                    editText2.setSelection(editText2.getText().length());
                }
            });
            linearLayoutRow.addView(textViewTv, layoutParams);
        }
        horizontalScrollView.addView(linearLayoutRow);
        return horizontalScrollView;
    }

    private static final String HTML_RECEIPT = """
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Recibo de venta</title>
<style>
@page { size: A4; margin: 0; }
* { box-sizing: border-box; }
html, body { margin: 0; padding: 0; min-height: 297mm; background: linear-gradient(160deg, #f7f8fa 0%, #e9edf2 45%, #dfe4ea 100%); -webkit-print-color-adjust: exact; print-color-adjust: exact; }
body { font-family: "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif; color: #2b2f36; }
.page { padding: 14mm 0 16mm; }
.sheet { display: flex; justify-content: center; align-items: flex-start; gap: 6mm; }
.sheet.single { display: block; }
.ticket { position: relative; width: 88mm; margin: 0 auto; padding: 10mm 7mm 9mm; background: #fff; filter: drop-shadow(0 2.5mm 3.5mm rgba(25, 35, 50, .22)); }
.sheet.duo .ticket { margin: 0; flex: 0 0 auto; }
.ticket::before, .ticket::after { content: ""; position: absolute; left: 0; right: 0; height: 2.6mm; background-repeat: repeat-x; background-size: 3.6mm 2.6mm; }
.ticket::before { top: -2.55mm; background-image: radial-gradient(circle at 50% 100%, #fff 0, #fff 1.75mm, transparent 1.8mm); }
.ticket::after { bottom: -2.55mm; background-image: radial-gradient(circle at 50% 0%, #fff 0, #fff 1.75mm, transparent 1.8mm); }
.shop-name { text-align: center; font-size: 20pt; font-weight: 800; letter-spacing: 1.4px; line-height: 1.1; text-transform: uppercase; word-break: break-word; }
.shop-contact { margin-top: 2.5mm; text-align: center; color: #555d68; font-size: 8.5pt; line-height: 1.55; }
.shop-contact .lbl { color: #7a828d; font-weight: 600; }
.stars { margin: 3.2mm 0; overflow: hidden; white-space: nowrap; text-align: center; color: #3a3f47; font-family: "Courier New", Courier, monospace; font-size: 10pt; font-weight: 700; line-height: 1; }
.doc-title { text-align: center; font-size: 12pt; font-weight: 600; letter-spacing: 2.5px; text-transform: uppercase; }
.copy-label { margin-top: 1mm; text-align: center; color: #6b7280; font-size: 7.5pt; font-weight: 700; letter-spacing: 1.2px; text-transform: uppercase; }
.meta { display: grid; grid-template-columns: 1fr 1fr; column-gap: 6mm; row-gap: 1mm; margin-bottom: 2.5mm; font-size: 8.5pt; }
.meta-row { display: flex; justify-content: space-between; padding: .7mm 0; border-bottom: 1px solid #eceff3; }
.meta-row .k { margin-right: 3mm; color: #7a828d; font-size: 7.5pt; font-weight: 600; letter-spacing: .5px; text-transform: uppercase; }
.meta-row .v { font-weight: 700; text-align: right; }
.items-head { display: flex; align-items: flex-end; padding: 0 0 1.5mm; border-bottom: 1px solid #2b2f36; font-size: 7.5pt; font-weight: 700; }
.items { padding: 0; }
.item { display: flex; align-items: flex-start; padding: 1.6mm 0; border-bottom: 1px solid #f0f2f5; font-size: 8.5pt; line-height: 1.35; page-break-inside: avoid; }
.item:last-child { border-bottom: none; }
.col-qty { width: 10%; text-align: center; flex: 0 0 auto; }
.col-desc { width: 50%; padding: 0 1.5mm; word-break: break-word; text-align: left; }
.col-unit { width: 20%; text-align: right; white-space: nowrap; flex: 0 0 auto; }
.col-total { width: 20%; text-align: right; white-space: nowrap; font-weight: 700; flex: 0 0 auto; }
.row { display: flex; justify-content: space-between; padding: 1mm 0; font-size: 9.5pt; }
.row .k { margin-right: 4mm; color: #4b515a; }
.row .v { font-weight: 700; text-align: right; }
.total-row { display: flex; justify-content: space-between; align-items: baseline; padding: 1mm 0 2mm; font-size: 15pt; font-weight: 800; }
.total-row .v { font-size: 16pt; white-space: nowrap; }
.seller-row { padding: 0 0 1.5mm; font-size: 9pt; color: #4b515a; }
.seller-row .v { color: #2b2f36; font-weight: 700; }
.note-box { margin: 2mm 0; padding: 2.5mm 3mm; border: 1px dashed #c9ced6; border-radius: 1.5mm; font-size: 8.5pt; page-break-inside: avoid; }
.note-box .title { margin-bottom: 1mm; color: #6b7280; font-size: 7pt; font-weight: 700; letter-spacing: 1px; text-transform: uppercase; }
.note-box .name { margin-bottom: 1.5mm; font-size: 10.5pt; font-weight: 800; }
.note-box .row { padding: .6mm 0; font-size: 8.5pt; }
.codes { display: flex; align-items: flex-end; justify-content: center; margin-top: 4mm; }
.code-box { text-align: center; }
.code-box + .code-box { margin-left: 5mm; }
.code-box img { display: block; margin: 0 auto; }
.barcode-img { width: 48mm; height: 13mm; }
.qr-img { width: 18mm; height: 18mm; }
.code-box .cap { margin-top: 1.2mm; color: #6b7280; font-size: 6pt; font-weight: 700; letter-spacing: .8px; text-transform: uppercase; }
.thanks { margin-top: 4.5mm; text-align: center; font-size: 12pt; font-weight: 800; letter-spacing: 1.5px; }
.footer-note { margin-top: 1.5mm; text-align: center; color: #7a828d; font-size: 8pt; line-height: 1.5; }
@media print {
    html, body { min-height: 297mm; background: linear-gradient(160deg, #f7f8fa 0%, #e9edf2 45%, #dfe4ea 100%); }
}
</style>
</head>
<body>
<div class="page">
__TICKETS__
</div>
</body>
</html>
""";
    private String receiptLayoutLabel(int layout) {
        if (layout == 1) return "Copia cliente + negocio";
        if (layout == 2) return "Dos recibos por página";
        return "Un recibo por página";
    }

    private String buildReceiptHtml(android.content.Context ctx, Db.SaleGroup saleGroup, String business, int layout) {
        if (ReceiptPaper.isThermal(ctx)) { return ReceiptPaper.buildThermalHtml(ctx, saleGroup, business, layout); }
        String ticket = buildReceiptTicket(ctx, saleGroup, business, "");
        if (layout == 1) {
            String tickets = buildReceiptTicket(ctx, saleGroup, business, "Copia cliente")
                + buildReceiptTicket(ctx, saleGroup, business, "Copia negocio");
            return HTML_RECEIPT.replace("__TICKETS__", "<div class=\"sheet duo\">" + tickets + "</div>");
        }
        if (layout == 2) {
            String tickets = ticket + buildReceiptTicket(ctx, saleGroup, business, "");
            return HTML_RECEIPT.replace("__TICKETS__", "<div class=\"sheet duo\">" + tickets + "</div>");
        }
        return HTML_RECEIPT.replace("__TICKETS__", "<div class=\"sheet single\">" + ticket + "</div>");
    }

    private String buildReceiptTicket(android.content.Context ctx, Db.SaleGroup saleGroup, String business, String copyLabel) {
        Db db = Db.get(ctx);
        StringBuilder items = new StringBuilder();
        for (Db.Sale sale : saleGroup.lines) {
            items.append("<div class=\"item\">")
                .append("<span class=\"col-qty\">").append(escapeHtml(Ui.qty(sale.qty))).append("</span>")
                .append("<span class=\"col-desc\">").append(escapeHtml(sale.productName)).append("</span>")
                .append("<span class=\"col-unit\">").append(escapeHtml(Ui.money(ctx, sale.unitPrice))).append("</span>")
                .append("<span class=\"col-total\">").append(escapeHtml(Ui.money(ctx, sale.subtotal()))).append("</span>")
                .append("</div>");
        }
        String payment = paymentLabel(saleGroup.payment);
        Db.Debt debt = saleGroup.debtId > 0 ? db.debt(saleGroup.debtId) : null;
        String copyHtml = copyLabel == null || copyLabel.trim().isEmpty() ? "" : "<div class=\"copy-label\">" + escapeHtml(copyLabel) + "</div>";
        return "<div class=\"ticket\">"
            + "<div class=\"shop-name\">" + escapeHtml(business) + "</div>"
            + receiptContactBlock(db)
            + "<div class=\"stars\">* * * * * * * * * * * * * * * * * *</div>"
            + "<div class=\"doc-title\">Recibo de venta</div>"
            + copyHtml
            + "<div class=\"stars\">* * * * * * * * * * * * * * * * * *</div>"
            + "<div class=\"meta\">"
            + "<div class=\"meta-row\"><span class=\"k\">Folio</span><span class=\"v\">#" + saleGroup.groupId + "</span></div>"
            + "<div class=\"meta-row\"><span class=\"k\">Fecha</span><span class=\"v\">" + escapeHtml(receiptDate(saleGroup)) + "</span></div>"
            + "<div class=\"meta-row\"><span class=\"k\">Hora</span><span class=\"v\">" + escapeHtml(receiptTime(saleGroup)) + "</span></div>"
            + "<div class=\"meta-row\"><span class=\"k\">Artículos</span><span class=\"v\">" + saleGroup.lines.size() + " · " + escapeHtml(Ui.qty(saleGroup.units())) + " uds.</span></div>"
            + "</div>"
            + "<div class=\"items-head\"><span class=\"col-qty\">Cant</span><span class=\"col-desc\">Producto</span><span class=\"col-unit\">P. Unit</span><span class=\"col-total\">Total</span></div>"
            + "<div class=\"items\">" + items + "</div>"
            + "<div class=\"stars\">* * * * * * * * * * * * * * * * * *</div>"
            + receiptBreakdownRows(ctx, saleGroup)
            + "<div class=\"total-row\"><span>Total</span><span class=\"v\">" + escapeHtml(Ui.money(ctx, saleGroup.total)) + "</span></div>"
            + "<div class=\"seller-row\">Venta Realizada Por: <span class=\"v\">" + escapeHtml(saleGroup.sellerName()) + "</span></div>"
            + receiptSummaryRows(saleGroup, payment)
            + receiptCustomerBlock(ctx, debt)
            + "<div class=\"codes\">" + receiptCodes(saleGroup, business, db) + "</div>"
            + "<div class=\"thanks\">¡Gracias por su compra!</div>"
            + "<div class=\"footer-note\">Conserve este recibo para cualquier aclaración o cambio.</div>"
            + "</div>";
    }

    private String receiptBreakdownRows(android.content.Context ctx, Db.SaleGroup saleGroup) {
        if (!saleGroup.hasAdjustments()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"row\"><span class=\"k\">Subtotal</span><span class=\"v\">").append(escapeHtml(Ui.money(ctx, saleGroup.subtotal))).append("</span></div>");
        if (saleGroup.discount > 0.005d) {
            sb.append("<div class=\"row\"><span class=\"k\">Descuento</span><span class=\"v\">- ").append(escapeHtml(Ui.money(ctx, saleGroup.discount))).append("</span></div>");
        }
        if (saleGroup.taxRate > 0.005d || saleGroup.tax > 0.005d) {
            sb.append("<div class=\"row\"><span class=\"k\">Impuesto (").append(escapeHtml(Ui.qty(saleGroup.taxRate))).append("%)</span><span class=\"v\">+ ").append(escapeHtml(Ui.money(ctx, saleGroup.tax))).append("</span></div>");
        }
        if (saleGroup.tip > 0.005d) {
            sb.append("<div class=\"row\"><span class=\"k\">Propina</span><span class=\"v\">+ ").append(escapeHtml(Ui.money(ctx, saleGroup.tip))).append("</span></div>");
        }
        if (Math.abs(saleGroup.rounding) > 0.005d) {
            sb.append("<div class=\"row\"><span class=\"k\">Redondeo</span><span class=\"v\">").append(saleGroup.rounding >= 0.0d ? "+ " : "- ").append(escapeHtml(Ui.money(ctx, Math.abs(saleGroup.rounding)))).append("</span></div>");
        }
        return sb.toString();
    }

    private String receiptContactBlock(Db db) {
        StringBuilder sb = new StringBuilder();
        appendReceiptContactLine(sb, "Dirección", db.address());
        appendReceiptContactLine(sb, "Tel.", db.phone());
        appendReceiptContactLine(sb, "Correo", db.email());
        appendReceiptContactLine(sb, "WhatsApp", db.whatsapp());
        if (sb.length() == 0) {
            return "";
        }
        return "<div class=\"shop-contact\">" + sb + "</div>";
    }

    private void appendReceiptContactLine(StringBuilder sb, String label, String value) {
        if (value == null || value.trim().isEmpty()) {
            return;
        }
        sb.append("<div class=\"line\"><span class=\"lbl\">")
            .append(escapeHtml(label))
            .append(":</span> ")
            .append(escapeHtml(value.trim()))
            .append("</div>");
    }

    private String receiptSummaryRows(Db.SaleGroup saleGroup, String payment) {
        return "<div class=\"row\"><span class=\"k\">Forma de pago</span><span class=\"v\">" + escapeHtml(payment) + "</span></div>";
    }

    private String receiptCustomerBlock(android.content.Context ctx, Db.Debt debt) {
        if (debt == null) {
            return "";
        }
        boolean paid = debt.isPaid();
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"note-box\">");
        sb.append("<div class=\"title\">Venta a crédito</div>");
        sb.append("<div class=\"name\">").append(escapeHtml(debt.customerName == null || debt.customerName.trim().isEmpty() ? "Cliente" : debt.customerName.trim())).append("</div>");
        sb.append("<div class=\"row\"><span class=\"k\">Estado</span><span class=\"v\">").append(paid ? "Pagada" : "Pendiente").append("</span></div>");
        if (!paid) {
            sb.append("<div class=\"row\"><span class=\"k\">Saldo pendiente</span><span class=\"v\">").append(escapeHtml(Ui.money(ctx, debt.balance()))).append("</span></div>");
        }
        if (debt.dueDate != null && !debt.dueDate.trim().isEmpty()) {
            sb.append("<div class=\"row\"><span class=\"k\">Vence</span><span class=\"v\">").append(escapeHtml(Ui.prettyShortDate(debt.dueDate))).append("</span></div>");
        }
        sb.append("</div>");
        return sb.toString();
    }

    private String receiptDate(Db.SaleGroup saleGroup) {
        Date date = receiptDateValue(saleGroup);
        if (date == null) {
            return saleGroup.date == null ? "" : saleGroup.date;
        }
        try {
            return new SimpleDateFormat("d MMM yyyy", new Locale("es", "ES")).format(date);
        } catch (Exception e) {
            return saleGroup.date == null ? "" : saleGroup.date;
        }
    }

    private String receiptTime(Db.SaleGroup saleGroup) {
        if (saleGroup.createdAt <= 0) {
            return "—";
        }
        try {
            return new SimpleDateFormat("hh:mm a", Locale.US).format(new Date(saleGroup.createdAt));
        } catch (Exception e) {
            return "";
        }
    }

    private Date receiptDateValue(Db.SaleGroup saleGroup) {
        if (saleGroup.createdAt > 0) {
            return new Date(saleGroup.createdAt);
        }
        try {
            return new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(saleGroup.date);
        } catch (Exception e) {
            return null;
        }
    }

    private String receiptCodes(Db.SaleGroup saleGroup, String business, Db db) {
        StringBuilder sb = new StringBuilder();
        String barcode = matrixDataUri("UNI-" + saleGroup.groupId, BarcodeFormat.CODE_128, 900, 240);
        if (!barcode.isEmpty()) {
            sb.append("<div class=\"code-box\"><img class=\"barcode-img\" src=\"").append(barcode).append("\" alt=\"Código de barras\"><div class=\"cap\">Folio #").append(saleGroup.groupId).append("</div></div>");
        }
        String whatsapp = db.whatsapp() == null ? "" : db.whatsapp().trim();
        String digits = whatsapp.replaceAll("[^0-9]", "");
        if (!digits.isEmpty()) {
            String waText = android.net.Uri.encode("Hola, consulta sobre el recibo #" + saleGroup.groupId + " de " + business);
            String qr = matrixDataUri("https://wa.me/" + digits + "?text=" + waText, BarcodeFormat.QR_CODE, 500, 500);
            if (!qr.isEmpty()) {
                sb.append("<div class=\"code-box\"><img class=\"qr-img\" src=\"").append(qr).append("\" alt=\"WhatsApp\"><div class=\"cap\">WhatsApp</div></div>");
            }
        }
        return sb.toString();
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
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            bitmap.recycle();
            return "data:image/png;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
        } catch (Exception e) {
            return "";
        }
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    private interface PdfResult {
        void onFinished(File file, String error);
    }

    private File receiptCacheFile(MainActivity a, Db.SaleGroup saleGroup) {
        File dir = new File(a.getCacheDir(), "receipts");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return new File(dir, "recibo-" + saleGroup.groupId + ".pdf");
    }

    private void generateReceiptPdf(Db.SaleGroup saleGroup) {
        this.pendingPdfGroup = saleGroup;
        android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT_TREE);
        activity().startActivityForResult(intent, MainActivity.REQ_PICK_PDF_FOLDER);
    }

    public void onPdfFolderPicked(android.net.Uri treeUri) {
        final MainActivity a = activity();
        final Db.SaleGroup saleGroup = this.pendingPdfGroup;
        this.pendingPdfGroup = null;
        if (saleGroup == null || treeUri == null) {
            return;
        }
        try {
            int flags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION | android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION;
            a.getContentResolver().takePersistableUriPermission(treeUri, flags);
        } catch (Exception ignored) {
        }
        try {
            android.net.Uri parentUri = android.provider.DocumentsContract.buildDocumentUriUsingTree(treeUri, android.provider.DocumentsContract.getTreeDocumentId(treeUri));
            final android.net.Uri newUri = android.provider.DocumentsContract.createDocument(a.getContentResolver(), parentUri, "application/pdf", "recibo-" + saleGroup.groupId + ".pdf");
            if (newUri == null) {
                Ui.toast(a, "No se pudo crear el archivo");
                return;
            }
            generateReceiptPdfFile(saleGroup, receiptCacheFile(a, saleGroup), new PdfResult() {
                @Override
                public void onFinished(File file, String error) {
                    if (error != null) {
                        Ui.toast(a, "No se pudo generar PDF: " + error);
                        return;
                    }
                    InputStream in = null;
                    OutputStream out = null;
                    try {
                        in = new FileInputStream(file);
                        out = a.getContentResolver().openOutputStream(newUri, "w");
                        if (out == null) {
                            throw new Exception("No se pudo abrir el archivo de destino");
                        }
                        byte[] buffer = new byte[8192];
                        int read;
                        while ((read = in.read(buffer)) > 0) {
                            out.write(buffer, 0, read);
                        }
                        out.flush();
                        Ui.toast(a, "Recibo guardado en la carpeta seleccionada");
                    } catch (Exception e) {
                        Ui.toast(a, "No se pudo guardar PDF: " + e.getMessage());
                    } finally {
                        try { if (in != null) in.close(); } catch (Exception ignored) {}
                        try { if (out != null) out.close(); } catch (Exception ignored) {}
                    }
                }
            });
        } catch (Exception e) {
            Ui.toast(a, "No se pudo generar PDF: " + e.getMessage());
        }
    }

    private void shareReceiptPdf(final Db.SaleGroup saleGroup, final String target) {
        final MainActivity a = activity();
        generateReceiptPdfFile(saleGroup, receiptCacheFile(a, saleGroup), new PdfResult() {
            @Override
            public void onFinished(File file, String error) {
                if (error != null) {
                    Ui.toast(a, "No se pudo generar PDF: " + error);
                    return;
                }
                sharePdfFile(a, file, saleGroup, target, null, null);
            }
        });
    }

    private void sharePdfFile(MainActivity a, File file, Db.SaleGroup saleGroup, String target, String customText, String phone) {
        try {
            android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(a, a.getPackageName() + ".fileprovider", file);
            Db db = Db.get(a);
            String business = db.business() == null || db.business().trim().isEmpty() ? "Mi negocio" : db.business().trim();
            String subject = "Recibo de venta #" + saleGroup.groupId + " - " + business;
            String text = (customText != null && !customText.trim().isEmpty()) ? customText : buildWhatsAppText(saleGroup);
            android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_SEND);
            intent.setType("application/pdf");
            intent.putExtra(android.content.Intent.EXTRA_STREAM, uri);
            intent.putExtra(android.content.Intent.EXTRA_SUBJECT, subject);
            intent.putExtra(android.content.Intent.EXTRA_TEXT, text);
            intent.setClipData(android.content.ClipData.newRawUri("Recibo PDF", uri));
            intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
            if ("whatsapp".equals(target)) {
                String digits = (phone == null) ? "" : phone.replaceAll("[^0-9]", "");
                android.content.Intent wa = new android.content.Intent(intent);
                wa.setPackage("com.whatsapp");
                if (!digits.isEmpty()) {
                    wa.putExtra("jid", digits + "@s.whatsapp.net");
                }
                try {
                    a.startActivity(wa);
                    return;
                } catch (Exception ignored) {
                }
                android.content.Intent wab = new android.content.Intent(intent);
                wab.setPackage("com.whatsapp.w4b");
                if (!digits.isEmpty()) {
                    wab.putExtra("jid", digits + "@s.whatsapp.net");
                }
                try {
                    a.startActivity(wab);
                    return;
                } catch (Exception ignored) {
                }
                a.startActivity(android.content.Intent.createChooser(intent, "Compartir recibo por WhatsApp"));
            } else if ("email".equals(target)) {
                a.startActivity(android.content.Intent.createChooser(intent, "Enviar recibo por correo"));
            } else {
                a.startActivity(android.content.Intent.createChooser(intent, "Compartir recibo"));
            }
        } catch (Exception e) {
            Ui.toast(a, "No se pudo compartir el recibo: " + e.getMessage());
        }
    }

    private void generateReceiptPdfFile(final Db.SaleGroup saleGroup, final File outFile, final PdfResult callback) {
        final MainActivity a = activity();
        try {
            File parent = outFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            if (this.pdfWebView != null) {
                try {
                    ((android.view.ViewGroup) a.findViewById(android.R.id.content)).removeView(this.pdfWebView);
                } catch (Exception ignored) {
                }
                this.pdfWebView = null;
            }
            String business = Db.get(a).business();
            if (business == null || business.trim().isEmpty()) {
                business = "Mi negocio";
            }
            final String html = buildReceiptHtml(a, saleGroup, business.trim(), Db.get(a).receiptLayout());
            final android.webkit.WebView webView = new android.webkit.WebView(a);
            this.pdfWebView = webView;
            webView.setVisibility(android.view.View.INVISIBLE);
            final android.view.ViewGroup root = (android.view.ViewGroup) a.findViewById(android.R.id.content);
            root.addView(webView, new android.view.ViewGroup.LayoutParams(1, 1));
            webView.setWebViewClient(new android.webkit.WebViewClient() {
                @Override
                public void onPageFinished(final android.webkit.WebView view, String url) {
                    view.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                final android.print.PrintDocumentAdapter adapter = view.createPrintDocumentAdapter("Recibo");
                                android.print.PrintAttributes attrs = new android.print.PrintAttributes.Builder()
                                        .setMediaSize(ReceiptPaper.mediaSize(a, saleGroup))
                                        .setResolution(new android.print.PrintAttributes.Resolution("pdf", "pdf", 300, 300))
                                        .setMinMargins(android.print.PrintAttributes.Margins.NO_MARGINS)
                                        .build();
                                final android.os.CancellationSignal cancel = new android.os.CancellationSignal();
                                adapter.onLayout(null, attrs, cancel, new android.print.PdfLayoutCallback() {
                                    @Override
                                    public void onLayoutFinished(android.print.PrintDocumentInfo info, boolean changed) {
                                        android.os.ParcelFileDescriptor pfd = null;
                                        try {
                                            pfd = android.os.ParcelFileDescriptor.open(outFile, android.os.ParcelFileDescriptor.MODE_CREATE | android.os.ParcelFileDescriptor.MODE_READ_WRITE | android.os.ParcelFileDescriptor.MODE_TRUNCATE);
                                            final android.os.ParcelFileDescriptor finalPfd = pfd;
                                            adapter.onWrite(new android.print.PageRange[]{android.print.PageRange.ALL_PAGES}, finalPfd, cancel, new android.print.PdfWriteCallback() {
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

    private void cleanupPdfWebView(android.view.ViewGroup root, android.webkit.WebView view) {
        try {
            root.removeView(view);
        } catch (Exception ignored) {
        }
        if (this.pdfWebView == view) {
            this.pdfWebView = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmDeleteGroup(final Db.SaleGroup saleGroup) {
        final MainActivity mainActivityActivity = activity();
        String str = "Se anulará esta venta de " + Ui.money(mainActivityActivity, saleGroup.total) + " y el stock volverá al inventario.";
        if (saleGroup.debtId > 0) {
            str = str + "\n\nTambién se eliminará la deuda asociada y sus abonos.";
        }
        Ui.builder(mainActivityActivity).setTitle("Anular venta").setMessage(str).setPositiveButton("Anular", new android.content.DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.26
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                Db.get(mainActivityActivity).deleteSaleGroup(saleGroup.groupId);
                Ui.toast(mainActivityActivity, "Venta anulada");
                if (SalesScreen.this.currentSaleDetailDialog != null) {
                    try { SalesScreen.this.currentSaleDetailDialog.dismiss(); } catch (Exception ignored) {}
                    SalesScreen.this.currentSaleDetailDialog = null;
                }
                SalesScreen.this.activity().refreshAll();
            }
        }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void syncCalendarToDate() {
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(this.date);
            Calendar calendar = Calendar.getInstance();
            if (date != null) {
                calendar.setTime(date);
            }
            this.calYear = calendar.get(MODE_CART);
            this.calMonth = calendar.get(2);
        } catch (Exception e) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void shiftMonth(int i) {
        int i2 = this.calMonth + i;
        this.calMonth = i2;
        if (i2 < 0) {
            this.calMonth = 11;
            this.calYear--;
        } else if (i2 > 11) {
            this.calMonth = 0;
            this.calYear += MODE_CART;
        }
    }

    private String monthLabel() {
        try {
            Calendar calendar = Calendar.getInstance();
            calendar.set(this.calYear, this.calMonth, MODE_CART);
            String str = new SimpleDateFormat("MMMM yyyy", new Locale("es", "ES")).format(calendar.getTime());
            return str.substring(0, MODE_CART).toUpperCase(new Locale("es", "ES")) + str.substring(MODE_CART);
        } catch (Exception e) {
            return this.calMonth + "/" + this.calYear;
        }
    }

    private View calendarCard() {
        int i;
        MainActivity mainActivityActivity = activity();
        Db db = Db.get(mainActivityActivity);
        String str = String.format(Locale.US, "%04d-%02d", Integer.valueOf(this.calYear), Integer.valueOf(this.calMonth + MODE_CART));
        Map<String, Db.DayStat> mapSalesByDay = db.salesByDay(str);
        double[] dArr = db.totalsForMonth(str);
        LinearLayout linearLayoutCard = Ui.card(mainActivityActivity);
        linearLayoutCard.setPadding(Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 10.0f));
        LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
        TextView textViewTv = Ui.faIcon(mainActivityActivity, "\uf053", -1, 15.0f);
        TextView textViewTv2 = Ui.faIcon(mainActivityActivity, "\uf054", -1, 15.0f);
        textViewTv.setContentDescription("mes_anterior");
        textViewTv2.setContentDescription("mes_siguiente");
        textViewTv.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 9.0f, 587202559));
        textViewTv2.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 9.0f, 587202559));
        textViewTv.setClickable(true);
        textViewTv2.setClickable(true);
        textViewTv.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.27
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (SalesScreen.this.viewMode == VIEW_YEAR) {
                    SalesScreen.this.calYear--;
                } else {
                    SalesScreen.this.shiftMonth(-1);
                }
                SalesScreen.this.refresh();
            }
        });
        textViewTv2.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.28
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (SalesScreen.this.viewMode == VIEW_YEAR) {
                    SalesScreen.this.calYear++;
                } else {
                    SalesScreen.this.shiftMonth(SalesScreen.MODE_CART);
                }
                SalesScreen.this.refresh();
            }
        });
        TextView textViewTv3 = Ui.tv(mainActivityActivity, this.viewMode == VIEW_YEAR ? "Año " + this.calYear : monthLabel(), 14.0f, Ui.TEXT, true);
        textViewTv3.setGravity(17);
        TextView hoyButton = Ui.tv(mainActivityActivity, "Hoy", 11.0f, Ui.ACCENT, true);
        Ui.iconText(hoyButton, "\uf073", "Hoy");
        hoyButton.setGravity(17);
        hoyButton.setPadding(Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 6.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 6.0f));
        hoyButton.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 9.0f, 587202559));
        hoyButton.setClickable(true);
        hoyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SalesScreen.this.date = Db.today();
                SalesScreen.this.syncCalendarToDate();
                SalesScreen.this.refresh();
            }
        });
        TextView textViewTv4 = Ui.tv(mainActivityActivity, this.showCalendar ? "Ocultar" : "Ver calendario", 11.0f, Ui.ACCENT, true);
        Ui.iconText(textViewTv4, this.showCalendar ? "\uf070" : "\uf073", this.showCalendar ? "Ocultar" : "Ver calendario");
        textViewTv4.setPadding(Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 6.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 6.0f));
        textViewTv4.setClickable(true);
        textViewTv4.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.29
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SalesScreen salesScreen = SalesScreen.this;
                salesScreen.showCalendar = !salesScreen.showCalendar;
                SalesScreen.this.refresh();
            }
        });
        linearLayoutRow.addView(textViewTv, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 34.0f), Ui.dp(mainActivityActivity, 32.0f)));
        linearLayoutRow.addView(textViewTv3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutRow.addView(hoyButton);
        if (this.viewMode != VIEW_YEAR) {
            linearLayoutRow.addView(textViewTv4);
        }
        linearLayoutRow.addView(textViewTv2, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 34.0f), Ui.dp(mainActivityActivity, 32.0f)));
        linearLayoutCard.addView(linearLayoutRow);
        if (this.showCalendar && this.viewMode != VIEW_YEAR) {
            String[] strArr = {"L", "M", "X", "J", "V", "S", "D"};
            LinearLayout linearLayoutRow2 = Ui.row(mainActivityActivity);
            int i2 = 0;
            while (true) {
                i = 7;
                if (i2 >= 7) {
                    break;
                }
                TextView textViewTv5 = Ui.tv(mainActivityActivity, strArr[i2], 10.0f, Ui.DIM, true);
                textViewTv5.setGravity(17);
                linearLayoutRow2.addView(textViewTv5, new LinearLayout.LayoutParams(0, Ui.dp(mainActivityActivity, 22.0f), 1.0f));
                i2 += MODE_CART;
            }
            linearLayoutCard.addView(linearLayoutRow2, marginTop(mainActivityActivity, 8));
            Calendar calendar = Calendar.getInstance();
            calendar.set(this.calYear, this.calMonth, MODE_CART);
            int i3 = (calendar.get(7) + 5) % 7;
            int actualMaximum = calendar.getActualMaximum(5);
            int i4 = ((i3 + actualMaximum) + 6) / 7;
            int i5 = MODE_CART;
            int i6 = 0;
            while (i6 < i4) {
                LinearLayout linearLayoutRow3 = Ui.row(mainActivityActivity);
                int i7 = 0;
                while (i7 < i) {
                    if ((i6 * 7) + i7 < i3 || i5 > actualMaximum) {
                        linearLayoutRow3.addView(new View(mainActivityActivity), new LinearLayout.LayoutParams(0, Ui.dp(mainActivityActivity, 38.0f), 1.0f));
                    } else {
                        String str2 = String.format(Locale.US, "%04d-%02d-%02d", Integer.valueOf(this.calYear), Integer.valueOf(this.calMonth + MODE_CART), Integer.valueOf(i5));
                        actualMaximum = actualMaximum;
                        linearLayoutRow3.addView(dayCell(str2, i5, mapSalesByDay.get(str2)), new LinearLayout.LayoutParams(0, Ui.dp(mainActivityActivity, 38.0f), 1.0f));
                        i5 += MODE_CART;
                    }
                    i7 += MODE_CART;
                    actualMaximum = actualMaximum;
                    i = 7;
                }
                int i8 = actualMaximum;
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                layoutParams.topMargin = Ui.dp(mainActivityActivity, 1.0f);
                linearLayoutCard.addView(linearLayoutRow3, layoutParams);
                i6 += MODE_CART;
                actualMaximum = i8;
                i = 7;
            }
        }
        double[] summary = this.viewMode == VIEW_YEAR ? db.totalsForYear(String.valueOf(this.calYear)) : dArr;
        String summaryText;
        if (summary[0] == 0.0d) {
            summaryText = this.viewMode == VIEW_YEAR ? "Sin ventas este año" : "Sin ventas este mes";
        } else {
            summaryText = Ui.qty(summary[0]) + " ventas  -  ingresos " + Ui.money(mainActivityActivity, summary[MODE_CART]) + "  -  ganancia " + Ui.money(mainActivityActivity, summary[2]);
        }
        linearLayoutCard.addView(Ui.tv(mainActivityActivity, summaryText, 10.0f, Ui.DIM, false), marginTop(mainActivityActivity, 8));
        return linearLayoutCard;
    }

    private View dayCell(final String str, int i, Db.DayStat dayStat) {
        MainActivity mainActivityActivity = activity();
        boolean zEquals = str.equals(this.date);
        boolean zEquals2 = str.equals(Db.today());
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setGravity(17);
        if (zEquals) {
            linearLayoutColumn.setBackground(Ui.ripple(mainActivityActivity, Ui.ACCENT, 10.0f, 1157627903));
        } else if (zEquals2) {
            linearLayoutColumn.setBackground(Ui.rippleOutline(mainActivityActivity, 0, Ui.ACCENT, 10.0f, 587202559));
        } else {
            linearLayoutColumn.setBackground(Ui.ripple(mainActivityActivity, 0, 10.0f, 587202559));
        }
        linearLayoutColumn.setClickable(true);
        TextView textViewTv = Ui.tv(mainActivityActivity, String.valueOf(i), 13.0f, (!zEquals && dayStat == null) ? Ui.DIM : -1, zEquals || dayStat != null);
        textViewTv.setGravity(17);
        linearLayoutColumn.addView(textViewTv);
        if (dayStat != null) {
            View view = new View(mainActivityActivity);
            view.setBackground(Ui.bg(mainActivityActivity, zEquals ? -1 : Ui.GREEN, 4.0f));
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 4.0f), Ui.dp(mainActivityActivity, 4.0f));
            layoutParams.topMargin = Ui.dp(mainActivityActivity, 1.0f);
            linearLayoutColumn.addView(view, layoutParams);
        }
        linearLayoutColumn.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.30
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                SalesScreen.this.date = str;
                SalesScreen.this.refresh();
            }
        });
        return linearLayoutColumn;
    }

    private String dateText() {
        String str = this.date.equals(Db.today()) ? "Hoy - " : "";
        try {
            return str + new SimpleDateFormat("EEE d MMM yyyy", new Locale("es", "ES")).format(new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(this.date));
        } catch (Exception e) {
            return str + this.date;
        }
    }

    private String reportScopeText() {
        if (this.viewMode == VIEW_YEAR) {
            return "Reportes de Ventas del año: " + this.calYear;
        }
        if (this.viewMode == VIEW_MONTH) {
            return "Reportes de Ventas del Mes: " + monthLabel();
        }
        return "Reporte de Ventas del Día: " + Ui.prettyShortDate(this.date);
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

    private LinearLayout stat(String str, String str2, int i) {
        MainActivity mainActivityActivity = activity();
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setGravity(17);
        TextView textViewTv = Ui.tv(mainActivityActivity, str, 10.0f, Ui.DIM, true);
        textViewTv.setGravity(17);
        textViewTv.setLetterSpacing(0.08f);
        TextView textViewTv2 = Ui.tv(mainActivityActivity, str2, 16.0f, i, true);
        textViewTv2.setGravity(17);
        linearLayoutColumn.addView(textViewTv);
        linearLayoutColumn.addView(textViewTv2, marginTop(mainActivityActivity, 4));
        return linearLayoutColumn;
    }

    private LinearLayout.LayoutParams weight(Activity activity, float f) {
        return new LinearLayout.LayoutParams(0, -2, f);
    }

    private LinearLayout.LayoutParams weight(Activity activity, float f, int i, int i2) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, f);
        layoutParams.setMargins(Ui.dp(activity, i), 0, Ui.dp(activity, i2), 0);
        return layoutParams;
    }

    private LinearLayout.LayoutParams marginTop(Activity activity, int i) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = Ui.dp(activity, i);
        return layoutParams;
    }

    private void promptWhatsAppShare(final Db.SaleGroup saleGroup) {
        final MainActivity a = activity();
        Ui.builder(a).setTitle("Enviar por WhatsApp")
            .setItems(new String[]{"Cliente registrado", "Introducir número"}, new android.content.DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface d, int which) {
                    if (which == 0) {
                        showRegisteredCustomersForWhatsApp(saleGroup);
                    } else {
                        showEnterNumberDialog(saleGroup);
                    }
                }
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    private void showEnterNumberDialog(final Db.SaleGroup saleGroup) {
        final MainActivity a = activity();
        LinearLayout col = Ui.column(a);
        col.setPadding(Ui.dp(a, 20), Ui.dp(a, 4), Ui.dp(a, 20), Ui.dp(a, 4));
        final EditText input = Ui.input(a, "Número de WhatsApp", "");
        field(col, "Número", input);
        ScrollView scroll = new ScrollView(a);
        scroll.addView(col);
        Modal m = Ui.builder(a).setTitle("Introducir número").setView(scroll)
            .setPositiveButton("Enviar", null).setNegativeButton("Cancelar", null).create();
        m.setOnShowListener(new android.content.DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface di) {
                m.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String num = input.getText().toString().trim().replaceAll("[^0-9]", "");
                        if (num.isEmpty()) {
                            Ui.toast(a, "Escribe un número");
                            return;
                        }
                                                    m.dismiss();
                            sendWhatsAppReceipt(saleGroup, num);
                    }
                });
            }
        });
        m.show();
        Ui.decorateDialog(m);
    }

    private void showRegisteredCustomersForWhatsApp(final Db.SaleGroup saleGroup) {
        final MainActivity a = activity();
        final List<Db.Customer> all = Db.get(a).customers();
        final LinearLayout col = Ui.column(a);
        col.setPadding(Ui.dp(a, 20), Ui.dp(a, 4), Ui.dp(a, 20), Ui.dp(a, 4));
        final EditText filter = Ui.input(a, "Filtrar cliente", "");
        field(col, "Filtrar", filter);
        final LinearLayout list = Ui.column(a);
        col.addView(list, marginTop(a, 8));
        final ScrollView scroll = new ScrollView(a);
        scroll.addView(col);
        final Modal m = Ui.builder(a).setTitle("Cliente registrado").setView(scroll)
            .setNegativeButton("Cancelar", null).create();
        final Runnable[] rebuild = new Runnable[1];
        rebuild[0] = new Runnable() {
            @Override
            public void run() {
                list.removeAllViews();
                String q = filter.getText().toString().trim().toLowerCase();
                for (final Db.Customer c : all) {
                    if (!q.isEmpty() && !c.name.toLowerCase().contains(q)) continue;
                    TextView item = Ui.tv(a, c.name, 13.0f, Ui.TEXT, false);
                    Ui.iconText(item, "\uf007", c.name);
                    item.setPadding(Ui.dp(a, 12), Ui.dp(a, 10), Ui.dp(a, 12), Ui.dp(a, 10));
                    item.setBackground(Ui.ripple(a, Ui.CARD2, 10.0f, 587202559));
                    item.setClickable(true);
                    item.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            String num = (c.whatsapp == null || c.whatsapp.trim().isEmpty()) ? c.phone : c.whatsapp;
                            num = num.replaceAll("[^0-9]", "");
                            if (num.isEmpty()) {
                                Ui.toast(a, "El cliente no tiene número");
                                return;
                            }
                            m.dismiss();
                            sendWhatsAppReceipt(saleGroup, num);
                        }
                    });
                    list.addView(item, new LinearLayout.LayoutParams(-1, -2));
                }
                if (list.getChildCount() == 0) {
                    list.addView(Ui.tv(a, "Sin clientes", 12.0f, Ui.DIM, false));
                }
            }
        };
        filter.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { rebuild[0].run(); }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });
        m.setOnShowListener(new android.content.DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface di) { rebuild[0].run(); }
        });
        m.show();
        Ui.decorateDialog(m);
    }

    private void sendWhatsAppReceipt(final Db.SaleGroup saleGroup, final String number) {
        final MainActivity a = activity();
        final String text = buildWhatsAppText(saleGroup);
        final String digits = (number == null) ? "" : number.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            Ui.toast(a, "Número inválido");
            return;
        }
        Ui.builder(a).setTitle("¿Qué enviar por WhatsApp?")
            .setItems(new String[]{"Texto plano", "PDF", "Ambos"}, new android.content.DialogInterface.OnClickListener() {
                @Override
                public void onClick(android.content.DialogInterface d, int which) {
                    if (which == 0 || which == 2) {
                        try {
                            android.content.Intent link = new android.content.Intent(android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse("https://api.whatsapp.com/send?phone=" + digits + "&text=" + android.net.Uri.encode(text)));
                            a.startActivity(link);
                        } catch (Exception ignored) {
                        }
                    }
                    if (which == 1 || which == 2) {
                        generateReceiptPdfFile(saleGroup, receiptCacheFile(a, saleGroup), new PdfResult() {
                            @Override
                            public void onFinished(File file, String error) {
                                if (error != null) {
                                    Ui.toast(a, "No se pudo generar PDF: " + error);
                                    return;
                                }
                                sharePdfFile(a, file, saleGroup, "whatsapp", null, null);
                            }
                        });
                    }
                }
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    private String buildWhatsAppText(Db.SaleGroup saleGroup) {
        MainActivity a = activity();
        Db db = Db.get(a);
        String template = db.waMessage();
        String msg = template.replace("{negocio}", safe(db.business()))
            .replace("{direccion}", safe(db.address()))
            .replace("{telefono}", safe(db.phone()))
            .replace("{correo}", safe(db.email()))
            .replace("{whatsapp}", safe(db.whatsapp()));
        StringBuilder sb = new StringBuilder();
        sb.append(msg).append("\n");
        sb.append("------------------------------\n");
        sb.append(buildPlainReceipt(saleGroup));
        return sb.toString();
    }

    private String safe(String s) { return s == null ? "" : s.trim(); }

    private String buildPlainReceipt(Db.SaleGroup sg) {
        return ReceiptText.build(activity(), sg);
    }

    private void field(LinearLayout linearLayout, String str, View view) {
        MainActivity mainActivityActivity = activity();
        linearLayout.addView(Ui.tv(mainActivityActivity, str, 11.0f, Ui.DIM, false), marginTop(mainActivityActivity, 12));
        linearLayout.addView(view, marginTop(mainActivityActivity, 5));
    }
}
