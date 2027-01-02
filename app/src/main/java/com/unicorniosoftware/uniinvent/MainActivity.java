package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import java.util.Calendar;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.MotionEvent;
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
    public static final int REQ_AUDIO = 7106;
    public static final int REQ_LOCATION = 7105;
    public static final int REQ_EXPORT_BUSINESS_BACKUP = 7107;
    public static final int REQ_EXPORT_ALL_BACKUP = 7108;
    public static final int REQ_IMPORT_ALL_BACKUP = 7109;
    private FrameLayout content;
    private AppHeader header;
    private LinearLayout rootLayout;
    private View footerDivider;
    private LinearLayout footerBar;
    private View currentScreenView;
    private TextView floatingUp;
    private TextView floatingDown;
    private TextView closeFooterIcon;
    private TextView closeFooterLabel;
    private TextView floatingExit;
    private TextView floatingSale;
    private DashboardScreen dashboard;
    private DebtsScreen debts;
    private Runnable pendingCameraAction;
    private Runnable pendingAudioAction;
    private Runnable pendingLocationAction;
    private InventoryScreen inventory;
    private SalesScreen sales;
    private UsersScreen users;
    private SettingsScreen settings;

    public void openGeneralBackupThenWipe() {
        if (settings instanceof UpdateSettingsScreen) {
            ((UpdateSettingsScreen) settings).openGeneralBackupModalForWipe();
        }
    }
    private CashScreen cash;
    private ReportsScreen reports;
    private MoneyCounterScreen counter;
    private ControlLegalScreen controlLegal;
    private int controlLegalReturnTab = 0;
    private boolean lowStockNotified = false;
    private int counterReturnTab = 0;
    private static final String[] TAB_LABELS = {"Inicio", "Caja", "Inventario", "Ventas", "Deudas", "Usuarios", "Ajustes"};
    private static final String[] TAB_PERMISSIONS = {null, "caja", "inventario", "ventas", "deudas", "usuarios", null};
    private static boolean alertsChecked = false;
    private static final String[] TAB_ICONS = {"\uf015", "\uf788", "\uf466", "\uf07a", "\uf4c0", "\uf0c0", "\uf013"};
    private final TextView[] tabs = new TextView[7];
    private android.view.GestureDetector swipeDetector;
    private final TextView[] icons = new TextView[7];
    private final LinearLayout[] tabBoxes = new LinearLayout[7];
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
        this.cash = new CashScreen(this);
        this.reports = new ReportsScreen(this);
        this.counter = MoneyCounterScreen.create(this);
        this.inventory = new InventoryScreen(this);
        this.sales = new SalesScreen(this);
        this.debts = new UpdateDebtsScreen(this);
        this.users = new UsersScreen(this);
        this.settings = new UpdateSettingsScreen(this);
        this.controlLegal = new ControlLegalScreen(this);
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
        linearLayout2.setPadding(Ui.dp(this, 2.0f), Ui.dp(this, 5.0f), Ui.dp(this, 2.0f), Ui.dp(this, 7.0f));
        this.footerBar = linearLayout2;
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        // Ajustes no tiene pestaña en el footer: se abre desde el icono del header.
        // Usuarios se movió al header. Caja se muestra en el footer después de Inventario.
        int[] footerTabs = {0, 2, 1, 3, 4};
        for (int i : footerTabs) {
            LinearLayout tab = Ui.column(this);
            tab.setGravity(17);
            tab.setPadding(0, Ui.dp(this, 6.0f), 0, Ui.dp(this, 4.0f));
            tab.setClickable(true);
            tab.setFocusable(true);
            TextView icon = Ui.faIcon(this, TAB_ICONS[i], Ui.DIM, 18.0f);
            tab.addView(icon);
            TextView label = new TextView(this);
            label.setText(TAB_LABELS[i]);
            label.setGravity(17);
            label.setSingleLine(true);
            label.setTextSize(2, 10.5f);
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
        closeBox.setPadding(0, Ui.dp(this, 6.0f), 0, Ui.dp(this, 4.0f));
        closeBox.setClickable(true);
        closeBox.setFocusable(true);
        this.closeFooterIcon = Ui.faIcon(this, "\uf2f5", Ui.DIM, 18.0f);
        closeBox.addView(this.closeFooterIcon);
        this.closeFooterLabel = new TextView(this);
        this.closeFooterLabel.setText("Cerrar");
        this.closeFooterLabel.setGravity(17);
        this.closeFooterLabel.setSingleLine(true);
        this.closeFooterLabel.setTextSize(2, 9.5f);
        this.closeFooterLabel.setTextColor(Ui.DIM);
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(-2, -2);
        closeLp.topMargin = Ui.dp(this, 3.0f);
        closeBox.addView(this.closeFooterLabel, closeLp);
        closeBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmExit();
            }
        });
        linearLayout2.addView(closeBox, new LinearLayout.LayoutParams(0, -2, 1.0f));
        setContentView(linearLayout);
        this.swipeDetector = new android.view.GestureDetector(this, new android.view.GestureDetector.SimpleOnGestureListener() {
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (e1 == null || e2 == null) return false;
                if (getCurrentFocus() instanceof android.widget.EditText) return false;
                float dx = e2.getX() - e1.getX();
                float dy = e2.getY() - e1.getY();
                if (Math.abs(dx) < 150f) return false;
                if (Math.abs(dy) > Math.abs(dx) * 0.4f) return false;
                if (Math.abs(velocityX) < 900f) return false;
                if (Math.abs(velocityX) < Math.abs(velocityY) * 2f) return false;
                int[] order = {0, 2, 1, 3, 4};
                int curIndex = -1;
                for (int i = 0; i < order.length; i++) if (order[i] == MainActivity.this.current) { curIndex = i; break; }
                if (curIndex < 0) return false;
                if (dx < 0) { if (curIndex + 1 < order.length) { MainActivity.this.show(order[curIndex + 1]); return true; } }
                else { if (curIndex - 1 >= 0) { MainActivity.this.show(order[curIndex - 1]); return true; } }
                return false;
            }
        });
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
                        if (!lows.isEmpty() && UpdateSettings.stockAlertsEnabled(ctx)) {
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
                        if (count > 0 && UpdateSettings.debtAlertsEnabled(ctx)) {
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

    public void requestAudio(Runnable onGranted) {
        if (android.content.pm.PackageManager.PERMISSION_GRANTED == checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)) {
            if (onGranted != null) {
                onGranted.run();
            }
            return;
        }
        this.pendingAudioAction = onGranted;
        requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, REQ_AUDIO);
    }

    public void requestLocation(Runnable onGranted) {
        if (android.content.pm.PackageManager.PERMISSION_GRANTED == checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)) {
            if (onGranted != null) onGranted.run();
            return;
        }
        this.pendingLocationAction = onGranted;
        requestPermissions(new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, REQ_LOCATION);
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
        } else if (requestCode == REQ_AUDIO) {
            if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                if (this.pendingAudioAction != null) {
                    this.pendingAudioAction.run();
                    this.pendingAudioAction = null;
                }
            } else {
                this.pendingAudioAction = null;
                Ui.toast(this, "Se necesita permiso de micrófono para grabar audio.");
            }
        } else if (requestCode == REQ_LOCATION) {
            if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                if (this.pendingLocationAction != null) {
                    this.pendingLocationAction.run();
                    this.pendingLocationAction = null;
                }
            } else {
                this.pendingLocationAction = null;
                Ui.toast(this, "Se necesita permiso de ubicación para buscar dispositivos.");
            }
        }
    }

    @Override
    protected void onActivityResult(int i, int i2, Intent intent) {
        IntentResult result = IntentIntegrator.parseActivityResult(i, i2, intent);
        if (result != null && result.getContents() != null) {
            BaseScreen screen = null;
            if (this.current == 2) {
                screen = this.inventory;
            } else if (this.current == 3) {
                screen = this.sales;
            } else if (this.current == 7) {
                screen = this.reports;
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
            } else if (i == REQ_EXPORT_BUSINESS_BACKUP) {
                BusinessUi.onExportPicked(this, intent.getData());
            } else if (i == REQ_EXPORT_ALL_BACKUP) {
                if (this.settings instanceof UpdateSettingsScreen) {
                    ((UpdateSettingsScreen) this.settings).onGeneralExportPicked(intent.getData());
                }
            } else if (i == REQ_IMPORT_ALL_BACKUP) {
                if (this.settings instanceof UpdateSettingsScreen) {
                    ((UpdateSettingsScreen) this.settings).onGeneralImportPicked(intent.getData());
                }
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
        if (this.currentScreenView == this.controlLegal && this.controlLegal != null) {
            this.controlLegal.refresh();
        } else {
            screenAt(this.current).refresh();
        }
        checkScheduledCashClose();
        if (!this.lowStockNotified) {
            this.lowStockNotified = true;
            int low = Db.get(this).lowStockCount();
            if (low > 0) {
                Ui.toast(this, "Hay " + low + " producto(s) con stock bajo");
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (this.current == -1) {
            show(this.controlLegalReturnTab >= 0 && this.controlLegalReturnTab <= 7 ? this.controlLegalReturnTab : 0);
            return;
        }
        if (this.current == 8) {
            closeMoneyCounter();
            return;
        }
        if (this.current == 3 && this.sales.handleBack()) {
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

    public void showMoneyCounter() {
        show(8);
    }

    public void closeMoneyCounter() {
        int target = this.counterReturnTab;
        if (target < 0 || target > 7 || !allowedTab(target)) {
            target = 0;
        }
        show(target);
    }

    private boolean allowedTab(int tab) {
        if (tab == 8) {
            return true;
        }
        if (tab == 7) {
            return UserStore.allowed(this, "reportes");
        }
        if (tab == 5) {
            return true;
        }
        if (tab < 0 || tab >= TAB_PERMISSIONS.length) return false;
        String perm = TAB_PERMISSIONS[tab];
        return perm == null || UserStore.allowed(this, perm);
    }

    private void denied(String action, String perm) {
        UserStore.User u = UserStore.currentUser(this);
        String role = u == null ? "tu rol" : u.role();
        String message = "Tu rol (" + role + ") no tiene permiso para " + action
                + ". Pide al administrador que active el permiso \"" + perm + "\" para tu tipo de usuario.";
        RestrictedAccessModal.show(this, message);
    }

    private boolean requirePermission(String perm, String action) {
        if (UserStore.allowed(this, perm)) return true;
        denied(action, perm);
        return false;
    }

    public void show(int i) {
        if (i < 0) i = 0;
        if (i == 8) {
            if (this.current != 8) {
                this.counterReturnTab = this.current;
            }
        } else if (i != 7 && i >= TAB_PERMISSIONS.length) {
            i = 0;
        }
        if (i != 5 && i == 7 && !UserStore.allowed(this, "reportes")) i = 0;
        String perm = (i == 7) ? "reportes" : ((i >= 0 && i < TAB_PERMISSIONS.length) ? TAB_PERMISSIONS[i] : null);
        if (i != 5 && perm != null && !UserStore.allowed(this, perm)) {
            denied("abrir " + (i == 7 ? "Reportes" : TAB_LABELS[i]), perm);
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
        if (this.floatingExit != null) {
            this.floatingExit.bringToFront();
        }
        if (this.floatingSale != null) {
            this.floatingSale.bringToFront();
        }
        updateFloatingForScreen();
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

        this.floatingSale = Ui.faIcon(a, "\uf067", Ui.ACCENT, 16.0f);
        this.floatingSale.setContentDescription("nueva_venta_rapida");
        this.floatingSale.setGravity(17);
        styleFloatingButton(this.floatingSale);
        this.floatingSale.setClickable(true);
        this.floatingSale.setFocusable(true);
        this.floatingSale.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (MainActivity.this.screenAt(3) instanceof SalesScreen) {
                    ((SalesScreen) MainActivity.this.screenAt(3)).openCart();
                }
                MainActivity.this.show(3);
            }
        });
        FrameLayout.LayoutParams lpSale = new FrameLayout.LayoutParams(size, size);
        lpSale.gravity = android.view.Gravity.BOTTOM | android.view.Gravity.END;
        lpSale.rightMargin = margin;
        lpSale.bottomMargin = Ui.dp(a, 99.0f);
        host.addView(this.floatingSale, lpSale);
        this.floatingSale.setVisibility(View.GONE);

        this.floatingExit = Ui.faIcon(a, "\uf2f5", Ui.isDark(a) ? -1 : Ui.TEXT, 16.0f);
        this.floatingExit.setContentDescription("contador_salir");
        this.floatingExit.setGravity(17);
        styleFloatingButton(this.floatingExit);
        this.floatingExit.setClickable(true);
        this.floatingExit.setFocusable(true);
        this.floatingExit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeMoneyCounter();
            }
        });
        FrameLayout.LayoutParams lpExit = new FrameLayout.LayoutParams(size, size);
        lpExit.gravity = android.view.Gravity.BOTTOM | android.view.Gravity.END;
        lpExit.rightMargin = margin;
        lpExit.bottomMargin = Ui.dp(a, 99.0f);
        host.addView(this.floatingExit, lpExit);
        this.floatingExit.setVisibility(View.GONE);
    }

    /** Ajusta los botones flotantes: en el contador se muestran inicio, salir y final. */
    private void updateFloatingForScreen() {
        boolean counter = this.current == 8;
        boolean sales = this.current == 3;
        if (this.floatingExit != null) {
            this.floatingExit.setVisibility(counter ? View.VISIBLE : View.GONE);
        }
        if (this.floatingSale != null) {
            this.floatingSale.setVisibility(sales ? View.VISIBLE : View.GONE);
        }
        if (this.floatingDown != null) {
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) this.floatingDown.getLayoutParams();
            lp.bottomMargin = Ui.dp(this, counter ? 214.0f : 74.0f);
            this.floatingDown.setLayoutParams(lp);
        }
        if (this.floatingExit != null) {
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) this.floatingExit.getLayoutParams();
            lp.bottomMargin = Ui.dp(this, counter ? 264.0f : 99.0f);
            this.floatingExit.setLayoutParams(lp);
        }
        if (this.floatingUp != null) {
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) this.floatingUp.getLayoutParams();
            lp.bottomMargin = Ui.dp(this, counter ? 314.0f : 124.0f);
            this.floatingUp.setLayoutParams(lp);
        }
        TextView[] floats = {this.floatingUp, this.floatingExit, this.floatingSale, this.floatingDown};
        for (TextView b : floats) {
            if (b == null) {
                continue;
            }
            if (counter) {
                styleCounterFloatingButton(b);
            } else {
                styleFloatingButton(b);
            }
        }
    }

    /** En el Contador los flotantes son azules en tema claro y verdes en tema oscuro. */
    private void styleCounterFloatingButton(TextView button) {
        if (button == null) {
            return;
        }
        boolean dark = Ui.isDark(this);
        int normalColor = dark ? 0xFF2FB96A : 0xFF2563EB;
        int pressedColor = dark ? 0xFF1E8E4D : 0xFF1D4ED8;
        int size = Ui.dp(this, 42.0f);
        button.setTextColor(0xFFFFFFFF);
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(normalColor);
        normal.setCornerRadius(size / 2.0f);
        GradientDrawable pressed = new GradientDrawable();
        pressed.setColor(pressedColor);
        pressed.setCornerRadius(size / 2.0f);
        android.graphics.drawable.StateListDrawable content = new android.graphics.drawable.StateListDrawable();
        content.addState(new int[]{android.R.attr.state_pressed}, pressed);
        content.addState(new int[]{}, normal);
        button.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x33FFFFFF), content, null));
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

    private void checkScheduledCashClose() {
        try {
            SharedPreferences prefs = BusinessManager.configPrefs(this);
            String time = prefs.getString("cash_auto_close_time", "");
            if (time == null || time.trim().isEmpty()) {
                return;
            }
            Db db = Db.get(this);
            Db.CashSession open = db.openSessionForDate(Db.today());
            if (open == null) {
                return;
            }
            String last = prefs.getString("cash_auto_close_last", "");
            if (Db.today().equals(last)) {
                return;
            }
            String[] parts = time.trim().split(":");
            if (parts.length != 2) {
                return;
            }
            int schedMin = Integer.parseInt(parts[0].trim()) * 60 + Integer.parseInt(parts[1].trim());
            Calendar now = Calendar.getInstance();
            int nowMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
            if (nowMin < schedMin) {
                return;
            }
            double expected = db.sessionExpected(open.id);
            String msg = "Hora de cierre programada (" + time + ").\nEsperado: " + ReportsCalc.money(db, expected) + "\n¿Cerrar la caja ahora?";
            Ui.builder(this).setTitle("Cierre programado").setMessage(msg)
                    .setPositiveButton("Cerrar", new android.content.DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(android.content.DialogInterface dialog, int which) {
                            UserStore.User user = UserStore.currentUser(MainActivity.this);
                            String userName = user != null && user.name != null ? user.name : "";
                            boolean ok = db.closeCashSession(open.id, expected, userName, "Cierre programado");
                            if (ok) {
                                prefs.edit().putString("cash_auto_close_last", Db.today()).apply();
                                Ui.toast(MainActivity.this, "Caja cerrada");
                                if (cash != null) {
                                    cash.refresh();
                                }
                            } else {
                                Ui.toast(MainActivity.this, "No se pudo cerrar la caja");
                            }
                        }
                    })
                    .setNegativeButton("Cancelar", (android.content.DialogInterface.OnClickListener) null).show();
        } catch (Exception ignored) {
        }
    }

    private BaseScreen screenAt(int i) {
        switch (i) {
            case 1:
                return this.cash;
            case 2:
                return this.inventory;
            case 3:
                return this.sales;
            case 4:
                return this.debts;
            case 5:
                return this.users;
            case 6:
                return this.settings;
            case 7:
                return this.reports;
            case 8:
                return this.counter;
            default:
                return this.dashboard;
                }
    }

    public ReportsScreen getReportsScreen() {
        return this.reports;
    }

    public SettingsScreen getSettingsScreen() {
        return this.settings;
    }

    public ControlLegalScreen getControlLegalScreen() {
        return this.controlLegal;
    }

    public void openControlLegal() {
        this.controlLegalReturnTab = this.current < 0 ? 0 : this.current;
        this.current = -1;
        this.controlLegal.refresh();
        if (this.currentScreenView != null) {
            this.content.removeView(this.currentScreenView);
        }
        this.currentScreenView = this.controlLegal;
        this.content.addView(this.controlLegal, new FrameLayout.LayoutParams(-1, -1));
        if (this.header != null) {
            this.header.refreshHeader();
        }
        updateFloatingForScreen();
        updateTabs();
    }

    /** Actualiza el footer bar segun los permisos actuales del usuario en sesion. */
    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (this.swipeDetector != null) {
            this.swipeDetector.onTouchEvent(ev);
        }
        return super.dispatchTouchEvent(ev);
    }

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
            if (i == 1 && allowed && !selected) {
                Db.CashSession openToday = Db.get(this).openSession();
                color = (openToday != null) ? Ui.GREEN : Ui.RED;
            }
            label.setTextColor(color);
            label.setTypeface(Typeface.create(selected ? "sans-serif-medium" : "sans-serif", 0));
            this.icons[i].setTextColor(color);
            LinearLayout box = this.tabBoxes[i];
            int selectedBg = (Ui.ACCENT & 0x00FFFFFF) | 0x1A000000;
            box.setBackground(selected
                    ? Ui.ripple(this, selectedBg, 14.0f, 587202559)
                    : Ui.ripple(this, 0, 14.0f, 587202559));
        }
        if (this.closeFooterIcon != null) this.closeFooterIcon.setTextColor(Ui.DIM);
        if (this.closeFooterLabel != null) this.closeFooterLabel.setTextColor(Ui.DIM);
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
        for (int i = 0; i <= 8; i++) {
            BaseScreen s = screenAt(i);
            if (s != null) {
                s.setBackgroundColor(Ui.BG);
            }
        }
        updateFloatingForScreen();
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
        if (this.currentScreenView == this.controlLegal && this.controlLegal != null) {
            this.controlLegal.rebuild();
        }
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

    private static void safeRefresh(Runnable action) {
        try {
            action.run();
        } catch (Exception e) {
            android.util.Log.e("MainActivity", "No se pudo refrescar una pantalla", e);
        }
    }

    public void refreshAll() {
        if (this.header != null) {
            safeRefresh(new Runnable() {
                @Override
                public void run() {
                    MainActivity.this.header.refreshHeader();
                }
            });
        }
        safeRefresh(new Runnable() { @Override public void run() { MainActivity.this.dashboard.refresh(); } });
        safeRefresh(new Runnable() { @Override public void run() { MainActivity.this.cash.refresh(); } });
        safeRefresh(new Runnable() { @Override public void run() { MainActivity.this.reports.refresh(); } });
        safeRefresh(new Runnable() { @Override public void run() { MainActivity.this.inventory.refresh(); } });
        safeRefresh(new Runnable() { @Override public void run() { MainActivity.this.sales.refresh(); } });
        safeRefresh(new Runnable() { @Override public void run() { MainActivity.this.debts.refresh(); } });
        safeRefresh(new Runnable() { @Override public void run() { MainActivity.this.users.refresh(); } });
        safeRefresh(new Runnable() { @Override public void run() { MainActivity.this.settings.refresh(); } });
        if (this.counter != null) {
            safeRefresh(new Runnable() { @Override public void run() { MainActivity.this.counter.refresh(); } });
        }
        if (this.controlLegal != null) {
            safeRefresh(new Runnable() { @Override public void run() { MainActivity.this.controlLegal.refresh(); } });
        }
    }

    public void goToDebts() {
        if (!requirePermission("deudas", "ver Deudas")) return;
        show(4);
    }

    public void goToSales() {
        if (!requirePermission("ventas", "usar Ventas")) return;
        this.sales.openCart();
        show(3);
    }

    public void goToSalesList() {
        if (!requirePermission("ventas", "usar Ventas")) return;
        this.sales.openList();
        show(3);
    }

    public void sellProduct(long j) {
        if (!requirePermission("inventario", "vender productos")) return;
        this.sales.openCartWith(j);
        show(3);
    }

    public void goToInventory(boolean z) {
        if (!requirePermission("inventario", "ver Inventario")) return;
        this.inventory.setLowOnly(z);
        show(2);
    }

    public void openReports() {
        if (!requirePermission("reportes", "ver Reportes")) return;
        show(7);
    }

    public void manageCustomers() {
        if (!requirePermission("deudas", "gestionar clientes")) return;
        this.debts.manageCustomers();
    }

    public void newProduct() {
        if (!requirePermission("inventario", "crear productos")) return;
        show(2);
        this.inventory.openNewProduct();
    }

    public void restock(long j) {
        if (!requirePermission("inventario", "reponer productos")) return;
        show(2);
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
