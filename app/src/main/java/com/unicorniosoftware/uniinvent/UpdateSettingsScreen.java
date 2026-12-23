package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Pestana Ajustes con papel de impresion, actualizaciones y respaldo JSON. */
public class UpdateSettingsScreen extends SettingsScreen {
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
        TextView export = findByContentDescription(this, "exportar_csv");
        if (export != null) {
            export.setEnabled(true);
            export.setAlpha(1f);
            Ui.iconText(export, "\uf56e", "Exportar JSON");
            export.setTextSize(2, 13.0f);
            export.setContentDescription("exportar_json");
            export.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    exportJson();
                }
            });
        }
        TextView importBtn = findByContentDescription(this, "importar_csv");
        if (importBtn != null) {
            Ui.iconText(importBtn, "\uf56f", "Importar JSON");
            importBtn.setTextSize(2, 13.0f);
            importBtn.setContentDescription("importar_json");
            importBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    pickJson();
                }
            });
        }
    }

    private void exportJson() {
        final MainActivity a = activity();
        try {
            String fileName = "uninvent_respaldo_"
                    + new SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(new Date()) + ".json";
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            intent.putExtra(Intent.EXTRA_TITLE, fileName);
            a.startActivityForResult(intent, MainActivity.REQ_EXPORT_CSV);
        } catch (Exception e) {
            Ui.toast(a, "No hay un explorador de archivos disponible");
        }
    }

    private void pickJson() {
        final MainActivity a = activity();
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES,
                    new String[]{"application/json", "text/json", "text/plain", "*/*"});
            a.startActivityForResult(Intent.createChooser(intent, "Elegir respaldo JSON"),
                    MainActivity.REQ_IMPORT_CSV);
        } catch (Exception e) {
            Ui.toast(a, "No hay un explorador de archivos disponible");
        }
    }

    @Override
    public void onCsvPicked(final Uri uri) {
        final MainActivity a = activity();
        Ui.builder(a).setTitle("Importar respaldo JSON")
                .setMessage("El archivo reemplaza todos los datos actuales: productos e imágenes, ventas, deudas, clientes, usuarios y ajustes.\n\n¿Deseas continuar?")
                .setPositiveButton("Importar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        doImportJson(a, uri);
                    }
                })
                .setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    private void doImportJson(final MainActivity a, final Uri uri) {
        Ui.toast(a, "Importando respaldo...");
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final BackupJson.Result r = BackupJson.importFrom(a, uri);
                    a.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            a.refreshAll();
                            Ui.builder(a).setTitle("Respaldo importado")
                                    .setMessage(describe(r, true))
                                    .setPositiveButton("Aceptar", (DialogInterface.OnClickListener) null).show();
                        }
                    });
                } catch (final Exception e) {
                    a.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Ui.builder(a).setTitle("No se pudo importar")
                                    .setMessage(e.getMessage() == null
                                            ? "El archivo no es un respaldo válido de UnInvent."
                                            : e.getMessage())
                                    .setPositiveButton("Cerrar", (DialogInterface.OnClickListener) null).show();
                        }
                    });
                }
            }
        }).start();
    }

    @Override
    public void onCsvExportPicked(final Uri uri) {
        final MainActivity a = activity();
        Ui.toast(a, "Exportando respaldo...");
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final BackupJson.Result r = BackupJson.exportToUri(a, uri);
                    a.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Ui.builder(a).setTitle("Respaldo exportado")
                                    .setMessage(describe(r, false))
                                    .setPositiveButton("Aceptar", (DialogInterface.OnClickListener) null).show();
                        }
                    });
                } catch (final Exception e) {
                    a.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Ui.builder(a).setTitle("No se pudo exportar")
                                    .setMessage(e.getMessage() == null
                                            ? "No se pudo escribir el archivo."
                                            : e.getMessage())
                                    .setPositiveButton("Cerrar", (DialogInterface.OnClickListener) null).show();
                        }
                    });
                }
            }
        }).start();
    }

    private static String describe(BackupJson.Result r, boolean imported) {
        StringBuilder sb = new StringBuilder();
        sb.append(imported ? "Los datos se restauraron correctamente.\n\n"
                : "El respaldo JSON se guardó correctamente.\n\n");
        sb.append("Productos: ").append(r.products).append("\n");
        sb.append("Imágenes: ").append(r.images).append("\n");
        sb.append("Ventas: ").append(r.sales).append("\n");
        sb.append("Categorías: ").append(r.categories).append("\n");
        sb.append("Clientes: ").append(r.customers).append("\n");
        sb.append("Deudas: ").append(r.debts).append("\n");
        sb.append("Abonos: ").append(r.payments).append("\n");
        sb.append("Tipos de usuario: ").append(r.userTypes).append("\n");
        sb.append("Usuarios: ").append(r.users).append("\n");
        sb.append("Ajustes: ").append(r.settings);
        return sb.toString();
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
}
