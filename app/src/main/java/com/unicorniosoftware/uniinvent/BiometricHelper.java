package com.unicorniosoftware.uniinvent;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Build;
import android.os.CancellationSignal;

/** Autenticacion biometrica: huella o rostro. Usa BiometricPrompt (API 28+) y FingerprintManager (API 23-27). */
public final class BiometricHelper {
    public interface Callback {
        void onSuccess();
        void onFailed();
        /** message null = el usuario cancelo. */
        void onError(String message);
    }

    private BiometricHelper() {
    }

    public static boolean available(Activity activity) {
        if (activity == null) return false;
        try {
            if (Build.VERSION.SDK_INT >= 29) return Api29.available(activity);
            if (Build.VERSION.SDK_INT >= 28) return Api28.available(activity);
            if (Build.VERSION.SDK_INT >= 23) return Api23.available(activity);
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static void authenticate(final Activity activity, String title, String subtitle, final Callback callback) {
        if (activity == null || callback == null) return;
        try {
            if (Build.VERSION.SDK_INT >= 28) {
                Api28.authenticate(activity, title, subtitle, callback);
                return;
            }
            if (Build.VERSION.SDK_INT >= 23) {
                Api23.authenticate(activity, callback);
                return;
            }
            callback.onError("Este dispositivo no admite huella ni rostro. Entra con tu PIN.");
        } catch (Throwable t) {
            callback.onError("No se pudo iniciar la autenticacion biometrica. Entra con tu PIN.");
        }
    }

    @TargetApi(29)
    private static final class Api29 {
        static boolean available(Activity activity) {
            android.hardware.biometrics.BiometricManager bm = activity.getSystemService(android.hardware.biometrics.BiometricManager.class);
            return bm != null && bm.canAuthenticate() == android.hardware.biometrics.BiometricManager.BIOMETRIC_SUCCESS;
        }
    }

    @TargetApi(28)
    private static final class Api28 {
        static boolean available(Activity activity) {
            try {
                if (Build.VERSION.SDK_INT >= 29) return Api29.available(activity);
            } catch (Throwable ignored) {
            }
            KeyguardManager km = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
            return km != null && km.isDeviceSecure();
        }

        static void authenticate(final Activity activity, String title, String subtitle, final Callback callback) {
            android.hardware.biometrics.BiometricPrompt prompt = new android.hardware.biometrics.BiometricPrompt.Builder(activity)
                    .setTitle(title == null ? "Usar huella o rostro" : title)
                    .setSubtitle(subtitle == null ? "" : subtitle)
                    .setNegativeButton("Cancelar", activity.getMainExecutor(), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            callback.onError(null);
                        }
                    })
                    .setConfirmationRequired(false)
                    .build();
            prompt.authenticate(new CancellationSignal(), activity.getMainExecutor(), new android.hardware.biometrics.BiometricPrompt.AuthenticationCallback() {
                @Override
                public void onAuthenticationSucceeded(android.hardware.biometrics.BiometricPrompt.AuthenticationResult result) {
                    callback.onSuccess();
                }

                @Override
                public void onAuthenticationFailed() {
                    callback.onFailed();
                }

                @Override
                public void onAuthenticationError(int errorCode, CharSequence errString) {
                    // 5 = cancelado, 10 = cancelado por el usuario, 13 = boton Cancelar.
                    if (errorCode == android.hardware.biometrics.BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                            || errorCode == android.hardware.biometrics.BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED
                            || errorCode == 13) {
                        callback.onError(null);
                    } else {
                        String msg = errString == null ? "" : errString.toString();
                        if (msg.trim().isEmpty()) msg = "No se pudo autenticar. Entra con tu PIN.";
                        callback.onError(msg);
                    }
                }
            });
        }
    }

    @TargetApi(23)
    private static final class Api23 {
        static boolean available(Activity activity) {
            android.hardware.fingerprint.FingerprintManager fm = (android.hardware.fingerprint.FingerprintManager) activity.getSystemService(Context.FINGERPRINT_SERVICE);
            return fm != null && fm.isHardwareDetected() && fm.hasEnrolledFingerprints();
        }

        static void authenticate(Activity activity, final Callback callback) {
            android.hardware.fingerprint.FingerprintManager fm = (android.hardware.fingerprint.FingerprintManager) activity.getSystemService(Context.FINGERPRINT_SERVICE);
            if (fm == null) {
                callback.onError("Este dispositivo no admite huella. Entra con tu PIN.");
                return;
            }
            fm.authenticate(null, null, 0, new android.hardware.fingerprint.FingerprintManager.AuthenticationCallback() {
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
                    if (errorCode == android.hardware.fingerprint.FingerprintManager.FINGERPRINT_ERROR_CANCELED
                            || errorCode == android.hardware.fingerprint.FingerprintManager.FINGERPRINT_ERROR_USER_CANCELED) {
                        callback.onError(null);
                    } else {
                        String msg = errString == null ? "" : errString.toString();
                        if (msg.trim().isEmpty()) msg = "No se pudo usar la huella. Entra con tu PIN.";
                        callback.onError(msg);
                    }
                }
            }, null);
        }
    }
}
