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
            importBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openBackupModal(true);
                }
            });
        }
    }

    private void openBackupModal(final boolean restore) {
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
            String fileName = "uninvent_respaldo_"
                    + new SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(new Date())
                    + (compressed ? ".json.gz" : ".json");
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType(compressed ? "application/gzip" : "application/json");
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
        modal.showConfirm(
                "Listo para restaurar",
                fileName,
                "Restaurar Datos",
                new Runnable() {
                    @Override
                    public void run() {
                        if (BackupJson.isEncrypted(a, uri)) {
                            askPassword(a, true, new PasswordCallback() {
                                public void onResult(String password) {
                                    if (password == null) return;
                                    doImportJson(a, uri, modal, password);
                                }
                            });
                        } else {
                            doImportJson(a, uri, modal, null);
                        }
                    }
                });
    }

    private void doImportJson(final MainActivity a, final Uri uri, final BackupProgressModal modal, final String password) {
        modal.setWorking();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    BackupJson.importFrom(a, uri, new BackupJson.ProgressListener() {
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
        final Uri pickedUri = uri;
        modal.showConfirm(
                "Listo para respaldar",
                fileName,
                "Iniciar respaldo",
                new Runnable() {
                    @Override
                    public void run() {
                        askPassword(a, false, new PasswordCallback() {
                            public void onResult(String password) {
                                if (password == null) return;
                                doExportJson(a, pickedUri, modal, password);
                            }
                        });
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

    static void askPassword(final Activity a, boolean required, final PasswordCallback cb) {
        final EditText input = new EditText(a);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        input.setHint(required ? "Contraseña del respaldo" : "Dejar vacío para sin cifrado");
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * a.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, 0);
        TextView msg = new TextView(a);
        msg.setText(required
                ? "Este respaldo está cifrado. Introduce la contraseña."
                : "Opcional: protege el respaldo con contraseña.");
        msg.setTextSize(13f);
        box.addView(msg);
        box.addView(input);
        new AlertDialog.Builder(a)
                .setTitle(required ? "Contraseña requerida" : "Contraseña (opcional)")
                .setView(box)
                .setPositiveButton("Aceptar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        cb.onResult(input.getText().toString());
                    }
                })
                .setNegativeButton("Cancelar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        cb.onResult(null);
                    }
                })
                .setCancelable(false)
                .show();
    }
}
