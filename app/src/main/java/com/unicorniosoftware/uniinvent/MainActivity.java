package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends Activity {
    public static final int REQ_IMPORT_CSV = 7101;
    public static final int REQ_EXPORT_CSV = 7102;
    private FrameLayout content;
    private DashboardScreen dashboard;
    private DebtsScreen debts;
    private InventoryScreen inventory;
    private SalesScreen sales;
    private SettingsScreen settings;
    private static final String[] TAB_LABELS = {"Inicio", "Inventario", "Ventas", "Deudas", "Ajustes"};
    private static final String[] TAB_ICONS = {"\uf015", "\uf466", "\uf07a", "\uf4c0", "\uf013"};
    private final TextView[] tabs = new TextView[5];
    private final TextView[] icons = new TextView[5];
    private final LinearLayout[] tabBoxes = new LinearLayout[5];
    private int current = 0;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Window window = getWindow();
        window.setStatusBarColor(Ui.BG);
        window.setNavigationBarColor(Ui.BG);
        window.setSoftInputMode(3);
        this.dashboard = new DashboardScreen(this);
        this.inventory = new InventoryScreen(this);
        this.sales = new SalesScreen(this);
        this.debts = new DebtsScreen(this);
        this.settings = new SettingsScreen(this);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(Ui.BG);
        FrameLayout frameLayout = new FrameLayout(this);
        this.content = frameLayout;
        linearLayout.addView(frameLayout, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        View view = new View(this);
        view.setBackgroundColor(Ui.LINE);
        linearLayout.addView(view, new LinearLayout.LayoutParams(-1, Ui.dp(this, 1.0f)));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setBackgroundColor(-15657441);
        linearLayout2.setPadding(Ui.dp(this, 8.0f), Ui.dp(this, 6.0f), Ui.dp(this, 8.0f), Ui.dp(this, 8.0f));
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        int i = 0;
        while (true) {
            String[] strArr = TAB_LABELS;
            if (i >= strArr.length) {
                break;
            }
            LinearLayout linearLayoutColumn = Ui.column(this);
            linearLayoutColumn.setGravity(17);
            linearLayoutColumn.setPadding(0, Ui.dp(this, 7.0f), 0, Ui.dp(this, 5.0f));
            linearLayoutColumn.setClickable(true);
            linearLayoutColumn.setFocusable(true);
            TextView imageViewIcon = Ui.faIcon(this, TAB_ICONS[i], Ui.DIM, 20.0f);
            linearLayoutColumn.addView(imageViewIcon);
            TextView textView = new TextView(this);
            textView.setText(strArr[i]);
            textView.setGravity(17);
            textView.setTextSize(2, 10.5f);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.topMargin = Ui.dp(this, 3.0f);
            linearLayoutColumn.addView(textView, layoutParams);
            final int tabIndex = i;
            linearLayoutColumn.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.MainActivity.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    MainActivity.this.show(tabIndex);
                }
            });
            this.tabs[i] = textView;
            this.icons[i] = imageViewIcon;
            this.tabBoxes[i] = linearLayoutColumn;
            linearLayout2.addView(linearLayoutColumn, new LinearLayout.LayoutParams(0, -2, 1.0f));
            i++;
        }
        setContentView(linearLayout);
        show(bundle != null ? bundle.getInt("tab", 0) : 0);
        if (!Db.get(this).licenseAccepted()) {
            License.show(this, true);
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i2 == -1 && intent != null && intent.getData() != null) {
            if (i == 7101) {
                this.settings.onCsvPicked(intent.getData());
            } else if (i == 7102) {
                this.settings.onCsvExportPicked(intent.getData());
            }
        }
    }

    @Override // android.app.Activity
    protected void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        bundle.putInt("tab", this.current);
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        screenAt(this.current).refresh();
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (this.current == 2 && this.sales.handleBack()) {
            return;
        }
        if (this.current != 0) {
            show(0);
        } else {
            super.onBackPressed();
        }
    }

    public void show(int i) {
        this.current = i;
        BaseScreen baseScreenScreenAt = screenAt(i);
        baseScreenScreenAt.refresh();
        this.content.removeAllViews();
        this.content.addView(baseScreenScreenAt, new FrameLayout.LayoutParams(-1, -1));
        updateTabs();
    }

    private BaseScreen screenAt(int i) {
        switch (i) {
            case 1:
                return this.inventory;
            case 2:
                return this.sales;
            case 3:
                return this.debts;
            case 4:
                return this.settings;
            default:
                return this.dashboard;
        }
    }

    private void updateTabs() {
        RippleDrawable rippleDrawableRipple;
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.tabs;
            if (i < textViewArr.length) {
                boolean z = i == this.current;
                TextView textView = textViewArr[i];
                int i2 = Ui.ACCENT;
                textView.setTextColor(z ? Ui.ACCENT : Ui.DIM);
                this.tabs[i].setTypeface(Typeface.create(z ? "sans-serif-medium" : "sans-serif", 0));
                TextView imageView = this.icons[i];
                if (!z) {
                    i2 = Ui.DIM;
                }
                imageView.setTextColor(i2);
                LinearLayout linearLayout = this.tabBoxes[i];
                if (z) {
                    rippleDrawableRipple = Ui.ripple(this, 440107766, 14.0f, 587202559);
                } else {
                    rippleDrawableRipple = Ui.ripple(this, 0, 14.0f, 587202559);
                }
                linearLayout.setBackground(rippleDrawableRipple);
                i++;
            } else {
                return;
            }
        }
    }

    public void refreshAll() {
        this.dashboard.refresh();
        this.inventory.refresh();
        this.sales.refresh();
        this.debts.refresh();
        this.settings.refresh();
    }

    public void goToDebts() {
        show(3);
    }

    public void goToSales() {
        this.sales.openCart();
        show(2);
    }

    public void goToSalesList() {
        this.sales.openList();
        show(2);
    }

    public void sellProduct(long j) {
        this.sales.openCartWith(j);
        show(2);
    }

    public void goToInventory(boolean z) {
        this.inventory.setLowOnly(z);
        show(1);
    }

    public void newProduct() {
        show(1);
        this.inventory.openNewProduct();
    }

    public void restock(long j) {
        show(1);
        this.inventory.replenishProduct(j);
    }

    public static abstract class BaseScreen extends LinearLayout {
        public abstract void refresh();

        public BaseScreen(Activity activity) {
            super(activity);
            setOrientation(1);
            setBackgroundColor(Ui.BG);
            setPadding(Ui.dp(activity, 16.0f), Ui.dp(activity, 12.0f), Ui.dp(activity, 16.0f), 0);
        }

        public MainActivity activity() {
            return (MainActivity) getContext();
        }
    }
}
