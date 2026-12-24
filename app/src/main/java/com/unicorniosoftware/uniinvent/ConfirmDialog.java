package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/* Confirmacion modal nativa con el diseno del mockup (titulo, cuerpo y pie). */
public final class ConfirmDialog {

    private ConfirmDialog() {
    }

    public static Dialog show(final Activity a, String title, String message, String question,
                              String warning, String cancelText, String confirmText,
                              final Runnable onConfirm) {
        final Dialog dialog = new Dialog(a);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        dialog.setTitle(title);

        boolean dark = Ui.isDark(a);
        int bg = dark ? 0xFF202020 : 0xFFF3F3F3;
        int titleTop = dark ? 0xFF1C1C1C : 0xFFEDEDED;
        int titleBottom = dark ? 0xFF161616 : 0xFFE4E4E4;
        int footerBg = dark ? 0xFF1B1B1B : 0xFFEBEBEB;
        int border = dark ? 0x17FFFFFF : 0x14000000;
        int titleColor = dark ? 0xFFF1F1F1 : 0xFF1F1F1F;
        int bodyColor = dark ? 0xFFD2D2D2 : 0xFF3A3A3A;
        int infoColor = dark ? 0xFF4CC2FF : 0xFF0078D4;
        int btnBg = dark ? 0xFF2D2D2D : 0xFFFDFDFD;
        int btnStroke = dark ? 0x1AFFFFFF : 0x1F000000;
        int cancelColor = dark ? 0xFFE6E6E6 : 0xFF1F1F1F;
        int accent = 0xFFFFD400;

        FrameLayout root = new FrameLayout(a);
        root.setPadding(dp(a, 24), dp(a, 24), dp(a, 24), dp(a, 24));
        int screen = a.getResources().getDisplayMetrics().widthPixels;
        int width = Math.min(dp(a, 540), Math.max(dp(a, 280), screen - dp(a, 48)));
        boolean narrow = width < dp(a, 460);

        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setColor(bg);
        boxBg.setCornerRadius(dp(a, 8));
        boxBg.setStroke(dp(a, 1), border);
        box.setBackground(boxBg);
        box.setClipToOutline(true);
        root.addView(box, new FrameLayout.LayoutParams(width, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        LinearLayout titlebar = new LinearLayout(a);
        titlebar.setOrientation(LinearLayout.HORIZONTAL);
        titlebar.setGravity(Gravity.CENTER_VERTICAL);
        titlebar.setPadding(dp(a, 14), 0, 0, 0);
        titlebar.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{titleTop, titleBottom}));
        box.addView(titlebar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 40)));

        titlebar.addView(icon(a, "\uf05a", infoColor, 15f), new LinearLayout.LayoutParams(dp(a, 20), dp(a, 20)));

        TextView titleView = label(a, title, 13f, titleColor, true);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tp.leftMargin = dp(a, 10);
        titlebar.addView(titleView, tp);

        TextView close = icon(a, "\uf00d", dark ? 0xFFE8E8E8 : 0xFF1F1F1F, 12f);
        close.setBackground(new RippleDrawable(ColorStateList.valueOf(0x66C42B1C), null, null));
        close.setClickable(true);
        close.setFocusable(true);
        close.setContentDescription("Cerrar");
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        titlebar.addView(close, new LinearLayout.LayoutParams(dp(a, 46), dp(a, 40)));

        box.addView(divider(a, border), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 1)));

        LinearLayout content = new LinearLayout(a);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(a, 24), dp(a, 22), dp(a, 24), dp(a, 20));
        if (message != null) {
            content.addView(label(a, message, 14f, bodyColor, false));
        }
        if (question != null) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(a, 12);
            content.addView(label(a, question, 14f, accent, true), lp);
        }
        if (warning != null) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(a, 12);
            content.addView(label(a, warning, 14f, bodyColor, false), lp);
        }
        box.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        box.addView(divider(a, border), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 1)));

        LinearLayout footer = new LinearLayout(a);
        footer.setOrientation(narrow ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        footer.setBackgroundColor(footerBg);
        footer.setPadding(dp(a, 24), dp(a, 14), dp(a, 24), dp(a, 14));

        String cancelGlyph = Ui.faGlyphFor(cancelText);
        if (cancelGlyph == null || cancelGlyph.isEmpty()) {
            cancelGlyph = "\uf00d";
        }
        String confirmGlyph = Ui.faGlyphFor(confirmText);
        if (confirmGlyph == null || confirmGlyph.isEmpty()) {
            confirmGlyph = "\uf071";
        }
        View cancel = button(a, cancelText, cancelGlyph, btnBg, btnStroke, cancelColor, 0xFFFF8A80, narrow, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        View confirm = button(a, confirmText, confirmGlyph, accent, 0, 0xFF1A1A1A, 0xFF1A1A1A, narrow, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                if (onConfirm != null) {
                    onConfirm.run();
                }
            }
        });
        if (narrow) {
            footer.addView(confirm, params(a, true, 0));
            footer.addView(cancel, params(a, true, 10));
        } else {
            footer.addView(cancel, params(a, false, 0));
            footer.addView(confirm, params(a, false, 10));
        }
        box.addView(footer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        dialog.setContentView(root);
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.dimAmount = 0.45f;
            window.setAttributes(lp);
        }
        return dialog;
    }

    private static int dp(Context c, float v) {
        return Ui.dp(c, v);
    }

    private static TextView icon(Context c, String glyph, int color, float size) {
        TextView v = new TextView(c);
        v.setText(glyph);
        v.setTypeface(Ui.fa(c));
        v.setTextSize(2, size);
        v.setTextColor(color);
        v.setGravity(Gravity.CENTER);
        v.setIncludeFontPadding(false);
        return v;
    }

    private static TextView label(Context c, String text, float size, int color, boolean bold) {
        TextView v = new TextView(c);
        v.setText(text);
        v.setTextSize(2, size);
        v.setTextColor(color);
        v.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        v.setLineSpacing(0f, 1.35f);
        return v;
    }

    private static View divider(Context c, int color) {
        View v = new View(c);
        v.setBackgroundColor(color);
        return v;
    }

    private static LinearLayout.LayoutParams params(Context c, boolean narrow, int margin) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(narrow ? ViewGroup.LayoutParams.MATCH_PARENT : ViewGroup.LayoutParams.WRAP_CONTENT, dp(c, 34));
        if (margin > 0) {
            if (narrow) {
                lp.topMargin = dp(c, margin);
            } else {
                lp.leftMargin = dp(c, margin);
            }
        }
        return lp;
    }

    private static View button(Context c, String text, String glyph, int bgColor, int stroke, int textColor, int iconColor, boolean stretch, View.OnClickListener click) {
        LinearLayout b = new LinearLayout(c);
        b.setOrientation(LinearLayout.HORIZONTAL);
        b.setGravity(Gravity.CENTER);
        b.setMinimumWidth(dp(c, 132));
        b.setPadding(dp(c, 16), 0, dp(c, 16), 0);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(c, 6));
        if (stroke != 0) {
            bg.setStroke(dp(c, 1), stroke);
        }
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(isLight(bgColor) ? 0x33000000 : 0x33FFFFFF), bg, null));
        b.setClickable(true);
        b.setFocusable(true);
        b.setContentDescription(text);
        b.addView(icon(c, glyph, iconColor, 12f));
        TextView t = label(c, text, 13f, textColor, true);
        t.setLetterSpacing(0.03f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(c, 8);
        b.addView(t, lp);
        b.setOnClickListener(click);
        return b;
    }

    private static boolean isLight(int color) {
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0 > 0.6;
    }
}
