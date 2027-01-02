package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.Intent;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.view.View;
import android.view.ViewGroup;
import android.graphics.Color;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Pestana Ajustes con papel de impresion, actualizaciones y respaldo JSON. */
public class UpdateSettingsScreen extends SettingsScreen {
    private BackupProgressModal backupModal;
    private boolean pendingBackupCompressed = true;
    private BackupProgressModal generalModal;
    private boolean pendingGeneralCompressed = true;
    private boolean wipeAfterGeneralExport = false;

    public UpdateSettingsScreen(Activity activity) {
        super(activity);
    }

    @Override
    public void refresh() {
        super.refresh();
        TextView about = findByContentDescription(this, "sobre_y_actualizar");
        if (about != null) {
            about.setText("Sobre App y Autor");
        }
        PaperSettings.attachSection(this);
        UpdateSettings.attachCard(this);
        bindBackupButtons();
    }

    private void bindBackupButtons() {
        final MainActivity a = activity();
        int backupColor = Ui.isDark(a) ? Ui.GREEN : Ui.BLUE;
        TextView export = findByContentDescription(this, "exportar_csv");
        if (export != null) {
            export.setEnabled(true);
            export.setAlpha(1f);
            Ui.iconText(export, "\uf56e", "Respaldar");
            export.setTextSize(2, 13.0f);
            export.setTextColor(backupColor);
            export.setContentDescription("exportar_json");
            export.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openBackupModal(false);
                }
            });
        }
        TextView importBtn = findByContentDescription(this, "importar_csv");
        if (importBtn != null) {
            Ui.iconText(importBtn, "\uf0e2", "Restaurar");
            importBtn.setTextSize(2, 13.0f);
            importBtn.setTextColor(Color.WHITE);
            importBtn.setBackground(Ui.ripple(activity(), 0xFFDC2626, 14.0f, 0x33FFFFFF));
            importBtn.setContentDescription("importar_json");
            if (!UserStore.isCurrentUserAdmin(activity())) {
                importBtn.setEnabled(false);
                importBtn.setAlpha(0.4f);
            }
            importBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openBackupModal(true);
                }
            });
        }
        bindGeneralBackupButtons();
    }

    /** Agrega la seccion de respaldo/restauracion general de todos los negocios. */
    private void bindGeneralBackupButtons() {
        final MainActivity a = activity();
        TextView export = findByContentDescription(this, "exportar_json");
        if (export == null || !(export.getParent() instanceof LinearLayout)) {
            return;
        }
        LinearLayout row = (LinearLayout) export.getParent();
        if (!(row.getParent() instanceof LinearLayout)) {
            return;
        }
        LinearLayout card = (LinearLayout) row.getParent();
        TextView label = Ui.tv(a, "Respaldo general (todos los negocios)", 12.0f, Ui.DIM, true);
        LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        labelLp.topMargin = Ui.dp(a, 16.0f);
        card.addView(label, labelLp);

        LinearLayout generalRow = Ui.row(a);
        TextView exportAll = Ui.button(a, "Respaldar todo", false, 44.0f);
        exportAll.setTextSize(2, 13.0f);
        exportAll.setTextColor(Color.WHITE);
        Ui.iconText(exportAll, "\uf56e", "Respaldar todo");
        exportAll.setContentDescription("exportar_json_todo");
        exportAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGeneralBackupModal(false);
            }
        });
        TextView restoreAll = Ui.button(a, "Restaurar todo", false, 44.0f);
        restoreAll.setTextSize(2, 13.0f);
        restoreAll.setTextColor(Color.WHITE);
        restoreAll.setBackground(Ui.ripple(a, 0xFFDC2626, 14.0f, 0x33FFFFFF));
        Ui.iconText(restoreAll, "\uf0e2", "Restaurar todo");
        restoreAll.setContentDescription("importar_json_todo");
        if (!UserStore.isCurrentUserAdmin(a)) {
            restoreAll.setEnabled(false);
            restoreAll.setAlpha(0.4f);
        }
        restoreAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!UserStore.isCurrentUserAdmin(a)) {
                    UserStore.User u = UserStore.currentUser(a);
                    String role = u == null ? "tu rol" : u.role();
                    RestrictedAccessModal.show(a,
                            "Tu rol (" + role + ") no tiene permiso para restaurar respaldos. "
                                    + "Pide al administrador que realice la restauración.");
                    return;
                }
                openGeneralBackupModal(true);
            }
        });
        LinearLayout.LayoutParams halfLeft = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        halfLeft.rightMargin = Ui.dp(a, 4.0f);
        LinearLayout.LayoutParams halfRight = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        halfRight.leftMargin = Ui.dp(a, 4.0f);
        generalRow.addView(exportAll, halfLeft);
        generalRow.addView(restoreAll, halfRight);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = Ui.dp(a, 8.0f);
        card.addView(generalRow, rowLp);
        TextView hint = Ui.tv(a,
                "Respaldar todo guarda en un solo archivo los datos, imágenes y ajustes de todos los negocios. Restaurar todo los reemplaza con los del archivo.",
                11.0f, Ui.DIM, false);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintLp.topMargin = Ui.dp(a, 6.0f);
        card.addView(hint, hintLp);
    }

    /** Verifica que el usuario actual sea administrador; si no, muestra el modal de acceso restringido. */
    private boolean requireAdminForRestore() {
        if (UserStore.isCurrentUserAdmin(activity())) {
            return true;
        }
        UserStore.User u = UserStore.currentUser(activity());
        String role = u == null ? "tu rol" : u.role();
        RestrictedAccessModal.show(activity(),
                "Tu rol (" + role + ") no tiene permiso para restaurar respaldos. "
                        + "Pide al administrador que realice la restauración.");
        return false;
    }

    public void openBackupModal(final boolean restore) {
        if (restore && !requireAdminForRestore()) {
            return;
        }
        if (backupModal != null) {
            try {
                backupModal.dismiss();
            } catch (Exception ignored) {
            }
            backupModal = null;
        }
        final MainActivity a = activity();
        BackupProgressModal modal = new BackupProgressModal(a, restore, new BackupProgressModal.Listener() {
            @Override
            public void onPrimary() {
                if (restore) {
                    pickJson();
                } else {
                    exportJson();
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

    private void exportJson() {
        final MainActivity a = activity();
        try {
            boolean compressed = backupModal == null || backupModal.isCompressed();
            pendingBackupCompressed = compressed;
            String slug = BusinessManager.slug(Db.get(a).business());
            String fileName = "uninvent_respaldo_" + slug + "_"
                    + new SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(new Date())
                    + ((compressed || (backupModal != null && backupModal.isBackupEncrypted())) ? ".json.gz" : ".json");
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType((backupModal != null && backupModal.isBackupEncrypted()) ? "application/gzip" : "application/json");
            intent.putExtra(Intent.EXTRA_TITLE, fileName);
            a.startActivityForResult(intent, MainActivity.REQ_EXPORT_CSV);
        } catch (Exception e) {
            filePickerError("No hay un explorador de archivos disponible");
        }
    }

    private void pickJson() {
        final MainActivity a = activity();
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES,
                    new String[]{"application/json", "text/json", "text/plain",
                            "application/gzip", "application/x-gzip", "*/*"});
            a.startActivityForResult(Intent.createChooser(intent, "Elegir respaldo de UnInvent"),
                    MainActivity.REQ_IMPORT_CSV);
        } catch (Exception e) {
            filePickerError("No hay un explorador de archivos disponible");
        }
    }

    private void filePickerError(String message) {
        if (backupModal != null) {
            backupModal.setError(message);
        } else {
            Ui.toast(activity(), message);
        }
    }

    @Override
    public void onCsvPicked(final Uri uri) {
        final MainActivity a = activity();
        if (!requireAdminForRestore()) {
            return;
        }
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
        BackupFlow.restoreSingle(a, uri, modal, fileName, new BackupFlow.AfterRestore() {
            @Override
            public void run() {
                a.refreshAll();
            }
        });
    }

    // ==================== Respaldo / restauracion general ====================

    public void openGeneralBackupModalForWipe() {
        wipeAfterGeneralExport = true;
        openGeneralBackupModal(false);
    }

    private void openGeneralBackupModal(final boolean restore) {
        if (restore && !requireAdminForRestore()) {
            return;
        }
        if (generalModal != null) {
            try {
                generalModal.dismiss();
            } catch (Exception ignored) {
            }
            generalModal = null;
        }
        final MainActivity a = activity();
        BackupProgressModal modal = new BackupProgressModal(a, restore, new BackupProgressModal.Listener() {
            @Override
            public void onPrimary() {
                if (restore) {
                    pickGeneralJson();
                } else {
                    exportGeneralJson();
                }
            }

            @Override
            public void onDismiss() {
                generalModal = null;
                wipeAfterGeneralExport = false;
            }
        });
        generalModal = modal;
        modal.show();
    }

    private void exportGeneralJson() {
        final MainActivity a = activity();
        try {
            boolean compressed = generalModal == null || generalModal.isCompressed();
            pendingGeneralCompressed = compressed;
            boolean encrypted = generalModal != null && generalModal.isBackupEncrypted();
            String fileName = "uninvent_respaldo_general_"
                    + new SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(new Date())
                    + ((compressed || encrypted) ? ".json.gz" : ".json");
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType(encrypted ? "application/gzip" : "application/json");
            intent.putExtra(Intent.EXTRA_TITLE, fileName);
            a.startActivityForResult(intent, MainActivity.REQ_EXPORT_ALL_BACKUP);
        } catch (Exception e) {
            if (generalModal != null) {
                generalModal.setError("No hay un explorador de archivos disponible");
            } else {
                filePickerError("No hay un explorador de archivos disponible");
            }
        }
    }

    private void pickGeneralJson() {
        final MainActivity a = activity();
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES,
                    new String[]{"application/json", "text/json", "text/plain",
                            "application/gzip", "application/x-gzip", "*/*"});
            a.startActivityForResult(Intent.createChooser(intent, "Elegir respaldo general de UnInvent"),
                    MainActivity.REQ_IMPORT_ALL_BACKUP);
        } catch (Exception e) {
            if (generalModal != null) {
                generalModal.setError("No hay un explorador de archivos disponible");
            } else {
                filePickerError("No hay un explorador de archivos disponible");
            }
        }
    }

    public void onGeneralExportPicked(final Uri uri) {
        final MainActivity a = activity();
        final BackupProgressModal modal = generalModal;
        if (modal == null || uri == null) {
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
        String desiredExt = (modal.isBackupEncrypted() || modal.isCompressed()) ? ".json.gz" : ".json";
        Uri pickedUri = uri;
        if (fileName.indexOf('.') < 0) {
            String newName = fileName + desiredExt;
            try {
                if (DocumentsContract.isDocumentUri(a, uri)) {
                    Uri renamed = DocumentsContract.renameDocument(
                            a.getContentResolver(), uri, newName);
                    if (renamed != null) {
                        pickedUri = renamed;
                    }
                }
            } catch (Exception ignored) {
            }
            fileName = newName;
        }
        final Uri finalPickedUri = pickedUri;
        modal.showConfirm("Listo para respaldar", fileName, "Iniciar respaldo general",
                new Runnable() {
                    @Override
                    public void run() {
                        if (modal.isBackupEncrypted()) {
                            askPassword(a, false, true, new PasswordCallback() {
                                public void onResult(String password) {
                                    if (password == null) return;
                                    doGeneralExport(a, finalPickedUri, modal, password);
                                }
                            });
                        } else {
                            doGeneralExport(a, finalPickedUri, modal, null);
                        }
                    }
                });
    }

    private void doGeneralExport(final MainActivity a, final Uri uri, final BackupProgressModal modal,
                                 final String password) {
        modal.setWorking();
        final boolean compressed = pendingGeneralCompressed;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    BackupJson.exportAllToUri(a, uri, compressed, password, new BackupJson.ProgressListener() {
                        @Override
                        public void onProgress(final int percent) {
                            a.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    modal.setProgress(percent);
                                }
                            });
                        }
                    });
                    a.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            modal.setDone();
                            if (wipeAfterGeneralExport) {
                                wipeAfterGeneralExport = false;
                                UpdateSettingsScreen.this.wipeAllDataAndRestart();
                            }
                        }
                    });
                } catch (final Exception e) {
                    a.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            modal.setError(e.getMessage() == null
                                    ? "No se pudo crear el respaldo general."
                                    : e.getMessage());
                        }
                    });
                }
            }
        }).start();
    }

    public void onGeneralImportPicked(final Uri uri) {
        final MainActivity a = activity();
        if (!requireAdminForRestore()) {
            return;
        }
        final BackupProgressModal modal = generalModal;
        if (modal == null || uri == null) {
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
        final String finalName = fileName;
        if (BackupJson.isEncrypted(a, uri)) {
            askPassword(a, true, true, new PasswordCallback() {
                public void onResult(String password) {
                    if (password == null) return;
                    inspectGeneral(a, uri, modal, finalName, password);
                }
            });
        } else {
            inspectGeneral(a, uri, modal, finalName, null);
        }
    }

    private void inspectGeneral(final MainActivity a, final Uri uri, final BackupProgressModal modal,
                                final String fileName, final String password) {
        final android.content.Context app = a.getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final BackupJson.Info info = BackupJson.inspect(app, uri, password);
                    a.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (!info.allBusinesses) {
                                modal.setError("Este respaldo es de un solo negocio. "
                                        + "Restáuralo con el botón Restaurar.");
                                return;
                            }
                            String msg = "Archivo: " + fileName + "\n"
                                    + info.businessCount + " negocio(s) en el respaldo.\n\n"
                                    + "Se reemplazarán los datos de todos los negocios incluidos en el archivo. "
                                    + "Los negocios que no están en el archivo no se borran.";
                            modal.showConfirm("Restaurar todos los negocios", msg, "Restaurar todo",
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            doGeneralImport(a, uri, modal, password);
                                        }
                                    });
                        }
                    });
                } catch (final Exception e) {
                    a.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            modal.setError(e.getMessage() == null
                                    ? "El archivo no es un respaldo válido de UnInvent."
                                    : e.getMessage());
                        }
                    });
                }
            }
        }).start();
    }

    private void doGeneralImport(final MainActivity a, final Uri uri, final BackupProgressModal modal,
                                 final String password) {
        modal.setWorking();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    BackupJson.importAllFrom(a, uri, new BackupJson.ProgressListener() {
                        @Override
                        public void onProgress(final int percent) {
                            a.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    modal.setProgress(percent);
                                }
                            });
                        }
                    }, password);
                    a.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            a.refreshAll();
                            modal.setDone();
                        }
                    });
                } catch (final Exception e) {
                    a.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            modal.setError(e.getMessage() == null
                                    ? "El archivo no es un respaldo válido de UnInvent."
                                    : e.getMessage());
                        }
                    });
                }
            }
        }).start();
    }

    @Override
    public void onCsvExportPicked(final Uri uri) {
        final MainActivity a = activity();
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
        String desiredExt = (modal != null && (modal.isBackupEncrypted() || modal.isCompressed())) ? ".json.gz" : ".json";
        Uri pickedUri = uri;
        if (fileName.indexOf('.') < 0) {
            String newName = fileName + desiredExt;
            try {
                if (DocumentsContract.isDocumentUri(a, uri)) {
                    Uri renamed = DocumentsContract.renameDocument(a.getContentResolver(), uri, newName);
                    if (renamed != null) {
                        pickedUri = renamed;
                    }
                }
            } catch (Exception ignored) {
            }
            fileName = newName;
        }
        final Uri finalPickedUri = pickedUri;
        modal.showConfirm(
                "Listo para respaldar",
                fileName,
                "Iniciar respaldo",
                new Runnable() {
                    @Override
                    public void run() {
                        if (modal.isBackupEncrypted()) {
                            askPassword(a, false, true, new PasswordCallback() {
                                public void onResult(String password) {
                                    if (password == null) return;
                                    doExportJson(a, finalPickedUri, modal, password);
                                }
                            });
                        } else {
                            doExportJson(a, finalPickedUri, modal, null);
                        }
                    }
                });
    }

    private void doExportJson(final MainActivity a, final Uri uri, final BackupProgressModal modal, final String password) {
        modal.setWorking();
        final boolean compressed = pendingBackupCompressed;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    BackupJson.exportToUri(a, uri, compressed, password, new BackupJson.ProgressListener() {
                        @Override
                        public void onProgress(final int percent) {
                            a.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    modal.setProgress(percent);
                                }
                            });
                        }
                    });
                    a.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            modal.setDone();
                        }
                    });
                } catch (final Exception e) {
                    a.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            modal.setError(e.getMessage() == null
                                    ? "No se pudo escribir el archivo."
                                    : e.getMessage());
                        }
                    });
                }
            }
        }).start();
    }

    private static TextView findByContentDescription(View view, String description) {
        if (view == null) {
            return null;
        }
        CharSequence cd = view.getContentDescription();
        if (cd != null && description.contentEquals(cd) && view instanceof TextView) {
            return (TextView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = findByContentDescription(group.getChildAt(i), description);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    interface PasswordCallback {
        void onResult(String password);
    }

    static void askPassword(final Activity a, boolean restore, boolean required, final PasswordCallback cb) {
        PasswordModal modal = new PasswordModal(a, restore, new PasswordModal.Listener() {
            @Override
            public void onAccept(String password) {
                if (cb != null) {
                    cb.onResult(password);
                }
            }

            @Override
            public void onCancel() {
                if (cb != null) {
                    cb.onResult(null);
                }
            }
        });
        modal.show();
    }
}
