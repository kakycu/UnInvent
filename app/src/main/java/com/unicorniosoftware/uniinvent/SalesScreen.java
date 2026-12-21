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
import android.view.View;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import java.io.ByteArrayOutputStream;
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
    private final HashMap<Long, TextView> badges;
    private int calMonth;
    private int calYear;
    private final List<CartLine> cart;
    private LinearLayout cartBox;
    private String cartQuery;
    private String date;
    private LinearLayout gridBox;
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
        linearLayoutColumn.addView(linearLayoutRow);
        linearLayoutColumn.addView(calendarCard(), marginTop(mainActivityActivity, 12));
        linearLayoutColumn.addView(Ui.tv(mainActivityActivity, dateText(), 12.0f, Ui.DIM, false), marginTop(mainActivityActivity, 12));
        double[] dArr = db.totalsForDate(this.date);
        List<Db.SaleGroup> listSaleGroupsForDate = db.saleGroupsForDate(this.date);
        LinearLayout linearLayoutCard = Ui.card(mainActivityActivity);
        linearLayoutCard.setOrientation(0);
        linearLayoutCard.addView(stat("Ingresos", Ui.money(mainActivityActivity, dArr[MODE_CART]), -1), weight(mainActivityActivity, 1.0f));
        linearLayoutCard.addView(stat("Ganancia", Ui.money(mainActivityActivity, dArr[2]), Ui.GREEN), weight(mainActivityActivity, 1.0f));
        linearLayoutCard.addView(stat("Recuperado", Ui.money(mainActivityActivity, dArr[4]), Ui.AMBER), weight(mainActivityActivity, 1.0f));
        linearLayoutCard.addView(stat("Ventas", String.valueOf(listSaleGroupsForDate.size()), Ui.ACCENT), weight(mainActivityActivity, 1.0f));
        linearLayoutColumn.addView(linearLayoutCard, marginTop(mainActivityActivity, 8));
        TextView textViewButton2 = Ui.button(mainActivityActivity, "+  Nueva venta", true, 50.0f);
        textViewButton2.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SalesScreen.this.mode = SalesScreen.MODE_CART;
                SalesScreen.this.refresh();
            }
        });
        linearLayoutColumn.addView(textViewButton2, marginTop(mainActivityActivity, 10));
        linearLayoutColumn.addView(Ui.section(mainActivityActivity, "Ventas del día"), marginTop(mainActivityActivity, 18));
        if (!listSaleGroupsForDate.isEmpty()) {
            linearLayoutColumn.addView(Ui.tv(mainActivityActivity, "Toca una venta para ver el detalle; mantén pulsada para eliminarla.", 10.0f, Ui.DIM, false), marginTop(mainActivityActivity, 4));
        }
        if (listSaleGroupsForDate.isEmpty()) {
            LinearLayout linearLayoutCard2 = Ui.card(mainActivityActivity);
            linearLayoutCard2.addView(Ui.tv(mainActivityActivity, "Sin ventas este día", 14.0f, Ui.DIM, true));
            linearLayoutCard2.addView(Ui.tv(mainActivityActivity, "Elige otro día en el calendario o registra una nueva venta.", 11.0f, Ui.DIM, false), marginTop(mainActivityActivity, 3));
            linearLayoutColumn.addView(linearLayoutCard2, marginTop(mainActivityActivity, 8));
        } else {
            Iterator<Db.SaleGroup> it = listSaleGroupsForDate.iterator();
            while (it.hasNext()) {
                linearLayoutColumn.addView(groupCard(it.next()), marginTop(mainActivityActivity, 8));
            }
        }
        scrollView.addView(linearLayoutColumn);
        addView(scrollView, new LinearLayout.LayoutParams(-1, -1));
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
        boolean zEquals = "fiado".equals(saleGroup.payment);
        int i = 3;
        linearLayoutColumn3.addView(Ui.pill(mainActivityActivity, zEquals ? "FIADO" : "EFECTIVO", zEquals ? Ui.AMBER : Ui.GREEN), marginTop(mainActivityActivity, 3));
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
            linearLayoutRow2.addView(Ui.tv(mainActivityActivity, Ui.money(mainActivityActivity, sale.total), 11.0f, Ui.DIM, false));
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
        linearLayoutCard.addView(Ui.tv(mainActivityActivity, "Fecha: " + Ui.prettyShortDate(saleGroup.date) + (timeText(saleGroup.createdAt).length() > 0 ? "  -  " + timeText(saleGroup.createdAt) : "") + "\nForma de pago: " + paymentLabel(saleGroup.payment) + "\nGanancia: " + Ui.money(mainActivityActivity, saleGroup.profit), 12.0f, Ui.DIM, false), marginTop(mainActivityActivity, 6));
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
            linearLayoutRow.addView(Ui.tv(mainActivityActivity, Ui.money(mainActivityActivity, sale.total), 13.0f, Ui.TEXT, true));
            linearLayoutColumn.addView(linearLayoutRow, marginTop(mainActivityActivity, 6));
            f = 12.0f;
            i = -1;
            z = true;
        }
        if (saleGroup.debtId > 0 && (debt = db.debt(saleGroup.debtId)) != null) {
            LinearLayout linearLayoutCard2 = Ui.card(mainActivityActivity);
            linearLayoutCard2.setBackground(Ui.stroke(mainActivityActivity, -14476789, 1727372811, 14.0f, 1.0f));
            int i2 = Ui.AMBER;
            linearLayoutCard2.addView(Ui.tv(mainActivityActivity, "Deuda asociada", 11.0f, Ui.AMBER, true));
            linearLayoutCard2.addView(Ui.tv(mainActivityActivity, debt.customerName + "  -  saldo " + Ui.money(mainActivityActivity, debt.balance()), 14.0f, Ui.TEXT, true), marginTop(mainActivityActivity, 3));
            String str = debt.isPaid() ? "Pagada" : "Pendiente";
            if (debt.isPaid()) {
                i2 = Ui.GREEN;
            }
            linearLayoutCard2.addView(Ui.tv(mainActivityActivity, str, 10.0f, i2, false), marginTop(mainActivityActivity, 2));
            linearLayoutColumn.addView(linearLayoutCard2, marginTop(mainActivityActivity, 12));
        }
        TextView pdfButton = Ui.button(mainActivityActivity, "Generar recibo PDF", false, 46.0f);
        pdfButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SalesScreen.this.generateReceiptPdf(saleGroup);
            }
        });
        linearLayoutColumn.addView(pdfButton, marginTop(mainActivityActivity, 12));
        TextView textViewButton = Ui.button(mainActivityActivity, "Eliminar venta", false, 46.0f);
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
        this.currentSaleDetailDialog = Ui.builder(mainActivityActivity).setTitle("Detalle de la venta").setView(scrollView).setNegativeButton("Cerrar", (DialogInterface.OnClickListener) null).create();
        this.currentSaleDetailDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                SalesScreen.this.currentSaleDetailDialog = null;
            }
        });
        this.currentSaleDetailDialog.show();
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
        int i = 0;
        while (i < list.size()) {
            LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
            linearLayoutRow.addView(productCard(list.get(i)), weight(mainActivityActivity, 1.0f, 0, 5));
            int i2 = i + MODE_CART;
            if (i2 < list.size()) {
                linearLayoutRow.addView(productCard(list.get(i2)), weight(mainActivityActivity, 1.0f, 5, 0));
            } else {
                linearLayoutRow.addView(new View(mainActivityActivity), weight(mainActivityActivity, 1.0f, 5, 0));
            }
            this.gridBox.addView(linearLayoutRow, marginTop(mainActivityActivity, i == 0 ? 0 : 8));
            i += 2;
        }
        updateBadges();
    }

    private View productCard(final Db.Product product) {
        MainActivity mainActivityActivity = activity();
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setBackground(Ui.rippleOutline(mainActivityActivity, Ui.CARD, Ui.HAIR, 14.0f, 352321535));
        linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 10.0f));
        linearLayoutColumn.setClickable(true);
        LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
        TextView textViewTv = Ui.tv(mainActivityActivity, product.name, 13.0f, Ui.TEXT, true);
        textViewTv.setMaxLines(2);
        textViewTv.setEllipsize(TextUtils.TruncateAt.END);
        linearLayoutRow.addView(textViewTv, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewTv2 = Ui.tv(mainActivityActivity, "0", 10.0f, -1, true);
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
        TextView textViewTv3 = Ui.faIcon(mainActivityActivity, "\uf067", -1, 16.0f);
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
            textViewTv5.setBackground(Ui.ripple(mainActivityActivity, 523993846, 8.0f, 587202559));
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
            d += cartLine.qty * cartLine.price;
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
        final MainActivity mainActivityActivity = activity();
        if (this.cart.isEmpty()) {
            Ui.toast(mainActivityActivity, "El carrito está vacío");
            return;
        }
        for (CartLine cartLine : this.cart) {
            if (cartLine.qty <= 0.0d) {
                Ui.toast(mainActivityActivity, "La cantidad de " + cartLine.product.name + " debe ser mayor que 0");
                return;
            }
        }
        final double dCartTotal = cartTotal();
        if (dCartTotal <= 0.0d) {
            Ui.toast(mainActivityActivity, "Escribe el precio de venta de los productos");
            return;
        }
        final String[] strArr = {"efectivo"};
        final long[] jArr = {0};
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 20.0f), Ui.dp(mainActivityActivity, 4.0f), Ui.dp(mainActivityActivity, 20.0f), 0);
        LinearLayout linearLayoutCard = Ui.card(mainActivityActivity);
        for (CartLine cartLine2 : this.cart) {
            LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
            TextView textViewTv = Ui.tv(mainActivityActivity, Ui.qty(cartLine2.qty) + " x " + cartLine2.product.name, 12.0f, Ui.DIM, false);
            textViewTv.setSingleLine(true);
            textViewTv.setEllipsize(TextUtils.TruncateAt.END);
            linearLayoutRow.addView(textViewTv, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayoutRow.addView(Ui.tv(mainActivityActivity, Ui.money(mainActivityActivity, Db.round2(cartLine2.qty * cartLine2.price)), 12.0f, Ui.TEXT, true));
            linearLayoutCard = linearLayoutCard;
            linearLayoutCard.addView(linearLayoutRow, marginTop(mainActivityActivity, 4));
        }
        View viewDivider = Ui.divider(mainActivityActivity);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, Ui.dp(mainActivityActivity, 1.0f));
        layoutParams.topMargin = Ui.dp(mainActivityActivity, 9.0f);
        linearLayoutCard.addView(viewDivider, layoutParams);
        LinearLayout linearLayoutRow2 = Ui.row(mainActivityActivity);
        linearLayoutRow2.setPadding(0, Ui.dp(mainActivityActivity, 9.0f), 0, 0);
        linearLayoutRow2.addView(Ui.tv(mainActivityActivity, "TOTAL", 11.0f, Ui.DIM, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutRow2.addView(Ui.tv(mainActivityActivity, Ui.money(mainActivityActivity, dCartTotal), 22.0f, Ui.TEXT, true));
        linearLayoutCard.addView(linearLayoutRow2);
        linearLayoutColumn.addView(linearLayoutCard);
        linearLayoutColumn.addView(Ui.section(mainActivityActivity, "Forma de pago"), marginTop(mainActivityActivity, 16));
        final String[] paymentKeys = {"efectivo", "transferencia", "cheque", "pago en linea", "fiado"};
        final String[] paymentLabels = {"Efectivo", "Transferencia", "Cheque", "Pago en Línea", "Fiado"};
        final TextView paymentButton = Ui.tv(mainActivityActivity, "Forma de pago: Efectivo", 13.0f, Ui.TEXT, true);
        paymentButton.setPadding(Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 10.0f));
        paymentButton.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
        paymentButton.setClickable(true);
        linearLayoutColumn.addView(paymentButton, marginTop(mainActivityActivity, 7));
        final LinearLayout linearLayoutColumn2 = Ui.column(mainActivityActivity);
        final EditText editTextNumber = Ui.number(mainActivityActivity, "Opcional", "");
        final TextView textViewTv2 = Ui.tv(mainActivityActivity, "Cambio: —", 12.0f, Ui.DIM, true);
        field(linearLayoutColumn2, "Efectivo recibido", editTextNumber);
        LinearLayout linearLayoutRow4 = Ui.row(mainActivityActivity);
        TextView textViewTv3 = Ui.tv(mainActivityActivity, "Exacto (" + Ui.money(mainActivityActivity, dCartTotal) + ")", 11.0f, Ui.ACCENT, true);
        Ui.iconText(textViewTv3, "\uf058", "Exacto (" + Ui.money(mainActivityActivity, dCartTotal) + ")");
        textViewTv3.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 6.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 6.0f));
        textViewTv3.setBackground(Ui.ripple(mainActivityActivity, 523993846, 10.0f, 587202559));
        textViewTv3.setClickable(true);
        textViewTv3.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.19
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                editTextNumber.setText(Ui.num(dCartTotal));
                EditText editText = editTextNumber;
                editText.setSelection(editText.getText().length());
            }
        });
        linearLayoutRow4.addView(textViewTv3);
        linearLayoutColumn2.addView(linearLayoutRow4, marginTop(mainActivityActivity, 6));
        linearLayoutColumn2.addView(textViewTv2, marginTop(mainActivityActivity, 8));
        editTextNumber.addTextChangedListener(new TextWatcher() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.20
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                double d = Ui.parse(editable.toString());
                if (d <= 0.0d) {
                    textViewTv2.setTextColor(Ui.DIM);
                    textViewTv2.setText("Cambio: —");
                } else if (0.005d + d >= dCartTotal) {
                    textViewTv2.setTextColor(Ui.GREEN);
                    textViewTv2.setText("Cambio: " + Ui.money(mainActivityActivity, Db.round2(d - dCartTotal)));
                } else {
                    textViewTv2.setTextColor(Ui.RED);
                    textViewTv2.setText(Ui.boldPrefix("Falta: ", Ui.money(mainActivityActivity, Db.round2(dCartTotal - d))));
                }
            }
        });
        linearLayoutColumn.addView(linearLayoutColumn2, marginTop(mainActivityActivity, 4));
        final LinearLayout linearLayoutColumn3 = Ui.column(mainActivityActivity);
        final EditText editTextInput = Ui.input(mainActivityActivity, "Nombre del cliente", "");
        final EditText editTextInput2 = Ui.input(mainActivityActivity, "Opcional: AAAA-MM-DD", "");
        LinearLayout dueRow = Ui.row(mainActivityActivity);
        dueRow.addView(editTextInput2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView calBtn = Ui.faIcon(mainActivityActivity, "\uf073", Ui.ACCENT, 16.0f);
        calBtn.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f));
        calBtn.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
        calBtn.setClickable(true);
        calBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Ui.openDatePicker(mainActivityActivity, editTextInput2);
            }
        });
        dueRow.addView(calBtn, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 40.0f), Ui.dp(mainActivityActivity, 40.0f)));
        final EditText editTextInput3 = Ui.input(mainActivityActivity, "Ej: fiado de la semana", "");
        editTextInput.setContentDescription("campo_cliente_venta");
        LinearLayout customerRow = Ui.row(mainActivityActivity);
        customerRow.addView(editTextInput, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView customerBtn = Ui.faIcon(mainActivityActivity, "\uf078", Ui.DIM, 14.0f);
        customerBtn.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f));
        customerBtn.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
        customerBtn.setClickable(true);
        customerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                List<Db.Customer> customers = Db.get(mainActivityActivity).customers();
                if (customers.isEmpty()) {
                    Ui.toast(mainActivityActivity, "No hay clientes");
                    return;
                }
                String[] names = new String[customers.size()];
                for (int i = 0; i < customers.size(); i++) {
                    names[i] = customers.get(i).name;
                }
                Ui.builder(mainActivityActivity).setTitle("Seleccionar cliente").setItems(names, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialogInterface, int i) {
                        Db.Customer c = customers.get(i);
                        jArr[0] = c.id;
                        editTextInput.setText(c.name);
                        EditText e = editTextInput;
                        e.setSelection(e.getText().length());
                    }
                }).setNegativeButton("Cerrar", (android.content.DialogInterface.OnClickListener) null).show();
            }
        });
        customerRow.addView(customerBtn, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 40.0f), Ui.dp(mainActivityActivity, 40.0f)));
        field(linearLayoutColumn3, "Cliente", customerRow);
        linearLayoutColumn3.addView(customerChips(editTextInput, jArr), marginTop(mainActivityActivity, 7));
        field(linearLayoutColumn3, "Vence (opcional)", dueRow);
        field(linearLayoutColumn3, "Nota (opcional)", editTextInput3);
        linearLayoutColumn3.setVisibility(8);
        linearLayoutColumn.addView(linearLayoutColumn3, marginTop(mainActivityActivity, 4));
        final Runnable runnable = new Runnable() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.21
            @Override // java.lang.Runnable
            public void run() {
                boolean isFiado = "fiado".equals(strArr[0]);
                linearLayoutColumn2.setVisibility(isFiado ? 8 : 0);
                linearLayoutColumn3.setVisibility(isFiado ? 0 : 8);
                String label = strArr[0];
                for (int i = 0; i < paymentKeys.length; i++) {
                    if (paymentKeys[i].equals(strArr[0])) {
                        label = paymentLabels[i];
                        break;
                    }
                }
                paymentButton.setText("Forma de pago: " + label);
            }
        };
        paymentButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Ui.builder(mainActivityActivity).setTitle("Forma de pago").setItems(paymentLabels, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialogInterface, int i) {
                        strArr[0] = paymentKeys[i];
                        runnable.run();
                    }
                }).setNegativeButton("Cerrar", (android.content.DialogInterface.OnClickListener) null).show();
            }
        });
        runnable.run();
        ScrollView scrollView = new ScrollView(mainActivityActivity);
        scrollView.addView(linearLayoutColumn);
        final Modal alertDialogCreate = Ui.builder(mainActivityActivity).setTitle("Cobrar venta").setView(scrollView).setPositiveButton("Registrar venta", (DialogInterface.OnClickListener) null).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).create();
        alertDialogCreate.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.24
            @Override // android.content.DialogInterface.OnShowListener
            public void onShow(DialogInterface dialogInterface) {
                alertDialogCreate.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.24.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        boolean zEquals = "fiado".equals(strArr[0]);
                        String strTrim = editTextInput.getText().toString().trim();
                        String strTrim2 = editTextInput2.getText().toString().trim();
                        if (zEquals && strTrim.isEmpty()) {
                            Ui.toast(mainActivityActivity, "Escribe el nombre del cliente");
                            return;
                        }
                        if (zEquals && !strTrim2.isEmpty() && !Ui.validDate(strTrim2)) {
                            Ui.toast(mainActivityActivity, "Vencimiento inválido (AAAA-MM-DD)");
                            return;
                        }
                        if (zEquals && !strTrim2.isEmpty() && strTrim2.compareTo(Db.today()) < 0) {
                            Ui.toast(mainActivityActivity, "El vencimiento no puede ser anterior a la fecha de la venta");
                            return;
                        }
                        long j = jArr[0];
                        long j2 = 0;
                        Db.Customer customer = j > 0 ? Db.get(mainActivityActivity).customer(j) : null;
                        if (customer != null && customer.name.equalsIgnoreCase(strTrim)) {
                            j2 = j;
                        }
                        ArrayList arrayList = new ArrayList();
                        for (CartLine cartLine3 : SalesScreen.this.cart) {
                            arrayList.add(new Db.SaleItem(cartLine3.product.id, cartLine3.qty, cartLine3.price));
                            strTrim = strTrim;
                        }
                        String str = strTrim;
                        Db.SaleResult saleResultRegisterSale = Db.get(mainActivityActivity).registerSale(arrayList, strArr[0], j2, str, strTrim2, editTextInput3.getText().toString());
                        if (saleResultRegisterSale.error != null) {
                            Ui.toast(mainActivityActivity, saleResultRegisterSale.error);
                            return;
                        }
                        alertDialogCreate.dismiss();
                        int size = SalesScreen.this.cart.size();
                        SalesScreen.this.cart.clear();
                        SalesScreen.this.cartQuery = "";
                        SalesScreen.this.payment = "efectivo";
                        SalesScreen.this.mode = 0;
                        String str2 = "Venta registrada: " + Ui.money(mainActivityActivity, dCartTotal);
                        if (size > SalesScreen.MODE_CART) {
                            str2 = str2 + " (" + size + " productos)";
                        }
                        if (zEquals) {
                            str2 = str2 + " - fiada a " + str;
                        }
                        Ui.toast(mainActivityActivity, str2);
                        SalesScreen.this.activity().refreshAll();
                    }
                });
            }
        });
        alertDialogCreate.show();
        Ui.decorateDialog(alertDialogCreate);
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
        if (key == null) return "Efectivo";
        if (key.equals("transferencia")) return "Transferencia";
        if (key.equals("cheque")) return "Cheque";
        if (key.equals("pago en linea")) return "Pago en Línea";
        if (key.equals("fiado")) return "Fiado";
        return "Efectivo";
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
.page { padding: 16mm 0 18mm; }
.ticket { position: relative; width: 88mm; margin: 0 auto; padding: 10mm 7mm 9mm; background: #fff; filter: drop-shadow(0 2.5mm 3.5mm rgba(25, 35, 50, .22)); }
.ticket::before, .ticket::after { content: ""; position: absolute; left: 0; right: 0; height: 2.6mm; background-repeat: repeat-x; background-size: 3.6mm 2.6mm; }
.ticket::before { top: -2.55mm; background-image: radial-gradient(circle at 50% 100%, #fff 0, #fff 1.75mm, transparent 1.8mm); }
.ticket::after { bottom: -2.55mm; background-image: radial-gradient(circle at 50% 0%, #fff 0, #fff 1.75mm, transparent 1.8mm); }
.shop-name { text-align: center; font-size: 20pt; font-weight: 800; letter-spacing: 1.4px; line-height: 1.1; text-transform: uppercase; word-break: break-word; }
.shop-contact { margin-top: 2.5mm; text-align: center; color: #555d68; font-size: 8.5pt; line-height: 1.55; }
.shop-contact .lbl { color: #7a828d; font-weight: 600; }
.stars { margin: 3.2mm 0; overflow: hidden; white-space: nowrap; text-align: center; color: #3a3f47; font-family: "Courier New", Courier, monospace; font-size: 10pt; font-weight: 700; line-height: 1; }
.doc-title { text-align: center; font-size: 12pt; font-weight: 600; letter-spacing: 2.5px; text-transform: uppercase; }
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
  <div class="ticket">
    <div class="shop-name">__BUSINESS__</div>
    __CONTACT__
    <div class="stars">* * * * * * * * * * * * * * * * * *</div>
    <div class="doc-title">Recibo de venta</div>
    <div class="stars">* * * * * * * * * * * * * * * * * *</div>
    <div class="meta">
      <div class="meta-row"><span class="k">Folio</span><span class="v">#__FOLIO__</span></div>
      <div class="meta-row"><span class="k">Fecha</span><span class="v">__DATE__</span></div>
      <div class="meta-row"><span class="k">Hora</span><span class="v">__TIME__</span></div>
      <div class="meta-row"><span class="k">Artículos</span><span class="v">__LINES__ · __UNITS__ uds.</span></div>
    </div>
    <div class="items-head"><span class="col-qty">Cant</span><span class="col-desc">Producto</span><span class="col-unit">P. Unit</span><span class="col-total">Total</span></div>
    <div class="items">__ITEMS__</div>
    <div class="stars">* * * * * * * * * * * * * * * * * *</div>
    <div class="total-row"><span>Total</span><span class="v">__TOTAL__</span></div>
    __SUMMARY_ROWS__
    __CUSTOMER__
    <div class="codes">__CODES__</div>
    <div class="thanks">¡Gracias por su compra!</div>
    <div class="footer-note">Conserve este recibo para cualquier aclaración o cambio.</div>
  </div>
</div>
</body>
</html>
""";
    private String buildReceiptHtml(android.content.Context ctx, Db.SaleGroup saleGroup, String business) {
        Db db = Db.get(ctx);
        StringBuilder items = new StringBuilder();
        for (Db.Sale sale : saleGroup.lines) {
            items.append("<div class=\"item\">")
                .append("<span class=\"col-qty\">").append(escapeHtml(Ui.qty(sale.qty))).append("</span>")
                .append("<span class=\"col-desc\">").append(escapeHtml(sale.productName)).append("</span>")
                .append("<span class=\"col-unit\">").append(escapeHtml(Ui.money(ctx, sale.unitPrice))).append("</span>")
                .append("<span class=\"col-total\">").append(escapeHtml(Ui.money(ctx, sale.total))).append("</span>")
                .append("</div>");
        }
        String payment = paymentLabel(saleGroup.payment);
        Db.Debt debt = saleGroup.debtId > 0 ? db.debt(saleGroup.debtId) : null;
        String html = HTML_RECEIPT
            .replace("__BUSINESS__", escapeHtml(business))
            .replace("__CONTACT__", receiptContactBlock(db))
            .replace("__FOLIO__", String.valueOf(saleGroup.groupId))
            .replace("__DATE__", escapeHtml(receiptDate(saleGroup)))
            .replace("__TIME__", escapeHtml(receiptTime(saleGroup)))
            .replace("__LINES__", String.valueOf(saleGroup.lines.size()))
            .replace("__UNITS__", escapeHtml(Ui.qty(saleGroup.units())))
            .replace("__ITEMS__", items.toString())
            .replace("__TOTAL__", escapeHtml(Ui.money(ctx, saleGroup.total)))
            .replace("__SUMMARY_ROWS__", receiptSummaryRows(ctx, saleGroup, payment))
            .replace("__CUSTOMER__", receiptCustomerBlock(ctx, debt))
            .replace("__CODES__", receiptCodes(saleGroup, business, db));
        return html;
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

    private String receiptSummaryRows(android.content.Context ctx, Db.SaleGroup saleGroup, String payment) {
        if ("fiado".equals(saleGroup.payment)) {
            return "<div class=\"row\"><span class=\"k\">Forma de pago</span><span class=\"v\">" + escapeHtml(payment) + "</span></div>";
        }
        return "<div class=\"row\"><span class=\"k\">" + escapeHtml(payment) + "</span><span class=\"v\">" + escapeHtml(Ui.money(ctx, saleGroup.total)) + "</span></div>";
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

    private void generateReceiptPdf(Db.SaleGroup saleGroup) {
        this.pendingPdfGroup = saleGroup;
        android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT_TREE);
        activity().startActivityForResult(intent, MainActivity.REQ_PICK_PDF_FOLDER);
    }

    public void onPdfFolderPicked(android.net.Uri treeUri) {
        final MainActivity a = activity();
        Db.SaleGroup saleGroup = this.pendingPdfGroup;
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
            final String business = Db.get(a).business() == null || Db.get(a).business().trim().isEmpty() ? "Mi negocio" : Db.get(a).business().trim();
            final String html = buildReceiptHtml(a, saleGroup, business);
            this.pdfWebView = new android.webkit.WebView(a);
            this.pdfWebView.setVisibility(android.view.View.INVISIBLE);
            android.view.ViewGroup root = (android.view.ViewGroup) a.findViewById(android.R.id.content);
            root.addView(this.pdfWebView, new android.view.ViewGroup.LayoutParams(1, 1));
            this.pdfWebView.setWebViewClient(new android.webkit.WebViewClient() {
                @Override
                public void onPageFinished(android.webkit.WebView view, String url) {
                    view.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                final android.print.PrintDocumentAdapter adapter = view.createPrintDocumentAdapter("Recibo");
                                android.print.PrintAttributes attrs = new android.print.PrintAttributes.Builder()
                                        .setMediaSize(android.print.PrintAttributes.MediaSize.ISO_A4)
                                        .setResolution(new android.print.PrintAttributes.Resolution("pdf", "pdf", 300, 300))
                                        .setMinMargins(android.print.PrintAttributes.Margins.NO_MARGINS)
                                        .build();
                                final android.os.CancellationSignal cancel = new android.os.CancellationSignal();
                                adapter.onLayout(null, attrs, cancel, new android.print.PdfLayoutCallback() {
                                    @Override
                                    public void onLayoutFinished(android.print.PrintDocumentInfo info, boolean changed) {
                                        try {
                                            final android.os.ParcelFileDescriptor pfd = a.getContentResolver().openFileDescriptor(newUri, "w");
                                            adapter.onWrite(new android.print.PageRange[]{android.print.PageRange.ALL_PAGES}, pfd, cancel, new android.print.PdfWriteCallback() {
                                                @Override
                                                public void onWriteFinished(android.print.PageRange[] pages) {
                                                    try { pfd.close(); } catch (Exception ignored) {}
                                                    try { root.removeView(SalesScreen.this.pdfWebView); } catch (Exception ignored) {}
                                                    Ui.toast(a, "Recibo guardado en la carpeta seleccionada");
                                                }
                                                @Override
                                                public void onWriteFailed(CharSequence error) {
                                                    try { pfd.close(); } catch (Exception ignored) {}
                                                    try { root.removeView(SalesScreen.this.pdfWebView); } catch (Exception ignored) {}
                                                    Ui.toast(a, "No se pudo generar PDF: " + error);
                                                }
                                            });
                                        } catch (Exception e) {
                                            Ui.toast(a, "No se pudo generar PDF: " + e.getMessage());
                                        }
                                    }
                                    @Override
                                    public void onLayoutFailed(CharSequence error) {
                                        Ui.toast(a, "No se pudo generar PDF: " + error);
                                    }
                                }, null);
                            } catch (Exception e) {
                                Ui.toast(a, "No se pudo generar PDF: " + e.getMessage());
                            }
                        }
                    }, 500);
                }
            });
            this.pdfWebView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
        } catch (Exception e) {
            Ui.toast(a, "No se pudo generar PDF: " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmDeleteGroup(final Db.SaleGroup saleGroup) {
        final MainActivity mainActivityActivity = activity();
        String str = "Se eliminará esta venta de " + Ui.money(mainActivityActivity, saleGroup.total) + " y el stock volverá al inventario.";
        if (saleGroup.debtId > 0) {
            str = str + "\n\nTambién se eliminará la deuda asociada y sus abonos.";
        }
        Ui.builder(mainActivityActivity).setTitle("Eliminar venta").setMessage(str).setPositiveButton("Eliminar", new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.26
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                Db.get(mainActivityActivity).deleteSaleGroup(saleGroup.groupId);
                Ui.toast(mainActivityActivity, "Venta eliminada");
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
                SalesScreen.this.shiftMonth(-1);
                SalesScreen.this.refresh();
            }
        });
        textViewTv2.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SalesScreen.28
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SalesScreen.this.shiftMonth(SalesScreen.MODE_CART);
                SalesScreen.this.refresh();
            }
        });
        TextView textViewTv3 = Ui.tv(mainActivityActivity, monthLabel(), 14.0f, Ui.TEXT, true);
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
        linearLayoutRow.addView(textViewTv4);
        linearLayoutRow.addView(textViewTv2, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 34.0f), Ui.dp(mainActivityActivity, 32.0f)));
        linearLayoutCard.addView(linearLayoutRow);
        if (this.showCalendar) {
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
        linearLayoutCard.addView(Ui.tv(mainActivityActivity, dArr[0] == 0.0d ? "Sin ventas este mes" : Ui.qty(dArr[0]) + " ventas  -  ingresos " + Ui.money(mainActivityActivity, dArr[MODE_CART]) + "  -  ganancia " + Ui.money(mainActivityActivity, dArr[2]), 10.0f, Ui.DIM, false), marginTop(mainActivityActivity, 8));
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

    private void field(LinearLayout linearLayout, String str, View view) {
        MainActivity mainActivityActivity = activity();
        linearLayout.addView(Ui.tv(mainActivityActivity, str, 11.0f, Ui.DIM, false), marginTop(mainActivityActivity, 12));
        linearLayout.addView(view, marginTop(mainActivityActivity, 5));
    }
}
