package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Modal "Acerca de" con el estilo de ventana de Windows 11.
 * Replica el diseno HTML con vistas nativas y respeta el tema claro/oscuro.
 */
final class AboutDialog {

    private AboutDialog() { }

    static void show(final Activity activity) {
        int cardBg = 0xFF1B1D21;
        int textColor = 0xFFE8E8E8;
        int captionColor = 0xFFE6E6E6;
        int secondary = 0xFF9CA3AF;
        int dim = 0xFF9CA3AF;
        int descColor = 0xFFC8C8C8;
        int divider = 0x12FFFFFF;
        int devBoxBg = 0xFF24272B;
        int devBoxBorder = 0x593B82F6;
        int secondaryBtnBg = 0xFF2A2D33;
        int secondaryBtnBorder = 0x14FFFFFF;
        int windowBorder = 0x14FFFFFF;
        final int blue = 0xFF3B82F6;

        final AlertDialog dialog = new AlertDialog.Builder(activity).create();

        FrameLayout card = new FrameLayout(activity);
        GradientDrawable cardBgDrawable = new GradientDrawable();
        cardBgDrawable.setColor(cardBg);
        cardBgDrawable.setCornerRadius(Ui.dp(activity, 14));
        cardBgDrawable.setStroke(1, windowBorder);
        card.setBackground(cardBgDrawable);
        card.setClipToOutline(true);
        card.setOutlineProvider(android.view.ViewOutlineProvider.BACKGROUND);

        LinearLayout window = new LinearLayout(activity);
        window.setOrientation(LinearLayout.VERTICAL);
        card.addView(window, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // ==================== CAPTION BAR ====================
        LinearLayout caption = new LinearLayout(activity);
        caption.setOrientation(LinearLayout.HORIZONTAL);
        caption.setGravity(Gravity.CENTER_VERTICAL);
        caption.setPadding(Ui.dp(activity, 14), 0, 0, 0);
        LinearLayout.LayoutParams lpCaption = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(activity, 40));
        window.addView(caption, lpCaption);

        TextView captionTitle = new TextView(activity);
        captionTitle.setText("UnInvent® v" + License.version(activity)
                + " Compilación " + AppUpdater.installedBuild(activity));
        captionTitle.setTextSize(12.5f);
        captionTitle.setTextColor(captionColor);
        captionTitle.setSingleLine(true);
        captionTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams lpCaptionTitle = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        caption.addView(captionTitle, lpCaptionTitle);

        TextView btnX = new TextView(activity);
        btnX.setText("\uf00d");
        btnX.setTypeface(Ui.fa(activity));
        btnX.setTextSize(12f);
        btnX.setTextColor(captionColor);
        btnX.setGravity(Gravity.CENTER);
        btnX.setClickable(true);
        final GradientDrawable xBg = new GradientDrawable();
        xBg.setColor(Color.TRANSPARENT);
        xBg.setCornerRadius(Ui.dp(activity, 6));
        btnX.setBackground(xBg);
        btnX.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int a = event.getAction();
                if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_MOVE) {
                    xBg.setColor(0xFFDC2626);
                    btnX.setTextColor(0xFFFFFFFF);
                } else {
                    xBg.setColor(Color.TRANSPARENT);
                    btnX.setTextColor(captionColor);
                }
                btnX.invalidate();
                return false;
            }
        });
        caption.addView(btnX, new LinearLayout.LayoutParams(
                Ui.dp(activity, 46), ViewGroup.LayoutParams.MATCH_PARENT));

        // ==================== CONTENT ====================
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(Ui.dp(activity, 24), Ui.dp(activity, 20),
                Ui.dp(activity, 24), Ui.dp(activity, 24));
        window.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Header: icono + nombre + version
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lpHeader = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpHeader.bottomMargin = Ui.dp(activity, 16);
        content.addView(header, lpHeader);

        ImageView appIcon = new ImageView(activity);
        appIcon.setImageResource(R.mipmap.ic_launcher);
        appIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams lpIcon = new LinearLayout.LayoutParams(
                Ui.dp(activity, 48), Ui.dp(activity, 48));
        lpIcon.rightMargin = Ui.dp(activity, 14);
        header.addView(appIcon, lpIcon);

        LinearLayout titleGroup = new LinearLayout(activity);
        titleGroup.setOrientation(LinearLayout.VERTICAL);
        TextView appName = new TextView(activity);
        appName.setText("UnInvent®");
        appName.setTextSize(18f);
        appName.setTypeface(null, Typeface.BOLD);
        appName.setTextColor(textColor);
        titleGroup.addView(appName);
        TextView appVersion = new TextView(activity);
        appVersion.setText("Versión " + License.version(activity)
                + " · Compilación " + AppUpdater.installedBuild(activity));
        appVersion.setTextSize(11.5f);
        appVersion.setTextColor(dim);
        LinearLayout.LayoutParams lpVer = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpVer.topMargin = Ui.dp(activity, 2);
        titleGroup.addView(appVersion, lpVer);
        header.addView(titleGroup, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Separador
        content.addView(divider(activity, divider), dividerParams(activity, 16, 16));

        // Autor
        LinearLayout authorRow = new LinearLayout(activity);
        authorRow.setOrientation(LinearLayout.HORIZONTAL);
        authorRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lpAuthor = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpAuthor.bottomMargin = Ui.dp(activity, 14);
        content.addView(authorRow, lpAuthor);
        TextView authorLabel = new TextView(activity);
        authorLabel.setText("Autor:");
        authorLabel.setTextSize(12.5f);
        authorLabel.setTextColor(dim);
        LinearLayout.LayoutParams lpAuthorLabel = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpAuthorLabel.rightMargin = Ui.dp(activity, 8);
        authorRow.addView(authorLabel, lpAuthorLabel);
        TextView authorName = new TextView(activity);
        authorName.setText("Unicornio Software Cuba ®");
        authorName.setTextSize(12.5f);
        authorName.setTextColor(secondary);
        authorRow.addView(authorName, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Descripcion
        SpannableString desc = new SpannableString(
                "UnInvent® es una aplicación ligera, veloz y totalmente offline que transforma tu "
                + "teléfono en el centro de mando de tu negocio: productos, existencias, ventas "
                + "diarias, ganancias y recuperación de la inversión, todo concentrado en una sola "
                + "pantalla.");
        desc.setSpan(new StyleSpan(Typeface.BOLD), 0, "UnInvent®".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        TextView descView = new TextView(activity);
        descView.setText(desc);
        descView.setTextSize(12.5f);
        descView.setTextColor(descColor);
        descView.setLineSpacing(0, 1.65f);
        LinearLayout.LayoutParams lpDesc = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpDesc.bottomMargin = Ui.dp(activity, 16);
        content.addView(descView, lpDesc);

        // Caja de desarrollador
        LinearLayout devBox = new LinearLayout(activity);
        devBox.setOrientation(LinearLayout.VERTICAL);
        devBox.setPadding(Ui.dp(activity, 14), Ui.dp(activity, 12),
                Ui.dp(activity, 14), Ui.dp(activity, 12));
        final GradientDrawable devBoxDrawable = createBox(activity, devBoxBg, devBoxBorder, 9);
        devBox.setBackground(devBoxDrawable);
        TextView devLine = new TextView(activity);
        SpannableString devText = new SpannableString(
                "Desarrollada por Kaky-Franklyn Ramos Lamadrid");
        devText.setSpan(new StyleSpan(Typeface.BOLD), "Desarrollada por ".length(), devText.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        devLine.setText(devText);
        devLine.setTextSize(12f);
        devLine.setTextColor(0xFF9CA3AF);
        devLine.setLineSpacing(0, 1.6f);

        // Fila con la flecha animada que indica que se puede pulsar
        LinearLayout devRow = new LinearLayout(activity);
        devRow.setOrientation(LinearLayout.HORIZONTAL);
        devRow.setGravity(Gravity.CENTER_VERTICAL);
        devBox.addView(devRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        devRow.addView(devLine, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView devArrow = new TextView(activity);
        devArrow.setText("\uf054");
        devArrow.setTypeface(Ui.fa(activity));
        devArrow.setTextSize(16f);
        devArrow.setTextColor(0xFF6AA9FF);
        devArrow.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpArrow = new LinearLayout.LayoutParams(
                Ui.dp(activity, 24), Ui.dp(activity, 24));
        lpArrow.leftMargin = Ui.dp(activity, 8);
        devRow.addView(devArrow, lpArrow);
        TextView copyright = new TextView(activity);
        copyright.setText("Copyright © 2026 UnicornioSoftware. Todos los derechos reservados.");
        copyright.setTextSize(11.5f);
        copyright.setTextColor(dim);
        LinearLayout.LayoutParams lpCopy = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpCopy.topMargin = Ui.dp(activity, 4);
        devBox.addView(copyright, lpCopy);

        // Pista de accion
        TextView devHint = new TextView(activity);
        devHint.setText("Toca para contactar con el autor");
        devHint.setTextSize(11f);
        devHint.setTextColor(blue);
        devHint.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams lpHint = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpHint.topMargin = Ui.dp(activity, 8);
        devBox.addView(devHint, lpHint);

        devBox.setClickable(true);
        devBox.setFocusable(true);
        content.addView(devBox, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final android.animation.ArgbEvaluator argbEvaluator = new android.animation.ArgbEvaluator();
        final int glowStrokeMin = Math.max(1, Ui.dp(activity, 1.5f));
        final int glowStrokeMax = Math.max(glowStrokeMin + 1, Ui.dp(activity, 3f));
        final android.animation.ValueAnimator glow = android.animation.ValueAnimator.ofFloat(0f, 1f);
        glow.setDuration(850);
        glow.setRepeatMode(android.animation.ValueAnimator.REVERSE);
        glow.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        glow.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        glow.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(android.animation.ValueAnimator animation) {
                float t = (Float) animation.getAnimatedValue();
                int color = (Integer) argbEvaluator.evaluate(t, 0x663B82F6, 0xFF7DB7FF);
                int bgColor = (Integer) argbEvaluator.evaluate(t, devBoxBg, 0xFF1E3554);
                int stroke = Math.round(glowStrokeMin + (glowStrokeMax - glowStrokeMin) * t);
                devBoxDrawable.setColor(bgColor);
                devBoxDrawable.setStroke(stroke, color);
                devArrow.setTextColor((Integer) argbEvaluator.evaluate(t, blue, 0xFFB8D8FF));
                devBox.invalidate();
            }
        });
        glow.start();

        // Glow animado en el borde principal del card (estilo HTML)
        final android.animation.ValueAnimator cardGlow = android.animation.ValueAnimator.ofArgb(windowBorder, 0x803B82F6);
        cardGlow.setDuration(1400);
        cardGlow.setRepeatMode(android.animation.ValueAnimator.REVERSE);
        cardGlow.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        cardGlow.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        cardGlow.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(android.animation.ValueAnimator animation) {
                int color = (Integer) animation.getAnimatedValue();
                cardBgDrawable.setStroke(Ui.dp(activity, 1), color);
                card.invalidate();
            }
        });
        cardGlow.start();

        // ==================== FOOTER ====================
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setPadding(Ui.dp(activity, 24), 0, Ui.dp(activity, 24), Ui.dp(activity, 20));
        window.addView(footer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        footer.addView(divider(activity, divider), dividerParams(activity, 0, 16));

        LinearLayout buttons = new LinearLayout(activity);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.END);
        footer.addView(buttons, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView btnUpdate = button(activity, "\uf021", "Actualizar",
                secondaryBtnBg, secondaryBtnBorder, textColor, false);
        LinearLayout.LayoutParams lpUpd = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpUpd.rightMargin = Ui.dp(activity, 10);
        buttons.addView(btnUpdate, lpUpd);

        TextView btnClose = button(activity, "\uf011", "Cerrar", blue, blue, 0xFFFFFFFF, true);
        buttons.addView(btnClose, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // ==================== ACCIONES ====================
        View.OnClickListener close = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try { dialog.dismiss(); } catch (Exception ignored) { }
            }
        };
        btnX.setOnClickListener(close);
        btnClose.setOnClickListener(close);
        devBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try { dialog.dismiss(); } catch (Exception ignored) { }
                ContactDialog.show(activity);
            }
        });
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try { dialog.dismiss(); } catch (Exception ignored) { }
                AppUpdater.check(activity);
            }
        });

        // Animacion continua: la flecha se desplaza y la pista late
        final android.animation.ObjectAnimator flecha = android.animation.ObjectAnimator.ofFloat(
                devArrow, "translationX", 0f, Ui.dp(activity, 4));
        flecha.setDuration(650);
        flecha.setRepeatMode(android.animation.ValueAnimator.REVERSE);
        flecha.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        flecha.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        flecha.start();
        final android.animation.ObjectAnimator latido = android.animation.ObjectAnimator.ofFloat(
                devHint, "alpha", 1f, 0.55f);
        latido.setDuration(900);
        latido.setRepeatMode(android.animation.ValueAnimator.REVERSE);
        latido.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        latido.start();
        dialog.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(android.content.DialogInterface d) {
                flecha.cancel();
                latido.cancel();
                glow.cancel();
                cardGlow.cancel();
            }
        });

        dialog.setView(card);
        dialog.setCancelable(true);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setDimAmount(0.60f);
        }
        dialog.show();
        if (dialog.getWindow() != null) {
            int ancho = Math.min(Ui.dp(activity, 360),
                    activity.getResources().getDisplayMetrics().widthPixels - Ui.dp(activity, 32));
            dialog.getWindow().setLayout(ancho, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        // Animacion de entrada (windowIn)
        card.setAlpha(0f);
        card.setScaleX(0.96f);
        card.setScaleY(0.96f);
        card.setTranslationY(Ui.dp(activity, 8));
        card.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                .setDuration(250).setInterpolator(new DecelerateInterpolator()).start();
    }

    private static View divider(Activity activity, int color) {
        View view = new View(activity);
        view.setBackgroundColor(color);
        return view;
    }

    private static LinearLayout.LayoutParams dividerParams(Activity activity, int marginTopDp, int marginBottomDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(activity, 1)));
        lp.topMargin = Ui.dp(activity, marginTopDp);
        lp.bottomMargin = Ui.dp(activity, marginBottomDp);
        return lp;
    }

    private static GradientDrawable createBox(Activity activity, int bg, int border, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bg);
        gd.setCornerRadius(Ui.dp(activity, radiusDp));
        gd.setStroke(1, border);
        return gd;
    }

    private static TextView button(Activity activity, String glyph, String text, int bg, int border,
            int textColor, boolean filled) {
        TextView btn = new TextView(activity);
        Ui.iconText(btn, glyph, text);
        btn.setTextSize(12.5f);
        btn.setTextColor(textColor);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(Ui.dp(activity, 16), Ui.dp(activity, 9),
                Ui.dp(activity, 16), Ui.dp(activity, 9));
        btn.setSingleLine(true);
        if (filled) {
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(bg);
            gd.setCornerRadius(Ui.dp(activity, 6));
            gd.setStroke(1, border);
            btn.setBackground(gd);
        } else {
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(bg);
            gd.setCornerRadius(Ui.dp(activity, 5));
            gd.setStroke(1, border);
            btn.setBackground(gd);
        }
        return btn;
    }
}