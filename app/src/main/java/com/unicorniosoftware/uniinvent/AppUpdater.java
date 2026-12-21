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
    public static final int CURRENT_BUILD = 38;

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

    private AppUpdater() {
    }

    // ==================== MODAL 1: BUSCAR ACTUALIZACIONES ====================

    public static void check(final Activity activity) {
        if (!isConnected(activity)) {
            showNoConnectionConfirm(activity);
            return;
        }
        // Crear el modal nativo con diseño HTML
        final FrameLayout card = createCard(activity);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = Ui.dp(activity, 34);
        content.setPadding(pad, Ui.dp(activity, 34), pad, Ui.dp(activity, 30));
        card.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Título con icono
        TextView title = new TextView(activity);
        title.setText("🔄  Actualizaciones");
        title.setTextSize(24);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setTextColor(TEXT_PRIMARY);
        title.setGravity(Gravity.CENTER);
        title.setLetterSpacing(-0.02f);
        LinearLayout.LayoutParams lpTitle = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpTitle.bottomMargin = Ui.dp(activity, 10);
        content.addView(title, lpTitle);

        // Mensaje
        TextView msg = new TextView(activity);
        msg.setText("Buscando actualizaciones...");
        msg.setTextSize(15);
        msg.setTextColor(TEXT_SECONDARY);
        msg.setGravity(Gravity.CENTER);
        msg.setLineSpacing(0, 1.5f);
        LinearLayout.LayoutParams lpMsg = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpMsg.bottomMargin = Ui.dp(activity, 30);
        lpMsg.leftMargin = Ui.dp(activity, 4);
        lpMsg.rightMargin = Ui.dp(activity, 4);
        content.addView(msg, lpMsg);

        // Loader (doble anillo + core + badge)
        DoubleRingLoader loader = new DoubleRingLoader(activity);
        LinearLayout.LayoutParams lpLoader = new LinearLayout.LayoutParams(
                Ui.dp(activity, 80), Ui.dp(activity, 80));
        lpLoader.bottomMargin = Ui.dp(activity, 30);
        content.addView(loader, lpLoader);

        // Botón Cerrar
        TextView btnClose = createButton(activity, "☑️  Cerrar", BTN_SECONDARY_BG,
                BTN_SECONDARY_BORDER, TEXT_PRIMARY, false);
        LinearLayout.LayoutParams lpBtn = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        content.addView(btnClose, lpBtn);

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
                    String apkUrl = null;
                    long apkSize = 0;
                    JSONArray assets = json.optJSONArray("assets");
                    if (assets != null) {
                        for (int i = 0; i < assets.length(); i++) {
                            JSONObject asset = assets.getJSONObject(i);
                            String name = asset.optString("name", "");
                            if (name.toLowerCase().endsWith(".apk")) {
                                if (name.toLowerCase().contains("uninvent")) {
                                    apkUrl = asset.optString("browser_download_url", null);
                                    apkSize = asset.optLong("size", 0);
                                    break;
                                }
                                if (apkUrl == null) {
                                    apkUrl = asset.optString("browser_download_url", null);
                                    apkSize = asset.optLong("size", 0);
                                }
                            }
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
                                showUpToDateDialog(activity, tag, remoteBuild, installed);
                                return;
                            }
                            if (finalApkUrl == null) {
                                Ui.toast(activity, "No se encontro un APK para descargar.");
                                return;
                            }
                            showNewVersionDialog(activity, tag, remoteBuild, installed, finalApkUrl, finalApkSize, finalNotes, finalCambios, prefs);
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

    private static void showUpToDateDialog(Activity activity, String tag, int remoteBuild, int installed) {
        FrameLayout card = createCard(activity);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = Ui.dp(activity, 34);
        content.setPadding(pad, Ui.dp(activity, 34), pad, Ui.dp(activity, 30));
        card.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Badge circular con check
        FrameLayout badge = createBadge(activity, "✅", GREEN);
        LinearLayout.LayoutParams lpBadge = new LinearLayout.LayoutParams(
                Ui.dp(activity, 72), Ui.dp(activity, 72));
        lpBadge.bottomMargin = Ui.dp(activity, 18);
        content.addView(badge, lpBadge);

        // Título
        TextView title = new TextView(activity);
        title.setText("¡Todo actualizado!");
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
        msg.setText("Tu versión de UnInvent® está actualizada.");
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

        String versionInstalada = License.version(activity) + " (Compilación " + installed + ")";
        addVersionRow(activity, versionCard, "📦", "Versión instalada", versionInstalada, false);
        addVersionRow(activity, versionCard, "🔄", "Versión en repositorio", versionInstalada, true);

        // Botón Cerrar
        TextView btnClose = createButton(activity, "☑️  Cerrar", BTN_SECONDARY_BG,
                BTN_SECONDARY_BORDER, TEXT_PRIMARY, false);
        LinearLayout.LayoutParams lpBtn = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        content.addView(btnClose, lpBtn);

        final AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(card)
                .setCancelable(true)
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
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try { dialog.dismiss(); } catch (Exception ignored) {}
            }
        });
    }

    // ==================== MODAL 3: NUEVA VERSION ====================

    private static void showNewVersionDialog(final Activity activity, final String tag, final int remoteBuild,
            final int installed, final String apkUrl, final long apkSize, final String notes,
            final String changelogUrl, final SharedPreferences prefs) {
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

        addVersionRow(activity, versionCard, "🔀", "Versión actual",
                License.version(activity) + " (Compilación " + installed + ")", false);
        addVersionRow(activity, versionCard, "⬆️", "Nueva versión",
                License.version(activity) + " (Compilación " + remoteBuild + ")", true);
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

        TextView btnLater = createButton(activity, "⏰  Más tarde", BTN_SECONDARY_BG,
                BTN_SECONDARY_BORDER, 0xFFC3CFDD, false);
        LinearLayout.LayoutParams lpLater = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpLater.rightMargin = Ui.dp(activity, 6);
        actions.addView(btnLater, lpLater);

        TextView btnUpdate = createButton(activity, "⬇️  Actualizar", BTN_PRIMARY_START,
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
                startDownload(activity, apkUrl, tag, remoteBuild, prefs);
            }
        });
    }

    // ==================== MODAL 4: DESCARGANDO ====================

    private static void startDownload(final Activity activity, final String apkUrl, final String tag,
            final int remoteBuild, final SharedPreferences prefs) {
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
        TextView btnCancel = createButton(activity, "❌  Cancelar descarga", BTN_CANCEL_BG,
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
                        promptInstall(activity, fileUri, remoteBuild, prefs);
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

    private static void promptInstall(final Activity activity, final Uri fileUri, final int remoteBuild,
            final SharedPreferences prefs) {
        if (fileUri == null) {
            Ui.toast(activity, "No se pudo obtener el archivo descargado.");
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

        // Badge con check
        FrameLayout badge = createBadge(activity, "📥", GREEN);
        LinearLayout.LayoutParams lpBadge = new LinearLayout.LayoutParams(
                Ui.dp(activity, 72), Ui.dp(activity, 72));
        lpBadge.bottomMargin = Ui.dp(activity, 18);
        content.addView(badge, lpBadge);

        // Título
        TextView title = new TextView(activity);
        title.setText("Descarga completa");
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
        msg.setText("¿Deseas instalar la nueva versión ahora?");
        msg.setTextSize(15);
        msg.setTextColor(TEXT_SECONDARY);
        msg.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpMsg = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpMsg.bottomMargin = Ui.dp(activity, 24);
        content.addView(msg, lpMsg);

        // Botones
        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpActions = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        content.addView(actions, lpActions);

        TextView btnLater = createButton(activity, "⏰  Más tarde", BTN_SECONDARY_BG,
                BTN_SECONDARY_BORDER, 0xFFC3CFDD, false);
        LinearLayout.LayoutParams lpLater = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpLater.rightMargin = Ui.dp(activity, 6);
        actions.addView(btnLater, lpLater);

        TextView btnInstall = createButton(activity, "📥  Instalar", BTN_PRIMARY_START,
                BTN_PRIMARY_END, Color.WHITE, true);
        LinearLayout.LayoutParams lpInstall = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpInstall.leftMargin = Ui.dp(activity, 6);
        actions.addView(btnInstall, lpInstall);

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

        btnLater.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try { dialog.dismiss(); } catch (Exception ignored) {}
            }
        });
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
        btn.setText(text);
        btn.setTextSize(14);
        btn.setTypeface(null, android.graphics.Typeface.BOLD);
        btn.setTextColor(textColor);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(Ui.dp(activity, 20), Ui.dp(activity, 13), Ui.dp(activity, 20), Ui.dp(activity, 13));
        if (isGradient) {
            GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[]{bgStart, bgEnd});
            gd.setCornerRadius(Ui.dp(activity, 60));
            gd.setStroke(1, 0x1AFFFFFF);
            btn.setBackground(gd);
        } else {
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.RECTANGLE);
            gd.setColor(bgStart);
            gd.setCornerRadius(Ui.dp(activity, 60));
            gd.setStroke(1, bgEnd);
            btn.setBackground(gd);
        }
        return btn;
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
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_BUILD, CURRENT_BUILD);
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
