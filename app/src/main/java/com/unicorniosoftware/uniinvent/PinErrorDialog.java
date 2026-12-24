package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Modal nativo de error de PIN con el diseño del mockup HTML:
 * ventana oscura estilo Windows 11, barra de titulo azul, icono rojo de error
 * y boton «Aceptar» con icono de verificacion.
 */
public final class PinErrorDialog extends Dialog {
    private static final int WIN_BG = 0xFF202020;
    private static final int WIN_BORDER = 0xFF2E2E2E;
    private static final int TITLE_BG = 0xFF0B3A6E;
    private static final int TITLE_LINE = 0xFF0E4A8A;
    private static final int TITLE_TEXT = 0xFFEAF2FB;
    private static final int CLOSE_ICON = 0xFFCFD8E3;
    private static final int CLOSE_HOVER_BG = 0xFFC42B1C;
    private static final int BODY_TITLE = 0xFFFFFFFF;
    private static final int BODY_TEXT = 0xFFB8B8B8;
    private static final int ERROR_RED = 0xFFE81123;
    private static final int BTN_BG = 0xFF0B3A6E;
    private static final int BTN_BORDER = 0xFF124D8C;
    private static final int BTN_HOVER_BG = 0xFF0E4A8A;
    private static final int BTN_HOVER_BORDER = 0xFF1A5FA8;
    private static final int BTN_PRESSED_BG = 0xFF0A2F5A;
    private static final int BTN_FOCUS = 0xFF4A9EFF;

    private View windowBox;
    private View acceptButton;
    private boolean animated = false;

