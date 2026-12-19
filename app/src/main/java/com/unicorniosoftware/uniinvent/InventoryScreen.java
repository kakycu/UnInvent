package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.DialogInterface;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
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
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class InventoryScreen extends MainActivity.BaseScreen {
    private ProductAdapter adapter;
    private TextView chipAll;
    private TextView chipLow;
    private TextView empty;
    private LinearLayout emptyBox;
    private ListView list;
    private boolean lowOnly;
    private EditText search;
    private TextView summary;

    public InventoryScreen(Activity activity) {
        super(activity);
        this.lowOnly = false;
    }

    public void setLowOnly(boolean z) {
        this.lowOnly = z;
    }

    @Override // com.unicorniosoftware.uniinvent.MainActivity.BaseScreen
    public void refresh() {
        removeAllViews();
        MainActivity mainActivityActivity = activity();
        Db.get(mainActivityActivity);
        LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.addView(Ui.title(mainActivityActivity, "Inventario"));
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
        EditText editTextInput = Ui.input(mainActivityActivity, "Buscar por nombre o categoría", "");
        this.search = editTextInput;
        editTextInput.setContentDescription("buscar");
        Drawable drawable = mainActivityActivity.getResources().getDrawable(R.drawable.ic_search);
        drawable.setColorFilter(Ui.DIM, PorterDuff.Mode.SRC_IN);
        this.search.setCompoundDrawablesWithIntrinsicBounds(drawable, (Drawable) null, (Drawable) null, (Drawable) null);
        this.search.setCompoundDrawablePadding(Ui.dp(mainActivityActivity, 10.0f));
        this.search.addTextChangedListener(new TextWatcher() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.2
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                InventoryScreen.this.load();
            }
        });
        addView(this.search, marginTop(mainActivityActivity, 14));
        HorizontalScrollView horizontalScrollView = new HorizontalScrollView(mainActivityActivity);
        horizontalScrollView.setHorizontalScrollBarEnabled(false);
        LinearLayout linearLayoutRow2 = Ui.row(mainActivityActivity);
        this.chipAll = chip("Todos", false, "\uf03a");
        this.chipLow = chip("Stock bajo", true, "\uf071");
        linearLayoutRow2.addView(this.chipAll);
        linearLayoutRow2.addView(this.chipLow, marginLeft(mainActivityActivity, 8));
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
        List<Db.Product> listProducts = db.products(editText == null ? "" : editText.getText().toString(), this.lowOnly);
        this.adapter.setData(listProducts);
        TextView textView = this.empty;
        if (textView != null) {
            textView.setText(this.lowOnly ? "Sin productos con stock bajo" : "No hay productos");
        }
        LinearLayout linearLayout = this.emptyBox;
        if (linearLayout != null) {
            linearLayout.setVisibility(listProducts.isEmpty() ? 0 : 8);
        }
        if (this.summary != null) {
            this.summary.setText(listProducts.size() + (listProducts.size() == 1 ? " producto" : " productos") + "  -  " + db.lowStockCount() + " con stock bajo");
        }
        TextView textView2 = this.chipLow;
        if (textView2 != null) {
            Ui.iconText(textView2, "\uf071", "Stock bajo (" + db.lowStockCount() + ")");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateChips() {
        RippleDrawable rippleDrawableRipple;
        RippleDrawable rippleDrawableRipple2;
        MainActivity mainActivityActivity = activity();
        TextView textView = this.chipAll;
        boolean z = this.lowOnly;
        int i = Ui.DIM;
        textView.setTextColor(z ? Ui.DIM : -1);
        TextView textView2 = this.chipAll;
        if (this.lowOnly) {
            rippleDrawableRipple = Ui.ripple(mainActivityActivity, Ui.CARD2, 20.0f, 587202559);
        } else {
            rippleDrawableRipple = Ui.ripple(mainActivityActivity, Ui.ACCENT, 20.0f, 1157627903);
        }
        textView2.setBackground(rippleDrawableRipple);
        TextView textView3 = this.chipLow;
        if (this.lowOnly) {
            i = -1;
        }
        textView3.setTextColor(i);
        TextView textView4 = this.chipLow;
        if (this.lowOnly) {
            rippleDrawableRipple2 = Ui.ripple(mainActivityActivity, Ui.ACCENT, 20.0f, 1157627903);
        } else {
            rippleDrawableRipple2 = Ui.ripple(mainActivityActivity, Ui.CARD2, 20.0f, 587202559);
        }
        textView4.setBackground(rippleDrawableRipple2);
    }

    private TextView chip(String str, final boolean z, String glyph) {
        MainActivity mainActivityActivity = activity();
        TextView textViewTv = Ui.tv(mainActivityActivity, str, 12.0f, Ui.DIM, true);
        Ui.iconText(textViewTv, glyph, str);
        textViewTv.setPadding(Ui.dp(mainActivityActivity, 16.0f), Ui.dp(mainActivityActivity, 9.0f), Ui.dp(mainActivityActivity, 16.0f), Ui.dp(mainActivityActivity, 9.0f));
        textViewTv.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 20.0f, 587202559));
        textViewTv.setClickable(true);
        textViewTv.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                InventoryScreen.this.lowOnly = z;
                InventoryScreen.this.updateChips();
                InventoryScreen.this.load();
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
            linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, product.name, 15.0f, -1, true));
            double dDefaultMinStock = product.minStock > 0.0d ? product.minStock : db.defaultMinStock();
            linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, ((product.category == null || product.category.isEmpty()) ? "General" : product.category) + "  -  mínimo " + Ui.qty(dDefaultMinStock), 11.0f, Ui.DIM, false), InventoryScreen.this.marginTop(mainActivityActivity, 3));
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
            LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
            linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 20.0f), Ui.dp(mainActivityActivity, 4.0f), Ui.dp(mainActivityActivity, 20.0f), 0);
            final EditText editTextInput = Ui.input(mainActivityActivity, "Ej: Camiseta negra", z ? "" : product2.name);
            final EditText editTextInput2 = Ui.input(mainActivityActivity, "Ej: Ropa (opcional)", z ? "" : product2.category);
            final EditText editTextNumber = Ui.number(mainActivityActivity, "0.00", z ? "" : Ui.num(product2.cost));
            final EditText editTextNumber2 = Ui.number(mainActivityActivity, "0.00", z ? "" : Ui.num(product2.price));
            final EditText editTextNumber3 = Ui.number(mainActivityActivity, "0", z ? "0" : Ui.qty(product2.stock));
            final EditText editTextNumber4 = Ui.number(mainActivityActivity, "0 = general", z ? "0" : Ui.qty(product2.minStock));
            editTextInput.setContentDescription("campo_nombre");
            editTextInput2.setContentDescription("campo_categoria");
            editTextNumber.setContentDescription("campo_costo");
            editTextNumber2.setContentDescription("campo_precio");
            editTextNumber3.setContentDescription("campo_stock");
            editTextNumber4.setContentDescription("campo_minimo");
            field(linearLayoutColumn, "Nombre del producto", editTextInput);
            field(linearLayoutColumn, "Categoría", editTextInput2);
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
            linearLayoutColumn.addView(Ui.tv(mainActivityActivity, "El mínimo en 0 usa el valor general de Ajustes.", 10.0f, Ui.DIM, false), marginTop(mainActivityActivity, 10));
            ScrollView scrollView = new ScrollView(mainActivityActivity);
            scrollView.addView(linearLayoutColumn);
            Modal.Builder negativeButton = Ui.builder(mainActivityActivity).setTitle(z ? "Nuevo producto" : "Editar producto").setView(scrollView).setPositiveButton("Guardar", (DialogInterface.OnClickListener) null).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null);
            if (!z) {
                negativeButton.setNeutralButton("Eliminar", (DialogInterface.OnClickListener) null);
            }
            final Modal alertDialogCreate = negativeButton.create();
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
                            if (z) {
                                db.insertProduct(product2);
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
            }
        }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void productMenu(final Db.Product product) {
        Ui.builder(activity()).setTitle(product.name).setItems(new String[]{"Editar producto", "Agregar stock", "Vender", "Eliminar"}, new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.InventoryScreen.7
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                switch (i) {
                    case 0:
                        InventoryScreen.this.productDialog(product.id);
                        break;
                    case 1:
                        InventoryScreen.this.replenish(product);
                        break;
                    case 2:
                        InventoryScreen.this.activity().sellProduct(product.id);
                        break;
                    default:
                        InventoryScreen.this.confirmDelete(product, null);
                        break;
                }
            }
        }).setNegativeButton("Cerrar", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void replenish(final Db.Product product) {
        final MainActivity mainActivityActivity = activity();
        final EditText editTextNumber = Ui.number(mainActivityActivity, "Cantidad", "1");
        editTextNumber.setContentDescription("campo_reponer");
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 20.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 20.0f), 0);
        LinearLayout linearLayoutCard = Ui.card(mainActivityActivity);
        linearLayoutCard.addView(Ui.tv(mainActivityActivity, product.name, 15.0f, -1, true));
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
            TextView textViewTv = Ui.tv(mainActivityActivity, category.name + "  " + Ui.money(mainActivityActivity, category.price), 11.0f, -1, false);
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
