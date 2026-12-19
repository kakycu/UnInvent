package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.animation.ValueAnimator;

public class SplashActivity extends Activity {
    private static final int[] COLOR_BARRA = {
            0xFF0A2A5E, 0xFF1E88E5, 0xFF00ACC1, 0xFF00C853, 0xFFB2FF59
    };
    private static final int FONDO = 0xFF0A0F1E;
    private static final int SUAVE = 0xFFA0B8D4;
    private static final int BORDE = 0xFF1A3650;
    private static final int VERDE_BRILLO = 0xFF1DE9B6;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int dp = (int) getResources().getDisplayMetrics().density;
        FrameLayout raiz = new FrameLayout(this);
        raiz.setBackgroundColor(FONDO);

        ImageView fondo = new ImageView(this);
        int id = getResources().getIdentifier("splash", "drawable", getPackageName());
        if (id != 0) {
            fondo.setImageResource(id);
            fondo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        }
        raiz.addView(fondo, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout topPanel = new LinearLayout(this);
        topPanel.setOrientation(LinearLayout.VERTICAL);
        topPanel.setGravity(Gravity.CENTER_HORIZONTAL);
        topPanel.setPadding(24 * dp, 36 * dp, 24 * dp, 0);
        TextView title = new TextView(this);
        title.setText("UnInvent®");
        title.setTextSize(32);
        title.setTextColor(0xFFFFFFFF);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        topPanel.addView(title);
        TextView subtitle = new TextView(this);
        subtitle.setText("Sistema de Inventarios y Ventas en la palma de tu Mano");
        subtitle.setTextSize(14);
        subtitle.setTextColor(SUAVE);
        subtitle.setGravity(Gravity.CENTER);
        topPanel.addView(subtitle, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        raiz.addView(topPanel, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL));

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        panel.setPadding(24 * dp, 24 * dp, 24 * dp, 24 * dp);

        String year = String.valueOf(java.util.Calendar.getInstance().get(java.util.Calendar.YEAR));
        TextView enterButton = new TextView(this);
        enterButton.setTypeface(null, android.graphics.Typeface.BOLD);
        Ui.iconText(enterButton, "\uf090", "Entrar");
        enterButton.setAllCaps(true);
        enterButton.setLetterSpacing(0.04f);
        enterButton.setTextSize(14);
        enterButton.setTextColor(0xFFFFFFFF);
        enterButton.setGravity(Gravity.CENTER);
        enterButton.setPadding(28 * dp, 12 * dp, 28 * dp, 12 * dp);
        GradientDrawable enterBg = new GradientDrawable();
        enterBg.setCornerRadius(6 * dp);
        enterBg.setColor(0xFF0D6EFD);
        enterButton.setBackground(enterBg);
        enterButton.setElevation(2 * dp);
        enterButton.setVisibility(View.GONE);
        final float densidad = dp;
        ValueAnimator pulso = ValueAnimator.ofFloat(0f, 1f);
        pulso.setDuration(2500);
        pulso.setRepeatCount(ValueAnimator.INFINITE);
        pulso.setRepeatMode(ValueAnimator.REVERSE);
        pulso.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                float v = (Float) animation.getAnimatedValue();
                enterButton.setElevation((4f + 8f * v) * densidad);
            }
        });
        pulso.start();

        FrameLayout enterWrap = new FrameLayout(this);
        enterWrap.addView(enterButton, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        ShineView brilloBarrido = new ShineView(this, 6 * dp);
        enterWrap.addView(brilloBarrido, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView closeButton = new TextView(this);
        closeButton.setTypeface(null, android.graphics.Typeface.BOLD);
        Ui.iconText(closeButton, "\uf011", "Cerrar");
        closeButton.setAllCaps(true);
        closeButton.setLetterSpacing(0.04f);
        closeButton.setTextSize(14);
        closeButton.setTextColor(0xFF1A1A1A);
        closeButton.setGravity(Gravity.CENTER);
        closeButton.setPadding(28 * dp, 12 * dp, 28 * dp, 12 * dp);
        GradientDrawable closeBg = new GradientDrawable();
        closeBg.setCornerRadius(6 * dp);
        closeBg.setColor(0xFFD8D8D8);
        closeButton.setBackground(closeBg);
        closeButton.setElevation(2 * dp);
        closeButton.setVisibility(View.GONE);
        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        actionRow.setVisibility(View.GONE);
        LinearLayout.LayoutParams lpEnter = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        lpEnter.rightMargin = 7 * dp;
        actionRow.addView(enterWrap, lpEnter);
        LinearLayout.LayoutParams lpClose = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        lpClose.leftMargin = 7 * dp;
        actionRow.addView(closeButton, lpClose);
        LinearLayout.LayoutParams lpRow = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpRow.bottomMargin = 12 * dp;
        panel.addView(actionRow, lpRow);
        TextView copyright = new TextView(this);
        copyright.setText("Copyright © " + year + ". All Right Reserved.");
        copyright.setTextSize(12);
        copyright.setTextColor(SUAVE);
        copyright.setGravity(Gravity.CENTER);
        panel.addView(copyright, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView version = new TextView(this);
        version.setText("Versión: " + License.version(this) + " - Compilación " + AppUpdater.installedBuild(this));
        version.setTextSize(12);
        version.setTextColor(SUAVE);
        version.setGravity(Gravity.CENTER);
        panel.addView(version, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView email = new TextView(this);
        email.setText("UnicornioSoftwareCuba@gamil.com");
        email.setTextSize(12);
        email.setTextColor(SUAVE);
        email.setGravity(Gravity.CENTER);
        panel.addView(email, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView estado = new TextView(this);
        estado.setText("Cargando aplicación...");
        estado.setTextSize(14);
        estado.setTextColor(SUAVE);
        estado.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpEstado = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpEstado.topMargin = 16 * dp;
        lpEstado.bottomMargin = 10 * dp;
        panel.addView(estado, lpEstado);

        GradientDrawable riel = new GradientDrawable();
        riel.setCornerRadius(10 * dp);
        riel.setColor(BORDE);
        FrameLayout contenedor = new FrameLayout(this);
        contenedor.setBackground(riel);

        ProgresoDrawable relleno = new ProgresoDrawable();
        ProgressBar progreso = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progreso.setMax(100);
        progreso.setProgress(0);
        progreso.setProgressDrawable(relleno);
        contenedor.addView(progreso, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 16 * dp));
        panel.addView(contenedor, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 16 * dp));

        raiz.addView(panel, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        setContentView(raiz);

        ValueAnimator animator = ValueAnimator.ofInt(0, 100);
        animator.setDuration(1500);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                progreso.setProgress((int) animation.getAnimatedValue());
                relleno.setFase(animation.getAnimatedFraction());
            }
        });
        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                estado.setText("APLICACIÓN CARGADA. PRESIONE ENTRAR.");
                estado.setTextSize(18);
                estado.setTextColor(VERDE_BRILLO);
                estado.setTypeface(null, android.graphics.Typeface.BOLD);
                estado.setLetterSpacing(0.01f);
                estado.setAlpha(1f);
                estado.setTranslationY(0f);
                estado.setScaleX(1f);
                estado.setScaleY(1f);
                estado.setShadowLayer(12 * dp, 0, 0, android.graphics.Color.argb(150, 29, 233, 182));
                BrilloLetras brilloTexto = new BrilloLetras(estado, "APLICACIÓN CARGADA. PRESIONE ENTRAR.", VERDE_BRILLO);
                brilloTexto.iniciar();
                enterButton.setVisibility(View.VISIBLE);
                closeButton.setVisibility(View.VISIBLE);
                actionRow.setVisibility(View.VISIBLE);
                brilloBarrido.iniciar();
                contenedor.animate().alpha(0f).setDuration(250)
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                contenedor.setVisibility(View.GONE);
                            }
                        }).start();
            }
        });
        relleno.preparar(300 * dp, 16 * dp, 10 * dp);
        animator.start();
        contenedor.post(new Runnable() {
            @Override
            public void run() {
                if (contenedor.getWidth() > 0) {
                    relleno.preparar(contenedor.getWidth(), 16 * dp, 10 * dp);
                }
            }
        });

        enterButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
                finish();
            }
        });
        closeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.builder(SplashActivity.this).setTitle("Cerrar aplicación")
                        .setMessage("¿Seguro que desea Cerrar la Aplicación UnInvent® de Inventarios y ventas?")
                        .setPositiveButton("Sí", new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface dialogInterface, int i) {
                                finishAffinity();
                            }
                        })
                        .setNegativeButton("No", (android.content.DialogInterface.OnClickListener) null).show();
            }
        });
    }

    /** Barrido de luz que recorre el boton Entrar (brillo del diseno HTML). */
    private static class ShineView extends View {
        private final Paint pintura = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path camino = new Path();
        private final Path recorte = new Path();
        private final float radio;
        private float fase;
        private ValueAnimator animador;

        ShineView(Activity context, float radioPx) {
            super(context);
            radio = radioPx;
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void iniciar() {
            if (animador != null) return;
            animador = ValueAnimator.ofFloat(0f, 1f);
            animador.setDuration(2500);
            animador.setRepeatCount(ValueAnimator.INFINITE);
            animador.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    fase = (Float) animation.getAnimatedValue();
                    invalidate();
                }
            });
            animador.start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float t = Math.min(fase * 2f, 1f);
            float izquierda = (-1f + 2f * t) * w;
            float ancho = w * 0.6f;
            float inclinacion = h * 0.36f;

            camino.reset();
            camino.moveTo(izquierda + inclinacion, 0);
            camino.lineTo(izquierda + ancho + inclinacion, 0);
            camino.lineTo(izquierda + ancho, h);
            camino.lineTo(izquierda, h);
            camino.close();

            LinearGradient grad = new LinearGradient(izquierda, 0, izquierda + ancho, 0,
                    new int[]{0x00FFFFFF, 0x00FFFFFF, 0x8CFFFFFF, 0x00FFFFFF, 0x00FFFFFF},
                    new float[]{0f, 0.2f, 0.5f, 0.8f, 1f}, Shader.TileMode.CLAMP);
            pintura.setShader(grad);

            canvas.save();
            recorte.reset();
            recorte.addRoundRect(new RectF(0, 0, w, h), radio, radio, Path.Direction.CW);
            canvas.clipPath(recorte);
            canvas.drawPath(camino, pintura);
            canvas.restore();
        }
    }

    private static class ProgresoDrawable extends Drawable {
        private final Paint pintura = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint brilloPintura = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF recta = new RectF();
        private final Matrix matriz = new Matrix();
        private LinearGradient degradado;
        private LinearGradient brillo;
        private int ancho;
        private float radio;

        void preparar(int w, int h, float r) {
            ancho = Math.max(1, w);
            radio = r;
            degradado = new LinearGradient(0, 0, ancho, 0, COLOR_BARRA, null, Shader.TileMode.CLAMP);
            brillo = new LinearGradient(0, 0, ancho, 0,
                    new int[]{0x00000000, 0x40FFFFFF, 0x00000000}, null, Shader.TileMode.CLAMP);
            setBounds(0, 0, ancho, Math.max(1, h));
        }

        void setFase(float fase) {
            if (brillo == null) return;
            matriz.setTranslate((2f * fase - 1f) * ancho, 0);
            brillo.setLocalMatrix(matriz);
            invalidateSelf();
        }

        @Override
        public void draw(Canvas c) {
            if (degradado == null) return;
            int visible = getBounds().width() * getLevel() / 10000;
            c.save();
            c.clipRect(0, 0, visible, getBounds().height());
            recta.set(0, 0, getBounds().width(), getBounds().height());
            pintura.setShader(degradado);
            c.drawRoundRect(recta, radio, radio, pintura);
            brilloPintura.setShader(brillo);
            c.drawRoundRect(recta, radio, radio, brilloPintura);
            c.restore();
        }

        @Override
        protected boolean onLevelChange(int level) {
            invalidateSelf();
            return true;
        }

        @Override
        public void setAlpha(int alpha) { }

        @Override
        public void setColorFilter(ColorFilter cf) { }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}