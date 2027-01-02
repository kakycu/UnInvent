package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Registro del primer administrador y pantalla de credenciales. */
public class AuthActivity extends Activity {
    private static final int FONDO = 0xFF070E1C;
    private static final int PANEL = 0xFF0E1A2F;
    private static final int BORDE = 0xFF1E3350;
    private static final int CAMPO = 0xFF091426;
    private static final int TEXTO = 0xFFFFFFFF;
    private static final int SUAVE = 0xFFA0B8D4;
    private static final int ORO = 0xFFF5B82E;
    private static final int VERDE = 0xFF22C55E;
    private static final int SECUNDARIO = 0xFF14243D;
    private static final int AZUL = 0xFF60A5FA;
    private static final int ROJO = 0xFFF87171;
    private UserStore store;
    private UserStore.User selected;
    private boolean firstRunHandled = false;
    private final StringBuilder pinBuffer = new StringBuilder();
    private final List<TextView> pinDots = new ArrayList<>();
    private boolean pinVisible;
    private TextView pinError;
    private ScrollView userScrollRef;
    private BackupProgressModal backupModal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window window = getWindow();
        window.setStatusBarColor(FONDO);
        window.setNavigationBarColor(FONDO);
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        this.store = UserStore.get(this);
        if (this.store.userCount() == 0) {
            showRegister();
        } else {
            showLogin();
        }
    }

    @Override
    public void onBackPressed() {
        goToSplash();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event != null && event.getAction() == KeyEvent.ACTION_UP
                && event.getKeyCode() == KeyEvent.KEYCODE_ESCAPE) {
            goToSplash();
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    private void goToSplash() {
        Intent intent = new Intent(AuthActivity.this, SplashActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private int dp(float value) {
        return Ui.dp(this, value);
    }

    private LinearLayout.LayoutParams lp(int width, int height, int topDp, int bottomDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(width, height);
        p.topMargin = dp(topDp);
        p.bottomMargin = dp(bottomDp);
        return p;
    }

    private GradientDrawable round(int color, float radiusDp, int strokeColor, float strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) {
            g.setStroke(dp(strokeDp), strokeColor);
        }
        return g;
    }

    private android.graphics.drawable.StateListDrawable pressable(int normalColor, int pressedColor, float radiusDp, int strokeColor, float strokeDp) {
        android.graphics.drawable.StateListDrawable states = new android.graphics.drawable.StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed},
                round(pressedColor, radiusDp, AZUL, Math.max(strokeDp, 1f)));
        states.addState(new int[]{}, round(normalColor, radiusDp, strokeColor, strokeDp));
        return states;
    }

    private TextView text(String value, float sizeSp, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(value);
        tv.setTextSize(sizeSp);
        tv.setTextColor(color);
        if (bold) {
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        }
        return tv;
    }

    private TextView label(String value) {
        return text(value, 12.5f, ORO, true);
    }

    private EditText field(String hint, boolean pin) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setHintTextColor(0xFF5B708C);
        et.setTextColor(TEXTO);
        et.setTextSize(16f);
        et.setSingleLine(true);
        et.setBackground(round(CAMPO, 13f, BORDE, 1f));
        et.setPadding(dp(14), dp(13), dp(14), dp(13));
        if (pin) {
            et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
            et.setFilters(new InputFilter[]{new InputFilter.LengthFilter(6)});
            et.setTypeface(Typeface.MONOSPACE);
            et.setLetterSpacing(0.25f);
        }
        return et;
    }

    private View pinFieldWithEye(final EditText input) {
        FrameLayout wrapper = new FrameLayout(this);
        input.setPadding(dp(14), dp(13), dp(44), dp(13));
        wrapper.addView(input, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final TextView eye = Ui.faIcon(this, "\uf070", SUAVE, 15f);
        eye.setGravity(Gravity.CENTER);
        eye.setIncludeFontPadding(false);
        eye.setContentDescription("mostrar_ocultar_pin");
        eye.setClickable(true);
        eye.setFocusable(true);
        FrameLayout.LayoutParams eyeLp = new FrameLayout.LayoutParams(
                dp(40), ViewGroup.LayoutParams.MATCH_PARENT, Gravity.END | Gravity.CENTER_VERTICAL);
        eyeLp.rightMargin = dp(2);
        eye.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean hidden = input.getTransformationMethod()
                        instanceof android.text.method.PasswordTransformationMethod;
                if (hidden) {
                    input.setTransformationMethod(null);
                    input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_NORMAL);
                    eye.setText("\uf06e");
                } else {
                    input.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());
                    input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
                    eye.setText("\uf070");
                }
                input.setSelection(input.getText().length());
            }
        });
        wrapper.addView(eye, eyeLp);
        return wrapper;
    }

    private TextView primaryButton(String value) {
        TextView tv = text(value, 16f, 0xFFFFFFFF, true);
        tv.setGravity(Gravity.CENTER);
        tv.setBackground(pressable(VERDE, 0xFF16A34A, 14f, 0, 0));
        tv.setPadding(dp(16), dp(15), dp(16), dp(15));
        tv.setClickable(true);
        tv.setFocusable(true);
        return tv;
    }

    private TextView secondaryButton(String value) {
        TextView tv = text(value, 13.5f, 0xFFE2E8F0, true);
        tv.setGravity(Gravity.CENTER);
        tv.setBackground(pressable(SECUNDARIO, 0xFF1E3A5F, 12f, BORDE, 1f));
        tv.setPadding(dp(12), dp(14), dp(12), dp(14));
        tv.setClickable(true);
        tv.setFocusable(true);
        return tv;
    }

    private TextView backHomeButton() {
        TextView backHome = secondaryButton("Regresar al Inicio");
        Ui.iconText(backHome, "\uf060", "Regresar al Inicio");
        backHome.setTextColor(0xFFFFFFFF);
        backHome.setBackground(pressable(0xFF198754, 0xFF157347, 12f, 0, 0));
        backHome.setGravity(Gravity.CENTER);
        return backHome;
    }

    private void addLogo(LinearLayout col, int sizeDp) {
        ImageView logo = new ImageView(this);
        int id = getResources().getIdentifier("ic_launcher", "mipmap", getPackageName());
        if (id != 0) {
            logo.setImageResource(id);
        }
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp));
        p.gravity = Gravity.CENTER_HORIZONTAL;
        col.addView(logo, p);
    }

    private void addBrand(LinearLayout col, int logoDp) {
        addLogo(col, logoDp);
        TextView name = text("UnInvent®", 32f, TEXTO, true);
        name.setGravity(Gravity.CENTER);
        col.addView(name, lp(-1, -2, 8, 0));
        String ver = "Versión " + License.version(this) + "  ·  build " + AppUpdater.installedBuild(this);
        TextView version = text(ver, 12.5f, SUAVE, false);
        version.setGravity(Gravity.CENTER);
        col.addView(version, lp(-1, -2, 2, 0));
    }

    private LinearLayout panel() {
        LinearLayout card = Ui.column(this);
        card.setBackground(round(PANEL, 22f, BORDE, 1f));
        card.setPadding(dp(20), dp(20), dp(20), dp(20));
        return card;
    }

    private void addAdBanner(LinearLayout col) {
        LinearLayout banner = Ui.row(this);
        banner.setBackground(Ui.gradient(this, 0xFF0A2A5E, 0xFF0077B6, 16f));
        banner.setPadding(dp(14), dp(11), dp(14), dp(11));
        LinearLayout texts = Ui.column(this);
        TextView tag = text("PUBLICIDAD", 9f, 0xFFB8D4F0, true);
        tag.setLetterSpacing(0.16f);
        texts.addView(tag);
        texts.addView(text("UnInvent® · Control total de tu negocio", 13.5f, TEXTO, true), lp(-1, -2, 2, 0));
        texts.addView(text("Sistema de Inventarios, Ventas y Control de Deudas en la palma de tu mano", 11.5f, 0xFFD1E4F7, false), lp(-1, -2, 1, 0));
        banner.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        col.addView(banner, lp(-1, -2, 12, 0));
    }

    // ---------- Primer arranque: crear administrador ----------

    private void showRegister() {
        this.userScrollRef = null;
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(FONDO);

        LinearLayout col = Ui.column(this);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setPadding(dp(22), dp(28), dp(22), dp(110));

        addBrand(col, 92);
        BusinessUi.addAuthChip(this, col);
        TextView sub = text("El control total de tu negocio", 13.5f, SUAVE, false);
        sub.setGravity(Gravity.CENTER);
        col.addView(sub, lp(-1, -2, 6, 0));

        LinearLayout card = panel();
        card.addView(text("Iniciar sesión", 24f, TEXTO, true));
        card.addView(text("Crea tu usuario administrador para empezar.", 13f, SUAVE, false), lp(-1, -2, 4, 0));

        card.addView(label("Nombre y Apellidos"), lp(-1, -2, 18, 6));
        final EditText name = field("Tu nombre y apellidos", false);
        card.addView(name, lp(-1, -2, 0, 0));

        card.addView(label("PIN (6 dígitos)"), lp(-1, -2, 14, 6));
        final EditText pin = field("••••••", true);
        card.addView(pinFieldWithEye(pin), lp(-1, -2, 0, 0));

        card.addView(label("Repite el PIN"), lp(-1, -2, 14, 6));
        final EditText pin2 = field("••••••", true);
        card.addView(pinFieldWithEye(pin2), lp(-1, -2, 0, 0));

        TextView create = primaryButton("Crear administrador");
        Ui.iconText(create, "\uf234", "Crear administrador");
        create.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String n = name.getText().toString().trim();
                String p1 = pin.getText().toString();
                String p2 = pin2.getText().toString();
                if (n.isEmpty()) {
                    Ui.toast(AuthActivity.this, "Escribe tu nombre");
                    return;
                }
                if (!p1.matches("\\d{6}")) {
                    Ui.toast(AuthActivity.this, "El PIN debe tener 6 dígitos");
                    return;
                }
                if (!p1.equals(p2)) {
                    Ui.toast(AuthActivity.this, "Los PIN no coinciden");
                    return;
                }
                long id = store.createUser(n, p1, "administrador");
                if (id <= 0) {
                    Ui.toast(AuthActivity.this, "No se pudo crear el usuario. El nombre ya existe.");
                    return;
                }
                UserStore.User admin = store.user(id);
                if (admin == null) {
                    Ui.toast(AuthActivity.this, "No se pudo crear el usuario");
                    return;
                }
                FirstRunSampleDialog.show(AuthActivity.this, admin, new Runnable() {
                    @Override
                    public void run() {
                        enterSystem(admin);
                    }
                });
            }
        });
        card.addView(create, lp(-1, -2, 20, 0));

        TextView importBtn = secondaryButton("Importar respaldo");
        Ui.iconText(importBtn, "\uf0e2", "Importar respaldo");
        importBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openBackupModal(true);
            }
        });
        card.addView(importBtn, lp(-1, -2, 12, 0));

        col.addView(card, lp(-1, -2, 22, 0));

        TextView foot = text("Copyright © " + java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) + " UnInvent®", 11.5f, SUAVE, false);
        foot.setGravity(Gravity.CENTER);
        col.addView(foot, lp(-1, -2, 18, 0));

        scroll.addView(col);
        setLoginContentView(scroll);
    }

    // ---------- Importar respaldo en primer arranque ----------

    public void openBackupModal(final boolean restore) {
        if (backupModal != null) {
            try {
                backupModal.dismiss();
            } catch (Exception ignored) {
            }
            backupModal = null;
        }
        BackupProgressModal modal = new BackupProgressModal(AuthActivity.this, restore, new BackupProgressModal.Listener() {
            @Override
            public void onPrimary() {
                if (restore) {
                    pickJson();
                }
            }

            @Override
            public void onDismiss() {
                backupModal = null;
            }
        });
        backupModal = modal;
        modal.show();
    }

    private void pickJson() {
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES,
                    new String[]{"application/json", "text/json", "text/plain",
                            "application/gzip", "application/x-gzip", "*/*"});
            startActivityForResult(Intent.createChooser(intent, "Elegir respaldo de UnInvent"),
                    MainActivity.REQ_IMPORT_CSV);
        } catch (Exception e) {
            filePickerError("No hay un explorador de archivos disponible");
        }
    }

    private void filePickerError(String message) {
        if (backupModal != null) {
            backupModal.setError(message);
        } else {
            Ui.toast(AuthActivity.this, message);
        }
    }

    public void onCsvPicked(final Uri uri) {
        final BackupProgressModal modal = backupModal;
        if (modal == null) {
            return;
        }
        String fileName = uri.getLastPathSegment();
        if (fileName == null || fileName.trim().isEmpty()) {
            fileName = "Copia de seguridad seleccionada";
        } else {
            int slash = fileName.lastIndexOf('/');
            if (slash >= 0) {
                fileName = fileName.substring(slash + 1);
            }
            int colon = fileName.lastIndexOf(':');
            if (colon >= 0) {
                fileName = fileName.substring(colon + 1);
            }
        }
        BackupFlow.restoreSingle(AuthActivity.this, uri, modal, fileName, new BackupFlow.AfterRestore() {
            @Override
            public void run() {
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            modal.dismiss();
                        } catch (Exception ignored) {
                        }
                        goToSplash();
                    }
                }, 1500);
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null && data.getData() != null) {
            if (requestCode == MainActivity.REQ_IMPORT_CSV) {
                onCsvPicked(data.getData());
            }
        }
    }

    // ---------- Arranque normal: credenciales ----------

    private void showLogin() {
        List<UserStore.User> list = store.users();
        if (selected != null && !selected.active) {
            selected = null;
        }
        if (selected == null && list.size() == 1 && list.get(0).active) {
            selected = list.get(0);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(FONDO);

        this.userScrollRef = null;
        LinearLayout col = Ui.column(this);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setPadding(dp(20), dp(4), dp(20), dp(24));

        addBrand(col, 60);
        BusinessUi.addAuthChip(this, col);
        if (selected == null) {
            addAdBanner(col);
        }

        LinearLayout card = panel();
        card.setPadding(dp(20), dp(16), dp(20), dp(16));
        TextView title = text("Iniciar sesión", 23f, TEXTO, true);
        Ui.iconText(title, "\uf023", "Iniciar sesión");
        card.addView(title);
        card.addView(text("Elige tu usuario y escribe tu PIN.", 13f, SUAVE, false), lp(-1, -2, 4, 0));

        if (selected == null) {
            buildUserPicker(card, list);
        } else {
            buildPinEntry(card);
        }

        col.addView(card, lp(-1, -2, 10, 0));

        if (selected == null) {
            TextView backHome = backHomeButton();
            backHome.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    goToSplash();
                }
            });
            col.addView(backHome, lp(-1, -2, 8, 0));
        }

        if (selected != null) {
            TextView sec = text("🔐  Sistema y datos protegidos con PBKDF2 + HMAC-SHA1.", 11f, 0xFFFFD700, true);
            sec.setGravity(Gravity.CENTER);
            col.addView(sec, lp(-1, -2, 6, 0));
        }
        TextView foot = text("Copyright © UnicornioSoftware® " + java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) + "\nTodos los derechos Reservados.", 11f, 0xFF7F97B5, false);
        foot.setGravity(Gravity.CENTER);
        col.addView(foot, lp(-1, -2, 10, 0));

        scroll.addView(col);
        setLoginContentView(scroll);
    }

    private void setLoginContentView(final ScrollView scroll) {
        setContentView(scroll);
    }

    private void buildUserPicker(LinearLayout card, List<UserStore.User> list) {
        pinError = null;
        pinDots.clear();
        if (list.isEmpty()) {
            card.addView(text("No hay usuarios creados.", 13f, SUAVE, false), lp(-1, -2, 14, 0));
            return;
        }
        LinearLayout userBox = Ui.column(this);
        for (int i = 0; i < list.size(); i++) {
            final UserStore.User u = list.get(i);
            final boolean enabled = u.active;
            LinearLayout item = Ui.row(this);
            GradientDrawable itemNormal = userButtonBg(false);
            GradientDrawable itemPressed = userButtonBg(true);
            android.graphics.drawable.StateListDrawable itemBg = new android.graphics.drawable.StateListDrawable();
            itemBg.addState(new int[]{android.R.attr.state_pressed}, itemPressed);
            itemBg.addState(new int[]{android.R.attr.state_focused}, itemPressed);
            itemBg.addState(new int[]{android.R.attr.state_selected}, itemPressed);
            itemBg.addState(new int[]{}, itemNormal);
            item.setBackground(itemBg);
            item.setPadding(dp(14), dp(11), dp(14), dp(11));
            item.setClickable(enabled);
            item.setFocusable(enabled);
            item.setEnabled(enabled);
            if (android.os.Build.VERSION.SDK_INT >= 26) {
                item.setDefaultFocusHighlightEnabled(false);
            }
            item.addView(Ui.faIcon(this, "\uf2bd", enabled ? ORO : 0xFF5B708C, 20f));
            LinearLayout texts = Ui.column(this);
            texts.setPadding(dp(10), 0, 0, 0);
            texts.addView(text(u.name, 15f, enabled ? TEXTO : SUAVE, true));
            if (!enabled) {
                texts.addView(text("Usuario Deshabilitado", 10.5f, ROJO, true), lp(-1, -2, 1, 0));
            }
            texts.addView(text(u.role(), 12f, SUAVE, false), lp(-1, -2, 1, 0));
            item.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (enabled) {
                item.addView(Ui.faIcon(this, "\uf054", SUAVE, 14f));
                item.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        selected = u;
                        pinBuffer.setLength(0);
                        showLogin();
                    }
                });
            } else {
                item.setAlpha(0.6f);
            }
            userBox.addView(item, lp(-1, -2, i == 0 ? 0 : 8, 0));
        }
        ScrollView userScroll = Ui.maxHeightScroll(this, dp(300));
        this.userScrollRef = userScroll;
        userScroll.setFillViewport(false);
        userScroll.setNestedScrollingEnabled(true);
        userScroll.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, android.view.MotionEvent event) {
                int action = event.getActionMasked();
                if (action == android.view.MotionEvent.ACTION_DOWN || action == android.view.MotionEvent.ACTION_MOVE) {
                    if (v.getParent() != null) {
                        v.getParent().requestDisallowInterceptTouchEvent(true);
                    }
                } else if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL) {
                    if (v.getParent() != null) {
                        v.getParent().requestDisallowInterceptTouchEvent(false);
                    }
                }
                return false;
            }
        });
        userScroll.addView(userBox);
        card.addView(userScroll, lp(-1, -2, 14, 0));
    }

    private void buildPinEntry(LinearLayout card) {
        this.userScrollRef = null;
        final UserStore.User u = selected;
        if (u == null) return;
        pinBuffer.setLength(0);
        pinDots.clear();
        pinVisible = false;

        LinearLayout userCard = Ui.column(this);
        userCard.setBackground(round(0xFF14243D, 14f, 0xFF2A4466, 1f));
        userCard.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout row = Ui.row(this);
        row.addView(Ui.faIcon(this, "\uf2bd", ORO, 22f));
        LinearLayout texts = Ui.column(this);
        texts.setPadding(dp(10), 0, 0, 0);
        texts.addView(text(u.name.toUpperCase(Locale.US), 15.5f, TEXTO, true));
        texts.addView(text(u.role(), 12f, SUAVE, false), lp(-1, -2, 2, 0));
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        userCard.addView(row);
        card.addView(userCard, lp(-1, -2, 14, 0));

        TextView prompt = text(u.name.toUpperCase(Locale.US) + " · escribe tu PIN", 14f, TEXTO, true);
        card.addView(prompt, lp(-1, -2, 10, 0));

        LinearLayout pinRow = Ui.row(this);
        pinRow.setGravity(Gravity.CENTER);

        LinearLayout dots = Ui.row(this);
        dots.setGravity(Gravity.CENTER);
        for (int i = 0; i < 6; i++) {
            TextView dot = text("", 15f, TEXTO, true);
            dot.setGravity(Gravity.CENTER);
            dot.setIncludeFontPadding(false);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(26), dp(26));
            dlp.leftMargin = dp(5);
            dlp.rightMargin = dp(5);
            dots.addView(dot, dlp);
            pinDots.add(dot);
        }
        pinRow.addView(dots, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final TextView eye = Ui.faIcon(this, "\uf070", SUAVE, 15f);
        eye.setGravity(Gravity.CENTER);
        eye.setIncludeFontPadding(false);
        eye.setContentDescription("mostrar_ocultar_pin");
        eye.setPadding(dp(8), dp(8), dp(8), dp(8));
        eye.setClickable(true);
        eye.setFocusable(true);
        LinearLayout.LayoutParams eyeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        eyeLp.leftMargin = dp(10);
        eye.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pinVisible = !pinVisible;
                eye.setText(pinVisible ? "\uf06e" : "\uf070");
                updatePinDots();
            }
        });
        pinRow.addView(eye, eyeLp);
        card.addView(pinRow, lp(-1, -2, 10, 0));

        pinError = text("PIN incorrecto. Intenta de nuevo.", 12f, ROJO, true);
        pinError.setGravity(Gravity.CENTER);
        pinError.setVisibility(View.GONE);
        card.addView(pinError, lp(-1, -2, 8, 0));

        LinearLayout keypad = Ui.column(this);
        keypad.setPadding(0, dp(8), 0, 0);
        String[][] keys = {
                {"1", "2", "3"},
                {"4", "5", "6"},
                {"7", "8", "9"},
                {"back", "0", "bio"}
        };
        for (int r = 0; r < keys.length; r++) {
            LinearLayout keyRow = Ui.row(this);
            for (int c = 0; c < 3; c++) {
                String key = keys[r][c];
                LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(0, dp(50), 1f);
                klp.leftMargin = dp(4);
                klp.rightMargin = dp(4);
                klp.topMargin = dp(8);
                klp.bottomMargin = dp(3);
                if (key.equals("bio")) {
                    TextView bioKey = text("", 12f, 0xFFE2E8F0, true);
                    Ui.iconText(bioKey, "\uf577", "Huella");
                    bioKey.setContentDescription("Usar huella o rostro");
                    bioKey.setGravity(Gravity.CENTER);
                    bioKey.setBackground(pressable(SECUNDARIO, 0xFF1E3A5F, 12f, BORDE, 1f));
                    bioKey.setClickable(true);
                    bioKey.setFocusable(true);
                    bioKey.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            useBiometric();
                        }
                    });
                    keyRow.addView(bioKey, klp);
                } else if (key.equals("back")) {
                    TextView back = Ui.faIcon(this, "\uf55a", 0xFFE2E8F0, 18f);
                    back.setBackground(pressable(SECUNDARIO, 0xFF1E3A5F, 12f, BORDE, 1f));
                    back.setClickable(true);
                    back.setFocusable(true);
                    back.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            onBackspace();
                        }
                    });
                    keyRow.addView(back, klp);
                } else {
                    final char digit = key.charAt(0);
                    TextView keyBtn = text(key, 20f, TEXTO, true);
                    keyBtn.setGravity(Gravity.CENTER);
                    keyBtn.setBackground(pressable(SECUNDARIO, 0xFF1E3A5F, 12f, BORDE, 1f));
                    keyBtn.setClickable(true);
                    keyBtn.setFocusable(true);
                    keyBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            onDigit(digit);
                        }
                    });
                    keyRow.addView(keyBtn, klp);
                }
            }
            keypad.addView(keyRow);
        }
        card.addView(keypad, lp(-1, -2, 6, 0));

        LinearLayout actions = Ui.row(this);
        actions.setGravity(Gravity.CENTER_VERTICAL);

        TextView change = secondaryButton("Cambiar usuario");
        Ui.iconText(change, "\uf362", "Cambiar usuario");
        change.setTextSize(13.5f);
        change.setPadding(dp(8), dp(14), dp(8), dp(14));
        change.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selected = null;
                pinBuffer.setLength(0);
                showLogin();
            }
        });
        LinearLayout.LayoutParams changeLp = new LinearLayout.LayoutParams(0, -2, 1f);
        changeLp.rightMargin = dp(5);
        actions.addView(change, changeLp);

        TextView backHome = backHomeButton();
        backHome.setTextSize(13.5f);
        backHome.setPadding(dp(8), dp(14), dp(8), dp(14));
        backHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToSplash();
            }
        });
        LinearLayout.LayoutParams homeLp = new LinearLayout.LayoutParams(0, -2, 1f);
        homeLp.leftMargin = dp(5);
        actions.addView(backHome, homeLp);

        card.addView(actions, lp(-1, -2, 8, 0));

        updatePinDots();
    }

    private void updatePinDots() {
        for (int i = 0; i < pinDots.size(); i++) {
            TextView dot = pinDots.get(i);
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            boolean filled = i < pinBuffer.length();
            g.setColor(filled ? 0xFF198754 : 0x00000000);
            g.setStroke(dp(2), filled ? 0xFF198754 : 0xFF5B708C);
            dot.setBackground(g);
            dot.setText(pinVisible && filled ? String.valueOf(pinBuffer.charAt(i)) : "");
        }
    }

    private void onDigit(char digit) {
        if (selected == null || !selected.active || pinBuffer.length() >= 6) return;
        pinBuffer.append(digit);
        if (pinError != null) pinError.setVisibility(View.GONE);
        updatePinDots();
        if (pinBuffer.length() == 6) {
            String pin = pinBuffer.toString();
            UserStore.User ok = store.login(selected.id, pin);
            if (ok != null) {
                enterSystem(ok);
                return;
            }
            pinBuffer.setLength(0);
            updatePinDots();
            if (pinError != null) {
                pinError.setText("PIN incorrecto. Intenta de nuevo.");
                pinError.setVisibility(View.VISIBLE);
            }
            PinErrorDialog.show(this);
        }
    }

    private void onBackspace() {
        if (pinBuffer.length() > 0) {
            pinBuffer.deleteCharAt(pinBuffer.length() - 1);
        }
        if (pinError != null) pinError.setVisibility(View.GONE);
        updatePinDots();
    }

    private GradientDrawable userButtonBg(boolean isSelected) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(isSelected ? 0xFF123B5E : 0xFF0C1B31);
        g.setCornerRadius(dp(13));
        g.setStroke(dp(isSelected ? 2 : 1), isSelected ? 0xFF60A5FA : BORDE);
        return g;
    }

    private void useBiometric() {
        if (this.selected == null) {
            Ui.toast(this, "Selecciona un usuario primero");
            return;
        }
        if (!this.selected.active) {
            Ui.toast(this, "Usuario Deshabilitado");
            return;
        }
        if (!this.selected.biometricEnabled) {
            Ui.toast(this, "La huella o rostro está desactivada para este usuario");
            return;
        }
        if (!BiometricHelper.available(this)) {
            Ui.toast(this, "La huella o rostro no está disponible en este dispositivo. Entra con tu PIN.");
            return;
        }
        final UserStore.User target = this.selected;
        BiometricHelper.authenticate(this, "Usar huella o rostro", "Para entrar como " + target.name, new BiometricHelper.Callback() {
            @Override
            public void onSuccess() {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (!isFinishing() && target.active) {
                            enterSystem(target);
                        }
                    }
                });
            }

            @Override
            public void onFailed() {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Ui.toast(AuthActivity.this, "No se reconoció. Intenta de nuevo.");
                    }
                });
            }

            @Override
            public void onError(final String message) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (message != null && !message.trim().isEmpty()) {
                            Ui.toast(AuthActivity.this, message);
                        }
                    }
                });
            }
        });
    }

    private void enterSystem(UserStore.User user) {
        UserStore.setCurrentUser(this, user.id);
        store.touchLogin(user.id);
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("auth_ok", true);
        intent.putExtra("checkUpdates", true);
        startActivity(intent);
        finish();
    }

}
