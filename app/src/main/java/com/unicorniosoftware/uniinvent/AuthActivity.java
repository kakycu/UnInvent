package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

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

    private UserStore store;
    private UserStore.User selected;
    private EditText pinInput;
    private TextView selectedName;
    private TextView selectedRole;
    private final List<UserStore.User> userList = new ArrayList<>();
    private final List<TextView> userButtons = new ArrayList<>();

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
        TextView tv = text(value, 12.5f, ORO, true);
        return tv;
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
            et.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
            et.setTypeface(Typeface.MONOSPACE);
            et.setLetterSpacing(0.25f);
        }
        return et;
    }

    private TextView primaryButton(String value) {
        TextView tv = text(value, 16f, 0xFFFFFFFF, true);
        tv.setGravity(Gravity.CENTER);
        tv.setBackground(round(VERDE, 14f, 0, 0));
        tv.setPadding(dp(16), dp(15), dp(16), dp(15));
        tv.setClickable(true);
        tv.setFocusable(true);
        return tv;
    }

    private TextView secondaryButton(String value) {
        TextView tv = text(value, 13.5f, 0xFFE2E8F0, true);
        tv.setGravity(Gravity.CENTER);
        tv.setBackground(round(SECUNDARIO, 12f, BORDE, 1f));
        tv.setPadding(dp(12), dp(13), dp(12), dp(13));
        tv.setClickable(true);
        tv.setFocusable(true);
        return tv;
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

    // ---------- Primer arranque: crear administrador ----------

    private void showRegister() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(FONDO);

        LinearLayout col = Ui.column(this);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setPadding(dp(22), dp(28), dp(22), dp(28));

        addBrand(col, 92);
        TextView sub = text("El control total de tu negocio", 13.5f, SUAVE, false);
        sub.setGravity(Gravity.CENTER);
        col.addView(sub, lp(-1, -2, 6, 0));

        LinearLayout card = panel();
        card.addView(text("Iniciar sesión", 24f, TEXTO, true));
        card.addView(text("Crea tu usuario administrador para empezar.", 13f, SUAVE, false), lp(-1, -2, 4, 0));

        card.addView(label("Nombre"), lp(-1, -2, 18, 6));
        final EditText name = field("Tu nombre", false);
        card.addView(name, lp(-1, -2, 0, 0));

        card.addView(label("PIN (4 dígitos)"), lp(-1, -2, 14, 6));
        final EditText pin = field("••••", true);
        card.addView(pin, lp(-1, -2, 0, 0));

        card.addView(label("Repite el PIN"), lp(-1, -2, 14, 6));
        final EditText pin2 = field("••••", true);
        card.addView(pin2, lp(-1, -2, 0, 0));

        TextView create = primaryButton("Crear administrador");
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
                if (!p1.matches("\\d{4}")) {
                    Ui.toast(AuthActivity.this, "El PIN debe tener 4 dígitos");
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
                enterSystem(admin);
                Ui.toast(AuthActivity.this, "Administrador creado");
            }
        });
        card.addView(create, lp(-1, -2, 20, 0));

        col.addView(card, lp(-1, -2, 22, 0));

        TextView foot = text("Copyright © " + java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) + " UnInvent®", 11.5f, SUAVE, false);
        foot.setGravity(Gravity.CENTER);
        col.addView(foot, lp(-1, -2, 18, 0));

        scroll.addView(col);
        setContentView(scroll);
    }

    // ---------- Arranque normal: credenciales ----------

    private void addAdBanner(LinearLayout col) {
        LinearLayout banner = Ui.row(this);
        banner.setBackground(Ui.gradient(this, 0xFF0A2A5E, 0xFF0077B6, 16f));
        banner.setPadding(dp(14), dp(11), dp(14), dp(11));
        LinearLayout texts = Ui.column(this);
        TextView tag = text("PUBLICIDAD", 9f, 0xFFB8D4F0, true);
        tag.setLetterSpacing(0.16f);
        texts.addView(tag);
        texts.addView(text("UnInvent® · Control total de tu negocio", 13.5f, TEXTO, true), lp(-1, -2, 2, 0));
        texts.addView(text("Sistema de Inventarios y Ventas en la palma de tu Mano", 11.5f, 0xFFD1E4F7, false), lp(-1, -2, 1, 0));
        banner.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        col.addView(banner, lp(-1, -2, 12, 0));
    }

    private void showLogin() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(FONDO);

        final LinearLayout col = Ui.column(this);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setPadding(dp(20), dp(24), dp(20), dp(26));

        addBrand(col, 78);
        addAdBanner(col);

        LinearLayout card = panel();
        card.addView(text("Selecciona tu usuario", 20f, TEXTO, true));
        card.addView(text("Toca un usuario para iniciar sesión.", 12.5f, SUAVE, false), lp(-1, -2, 3, 0));

        LinearLayout userBox = Ui.column(this);
        userList.clear();
        userButtons.clear();
        userList.addAll(store.users());
        for (int i = 0; i < userList.size(); i++) {
            final UserStore.User u = userList.get(i);
            final int index = i;
            TextView btn = text(u.name + "\n" + u.role(), 14f, 0xFFE2E8F0, true);
            btn.setLineSpacing(dp(2), 1f);
            btn.setGravity(Gravity.CENTER_VERTICAL);
            btn.setBackground(userButtonBg(false));
            btn.setPadding(dp(14), dp(11), dp(14), dp(11));
            btn.setClickable(true);
            btn.setFocusable(true);
            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectUser(index);
                }
            });
            userButtons.add(btn);
            userBox.addView(btn, lp(-1, -2, i == 0 ? 0 : 8, 0));
        }
        ScrollView userScroll = Ui.maxHeightScroll(this, dp(210));
        userScroll.addView(userBox);
        card.addView(userScroll, lp(-1, -2, 12, 0));

        LinearLayout info = Ui.column(this);
        info.setBackground(round(0xFF0A1628, 13f, BORDE, 1f));
        info.setPadding(dp(13), dp(11), dp(13), dp(11));
        info.addView(text("USUARIO SELECCIONADO", 9.5f, SUAVE, true));
        this.selectedName = text("Ningún usuario seleccionado", 16f, TEXTO, true);
        info.addView(this.selectedName, lp(-1, -2, 3, 0));
        this.selectedRole = text("Elige un usuario de la lista", 12f, ORO, true);
        info.addView(this.selectedRole, lp(-1, -2, 2, 0));
        card.addView(info, lp(-1, -2, 12, 0));

        this.pinInput = field("PIN (4 dígitos)", true);
        card.addView(this.pinInput, lp(-1, -2, 12, 0));

        TextView enter = primaryButton("Entrar");
        enter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selected == null) {
                    Ui.toast(AuthActivity.this, "Selecciona un usuario");
                    return;
                }
                String p = pinInput.getText().toString();
                if (!p.matches("\\d{4}")) {
                    Ui.toast(AuthActivity.this, "Escribe el PIN de 4 dígitos");
                    return;
                }
                UserStore.User ok = store.login(selected.id, p);
                if (ok == null) {
                    Ui.toast(AuthActivity.this, "PIN incorrecto");
                    pinInput.setText("");
                    return;
                }
                enterSystem(ok);
            }
        });
        card.addView(enter, lp(-1, -2, 14, 0));

        LinearLayout actions = Ui.row(this);
        TextView fingerprint = secondaryButton("Usar Huella");
        TextView change = secondaryButton("Cambiar Usuario");
        fingerprint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                useFingerprint();
            }
        });
        change.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearSelection();
            }
        });
        LinearLayout.LayoutParams lf = new LinearLayout.LayoutParams(0, -2, 1f);
        lf.rightMargin = dp(5);
        LinearLayout.LayoutParams lc = new LinearLayout.LayoutParams(0, -2, 1f);
        lc.leftMargin = dp(5);
        actions.addView(fingerprint, lf);
        actions.addView(change, lc);
        card.addView(actions, lp(-1, -2, 10, 0));

        col.addView(card, lp(-1, -2, 16, 0));

        TextView foot = text("por UnicornioSoftware · Hecho para trabajar sin internet", 11f, 0xFF7F97B5, false);
        foot.setGravity(Gravity.CENTER);
        col.addView(foot, lp(-1, -2, 16, 0));

        scroll.addView(col);
        setContentView(scroll);
    }

    private GradientDrawable userButtonBg(boolean isSelected) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(isSelected ? 0xFF123B5E : 0xFF0C1B31);
        g.setCornerRadius(dp(13));
        g.setStroke(dp(isSelected ? 2 : 1), isSelected ? 0xFF60A5FA : BORDE);
        return g;
    }

    private void selectUser(int index) {
        if (index < 0 || index >= userList.size()) return;
        this.selected = userList.get(index);
        for (int i = 0; i < userButtons.size(); i++) {
            userButtons.get(i).setBackground(userButtonBg(i == index));
        }
        if (this.selectedName != null) {
            this.selectedName.setText(this.selected.name);
        }
        if (this.selectedRole != null) {
            this.selectedRole.setText("Rol: " + this.selected.role());
        }
        if (this.pinInput != null) {
            this.pinInput.setText("");
        }
    }

    private void clearSelection() {
        this.selected = null;
        for (int i = 0; i < userButtons.size(); i++) {
            userButtons.get(i).setBackground(userButtonBg(false));
        }
        if (this.selectedName != null) {
            this.selectedName.setText("Ningún usuario seleccionado");
        }
        if (this.selectedRole != null) {
            this.selectedRole.setText("Elige un usuario de la lista");
        }
        if (this.pinInput != null) {
            this.pinInput.setText("");
        }
        Ui.toast(this, "Selecciona otro usuario");
    }

    private void useFingerprint() {
        if (this.selected == null) {
            Ui.toast(this, "Selecciona un usuario primero");
            return;
        }
        if (!this.selected.biometricEnabled) {
            Ui.toast(this, "La huella está desactivada para este usuario");
            return;
        }
        if (Build.VERSION.SDK_INT < 23 || !FingerprintHelper.available(this)) {
            Ui.toast(this, "La huella no está disponible en este dispositivo");
            return;
        }
        final UserStore.User target = this.selected;
        final Modal[] holder = new Modal[1];
        holder[0] = Ui.builder(this).setTitle("Usar huella")
                .setMessage("Coloca tu dedo en el sensor para entrar como " + target.name + ".")
                .setNegativeButton("Cancelar", null).create();
        holder[0].show();
        FingerprintHelper.authenticate(this, new FingerprintHelper.Callback() {
            @Override
            public void onSuccess() {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (holder[0] != null) holder[0].dismiss();
                        } catch (Exception ignored) {
                        }
                        enterSystem(target);
                    }
                });
            }

            @Override
            public void onFailed() {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Ui.toast(AuthActivity.this, "Huella no reconocida. Intenta de nuevo.");
                    }
                });
            }

            @Override
            public void onError() {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (holder[0] != null) holder[0].dismiss();
                        } catch (Exception ignored) {
                        }
                        Ui.toast(AuthActivity.this, "No se pudo usar la huella. Entra con tu PIN.");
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

    @android.annotation.TargetApi(23)
    private static class FingerprintHelper {
        interface Callback {
            void onSuccess();
            void onFailed();
            void onError();
        }

        static boolean available(Activity activity) {
            try {
                android.hardware.fingerprint.FingerprintManager fm = (android.hardware.fingerprint.FingerprintManager) activity.getSystemService(Context.FINGERPRINT_SERVICE);
                return fm != null && fm.isHardwareDetected() && fm.hasEnrolledFingerprints();
            } catch (Throwable t) {
                return false;
            }
        }

        static void authenticate(Activity activity, final Callback callback) {
            try {
                android.hardware.fingerprint.FingerprintManager fm = (android.hardware.fingerprint.FingerprintManager) activity.getSystemService(Context.FINGERPRINT_SERVICE);
                if (fm == null) {
                    callback.onError();
                    return;
                }
                fm.authenticate(null, 0, null, new android.hardware.fingerprint.FingerprintManager.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(android.hardware.fingerprint.FingerprintManager.AuthenticationResult result) {
                        callback.onSuccess();
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        callback.onFailed();
                    }

                    @Override
                    public void onAuthenticationError(int errorCode, CharSequence errString) {
                        if (errorCode != android.hardware.fingerprint.FingerprintManager.FINGERPRINT_ERROR_CANCELED) {
                            callback.onError();
                        }
                    }
                }, null);
            } catch (Throwable t) {
                callback.onError();
            }
        }
    }
}
