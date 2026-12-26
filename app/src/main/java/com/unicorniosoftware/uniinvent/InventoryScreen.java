package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class InventoryScreen extends MainActivity.BaseScreen {
    private static final int PAGE_SIZE = 20;
    private EditText pendingBarcodeInput;
    private ProductAdapter adapter;
    private TextView chipAll;
    private TextView chipLow;
    private TextView chipZero;
    private TextView chipNoBarcode;
    private TextView filterChevron;
    private TextView empty;
    private LinearLayout emptyBox;
    private ListView list;
    private LinearLayout pagerBox;
    private int page = 0;
    private boolean noBarcodeOnly = false;
    private boolean showFilters = false;
    private String filterCategory = "";
    private String filterMinPrice = "";
    private String filterMaxPrice = "";
    private int filterStock = 0; // 0 todos, 1 bajo, 2 normal
    private EditText search;
    private TextView summary;
    private ImageView pendingPreview;
    private long pendingProductId;
    private java.io.File pendingCapture;
    private java.io.File pendingNewFile;
    private android.net.Uri pendingNewUri;
    private Db.Product pendingProduct;
    private PopupWindow categoryFilterPopup;

    public InventoryScreen(Activity activity) {
        super(activity);
    }

    private void dismissCategoryFilterPopup() {
        if (this.categoryFilterPopup != null && this.categoryFilterPopup.isShowing()) {
            this.categoryFilterPopup.dismiss();
        }
        this.categoryFilterPopup = null;
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        dismissCategoryFilterPopup();
        super.onDetachedFromWindow();
    }

    public void setLowOnly(boolean z) {
        this.filterStock = z ? 1 : 0;
        this.noBarcodeOnly = false;
    }

    @Override // com.unicorniosoftware.uniinvent.MainActivity.BaseScreen
    public void onBarcodeScanned(String code) {
        if (pendingBarcodeInput != null) {
            pendingBarcodeInput.setText(code);
            pendingBarcodeInput = null;
        }
    }

    public void refresh() {
        dismissCategoryFilterPopup();
        removeAllViews();
        MainActivity mainActivityActivity = activity();
        Db.get(mainActivityActivity);
        LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        TextView titleInv = Ui.title(mainActivityActivity, "Inventario");
        Ui.iconText(titleInv, "\uf466", "Inventario");
        linearLayoutColumn.addView(titleInv);
        TextView textViewTv = Ui.tv(mainActivityActivity, "", 12.0f, Ui.DIM, false);
        this.summary = textViewTv;
        linearLayoutColumn.addView(textViewTv);
        linearLayoutRow.addView(linearLayoutColumn, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewButton = Ui.button(mainActivityActivity, "+ Nuevo", true, 44.0f);
        textViewButton.setPadding(Ui.dp(mainActivityActivity, 16.0f), 0, Ui.dp(mainActivityActivity, 16.0f), 0);
        textViewButton.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                InventoryScreen.this.openNewProduct();
            }
        });
        linearLayoutRow.addView(textViewButton);
        addView(linearLayoutRow);
        EditText editTextInput = Ui.input(mainActivityActivity, "Buscar por nombre, categoría o código de barras", "");
        this.search = editTextInput;
        editTextInput.setContentDescription("buscar");
        Drawable drawable = mainActivityActivity.getResources().getDrawable(R.drawable.ic_search);
        drawable.setColorFilter(Ui.DIM, PorterDuff.Mode.SRC_IN);
        this.search.setCompoundDrawablesWithIntrinsicBounds(drawable, (Drawable) null, (Drawable) null, (Drawable) null);
        this.search.setCompoundDrawablePadding(Ui.dp(mainActivityActivity, 10.0f));
        LinearLayout searchRow = Ui.row(mainActivityActivity);
        searchRow.addView(this.search, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final TextView clearSearch = Ui.faIcon(mainActivityActivity, "\uf00d", Ui.DIM, 14.0f);
        clearSearch.setContentDescription("limpiar_filtro");
        clearSearch.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f));
        clearSearch.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
        clearSearch.setClickable(true);
        clearSearch.setVisibility(this.search.getText().length() > 0 ? View.VISIBLE : View.GONE);
        clearSearch.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.2b
            @Override
            public void onClick(View view) {
                InventoryScreen.this.search.setText("");
            }
        });
        searchRow.addView(clearSearch, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 38.0f), Ui.dp(mainActivityActivity, 38.0f)));
        this.search.addTextChangedListener(new TextWatcher() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.2
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                clearSearch.setVisibility(editable.length() > 0 ? View.VISIBLE : View.GONE);
                page = 0;
                InventoryScreen.this.load();
            }
        });
        addView(searchRow, marginTop(mainActivityActivity, 14));
        LinearLayout filterToggleRow = Ui.row(mainActivityActivity);
        TextView filterToggle = Ui.button(mainActivityActivity, "Filtros", false, 36.0f);
        Ui.iconText(filterToggle, "\uf0b0", "Filtros");
        filterChevron = Ui.faIcon(mainActivityActivity, "\uf078", Ui.DIM, 14.0f);
        filterChevron.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f));
        filterChevron.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
        filterChevron.setClickable(true);
        filterChevron.setRotation(showFilters ? 180f : 0f);
        View.OnClickListener toggleFilters = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                boolean now = !showFilters;
                showFilters = now;
                refresh();
                if (filterChevron != null) {
                    float from = now ? 0f : 180f;
                    float to = now ? 180f : 0f;
                    filterChevron.setRotation(from);
                    filterChevron.animate().rotation(to).setDuration(180).start();
                }
            }
        };
        filterToggle.setOnClickListener(toggleFilters);
        filterChevron.setOnClickListener(toggleFilters);
        filterToggleRow.addView(filterToggle, new LinearLayout.LayoutParams(0, -2, 1.0f));
        filterToggleRow.addView(filterChevron, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 40.0f), Ui.dp(mainActivityActivity, 40.0f)));
        addView(filterToggleRow, marginTop(mainActivityActivity, 8));
        if (showFilters) {
            LinearLayout panel = Ui.column(mainActivityActivity);
            panel.setPadding(Ui.dp(mainActivityActivity, 8), Ui.dp(mainActivityActivity, 8), Ui.dp(mainActivityActivity, 8), Ui.dp(mainActivityActivity, 8));
            // Categoria
            final EditText catInput = Ui.input(mainActivityActivity, "Categoría", filterCategory);
            catInput.setContentDescription("filtro_categoria");
            LinearLayout catRow = Ui.row(mainActivityActivity);
            catRow.addView(catInput, new LinearLayout.LayoutParams(0, -2, 1.0f));
            final TextView clearCat = Ui.faIcon(mainActivityActivity, "\uf00d", Ui.DIM, 14.0f);
            clearCat.setContentDescription("limpiar_filtro_categoria");
            clearCat.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f));
            clearCat.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
            clearCat.setClickable(true);
            clearCat.setVisibility(catInput.getText().length() > 0 ? View.VISIBLE : View.GONE);
            clearCat.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    catInput.setText("");
                }
            });
            catRow.addView(clearCat, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 38.0f), Ui.dp(mainActivityActivity, 38.0f)));
            final TextView catArrow = Ui.faIcon(mainActivityActivity, "\uf078", Ui.DIM, 14.0f);
            catArrow.setContentDescription("mostrar_categorias");
            catArrow.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f));
            catArrow.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
            catArrow.setClickable(true);
            catArrow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    catInput.requestFocus();
                    catInput.performClick();
                }
            });
            catRow.addView(catArrow, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 38.0f), Ui.dp(mainActivityActivity, 38.0f)));
            attachCategoryFilterDropdown(catInput);
            catInput.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
                @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
                @Override public void afterTextChanged(Editable e) {
                    filterCategory = e.toString();
                    clearCat.setVisibility(e.length() > 0 ? View.VISIBLE : View.GONE);
                    page = 0;
                    load();
                }
            });
            panel.addView(catRow, marginTop(mainActivityActivity, 4));
            // Precio min/max
            LinearLayout priceRow = Ui.row(mainActivityActivity);
            EditText minE = Ui.number(mainActivityActivity, "Precio min", filterMinPrice);
            minE.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
                @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
                @Override public void afterTextChanged(Editable e) { filterMinPrice = e.toString(); page = 0; load(); }
            });
            EditText maxE = Ui.number(mainActivityActivity, "Precio max", filterMaxPrice);
            maxE.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
                @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
                @Override public void afterTextChanged(Editable e) { filterMaxPrice = e.toString(); page = 0; load(); }
            });
            priceRow.addView(minE, new LinearLayout.LayoutParams(0, -2, 1.0f));
            LinearLayout.LayoutParams maxLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
            maxLp.leftMargin = Ui.dp(mainActivityActivity, 8);
            priceRow.addView(maxE, maxLp);
            panel.addView(priceRow, marginTop(mainActivityActivity, 4));
            // Stock level chips
            boolean darkFilter = Ui.isDark(mainActivityActivity);
            LinearLayout stockRow = Ui.row(mainActivityActivity);
            TextView sAll = Ui.button(mainActivityActivity, "Todos (" + Db.get(mainActivityActivity).productCount() + ")", filterStock == 0, 34.0f);
            TextView sLow = Ui.button(mainActivityActivity, "Bajo", filterStock == 1, 34.0f);
            TextView sZero = Ui.button(mainActivityActivity, "Cero", filterStock == 3, 34.0f);
            TextView sNorm = Ui.button(mainActivityActivity, "Normal", filterStock == 2, 34.0f);
            Ui.iconText(sLow, "\uf071", "Bajo");
            sLow.setTextColor(filterStock == 1 ? -1 : Ui.RED);
            sLow.setBackground(Ui.ripple(mainActivityActivity, filterStock == 1 ? Ui.RED : Ui.CARD2, 14.0f, filterStock == 1 ? 1157627903 : 587202559));
            Ui.iconText(sZero, "\uf057", "Cero");
            sZero.setTextColor(filterStock == 3 ? -1 : (darkFilter ? 0xFFFB923C : Ui.ORANGE_DARK));
            sZero.setBackground(Ui.ripple(mainActivityActivity, filterStock == 3 ? Ui.ORANGE_DARK : Ui.CARD2, 14.0f, filterStock == 3 ? 1157627903 : 587202559));
            Ui.iconText(sNorm, "\uf058", "Normal");
            sAll.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { filterStock = 0; page = 0; refresh(); } });
            sLow.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { filterStock = 1; page = 0; refresh(); } });
            sZero.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { filterStock = 3; page = 0; refresh(); } });
            sNorm.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { filterStock = 2; page = 0; refresh(); } });
            stockRow.addView(sAll, new LinearLayout.LayoutParams(0, -2, 1.0f));
            LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(0, -2, 1.0f); sl.leftMargin = Ui.dp(mainActivityActivity, 4);
            stockRow.addView(sLow, sl);
            LinearLayout.LayoutParams sz = new LinearLayout.LayoutParams(0, -2, 1.0f); sz.leftMargin = Ui.dp(mainActivityActivity, 4);
            stockRow.addView(sZero, sz);
            LinearLayout.LayoutParams sn = new LinearLayout.LayoutParams(0, -2, 1.0f); sn.leftMargin = Ui.dp(mainActivityActivity, 4);
            stockRow.addView(sNorm, sn);
            panel.addView(stockRow, marginTop(mainActivityActivity, 4));
            // Codigo de barras
            LinearLayout barcodeRow = Ui.row(mainActivityActivity);
            TextView bAll = Ui.button(mainActivityActivity, "Con o sin código", !noBarcodeOnly, 34.0f);
            TextView bNone = Ui.button(mainActivityActivity, "Sin código de barras", noBarcodeOnly, 34.0f);
            Ui.iconText(bNone, "\uf02a", "Sin código de barras");
            bAll.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { noBarcodeOnly = false; page = 0; refresh(); } });
            bNone.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { noBarcodeOnly = true; page = 0; refresh(); } });
            barcodeRow.addView(bAll, new LinearLayout.LayoutParams(0, -2, 1.0f));
            LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(0, -2, 1.0f); bl.leftMargin = Ui.dp(mainActivityActivity, 4);
            barcodeRow.addView(bNone, bl);
            panel.addView(barcodeRow, marginTop(mainActivityActivity, 4));
            addView(panel, marginTop(mainActivityActivity, 6));
        }
        HorizontalScrollView horizontalScrollView = new HorizontalScrollView(mainActivityActivity);
        horizontalScrollView.setHorizontalScrollBarEnabled(false);
        LinearLayout linearLayoutRow2 = Ui.row(mainActivityActivity);
        this.chipAll = chip("Todos", 0, "\uf03a");
        this.chipLow = chip("Stock bajo", 1, "\uf071");
        this.chipZero = chip("Stock en cero", 2, "\uf057");
        this.chipNoBarcode = chip("Sin código", 3, "\uf02a");
        linearLayoutRow2.addView(this.chipAll);
        linearLayoutRow2.addView(this.chipLow, marginLeft(mainActivityActivity, 8));
        linearLayoutRow2.addView(this.chipZero, marginLeft(mainActivityActivity, 8));
        linearLayoutRow2.addView(this.chipNoBarcode, marginLeft(mainActivityActivity, 8));
        horizontalScrollView.addView(linearLayoutRow2);
        addView(horizontalScrollView, marginTop(mainActivityActivity, 10));
        FrameLayout frameLayout = new FrameLayout(mainActivityActivity);
        ListView listView = new ListView(mainActivityActivity);
        this.list = listView;
        listView.setDivider(null);
        this.list.setDividerHeight(0);
        this.list.setSelector(new ColorDrawable(0));
        this.list.setClipToPadding(false);
        this.list.setPadding(0, 0, 0, Ui.dp(mainActivityActivity, 16.0f));
        ProductAdapter productAdapter = new ProductAdapter(new ArrayList());
        this.adapter = productAdapter;
        this.list.setAdapter((ListAdapter) productAdapter);
        frameLayout.addView(this.list, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout linearLayoutColumn2 = Ui.column(mainActivityActivity);
        this.emptyBox = linearLayoutColumn2;
        linearLayoutColumn2.setGravity(17);
        this.emptyBox.setPadding(0, Ui.dp(mainActivityActivity, 36.0f), 0, 0);
        this.emptyBox.addView(Ui.faIcon(mainActivityActivity, "\uf466", Ui.LINE, 56.0f));
        TextView textViewTv2 = Ui.tv(mainActivityActivity, "No hay productos", 16.0f, Ui.DIM, true);
        this.empty = textViewTv2;
        textViewTv2.setGravity(17);
        this.emptyBox.addView(this.empty, marginTop(mainActivityActivity, 12));
        TextView textViewTv3 = Ui.tv(mainActivityActivity, "Crea tu primer producto para empezar", 12.0f, Ui.DIM, false);
        textViewTv3.setGravity(17);
        this.emptyBox.addView(textViewTv3, marginTop(mainActivityActivity, 4));
        TextView textViewButton2 = Ui.button(mainActivityActivity, "Crear producto", true, 44.0f);
        textViewButton2.setPadding(Ui.dp(mainActivityActivity, 22.0f), 0, Ui.dp(mainActivityActivity, 22.0f), 0);
        textViewButton2.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                InventoryScreen.this.openNewProduct();
            }
        });
        this.emptyBox.addView(textViewButton2, marginTop(mainActivityActivity, 16));
        frameLayout.addView(this.emptyBox, new FrameLayout.LayoutParams(-1, -2, 17));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams.topMargin = Ui.dp(mainActivityActivity, 10.0f);
        addView(frameLayout, layoutParams);
        this.pagerBox = Ui.column(mainActivityActivity);
        this.pagerBox.setPadding(0, Ui.dp(mainActivityActivity, 8.0f), 0, Ui.dp(mainActivityActivity, 10.0f));
        addView(this.pagerBox);
        updateChips();
        load();
    }

    public void openNewProduct() {
        productDialog(0L);
    }

    public void replenishProduct(long j) {
        Db.Product product = Db.get(activity()).product(j);
        if (product != null) {
            replenish(product);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void load() {
        Db db = Db.get(activity());
        EditText editText = this.search;
        List<Db.Product> listProducts = db.products(editText == null ? "" : editText.getText().toString(), false);
        // Filtros avanzados
        List<Db.Product> filtered = new ArrayList();
        double minP = filterMinPrice.trim().isEmpty() ? -1 : Ui.parse(filterMinPrice);
        double maxP = filterMaxPrice.trim().isEmpty() ? -1 : Ui.parse(filterMaxPrice);
        for (Db.Product p : listProducts) {
            if (!filterCategory.trim().isEmpty() && (p.category == null || !p.category.toLowerCase().contains(filterCategory.toLowerCase()))) continue;
            if (minP >= 0 && p.price < minP) continue;
            if (maxP >= 0 && p.price > maxP) continue;
            if (this.filterStock == 3 && p.stock != 0.0d) continue;
            if (filterStock == 1 && !p.isLow(db.defaultMinStock())) continue;
            if (filterStock == 2 && p.isLow(db.defaultMinStock())) continue;
            if (filterStock == 3 && p.stock != 0.0d) continue;
            if (this.noBarcodeOnly && p.barcode != null && !p.barcode.trim().isEmpty()) continue;
            filtered.add(p);
        }
        listProducts = filtered;
        int totalFiltered = listProducts.size();
        int totalPages = Math.max(1, (totalFiltered + PAGE_SIZE - 1) / PAGE_SIZE);
        if (this.page >= totalPages) {
            this.page = totalPages - 1;
        }
        if (this.page < 0) {
            this.page = 0;
        }
        int start = this.page * PAGE_SIZE;
        int end = Math.min(totalFiltered, start + PAGE_SIZE);
        List<Db.Product> pageItems = new ArrayList<>();
        if (start < end) {
            pageItems.addAll(listProducts.subList(start, end));
        }
        this.adapter.setData(pageItems);
        if (this.list != null) {
            this.list.setSelection(0);
        }
        TextView textView = this.empty;
        if (textView != null) {
            if (this.filterStock == 1) {
                textView.setText("Sin productos con stock bajo");
            } else if (this.filterStock == 3) {
                textView.setText("Sin productos con stock en cero");
            } else if (this.noBarcodeOnly) {
                textView.setText("Sin productos sin código de barras");
            } else {
                textView.setText("No hay productos");
            }
        }
        LinearLayout linearLayout = this.emptyBox;
        if (linearLayout != null) {
            linearLayout.setVisibility(listProducts.isEmpty() ? 0 : 8);
        }
        if (this.summary != null) {
            int lowCount = db.lowStockCount();
            int zeroCount = db.zeroStockCount();
            this.summary.setText(listProducts.size() + (listProducts.size() == 1 ? " producto" : " productos")
                    + "  -  " + lowCount + " con stock bajo  -  " + zeroCount + " en cero");
        }
        TextView textView2 = this.chipLow;
        if (textView2 != null) {
            Ui.iconText(textView2, "\uf071", "Stock bajo (" + db.lowStockCount() + ")");
        }
        TextView textView3 = this.chipZero;
        if (textView3 != null) {
            Ui.iconText(textView3, "\uf057", "Stock en cero (" + db.zeroStockCount() + ")");
        }
        TextView textViewNb = this.chipNoBarcode;
        if (textViewNb != null) {
            Ui.iconText(textViewNb, "\uf02a", "Sin código (" + db.noBarcodeCount() + ")");
        }
        TextView textViewAll = this.chipAll;
        if (textViewAll != null) {
            Ui.iconText(textViewAll, "\uf03a", "Todos (" + db.productCount() + ")");
        }
        if (this.pagerBox != null) {
            this.pagerBox.removeAllViews();
            View pager = Ui.pager(activity(), this.page, totalFiltered, PAGE_SIZE, new Ui.PageListener() {
                @Override
                public void onPageSelected(int page) {
                    InventoryScreen.this.page = page;
                    InventoryScreen.this.load();
                }
            });
            if (pager != null) {
                this.pagerBox.addView(pager);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateChips() {
        MainActivity mainActivityActivity = activity();
        if (mainActivityActivity == null) return;
        boolean dark = Ui.isDark(mainActivityActivity);
        boolean all = (this.filterStock == 0) && !this.noBarcodeOnly;
        // Chip Todos: acento del tema (azul en claro, verde Bootstrap en oscuro).
        if (this.chipAll != null) {
            if (all) {
                this.chipAll.setTextColor(-1);
                this.chipAll.setBackground(Ui.ripple(mainActivityActivity, Ui.ACCENT, 20.0f, 0x33FFFFFF));
            } else {
                this.chipAll.setTextColor(Ui.ACCENT);
                this.chipAll.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 20.0f, 587202559));
            }
        }
        // Chip Stock bajo: rojo.
        if (this.chipLow != null) {
            if (this.filterStock == 1) {
                this.chipLow.setTextColor(-1);
                this.chipLow.setBackground(Ui.ripple(mainActivityActivity, Ui.RED, 20.0f, 0x33FFFFFF));
            } else {
                this.chipLow.setTextColor(Ui.RED);
                this.chipLow.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 20.0f, 587202559));
            }
        }
        // Chip Stock en cero: naranja oscuro en ambos temas.
        if (this.chipZero != null) {
            if (this.filterStock == 3) {
                this.chipZero.setTextColor(-1);
                this.chipZero.setBackground(Ui.ripple(mainActivityActivity, Ui.ORANGE_DARK, 20.0f, 0x33FFFFFF));
            } else {
                this.chipZero.setTextColor(dark ? 0xFFFB923C : Ui.ORANGE_DARK);
                this.chipZero.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 20.0f, 587202559));
            }
        }
        // Chip Sin código: violeta.
        if (this.chipNoBarcode != null) {
            if (this.noBarcodeOnly) {
                this.chipNoBarcode.setTextColor(-1);
                this.chipNoBarcode.setBackground(Ui.ripple(mainActivityActivity, 0xFF7C3AED, 20.0f, 0x33FFFFFF));
            } else {
                this.chipNoBarcode.setTextColor(dark ? 0xFFC4B5FD : 0xFF7C3AED);
                this.chipNoBarcode.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 20.0f, 587202559));
            }
        }
    }

    private TextView chip(String str, final int mode, String glyph) {
        MainActivity mainActivityActivity = activity();
        TextView textViewTv = Ui.tv(mainActivityActivity, str, 12.0f, Ui.DIM, true);
        Ui.iconText(textViewTv, glyph, str);
        textViewTv.setPadding(Ui.dp(mainActivityActivity, 16.0f), Ui.dp(mainActivityActivity, 9.0f), Ui.dp(mainActivityActivity, 16.0f), Ui.dp(mainActivityActivity, 9.0f));
        textViewTv.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 20.0f, 587202559));
        textViewTv.setClickable(true);
        textViewTv.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                try {
                    if (mode == 0) { InventoryScreen.this.filterStock = 0; InventoryScreen.this.noBarcodeOnly = false; }
                    else if (mode == 1) { InventoryScreen.this.filterStock = 1; InventoryScreen.this.noBarcodeOnly = false; }
                    else if (mode == 2) { InventoryScreen.this.filterStock = 3; InventoryScreen.this.noBarcodeOnly = false; }
                    else if (mode == 3) { InventoryScreen.this.filterStock = 0; InventoryScreen.this.noBarcodeOnly = true; }
                    InventoryScreen.this.page = 0;
                    InventoryScreen.this.updateChips();
                    InventoryScreen.this.load();
                } catch (Exception e) {
                    String msg = e.getMessage();
                    if (msg != null && msg.contains("Index: 0, Size: 0")) {
                        // Sin productos que cumplan el filtro: no mostrar toast.
                    } else {
                        e.printStackTrace();
                        Ui.toast(InventoryScreen.this.activity(), "Error filtro: " + (msg == null ? e.toString() : msg));
                    }
                }
            }
        });
        return textViewTv;
    }

    private class ProductAdapter extends BaseAdapter {
        private List<Db.Product> items;

        ProductAdapter(List<Db.Product> list) {
            this.items = list;
        }

        void setData(List<Db.Product> list) {
            this.items = list;
            notifyDataSetChanged();
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return this.items.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int i) {
            return this.items.get(i);
        }

        @Override // android.widget.Adapter
        public long getItemId(int i) {
            return this.items.get(i).id;
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            int i2;
            final Db.Product product = this.items.get(i);
            MainActivity mainActivityActivity = InventoryScreen.this.activity();
            Db db = Db.get(mainActivityActivity);
            LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
            linearLayoutColumn.setPadding(0, 0, 0, Ui.dp(mainActivityActivity, 8.0f));
            linearLayoutColumn.setLayoutParams(new AbsListView.LayoutParams(-1, -2));
            LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
            linearLayoutRow.setBackground(Ui.rippleOutline(mainActivityActivity, Ui.CARD, Ui.HAIR, 14.0f, 352321535));
            linearLayoutRow.setPadding(Ui.dp(mainActivityActivity, 14.0f), Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 12.0f));
            LinearLayout linearLayoutColumn2 = Ui.column(mainActivityActivity);
            linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, product.name, 15.0f, Ui.TEXT, true));
            double dDefaultMinStock = product.minStock > 0.0d ? product.minStock : db.defaultMinStock();
            linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, ((product.category == null || product.category.isEmpty()) ? "General" : product.category) + "  -  mínimo " + Ui.qty(dDefaultMinStock), 11.0f, Ui.DIM, false), InventoryScreen.this.marginTop(mainActivityActivity, 3));
            if (product.price > 0.0d) {
                double margin = (product.price - product.cost) / product.price * 100.0d;
                linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, "Margen: " + String.format(java.util.Locale.getDefault(), "%.1f", margin) + "%", 11.0f, Ui.DIM, false), InventoryScreen.this.marginTop(mainActivityActivity, 2));
            }
            if (product.expiryDate != null && !product.expiryDate.isEmpty()) {
                linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, "Vence: " + product.expiryDate, 11.0f, Ui.DIM, false), InventoryScreen.this.marginTop(mainActivityActivity, 2));
            }
            linearLayoutRow.addView(linearLayoutColumn2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            LinearLayout linearLayoutColumn3 = Ui.column(mainActivityActivity);
            linearLayoutColumn3.setGravity(8388613);
            linearLayoutColumn3.addView(Ui.tv(mainActivityActivity, Ui.money(mainActivityActivity, product.price), 15.0f, Ui.ACCENT, true));
            if (product.stock <= dDefaultMinStock) {
                i2 = Ui.RED;
            } else {
                i2 = product.stock <= dDefaultMinStock * 1.5d ? Ui.AMBER : Ui.GREEN;
            }
            linearLayoutColumn3.addView(Ui.pill(mainActivityActivity, "x " + Ui.qty(product.stock), i2), InventoryScreen.this.marginTop(mainActivityActivity, 5));
            linearLayoutRow.addView(linearLayoutColumn3);
            ImageView thumbView = new ImageView(mainActivityActivity);
            thumbView.setContentDescription("imagen_" + product.id);
            thumbView.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
            thumbView.setVisibility(View.GONE);
            ProductImages.show(mainActivityActivity, thumbView, product.imagePath);
            LinearLayout.LayoutParams thumbParams = new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 46.0f), Ui.dp(mainActivityActivity, 46.0f));
            thumbParams.leftMargin = Ui.dp(mainActivityActivity, 6.0f);
            linearLayoutRow.addView(thumbView, thumbParams);
            TextView imageViewIcon = Ui.faIcon(mainActivityActivity, "\uf141", Ui.DIM, 18.0f);
            imageViewIcon.setBackground(Ui.ripple(mainActivityActivity, 0, 10.0f, 587202559));
            imageViewIcon.setClickable(true);
            imageViewIcon.setPadding(Ui.dp(mainActivityActivity, 9.0f), Ui.dp(mainActivityActivity, 9.0f), Ui.dp(mainActivityActivity, 9.0f), Ui.dp(mainActivityActivity, 9.0f));
            imageViewIcon.setContentDescription("menu_" + product.id);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 38.0f), Ui.dp(mainActivityActivity, 38.0f));
            layoutParams.leftMargin = Ui.dp(mainActivityActivity, 6.0f);
            imageViewIcon.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.ProductAdapter.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    InventoryScreen.this.productMenu(product);
                }
            });
            linearLayoutRow.addView(imageViewIcon, layoutParams);
            linearLayoutColumn.addView(linearLayoutRow, new LinearLayout.LayoutParams(-1, -2));
            linearLayoutRow.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.ProductAdapter.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    InventoryScreen.this.productDialog(product.id);
                }
            });
            linearLayoutRow.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.ProductAdapter.3
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View view2) {
                    InventoryScreen.this.productMenu(product);
                    return true;
                }
            });
            return linearLayoutColumn;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void productDialog(long j) {
        final MainActivity mainActivityActivity = activity();
        final Db db = Db.get(mainActivityActivity);
        Db.Product product = j > 0 ? db.product(j) : null;
        if (j <= 0 || product != null) {
            final boolean z = product == null;
            if (z) {
                product = new Db.Product();
            }
            final Db.Product product2 = product;
            pendingProduct = product2;
            pendingCapture = null;
            pendingNewFile = null;
            pendingNewUri = null;
            LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
            linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 20.0f), Ui.dp(mainActivityActivity, 4.0f), Ui.dp(mainActivityActivity, 20.0f), 0);
            final EditText editTextInput = Ui.input(mainActivityActivity, "Ej: Camiseta negra", z ? "" : product2.name);
            final EditText editTextInput2 = Ui.input(mainActivityActivity, "Ej: Ropa (opcional)", z ? "" : product2.category);
            final EditText editTextNumber = Ui.number(mainActivityActivity, "0.00", z ? "" : Ui.num(product2.cost));
            final EditText editTextNumber2 = Ui.number(mainActivityActivity, "0.00", z ? "" : Ui.num(product2.price));
            final EditText editTextNumber3 = Ui.number(mainActivityActivity, "0", z ? "0" : Ui.qty(product2.stock));
            final EditText editTextNumber4 = Ui.number(mainActivityActivity, "0 = general", z ? "0" : Ui.qty(product2.minStock));
            final EditText editTextBarcode = Ui.input(mainActivityActivity, "Ej: 7501234567890", z ? "" : product2.barcode);
            final EditText editTextExpiry = Ui.input(mainActivityActivity, "YYYY-MM-DD", z ? "" : product2.expiryDate);
            editTextInput.setContentDescription("campo_nombre");
            editTextInput2.setContentDescription("campo_categoria");
            editTextNumber.setContentDescription("campo_costo");
            editTextNumber2.setContentDescription("campo_precio");
            editTextNumber3.setContentDescription("campo_stock");
            editTextNumber4.setContentDescription("campo_minimo");
            field(linearLayoutColumn, "Nombre del producto", editTextInput);
            fieldLabel(linearLayoutColumn, "Categoría");
            LinearLayout categoryRow = Ui.row(mainActivityActivity);
            categoryRow.addView(editTextInput2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            final TextView categoryChevron = Ui.faIcon(mainActivityActivity, "\uf078", Ui.DIM, 14.0f);
            categoryChevron.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f));
            categoryChevron.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
            categoryChevron.setClickable(true);
            categoryRow.addView(categoryChevron, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 38.0f), Ui.dp(mainActivityActivity, 38.0f)));
            linearLayoutColumn.addView(categoryRow, marginTop(mainActivityActivity, 5));
            categoryChevron.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.11
                @Override
                public void onClick(View view) {
                    showCategoryDropdown(categoryRow, editTextInput2, editTextNumber, editTextNumber2, categoryChevron);
                }
            });
            linearLayoutColumn.addView(categoryChips(editTextInput2, editTextNumber, editTextNumber2), marginTop(mainActivityActivity, 8));
            LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
            linearLayoutRow.addView(fieldColumn("Costo unitario", editTextNumber), new LinearLayout.LayoutParams(0, -2, 1.0f));
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
            layoutParams.leftMargin = Ui.dp(mainActivityActivity, 10.0f);
            linearLayoutRow.addView(fieldColumn("Precio de venta", editTextNumber2), layoutParams);
            linearLayoutColumn.addView(linearLayoutRow, marginTop(mainActivityActivity, 10));
            LinearLayout linearLayoutRow2 = Ui.row(mainActivityActivity);
            linearLayoutRow2.addView(fieldColumn("Stock actual", editTextNumber3), new LinearLayout.LayoutParams(0, -2, 1.0f));
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
            layoutParams2.leftMargin = Ui.dp(mainActivityActivity, 10.0f);
            linearLayoutRow2.addView(fieldColumn("Stock mínimo", editTextNumber4), layoutParams2);
            linearLayoutColumn.addView(linearLayoutRow2, marginTop(mainActivityActivity, 10));
            LinearLayout linearLayoutRow3 = Ui.row(mainActivityActivity);
            LinearLayout barcodeCol = Ui.column(mainActivityActivity);
            barcodeCol.addView(Ui.tv(mainActivityActivity, "Código de barras", 11.0f, Ui.DIM, false));
            LinearLayout barcodeRow = Ui.row(mainActivityActivity);
            barcodeRow.addView(editTextBarcode, new LinearLayout.LayoutParams(0, -2, 1.0f));
            final TextView clearBarcode = Ui.faIcon(mainActivityActivity, "\uf00d", Ui.DIM, 14.0f);
            clearBarcode.setContentDescription("limpiar_codigo");
            clearBarcode.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f));
            clearBarcode.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
            clearBarcode.setClickable(true);
            clearBarcode.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    editTextBarcode.setText("");
                }
            });
            barcodeRow.addView(clearBarcode, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 38.0f), Ui.dp(mainActivityActivity, 38.0f)));
            barcodeCol.addView(barcodeRow, marginTop(mainActivityActivity, 5));
            linearLayoutRow3.addView(barcodeCol, new LinearLayout.LayoutParams(0, -2, 1.0f));
            LinearLayout.LayoutParams expiryLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
            expiryLp.leftMargin = Ui.dp(mainActivityActivity, 10.0f);
            LinearLayout expiryCol = Ui.column(mainActivityActivity);
            expiryCol.addView(Ui.tv(mainActivityActivity, "Vencimiento", 11.0f, Ui.DIM, false));
            LinearLayout expiryRow = Ui.row(mainActivityActivity);
            expiryRow.addView(editTextExpiry, new LinearLayout.LayoutParams(0, -2, 1.0f));
            TextView expiryCal = Ui.faIcon(mainActivityActivity, "\uf073", Ui.ACCENT, 16.0f);
            expiryCal.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f));
            expiryCal.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
            expiryCal.setClickable(true);
            expiryCal.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Ui.openDatePicker(mainActivityActivity, editTextExpiry);
                }
            });
            expiryRow.addView(expiryCal, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 40.0f), Ui.dp(mainActivityActivity, 40.0f)));
            expiryCol.addView(expiryRow, marginTop(mainActivityActivity, 5));
            linearLayoutRow3.addView(expiryCol, expiryLp);
            linearLayoutColumn.addView(linearLayoutRow3, marginTop(mainActivityActivity, 10));
            fieldLabel(linearLayoutColumn, "Imagen del producto");
            final ImageView photoPreview = new ImageView(mainActivityActivity);
            photoPreview.setContentDescription("vista_imagen_producto");
            photoPreview.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 12.0f, 587202559));
            photoPreview.setVisibility(View.GONE);
            if (!z) {
                ProductImages.show(mainActivityActivity, photoPreview, product2.id);
            }
            LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(-1, Ui.dp(mainActivityActivity, 150.0f));
            previewParams.topMargin = Ui.dp(mainActivityActivity, 5.0f);
            linearLayoutColumn.addView(photoPreview, previewParams);
            LinearLayout photoRow = Ui.row(mainActivityActivity);
            TextView takePhoto = Ui.button(mainActivityActivity, "Tomar foto", false, 40.0f);
            takePhoto.setContentDescription("tomar_foto");
            takePhoto.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    pendingPreview = photoPreview;
                    mainActivityActivity.requestCamera(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                java.io.File out = ProductImages.newCaptureFile(mainActivityActivity);
                                pendingCapture = out;
                                mainActivityActivity.startActivityForResult(ProductImages.captureIntent(mainActivityActivity, out), ProductImages.REQUEST_CAPTURE);
                            } catch (Exception e) {
                                Ui.toast(mainActivityActivity, "No se pudo abrir la camara");
                            }
                        }
                    });
                }
            });
            TextView pickPhoto = Ui.button(mainActivityActivity, "Galeria", false, 40.0f);
            pickPhoto.setContentDescription("elegir_galeria");
            pickPhoto.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    pendingPreview = photoPreview;
                    try {
                        mainActivityActivity.startActivityForResult(ProductImages.pickIntent(), ProductImages.REQUEST_PICK);
                    } catch (Exception e) {
                        Ui.toast(mainActivityActivity, "No se pudo abrir la galeria");
                    }
                }
            });
            LinearLayout.LayoutParams takeLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
            photoRow.addView(takePhoto, takeLp);
            LinearLayout.LayoutParams pickLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
            pickLp.leftMargin = Ui.dp(mainActivityActivity, 8.0f);
            photoRow.addView(pickPhoto, pickLp);
            TextView delPhoto = Ui.button(mainActivityActivity, "Eliminar imagen", false, 40.0f);
            delPhoto.setContentDescription("eliminar_imagen");
            delPhoto.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (!ProductImages.hasImage(mainActivityActivity, product2.id)) {
                        Ui.toast(mainActivityActivity, "Este producto no tiene imagen");
                        return;
                    }
                    Ui.builder(mainActivityActivity).setTitle("Eliminar imagen").setMessage("Se borrará la imagen de \"" + product2.name + "\". ¿Continuar?").setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            ProductImages.delete(mainActivityActivity, product2.id);
                            photoPreview.setVisibility(View.GONE);
                            Ui.toast(mainActivityActivity, "Imagen eliminada");
                        }
                    }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
                }
            });
            LinearLayout.LayoutParams delLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
            delLp.leftMargin = Ui.dp(mainActivityActivity, 8.0f);
            photoRow.addView(delPhoto, delLp);
            linearLayoutColumn.addView(photoRow, marginTop(mainActivityActivity, 8));
            pendingPreview = photoPreview;
            pendingProductId = z ? 0L : product2.id;

            TextView scanButton = Ui.button(mainActivityActivity, "Escanear código de barras", false, 40.0f);
            scanButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    pendingBarcodeInput = editTextBarcode;
                    activity().requestCamera(new Runnable() {
                        @Override
                        public void run() {
                            new com.google.zxing.integration.android.IntentIntegrator(activity()).initiateScan();
                        }
                    });
                }
            });
            linearLayoutColumn.addView(scanButton, marginTop(mainActivityActivity, 8));
            linearLayoutColumn.addView(Ui.tv(mainActivityActivity, "El mínimo en 0 usa el valor general de Ajustes.", 10.0f, Ui.DIM, false), marginTop(mainActivityActivity, 10));
            ScrollView scrollView = new ScrollView(mainActivityActivity);
            scrollView.addView(linearLayoutColumn);
            Modal.Builder negativeButton = Ui.builder(mainActivityActivity).setTitle(z ? "Nuevo producto" : "Editar producto").setView(scrollView).setPositiveButton("Guardar", (DialogInterface.OnClickListener) null).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null);
            if (!z) {
                negativeButton.setNeutralButton("Eliminar", (DialogInterface.OnClickListener) null);
            }
            final Modal alertDialogCreate = negativeButton.create();
            if (alertDialogCreate.getWindow() != null) {
                alertDialogCreate.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            }
            alertDialogCreate.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.5
                @Override // android.content.DialogInterface.OnShowListener
                public void onShow(DialogInterface dialogInterface) {
                    alertDialogCreate.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.5.1
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            String strTrim = editTextInput.getText().toString().trim();
                            if (strTrim.isEmpty()) {
                                Ui.toast(mainActivityActivity, "Escribe un nombre");
                                return;
                            }
                            double d = Ui.parse(editTextNumber2.getText().toString());
                            if (d <= 0.0d) {
                                Ui.toast(mainActivityActivity, "El precio de venta debe ser mayor que 0");
                                return;
                            }
                            product2.name = strTrim;
                            product2.category = editTextInput2.getText().toString().trim();
                            product2.cost = Ui.parse(editTextNumber.getText().toString());
                            product2.price = d;
                            product2.stock = Math.max(0.0d, Ui.parse(editTextNumber3.getText().toString()));
                            product2.minStock = Math.max(0.0d, Ui.parse(editTextNumber4.getText().toString()));
                            product2.barcode = editTextBarcode.getText().toString().trim();
                            product2.expiryDate = editTextExpiry.getText().toString().trim();
                            if (db.productNameExists(product2.name, z ? 0 : product2.id)) {
                                Ui.toast(mainActivityActivity, "Ya existe un producto con ese nombre");
                                return;
                            }
                            if (!product2.barcode.isEmpty() && db.productBarcodeExists(product2.barcode, z ? 0 : product2.id)) {
                                Ui.toast(mainActivityActivity, "Ya existe un producto con ese codigo de barras");
                                return;
                            }
                            if (z) {
                                db.insertProduct(product2);
                                InventoryScreen.this.attachPendingImage(product2);
                            } else {
                                db.updateProduct(product2);
                            }
                            if (product2.category != null && !product2.category.isEmpty()) {
                                db.upsertCategory(product2.category, product2.cost, product2.price);
                            }
                            alertDialogCreate.dismiss();
                            Ui.toast(mainActivityActivity, z ? "Producto creado" : "Producto actualizado");
                            InventoryScreen.this.activity().refreshAll();
                        }
                    });
                    Button button = alertDialogCreate.getButton(-3);
                    if (button != null) {
                        button.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.5.2
                            @Override // android.view.View.OnClickListener
                            public void onClick(View view) {
                                InventoryScreen.this.confirmDelete(product2, alertDialogCreate);
                            }
                        });
                    }
                }
            });
            alertDialogCreate.show();
        Ui.decorateDialog(alertDialogCreate);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmDelete(final Db.Product product, final Modal alertDialog) {
        final MainActivity mainActivityActivity = activity();
        Ui.builder(mainActivityActivity).setTitle("Eliminar producto").setMessage("Se borrará \"" + product.name + "\" del inventario. Las ventas ya registradas se conservan.").setPositiveButton("Eliminar", new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.6
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                Db.get(mainActivityActivity).deleteProduct(product.id);
                Modal alertDialog2 = alertDialog;
                if (alertDialog2 != null) {
                    alertDialog2.dismiss();
                }
                Ui.toast(mainActivityActivity, "Producto eliminado");
                InventoryScreen.this.activity().refreshAll();
                Ui.builder(mainActivityActivity).setTitle("Deshacer")
                        .setMessage("¿Deshacer la eliminación de \"" + product.name + "\"?")
                        .setPositiveButton("Deshacer", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int w) {
                                Db.get(mainActivityActivity).insertProduct(product);
                                InventoryScreen.this.activity().refreshAll();
                                Ui.toast(mainActivityActivity, "Producto restaurado");
                            }
                        })
                        .setNegativeButton("No", (DialogInterface.OnClickListener) null).show();
            }
        }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void productMenu(final Db.Product product) {
        ProductMenuModal.show(activity(), product.name, new ProductMenuModal.OnActionListener() {
            @Override
            public void onAction(int action) {
                switch (action) {
                    case ProductMenuModal.ACTION_EDIT:
                        InventoryScreen.this.productDialog(product.id);
                        break;
                    case ProductMenuModal.ACTION_ADD_STOCK:
                        InventoryScreen.this.replenish(product);
                        break;
                    case ProductMenuModal.ACTION_SELL:
                        InventoryScreen.this.activity().sellProduct(product.id);
                        break;
                    case ProductMenuModal.ACTION_SHARE:
                        Intent shareIntent = new Intent(Intent.ACTION_SEND);
                        shareIntent.setType("text/plain");
                        shareIntent.putExtra(Intent.EXTRA_TEXT, product.name + " - " + Ui.money(InventoryScreen.this.activity(), product.price) + "\nStock: " + Ui.qty(product.stock));
                        shareIntent.setPackage("com.whatsapp");
                        try {
                            InventoryScreen.this.activity().startActivity(shareIntent);
                        } catch (Exception e) {
                            shareIntent.setPackage(null);
                            InventoryScreen.this.activity().startActivity(Intent.createChooser(shareIntent, "Compartir"));
                        }
                        break;
                    case ProductMenuModal.ACTION_VIEW_IMAGE:
                        InventoryScreen.this.viewImage(product);
                        break;
                    case ProductMenuModal.ACTION_DELETE:
                        InventoryScreen.this.confirmDelete(product, null);
                        break;
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void replenish(final Db.Product product) {
        final MainActivity mainActivityActivity = activity();
        final EditText editTextNumber = Ui.number(mainActivityActivity, "Cantidad", "1");
        editTextNumber.setContentDescription("campo_reponer");
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 20.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 20.0f), 0);
        LinearLayout linearLayoutCard = Ui.card(mainActivityActivity);
        linearLayoutCard.addView(Ui.tv(mainActivityActivity, product.name, 15.0f, Ui.TEXT, true));
        float f = 12.0f;
        linearLayoutCard.addView(Ui.tv(mainActivityActivity, "Stock actual: " + Ui.qty(product.stock), 12.0f, Ui.DIM, false), marginTop(mainActivityActivity, 3));
        linearLayoutColumn.addView(linearLayoutCard);
        field(linearLayoutColumn, "Cantidad a agregar", editTextNumber);
        LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
        int[] iArr = {1, 5, 10, 25};
        int i = 0;
        while (i < 4) {
            final int i2 = iArr[i];
            TextView textViewTv = Ui.tv(mainActivityActivity, "+" + i2, 13.0f, Ui.ACCENT, true);
            Ui.iconText(textViewTv, "\uf067", String.valueOf(i2));
            textViewTv.setGravity(17);
            textViewTv.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
            textViewTv.setPadding(Ui.dp(mainActivityActivity, f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, f), Ui.dp(mainActivityActivity, 8.0f));
            textViewTv.setClickable(true);
            textViewTv.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.8
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    editTextNumber.setText(Ui.qty(Ui.parse(editTextNumber.getText().toString()) + ((double) i2)));
                    EditText editText = editTextNumber;
                    editText.setSelection(editText.getText().length());
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
            if (i2 != 1) {
                layoutParams.leftMargin = Ui.dp(mainActivityActivity, 8.0f);
            }
            linearLayoutRow.addView(textViewTv, layoutParams);
            i++;
            f = 12.0f;
        }
        linearLayoutColumn.addView(linearLayoutRow, marginTop(mainActivityActivity, 10));
        ScrollView scrollView = new ScrollView(mainActivityActivity);
        scrollView.addView(linearLayoutColumn);
        Ui.builder(mainActivityActivity).setTitle("Reponer stock").setView(scrollView).setPositiveButton("Agregar", new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.9
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i3) {
                double d = Ui.parse(editTextNumber.getText().toString());
                if (d <= 0.0d) {
                    Ui.toast(mainActivityActivity, "Cantidad inválida");
                    return;
                }
                Db.get(mainActivityActivity).addStock(product.id, d);
                Ui.toast(mainActivityActivity, "Stock actualizado");
                InventoryScreen.this.activity().refreshAll();
            }
        }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    public void onImageResult(int requestCode, int resultCode, Intent data) {
        MainActivity a = activity();
        ImageView target = pendingPreview;
        java.io.File capture = pendingCapture;
        pendingCapture = null;
        if (requestCode != ProductImages.REQUEST_CAPTURE && requestCode != ProductImages.REQUEST_PICK) {
            return;
        }
        if (resultCode != android.app.Activity.RESULT_OK) {
            if (capture != null) {
                capture.delete();
            }
            return;
        }
        if (target == null) {
            if (capture != null) {
                capture.delete();
            }
            return;
        }
        long id = pendingProductId;
        if (id <= 0L) {
            if (requestCode == ProductImages.REQUEST_CAPTURE && capture != null) {
                pendingNewFile = capture;
                pendingNewUri = null;
                target.setImageBitmap(ProductImages.load(capture, 480));
                target.setVisibility(View.VISIBLE);
            } else if (data != null && data.getData() != null) {
                pendingNewUri = data.getData();
                pendingNewFile = null;
                try {
                    target.setImageURI(pendingNewUri);
                    target.setVisibility(View.VISIBLE);
                } catch (Exception e) {
                    Ui.toast(a, "No se pudo leer la imagen");
                }
            }
            return;
        }
        String path = "";
        if (requestCode == ProductImages.REQUEST_CAPTURE && capture != null) {
            path = ProductImages.saveFromFile(a, id, capture);
        } else if (data != null && data.getData() != null) {
            path = ProductImages.saveFromUri(a, id, data.getData());
        }
        if (path == null || path.isEmpty()) {
            Ui.toast(a, "No se pudo guardar la imagen");
            return;
        }
        if (pendingProduct != null && pendingProduct.id == id) {
            pendingProduct.imagePath = path;
        }
        ProductImages.show(a, target, path);
        load();
        Ui.toast(a, "Imagen guardada");
    }

    private void attachPendingImage(Db.Product product) {
        if (product == null) {
            return;
        }
        long id = product.id;
        if (id <= 0L) {
            try {
                for (Db.Product found : Db.get(activity()).products(product.name, false)) {
                    if (found.name.equals(product.name)) {
                        id = found.id;
                        product.id = id;
                        break;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        if (id <= 0L) {
            return;
        }
        String path = "";
        if (pendingNewFile != null) {
            java.io.File file = pendingNewFile;
            pendingNewFile = null;
            path = ProductImages.saveFromFile(activity(), id, file);
        } else if (pendingNewUri != null) {
            android.net.Uri uri = pendingNewUri;
            pendingNewUri = null;
            path = ProductImages.saveFromUri(activity(), id, uri);
        }
        if (path != null && !path.isEmpty()) {
            product.imagePath = path;
        }
    }

    private void viewImage(final Db.Product product) {
        final MainActivity a = activity();
        java.io.File file = ProductImages.fileOf(a, ProductImages.pathOf(a, product.id));
        if (file == null) {
            Ui.toast(a, "Este producto no tiene imagen");
            return;
        }
        android.graphics.Bitmap bitmap = ProductImages.load(file, 1024);
        if (bitmap == null) {
            Ui.toast(a, "Este producto no tiene imagen");
            return;
        }
        ImageView view = new ImageView(a);
        view.setAdjustViewBounds(true);
        view.setScaleType(ImageView.ScaleType.FIT_CENTER);
        view.setImageBitmap(bitmap);
        LinearLayout box = Ui.column(a);
        box.setPadding(Ui.dp(a, 16.0f), Ui.dp(a, 8.0f), Ui.dp(a, 16.0f), Ui.dp(a, 8.0f));
        box.addView(view, new LinearLayout.LayoutParams(-1, -2));
        ScrollView scroll = new ScrollView(a);
        scroll.addView(box);
        Ui.builder(a).setTitle(product.name).setView(scroll).setPositiveButton("Cerrar", (DialogInterface.OnClickListener) null).show();
    }

    private View categoryChips(final EditText editText, final EditText editText2, final EditText editText3) {
        MainActivity mainActivityActivity = activity();
        List<Db.Category> listCategories = Db.get(mainActivityActivity).categories();
        if (listCategories.isEmpty()) {
            return Ui.tv(mainActivityActivity, "Aún no hay categorías: escribe una y se guardará con sus precios.", 10.0f, Ui.DIM, false);
        }
        HorizontalScrollView horizontalScrollView = new HorizontalScrollView(mainActivityActivity);
        horizontalScrollView.setHorizontalScrollBarEnabled(false);
        LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
        for (final Db.Category category : listCategories) {
            TextView textViewTv = Ui.tv(mainActivityActivity, category.name + "  " + Ui.money(mainActivityActivity, category.price), 11.0f, Ui.TEXT, false);
            Ui.iconText(textViewTv, "\uf02c", category.name + "  " + Ui.money(mainActivityActivity, category.price));
            textViewTv.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 14.0f, 587202559));
            textViewTv.setPadding(Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 7.0f), Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 7.0f));
            textViewTv.setClickable(true);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.rightMargin = Ui.dp(mainActivityActivity, 8.0f);
            textViewTv.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.10
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    editText.setText(category.name);
                    EditText editText4 = editText;
                    editText4.setSelection(editText4.getText().length());
                    editText2.setText(Ui.num(category.cost));
                    editText3.setText(Ui.num(category.price));
                }
            });
            linearLayoutRow.addView(textViewTv, layoutParams);
        }
        horizontalScrollView.addView(linearLayoutRow);
        return horizontalScrollView;
    }

    private void attachCategoryFilterDropdown(final EditText input) {
        final MainActivity a = activity();
        final LinearLayout content = Ui.column(a);
        content.setPadding(Ui.dp(a, 8.0f), Ui.dp(a, 8.0f), Ui.dp(a, 8.0f), Ui.dp(a, 8.0f));
        final ScrollView scroll = Ui.maxHeightScroll(a, Ui.dp(a, 240.0f));
        scroll.addView(content);
        GradientDrawable background = new GradientDrawable();
        background.setColor(Ui.CARD);
        background.setCornerRadius(Ui.dp(a, 12.0f));
        background.setStroke(Ui.dp(a, 1.0f), Ui.HAIR);
        final PopupWindow popup = new PopupWindow(scroll, Ui.dp(a, 220.0f), ViewGroup.LayoutParams.WRAP_CONTENT, false);
        popup.setBackgroundDrawable(background);
        popup.setOutsideTouchable(true);
        popup.setInputMethodMode(PopupWindow.INPUT_METHOD_NEEDED);
        popup.setElevation(Ui.dp(a, 8.0f));
        this.categoryFilterPopup = popup;
        popup.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                if (InventoryScreen.this.categoryFilterPopup == popup) {
                    InventoryScreen.this.categoryFilterPopup = null;
                }
            }
        });
        final boolean[] suppressAutoShow = {false};
        final Runnable rebuild = new Runnable() {
            @Override
            public void run() {
                content.removeAllViews();
                String query = input.getText() == null ? "" : input.getText().toString().trim().toLowerCase(java.util.Locale.US);
                List<Db.Category> categories = Db.get(a).categories();
                int shown = 0;
                for (final Db.Category category : categories) {
                    if (!query.isEmpty() && (category.name == null || !category.name.toLowerCase(java.util.Locale.US).contains(query))) {
                        continue;
                    }
                    String label = category.name + "  " + Ui.money(a, category.price);
                    TextView item = Ui.tv(a, label, 13.0f, Ui.TEXT, false);
                    Ui.iconText(item, "\uf02c", label);
                    item.setPadding(Ui.dp(a, 12.0f), Ui.dp(a, 10.0f), Ui.dp(a, 12.0f), Ui.dp(a, 10.0f));
                    item.setBackground(Ui.ripple(a, Ui.CARD2, 10.0f, 587202559));
                    item.setClickable(true);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                    lp.bottomMargin = Ui.dp(a, 4.0f);
                    item.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            suppressAutoShow[0] = true;
                            if (popup.isShowing()) {
                                popup.dismiss();
                            }
                            input.setText(category.name);
                            input.setSelection(input.getText().length());
                            suppressAutoShow[0] = false;
                        }
                    });
                    content.addView(item, lp);
                    shown++;
                }
                if (shown == 0) {
                    TextView empty = Ui.tv(a, query.isEmpty() ? "Aún no hay categorías creadas" : "Sin categorías que coincidan", 12.0f, Ui.DIM, false);
                    empty.setPadding(Ui.dp(a, 10.0f), Ui.dp(a, 8.0f), Ui.dp(a, 10.0f), Ui.dp(a, 8.0f));
                    content.addView(empty);
                }
            }
        };
        input.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                rebuild.run();
                if (!popup.isShowing() && input.isShown()) {
                    popup.setWidth(Math.max(Ui.dp(a, 220.0f), input.getWidth()));
                    popup.showAsDropDown(input, 0, Ui.dp(a, 4.0f));
                }
            }
        });
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override
            public void afterTextChanged(Editable editable) {
                if (suppressAutoShow[0]) {
                    return;
                }
                if (popup.isShowing()) {
                    rebuild.run();
                    popup.update(input, Math.max(Ui.dp(a, 220.0f), input.getWidth()), ViewGroup.LayoutParams.WRAP_CONTENT);
                } else if (editable.length() > 0 && input.hasFocus() && input.isShown()) {
                    rebuild.run();
                    popup.setWidth(Math.max(Ui.dp(a, 220.0f), input.getWidth()));
                    popup.showAsDropDown(input, 0, Ui.dp(a, 4.0f));
                }
            }
        });
        input.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {}
            @Override
            public void onViewDetachedFromWindow(View v) {
                if (popup.isShowing()) {
                    popup.dismiss();
                }
            }
        });
    }

    private void showCategoryDropdown(final View anchor, final EditText input, final EditText cost, final EditText price, final TextView chevron) {
        final PopupWindow[] holder = new PopupWindow[1];
        final MainActivity a = activity();
        Db db = Db.get(a);
        final List<Db.Category> categories = db.categories();
        LinearLayout content = Ui.column(a);
        content.setPadding(Ui.dp(a, 8.0f), Ui.dp(a, 8.0f), Ui.dp(a, 8.0f), Ui.dp(a, 8.0f));
        if (categories.isEmpty()) {
            content.addView(Ui.tv(a, "Sin categorías. Escribe una nueva o créala.", 12.0f, Ui.DIM, false));
        } else {
            for (final Db.Category category : categories) {
                TextView item = Ui.tv(a, category.name + "  " + Ui.money(a, category.price), 13.0f, Ui.TEXT, false);
                Ui.iconText(item, "\uf02c", category.name + "  " + Ui.money(a, category.price));
                item.setPadding(Ui.dp(a, 12.0f), Ui.dp(a, 10.0f), Ui.dp(a, 12.0f), Ui.dp(a, 10.0f));
                item.setBackground(Ui.ripple(a, Ui.CARD2, 10.0f, 587202559));
                item.setClickable(true);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                lp.bottomMargin = Ui.dp(a, 4.0f);
                item.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.12
                    @Override
                    public void onClick(View view) {
                        input.setText(category.name);
                        EditText e = input;
                        e.setSelection(e.getText().length());
                        cost.setText(Ui.num(category.cost));
                        price.setText(Ui.num(category.price));
                        if (holder[0] != null) {
                            holder[0].dismiss();
                        }
                    }
                });
                content.addView(item, lp);
            }
        }
        TextView newItem = Ui.tv(a, "Crear nueva categoría", 13.0f, Ui.ACCENT, true);
        Ui.iconText(newItem, "\uf067", "Crear nueva categoría");
        newItem.setPadding(Ui.dp(a, 12.0f), Ui.dp(a, 10.0f), Ui.dp(a, 12.0f), Ui.dp(a, 10.0f));
        newItem.setBackground(Ui.ripple(a, Ui.CARD2, 10.0f, 587202559));
        newItem.setClickable(true);
        LinearLayout.LayoutParams lpNew = new LinearLayout.LayoutParams(-1, -2);
        lpNew.topMargin = Ui.dp(a, 4.0f);
        newItem.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.13
            @Override
            public void onClick(View view) {
                if (holder[0] != null) {
                    holder[0].dismiss();
                }
                createCategoryDialog(input, cost, price);
            }
        });
        content.addView(newItem, lpNew);

        ScrollView scroll = new ScrollView(a);
        scroll.addView(content);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Ui.CARD);
        bg.setCornerRadius(Ui.dp(a, 12.0f));
        bg.setStroke(Ui.dp(a, 1.0f), Ui.HAIR);
        PopupWindow popup = new PopupWindow(scroll, Math.max(Ui.dp(a, 220.0f), anchor.getWidth()), ViewGroup.LayoutParams.WRAP_CONTENT, true);
        holder[0] = popup;
        popup.setBackgroundDrawable(bg);
        popup.setOutsideTouchable(true);
        popup.setElevation(Ui.dp(a, 8.0f));
        holder[0].setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                chevron.animate().rotation(0.0f).setDuration(150).start();
            }
        });
        chevron.animate().rotation(180.0f).setDuration(150).start();
        holder[0].showAsDropDown(anchor, 0, Ui.dp(a, 4.0f));
    }

    private void createCategoryDialog(final EditText input, final EditText cost, final EditText price) {
        final MainActivity a = activity();
        LinearLayout column = Ui.column(a);
        column.setPadding(Ui.dp(a, 20.0f), Ui.dp(a, 4.0f), Ui.dp(a, 20.0f), 0);
        final EditText nameField = Ui.input(a, "Ej: Ropa", "");
        final EditText costField = Ui.number(a, "0.00", "");
        final EditText priceField = Ui.number(a, "0.00", "");
        field(column, "Nombre de la categoría", nameField);
        LinearLayout row = Ui.row(a);
        row.addView(fieldColumnStatic(a, "Costo unitario", costField), new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        lp.leftMargin = Ui.dp(a, 10.0f);
        row.addView(fieldColumnStatic(a, "Precio de venta", priceField), lp);
        column.addView(row, marginTop(a, 10));
        ScrollView scroll = new ScrollView(a);
        scroll.addView(column);
        Modal.Builder builder = Ui.builder(a).setTitle("Nueva categoría").setView(scroll)
                .setPositiveButton("Guardar", (DialogInterface.OnClickListener) null)
                .setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null);
        final Modal dialog = builder.create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                dialog.getButton(-1).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        String name = nameField.getText().toString().trim();
                        if (name.isEmpty()) {
                            Ui.toast(a, "Escribe un nombre");
                            return;
                        }
                        Db.Category c = new Db.Category();
                        c.name = name;
                        c.cost = Ui.parse(costField.getText().toString());
                        c.price = Ui.parse(priceField.getText().toString());
                        Db.get(a).insertCategory(c);
                        input.setText(c.name);
                        EditText e = input;
                        e.setSelection(e.getText().length());
                        cost.setText(Ui.num(c.cost));
                        price.setText(Ui.num(c.price));
                        dialog.dismiss();
                        Ui.toast(a, "Categoría creada");
                        InventoryScreen.this.activity().refreshAll();
                    }
                });
            }
        });
        dialog.show();
        Ui.decorateDialog(dialog);
    }

    private static LinearLayout fieldColumnStatic(Activity a, String str, View view) {
        LinearLayout col = Ui.column(a);
        col.addView(Ui.tv(a, str, 11.0f, Ui.DIM, false));
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(-1, -2);
        vlp.topMargin = Ui.dp(a, 5);
        col.addView(view, vlp);
        // top margin not easily; leave
        return col;
    }

    private void fieldLabel(LinearLayout linearLayout, String str) {
        MainActivity mainActivityActivity = activity();
        View viewTv = Ui.tv(mainActivityActivity, str, 11.0f, Ui.DIM, false);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = Ui.dp(mainActivityActivity, 12.0f);
        linearLayout.addView(viewTv, layoutParams);
    }

    private void field(LinearLayout linearLayout, String str, View view) {
        MainActivity mainActivityActivity = activity();
        View viewTv = Ui.tv(mainActivityActivity, str, 11.0f, Ui.DIM, false);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = Ui.dp(mainActivityActivity, 12.0f);
        linearLayout.addView(viewTv, layoutParams);
        linearLayout.addView(view, marginTop(mainActivityActivity, 5));
    }

    private View fieldColumn(String str, View view) {
        MainActivity mainActivityActivity = activity();
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.addView(Ui.tv(mainActivityActivity, str, 11.0f, Ui.DIM, false));
        linearLayoutColumn.addView(view, marginTop(mainActivityActivity, 5));
        return linearLayoutColumn;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public LinearLayout.LayoutParams marginTop(Activity activity, int i) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = Ui.dp(activity, i);
        return layoutParams;
    }

    private LinearLayout.LayoutParams marginLeft(Activity activity, int i) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = Ui.dp(activity, i);
        return layoutParams;
    }
}
