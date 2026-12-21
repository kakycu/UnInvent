package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.Intent;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AbsListView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends Activity {
    public static final int REQ_IMPORT_CSV = 7101;
    public static final int REQ_EXPORT_CSV = 7102;
    public static final int REQ_PICK_PDF_FOLDER = 7103;
    public static final int REQ_CAMERA = 7104;
    private FrameLayout content;
    private View currentScreenView;
    private TextView floatingUp;
    private TextView floatingDown;
    private DashboardScreen dashboard;
    private DebtsScreen debts;
    private Runnable pendingCameraAction;
    private InventoryScreen inventory;
    private SalesScreen sales;
    private SettingsScreen settings;
    private static final String[] TAB_LABELS = {"Inicio", "Inventario", "Ventas", "Deudas", "Ajustes"};
    private static boolean alertsChecked = false;
    private static final String[] TAB_ICONS = {"\uf015", "\uf466", "\uf07a", "\uf4c0", "\uf013"};
    private final TextView[] tabs = new TextView[5];
    private final TextView[] icons = new TextView[5];
    private final LinearLayout[] tabBoxes = new LinearLayout[5];
    private int current = 0;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Ui.applyTheme(this);
        Window window = getWindow();
        window.setStatusBarColor(Ui.BG);
        window.setNavigationBarColor(Ui.BG);
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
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
        // Botones flotantes para ir al inicio y al final de la ventana.
        addFloatingButtons(frameLayout);
        View view = new View(this);
        view.setBackgroundColor(Ui.LINE);
        linearLayout.addView(view, new LinearLayout.LayoutParams(-1, Ui.dp(this, 1.0f)));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setBackgroundColor(Ui.CARD2);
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
        LinearLayout closeBox = Ui.column(this);
        closeBox.setGravity(17);
        closeBox.setPadding(0, Ui.dp(this, 7.0f), 0, Ui.dp(this, 5.0f));
        closeBox.setClickable(true);
        closeBox.setFocusable(true);
        TextView closeIcon = Ui.faIcon(this, "\uf2f5", Ui.DIM, 20.0f);
        closeBox.addView(closeIcon);
        TextView closeLabel = new TextView(this);
        closeLabel.setText("Cerrar");
        closeLabel.setGravity(17);
        closeLabel.setTextSize(2, 10.5f);
        closeLabel.setTextColor(Ui.DIM);
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(-2, -2);
        closeLp.topMargin = Ui.dp(this, 3.0f);
        closeBox.addView(closeLabel, closeLp);
        closeBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmExit();
            }
        });
        linearLayout2.addView(closeBox, new LinearLayout.LayoutParams(0, -2, 1.0f));
        setContentView(linearLayout);
        show(bundle != null ? bundle.getInt("tab", 0) : 0);
        Notify.ensureChannels(this);
        if (!alertsChecked) {
            alertsChecked = true;
            final Activity ctx = this;
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Db db = Db.get(ctx);
                        List<Db.Product> lows = db.products("", true);
                        if (!lows.isEmpty()) {
                            String sample = lows.get(0).name;
                            Notify.showStock(ctx, lows.size(), sample);
                        }
                        List<Db.Debt> debts = db.debts(false);
                        StringBuilder sb = new StringBuilder();
                        int count = 0;
                        String today = Db.today();
                        for (Db.Debt d : debts) {
                            if (d.isPaid()) continue;
                            if (d.dueDate != null && !d.dueDate.isEmpty() && d.dueDate.compareTo(today) <= 0) {
                                count++;
                                if (sb.length() == 0) sb.append(d.customerName).append(" - ").append(Ui.money(ctx, d.balance()));
                            }
                        }
                        if (count > 0) {
                            Notify.showDebts(ctx, count, sb.toString());
                        }
                    } catch (Exception ignored) {
                    }
                }
            }).start();
        }
        if (!Db.get(this).licenseAccepted()) {
            License.show(this, true);
        }
        if (getIntent().getBooleanExtra("checkUpdates", false)) {
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    AppUpdater.check(MainActivity.this);
                }
            }, 500);
        }
    }

    public void requestCamera(Runnable onGranted) {
        if (android.content.pm.PackageManager.PERMISSION_GRANTED == checkSelfPermission(android.Manifest.permission.CAMERA)) {
            if (onGranted != null) {
                onGranted.run();
            }
            return;
        }
        this.pendingCameraAction = onGranted;
        requestPermissions(new String[]{android.Manifest.permission.CAMERA}, REQ_CAMERA);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_CAMERA && grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            if (this.pendingCameraAction != null) {
                this.pendingCameraAction.run();
                this.pendingCameraAction = null;
            }
        } else if (requestCode == REQ_CAMERA) {
            this.pendingCameraAction = null;
            Ui.toast(this, "Se necesita permiso de cámara para escanear.");
        }
    }

    protected void onActivityResult(int i, int i2, Intent intent) {
        IntentResult result = IntentIntegrator.parseActivityResult(i, i2, intent);
        if (result != null && result.getContents() != null) {
            BaseScreen screen = null;
            if (this.current == 1) {
                screen = this.inventory;
            } else if (this.current == 2) {
                screen = this.sales;
            }
            if (screen != null) {
                screen.onBarcodeScanned(result.getContents());
            }
            return;
        }
        if (i == ProductImages.REQUEST_CAPTURE || i == ProductImages.REQUEST_PICK) {
            this.inventory.onImageResult(i, i2, intent);
            return;
        }
        super.onActivityResult(i, i2, intent);
        if (i2 == -1 && intent != null && intent.getData() != null) {
            if (i == 7101) {
                this.settings.onCsvPicked(intent.getData());
            } else if (i == 7102) {
                this.settings.onCsvExportPicked(intent.getData());
            } else if (i == 7103 && intent != null && intent.getData() != null) {
                this.sales.onPdfFolderPicked(intent.getData());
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
            confirmExit();
        }
    }

    private void confirmExit() {
        Ui.builder(this).setTitle("Cerrar aplicación")
                .setMessage("¿Seguro que desea Cerrar la Aplicación UnInvent® de Inventarios y ventas?")
                .setPositiveButton("Sí", new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialogInterface, int i) {
                        finishAffinity();
                    }
                })
                .setNegativeButton("No", (android.content.DialogInterface.OnClickListener) null).show();
    }

    public void show(int i) {
        this.current = i;
        BaseScreen baseScreenScreenAt = screenAt(i);
        baseScreenScreenAt.refresh();
        if (this.currentScreenView != null) {
            this.content.removeView(this.currentScreenView);
        }
        this.currentScreenView = baseScreenScreenAt;
        this.content.addView(baseScreenScreenAt, new FrameLayout.LayoutParams(-1, -1));
        if (this.floatingUp != null) {
            this.floatingUp.bringToFront();
        }
        if (this.floatingDown != null) {
            this.floatingDown.bringToFront();
        }
        updateTabs();
    }

    private void addFloatingButtons(FrameLayout host) {
        MainActivity a = this;
        int size = Ui.dp(a, 42.0f);
        int margin = Ui.dp(a, 12.0f);
        this.floatingDown = Ui.faIcon(a, "\uf078", Ui.isDark(a) ? -1 : Ui.TEXT, 16.0f);
        this.floatingDown.setContentDescription("ir_final");
        this.floatingDown.setGravity(17);
        GradientDrawable bgDown = new GradientDrawable();
        bgDown.setColor(Ui.CARD2);
        bgDown.setCornerRadius(size / 2.0f);
        bgDown.setStroke(Ui.dp(a, 1.0f), Ui.HAIR);
        GradientDrawable bgDownPressed = new GradientDrawable();
        bgDownPressed.setColor(Ui.ACCENT);
        bgDownPressed.setCornerRadius(size / 2.0f);
        android.graphics.drawable.StateListDrawable contentDown = new android.graphics.drawable.StateListDrawable();
        contentDown.addState(new int[]{android.R.attr.state_pressed}, bgDownPressed);
        contentDown.addState(new int[]{}, bgDown);
        this.floatingDown.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x33FFFFFF), contentDown, null));
        this.floatingDown.setClickable(true);
        this.floatingDown.setFocusable(true);
        this.floatingDown.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                scrollCurrent(false);
            }
        });
        FrameLayout.LayoutParams lpDown = new FrameLayout.LayoutParams(size, size);
        lpDown.gravity = android.view.Gravity.BOTTOM | android.view.Gravity.END;
        lpDown.rightMargin = margin;
        lpDown.bottomMargin = Ui.dp(a, 74.0f);
        host.addView(this.floatingDown, lpDown);

        this.floatingUp = Ui.faIcon(a, "\uf077", Ui.isDark(a) ? -1 : Ui.TEXT, 16.0f);
        this.floatingUp.setContentDescription("ir_inicio");
        this.floatingUp.setGravity(17);
        GradientDrawable bgUp = new GradientDrawable();
        bgUp.setColor(Ui.CARD2);
        bgUp.setCornerRadius(size / 2.0f);
        bgUp.setStroke(Ui.dp(a, 1.0f), Ui.HAIR);
        GradientDrawable bgUpPressed = new GradientDrawable();
        bgUpPressed.setColor(Ui.ACCENT);
        bgUpPressed.setCornerRadius(size / 2.0f);
        android.graphics.drawable.StateListDrawable contentUp = new android.graphics.drawable.StateListDrawable();
        contentUp.addState(new int[]{android.R.attr.state_pressed}, bgUpPressed);
        contentUp.addState(new int[]{}, bgUp);
        this.floatingUp.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x33FFFFFF), contentUp, null));
        this.floatingUp.setClickable(true);
        this.floatingUp.setFocusable(true);
        this.floatingUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                scrollCurrent(true);
            }
        });
        FrameLayout.LayoutParams lpUp = new FrameLayout.LayoutParams(size, size);
        lpUp.gravity = android.view.Gravity.BOTTOM | android.view.Gravity.END;
        lpUp.rightMargin = margin;
        lpUp.bottomMargin = Ui.dp(a, 124.0f);
        host.addView(this.floatingUp, lpUp);
    }

    private void addFooterAboutButton(LinearLayout footer) {
        MainActivity a = this;
        LinearLayout box = Ui.column(a);
        box.setGravity(17);
        box.setPadding(0, Ui.dp(a, 7.0f), 0, Ui.dp(a, 5.0f));
        box.setClickable(true);
        box.setFocusable(true);
        TextView icon = Ui.faIcon(a, "\uf05a", Ui.DIM, 20.0f);
        box.addView(icon);
        TextView label = new TextView(a);
        label.setText("Sobre");
        label.setGravity(17);
        label.setTextSize(2, 10.5f);
        label.setTextColor(Ui.DIM);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.topMargin = Ui.dp(a, 3.0f);
        box.addView(label, lp);
        box.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showAbout();
            }
        });
        footer.addView(box, new LinearLayout.LayoutParams(0, -2, 1.0f));
    }

    public void showAbout() {
        AboutDialog.show(this);
    }

    private void scrollCurrent(boolean toTop) {
        View screen = this.currentScreenView;
        if (screen == null) {
            return;
        }
        ScrollView sv = findScrollView(screen);
        if (sv != null) {
            if (toTop) {
                sv.smoothScrollTo(0, 0);
            } else {
                sv.fullScroll(View.FOCUS_DOWN);
            }
            return;
        }
        ListView lv = findListView(screen);
        if (lv != null) {
            if (toTop) {
                lv.setSelection(0);
            } else if (lv.getCount() > 0) {
                lv.setSelection(lv.getCount() - 1);
            }
        }
    }

    private ScrollView findScrollView(View view) {
        if (view instanceof ScrollView) {
            return (ScrollView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                ScrollView found = findScrollView(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private ListView findListView(View view) {
        if (view instanceof ListView) {
            return (ListView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                ListView found = findListView(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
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

    public void manageCustomers() {
        this.debts.manageCustomers();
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

        public void onBarcodeScanned(String code) {
        }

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
