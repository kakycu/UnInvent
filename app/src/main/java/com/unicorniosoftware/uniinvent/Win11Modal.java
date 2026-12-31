package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Modal nativo con el diseno Win11 Dark de la referencia HTML:
 * overlay oscuro, ventana #202020 con borde sutil, titlebar rojo #5c0a0a,
 * boton cerrar que se vuelve rojo al pulsar y animacion popIn.
 * No usa WebView: todo esta construido con vistas nativas de Android.
 */
final class Win11Modal extends Dialog {

    static final int MODAL_BG = 0xFF202020;
    static final int MODAL_BORDER = 0x14FFFFFF;
    static final int TITLEBAR_BG = 0xFF5C0A0A;
    static final int TITLEBAR_ICON = 0xFFFFD6D6;
    static final int TEXT_WHITE = 0xFFFFFFFF;
    static final int TEXT_MUTED = 0xFF9CA3AF;
    static final int TEXT_DIM = 0xFFA0A0A0;
    static final int YELLOW = 0xFFFBBF24;
    static final int CARD_BG = 0xFF2A2A2A;
    static final int CARD_PRESSED = 0xFF333333;
    static final int CARD_BORDER = 0x14FFFFFF;
    static final int CARD_PRESSED_BORDER = 0x29FFFFFF;
    static final int ICON_BG = 0xFF3A3A3A;
    static final int CHEVRON = 0xFF6B7280;
    static final int CLOSE_HOVER = 0xFFC42B1C;
    static final int CLOSE_ACTIVE = 0xFFA52216;
    static final int INPUT_BG = 0xFF2A2A2A;
    static final int INPUT_FOCUS_BG = 0xFF2D2D2D;
    static final int INPUT_BORDER = 0x1FFFFFFF;
    static final int INPUT_FOCUS_BORDER = 0xFF3B82F6;
    static final int INPUT_HINT = 0xFF6A6A6A;
    static final int BTN_SECONDARY_BG = 0xFF2D2D2D;
    static final int BTN_SECONDARY_PRESSED = 0xFF3A3A3A;
    static final int BTN_PRIMARY_BG = 0xFF2563EB;
    static final int BTN_PRIMARY_PRESSED = 0xFF1D4ED8;
    static final int BTN_DANGER_BG = 0xFFDC2626;
    static final int BTN_DANGER_PRESSED = 0xFFB91C1C;
    static final int BTN_BORDER = 0x17FFFFFF;
    static final int DANGER = 0xFFEF4444;

    private final Activity activity;
    private final LinearLayout body;
    private LinearLayout box;
    private boolean entranceAnimated = false;

