package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;

/**
 * Flujo de restauracion de un respaldo de un solo negocio:
 * pide contrasena si hace falta, identifica a que negocio pertenece el archivo
 * y avisa antes de reemplazar los datos de otro negocio activo.
 */
public final class BackupFlow {
    public interface AfterRestore {
        void run();
    }

    private BackupFlow() {
    }

    public static void restoreSingle(final Activity a, final Uri uri, final BackupProgressModal modal,
                                     final String fileName, final AfterRestore after) {
        if (a == null || uri == null || modal == null) {
            return;
        }
        if (BackupJson.isEncrypted(a, uri)) {
            UpdateSettingsScreen.askPassword(a, true, true, new UpdateSettingsScreen.PasswordCallback() {
                @Override
                public void onResult(String password) {
                    if (password == null) {
                        return;
                    }
                    inspectAndConfirm(a, uri, modal, fileName, password, after);
                }
            });
        } else {
            inspectAndConfirm(a, uri, modal, fileName, null, after);
        }
    }

    private static void inspectAndConfirm(final Activity a, final Uri uri, final BackupProgressModal modal,
                                          final String fileName, final String password,
                                          final AfterRestore after) {
        final Context app = a.getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final BackupJson.Info info = BackupJson.inspect(app, uri, password);
                    a.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (info.allBusinesses) {
                                modal.setError("Este respaldo es general (contiene todos los negocios). "
                                        + "Restáuralo desde Ajustes > Datos de configuración > Restaurar todo.");
                                return;
                            }
                            final String activeId = BusinessManager.activeId(a);
                            final String activeName = BusinessManager.activeName(a);
                            String backupName = info.businessName == null ? "" : info.businessName.trim();
                            if (backupName.isEmpty()) {
                                backupName = "otro negocio";
                            }
                            String backupId = info.businessId == null ? "" : info.businessId.trim();
                            boolean foreign = !backupId.isEmpty() && !backupId.equals(activeId);
                            if (foreign) {
                                boolean exists = BusinessManager.find(a, backupId) != null;
                                String msg = "Este respaldo pertenece al negocio «" + backupName + "».\n"
                                        + "El negocio activo es «" + activeName + "».\n\n"
                                        + "Los datos se restaurarán en «" + backupName
                                        + (exists ? "» (sus datos actuales se reemplazan).\n"
                                                : "» (se creará ese negocio en este dispositivo).\n")
                                        + "El negocio «" + activeName + "» y los demás no se modifican.";
                                modal.showConfirm("Respaldo de otro negocio", msg,
                                        "Restaurar en «" + backupName + "»", new Runnable() {
                                            @Override
                                            public void run() {
                                                doImport(a, uri, modal, password, after);
                                            }
                                        });
                            } else {
                                String msg = "Se restaurarán los datos del negocio «" + backupName + "».\n"
                                        + "Los demás negocios no se modifican.";
                                modal.showConfirm("Listo para restaurar", msg, "Restaurar Datos",
                                        new Runnable() {
                                            @Override
                                            public void run() {
                                                doImport(a, uri, modal, password, after);
                                            }
                                        });
                            }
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

    private static void doImport(final Activity a, final Uri uri, final BackupProgressModal modal,
                                 final String password, final AfterRestore after) {
        modal.setWorking();
        final Context app = a.getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    BackupJson.importBusinessFrom(app, uri, new BackupJson.ProgressListener() {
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
                            if (after != null) {
                                after.run();
                            }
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
}
