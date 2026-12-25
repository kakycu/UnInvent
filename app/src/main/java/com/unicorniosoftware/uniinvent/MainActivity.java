package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.Intent;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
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

public class MainActivity extends Activity {
    public static final int REQ_IMPORT_CSV = 7101;
    public static final int REQ_EXPORT_CSV = 7102;
    public static final int REQ_PICK_PDF_FOLDER = 7103;
    public static final int REQ_CAMERA = 7104;
    private FrameLayout content;
    private AppHeader header;
    private LinearLayout rootLayout;
    private View footerDivider;
    private LinearLayout footerBar;
    private View currentScreenView;
    private TextView floatingUp;
    private TextView floatingDown;
    private DashboardScreen dashboard;
    private DebtsScreen debts;
    private Runnable pendingCameraAction;
    private InventoryScreen inventory;
    private SalesScreen sales;
    private UsersScreen users;
    private SettingsScreen settings;
    private static final String[] TAB_LABELS = {"Inicio", "Inventario", "Ventas", "Deudas", "Usuarios", "Ajustes"};
    private static final String[] TAB_PERMISSIONS = {null, "inventario", "ventas", "deudas", "usuarios", "ajustes"};
    private static boolean alertsChecked = false;
    private static final String[] TAB_ICONS = {"\uf015", "\uf466", "\uf07a", "\uf4c0", "\uf0c0", "\uf013"};
    private final TextView[] tabs = new TextView[6];
    private final TextView[] icons = new TextView[6];
    private final LinearLayout[] tabBoxes = new LinearLayout[6];
    private int current = 0;

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (!getIntent().getBooleanExtra("auth_ok", false) || UserStore.currentUser(this) == null) {
            Intent authIntent = new Intent(this, AuthActivity.class);
            authIntent.putExtra("checkUpdates", getIntent().getBooleanExtra("checkUpdates", false));
            startActivity(authIntent);
            finish();
            return;
        }
        Ui.applyTheme(this);
        Window window = getWindow();
        window.setStatusBarColor(AppHeader.statusBarColor(this));
        window.setNavigationBarColor(Ui.BG);
        applySystemBarIcons(window);
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        this.dashboard = new DashboardScreen(this);
        this.inventory = new InventoryScreen(this);
        this.sales = new SalesScreen(this);
        this.debts = new UpdateDebtsScreen(this);
        this.users = new UsersScreen(this);
        this.settings = new UpdateSettingsScreen(this);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(Ui.BG);
        this.rootLayout = linearLayout;
        // Header fijo: queda fuera del contenido desplazable de cada pantalla.
        this.header = new AppHeader(this);
        linearLayout.addView(this.header, new LinearLayout.LayoutParams(-1, -2));
        FrameLayout frameLayout = new FrameLayout(this);
        this.content = frameLayout;
        linearLayout.addView(frameLayout, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        addFloatingButtons(frameLayout);
        View view = new View(this);
        view.setBackgroundColor(Ui.LINE);
        this.footerDivider = view;
        linearLayout.addView(view, new LinearLayout.LayoutParams(-1, Ui.dp(this, 1.0f)));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setBackgroundColor(Ui.CARD2);
        linearLayout2.setPadding(Ui.dp(this, 4.0f), Ui.dp(this, 6.0f), Ui.dp(this, 4.0f), Ui.dp(this, 8.0f));
        this.footerBar = linearLayout2;
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        // Ajustes no tiene pestaña en el footer: se abre desde el icono del header.
        for (int i = 0; i < TAB_LABELS.length - 1; i++) {
            LinearLayout tab = Ui.column(this);
            tab.setGravity(17);
            tab.setPadding(0, Ui.dp(this, 7.0f), 0, Ui.dp(this, 5.0f));
            tab.setClickable(true);
            tab.setFocusable(true);
            TextView icon = Ui.faIcon(this, TAB_ICONS[i], Ui.DIM, 20.0f);
            tab.addView(icon);
            TextView label = new TextView(this);
            label.setText(TAB_LABELS[i]);
            label.setGravity(17);
            label.setTextSize(2, 9.0f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.topMargin = Ui.dp(this, 3.0f);
            tab.addView(label, lp);
            final int tabIndex = i;
            tab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    MainActivity.this.show(tabIndex);
                }
            });
            this.tabs[i] = label;
            this.icons[i] = icon;
            this.tabBoxes[i] = tab;
            linearLayout2.addView(tab, new LinearLayout.LayoutParams(0, -2, 1.0f));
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
        closeLabel.setTextSize(2, 9.0f);
        closeLabel.setTextColor(Ui.DIM);
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(-2, -2);
        closeLp.topMargin = Ui.dp(this, 3.0f);
        closeBox.addView(closeLabel, closeLp);
        closeBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmExit();
            }
        });
        linearLayout2.addView(closeBox, new LinearLayout.LayoutParams(0, -2, 1.0f));
        setContentView(linearLayout);
        int startTab = bundle != null ? bundle.getInt("tab", 0) : 0;
        if (!allowedTab(startTab)) {
            startTab = 0;
        }
        show(startTab);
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
                            Notify.showStock(ctx, lows.size(), lows.get(0).name);
                        }
                        List<Db.Debt> debtsList = db.debts(false);
                        StringBuilder sb = new StringBuilder();
                        int count = 0;
                        String today = Db.today();
                        for (Db.Debt d : debtsList) {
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
        if (getIntent().getBooleanExtra("checkUpdates", false) && UpdateSettings.autoCheckEnabled(this)) {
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

    @Override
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
            if (i == REQ_IMPORT_CSV) {
                this.settings.onCsvPicked(intent.getData());
            } else if (i == REQ_EXPORT_CSV) {
                this.settings.onCsvExportPicked(intent.getData());
            } else if (i == REQ_PICK_PDF_FOLDER) {
                this.sales.onPdfFolderPicked(intent.getData());
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        bundle.putInt("tab", this.current);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (this.header != null) {
            this.header.refreshHeader();
        }
        screenAt(this.current).refresh();
    }

    @Override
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

    public void confirmExit() {
        ExitModal.show(this);
    }

    // ---------- Permisos por rol ----------

    private boolean allowedTab(int tab) {
        if (tab < 0 || tab >= TAB_PERMISSIONS.length) return false;
        String perm = TAB_PERMISSIONS[tab];
        return perm == null || UserStore.allowed(this, perm);
    }

    private void denied(String action, String perm) {
        UserStore.User u = UserStore.currentUser(this);
        String role = u == null ? "tu rol" : u.role();
        String message = "Tu rol (" + role + ") no tiene permiso para " + action
                + ". Pide al administrador que active el permiso \"" + perm + "\" para tu tipo de usuario.";
        Ui.builder(this).setTitle("Acceso restringido")
                .setMessage(message)
                .setPositiveButton("Entendido", (android.content.DialogInterface.OnClickListener) null).show();
    }

    private boolean requirePermission(String perm, String action) {
        if (UserStore.allowed(this, perm)) return true;
        denied(action, perm);
        return false;
    }

    public void show(int i) {
        if (i < 0 || i >= TAB_PERMISSIONS.length) i = 0;
        String perm = TAB_PERMISSIONS[i];
        if (perm != null && !UserStore.allowed(this, perm)) {
            denied("abrir " + TAB_LABELS[i], perm);
            return;
        }
        this.current = i;
        if (this.header != null) {
            this.header.refreshHeader();
        }
        BaseScreen screen = screenAt(i);
        screen.refresh();
        if (this.currentScreenView != null) {
            this.content.removeView(this.currentScreenView);
        }
        this.currentScreenView = screen;
        this.content.addView(screen, new FrameLayout.LayoutParams(-1, -1));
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
        styleFloatingButton(this.floatingDown);
        this.floatingDown.setClickable(true);
        this.floatingDown.setFocusable(true);
        this.floatingDown.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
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
        styleFloatingButton(this.floatingUp);
        this.floatingUp.setClickable(true);
        this.floatingUp.setFocusable(true);
        this.floatingUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                scrollCurrent(true);
            }
        });
        FrameLayout.LayoutParams lpUp = new FrameLayout.LayoutParams(size, size);
        lpUp.gravity = android.view.Gravity.BOTTOM | android.view.Gravity.END;
        lpUp.rightMargin = margin;
        lpUp.bottomMargin = Ui.dp(a, 124.0f);
        host.addView(this.floatingUp, lpUp);
    }

    private void styleFloatingButton(TextView button) {
        if (button == null) {
            return;
        }
        int size = Ui.dp(this, 42.0f);
        button.setTextColor(Ui.isDark(this) ? -1 : Ui.TEXT);
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(Ui.CARD2);
        normal.setCornerRadius(size / 2.0f);
        normal.setStroke(Ui.dp(this, 1.0f), Ui.HAIR);
        GradientDrawable pressed = new GradientDrawable();
        pressed.setColor(Ui.ACCENT);
        pressed.setCornerRadius(size / 2.0f);
        android.graphics.drawable.StateListDrawable content = new android.graphics.drawable.StateListDrawable();
        content.addState(new int[]{android.R.attr.state_pressed}, pressed);
        content.addState(new int[]{}, normal);
        button.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x33FFFFFF), content, null));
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
            public void onClick(View v) {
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
                return this.users;
            case 5:
                return this.settings;
            default:
                return this.dashboard;
        }
    }

    /** Actualiza el footer bar segun los permisos actuales del usuario en sesion. */
    public void updateTabPermissions() {
        updateTabs();
    }

    private void updateTabs() {
        for (int i = 0; i < this.tabs.length; i++) {
            TextView label = this.tabs[i];
            if (label == null || this.icons[i] == null || this.tabBoxes[i] == null) {
                continue;
            }
            boolean selected = i == this.current;
            boolean allowed = allowedTab(i);
            int color = selected ? Ui.ACCENT : (allowed ? Ui.DIM : Ui.RED);
            label.setTextColor(color);
            label.setTypeface(Typeface.create(selected ? "sans-serif-medium" : "sans-serif", 0));
            this.icons[i].setTextColor(color);
            LinearLayout box = this.tabBoxes[i];
            int selectedBg = (Ui.ACCENT & 0x00FFFFFF) | 0x1A000000;
            box.setBackground(selected
                    ? Ui.ripple(this, selectedBg, 14.0f, 587202559)
                    : Ui.ripple(this, 0, 14.0f, 587202559));
        }
    }

    /** Ajusta los iconos de las barras del sistema para que contrasten con el tema activo. */
    private void applySystemBarIcons(Window window) {
        View decor = window.getDecorView();
        int flags = decor.getSystemUiVisibility();
        boolean dark = Ui.isDark(this);
        if (Build.VERSION.SDK_INT >= 23) {
            if (dark) {
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            } else {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            }
        }
        if (Build.VERSION.SDK_INT >= 26) {
            if (dark) {
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            } else {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
        }
        decor.setSystemUiVisibility(flags);
    }

    /** Cambia el tema sin recrear la actividad: no reinicia la pantalla ni repite comprobaciones. */
    public void applyThemeInPlace() {
        Ui.applyTheme(this);
        Window window = getWindow();
        window.setStatusBarColor(AppHeader.statusBarColor(this));
        window.setNavigationBarColor(Ui.BG);
        applySystemBarIcons(window);
        if (this.rootLayout != null) {
            this.rootLayout.setBackgroundColor(Ui.BG);
        }
        if (this.footerDivider != null) {
            this.footerDivider.setBackgroundColor(Ui.LINE);
        }
        if (this.footerBar != null) {
            this.footerBar.setBackgroundColor(Ui.CARD2);
        }
        if (this.header != null) {
            this.header.refreshHeader();
        }
        for (int i = 0; i < TAB_PERMISSIONS.length; i++) {
            BaseScreen s = screenAt(i);
            if (s != null) {
                s.setBackgroundColor(Ui.BG);
            }
        }
        styleFloatingButton(this.floatingUp);
        styleFloatingButton(this.floatingDown);
        this.content.setBackgroundColor(Ui.BG);
        BaseScreen screen = screenAt(this.current);
        int savedScroll = -1;
        int savedPosition = -1;
        int savedTop = 0;
        if (this.currentScreenView != null) {
            ScrollView oldScroll = findScrollView(this.currentScreenView);
            if (oldScroll != null) {
                savedScroll = oldScroll.getScrollY();
            }
            ListView oldList = findListView(this.currentScreenView);
            if (oldList != null) {
                savedPosition = oldList.getFirstVisiblePosition();
                View firstChild = oldList.getChildAt(0);
                savedTop = firstChild == null ? 0 : firstChild.getTop();
            }
        }
        screen.refresh();
        final int targetScroll = savedScroll;
        if (targetScroll >= 0) {
            final ScrollView scroll = findScrollView(screen);
            if (scroll != null) {
                scroll.post(new Runnable() {
                    @Override
                    public void run() {
                        scroll.scrollTo(0, targetScroll);
                    }
                });
            }
        }
        final int targetPosition = savedPosition;
        final int targetTop = savedTop;
        if (targetPosition >= 0) {
            final ListView list = findListView(screen);
            if (list != null) {
                list.post(new Runnable() {
                    @Override
                    public void run() {
                        list.setSelectionFromTop(targetPosition, targetTop);
                    }
                });
            }
        }
        updateTabs();
    }

    public void refreshAll() {
        if (this.header != null) {
            this.header.refreshHeader();
        }
        this.dashboard.refresh();
        this.inventory.refresh();
        this.sales.refresh();
        this.debts.refresh();
        this.users.refresh();
        this.settings.refresh();
    }

    public void goToDebts() {
        if (!requirePermission("deudas", "ver Deudas")) return;
        show(3);
    }

    public void goToSales() {
        if (!requirePermission("ventas", "usar Ventas")) return;
        this.sales.openCart();
        show(2);
    }

    public void goToSalesList() {
        if (!requirePermission("ventas", "usar Ventas")) return;
        this.sales.openList();
        show(2);
    }

    public void sellProduct(long j) {
        if (!requirePermission("inventario", "vender productos")) return;
        this.sales.openCartWith(j);
        show(2);
    }

    public void goToInventory(boolean z) {
        if (!requirePermission("inventario", "ver Inventario")) return;
        this.inventory.setLowOnly(z);
        show(1);
    }

    public void manageCustomers() {
        if (!requirePermission("deudas", "gestionar clientes")) return;
        this.debts.manageCustomers();
    }

    public void newProduct() {
        if (!requirePermission("inventario", "crear productos")) return;
        show(1);
        this.inventory.openNewProduct();
    }

    public void restock(long j) {
        if (!requirePermission("inventario", "reponer productos")) return;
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