    Win11Modal(Activity activity, String title, String iconGlyph) {
        super(activity);
        this.activity = activity;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        FrameLayout root = new FrameLayout(activity);
        root.setBackgroundColor(Color.TRANSPARENT);

        box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setColor(MODAL_BG);
        boxBg.setCornerRadius(dp(activity, 10.0f));
        boxBg.setStroke(dp(activity, 1.0f), MODAL_BORDER);
        box.setBackground(boxBg);
        box.setClipToOutline(true);
        box.setElevation(dp(activity, 18.0f));

        box.addView(buildTitlebar(activity, title, iconGlyph),
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View divider = new View(activity);
        divider.setBackgroundColor(MODAL_BORDER);
        box.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 1.0f)));

        body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(activity, 14.0f), dp(activity, 12.0f), dp(activity, 14.0f), dp(activity, 14.0f));
        box.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(box, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        setContentView(root);
    }

    LinearLayout body() {
        return body;
    }

    private View buildTitlebar(Activity activity, String title, String iconGlyph) {
        LinearLayout titlebar = new LinearLayout(activity);
        titlebar.setOrientation(LinearLayout.HORIZONTAL);
        titlebar.setGravity(Gravity.CENTER_VERTICAL);
        titlebar.setBackgroundColor(TITLEBAR_BG);
        titlebar.setPadding(dp(activity, 12.0f), dp(activity, 8.0f), dp(activity, 8.0f), dp(activity, 8.0f));

        LinearLayout titleInfo = new LinearLayout(activity);
        titleInfo.setOrientation(LinearLayout.HORIZONTAL);
        titleInfo.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        titlebar.addView(titleInfo, infoLp);

        TextView icon = fa(activity, iconGlyph == null ? "\uf54e" : iconGlyph, 11.0f, TITLEBAR_ICON);
        titleInfo.addView(icon, new LinearLayout.LayoutParams(dp(activity, 16.0f), ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView titleView = text(activity, title == null ? "" : title, 12.0f, TEXT_WHITE, true);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        titleLp.leftMargin = dp(activity, 6.0f);
        titleInfo.addView(titleView, titleLp);

        TextView closeBtn = fa(activity, "\uf00d", 12.0f, TEXT_DIM);
        closeBtn.setGravity(Gravity.CENTER);
        StateListDrawable closeBg = new StateListDrawable();
        closeBg.addState(new int[]{android.R.attr.state_pressed}, round(activity, CLOSE_ACTIVE, 4.0f, 0, 0));
        closeBg.addState(new int[]{android.R.attr.state_focused}, round(activity, CLOSE_HOVER, 4.0f, 0, 0));
        closeBg.addState(new int[]{}, round(activity, Color.TRANSPARENT, 4.0f, 0, 0));
        closeBtn.setBackground(closeBg);
        closeBtn.setTextColor(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_pressed}, new int[]{android.R.attr.state_focused}, new int[]{}},
                new int[]{TEXT_WHITE, TEXT_WHITE, TEXT_DIM}));
        closeBtn.setClickable(true);
        closeBtn.setFocusable(true);
        closeBtn.setContentDescription("cerrar_modal");
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(dp(activity, 24.0f), dp(activity, 24.0f));
        closeLp.leftMargin = dp(activity, 6.0f);
        titlebar.addView(closeBtn, closeLp);
        return titlebar;
    }

    @Override
    protected void onStart() {
        super.onStart();
        Window window = getWindow();
        if (window == null) {
            return;
        }
        int screenWidth = activity.getResources().getDisplayMetrics().widthPixels;
        int width = Math.min(Math.max(1, screenWidth - dp(activity, 32.0f)), dp(activity, 320.0f));
        WindowManager.LayoutParams lp = window.getAttributes();
        lp.width = width;
        lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        lp.dimAmount = 0.55f;
        lp.gravity = Gravity.CENTER;
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setAttributes(lp);
    }

    @Override
    public void show() {
        super.show();
        if (box == null || entranceAnimated) {
            return;
        }
        entranceAnimated = true;
        box.setAlpha(0.0f);
        box.setScaleX(0.9f);
        box.setScaleY(0.9f);
        box.animate()
                .alpha(1.0f)
                .scaleX(1.0f)
                .scaleY(1.0f)
                .setDuration(200L)
                .setInterpolator(new OvershootInterpolator(1.15f))
                .start();
    }

    /** Muestra el modal y abre el teclado para el campo indicado. */
    void showForInput(final EditText input) {
        Window window = getWindow();
        if (window != null) {
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        show();
        if (input == null) {
            return;
        }
        input.requestFocus();
        input.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
                    }
                } catch (Exception ignored) {
                }
            }
        }, 150L);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            cancel();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    // ==================== Helpers visuales ====================

    static int dp(Context context, float value) {
        return Ui.dp(context, value);
    }

    static GradientDrawable round(Context context, int color, float radiusDp, int strokeColor, float strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(context, radiusDp));
        if (strokeColor != 0) {
            g.setStroke(dp(context, Math.max(1.0f, strokeDp)), strokeColor);
        }
        return g;
    }

    static StateListDrawable pressable(Context context, int normal, int pressed, float radiusDp,
                                       int normalBorder, int pressedBorder) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed},
                round(context, pressed, radiusDp, pressedBorder, 1.0f));
        states.addState(new int[]{android.R.attr.state_focused},
                round(context, pressed, radiusDp, pressedBorder, 1.0f));
        states.addState(new int[]{}, round(context, normal, radiusDp, normalBorder, 1.0f));
        return states;
    }

    static TextView text(Context context, String value, float sizeSp, int color, boolean medium) {
        TextView tv = new TextView(context);
        tv.setText(value == null ? "" : value);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setTextColor(color);
        tv.setTypeface(Typeface.create(medium ? "sans-serif-medium" : "sans-serif",
                medium ? Typeface.BOLD : Typeface.NORMAL));
        tv.setIncludeFontPadding(false);
        return tv;
    }

    static TextView fa(Context context, String glyph, float sizeSp, int color) {
        TextView tv = new TextView(context);
        tv.setText(glyph == null ? "" : glyph);
        tv.setTypeface(Ui.fa(context));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setTextColor(color);
        tv.setGravity(Gravity.CENTER);
        tv.setIncludeFontPadding(false);
        return tv;
    }

    static EditText input(Activity activity, String hint, String initial, int maxLength) {
        final EditText input = new EditText(activity);
        input.setHint(hint == null ? "" : hint);
        input.setText(initial == null ? "" : initial);
        input.setHintTextColor(INPUT_HINT);
        input.setTextColor(TEXT_WHITE);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        input.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        input.setSingleLine(true);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        if (maxLength > 0) {
            input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(maxLength)});
        }
        final GradientDrawable normal = round(activity, INPUT_BG, 6.0f, INPUT_BORDER, 1.0f);
        final GradientDrawable focused = round(activity, INPUT_FOCUS_BG, 6.0f, INPUT_FOCUS_BORDER, 1.0f);
        input.setBackground(normal);
        input.setPadding(dp(activity, 12.0f), dp(activity, 10.0f), dp(activity, 12.0f), dp(activity, 10.0f));
        input.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                v.setBackground(hasFocus ? focused : normal);
            }
        });
        return input;
    }

    static TextView button(Activity activity, String label, String glyph, int normalBg, int pressedBg, int textColor) {
        TextView btn = new TextView(activity);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        btn.setTextColor(textColor);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        btn.setGravity(Gravity.CENTER);
        btn.setIncludeFontPadding(false);
        btn.setSingleLine(true);
        btn.setBackground(pressable(activity, normalBg, pressedBg, 6.0f, BTN_BORDER, BTN_BORDER));
        btn.setPadding(dp(activity, 10.0f), dp(activity, 9.0f), dp(activity, 10.0f), dp(activity, 9.0f));
        btn.setClickable(true);
        btn.setFocusable(true);
        if (glyph != null && !glyph.isEmpty()) {
            Ui.iconText(btn, glyph, label == null ? "" : label);
        } else {
            btn.setText(label == null ? "" : label);
        }
        return btn;
    }
}