    private PinErrorDialog(Activity activity) {
        super(activity);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(false);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        build();
    }

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        new PinErrorDialog(activity).show();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event != null && event.getAction() == KeyEvent.ACTION_UP
                && event.getKeyCode() == KeyEvent.KEYCODE_ESCAPE) {
            dismiss();
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    @Override
    protected void onStart() {
        super.onStart();
        Window window = getWindow();
        if (window != null) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.dimAmount = 0.0f;
            window.setAttributes(lp);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        if (this.windowBox != null && !this.animated) {
            this.animated = true;
            this.windowBox.post(new Runnable() {
                @Override
                public void run() {
                    if (PinErrorDialog.this.windowBox == null) {
                        return;
                    }
                    PinErrorDialog.this.windowBox.animate()
                            .alpha(1.0f)
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(200L)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                }
            });
        }
        if (this.acceptButton != null) {
            this.acceptButton.post(new Runnable() {
                @Override
                public void run() {
                    if (PinErrorDialog.this.acceptButton != null && isShowing()) {
                        PinErrorDialog.this.acceptButton.requestFocus();
                    }
                }
            });
        }
    }

    private int dp(float value) {
        return Ui.dp(getContext(), value);
    }

    private void build() {
        final Context context = getContext();
        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(0x8C000000); // rgba(0,0,0,.55)
        root.setClickable(true);
        root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        int boxWidth = Math.min(Math.round(screenWidth * 0.92f), dp(340.0f));

        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setClickable(true);
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setColor(WIN_BG);
        boxBg.setCornerRadius(dp(8.0f));
        boxBg.setStroke(dp(1.0f), WIN_BORDER);
        box.setBackground(boxBg);
        box.setClipToOutline(true);
        box.setElevation(dp(24.0f));
        box.setAlpha(0.0f);
        box.setScaleX(0.96f);
        box.setScaleY(0.96f);
        this.windowBox = box;
        root.addView(box, new FrameLayout.LayoutParams(boxWidth, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        // ---------- Barra de titulo ----------
        LinearLayout titlebar = new LinearLayout(context);
        titlebar.setOrientation(LinearLayout.HORIZONTAL);
        titlebar.setGravity(Gravity.CENTER_VERTICAL);
        titlebar.setPadding(dp(10.0f), 0, 0, 0);
        GradientDrawable titleBg = new GradientDrawable();
        titleBg.setColor(TITLE_BG);
        float r = dp(8.0f);
        titleBg.setCornerRadii(new float[]{r, r, r, r, 0.0f, 0.0f, 0.0f, 0.0f});
        titlebar.setBackground(titleBg);
        box.addView(titlebar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(32.0f)));

        titlebar.addView(new AlertCircleView(context, ERROR_RED), new LinearLayout.LayoutParams(dp(13.0f), dp(13.0f)));

        TextView title = new TextView(context);
        title.setText("Error de verificación");
        title.setTextColor(TITLE_TEXT);
        title.setTextSize(2, 12.0f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setIncludeFontPadding(false);
        title.setSingleLine(true);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        titleLp.leftMargin = dp(7.0f);
        titlebar.addView(title, titleLp);

        final FrameLayout close = new FrameLayout(context);
        close.setClickable(true);
        close.setFocusable(true);
        close.setContentDescription("Cerrar");
        GradientDrawable closeBg = new GradientDrawable();
        closeBg.setColor(CLOSE_HOVER_BG);
        GradientDrawable closeClear = new GradientDrawable();
        closeClear.setColor(Color.TRANSPARENT);
        StateListDrawable closeStates = new StateListDrawable();
        closeStates.addState(new int[]{android.R.attr.state_pressed}, closeBg);
        closeStates.addState(new int[]{android.R.attr.state_hovered}, closeBg);
        closeStates.addState(new int[]{}, closeClear);
        close.setBackground(closeStates);
        ColorStateList xColors = new ColorStateList(
                new int[][]{
                        new int[]{android.R.attr.state_pressed},
                        new int[]{android.R.attr.state_hovered},
                        new int[]{}
                },
                new int[]{Color.WHITE, Color.WHITE, CLOSE_ICON});
        XIconView xIcon = new XIconView(context, xColors);
        close.addView(xIcon, new FrameLayout.LayoutParams(dp(10.0f), dp(10.0f), Gravity.CENTER));
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        titlebar.addView(close, new LinearLayout.LayoutParams(dp(42.0f), dp(32.0f)));

        View titleLine = new View(context);
        titleLine.setBackgroundColor(TITLE_LINE);
        box.addView(titleLine, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1.0f)));

        // ---------- Cuerpo ----------
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.HORIZONTAL);
        body.setPadding(dp(16.0f), dp(14.0f), dp(16.0f), dp(4.0f));
        box.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        body.addView(new AlertCircleView(context, ERROR_RED), new LinearLayout.LayoutParams(dp(28.0f), dp(28.0f)));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(1.0f), 0, 0);
        LinearLayout.LayoutParams contentLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        contentLp.leftMargin = dp(12.0f);
        body.addView(content, contentLp);

        TextView heading = new TextView(context);
        heading.setText("PIN incorrecto");
        heading.setTextColor(BODY_TITLE);
        heading.setTextSize(2, 14.0f);
        heading.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        heading.setIncludeFontPadding(false);
        LinearLayout.LayoutParams headingLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        headingLp.bottomMargin = dp(3.0f);
        content.addView(heading, headingLp);

        TextView message = new TextView(context);
        message.setText("PIN introducido es incorrecto, verifique y reintente nuevamente.");
        message.setTextColor(BODY_TEXT);
        message.setTextSize(2, 12.5f);
        message.setLineSpacing(0.0f, 1.45f);
        message.setIncludeFontPadding(false);
        content.addView(message, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // ---------- Pie ----------
        LinearLayout footer = new LinearLayout(context);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        footer.setPadding(dp(16.0f), dp(10.0f), dp(16.0f), dp(14.0f));
        box.addView(footer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout accept = new LinearLayout(context);
        accept.setOrientation(LinearLayout.HORIZONTAL);
        accept.setGravity(Gravity.CENTER);
        accept.setClickable(true);
        accept.setFocusable(true);
        accept.setFocusableInTouchMode(true);
        accept.setContentDescription("Aceptar");
        accept.setMinimumWidth(dp(80.0f));
        accept.setPadding(dp(16.0f), dp(6.0f), dp(16.0f), dp(6.0f));
        accept.setBackground(acceptBackground());
        accept.addView(new CheckIconView(context), new LinearLayout.LayoutParams(dp(14.0f), dp(14.0f)));

        TextView acceptText = new TextView(context);
        acceptText.setText("Aceptar");
        acceptText.setTextColor(Color.WHITE);
        acceptText.setTextSize(2, 12.5f);
        acceptText.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        acceptText.setIncludeFontPadding(false);
        acceptText.setSingleLine(true);
        LinearLayout.LayoutParams acceptTextLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        acceptTextLp.leftMargin = dp(6.0f);
        accept.addView(acceptText, acceptTextLp);
        accept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        footer.addView(accept, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        this.acceptButton = accept;

        if (Build.VERSION.SDK_INT >= 26) {
            accept.setDefaultFocusHighlightEnabled(false);
        }
        root.setClipChildren(false);
        root.setClipToPadding(false);
        setContentView(root);
    }

    private StateListDrawable acceptBackground() {
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(BTN_BG);
        normal.setCornerRadius(dp(5.0f));
        normal.setStroke(dp(1.0f), BTN_BORDER);

        GradientDrawable hover = new GradientDrawable();
        hover.setColor(BTN_HOVER_BG);
        hover.setCornerRadius(dp(5.0f));
        hover.setStroke(dp(1.0f), BTN_HOVER_BORDER);

        GradientDrawable pressed = new GradientDrawable();
        pressed.setColor(BTN_PRESSED_BG);
        pressed.setCornerRadius(dp(5.0f));
        pressed.setStroke(dp(1.0f), BTN_BORDER);

        GradientDrawable focused = new GradientDrawable();
        focused.setColor(BTN_HOVER_BG);
        focused.setCornerRadius(dp(5.0f));
        focused.setStroke(dp(2.0f), BTN_FOCUS);

        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, pressed);
        states.addState(new int[]{android.R.attr.state_focused}, focused);
        states.addState(new int[]{android.R.attr.state_hovered}, hover);
        states.addState(new int[]{}, normal);
        return states;
    }

    /** Icono circular rojo con signo de exclamacion (SVG 32x32 del diseno). */
    private static final class AlertCircleView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int color;

        AlertCircleView(Context context, int color) {
            super(context);
            this.color = color;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;
            float s = Math.min(w, h);
            float cx = w / 2.0f;
            float cy = h / 2.0f;

            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(this.color);
            canvas.drawCircle(cx, cy, s / 2.0f, this.paint);

            this.paint.setColor(Color.WHITE);
            this.paint.setStrokeCap(Paint.Cap.ROUND);
            this.paint.setStrokeWidth(s * (3.0f / 32.0f));
            canvas.drawLine(cx, cy + s * (8.0f / 32.0f - 0.5f), cx, cy + s * (18.0f / 32.0f - 0.5f), this.paint);
            this.paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(cx, cy + s * (23.5f / 32.0f - 0.5f), s * (1.8f / 32.0f), this.paint);
        }
    }

    /** Icono X de cerrar (SVG 10x10 del diseno). */
    private static final class XIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final ColorStateList colors;

        XIconView(Context context, ColorStateList colors) {
            super(context);
            this.colors = colors;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;
            float s = Math.min(w, h);
            float ox = (w - s) / 2.0f;
            float oy = (h - s) / 2.0f;
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeCap(Paint.Cap.ROUND);
            this.paint.setStrokeWidth(s * (1.2f / 10.0f));
            this.paint.setColor(this.colors.getColorForState(getDrawableState(), CLOSE_ICON));
            canvas.drawLine(ox + s * 0.1f, oy + s * 0.1f, ox + s * 0.9f, oy + s * 0.9f, this.paint);
            canvas.drawLine(ox + s * 0.9f, oy + s * 0.1f, ox + s * 0.1f, oy + s * 0.9f, this.paint);
        }
    }

    /** Icono de verificacion del boton Aceptar (SVG 16x16 del diseno). */
    private static final class CheckIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        CheckIconView(Context context) {
            super(context);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;
            float s = Math.min(w, h);
            float ox = (w - s) / 2.0f;
            float oy = (h - s) / 2.0f;
            this.path.reset();
            this.path.moveTo(ox + s * (3.5f / 16.0f), oy + s * (8.5f / 16.0f));
            this.path.lineTo(ox + s * (6.5f / 16.0f), oy + s * (11.5f / 16.0f));
            this.path.lineTo(ox + s * (12.5f / 16.0f), oy + s * (4.5f / 16.0f));
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeCap(Paint.Cap.ROUND);
            this.paint.setStrokeJoin(Paint.Join.ROUND);
            this.paint.setStrokeWidth(s * (1.8f / 16.0f));
            this.paint.setColor(Color.WHITE);
            canvas.drawPath(this.path, this.paint);
        }
    }
}
