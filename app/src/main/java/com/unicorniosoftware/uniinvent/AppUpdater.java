package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AppUpdater {
    private static final String PREFS = "uniinvent_prefs";
    private static final String KEY_BUILD = "installed_build";

    // Colores del diseño HTML (dark)
    private static final int BG_DARK = 0xFF0B1118;
    private static final int CARD_TOP = 0xFF1B232E;
    private static final int CARD_BOTTOM = 0xFF121821;
    private static final int TEXT_PRIMARY = 0xFFF0F6FC;
    private static final int TEXT_SECONDARY = 0xFFA7B4C2;
    private static final int TEXT_DIM = 0xFF8B9AAD;
    private static final int ACCENT = 0xFF4C8DFF;
    private static final int ACCENT_LIGHT = 0xFF6AA1FF;
    private static final int CORE_LIGHT = 0xFF8BB4FF;
    private static final int CORE_DARK = 0xFF3F7FFF;
    private static final int RING_COLOR = 0x264C8DFF; // rgba(76,141,255,0.15)
    private static final int BORDER_COLOR = 0x0FFFFFFF; // rgba(255,255,255,0.06)
    private static final int VERSION_CARD_BG = 0xFF0F151D;
    private static final int VERSION_CARD_BORDER = 0xFF222E3D;
    private static final int BTN_PRIMARY_START = 0xFF2A6DF4;
    private static final int BTN_PRIMARY_END = 0xFF4C8DFF;
    private static final int BTN_SECONDARY_BG = 0xFF1E2938;
    private static final int BTN_SECONDARY_BORDER = 0xFF2D3D52;
    private static final int BTN_CANCEL_BG = 0xFF2A1C1F;
    private static final int BTN_CANCEL_BORDER = 0xFF4A2A30;
    private static final int BTN_CANCEL_TEXT = 0xFFFF9AA8;
    private static final int GREEN = 0xFF35D07F;
    private static final int NOTIFY_DOT = 0xFF35D07F;
    // Colores del modal "Todo Actualizado" (estilo Windows 11, segun HTML)
    private static final int WIN_BG = 0xFF202020;
    private static final int WIN_TITLE = 0xFF161616;
    private static final int WIN_FOOTER = 0xFF1B1B1B;
    private static final int WIN_BORDER = 0x17FFFFFF; // rgba(255,255,255,.09)
    private static final int WIN_TEXT = 0xFFFFFFFF;
    private static final int WIN_TEXT_DIM = 0xFFD2D2D2;
    private static final int WIN_TEXT_MUTE = 0xFF8A8A8A;
    private static final int WIN_ACCENT = 0xFF4CC2FF;
    private static final int WIN_WARN = 0xFFFFD400;
    private static final int WIN_CLOSE = 0xFFC42B1C;
    private static final int WIN_BTN_BG = 0xFF2D2D2D;
    private static final int WIN_BTN_HOV = 0xFF3A3A3A;

    private AppUpdater() {
    }

    // ==================== MODAL 1: BUSCAR ACTUALIZACIONES ====================

    /** True si la actividad aún puede mostrar diálogos. */
    private static boolean alive(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return false;
        }
        return android.os.Build.VERSION.SDK_INT < 17 || !activity.isDestroyed();
    }

    public static void check(final Activity activity) {
        if (!alive(activity)) {
            return;
        }
        if (!isConnected(activity)) {
            showNoConnectionConfirm(activity);
            return;
        }
        // Crear el modal nativo con diseño HTML exacto
        final LinearLayout modal = new LinearLayout(activity);
        modal.setOrientation(LinearLayout.VERTICAL);
        android.graphics.drawable.GradientDrawable modalBg = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF262634, 0xFF161620});
        modalBg.setCornerRadius(Ui.dp(activity, 24));
        modalBg.setStroke(Ui.dp(activity, 1), 0x14FFFFFF);
        modal.setBackground(modalBg);

        // Titlebar azul oscuro
        LinearLayout titlebar = new LinearLayout(activity);
        titlebar.setOrientation(LinearLayout.HORIZONTAL);
        titlebar.setGravity(Gravity.CENTER_VERTICAL);
        titlebar.setPadding(Ui.dp(activity, 18), Ui.dp(activity, 14), Ui.dp(activity, 14), Ui.dp(activity, 14));
        android.graphics.drawable.GradientDrawable titlebarBg = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{0xFF0F2742, 0xFF0A1A2E});
        titlebar.setBackground(titlebarBg);

        TextView titleIcon = new TextView(activity);
        titleIcon.setText("\uf021");
        titleIcon.setTypeface(Ui.fa(activity));
        titleIcon.setTextColor(0xFF7FB3FF);
        titleIcon.setTextSize(13);
        titlebar.addView(titleIcon, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(activity);
        title.setText("Buscando Actualizaciones...");
        title.setTextColor(Color.WHITE);
        title.setTextSize(13);
        title.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.leftMargin = Ui.dp(activity, 8);
        titlebar.addView(title, titleLp);

        final TextView closeX = new TextView(activity);
        closeX.setText("\uf00d");
        closeX.setTypeface(Ui.fa(activity));
        closeX.setTextColor(0xFFE5E5E5);
        closeX.setTextSize(12);
        closeX.setGravity(Gravity.CENTER);
        android.graphics.drawable.GradientDrawable closeBg = new android.graphics.drawable.GradientDrawable();
        closeBg.setColor(0x1FFFFFFF);
        closeBg.setCornerRadius(Ui.dp(activity, 8));
        closeX.setBackground(closeBg);
        closeX.setPadding(Ui.dp(activity, 6), Ui.dp(activity, 6), Ui.dp(activity, 6), Ui.dp(activity, 6));
        closeX.setClickable(true);
        closeX.setFocusable(true);
        titlebar.addView(closeX, new LinearLayout.LayoutParams(Ui.dp(activity, 28), Ui.dp(activity, 28)));

        modal.addView(titlebar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Body
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding(Ui.dp(activity, 24), Ui.dp(activity, 24), Ui.dp(activity, 24), 0);

        TextView msg = new TextView(activity);
        msg.setText("Verificando si existen Actualizaciones...");
        msg.setTextColor(0xFFA1A1B5);
        msg.setTextSize(12.5f);
        msg.setGravity(Gravity.CENTER);
        msg.setLineSpacing(0, 1.5f);
        LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        msgLp.bottomMargin = Ui.dp(activity, 20);
        body.addView(msg, msgLp);

        View loader = createBeatLoader(activity);
        LinearLayout.LayoutParams loaderLp = new LinearLayout.LayoutParams(
                Ui.dp(activity, 100), Ui.dp(activity, 100));
        loaderLp.bottomMargin = Ui.dp(activity, 24);
        body.addView(loader, loaderLp);

        modal.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Footer
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setPadding(Ui.dp(activity, 24), Ui.dp(activity, 16), Ui.dp(activity, 24), Ui.dp(activity, 24));
        View divider = new View(activity);
        divider.setBackgroundColor(0x14FFFFFF);
        footer.addView(divider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(activity, 1)));
        LinearLayout footerInner = new LinearLayout(activity);
        footerInner.setOrientation(LinearLayout.VERTICAL);
        footerInner.setPadding(0, Ui.dp(activity, 16), 0, 0);
        TextView btnClose = new TextView(activity);
        btnClose.setText("Cerrar");
        btnClose.setTextColor(Color.WHITE);
        btnClose.setTextSize(12.5f);
        btnClose.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        btnClose.setGravity(Gravity.CENTER);
        btnClose.setPadding(Ui.dp(activity, 12), Ui.dp(activity, 11), Ui.dp(activity, 12), Ui.dp(activity, 11));
        android.graphics.drawable.GradientDrawable btnBg = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{0xFF3B82F6, 0xFF2563EB});
        btnBg.setCornerRadius(Ui.dp(activity, 12));
        btnClose.setBackground(btnBg);
        Ui.iconText(btnClose, "\uf00c", "Cerrar");
        footerInner.addView(btnClose, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        footer.addView(footerInner, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        modal.addView(footer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(modal)
                .setCancelable(false)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setDimAmount(0.7f);
        }
        dialog.show();
        if (dialog.getWindow() != null) {
            int ancho = Math.min(Ui.dp(activity, 380),
                    activity.getResources().getDisplayMetrics().widthPixels - Ui.dp(activity, 32));
            dialog.getWindow().setLayout(ancho, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        View.OnClickListener dismiss = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try { dialog.dismiss(); } catch (Exception ignored) {}
            }
        };
        closeX.setOnClickListener(dismiss);
        btnClose.setOnClickListener(dismiss);

        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try { dialog.dismiss(); } catch (Exception ignored) {}
            }
        });

        new Thread(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection connection = null;
                try {
                    URL url = new URL("https://api.github.com/repos/kakycu/UnInvent/releases/latest");
                    connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestProperty("User-Agent", "UnInvent");
                    connection.setRequestProperty("Accept", "application/vnd.github+json");
                    connection.setConnectTimeout(15000);
                    connection.setReadTimeout(15000);
                    if (connection.getResponseCode() != 200) {
                        throw new Exception("HTTP " + connection.getResponseCode());
                    }
                    BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                    reader.close();
                    JSONObject json = new JSONObject(sb.toString());
                    final String tag = json.getString("tag_name");
                    final int remoteBuild = parseBuild(tag);
                    final String remoteReleaseName = json.optString("name", tag);
                    final String remoteVersionName = parseVersionName(remoteReleaseName, tag);
                    String apkUrl = null;
                    long apkSize = 0;
                    String fallbackApkUrl = null;
                    long fallbackApkSize = 0;
                    JSONArray assets = json.optJSONArray("assets");
                    if (assets != null) {
                        boolean wantDebug = BuildConfig.DEBUG;
                        for (int i = 0; i < assets.length(); i++) {
                            JSONObject asset = assets.getJSONObject(i);
                            String name = asset.optString("name", "");
                            String lower = name.toLowerCase(java.util.Locale.US);
                            if (lower.endsWith(".apk")) {
                                if (fallbackApkUrl == null) {
                                    fallbackApkUrl = asset.optString("browser_download_url", null);
                                    fallbackApkSize = asset.optLong("size", 0);
                                }
                                boolean isDebug = lower.contains("debug");
                                // La copia debug solo actualiza instalaciones debug y la release
                                // solo actualiza instalaciones release (firmas distintas).
                                if (wantDebug == isDebug) {
                                    apkUrl = asset.optString("browser_download_url", null);
                                    apkSize = asset.optLong("size", 0);
                                    break;
                                }
                            }
                        }
                        if (apkUrl == null) {
                            apkUrl = fallbackApkUrl;
                            apkSize = fallbackApkSize;
                        }
                    }
                    final String finalApkUrl = apkUrl;
                    final long finalApkSize = apkSize;
                    final String finalNotes = json.optString("body", "");
                    // Enlace con respaldo: si la seccion de esa version aun no existe en
                    // CHANGELOG.md, se abre la pagina de la release (siempre existe).
                    final String finalCambios = seccionChangelog(tag);
                    final SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                    final int installed = installedBuild(activity);
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try { dialog.dismiss(); } catch (Exception ignored) {}
                            if (remoteBuild <= installed) {
                                showUpToDateDialog(activity, tag, remoteBuild, installed, remoteVersionName);
                                return;
                            }
                            if (finalApkUrl == null) {
                                Ui.toast(activity, "No se encontro un APK para descargar.");
                                return;
                            }
                            showNewVersionDialog(activity, tag, remoteBuild, installed, finalApkUrl, finalApkSize, finalNotes, finalCambios, prefs, remoteVersionName);
                        }
                    });
                } catch (Exception e) {
                    final String msg = e.getMessage();
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try { dialog.dismiss(); } catch (Exception ignored) {}
                            Ui.toast(activity, "No se pudo verificar: " + (msg == null ? "error" : msg));
                        }
                    });
                } finally {
                    if (connection != null) {
                        connection.disconnect();
                    }
                }
            }
        }).start();
    }


    public static boolean isConnected(Activity activity) {
        try {
            ConnectivityManager cm = (ConnectivityManager) activity.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            NetworkInfo active = cm.getActiveNetworkInfo();
            return active != null && active.isConnected();
        } catch (Exception e) {
            return false;
        }
    }

    private static void showNoConnectionConfirm(final Activity activity) {
        if (!alive(activity)) {
            return;
        }
        ConfirmDialog.show(activity, "Sin conexion",
                "No se pudo conectar con GitHub",
                null,
                "Comprueba tu conexion a internet e intenta nuevamente. No se pudo verificar si existen nuevas versiones disponibles.",
                "Cerrar", "Reintentar",
                new Runnable() {
                    @Override
                    public void run() {
                        check(activity);
                    }
                });
    }
    // ==================== MODAL 2: YA ACTUALIZADO ====================

        private static void showUpToDateDialog(Activity activity, String tag, int remoteBuild, int installed, String remoteVersion) {
        if (!alive(activity)) {
            return;
        }
        // ----- Contenedor (estilo Windows 11 segun HTML) -----
        FrameLayout card = new FrameLayout(activity);
        android.graphics.drawable.GradientDrawable cardBg = new android.graphics.drawable.GradientDrawable();
        cardBg.setColor(WIN_BG);
        cardBg.setCornerRadius(Ui.dp(activity, 10));
        cardBg.setStroke(1, WIN_BORDER);
        card.setBackground(cardBg);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        card.addView(root, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // ----- Title bar -----
        LinearLayout titlebar = new LinearLayout(activity);
        titlebar.setOrientation(LinearLayout.HORIZONTAL);
        titlebar.setGravity(Gravity.CENTER_VERTICAL);
        titlebar.setPadding(Ui.dp(activity, 12), 0, 0, 0);
        android.graphics.drawable.GradientDrawable tbBg = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF1C1C1C, WIN_TITLE});
        titlebar.setBackground(tbBg);
        titlebar.setMinimumHeight(Ui.dp(activity, 36));
        root.addView(titlebar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(activity, 36)));

        // icono cloud (texto aproximado)
        TextView iconView = new TextView(activity);
        iconView.setText("\u2601");
        iconView.setTextSize(18);
        iconView.setTextColor(WIN_ACCENT);
        iconView.setShadowLayer(6, 0, 0, WIN_ACCENT);
        LinearLayout.LayoutParams lpIcon = new LinearLayout.LayoutParams(
                Ui.dp(activity, 16), ViewGroup.LayoutParams.WRAP_CONTENT);
        lpIcon.rightMargin = Ui.dp(activity, 8);
        titlebar.addView(iconView, lpIcon);

        TextView titleText = new TextView(activity);
        titleText.setText("Todo Actualizado en UnInvent v" + License.version(activity));
        titleText.setTextSize(12.5f);
        titleText.setTypeface(null, android.graphics.Typeface.BOLD);
        titleText.setTextColor(0xFFF1F1F1);
        titleText.setSingleLine(true);
        titleText.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams lpTitleText = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titlebar.addView(titleText, lpTitleText);

        // close button
        TextView closeBtn = new TextView(activity);
        closeBtn.setText("\u2715");
        closeBtn.setTextSize(14);
        closeBtn.setTextColor(0xFFE8E8E8);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setPadding(0, 0, 0, 0);
        android.graphics.drawable.GradientDrawable closeBg = new android.graphics.drawable.GradientDrawable();
        closeBg.setColor(0x00000000);
        closeBtn.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x33FFFFFF), closeBg, null));
        LinearLayout.LayoutParams lpClose = new LinearLayout.LayoutParams(
                Ui.dp(activity, 42), Ui.dp(activity, 36));
        titlebar.addView(closeBtn, lpClose);

        // ----- Body -----
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = Ui.dp(activity, 18);
        body.setPadding(pad, Ui.dp(activity, 18), pad, Ui.dp(activity, 16));
        root.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // hero
        FrameLayout hero = new FrameLayout(activity);
        LinearLayout.LayoutParams lpHero = new LinearLayout.LayoutParams(
                Ui.dp(activity, 72), Ui.dp(activity, 72));
        lpHero.bottomMargin = Ui.dp(activity, 12);
        body.addView(hero, lpHero);

        // rings
        for (int i = 0; i < 3; i++) {
            View ring = new View(activity);
            android.graphics.drawable.GradientDrawable ringBg = new android.graphics.drawable.GradientDrawable();
            ringBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            ringBg.setStroke(Ui.dp(activity, 2), 0x59FFD400);
            ringBg.setColor(0x00000000);
            ring.setBackground(ringBg);
            FrameLayout.LayoutParams lpR = new FrameLayout.LayoutParams(
                    Ui.dp(activity, 72), Ui.dp(activity, 72));
            hero.addView(ring, lpR);
        }

        // badge amarillo
        FrameLayout badge = new FrameLayout(activity);
        android.graphics.drawable.GradientDrawable badgeBg = new android.graphics.drawable.GradientDrawable();
        badgeBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        badgeBg.setColors(new int[]{0xFFFFE46B, WIN_WARN, 0xFFE6B800});
        badgeBg.setGradientType(android.graphics.drawable.GradientDrawable.RADIAL_GRADIENT);
        badgeBg.setGradientRadius(Ui.dp(activity, 26));
        badgeBg.setStroke(Ui.dp(activity, 3), 0x26FFD400);
        badge.setBackground(badgeBg);
        FrameLayout.LayoutParams lpBadge = new FrameLayout.LayoutParams(
                Ui.dp(activity, 52), Ui.dp(activity, 52));
        lpBadge.gravity = Gravity.CENTER;
        hero.addView(badge, lpBadge);

        TextView checkIcon = new TextView(activity);
        checkIcon.setText("\u2713");
        checkIcon.setTextSize(22);
        checkIcon.setTextColor(0xFF3A2C00);
        checkIcon.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams lpCheck = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        badge.addView(checkIcon, lpCheck);

        // hero title
        TextView heroTitle = new TextView(activity);
        heroTitle.setText("\u00a1TODO ACTUALIZADO!");
        heroTitle.setTextSize(15);
        heroTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        heroTitle.setTextColor(0xFFF4F4F4);
        heroTitle.setGravity(Gravity.CENTER);
        heroTitle.setLetterSpacing(0.04f);
        LinearLayout.LayoutParams lpHeroTitle = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpHeroTitle.bottomMargin = Ui.dp(activity, 4);
        body.addView(heroTitle, lpHeroTitle);

        TextView heroSub = new TextView(activity);
        heroSub.setText("EST\u00c1S AL D\u00cdA.");
        heroSub.setTextSize(12.5f);
        heroSub.setTypeface(null, android.graphics.Typeface.BOLD);
        heroSub.setTextColor(WIN_WARN);
        heroSub.setGravity(Gravity.CENTER);
        heroSub.setLetterSpacing(0.06f);
        LinearLayout.LayoutParams lpHeroSub = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpHeroSub.bottomMargin = Ui.dp(activity, 14);
        body.addView(heroSub, lpHeroSub);

        // compare cards
        LinearLayout compare = new LinearLayout(activity);
        compare.setOrientation(LinearLayout.HORIZONTAL);
        compare.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lpCompare = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpCompare.bottomMargin = Ui.dp(activity, 8);
        body.addView(compare, lpCompare);

        // installed card (yellow)
        LinearLayout cardInstalled = new LinearLayout(activity);
        cardInstalled.setOrientation(LinearLayout.VERTICAL);
        android.graphics.drawable.GradientDrawable ciBg = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF2A2410, 0xFF211D0C});
        ciBg.setCornerRadius(Ui.dp(activity, 7));
        ciBg.setStroke(1, 0x4DFFD400);
        cardInstalled.setBackground(ciBg);
        cardInstalled.setPadding(Ui.dp(activity, 10), Ui.dp(activity, 9), Ui.dp(activity, 10), Ui.dp(activity, 9));
        LinearLayout.LayoutParams lpCI = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpCI.rightMargin = Ui.dp(activity, 4);
        compare.addView(cardInstalled, lpCI);

        TextView ciLabel = new TextView(activity);
        ciLabel.setText("INSTALADA");
        ciLabel.setTextSize(9.5f);
        ciLabel.setTextColor(0xFFFFE46B);
        ciLabel.setLetterSpacing(0.05f);
        cardInstalled.addView(ciLabel);

        TextView ciValue = new TextView(activity);
        ciValue.setText("Version: " + License.version(activity) + " Compilación " + installed);
        ciValue.setTextSize(14);
        ciValue.setTypeface(null, android.graphics.Typeface.BOLD);
        ciValue.setTextColor(WIN_WARN);
        cardInstalled.addView(ciValue);

        TextView ciNote = new TextView(activity);
        ciNote.setText("");
        ciNote.setVisibility(View.GONE);
        ciNote.setTextSize(10);
        ciNote.setTextColor(WIN_TEXT_MUTE);
        cardInstalled.addView(ciNote);

        // eq
        TextView eq = new TextView(activity);
        eq.setText("=");
        eq.setTextSize(15);
        eq.setTypeface(null, android.graphics.Typeface.BOLD);
        eq.setTextColor(WIN_WARN);
        eq.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpEq = new LinearLayout.LayoutParams(
                Ui.dp(activity, 22), ViewGroup.LayoutParams.WRAP_CONTENT);
        compare.addView(eq, lpEq);

        // repo card (blue)
        LinearLayout cardRepo = new LinearLayout(activity);
        cardRepo.setOrientation(LinearLayout.VERTICAL);
        android.graphics.drawable.GradientDrawable crBg = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF1B2530, 0xFF192028});
        crBg.setCornerRadius(Ui.dp(activity, 7));
        crBg.setStroke(1, 0x4D4CC2FF);
        cardRepo.setBackground(crBg);
        cardRepo.setPadding(Ui.dp(activity, 10), Ui.dp(activity, 9), Ui.dp(activity, 10), Ui.dp(activity, 9));
        LinearLayout.LayoutParams lpCR = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpCR.leftMargin = Ui.dp(activity, 4);
        compare.addView(cardRepo, lpCR);

        TextView crLabel = new TextView(activity);
        crLabel.setText("REPOSITORIO");
        crLabel.setTextSize(9.5f);
        crLabel.setTextColor(0xFF7FD4FF);
        crLabel.setLetterSpacing(0.05f);
        cardRepo.addView(crLabel);

        TextView crValue = new TextView(activity);
        crValue.setText("Version: " + (remoteVersion != null && !remoteVersion.isEmpty() ? remoteVersion : License.version(activity)) + " Compilación " + remoteBuild);
        crValue.setTextSize(14);
        crValue.setTypeface(null, android.graphics.Typeface.BOLD);
        crValue.setTextColor(WIN_ACCENT);
        cardRepo.addView(crValue);

        TextView crNote = new TextView(activity);
        crNote.setText("");
        crNote.setVisibility(View.GONE);
        crNote.setTextSize(10);
        crNote.setTextColor(WIN_TEXT_MUTE);
        cardRepo.addView(crNote);

        // ----- Footer -----
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END);
        footer.setPadding(Ui.dp(activity, 18), Ui.dp(activity, 10), Ui.dp(activity, 18), Ui.dp(activity, 10));
        android.graphics.drawable.GradientDrawable fBg = new android.graphics.drawable.GradientDrawable();
        fBg.setColor(WIN_FOOTER);
        footer.setBackground(fBg);
        root.addView(footer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // footer top border
        View footerBorder = new View(activity);
        android.graphics.drawable.GradientDrawable fb = new android.graphics.drawable.GradientDrawable();
        fb.setColor(0x0F000000);
        footerBorder.setBackground(fb);

        TextView btnRecheck = new TextView(activity);
        btnRecheck.setTextSize(15.5f);
        btnRecheck.setTypeface(null, android.graphics.Typeface.BOLD);
        Ui.iconText(btnRecheck, "\uf021", "Comprobar");
        btnRecheck.setTextColor(0xFF04121A);
        btnRecheck.setGravity(Gravity.CENTER);
        btnRecheck.setPadding(Ui.dp(activity, 14), Ui.dp(activity, 8), Ui.dp(activity, 14), Ui.dp(activity, 8));
        android.graphics.drawable.GradientDrawable btnBg = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{WIN_ACCENT, WIN_ACCENT});
        btnBg.setCornerRadius(Ui.dp(activity, 6));
        btnRecheck.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x33FFFFFF), btnBg, null));
        LinearLayout.LayoutParams lpBtn = new LinearLayout.LayoutParams(
                Ui.dp(activity, 150), ViewGroup.LayoutParams.WRAP_CONTENT);
        footer.addView(btnRecheck, lpBtn);

        TextView btnCloseFooter = new TextView(activity);
        btnCloseFooter.setTextSize(15.5f);
        btnCloseFooter.setTypeface(null, android.graphics.Typeface.BOLD);
        Ui.iconText(btnCloseFooter, "\uf00d", "Cerrar");
        btnCloseFooter.setTextColor(0xFFF1F1F1);
        btnCloseFooter.setGravity(Gravity.CENTER);
        btnCloseFooter.setPadding(Ui.dp(activity, 14), Ui.dp(activity, 8), Ui.dp(activity, 14), Ui.dp(activity, 8));
        android.graphics.drawable.GradientDrawable btnCloseBg = new android.graphics.drawable.GradientDrawable();
        btnCloseBg.setColor(WIN_BTN_BG);
        btnCloseBg.setCornerRadius(Ui.dp(activity, 6));
        btnCloseBg.setStroke(1, WIN_BORDER);
        btnCloseFooter.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x33FFFFFF), btnCloseBg, null));
        LinearLayout.LayoutParams lpCloseFooter = new LinearLayout.LayoutParams(
                Ui.dp(activity, 120), ViewGroup.LayoutParams.WRAP_CONTENT);
        lpCloseFooter.leftMargin = Ui.dp(activity, 8);
        footer.addView(btnCloseFooter, lpCloseFooter);

        final AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(card)
                .setCancelable(true)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setDimAmount(0.45f);
        }
        dialog.show();
        if (dialog.getWindow() != null) {
            int ancho = Math.min(Ui.dp(activity, 400),
                    activity.getResources().getDisplayMetrics().widthPixels - Ui.dp(activity, 32));
            dialog.getWindow().setLayout(ancho, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        View.OnClickListener dismiss = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try { dialog.dismiss(); } catch (Exception ignored) {}
            }
        };
        closeBtn.setOnClickListener(dismiss);
        btnCloseFooter.setOnClickListener(dismiss);
        btnRecheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try { dialog.dismiss(); } catch (Exception ignored) {}
                AppUpdater.check(activity);
            }
        });
    }

    // ==================== MODAL 3: NUEVA VERSION ====================

    private static void showNewVersionDialog(final Activity activity, final String tag, final int remoteBuild,
            final int installed, final String apkUrl, final long apkSize, final String notes,
            final String changelogUrl, final SharedPreferences prefs, final String remoteVersion) {
        if (!alive(activity)) {
            return;
        }
        FrameLayout card = createCard(activity);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = Ui.dp(activity, 34);
        content.setPadding(pad, Ui.dp(activity, 34), pad, Ui.dp(activity, 30));
        card.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Badge circular con rocket + punto de notificación
        FrameLayout badge = createBadge(activity, "🚀", ACCENT_LIGHT);
        // Punto de notificación verde
        View dot = new View(activity);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(NOTIFY_DOT);
        dot.setBackground(dotBg);
        int dotSize = Ui.dp(activity, 12);
        FrameLayout.LayoutParams lpDot = new FrameLayout.LayoutParams(dotSize, dotSize);
        lpDot.gravity = Gravity.TOP | Gravity.END;
        lpDot.topMargin = Ui.dp(activity, 8);
        lpDot.rightMargin = Ui.dp(activity, 8);
        badge.addView(dot, lpDot);
        LinearLayout.LayoutParams lpBadge = new LinearLayout.LayoutParams(
                Ui.dp(activity, 72), Ui.dp(activity, 72));
        lpBadge.bottomMargin = Ui.dp(activity, 18);
        content.addView(badge, lpBadge);

        // Título
        TextView title = new TextView(activity);
        title.setText("Nueva versión disponible");
        title.setTextSize(22);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setTextColor(TEXT_PRIMARY);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpTitle = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpTitle.bottomMargin = Ui.dp(activity, 8);
        content.addView(title, lpTitle);

        // Mensaje
        TextView msg = new TextView(activity);
        msg.setText("Hay una actualización lista para instalar. Mejora el rendimiento y la seguridad.");
        msg.setTextSize(15);
        msg.setTextColor(TEXT_SECONDARY);
        msg.setGravity(Gravity.CENTER);
        msg.setLineSpacing(0, 1.55f);
        LinearLayout.LayoutParams lpMsg = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpMsg.bottomMargin = Ui.dp(activity, 22);
        lpMsg.leftMargin = Ui.dp(activity, 4);
        lpMsg.rightMargin = Ui.dp(activity, 4);
        content.addView(msg, lpMsg);

        // Tarjeta de versión
        LinearLayout versionCard = new LinearLayout(activity);
        versionCard.setOrientation(LinearLayout.VERTICAL);
        versionCard.setBackground(createRoundedDrawable(activity, VERSION_CARD_BG, VERSION_CARD_BORDER, 16));
        int vpad = Ui.dp(activity, 16);
        versionCard.setPadding(vpad, vpad, vpad, vpad);
        LinearLayout.LayoutParams lpVC = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpVC.bottomMargin = Ui.dp(activity, 24);
        content.addView(versionCard, lpVC);

        String nuevaVersion = remoteVersion;
        if (nuevaVersion == null || nuevaVersion.trim().isEmpty()) {
            nuevaVersion = parseVersionName(null, tag);
        }
        addVersionRow(activity, versionCard, "🔀", "Versión Actual:",
                formatVersionBuild(License.version(activity), installed), false);
        addVersionRow(activity, versionCard, "⬆️", "Nueva Versión:",
                formatVersionBuild(nuevaVersion, remoteBuild), true);
        addVersionRow(activity, versionCard, "⚖️", "Tamaño",
                apkSize > 0 ? (apkSize / (1024 * 1024)) + " MB" : "-", false);

        // Novedades
        TextView changelogTitle = new TextView(activity);
        changelogTitle.setText("NOVEDADES");
        changelogTitle.setTextSize(11);
        changelogTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        changelogTitle.setTextColor(TEXT_DIM);
        changelogTitle.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams lpCT = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpCT.bottomMargin = Ui.dp(activity, 10);
        content.addView(changelogTitle, lpCT);

        LinearLayout changelog = new LinearLayout(activity);
        changelog.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lpCL = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpCL.bottomMargin = Ui.dp(activity, 26);
        content.addView(changelog, lpCL);

        final String urlCambios = changelogUrl;
        String[] noteLines = (notes != null && notes.trim().length() > 0)
                ? notes.trim().split("\n")
                : new String[]{"Mejoras y correcciones."};
        boolean enlaceMostrado = false;
        for (String note : noteLines) {
            if (note.trim().isEmpty()) continue;
            String linea = note.trim();
            String lineaBaja = linea.toLowerCase(java.util.Locale.US);
            if (lineaBaja.contains("full ch") || lineaBaja.contains("changelog")) {
                if (enlaceMostrado) continue;
                enlaceMostrado = true;
                final String destino = urlCambios;
                LinearLayout linkRow = new LinearLayout(activity);
                linkRow.setOrientation(LinearLayout.HORIZONTAL);
                linkRow.setGravity(Gravity.CENTER_VERTICAL);
                linkRow.setClickable(true);
                linkRow.setFocusable(true);
                LinearLayout.LayoutParams lpLink = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lpLink.bottomMargin = Ui.dp(activity, 8);
                changelog.addView(linkRow, lpLink);

                TextView iconLink = new TextView(activity);
                iconLink.setText("🔗");
                iconLink.setTextSize(12);
                LinearLayout.LayoutParams lpIconLink = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lpIconLink.rightMargin = Ui.dp(activity, 10);
                linkRow.addView(iconLink, lpIconLink);

                TextView linkText = new TextView(activity);
                linkText.setText("Ver todos los cambios en GitHub");
                linkText.setTextSize(14);
                linkText.setTextColor(ACCENT_LIGHT);
                linkText.setTypeface(null, android.graphics.Typeface.BOLD);
                linkText.setPaintFlags(linkText.getPaintFlags() | android.graphics.Paint.UNDERLINE_TEXT_FLAG);
                linkRow.addView(linkText, new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                View.OnClickListener abrir = new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        abrirEnlace(activity, destino);
                    }
                };
                linkRow.setOnClickListener(abrir);
                linkText.setOnClickListener(abrir);
                continue;
            }
            String limpia = limpiarNota(linea);
            if (limpia.isEmpty()) continue;
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams lpRow = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpRow.bottomMargin = Ui.dp(activity, 8);
            changelog.addView(row, lpRow);

            TextView check = new TextView(activity);
            check.setText("✅");
            check.setTextSize(12);
            check.setTextColor(GREEN);
            LinearLayout.LayoutParams lpCheck = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpCheck.rightMargin = Ui.dp(activity, 10);
            lpCheck.topMargin = Ui.dp(activity, 2);
            row.addView(check, lpCheck);

            TextView noteText = new TextView(activity);
            noteText.setText(limpia);
            noteText.setTextSize(14);
            noteText.setTextColor(0xFFC3CFDD);
            noteText.setLineSpacing(0, 1.4f);
            row.addView(noteText, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }

        // Botones
        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpActions = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        content.addView(actions, lpActions);

        TextView btnLater = createButton(activity, "Más tarde", BTN_SECONDARY_BG,
                BTN_SECONDARY_BORDER, 0xFFC3CFDD, false);
        LinearLayout.LayoutParams lpLater = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpLater.rightMargin = Ui.dp(activity, 6);
        actions.addView(btnLater, lpLater);

        TextView btnUpdate = createButton(activity, "Actualizar", BTN_PRIMARY_START,
                BTN_PRIMARY_END, Color.WHITE, true);
        LinearLayout.LayoutParams lpUpdate = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpUpdate.leftMargin = Ui.dp(activity, 6);
        actions.addView(btnUpdate, lpUpdate);

        final AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(card)
                .setCancelable(false)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setDimAmount(0.72f);
        }
        dialog.show();
        if (dialog.getWindow() != null) {
            int ancho = Math.min(Ui.dp(activity, 440),
                    activity.getResources().getDisplayMetrics().widthPixels - Ui.dp(activity, 32));
            dialog.getWindow().setLayout(ancho, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        btnLater.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try { dialog.dismiss(); } catch (Exception ignored) {}
            }
        });
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try { dialog.dismiss(); } catch (Exception ignored) {}
                startDownload(activity, apkUrl, tag, remoteBuild, prefs, remoteVersion);
            }
        });
    }

    // ==================== MODAL 4: DESCARGANDO ====================

    private static void startDownload(final Activity activity, final String apkUrl, final String tag,
            final int remoteBuild, final SharedPreferences prefs, final String remoteVersion) {
        if (!alive(activity)) {
            return;
        }
        DownloadManager dm = (DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE);
        if (dm == null) {
            Ui.toast(activity, "DownloadManager no disponible");
            return;
        }
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(apkUrl));
        request.setTitle("UnInvent");
        request.setDescription("Descargando actualizacion...");
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE);
        request.setDestinationInExternalFilesDir(activity, Environment.DIRECTORY_DOWNLOADS, "UnInvent-update.apk");
        final long downloadId = dm.enqueue(request);

        FrameLayout card = createCard(activity);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = Ui.dp(activity, 34);
        content.setPadding(pad, Ui.dp(activity, 34), pad, Ui.dp(activity, 30));
        card.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Título con icono
        TextView title = new TextView(activity);
        title.setText("☁️  Descargando actualización");
        title.setTextSize(22);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setTextColor(TEXT_PRIMARY);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpTitle = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpTitle.bottomMargin = Ui.dp(activity, 10);
        content.addView(title, lpTitle);

        // Mensaje
        TextView msg = new TextView(activity);
        msg.setText("La actualización se está descargando. No cierres esta ventana.");
        msg.setTextSize(15);
        msg.setTextColor(TEXT_SECONDARY);
        msg.setGravity(Gravity.CENTER);
        msg.setLineSpacing(0, 1.5f);
        LinearLayout.LayoutParams lpMsg = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpMsg.bottomMargin = Ui.dp(activity, 26);
        lpMsg.leftMargin = Ui.dp(activity, 4);
        lpMsg.rightMargin = Ui.dp(activity, 4);
        content.addView(msg, lpMsg);

        // Barra de progreso
        ProgressBar progress = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgress(0);
        progress.setIndeterminate(false);
        // Estilo de la barra
        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setShape(GradientDrawable.RECTANGLE);
        trackBg.setCornerRadius(Ui.dp(activity, 60));
        trackBg.setColor(0xFF0D1219);
        progress.setProgressDrawable(createProgressDrawable(activity));
        LinearLayout.LayoutParams lpProgress = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(activity, 10));
        lpProgress.bottomMargin = Ui.dp(activity, 12);
        content.addView(progress, lpProgress);

        // Info de progreso (porcentaje + estado)
        LinearLayout infoRow = new LinearLayout(activity);
        infoRow.setOrientation(LinearLayout.HORIZONTAL);
        infoRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lpInfo = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpInfo.bottomMargin = Ui.dp(activity, 8);
        content.addView(infoRow, lpInfo);

        TextView statusLabel = new TextView(activity);
        statusLabel.setText("🔵  Descargando...");
        statusLabel.setTextSize(13);
        statusLabel.setTextColor(TEXT_DIM);
        LinearLayout.LayoutParams lpStatus = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        infoRow.addView(statusLabel, lpStatus);

        TextView percentText = new TextView(activity);
        percentText.setText("0%");
        percentText.setTextSize(14);
        percentText.setTypeface(null, android.graphics.Typeface.BOLD);
        percentText.setTextColor(ACCENT_LIGHT);
        infoRow.addView(percentText, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Botón cancelar
        TextView btnCancel = createButton(activity, "Cancelar descarga", BTN_CANCEL_BG,
                BTN_CANCEL_BORDER, BTN_CANCEL_TEXT, false);
        LinearLayout.LayoutParams lpCancel = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpCancel.topMargin = Ui.dp(activity, 8);
        content.addView(btnCancel, lpCancel);

        final AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(card)
                .setCancelable(false)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setDimAmount(0.72f);
        }
        dialog.show();
        if (dialog.getWindow() != null) {
            int ancho = Math.min(Ui.dp(activity, 420),
                    activity.getResources().getDisplayMetrics().widthPixels - Ui.dp(activity, 32));
            dialog.getWindow().setLayout(ancho, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        final boolean[] cancelled = {false};
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cancelled[0] = true;
                dm.remove(downloadId);
                try { dialog.dismiss(); } catch (Exception ignored) {}
                Ui.toast(activity, "Descarga cancelada.");
            }
        });

        final Handler handler = new Handler(Looper.getMainLooper());
        final Runnable[] poll = new Runnable[1];
        poll[0] = new Runnable() {
            @Override
            public void run() {
                if (cancelled[0]) return;
                DownloadManager.Query query = new DownloadManager.Query();
                query.setFilterById(downloadId);
                android.database.Cursor cursor = dm.query(query);
                if (cursor != null && cursor.moveToFirst()) {
                    int status = cursor.getInt(cursor.getColumnIndex(DownloadManager.COLUMN_STATUS));
                    int downloaded = cursor.getInt(cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                    int total = cursor.getInt(cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                    if (total > 0) {
                        int pct = downloaded * 100 / total;
                        progress.setProgress(pct);
                        percentText.setText(pct + "%");
                    }
                    if (status == DownloadManager.STATUS_SUCCESSFUL) {
                        cursor.close();
                        try { dialog.dismiss(); } catch (Exception ignored) {}
                        Uri fileUri = dm.getUriForDownloadedFile(downloadId);
                        promptInstall(activity, fileUri, tag, remoteBuild, prefs, remoteVersion);
                        return;
                    }
                    if (status == DownloadManager.STATUS_FAILED) {
                        cursor.close();
                        try { dialog.dismiss(); } catch (Exception ignored) {}
                        Ui.toast(activity, "La descarga fallo.");
                        return;
                    }
                    cursor.close();
                }
                handler.postDelayed(poll[0], 500);
            }
        };
        handler.postDelayed(poll[0], 500);
    }

    // ==================== PROMPT INSTALAR ====================

    private static void promptInstall(final Activity activity, final Uri fileUri, final String tag,
            final int remoteBuild, final SharedPreferences prefs, final String remoteVersion) {
        if (!alive(activity)) {
            return;
        }
        if (fileUri == null) {
            Ui.toast(activity, "No se pudo obtener el archivo descargado.");
            return;
        }

        final boolean dark = Ui.isDark(activity);

        // Paleta Windows 11 (HTML) segun tema
        final int winBg       = dark ? 0xFF202020 : 0xFFFFFFFF;
        final int winTitle    = dark ? 0xFF161616 : 0xFFF3F3F3;
        final int winFooter   = dark ? 0xFF1B1B1B : 0xFFF9F9F9;
        final int winBorder   = dark ? 0x17FFFFFF : 0x14000000;
        final int winTextDim  = dark ? 0xFFD2D2D2 : 0xFF4A4A4A;
        final int winTextMute = dark ? 0xFF8A8A8A : 0xFF8A8A8A;
        final int winAccent   = dark ? 0xFF4CC2FF : 0xFF0078D4;
        final int winSuccess  = dark ? 0xFF4ADE80 : 0xFF107C10;
        final int winBtnBg    = dark ? 0xFF2D2D2D : 0xFFFFFFFF;
        final int winBtnBorder= dark ? 0xFF2D3D52 : 0xFFD0D0D0;
        final int winBtnText  = dark ? 0xFFF2F2F2 : 0xFF000000;

        String downloadedVersion = remoteVersion == null ? "" : remoteVersion.trim();
        if (downloadedVersion.startsWith("v") || downloadedVersion.startsWith("V")) {
            downloadedVersion = downloadedVersion.substring(1).trim();
        }
        if (downloadedVersion.isEmpty()) {
            String parsed = parseVersionName(null, tag);
            downloadedVersion = parsed == null ? "" : parsed.trim();
        }
        String appName = "";
        try { appName = activity.getApplicationInfo().loadLabel(activity.getPackageManager()).toString(); }
        catch (Exception ignored) {}
        if (appName == null || appName.trim().isEmpty()) appName = "UnInvent";
        final int installed = installedBuild(activity);

        // ---------- Card (title bar + body + footer en columna, sin solapes) ----------
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardBg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{winBg, winBg});
        cardBg.setCornerRadius(Ui.dp(activity, 10));
        cardBg.setStroke(Math.max(1, Ui.dp(activity, 1) / 2), winBorder);
        card.setBackground(cardBg);
        card.setClipToOutline(true);

        // Estado inicial para animacion dialog-in
        card.setAlpha(0f);
        card.setTranslationY(Ui.dp(activity, 14));
        card.setScaleX(0.96f);
        card.setScaleY(0.96f);

        // ---------- Title bar ----------
        LinearLayout titleBar = new LinearLayout(activity);
        titleBar.setOrientation(LinearLayout.HORIZONTAL);
        titleBar.setGravity(Gravity.CENTER_VERTICAL);
        titleBar.setPadding(Ui.dp(activity, 14), 0, 0, 0);
        GradientDrawable titleBarBg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{dark ? 0xFF1C1C1C : 0xFFEDEDED, winTitle});
        titleBar.setBackground(titleBarBg);
        card.addView(titleBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(activity, 40)));

        // icono check (titlebar)
        TextView titleIcon = new TextView(activity);
        titleIcon.setText("\uf058");
        titleIcon.setTypeface(Ui.fa(activity));
        titleIcon.setTextSize(14);
        titleIcon.setTextColor(winSuccess);
        titleIcon.setShadowLayer(Ui.dp(activity, 6), 0, 0, winSuccess);
        titleIcon.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpTitleIcon = new LinearLayout.LayoutParams(
                Ui.dp(activity, 20), ViewGroup.LayoutParams.MATCH_PARENT);
        lpTitleIcon.rightMargin = Ui.dp(activity, 10);
        titleBar.addView(titleIcon, lpTitleIcon);

        // titulo
        TextView titleText = new TextView(activity);
        titleText.setText("Descarga completa");
        titleText.setTextSize(13);
        titleText.setTypeface(null, android.graphics.Typeface.BOLD);
        titleText.setTextColor(dark ? 0xFFF1F1F1 : 0xFF000000);
        titleText.setGravity(Gravity.CENTER_VERTICAL);
        titleText.setEllipsize(android.text.TextUtils.TruncateAt.END);
        titleText.setMaxLines(1);
        LinearLayout.LayoutParams lpTitleText = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        titleBar.addView(titleText, lpTitleText);

        // close button
        TextView closeBtn = new TextView(activity);
        closeBtn.setText("\uf00d");
        closeBtn.setTypeface(Ui.fa(activity));
        closeBtn.setTextSize(10);
        closeBtn.setTextColor(dark ? 0xFFE8E8E8 : 0xFF000000);
        closeBtn.setGravity(Gravity.CENTER);
        GradientDrawable closeBg = new GradientDrawable();
        closeBg.setColor(0x00000000);
        closeBtn.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(dark ? 0x33FFFFFF : 0x33000000), closeBg, null));
        closeBtn.setClickable(true);
        closeBtn.setFocusable(true);
        LinearLayout.LayoutParams lpClose = new LinearLayout.LayoutParams(
                Ui.dp(activity, 46), Ui.dp(activity, 40));
        titleBar.addView(closeBtn, lpClose);

        // ---------- Body ----------
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding(Ui.dp(activity, 24), Ui.dp(activity, 24), Ui.dp(activity, 24), Ui.dp(activity, 20));
        card.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Hero (anillo + badge + check)
        HeroCheckView hero = new HeroCheckView(activity, winSuccess);
        LinearLayout.LayoutParams lpHero = new LinearLayout.LayoutParams(
                Ui.dp(activity, 88), Ui.dp(activity, 88));
        lpHero.bottomMargin = Ui.dp(activity, 14);
        lpHero.gravity = Gravity.CENTER_HORIZONTAL;
        body.addView(hero, lpHero);

        // Titulo hero
        TextView heroTitle = new TextView(activity);
        heroTitle.setText("¡DESCARGA COMPLETA!");
        heroTitle.setTextSize(18);
        heroTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        heroTitle.setTextColor(dark ? 0xFFF4F4F4 : 0xFF000000);
        heroTitle.setGravity(Gravity.CENTER);
        heroTitle.setLetterSpacing(0.05f);
        heroTitle.setAlpha(0f);
        heroTitle.setTranslationY(Ui.dp(activity, 8));
        LinearLayout.LayoutParams lpHeroTitle = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpHeroTitle.bottomMargin = Ui.dp(activity, 6);
        body.addView(heroTitle, lpHeroTitle);

        // Subtitulo
        TextView heroSub = new TextView(activity);
        heroSub.setText("La actualización se descargó correctamente.");
        heroSub.setTextSize(13.5f);
        heroSub.setTextColor(winTextDim);
        heroSub.setGravity(Gravity.CENTER);
        heroSub.setLineSpacing(0, 1.35f);
        LinearLayout.LayoutParams lpSub = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpSub.bottomMargin = Ui.dp(activity, 16);
        body.addView(heroSub, lpSub);

        // Tarjeta con la version y compilacion que se va a instalar
        LinearLayout versionCard = new LinearLayout(activity);
        versionCard.setOrientation(LinearLayout.VERTICAL);
        versionCard.setGravity(Gravity.CENTER_HORIZONTAL);
        GradientDrawable vBg = new GradientDrawable();
        vBg.setColor(dark ? 0xFF141E2B : 0xFFF2F7FF);
        vBg.setCornerRadius(Ui.dp(activity, 8));
        vBg.setStroke(Math.max(1, Ui.dp(activity, 1)), dark ? 0xFF2B4A6B : 0xFFBBD9F7);
        versionCard.setBackground(vBg);
        versionCard.setPadding(Ui.dp(activity, 14), Ui.dp(activity, 12), Ui.dp(activity, 14), Ui.dp(activity, 12));
        LinearLayout.LayoutParams lpVC = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpVC.bottomMargin = Ui.dp(activity, 14);
        body.addView(versionCard, lpVC);

        TextView versionLabel = new TextView(activity);
        versionLabel.setText("NUEVA VERSIÓN LISTA PARA INSTALAR");
        versionLabel.setTextSize(10f);
        versionLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        versionLabel.setTextColor(winAccent);
        versionLabel.setLetterSpacing(0.06f);
        versionLabel.setGravity(Gravity.CENTER);
        versionCard.addView(versionLabel);

        TextView versionName = new TextView(activity);
        String versionLine = downloadedVersion.isEmpty()
                ? ("Compilación " + remoteBuild)
                : ("Versión " + downloadedVersion + " · Compilación " + remoteBuild);
        versionName.setText(versionLine);
        versionName.setTextSize(16f);
        versionName.setTypeface(null, android.graphics.Typeface.BOLD);
        versionName.setTextColor(dark ? 0xFFF4F8FF : 0xFF0B1A2A);
        versionName.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpVN = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpVN.topMargin = Ui.dp(activity, 4);
        versionCard.addView(versionName, lpVN);

        TextView versionInstalled = new TextView(activity);
        versionInstalled.setText("Instalada actualmente: Versión " + License.version(activity)
                + " · Compilación " + installed);
        versionInstalled.setTextSize(11.5f);
        versionInstalled.setTextColor(winTextMute);
        versionInstalled.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpVI = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpVI.topMargin = Ui.dp(activity, 3);
        versionCard.addView(versionInstalled, lpVI);

        // Pregunta
        TextView question = new TextView(activity);
        question.setText("¿Deseas instalar la nueva versión de " + appName + " ahora?");
        question.setTextSize(14);
        question.setTextColor(winTextDim);
        question.setGravity(Gravity.CENTER);
        question.setLineSpacing(0, 1.4f);
        question.setAlpha(0f);
        question.setTranslationY(Ui.dp(activity, 8));
        LinearLayout.LayoutParams lpQuestion = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        body.addView(question, lpQuestion);

        // Divisor entre cuerpo y pie
        View footerDivider = new View(activity);
        GradientDrawable divBg = new GradientDrawable();
        divBg.setColor(winBorder);
        footerDivider.setBackground(divBg);
        card.addView(footerDivider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(activity, 1))));

        // ---------- Footer ----------
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        footer.setPadding(Ui.dp(activity, 20), Ui.dp(activity, 12), Ui.dp(activity, 20), Ui.dp(activity, 14));
        GradientDrawable footerBg = new GradientDrawable();
        footerBg.setColor(winFooter);
        footer.setBackground(footerBg);
        footer.setAlpha(0f);
        footer.setTranslationY(Ui.dp(activity, 8));
        card.addView(footer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Boton Mas Tarde
        LinearLayout btnLater = new LinearLayout(activity);
        btnLater.setOrientation(LinearLayout.HORIZONTAL);
        btnLater.setGravity(Gravity.CENTER);
        btnLater.setClickable(true);
        btnLater.setFocusable(true);
        GradientDrawable laterBg = new GradientDrawable();
        laterBg.setShape(GradientDrawable.RECTANGLE);
        laterBg.setColor(winBtnBg);
        laterBg.setCornerRadius(Ui.dp(activity, 6));
        laterBg.setStroke(Math.max(1, Ui.dp(activity, 1)), winBtnBorder);
        btnLater.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(dark ? 0x33FFFFFF : 0x33000000), laterBg, null));
        btnLater.setMinimumWidth(Ui.dp(activity, 124));
        btnLater.setMinimumHeight(Ui.dp(activity, 40));
        btnLater.setPadding(Ui.dp(activity, 16), 0, Ui.dp(activity, 16), 0);
        TextView laterIcon = new TextView(activity);
        laterIcon.setText("\uf017");
        laterIcon.setTypeface(Ui.fa(activity));
        laterIcon.setTextSize(16);
        laterIcon.setTextColor(winBtnText);
        LinearLayout.LayoutParams lpLaterIcon = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpLaterIcon.rightMargin = Ui.dp(activity, 8);
        btnLater.addView(laterIcon, lpLaterIcon);
        TextView laterLabel = new TextView(activity);
        laterLabel.setText("Más Tarde");
        laterLabel.setTextSize(13);
        laterLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        laterLabel.setTextColor(winBtnText);
        btnLater.addView(laterLabel, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams lpLaterBtn = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(activity, 40));
        lpLaterBtn.rightMargin = Ui.dp(activity, 10);
        footer.addView(btnLater, lpLaterBtn);

        // Boton Instalar
        LinearLayout btnInstall = new LinearLayout(activity);
        btnInstall.setOrientation(LinearLayout.HORIZONTAL);
        btnInstall.setGravity(Gravity.CENTER);
        btnInstall.setClickable(true);
        btnInstall.setFocusable(true);
        GradientDrawable installBg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{winAccent, winAccent});
        installBg.setCornerRadius(Ui.dp(activity, 6));
        installBg.setStroke(Math.max(1, Ui.dp(activity, 1)), winAccent);
        btnInstall.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(dark ? 0x33FFFFFF : 0x33000000), installBg, null));
        btnInstall.setMinimumWidth(Ui.dp(activity, 124));
        btnInstall.setMinimumHeight(Ui.dp(activity, 40));
        btnInstall.setPadding(Ui.dp(activity, 16), 0, Ui.dp(activity, 16), 0);
        TextView installIcon = new TextView(activity);
        installIcon.setText("\uf019");
        installIcon.setTypeface(Ui.fa(activity));
        installIcon.setTextSize(16);
        installIcon.setTextColor(dark ? 0xFF04121A : 0xFFFFFFFF);
        LinearLayout.LayoutParams lpInstallIcon = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpInstallIcon.rightMargin = Ui.dp(activity, 8);
        btnInstall.addView(installIcon, lpInstallIcon);
        TextView installLabel = new TextView(activity);
        installLabel.setText("Instalar");
        installLabel.setTextSize(13);
        installLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        installLabel.setTextColor(dark ? 0xFF04121A : 0xFFFFFFFF);
        btnInstall.addView(installLabel, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        footer.addView(btnInstall, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(activity, 40)));

        // ---------- Dialog ----------
        final AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(card)
                .setCancelable(false)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
            dialog.getWindow().setDimAmount(0.72f);
        }
        dialog.show();
        if (dialog.getWindow() != null) {
            int ancho = Math.min(Ui.dp(activity, 440),
                    activity.getResources().getDisplayMetrics().widthPixels - Ui.dp(activity, 32));
            dialog.getWindow().setLayout(ancho, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        // Animaciones de entrada
        card.post(new Runnable() {
            @Override
            public void run() {
                card.animate()
                        .alpha(1f)
                        .translationY(0f)
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(280)
                        .setInterpolator(new android.view.animation.PathInterpolator(0.2f, 0.9f, 0.3f, 1.2f))
                        .start();
                heroTitle.animate().alpha(1f).translationY(0f).setStartDelay(350).setDuration(350)
                        .setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator()).start();
                question.animate().alpha(1f).translationY(0f).setStartDelay(500).setDuration(350)
                        .setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator()).start();
                footer.animate().alpha(1f).translationY(0f).setStartDelay(600).setDuration(350)
                        .setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator()).start();
            }
        });

        // Listeners
        View.OnClickListener dismiss = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try { dialog.dismiss(); } catch (Exception ignored) {}
            }
        };
        closeBtn.setOnClickListener(dismiss);
        btnLater.setOnClickListener(dismiss);

        btnInstall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !activity.getPackageManager().canRequestPackageInstalls()) {
                    Intent settingsIntent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
                    settingsIntent.setData(Uri.parse("package:" + activity.getPackageName()));
                    try {
                        activity.startActivity(settingsIntent);
                    } catch (Exception ignored) {
                    }
                    Ui.toast(activity, "Activa la instalacion de apps desconocidas y vuelve a intentar");
                    return;
                }
                prefs.edit().putInt(KEY_BUILD, remoteBuild).apply();
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(fileUri, "application/vnd.android.package-archive");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                try {
                    activity.startActivity(intent);
                } catch (Exception e) {
                    Ui.toast(activity, "No se pudo abrir el instalador.");
                }
                try { dialog.dismiss(); } catch (Exception ignored) {}
            }
        });
    }

    // ---------- HeroCheckView: anillo pulsante + badge verde + check animado ----------
    private static class HeroCheckView extends android.view.View {
        private final int successColor;
        private final android.graphics.Paint ringPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint badgePaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint badgeStrokePaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint checkPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path checkPath = new android.graphics.Path();
        private final android.graphics.RadialGradient badgeGradient;

        private float ringTime = 0f;
        private float badgeScale = 0f;
        private float badgeRotation = -40f;
        private float badgeAlpha = 0f;
        private float checkProgress = 0f;

        private android.animation.ValueAnimator ringAnim;
        private android.animation.ValueAnimator badgeAnim;
        private android.animation.ValueAnimator checkAnim;

        HeroCheckView(android.content.Context context, int successColor) {
            super(context);
            this.successColor = successColor;
            float dens = context.getResources().getDisplayMetrics().density;
            ringPaint.setStyle(android.graphics.Paint.Style.STROKE);
            ringPaint.setStrokeWidth(2f * dens);
            ringPaint.setStrokeCap(android.graphics.Paint.Cap.ROUND);

            badgeStrokePaint.setStyle(android.graphics.Paint.Style.STROKE);
            badgeStrokePaint.setStrokeWidth(4f * dens);
            badgeStrokePaint.setColor((successColor & 0x00FFFFFF) | (0x26 << 24));

            checkPaint.setStyle(android.graphics.Paint.Style.STROKE);
            checkPaint.setStrokeWidth(3.2f * dens);
            checkPaint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            checkPaint.setStrokeJoin(android.graphics.Paint.Join.ROUND);
            checkPaint.setColor(0xFF062012);

            float r = 32f * dens;
            badgeGradient = new android.graphics.RadialGradient(0, 0, r,
                    new int[]{0xFF7EF0A4, successColor, 0xFF2FB562},
                    new float[]{0f, 0.6f, 1f}, android.graphics.Shader.TileMode.CLAMP);

            // check path centrado en el origen (mismo trazo del icono 24x24, reescalado)
            float u = dens * 1.4f;
            checkPath.moveTo(-7f * u, 0f);
            checkPath.lineTo(-2f * u, 5f * u);
            checkPath.lineTo(7f * u, -5f * u);

            // Ring animator
            ringAnim = android.animation.ValueAnimator.ofFloat(0f, 1f);
            ringAnim.setDuration(2200);
            ringAnim.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            ringAnim.setInterpolator(new android.view.animation.LinearInterpolator());
            ringAnim.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(android.animation.ValueAnimator animation) {
                    ringTime = (float) animation.getAnimatedValue();
                    invalidate();
                }
            });
            ringAnim.start();

            // Badge animator
            badgeAnim = android.animation.ValueAnimator.ofFloat(0f, 1f);
            badgeAnim.setDuration(550);
            badgeAnim.setStartDelay(150);
            badgeAnim.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
            badgeAnim.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(android.animation.ValueAnimator animation) {
                    float t = (float) animation.getAnimatedValue();
                    // badge-pop keyframes: 0% scale0 rot-40 alpha0; 60% scale1.18 rot6 alpha1; 100% scale1 rot0 alpha1
                    if (t < 0.6f) {
                        float u = t / 0.6f;
                        badgeScale = 0f + (1.18f - 0f) * u;
                        badgeRotation = -40f + (6f + 40f) * u;
                        badgeAlpha = 0f + 1f * u;
                    } else {
                        float u = (t - 0.6f) / 0.4f;
                        badgeScale = 1.18f + (1f - 1.18f) * u;
                        badgeRotation = 6f + (0f - 6f) * u;
                        badgeAlpha = 1f;
                    }
                    invalidate();
                }
            });
            badgeAnim.start();

            // Check animator
            checkAnim = android.animation.ValueAnimator.ofFloat(0f, 1f);
            checkAnim.setDuration(500);
            checkAnim.setStartDelay(550);
            checkAnim.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
            checkAnim.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(android.animation.ValueAnimator animation) {
                    checkProgress = (float) animation.getAnimatedValue();
                    invalidate();
                }
            });
            checkAnim.start();
        }

        @Override
        protected void onDraw(android.graphics.Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            float cx = w / 2f;
            float cy = h / 2f;
            float dens = getResources().getDisplayMetrics().density;

            // Rings (3)
            for (int i = 0; i < 3; i++) {
                float delay = i * 0.7f / 2.2f;
                float phase = (ringTime - delay + 1f) % 1f;
                float scale = 0.55f + 0.8f * phase;
                float alpha;
                if (phase < 0.3f) {
                    alpha = 0.9f * (phase / 0.3f);
                } else {
                    alpha = 0.9f * (1f - phase) / 0.7f;
                }
                if (alpha < 0f) alpha = 0f;
                if (alpha > 1f) alpha = 1f;
                int a = (int) (alpha * 255f);
                ringPaint.setColor((successColor & 0x00FFFFFF) | (a << 24));
                float radius = (w / 2f) * scale;
                canvas.drawCircle(cx, cy, radius, ringPaint);
            }

            // Badge
            canvas.save();
            canvas.translate(cx, cy);
            canvas.rotate(badgeRotation);
            canvas.scale(badgeScale, badgeScale);
            float badgeR = 32f * dens;
            badgePaint.setShader(badgeGradient);
            badgePaint.setAlpha((int) (badgeAlpha * 255f));
            canvas.drawCircle(0, 0, badgeR, badgePaint);
            badgePaint.setShader(null);
            // outer stroke
            badgeStrokePaint.setAlpha((int) (badgeAlpha * 0x26));
            canvas.drawCircle(0, 0, badgeR + 4f * dens, badgeStrokePaint);
            // check
            checkPaint.setAlpha((int) (badgeAlpha * 255f));
            // dash offset
            float dashLen = 34f * dens;
            float dashOffset = dashLen * (1f - checkProgress);
            checkPaint.setPathEffect(new android.graphics.DashPathEffect(new float[]{dashLen, dashLen}, dashOffset));
            canvas.drawPath(checkPath, checkPaint);
            checkPaint.setPathEffect(null);
            canvas.restore();
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            if (ringAnim != null) ringAnim.cancel();
            if (badgeAnim != null) badgeAnim.cancel();
            if (checkAnim != null) checkAnim.cancel();
        }
    }

    // ==================== HELPERS ====================

    /**
     * Enlace a la seccion de la version en CHANGELOG.md. Si la seccion no existe
     * (por ejemplo, una compilacion nueva aun sin documentar), devuelve la pagina
     * de la release para no caer al inicio del archivo.
     */
    static String seccionChangelog(String tag) {
        String release = "https://github.com/kakycu/UnInvent/releases/tag/" + tag;
        if (tag == null || tag.trim().isEmpty()) {
            return "https://github.com/kakycu/UnInvent/releases";
        }
        // El build publica la seccion en la rama "changelog", sin tocar main.
        String texto = leer("https://raw.githubusercontent.com/kakycu/UnInvent/changelog/CHANGELOG.md");
        if (texto != null && texto.contains("## " + tag.trim())) {
            return "https://github.com/kakycu/UnInvent/blob/changelog/CHANGELOG.md#" + tag.trim();
        }
        return release;
    }

    private static String leer(String urlTexto) {
        HttpURLConnection conexion = null;
        try {
            URL url = new URL(urlTexto);
            conexion = (HttpURLConnection) url.openConnection();
            conexion.setRequestProperty("User-Agent", "UnInvent");
            conexion.setConnectTimeout(15000);
            conexion.setReadTimeout(15000);
            if (conexion.getResponseCode() != 200) {
                return null;
            }
            BufferedReader lector = new BufferedReader(new InputStreamReader(conexion.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String linea;
            while ((linea = lector.readLine()) != null) {
                sb.append(linea).append('\n');
            }
            lector.close();
            return sb.toString();
        } catch (Exception e) {
            return null;
        } finally {
            if (conexion != null) {
                conexion.disconnect();
            }
        }
    }

    private static View createBeatLoader(Activity activity) {
        int size = Ui.dp(activity, 100);
        FrameLayout container = new FrameLayout(activity);
        container.setLayoutParams(new FrameLayout.LayoutParams(size, size));

        // Ondas (3 anillos)
        for (int i = 0; i < 3; i++) {
            View ring = new View(activity);
            android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
            gd.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            gd.setStroke(Ui.dp(activity, 2), 0x803B82F6);
            gd.setColor(android.graphics.Color.TRANSPARENT);
            ring.setBackground(gd);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
            container.addView(ring, lp);

            android.animation.ObjectAnimator sx = android.animation.ObjectAnimator.ofFloat(ring, "scaleX", 0.55f, 1.45f);
            android.animation.ObjectAnimator sy = android.animation.ObjectAnimator.ofFloat(ring, "scaleY", 0.55f, 1.45f);
            android.animation.ObjectAnimator al = android.animation.ObjectAnimator.ofFloat(ring, "alpha", 0.9f, 0f);
            android.animation.AnimatorSet set = new android.animation.AnimatorSet();
            set.playTogether(sx, sy, al);
            set.setDuration(1200);
            set.setStartDelay(i * 400L);
            set.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
            sx.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            sy.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            al.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            sx.setRepeatMode(android.animation.ValueAnimator.RESTART);
        sy.setRepeatMode(android.animation.ValueAnimator.RESTART);
        al.setRepeatMode(android.animation.ValueAnimator.RESTART);
            set.start();
        }

        // Anillo base
        int baseSize = Ui.dp(activity, 84);
        View baseRing = new View(activity);
        android.graphics.drawable.GradientDrawable baseGd = new android.graphics.drawable.GradientDrawable();
        baseGd.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        baseGd.setStroke(Ui.dp(activity, 2), 0x333B82F6);
        baseGd.setColor(android.graphics.Color.TRANSPARENT);
        baseRing.setBackground(baseGd);
        FrameLayout.LayoutParams baseLp = new FrameLayout.LayoutParams(baseSize, baseSize);
        baseLp.gravity = Gravity.CENTER;
        container.addView(baseRing, baseLp);
        android.animation.ObjectAnimator baseSx = android.animation.ObjectAnimator.ofFloat(baseRing, "scaleX", 1f, 1.08f);
        android.animation.ObjectAnimator baseSy = android.animation.ObjectAnimator.ofFloat(baseRing, "scaleY", 1f, 1.08f);
        android.animation.ObjectAnimator baseAl = android.animation.ObjectAnimator.ofFloat(baseRing, "alpha", 0.35f, 0.6f);
        android.animation.AnimatorSet baseSet = new android.animation.AnimatorSet();
        baseSet.playTogether(baseSx, baseSy, baseAl);
        baseSet.setDuration(600);
        baseSet.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        baseSx.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        baseSy.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        baseAl.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        baseSx.setRepeatMode(android.animation.ValueAnimator.REVERSE);
        baseSy.setRepeatMode(android.animation.ValueAnimator.REVERSE);
        baseAl.setRepeatMode(android.animation.ValueAnimator.REVERSE);
        baseSet.start();

        // Orbita
        int orbitSize = Ui.dp(activity, 76);
        FrameLayout orbit = new FrameLayout(activity);
        android.graphics.drawable.GradientDrawable orbitGd = new android.graphics.drawable.GradientDrawable();
        orbitGd.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        orbitGd.setStroke(Ui.dp(activity, 2), 0x4D3B82F6, Ui.dp(activity, 8), Ui.dp(activity, 6));
        orbitGd.setColor(android.graphics.Color.TRANSPARENT);
        orbit.setBackground(orbitGd);
        FrameLayout.LayoutParams orbitLp = new FrameLayout.LayoutParams(orbitSize, orbitSize);
        orbitLp.gravity = Gravity.CENTER;
        container.addView(orbit, orbitLp);

        int dotSize = Ui.dp(activity, 9);
        View dot1 = new View(activity);
        android.graphics.drawable.GradientDrawable d1 = new android.graphics.drawable.GradientDrawable();
        d1.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        d1.setColor(0xFF93C5FD);
        dot1.setBackground(d1);
        FrameLayout.LayoutParams lp1 = new FrameLayout.LayoutParams(dotSize, dotSize);
        lp1.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        lp1.topMargin = Ui.dp(activity, -4);
        orbit.addView(dot1, lp1);

        View dot2 = new View(activity);
        android.graphics.drawable.GradientDrawable d2 = new android.graphics.drawable.GradientDrawable();
        d2.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        d2.setColor(0xFF3B82F6);
        dot2.setBackground(d2);
        FrameLayout.LayoutParams lp2 = new FrameLayout.LayoutParams(dotSize, dotSize);
        lp2.gravity = Gravity.BOTTOM | Gravity.START;
        lp2.leftMargin = Ui.dp(activity, 4);
        lp2.bottomMargin = Ui.dp(activity, 4);
        orbit.addView(dot2, lp2);

        View dot3 = new View(activity);
        android.graphics.drawable.GradientDrawable d3 = new android.graphics.drawable.GradientDrawable();
        d3.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        d3.setColor(0xFF2563EB);
        dot3.setBackground(d3);
        FrameLayout.LayoutParams lp3 = new FrameLayout.LayoutParams(dotSize, dotSize);
        lp3.gravity = Gravity.BOTTOM | Gravity.END;
        lp3.rightMargin = Ui.dp(activity, 4);
        lp3.bottomMargin = Ui.dp(activity, 4);
        orbit.addView(dot3, lp3);

        android.animation.ObjectAnimator orbitRot = android.animation.ObjectAnimator.ofFloat(orbit, "rotation", 0f, 360f);
        orbitRot.setDuration(2400);
        orbitRot.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        orbitRot.setInterpolator(new android.view.animation.LinearInterpolator());
        orbitRot.start();

        // Nucleo
        int coreSize = Ui.dp(activity, 48);
        FrameLayout core = new FrameLayout(activity);
        android.graphics.drawable.GradientDrawable coreBg = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF60A5FA, 0xFF2563EB});
        coreBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        core.setBackground(coreBg);
        FrameLayout.LayoutParams coreLp = new FrameLayout.LayoutParams(coreSize, coreSize);
        coreLp.gravity = Gravity.CENTER;
        container.addView(core, coreLp);

        TextView coreIcon = new TextView(activity);
        coreIcon.setText("\uf002");
        coreIcon.setTypeface(Ui.fa(activity));
        coreIcon.setTextColor(android.graphics.Color.WHITE);
        coreIcon.setTextSize(18);
        coreIcon.setGravity(Gravity.CENTER);
        core.addView(coreIcon, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        android.animation.ObjectAnimator coreSx = android.animation.ObjectAnimator.ofFloat(core, "scaleX", 1f, 1.22f, 0.95f, 1.1f, 1f);
        android.animation.ObjectAnimator coreSy = android.animation.ObjectAnimator.ofFloat(core, "scaleY", 1f, 1.22f, 0.95f, 1.1f, 1f);
        android.animation.AnimatorSet coreSet = new android.animation.AnimatorSet();
        coreSet.playTogether(coreSx, coreSy);
        coreSet.setDuration(600);
        coreSx.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        coreSy.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        coreSet.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        coreSet.start();

        // Badge
        int badgeSize = Ui.dp(activity, 40);
        FrameLayout badge = new FrameLayout(activity);
        android.graphics.drawable.GradientDrawable badgeBg = new android.graphics.drawable.GradientDrawable();
        badgeBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        badgeBg.setColor(0xFF1C1C2A);
        badgeBg.setStroke(Ui.dp(activity, 2), 0x733B82F6);
        badge.setBackground(badgeBg);
        FrameLayout.LayoutParams badgeLp = new FrameLayout.LayoutParams(badgeSize, badgeSize);
        badgeLp.gravity = Gravity.TOP | Gravity.END;
        container.addView(badge, badgeLp);

        TextView badgeIcon = new TextView(activity);
        badgeIcon.setText("\uf0ed");
        badgeIcon.setTypeface(Ui.fa(activity));
        badgeIcon.setTextColor(0xFF60A5FA);
        badgeIcon.setTextSize(16);
        badgeIcon.setGravity(Gravity.CENTER);
        badge.addView(badgeIcon, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        android.animation.ObjectAnimator badgeAnim = android.animation.ObjectAnimator.ofFloat(
                badge, "translationY", 0f, -Ui.dp(activity, 5), 0f);
        badgeAnim.setDuration(2200);
        badgeAnim.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        badgeAnim.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        badgeAnim.start();

        return container;
    }

    private static FrameLayout createCard(Activity activity) {
        FrameLayout card = new FrameLayout(activity);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{CARD_TOP, CARD_BOTTOM});
        bg.setCornerRadius(Ui.dp(activity, 28));
        card.setBackground(bg);
        // Borde sutil
        card.setPadding(0, 0, 0, 0);
        return card;
    }

    private static FrameLayout createBadge(Activity activity, String icon, int color) {
        FrameLayout badge = new FrameLayout(activity);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColors(new int[]{0xFF2A4A7A, 0xFF14263F});
        bg.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        bg.setGradientRadius(Ui.dp(activity, 36));
        bg.setStroke(Ui.dp(activity, 1), 0x594C8DFF);
        badge.setBackground(bg);
        badge.setElevation(Ui.dp(activity, 4));

        TextView iconText = new TextView(activity);
        iconText.setText(icon);
        iconText.setTextSize(28);
        iconText.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        badge.addView(iconText, lp);
        return badge;
    }

    private static GradientDrawable createRoundedDrawable(Activity activity, int bgColor, int borderColor, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(bgColor);
        gd.setCornerRadius(Ui.dp(activity, radiusDp));
        gd.setStroke(1, borderColor);
        return gd;
    }

    private static TextView createButton(Activity activity, String text, int bgStart, int bgEnd,
            int textColor, boolean isGradient) {
        TextView btn = new TextView(activity);
        btn.setTextSize(14);
        Ui.iconText(btn, Ui.faGlyphFor(text), text);
        btn.setTypeface(null, android.graphics.Typeface.BOLD);
        btn.setTextColor(textColor);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(Ui.dp(activity, 20), Ui.dp(activity, 13), Ui.dp(activity, 20), Ui.dp(activity, 13));
        if (isGradient) {
            GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[]{bgStart, bgEnd});
            gd.setCornerRadius(Ui.dp(activity, 60));
            gd.setStroke(1, 0x1AFFFFFF);
            btn.setBackground(new android.graphics.drawable.RippleDrawable(
                    android.content.res.ColorStateList.valueOf(0x33FFFFFF), gd, null));
        } else {
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.RECTANGLE);
            gd.setColor(bgStart);
            gd.setCornerRadius(Ui.dp(activity, 60));
            gd.setStroke(1, bgEnd);
            btn.setBackground(new android.graphics.drawable.RippleDrawable(
                    android.content.res.ColorStateList.valueOf(0x33FFFFFF), gd, null));
        }
        return btn;
    }

    private static String formatVersionBuild(String version, int build) {
        String v = version == null ? "" : version.trim();
        if (v.startsWith("v") || v.startsWith("V")) {
            v = v.substring(1).trim();
        }
        if (v.isEmpty()) {
            return "(Compil. " + build + ")";
        }
        return v + " (Compil. " + build + ")";
    }

    private static void addVersionRow(Activity activity, LinearLayout parent, String icon,
            String label, String value, boolean highlight) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lpRow = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        row.setPadding(0, Ui.dp(activity, 6), 0, Ui.dp(activity, 6));
        parent.addView(row, lpRow);

        // Separador superior (excepto primera fila)
        if (parent.getChildCount() > 1) {
            View sep = new View(activity);
            GradientDrawable sepBg = new GradientDrawable();
            sepBg.setColor(0x0DFFFFFF);
            sep.setBackground(sepBg);
            LinearLayout.LayoutParams lpSep = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 1);
            // Insertar separador antes de la fila
            parent.addView(sep, parent.getChildCount() - 1, lpSep);
        }

        TextView iconView = new TextView(activity);
        iconView.setText(icon);
        iconView.setTextSize(14);
        iconView.setTextColor(ACCENT);
        iconView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpIcon = new LinearLayout.LayoutParams(
                Ui.dp(activity, 16), ViewGroup.LayoutParams.WRAP_CONTENT);
        lpIcon.rightMargin = Ui.dp(activity, 8);
        row.addView(iconView, lpIcon);

        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(14);
        labelView.setTextColor(TEXT_DIM);
        LinearLayout.LayoutParams lpLabel = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(labelView, lpLabel);

        TextView valueView = new TextView(activity);
        valueView.setText(value);
        valueView.setTextSize(14);
        valueView.setTypeface(null, android.graphics.Typeface.BOLD);
        valueView.setTextColor(highlight ? ACCENT_LIGHT : 0xFFE6EEF9);
        if (highlight) {
            valueView.setShadowLayer(10, 0, 0, ACCENT);
        }
        row.addView(valueView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private static android.graphics.drawable.Drawable createProgressDrawable(Activity activity) {
        // ClipDrawable con gradiente
        GradientDrawable fill = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{0xFF2A6DF4, 0xFF6AA1FF});
        fill.setCornerRadius(Ui.dp(activity, 60));
        android.graphics.drawable.ClipDrawable clip = new android.graphics.drawable.ClipDrawable(
                fill, Gravity.LEFT, android.graphics.drawable.ClipDrawable.HORIZONTAL);
        return clip;
    }

    /** Numero de compilacion real del APK instalado. */
    public static int installedBuild(Context context) {
        if (BuildConfig.APP_BUILD > 0) {
            return BuildConfig.APP_BUILD;
        }
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_BUILD, 0);
    }

    /** Quita las marcas de Markdown de GitHub y deja el texto limpio. */
    private static String limpiarNota(String linea) {
        if (linea == null) return "";
        String s = linea.trim();
        s = s.replace("**", "").replace("__", "").replace("`", "");
        s = s.replaceAll("^[#>*\\-\\s]+", "");
        s = s.replaceAll("(?i)\\s+by\\s+@\\S+\\s+in\\s+https?://\\S+", "");
        s = s.replaceAll("(?i)\\s+by\\s+@\\S+", "");
        s = s.replaceAll("(?i)\\s+in\\s+https?://\\S+", "");
        s = s.replaceAll("@([A-Za-z0-9_\\-]+)", "$1");
        s = s.replaceAll("https?://\\S+", "");
        s = s.replaceAll("\\s{2,}", " ").trim();
        String baja = s.toLowerCase(java.util.Locale.US);
        if (s.isEmpty()
                || baja.equals("what's changed") || baja.equals("whats changed")
                || baja.equals("new contributors") || baja.equals("contributors")
                || baja.equals("full changelog") || baja.equals("changelog")
                || baja.contains("made their first contribution")) {
            return "";
        }
        return s;
    }

    private static void abrirEnlace(Activity activity, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            activity.startActivity(intent);
        } catch (Exception e) {
            Ui.toast(activity, "No se pudo abrir el navegador.");
        }
    }

    private static String parseVersionName(String name, String fallback) {
        if (name != null) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("v?([0-9]+[.][0-9]+(?:[.][0-9]+)?)").matcher(name);
            if (m.find()) return m.group(1);
        }
        if (fallback != null) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("v?([0-9]+[.][0-9]+(?:[.][0-9]+)?)").matcher(fallback);
            if (m.find()) return m.group(1);
        }
        return null;
    }

    private static int parseBuild(String tag) {
        Matcher matcher = Pattern.compile("(\\d+)(?!.*\\d)").matcher(tag == null ? "" : tag);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (Exception ignored) {
            }
        }
        return 0;
    }

    // ==================== CUSTOM VIEW: DOUBLE RING LOADER ====================

    private static class DoubleRingLoader extends View {
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ring2Paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint corePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint coreGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint badgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint badgeBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float angle = 0f;
        private float angle2 = 0f;
        private float coreScale = 1f;
        private float badgeY = 0f;
        private android.animation.ValueAnimator spinAnim;
        private android.animation.ValueAnimator spin2Anim;
        private android.animation.ValueAnimator pulseAnim;
        private android.animation.ValueAnimator floatAnim;

        DoubleRingLoader(Context context) {
            super(context);
            ringPaint.setStyle(Paint.Style.STROKE);
            ringPaint.setStrokeWidth(Ui.dp((Activity) context, 2) * ((Activity) context).getResources().getDisplayMetrics().density / ((Activity) context).getResources().getDisplayMetrics().density);
            // fix: use dp properly
            float dens = context.getResources().getDisplayMetrics().density;
            ringPaint.setStrokeWidth(2f * dens);
            ringPaint.setColor(RING_COLOR);
            ringPaint.setStrokeCap(Paint.Cap.ROUND);

            ring2Paint.setStyle(Paint.Style.STROKE);
            ring2Paint.setStrokeWidth(2f * dens);
            ring2Paint.setColor(0x1A4C8DFF);
            ring2Paint.setStrokeCap(Paint.Cap.ROUND);

            corePaint.setStyle(Paint.Style.FILL);
            coreGlowPaint.setStyle(Paint.Style.FILL);

            badgePaint.setStyle(Paint.Style.FILL);
            badgePaint.setColor(0xFF1B232E);
            badgeBorderPaint.setStyle(Paint.Style.STROKE);
            badgeBorderPaint.setStrokeWidth(2f * dens);
            badgeBorderPaint.setColor(0xFF2A3A4E);

            // Ring 1 (outer, clockwise)
            spinAnim = android.animation.ValueAnimator.ofFloat(0f, 360f);
            spinAnim.setDuration(1600);
            spinAnim.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            spinAnim.setInterpolator(new LinearInterpolator());
            spinAnim.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(android.animation.ValueAnimator animation) {
                    angle = (float) animation.getAnimatedValue();
                    invalidate();
                }
            });
            spinAnim.start();

            // Ring 2 (inner, counter-clockwise)
            spin2Anim = android.animation.ValueAnimator.ofFloat(360f, 0f);
            spin2Anim.setDuration(1100);
            spin2Anim.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            spin2Anim.setInterpolator(new LinearInterpolator());
            spin2Anim.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(android.animation.ValueAnimator animation) {
                    angle2 = (float) animation.getAnimatedValue();
                    invalidate();
                }
            });
            spin2Anim.start();

            // Core pulse
            pulseAnim = android.animation.ValueAnimator.ofFloat(1f, 1.15f);
            pulseAnim.setDuration(1800);
            pulseAnim.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            pulseAnim.setRepeatMode(android.animation.ValueAnimator.REVERSE);
            pulseAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            pulseAnim.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(android.animation.ValueAnimator animation) {
                    coreScale = (float) animation.getAnimatedValue();
                    invalidate();
                }
            });
            pulseAnim.start();

            // Badge float
            floatAnim = android.animation.ValueAnimator.ofFloat(0f, -5f);
            floatAnim.setDuration(2200);
            floatAnim.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            floatAnim.setRepeatMode(android.animation.ValueAnimator.REVERSE);
            floatAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            floatAnim.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(android.animation.ValueAnimator animation) {
                    badgeY = (float) animation.getAnimatedValue();
                    invalidate();
                }
            });
            floatAnim.start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            float cx = w / 2f;
            float cy = h / 2f;
            float dens = getResources().getDisplayMetrics().density;
            float outerR = (w / 2f) - (2f * dens);
            float innerR = outerR - (12f * dens);

            // Ring 1 (outer)
            canvas.save();
            canvas.rotate(angle, cx, cy);
            RectF outerRect = new RectF(cx - outerR, cy - outerR, cx + outerR, cy + outerR);
            // Track
            ringPaint.setColor(RING_COLOR);
            ringPaint.setStrokeWidth(2f * dens);
            canvas.drawArc(outerRect, 0, 360, false, ringPaint);
            // Arc (top + right)
            ringPaint.setColor(ACCENT);
            ringPaint.setStrokeWidth(2f * dens);
            canvas.drawArc(outerRect, -90, 90, false, ringPaint);
            ringPaint.setColor(ACCENT_LIGHT);
            canvas.drawArc(outerRect, 0, 90, false, ringPaint);
            canvas.restore();

            // Ring 2 (inner, counter-clockwise)
            canvas.save();
            canvas.rotate(angle2, cx, cy);
            RectF innerRect = new RectF(cx - innerR, cy - innerR, cx + innerR, cy + innerR);
            ring2Paint.setColor(0x1A4C8DFF);
            ring2Paint.setStrokeWidth(2f * dens);
            canvas.drawArc(innerRect, 0, 360, false, ring2Paint);
            ring2Paint.setColor(0xFF7EB0FF);
            canvas.drawArc(innerRect, 90, 90, false, ring2Paint);
            ring2Paint.setColor(ACCENT);
            canvas.drawArc(innerRect, 180, 90, false, ring2Paint);
            canvas.restore();

            // Core glow
            float coreR = 9f * dens * coreScale;
            RadialGradient glow = new RadialGradient(cx, cy, coreR * 2.5f,
                    new int[]{0x804C8DFF, 0x404C8DFF, 0x004C8DFF},
                    new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
            coreGlowPaint.setShader(glow);
            canvas.drawCircle(cx, cy, coreR * 2.5f, coreGlowPaint);

            // Core
            RadialGradient coreGrad = new RadialGradient(cx - coreR * 0.3f, cy - coreR * 0.3f, coreR,
                    new int[]{CORE_LIGHT, CORE_DARK}, new float[]{0f, 1f}, Shader.TileMode.CLAMP);
            corePaint.setShader(coreGrad);
            canvas.drawCircle(cx, cy, coreR, corePaint);

            // Badge (top-right, floating)
            float badgeX = cx + outerR - (15f * dens);
            float badgeYpos = cy - outerR + (6f * dens) + badgeY;
            float badgeR = 15f * dens;
            // Badge bg
            badgePaint.setColor(0xFF1B232E);
            canvas.drawCircle(badgeX, badgeYpos, badgeR, badgePaint);
            // Badge border
            canvas.drawCircle(badgeX, badgeYpos, badgeR, badgeBorderPaint);
            // Badge icon (cloud arrow down) - draw as text
            Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            textPaint.setColor(ACCENT_LIGHT);
            textPaint.setTextSize(10f * dens);
            textPaint.setTextAlign(Paint.Align.CENTER);
            // Draw a simple arrow icon
            canvas.drawText("☁", badgeX, badgeYpos + (4f * dens), textPaint);
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            if (spinAnim != null) spinAnim.cancel();
            if (spin2Anim != null) spin2Anim.cancel();
            if (pulseAnim != null) pulseAnim.cancel();
            if (floatAnim != null) floatAnim.cancel();
}
}
}
