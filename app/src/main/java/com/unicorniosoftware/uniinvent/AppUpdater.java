package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.provider.Settings;
import android.net.Uri;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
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
    public static final int CURRENT_BUILD = 6;

    private AppUpdater() {
    }

    public static void check(final Activity activity) {
        LinearLayout checkingLayout = new LinearLayout(activity);
        checkingLayout.setOrientation(LinearLayout.VERTICAL);
        int cpad = Ui.dp(activity, 20);
        checkingLayout.setPadding(cpad, cpad, cpad, cpad);
        TextView checkingTitle = new TextView(activity);
        checkingTitle.setText("🔄  Actualizaciones");
        checkingTitle.setTextSize(18);
        checkingTitle.setPadding(0, 0, 0, Ui.dp(activity, 8));
        checkingLayout.addView(checkingTitle);
        TextView checkingMsg = new TextView(activity);
        checkingMsg.setText("Verificando si existen Actualizaciones...");
        checkingMsg.setPadding(0, 0, 0, Ui.dp(activity, 12));
        checkingLayout.addView(checkingMsg);
        ProgressBar checkingSpinner = new ProgressBar(activity);
        checkingSpinner.setIndeterminate(true);
        checkingLayout.addView(checkingSpinner);
        final AlertDialog checking = new AlertDialog.Builder(activity)
                .setView(checkingLayout)
                .setCancelable(false)
                .create();
        checking.show();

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
                    final SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                    final int installed = prefs.getInt(KEY_BUILD, CURRENT_BUILD);
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try { checking.dismiss(); } catch (Exception ignored) {}
                            if (remoteBuild <= installed) {
                                String message = "La aplicacion esta actualizada.\n\n"
                                        + "Version instalada: " + License.version(activity) + " (Compilacion " + installed + ")\n"
                                        + "Version en repositorio: " + tag + " (Compilacion " + remoteBuild + ")";
                                new AlertDialog.Builder(activity)
                                        .setTitle("✅  Estas al dia")
                                        .setMessage(message)
                                        .setPositiveButton("✖️  Cerrar", null)
                                        .show();
                                return;
                            }
                            if (finalApkUrl == null) {
                                Ui.toast(activity, "No se encontro un APK para descargar.");
                                return;
                            }
                            String message = "Hay una actualizacion lista para instalar.\n\n"
                                    + "Version actual: " + License.version(activity) + " (Compilacion " + installed + ")\n"
                                    + "Nueva version: " + tag + " (Compilacion " + remoteBuild + ")\n"
                                    + "Tamano: " + (finalApkSize > 0 ? (finalApkSize / (1024 * 1024)) + " MB" : "-");
                            if (finalNotes.trim().length() > 0) {
                                message = message + "\n\nNovedades:\n" + finalNotes.trim();
                            }
                            new AlertDialog.Builder(activity)
                                    .setTitle("🚀  Nueva version disponible")
                                    .setMessage(message)
                                    .setNegativeButton("⏰  Mas tarde", null)
                                    .setPositiveButton("⬇️  Actualizar", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialogInterface, int i) {
                                            startDownload(activity, finalApkUrl, tag, remoteBuild, prefs);
                                        }
                                    })
                                    .show();
                        }
                    });
                } catch (Exception e) {
                    final String msg = e.getMessage();
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try { checking.dismiss(); } catch (Exception ignored) {}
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

    private static void startDownload(final Activity activity, final String apkUrl, final String tag, final int remoteBuild, final SharedPreferences prefs) {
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

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.dp(activity, 16);
        layout.setPadding(pad, pad, pad, pad);
        TextView title = new TextView(activity);
        title.setText("☁️  Descargando actualizacion");
        title.setTextSize(18);
        title.setPadding(0, 0, 0, Ui.dp(activity, 8));
        layout.addView(title);
        TextView subtitle = new TextView(activity);
        subtitle.setText("La actualizacion se esta descargando. No cierres esta ventana. Version: " + tag + " (Compilacion " + remoteBuild + ")");
        subtitle.setPadding(0, 0, 0, Ui.dp(activity, 12));
        layout.addView(subtitle);
        ProgressBar progress = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgress(0);
        layout.addView(progress);
        TextView percent = new TextView(activity);
        percent.setText("0%");
        percent.setPadding(0, Ui.dp(activity, 8), 0, Ui.dp(activity, 8));
        layout.addView(percent);

        final AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(layout)
                .setCancelable(false)
                .setNegativeButton("❌  Cancelar descarga", null)
                .create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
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
                        percent.setText(pct + "%");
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

    private static void promptInstall(final Activity activity, final Uri fileUri, final int remoteBuild, final SharedPreferences prefs) {
        if (fileUri == null) {
            Ui.toast(activity, "No se pudo obtener el archivo descargado.");
            return;
        }
        Ui.builder(activity)
                .setTitle("✅  Descarga completa")
                .setMessage("Deseas instalar la nueva version ahora?")
                .setPositiveButton("📥  Instalar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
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
                    }
                })
                .setNegativeButton("⏰  Mas tarde", null)
                .show();
    }
}
