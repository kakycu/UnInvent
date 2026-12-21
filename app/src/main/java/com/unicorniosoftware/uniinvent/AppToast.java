package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/* Toasts con titlebar por tipo, barra de progreso, boton de cerrar y 8 segundos de duracion. */
public final class AppToast {
    private static final int DURATION = 8000;
    private static final int TYPE_DEFAULT = 0;
    private static final int TYPE_INFO = 1;
    private static final int TYPE_SUCCESS = 2;
    private static final int TYPE_WARNING = 3;
    private static final int TYPE_ERROR = 4;
    private static final List<Entry> ACTIVE = new ArrayList<>();

    private static final int[] ACCENT = {0xFF6D5EFC, 0xFF3B82F6, 0xFF10B981, 0xFFF59E0B, 0xFFEF4444};
    private static final int[] ACCENT2 = {0xFFA855F7, 0xFF6366F1, 0xFF059669, 0xFFD97706, 0xFFDC2626};
    private static final int[] TITLE_TOP = {0xFF4B3FB8, 0xFF2563EB, 0xFF059669, 0xFFD97706, 0xFFDC2626};
    private static final int[] TITLE_BOTTOM = {0xFF3A2F8F, 0xFF1D4ED8, 0xFF047857, 0xFFB45309, 0xFFB91C1C};
    private static final int[] BORDER = {0xFF5B4FD0, 0xFF3B82F6, 0xFF10B981, 0xFFF59E0B, 0xFFEF4444};
    private static final String[] GLYPH = {"\uf0f3", "\uf05a", "\uf058", "\uf071", "\uf06a"};
    private static final String[] TITLE = {"Notificación", "Información", "Éxito", "Advertencia", "Error"};

    private AppToast() {
    }

    private static class Entry {
        Dialog dialog;
        View view;
        Handler handler;
        boolean dismissed;
        boolean removed;
        int height;
    }

