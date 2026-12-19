package com.unicorniosoftware.uniinvent;

import android.animation.ValueAnimator;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Shader;
import android.provider.Settings;
import android.text.TextPaint;
import android.widget.TextView;

final class BrilloLetras {

    private static final long PERIODO = 3400L;

    private static final int BLANCO = 0xFFFFFFFF;

    private final TextView vista;
    private final TextPaint pintura;
    private final Shader degradado;
    private final Matrix matriz = new Matrix();
    private final float anchoTexto;
    private ValueAnimator animador;

    BrilloLetras(TextView vista, String texto, int base) {
        this.vista = vista;

        int brillo = realzar(base);
        vista.setText(texto);
        pintura = vista.getPaint();
        anchoTexto = Math.max(1f, pintura.measureText(texto));

        degradado = new LinearGradient(
                0f, 0f, anchoTexto, 0f,
                new int[]{base, base, brillo, BLANCO, BLANCO, brillo, base, base},
                new float[]{0f, 0.22f, 0.36f, 0.44f, 0.56f, 0.64f, 0.78f, 1f},
                Shader.TileMode.REPEAT);
        pintura.setShader(degradado);
        pintar(0f);
    }

    void iniciar() {
        detener();
        float escala = Settings.Global.getFloat(vista.getContext().getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
        if (escala == 0f) {
            aplicarBase();
            return;
        }
        pintura.setShader(degradado);
        animador = ValueAnimator.ofFloat(0f, 1f);
        animador.setDuration(PERIODO);
        animador.setRepeatCount(ValueAnimator.INFINITE);
        animador.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(ValueAnimator a) {
                pintar((Float) a.getAnimatedValue());
            }
        });
        animador.start();
    }

    void aplicarBase() {
        detener();
        pintura.setShader(null);
        vista.invalidate();
    }

    void detener() {
        if (animador != null) {
            animador.cancel();
            animador = null;
        }
    }

    private void pintar(float fase) {
        matriz.setTranslate(fase * anchoTexto, 0f);
        degradado.setLocalMatrix(matriz);
        vista.invalidate();
    }

    private static int realzar(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[2] = 1f;
        hsv[1] = Math.min(1f, hsv[1] * 0.9f + 0.08f);
        return mezclar(Color.HSVToColor(hsv), BLANCO, 0.22f);
    }

    private static int mezclar(int a, int b, float t) {
        return Color.rgb(
                (int) (Color.red(a) + (Color.red(b) - Color.red(a)) * t),
                (int) (Color.green(a) + (Color.green(b) - Color.green(a)) * t),
                (int) (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t));
    }
}