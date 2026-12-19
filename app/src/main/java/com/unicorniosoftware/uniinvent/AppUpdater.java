package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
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
        final AlertDialog.Builder verifyingBuilder = new AlertDialog.Builder(activity);
        final WebView verifyingWebView = new WebView(activity);
        verifyingWebView.getSettings().setJavaScriptEnabled(true);
        verifyingWebView.getSettings().setDomStorageEnabled(true);
        final boolean[] verifyingClosed = {false};
        verifyingWebView.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void onClose() {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        verifyingClosed[0] = true;
                    }
                });
            }
        }, "Android");
        verifyingWebView.setWebViewClient(new WebViewClient());
        verifyingWebView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onJsAlert(WebView view, String url, String message, android.webkit.JsResult result) {
                result.confirm();
                return true;
            }
        });
        verifyingWebView.loadDataWithBaseURL("https://cdnjs.cloudflare.com", HTML_CHECKING, "text/html", "UTF-8", null);
        final AlertDialog verifyingDialog = verifyingBuilder.setView(verifyingWebView).setCancelable(false).create();
        if (verifyingDialog.getWindow() != null) {
            verifyingDialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        }
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                verifyingDialog.show();
                verifyingWebView.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 600));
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
                    final SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                    final int installed = prefs.getInt(KEY_BUILD, CURRENT_BUILD);
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try { verifyingDialog.dismiss(); } catch (Exception ignored) {}
                            if (remoteBuild <= installed) {
                                String html = HTML_UP_TO_DATE
                                        .replace("__INSTALLED__", License.version(activity) + " (Compilacion " + installed + ")")
                                        .replace("__REPO__", tag + " (Compilacion " + remoteBuild + ")");
                                showWebViewDialog(activity, html);
                                return;
                            }
                            if (finalApkUrl == null) {
                                Ui.toast(activity, "No se encontro un APK para descargar.");
                                return;
                            }
                            final String newVersionHtml = HTML_NEW_VERSION
                                    .replace("__INSTALLED__", License.version(activity) + " (Compilacion " + installed + ")")
                                    .replace("__NEW__", tag + " (Compilacion " + remoteBuild + ")")
                                    .replace("__SIZE__", finalApkSize > 0 ? (finalApkSize / (1024 * 1024)) + " MB" : "-")
                                    .replace("__NOTES__", finalNotes.trim().length() > 0 ? finalNotes.trim() : "Mejoras y correcciones.");
                            final AlertDialog newVersionDialog = new AlertDialog.Builder(activity).setCancelable(false).create();
                            final WebView nvWebView = new WebView(activity);
                            nvWebView.getSettings().setJavaScriptEnabled(true);
                            nvWebView.getSettings().setDomStorageEnabled(true);
                            nvWebView.addJavascriptInterface(new Object() {
                                @JavascriptInterface
                                public void onLater() {
                                    activity.runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            try { newVersionDialog.dismiss(); } catch (Exception ignored) {}
                                        }
                                    });
                                }
                                @JavascriptInterface
                                public void onUpdate() {
                                    activity.runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            try { newVersionDialog.dismiss(); } catch (Exception ignored) {}
                                            startDownload(activity, finalApkUrl, tag, remoteBuild, prefs);
                                        }
                                    });
                                }
                            }, "Android");
                            nvWebView.setWebChromeClient(new WebChromeClient() {
                                @Override
                                public boolean onJsAlert(WebView view, String url, String message, android.webkit.JsResult result) {
                                    result.confirm();
                                    return true;
                                }
                            });
                            nvWebView.setWebViewClient(new WebViewClient());
                            nvWebView.loadDataWithBaseURL("https://cdnjs.cloudflare.com", newVersionHtml, "text/html", "UTF-8", null);
                            newVersionDialog.setView(nvWebView);
                            if (newVersionDialog.getWindow() != null) {
                                newVersionDialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
                            }
                            newVersionDialog.show();
                            nvWebView.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 700));
                        }
                    });
                } catch (Exception e) {
                    final String msg = e.getMessage();
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try { verifyingDialog.dismiss(); } catch (Exception ignored) {}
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

    private static void showWebViewDialog(Activity activity, String html) {
        final AlertDialog dialog = new AlertDialog.Builder(activity).setCancelable(true).create();
        final WebView webView = new WebView(activity);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void onClose() {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try { dialog.dismiss(); } catch (Exception ignored) {}
                    }
                });
            }
        }, "Android");
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onJsAlert(WebView view, String url, String message, android.webkit.JsResult result) {
                result.confirm();
                return true;
            }
        });
        webView.loadDataWithBaseURL("https://cdnjs.cloudflare.com", html, "text/html", "UTF-8", null);
        dialog.setView(webView);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        }
        dialog.show();
        webView.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 600));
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

        final AlertDialog dialog = new AlertDialog.Builder(activity).setCancelable(false).create();
        final WebView webView = new WebView(activity);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        final boolean[] cancelled = {false};
        webView.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void onCancel() {
                cancelled[0] = true;
                dm.remove(downloadId);
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try { dialog.dismiss(); } catch (Exception ignored) {}
                        Ui.toast(activity, "Descarga cancelada.");
                    }
                });
            }
        }, "Android");
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onJsAlert(WebView view, String url, String message, android.webkit.JsResult result) {
                result.confirm();
                return true;
            }
        });
        String html = HTML_DOWNLOADING.replace("__TAG__", tag + " (Compilacion " + remoteBuild + ")");
        webView.loadDataWithBaseURL("https://cdnjs.cloudflare.com", html, "text/html", "UTF-8", null);
        dialog.setView(webView);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        }
        dialog.show();
        webView.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 700));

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
                        final int finalPct = pct;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                webView.evaluateJavascript("document.querySelector('.progress-fill').style.width='" + finalPct + "%'; document.querySelector('.percent').textContent='" + finalPct + "%';", null);
                            }
                        });
                    }
                    if (status == DownloadManager.STATUS_SUCCESSFUL) {
                        cursor.close();
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                try { dialog.dismiss(); } catch (Exception ignored) {}
                            }
                        });
                        Uri fileUri = dm.getUriForDownloadedFile(downloadId);
                        promptInstall(activity, fileUri, remoteBuild, prefs);
                        return;
                    }
                    if (status == DownloadManager.STATUS_FAILED) {
                        cursor.close();
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                try { dialog.dismiss(); } catch (Exception ignored) {}
                            }
                        });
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
                .setTitle("Descarga completa")
                .setMessage("Deseas instalar la nueva version ahora?")
                .setPositiveButton("Instalar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !activity.getPackageManager().canRequestPackageInstalls()) {
                            Intent settingsIntent = new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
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
                .setNegativeButton("Mas tarde", null)
                .show();
    }

    private static final String HTML_CHECKING = "<!DOCTYPE html><html><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width,initial-scale=1.0'><link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css'><style>*{margin:0;padding:0;box-sizing:border-box}body{background:radial-gradient(circle at 20% 20%,#1a2330 0%,#0b1118 80%);min-height:100vh;display:flex;justify-content:center;align-items:center;font-family:system-ui,-apple-system,'Segoe UI',Roboto,sans-serif;padding:16px;margin:0}.modal{background:linear-gradient(160deg,#1b232e 0%,#121821 100%);width:100%;max-width:420px;border-radius:28px;padding:34px 28px 30px;box-shadow:0 30px 60px -15px rgba(0,0,0,.85),0 0 0 1px rgba(255,255,255,.06);text-align:center;animation:modalPop .3s cubic-bezier(.2,.9,.3,1.1)}.modal-title{font-size:1.55rem;font-weight:600;color:#f0f6fc;margin-bottom:10px;display:flex;align-items:center;justify-content:center;gap:10px}.modal-title i{color:#4c8dff;font-size:1.5rem;animation:pulseIcon 2s ease-in-out infinite}.update-message{font-size:.98rem;color:#a7b4c2;margin-bottom:30px;line-height:1.5}.loader-container{display:flex;justify-content:center;align-items:center;margin-bottom:30px;height:96px}.loader{position:relative;width:80px;height:80px;display:flex;justify-content:center;align-items:center}.loader-ring{position:absolute;inset:0;border-radius:50%;border:2px solid rgba(76,141,255,.15);border-top-color:#4c8dff;border-right-color:#6aa1ff;animation:spin 1.6s linear infinite}.loader-ring2{position:absolute;inset:12px;border-radius:50%;border:2px solid rgba(76,141,255,.1);border-bottom-color:#7eb0ff;border-left-color:#4c8dff;animation:spinReverse 1.1s linear infinite}.loader-core{width:18px;height:18px;border-radius:50%;background:radial-gradient(circle,#8bb4ff 0%,#3f7fff 100%);box-shadow:0 0 15px rgba(76,141,255,.8);animation:corePulse 1.8s ease-in-out infinite;position:relative;z-index:2}.loader-core i{position:absolute;inset:0;display:flex;align-items:center;justify-content:center;font-size:.65rem;color:#fff;opacity:.85}.loader-badge{position:absolute;top:-6px;right:-6px;background:#1b232e;border:2px solid #2a3a4e;width:30px;height:30px;border-radius:50%;display:flex;align-items:center;justify-content:center;color:#6aa1ff;font-size:.75rem;animation:floatBadge 2.2s ease-in-out infinite;z-index:3}.modal-close{background:#1e2938;border:1px solid #2d3d52;border-radius:60px;padding:13px 26px;font-size:.95rem;font-weight:500;color:#e6eef9;cursor:pointer;width:100%;display:flex;align-items:center;justify-content:center;gap:10px}@keyframes spin{0%{transform:rotate(0)}100%{transform:rotate(360deg)}}@keyframes spinReverse{0%{transform:rotate(360deg)}100%{transform:rotate(0)}}@keyframes corePulse{0%,100%{transform:scale(1)}50%{transform:scale(1.15)}}@keyframes pulseIcon{0%,100%{opacity:1}50%{opacity:.8}}@keyframes floatBadge{0%,100%{transform:translateY(0)}50%{transform:translateY(-5px)}}@keyframes fadeIn{from{opacity:0}to{opacity:1}}@keyframes modalPop{0%{transform:scale(.92);opacity:0}100%{transform:scale(1);opacity:1}}</style></head><body><div class='modal'><h2 class='modal-title'><i class='fa-solid fa-arrows-rotate'></i>Actualizaciones</h2><p class='update-message'>Verificando si existen Actualizaciones...</p><div class='loader-container'><div class='loader'><div class='loader-ring'></div><div class='loader-ring2'></div><div class='loader-core'><i class='fa-solid fa-magnifying-glass'></i></div><div class='loader-badge'><i class='fa-solid fa-cloud-arrow-down'></i></div></div></div><button class='modal-close' onclick='Android.onClose()'><i class='fa-solid fa-check'></i>Cerrar</button></div></body></html>";

    private static final String HTML_UP_TO_DATE = "<!DOCTYPE html><html><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width,initial-scale=1.0'><link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css'><style>*{margin:0;padding:0;box-sizing:border-box}body{background:radial-gradient(circle at 20% 20%,#1a2330 0%,#0b1118 80%);min-height:100vh;display:flex;justify-content:center;align-items:center;font-family:system-ui,-apple-system,'Segoe UI',Roboto,sans-serif;padding:16px;margin:0}.modal{background:linear-gradient(160deg,#1b232e 0%,#121821 100%);width:100%;max-width:420px;border-radius:28px;padding:34px 28px 30px;box-shadow:0 30px 60px -15px rgba(0,0,0,.85),0 0 0 1px rgba(255,255,255,.06);text-align:center;animation:modalPop .3s cubic-bezier(.2,.9,.3,1.1)}.modal-title{font-size:1.55rem;font-weight:600;color:#f0f6fc;margin-bottom:10px;display:flex;align-items:center;justify-content:center;gap:10px}.modal-title i{color:#4c8dff;font-size:1.5rem;animation:pulseIcon 2s ease-in-out infinite}.update-message{font-size:.98rem;color:#a7b4c2;margin-bottom:24px;line-height:1.5}.version-card{background:#0f151d;border:1px solid #222e3d;border-radius:16px;padding:16px 18px;margin-bottom:24px;text-align:left}.version-row{display:flex;align-items:center;justify-content:space-between;font-size:.9rem;padding:6px 0}.version-row+.version-row{border-top:1px solid rgba(255,255,255,.05)}.version-row .label{color:#8b9aad;display:flex;align-items:center;gap:8px}.version-row .label i{width:16px;text-align:center;color:#4c8dff;font-size:.85rem}.version-row .value{color:#e6eef9;font-weight:500}.version-row .value.highlight{color:#6aa1ff}.modal-actions{display:flex;gap:12px}.btn{flex:1;border-radius:60px;padding:13px 20px;font-size:.92rem;font-weight:500;cursor:pointer;font-family:inherit;display:flex;align-items:center;justify-content:center;gap:8px;border:1px solid transparent}.btn-primary{background:linear-gradient(135deg,#2a6df4 0%,#4c8dff 100%);color:#fff}.btn-secondary{background:#1e2938;border-color:#2d3d52;color:#c3cfdd}@keyframes pulseIcon{0%,100%{opacity:1}50%{opacity:.8}}@keyframes modalPop{0%{transform:scale(.92);opacity:0}100%{transform:scale(1);opacity:1}}</style></head><body><div class='modal'><h2 class='modal-title'><i class='fa-solid fa-check-circle'></i>Estas al dia</h2><p class='update-message'>La aplicacion esta actualizada. No hay nuevas versiones disponibles.</p><div class='version-card'><div class='version-row'><span class='label'><i class='fa-solid fa-code-branch'></i>Instalada</span><span class='value'>__INSTALLED__</span></div><div class='version-row'><span class='label'><i class='fa-solid fa-code-branch'></i>Repositorio</span><span class='value'>__REPO__</span></div></div><div class='modal-actions'><button class='btn btn-secondary' onclick='Android.onClose()'>Cerrar</button></div></div></body></html>";

    private static final String HTML_NEW_VERSION = "<!DOCTYPE html><html><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width,initial-scale=1.0'><link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css'><style>*{margin:0;padding:0;box-sizing:border-box}body{background:radial-gradient(circle at 20% 20%,#1a2330 0%,#0b1118 80%);min-height:100vh;display:flex;justify-content:center;align-items:center;font-family:system-ui,-apple-system,'Segoe UI',Roboto,sans-serif;padding:16px;margin:0}.modal{background:linear-gradient(160deg,#1b232e 0%,#121821 100%);width:100%;max-width:440px;border-radius:28px;padding:34px 28px 30px;box-shadow:0 30px 60px -15px rgba(0,0,0,.85),0 0 0 1px rgba(255,255,255,.06);text-align:center;animation:modalPop .3s cubic-bezier(.2,.9,.3,1.1)}.modal-badge{width:72px;height:72px;margin:0 auto 18px;border-radius:50%;background:radial-gradient(circle at 35% 30%,#2a4a7a 0%,#14263f 100%);border:1px solid rgba(76,141,255,.35);display:flex;align-items:center;justify-content:center;box-shadow:0 0 25px rgba(76,141,255,.25);animation:badgePulse 2.4s ease-in-out infinite}.modal-badge i{font-size:2rem;color:#6aa1ff}.modal-title{font-size:1.5rem;font-weight:600;color:#f0f6fc;margin-bottom:8px}.update-message{font-size:.96rem;color:#a7b4c2;margin-bottom:22px;line-height:1.55}.version-card{background:#0f151d;border:1px solid #222e3d;border-radius:16px;padding:16px 18px;margin-bottom:24px;text-align:left}.version-row{display:flex;align-items:center;justify-content:space-between;font-size:.9rem;padding:6px 0}.version-row+.version-row{border-top:1px solid rgba(255,255,255,.05)}.version-row .label{color:#8b9aad;display:flex;align-items:center;gap:8px}.version-row .label i{width:16px;text-align:center;color:#4c8dff;font-size:.85rem}.version-row .value{color:#e6eef9;font-weight:500}.version-row .value.highlight{color:#6aa1ff}.changelog{margin-bottom:26px;text-align:left}.changelog-title{font-size:.78rem;text-transform:uppercase;letter-spacing:.08em;color:#6f8094;margin-bottom:10px;font-weight:600}.changelog ul{list-style:none;display:flex;flex-direction:column;gap:8px}.changelog li{font-size:.9rem;color:#c3cfdd;display:flex;align-items:flex-start;gap:10px;line-height:1.4}.changelog li i{color:#35d07f;font-size:.8rem;margin-top:3px;flex-shrink:0}.modal-actions{display:flex;gap:12px}.btn{flex:1;border-radius:60px;padding:13px 20px;font-size:.92rem;font-weight:500;cursor:pointer;font-family:inherit;display:flex;align-items:center;justify-content:center;gap:8px;border:1px solid transparent}.btn-primary{background:linear-gradient(135deg,#2a6df4 0%,#4c8dff 100%);color:#fff}.btn-secondary{background:#1e2938;border-color:#2d3d52;color:#c3cfdd}@keyframes badgePulse{0%,100%{box-shadow:0 0 25px rgba(76,141,255,.25)}50%{box-shadow:0 0 40px rgba(76,141,255,.45)}}@keyframes modalPop{0%{transform:scale(.92);opacity:0}100%{transform:scale(1);opacity:1}}</style></head><body><div class='modal'><div class='modal-badge'><i class='fa-solid fa-rocket'></i></div><h2 class='modal-title'>Nueva version disponible</h2><p class='update-message'>Hay una actualizacion lista para instalar. Mejora el rendimiento y la seguridad.</p><div class='version-card'><div class='version-row'><span class='label'><i class='fa-solid fa-code-branch'></i>Version actual</span><span class='value'>__INSTALLED__</span></div><div class='version-row'><span class='label'><i class='fa-solid fa-arrow-up-right-dots'></i>Nueva version</span><span class='value highlight'>__NEW__</span></div><div class='version-row'><span class='label'><i class='fa-solid fa-weight-hanging'></i>Tamano</span><span class='value'>__SIZE__</span></div></div><div class='changelog'><div class='changelog-title'>Novedades</div><ul><li><i class='fa-solid fa-circle-check'></i>__NOTES__</li></ul></div><div class='modal-actions'><button class='btn btn-secondary' onclick='Android.onLater()'>Mas tarde</button><button class='btn btn-primary' onclick='Android.onUpdate()'>Actualizar</button></div></div></body></html>";

    private static final String HTML_DOWNLOADING = "<!DOCTYPE html><html><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width,initial-scale=1.0'><link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css'><style>*{margin:0;padding:0;box-sizing:border-box}body{background:radial-gradient(circle at 20% 20%,#1a2330 0%,#0b1118 80%);min-height:100vh;display:flex;justify-content:center;align-items:center;font-family:system-ui,-apple-system,'Segoe UI',Roboto,sans-serif;padding:16px;margin:0}.modal{background:linear-gradient(160deg,#1b232e 0%,#121821 100%);width:100%;max-width:420px;border-radius:28px;padding:34px 28px 30px;box-shadow:0 30px 60px -15px rgba(0,0,0,.85),0 0 0 1px rgba(255,255,255,.06);text-align:center;animation:modalPop .3s cubic-bezier(.2,.9,.3,1.1)}.modal-title{font-size:1.55rem;font-weight:600;color:#f0f6fc;margin-bottom:10px;display:flex;align-items:center;justify-content:center;gap:10px}.modal-title i{color:#4c8dff;font-size:1.5rem;animation:bounceDownload 1.8s ease-in-out infinite}.update-message{font-size:.98rem;color:#a7b4c2;margin-bottom:26px;line-height:1.5}.progress-wrapper{margin-bottom:14px;position:relative}.progress-track{width:100%;height:10px;background:#0d1219;border-radius:60px;overflow:hidden;box-shadow:inset 0 1px 3px rgba(0,0,0,.6)}.progress-fill{height:100%;width:0%;border-radius:60px;background:linear-gradient(90deg,#2a6df4 0%,#6aa1ff 50%,#2a6df4 100%);background-size:200% 100%;box-shadow:0 0 15px rgba(76,141,255,.6);animation:shimmer 1.8s linear infinite}.progress-info{display:flex;justify-content:space-between;align-items:center;margin-top:12px;font-size:.85rem;color:#8b9aad}.progress-info .percent{font-weight:600;color:#6aa1ff;font-size:.95rem}.progress-info .status-label{display:flex;align-items:center;gap:6px}.progress-info .status-label i{font-size:.75rem;color:#6aa1ff;animation:pulseIcon 1.5s ease-in-out infinite}.modal-cancel{background:#2a1c1f;border:1px solid #4a2a30;border-radius:60px;padding:13px 26px;font-size:.95rem;font-weight:500;color:#ff9aa8;cursor:pointer;width:100%;display:flex;align-items:center;justify-content:center;gap:10px;margin-top:8px}@keyframes shimmer{0%{background-position:200% 0}100%{background-position:-200% 0}}@keyframes bounceDownload{0%,100%{transform:translateY(0)}50%{transform:translateY(4px)}}@keyframes pulseIcon{0%,100%{opacity:1}50%{opacity:.4}}@keyframes modalPop{0%{transform:scale(.92);opacity:0}100%{transform:scale(1);opacity:1}}</style></head><body><div class='modal'><h2 class='modal-title'><i class='fa-solid fa-cloud-arrow-down'></i>Descargando actualizacion</h2><p class='update-message'>La actualizacion se esta descargando. No cierres esta ventana.</p><div class='progress-wrapper'><div class='progress-track'><div class='progress-fill'></div></div><div class='progress-info'><span class='status-label'><i class='fa-solid fa-circle'></i>Descargando...</span><span class='percent'>0%</span></div></div><button class='modal-cancel' onclick='Android.onCancel()'><i class='fa-solid fa-xmark'></i>Cancelar descarga</button></div></body></html>";
}