    public static void show(Context context, String message) {
        Activity activity = findActivity(context);
        if (activity == null || activity.isFinishing()) {
            return;
        }
        final String text = message == null ? "" : message;
        final int type = classify(text);
        try {
            final Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(false);
            dialog.setCanceledOnTouchOutside(false);
            Window dialogWindow = dialog.getWindow();
            if (dialogWindow != null) {
                dialogWindow.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }
            final LinearLayout card = buildCard(activity, type, text);
            dialog.setContentView(card);

            final Entry entry = new Entry();
            entry.dialog = dialog;
            entry.view = card;
            ACTIVE.add(entry);
            View close = card.findViewWithTag("uniinvent_toast_close");
            if (close != null) {
                close.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dismiss(entry, true);
                    }
                });
            }
            card.setClickable(true);
            card.setFocusable(true);
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dismiss(entry, true);
                }
            });
            dialog.show();
            Window window = dialog.getWindow();
            int screenWidth = activity.getResources().getDisplayMetrics().widthPixels;
            int width = Math.min(dp(activity, 360.0f), screenWidth - dp(activity, 24.0f));
            if (window != null) {
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.width = width;
                lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                lp.gravity = Gravity.CENTER;
                lp.flags |= WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
                lp.dimAmount = 0.0f;
                lp.x = 0;
                lp.y = 0;
                window.setAttributes(lp);
            }
            relayout(activity);

            card.setTranslationX(dp(activity, 40.0f));
            card.animate().translationX(0.0f).setDuration(280L).setInterpolator(new DecelerateInterpolator()).start();
            card.post(new Runnable() {
                @Override
                public void run() {
                    entry.height = card.getHeight();
                    relayout(activity);
                }
            });

            final View bar = card.findViewWithTag("uniinvent_toast_bar");
            final Handler handler = new Handler(Looper.getMainLooper());
            entry.handler = handler;
            if (bar != null) {
                bar.setPivotX(0.0f);
                final long startTime = SystemClock.uptimeMillis();
                final Runnable tick = new Runnable() {
                    @Override
                    public void run() {
                        if (entry.dismissed) {
                            return;
                        }
                        long elapsed = SystemClock.uptimeMillis() - startTime;
                        float remaining = Math.max(0.0f, 1.0f - ((float) elapsed / (float) DURATION));
                        bar.setScaleX(remaining);
                        if (elapsed >= DURATION) {
                            dismiss(entry, true);
                        } else {
                            handler.postDelayed(this, 50L);
                        }
                    }
                };
                handler.post(tick);
            }
        } catch (Exception e) {
            try {
                Toast r = Toast.makeText(context, text, Toast.LENGTH_LONG);
                            r.setGravity(Gravity.CENTER, 0, 0);
                            r.show();
            } catch (Exception ignored) {
            }
        }
    }

    private static LinearLayout buildCard(final Activity activity, int type, String message) {
        boolean dark = Ui.isDark(activity);
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(dark ? 0xFF232332 : 0xFFFFFFFF);
        bg.setCornerRadius(dp(activity, 12.0f));
        bg.setStroke(dp(activity, 1.0f), dark ? 0xFF3A3A55 : 0xFFD1D5DB);
        card.setBackground(bg);
        card.setClipToOutline(true);

        // Titlebar
        GradientDrawable headerBg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{TITLE_TOP[type], TITLE_BOTTOM[type]});
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackground(headerBg);
        header.setPadding(dp(activity, 12.0f), 0, dp(activity, 6.0f), 0);
        card.addView(header, new LinearLayout.LayoutParams(-1, dp(activity, 38.0f)));

        TextView icon = new TextView(activity);
        icon.setText(GLYPH[type]);
        icon.setTypeface(Ui.fa(activity));
        icon.setTextColor(Color.WHITE);
        icon.setTextSize(2, 10.0f);
        icon.setGravity(Gravity.CENTER);
        icon.setIncludeFontPadding(false);
        GradientDrawable iconBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{ACCENT[type], ACCENT2[type]});
        iconBg.setCornerRadius(dp(activity, 6.0f));
        icon.setBackground(iconBg);
        header.addView(icon, new LinearLayout.LayoutParams(dp(activity, 20.0f), dp(activity, 20.0f)));

        TextView title = new TextView(activity);
        title.setText(TITLE[type]);
        title.setTextColor(0xFFF0F0FF);
        title.setTextSize(2, 12.5f);
        title.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        titleParams.leftMargin = dp(activity, 10.0f);
        header.addView(title, titleParams);

        TextView close = new TextView(activity);
        close.setText("\uf00d");
        close.setTypeface(Ui.fa(activity));
        close.setTextColor(0xBFFFFFFF);
        close.setTextSize(2, 12.0f);
        close.setGravity(Gravity.CENTER);
        close.setIncludeFontPadding(false);
        close.setBackground(Ui.ripple(activity, 0, 6.0f, 0x33FFFFFF));
        close.setClickable(true);
        close.setFocusable(true);
        close.setContentDescription("cerrar_toast");
        close.setTag("uniinvent_toast_close");
        LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(dp(activity, 26.0f), dp(activity, 26.0f));
        closeParams.leftMargin = dp(activity, 4.0f);
        header.addView(close, closeParams);

        View line = new View(activity);
        line.setBackgroundColor(BORDER[type]);
        card.addView(line, new LinearLayout.LayoutParams(-1, dp(activity, 1.0f)));

        // Cuerpo
        TextView body = new TextView(activity);
        body.setText(message);
        body.setTextColor(dark ? 0xFFC8C8D8 : 0xFF1F2937);
        body.setTextSize(2, 13.5f);
        body.setLineSpacing(dp(activity, 3.0f), 1.15f);
        body.setPadding(dp(activity, 14.0f), dp(activity, 12.0f), dp(activity, 14.0f), dp(activity, 14.0f));
        card.addView(body, new LinearLayout.LayoutParams(-1, -2));

        // Barra de progreso
        FrameLayout progressBox = new FrameLayout(activity);
        progressBox.setBackgroundColor(dark ? 0xFF1A1A28 : 0xFFE5E7EB);
        card.addView(progressBox, new LinearLayout.LayoutParams(-1, dp(activity, 3.0f)));
        View bar = new View(activity);
        bar.setTag("uniinvent_toast_bar");
        GradientDrawable barBg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{ACCENT[type], ACCENT2[type]});
        bar.setBackground(barBg);
        progressBox.addView(bar, new FrameLayout.LayoutParams(-1, -1));

        return card;
    }

    private static void dismiss(final Entry entry, boolean animate) {
        if (entry.dismissed) {
            return;
        }
        entry.dismissed = true;
        if (entry.handler != null) {
            entry.handler.removeCallbacksAndMessages(null);
        }
        final Context context = entry.view.getContext();
        if (animate) {
            View view = entry.view;
            view.animate()
                    .translationX(view.getWidth() + dp(context, 40.0f))
                    .alpha(0.0f)
                    .setDuration(220L)
                    .setInterpolator(new AccelerateInterpolator())
                    .start();
            view.postDelayed(new Runnable() {
                @Override
                public void run() {
                    remove(entry);
                }
            }, 220L);
        } else {
            remove(entry);
        }
    }

    private static void remove(Entry entry) {
        if (entry.removed) {
            return;
        }
        entry.removed = true;
        try {
            if (entry.dialog.isShowing()) {
                entry.dialog.dismiss();
            }
        } catch (Exception ignored) {
        }
        ACTIVE.remove(entry);
        Context context = entry.view.getContext();
        if (!ACTIVE.isEmpty() && context != null) {
            relayout(context);
        }
    }

    private static void relayout(Context context) {
        int gap = dp(context, 12.0f);
        int total = 0;
        for (Entry entry : ACTIVE) {
            total += (entry.height > 0 ? entry.height : dp(context, 112.0f)) + gap;
        }
        if (!ACTIVE.isEmpty()) {
            total -= gap;
        }
        int y = -total / 2;
        for (Entry entry : ACTIVE) {
            int h = entry.height > 0 ? entry.height : dp(context, 112.0f);
            try {
                Window window = entry.dialog.getWindow();
                if (window != null) {
                    WindowManager.LayoutParams lp = window.getAttributes();
                    lp.y = y + (h / 2);
                    window.setAttributes(lp);
                }
            } catch (Exception ignored) {
            }
            y += h + gap;
        }
    }

    private static int classify(String message) {
        String s = message == null ? "" : message.toLowerCase(new Locale("es", "ES"));
        if (s.contains("error") || s.contains("no se pudo") || s.contains("inválid") || s.contains("invalid")
                || s.contains("debe ser") || s.contains("debe ") || s.contains("escribe ") || s.contains("ya existe")
                || s.contains("no puede") || s.contains("mayor que 0") || s.contains("menor que")
                || s.contains("no encontrado") || s.contains("no hay un explorador") || s.contains("stock insuficiente")) {
            return TYPE_ERROR;
        }
        if (s.contains("vacío") || s.contains("vacio") || s.contains("no hay") || s.contains("sin resultados")) {
            return TYPE_WARNING;
        }
        if (s.contains("cread") || s.contains("guardad") || s.contains("actualizad") || s.contains("registrad")
                || s.contains("eliminad") || s.contains("copiad") || s.contains("exportad") || s.contains("importad")
                || s.contains("borrad") || s.contains("listo")) {
            return TYPE_SUCCESS;
        }
        return TYPE_INFO;
    }

    private static Activity findActivity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) {
                return (Activity) context;
            }
            Context next = ((ContextWrapper) context).getBaseContext();
            if (next == null || next == context) {
                break;
            }
            context = next;
        }
        return null;
    }

    private static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }
}
