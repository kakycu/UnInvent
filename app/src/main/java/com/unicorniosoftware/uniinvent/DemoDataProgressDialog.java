package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

public class DemoDataProgressDialog {
    public interface Progress {
        void step(int index);
        void done();
        void error(String msg);
    }

    public interface Runner {
        void run(Progress progress);
    }

    private static final int MODAL_BG = 0xFF16161F;
    private static final int TEXT_MAIN = 0xFFF1F2F6;
    private static final int TEXT_MUTED = 0xFF8B8D98;
    private static final int ACCENT = 0xFFA855F7;
    private static final int ACCENT_SOFT = 0x24A855F7;
    private static final int LABEL = 0xFFF59E0B;
    private static final int ROW_BG = 0x09FFFFFF;
    private static final int ROW_BORDER = 0x12FFFFFF;
    private static final int SUCCESS = 0xFF16A34A;
    private static final int SUCCESS_BRIGHT = 0xFF22C55E;
    private static final int SUCCESS_SOFT = 0x1F22C55E;
    private static final int DANGER = 0xFFEF4444;

    private final Activity activity;
    private final Dialog dialog;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private View progressFill;
    private TextView percentText;
    private TextView statusTitle;
    private TextView statusSubtitle;
    private TextView progressIcon;
    private TextView[] stepIcons;
    private TextView[] stepLabels;
    private LinearLayout doneBanner;
    private TextView mainBtn;
    private LinearLayout card;
    private View closeBtnView;
    private View cancelBtnView;

    private int progress = 0;
    private boolean finished = false;
    private Runnable onComplete;

    public static void show(Activity activity, Runner runner, Runnable onComplete) {
        DemoDataProgressDialog d = new DemoDataProgressDialog(activity, onComplete);
        d.dialog.show();
        new Thread(() -> {
            try {
                runner.run(new Progress() {
                    @Override
                    public void step(int index) {
                        d.handler.post(() -> d.setStep(index));
                    }
                    @Override
                    public void done() {
                        d.handler.post(d::setDone);
                    }
                    @Override
                    public void error(String msg) {
                        d.handler.post(() -> d.setError(msg));
                    }
                });
            } catch (Exception e) {
                d.handler.post(() -> d.setError(e.getMessage()));
            }
        }).start();
    }

    private DemoDataProgressDialog(Activity activity, Runnable onComplete) {
        this.activity = activity;
        this.onComplete = onComplete;
        dialog = new Dialog(activity, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(false);
        build();
    }

    private void build() {
        int dp = (int) (activity.getResources().getDisplayMetrics().density);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(14), dp(14), dp(14), dp(14));

        LinearLayout modal = new LinearLayout(activity);
        modal.setOrientation(LinearLayout.VERTICAL);
        modal.setBackground(rounded(MODAL_BG, 16));
        modal.setElevation(dp(8));
        LinearLayout.LayoutParams modalLp = new LinearLayout.LayoutParams(dp(360), ViewGroup.LayoutParams.WRAP_CONTENT);
        modalLp.gravity = Gravity.CENTER;
        modal.setLayoutParams(modalLp);

        // Header
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(12), dp(10), dp(12), dp(10));
        header.setBackground(bottomBorder(MODAL_BG, 0.02f));
        LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        modal.addView(header, headerLp);

        LinearLayout headerInfo = new LinearLayout(activity);
        headerInfo.setOrientation(LinearLayout.HORIZONTAL);
        headerInfo.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams hiLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        header.addView(headerInfo, hiLp);

        TextView headerIcon = new TextView(activity);
        headerIcon.setText("\uf72b");
        headerIcon.setTypeface(Ui.fa(activity));
        headerIcon.setTextColor(0xFFFFFFFF);
        headerIcon.setGravity(Gravity.CENTER);
        headerIcon.setTextSize(14);
        LinearLayout.LayoutParams hiIconLp = new LinearLayout.LayoutParams(dp(30), dp(30));
        hiIconLp.rightMargin = dp(9);
        headerIcon.setBackground(gradient(new int[]{0xFFA855F7, 0xFF7E22CE}, 8));
        headerIcon.setElevation(dp(2));
        headerInfo.addView(headerIcon, hiIconLp);

        TextView headerTitle = new TextView(activity);
        headerTitle.setText("Creando datos de ejemplo");
        headerTitle.setTextColor(TEXT_MAIN);
        headerTitle.setTextSize(13);
        headerTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        headerInfo.addView(headerTitle);

        TextView closeBtn = new TextView(activity);
        closeBtnView = closeBtn;
        closeBtn.setText("\uf00d");
        closeBtn.setTypeface(Ui.fa(activity));
        closeBtn.setTextColor(TEXT_MUTED);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setTextSize(15);
        closeBtn.setClickable(false);
        closeBtn.setFocusable(false);
        closeBtn.setAlpha(0.4f);
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(dp(36), dp(36));
        closeBtn.setBackground(rounded(0, 8));
        header.addView(closeBtn, closeLp);

        // Body
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(12), dp(12), dp(12), dp(12));
        LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        modal.addView(body, bodyLp);

        TextView sectionLabel = new TextView(activity);
        sectionLabel.setText("Preparando la aplicación para ti");
        sectionLabel.setTextColor(LABEL);
        sectionLabel.setTextSize(11);
        sectionLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        body.addView(sectionLabel);

        // Progress card
        card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        card.setBackground(rounded(ROW_BG, 10));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = dp(8);
        body.addView(card, cardLp);

        LinearLayout progressTop = new LinearLayout(activity);
        progressTop.setOrientation(LinearLayout.HORIZONTAL);
        progressTop.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(progressTop);

        progressIcon = new TextView(activity);
        progressIcon.setText("\uf110");
        progressIcon.setTypeface(Ui.fa(activity));
        progressIcon.setTextColor(ACCENT);
        progressIcon.setGravity(Gravity.CENTER);
        progressIcon.setTextSize(15);
        LinearLayout.LayoutParams piLp = new LinearLayout.LayoutParams(dp(34), dp(34));
        piLp.rightMargin = dp(10);
        progressIcon.setBackground(rounded(ACCENT_SOFT, 9));
        progressTop.addView(progressIcon, piLp);

        LinearLayout progressText = new LinearLayout(activity);
        progressText.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams ptLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        progressTop.addView(progressText, ptLp);

        statusTitle = new TextView(activity);
        statusTitle.setText("Creando datos de ejemplo...");
        statusTitle.setTextColor(TEXT_MAIN);
        statusTitle.setTextSize(13);
        statusTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        progressText.addView(statusTitle);

        statusSubtitle = new TextView(activity);
        statusSubtitle.setText("Esto solo tomará unos segundos");
        statusSubtitle.setTextColor(TEXT_MUTED);
        statusSubtitle.setTextSize(11);
        LinearLayout.LayoutParams ssLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ssLp.topMargin = dp(1);
        progressText.addView(statusSubtitle, ssLp);

        percentText = new TextView(activity);
        percentText.setText("0%");
        percentText.setTextColor(ACCENT);
        percentText.setTextSize(13);
        percentText.setTypeface(null, android.graphics.Typeface.BOLD);
        percentText.setGravity(Gravity.END);
        LinearLayout.LayoutParams pctLp = new LinearLayout.LayoutParams(dp(42), ViewGroup.LayoutParams.WRAP_CONTENT);
        progressTop.addView(percentText, pctLp);

        // Track
        FrameLayout track = new FrameLayout(activity);
        track.setBackground(rounded(0x14FFFFFF, 999));
        LinearLayout.LayoutParams trackLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(10));
        trackLp.topMargin = dp(10);
        card.addView(track, trackLp);

        progressFill = new View(activity);
        GradientDrawable fillDrawable = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{0xFFEF4444, 0xFFF59E0B, 0xFFEAB308, 0xFF22C55E});
        fillDrawable.setCornerRadius(dp(999));
        progressFill.setBackground(fillDrawable);
        progressFill.setPivotX(0);
        progressFill.setScaleX(0f);
        FrameLayout.LayoutParams fillLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        track.addView(progressFill, fillLp);

        // Steps
        LinearLayout stepsList = new LinearLayout(activity);
        stepsList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams slLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slLp.topMargin = dp(10);
        card.addView(stepsList, slLp);

        String[] stepTexts = {
                "Creando productos de ejemplo",
                "Generando ventas de prueba",
                "Registrando clientes y deudas",
                "Configurando reportes iniciales"
        };
        stepIcons = new TextView[stepTexts.length];
        stepLabels = new TextView[stepTexts.length];
        for (int i = 0; i < stepTexts.length; i++) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), dp(5), dp(10), dp(5));
            row.setBackground(rounded(0x05FFFFFF, 8));
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) rowLp.topMargin = dp(6);
            stepsList.addView(row, rowLp);

            TextView icon = new TextView(activity);
            icon.setText("\uf111"); // circle-notch-ish (fallback)
            icon.setTypeface(Ui.fa(activity));
            icon.setTextColor(TEXT_MUTED);
            icon.setGravity(Gravity.CENTER);
            icon.setTextSize(12);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(16), ViewGroup.LayoutParams.WRAP_CONTENT);
            iconLp.rightMargin = dp(9);
            row.addView(icon, iconLp);

            TextView label = new TextView(activity);
            label.setText(stepTexts[i]);
            label.setTextColor(TEXT_MUTED);
            label.setTextSize(12);
            row.addView(label);
            stepIcons[i] = icon;
            stepLabels[i] = label;
        }

        // Done banner (hidden)
        doneBanner = new LinearLayout(activity);
        doneBanner.setOrientation(LinearLayout.HORIZONTAL);
        doneBanner.setGravity(Gravity.CENTER);
        doneBanner.setPadding(dp(10), dp(10), dp(10), dp(10));
        doneBanner.setBackground(rounded(SUCCESS_SOFT, 10));
        LinearLayout.LayoutParams dbLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        dbLp.topMargin = dp(10);
        doneBanner.setVisibility(View.GONE);
        card.addView(doneBanner, dbLp);

        TextView doneIcon = new TextView(activity);
        doneIcon.setText("\uf058");
        doneIcon.setTypeface(Ui.fa(activity));
        doneIcon.setTextColor(SUCCESS_BRIGHT);
        doneIcon.setTextSize(14);
        doneBanner.addView(doneIcon);

        TextView doneText = new TextView(activity);
        doneText.setText("Datos de ejemplo creados correctamente");
        doneText.setTextColor(SUCCESS_BRIGHT);
        doneText.setTextSize(12);
        doneText.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams dtLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dtLp.leftMargin = dp(8);
        doneBanner.addView(doneText, dtLp);

        // Main button
        mainBtn = new TextView(activity);
        mainBtn.setText("Creando datos...");
        mainBtn.setTextColor(0xFFFFFFFF);
        mainBtn.setTextSize(14);
        mainBtn.setTypeface(null, android.graphics.Typeface.BOLD);
        mainBtn.setGravity(Gravity.CENTER);
        mainBtn.setClickable(false);
        mainBtn.setFocusable(false);
        LinearLayout.LayoutParams mbLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(46));
        mbLp.topMargin = dp(10);
        mainBtn.setBackground(gradient(new int[]{SUCCESS, 0xFF15803D}, 11));
        // spinner prefix
        mainBtn.setText("Creando datos...");
        body.addView(mainBtn, mbLp);

        // Footer
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END);
        footer.setPadding(dp(10), dp(8), dp(10), dp(8));
        footer.setBackground(topBorder(MODAL_BG));
        modal.addView(footer);

        LinearLayout cancelBtn = new LinearLayout(activity);
        cancelBtnView = cancelBtn;
        cancelBtn.setOrientation(LinearLayout.HORIZONTAL);
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setPadding(dp(14), dp(8), dp(14), dp(8));
        cancelBtn.setBackground(rounded(0x12FFFFFF, 9));
        cancelBtn.setClickable(false);
        cancelBtn.setFocusable(false);
        cancelBtn.setAlpha(0.4f);
        TextView cancelIcon = new TextView(activity);
        cancelIcon.setText("\uf00d");
        cancelIcon.setTypeface(Ui.fa(activity));
        cancelIcon.setTextColor(TEXT_MAIN);
        cancelIcon.setTextSize(12);
        cancelIcon.setPadding(0, 0, dp(6), 0);
        cancelBtn.addView(cancelIcon);
        TextView cancelLabel = new TextView(activity);
        cancelLabel.setText("Cancelar");
        cancelLabel.setTextColor(TEXT_MAIN);
        cancelLabel.setTextSize(12);
        cancelBtn.addView(cancelLabel);
        footer.addView(cancelBtn);

        root.addView(modal);
        dialog.setContentView(root);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0x00000000));
        }
    }

    private void setStep(int index) {
        if (finished) return;
        progress = Math.min(100, index * 25 + 5);
        updateProgress();
        for (int i = 0; i < stepIcons.length; i++) {
            if (i < index) {
                stepIcons[i].setText("\uf058");
                stepIcons[i].setTextColor(SUCCESS_BRIGHT);
                stepLabels[i].setTextColor(TEXT_MAIN);
            } else if (i == index) {
                stepIcons[i].setText("\uf110");
                stepIcons[i].setTextColor(ACCENT);
                stepLabels[i].setTextColor(TEXT_MAIN);
                // spin
                android.view.animation.RotateAnimation ra = new android.view.animation.RotateAnimation(0, 360,
                        android.view.animation.Animation.RELATIVE_TO_SELF, 0.5f,
                        android.view.animation.Animation.RELATIVE_TO_SELF, 0.5f);
                ra.setDuration(800);
                ra.setRepeatCount(android.view.animation.Animation.INFINITE);
                stepIcons[i].startAnimation(ra);
            } else {
                stepIcons[i].setText("\uf111");
                stepIcons[i].setTextColor(TEXT_MUTED);
                stepLabels[i].setTextColor(TEXT_MUTED);
                stepIcons[i].clearAnimation();
            }
        }
        String[] titles = {"Creando productos de ejemplo...", "Generando ventas de prueba...", "Registrando clientes y deudas...", "Configurando reportes iniciales..."};
        if (index >= 0 && index < titles.length) {
            statusTitle.setText(titles[index]);
        }
    }

    private void setDone() {
        finished = true;
        progress = 100;
        updateProgress();
        card.setBackgroundColor(SUCCESS_SOFT);
        // tint card border not needed
        progressIcon.setText("\uf058");
        progressIcon.setTextColor(SUCCESS_BRIGHT);
        progressIcon.clearAnimation();
        progressIcon.setBackground(rounded(0x2922C55E, 9));
        statusTitle.setText("¡Todo listo!");
        statusSubtitle.setText("La aplicación está preparada para usarse");
        percentText.setTextColor(SUCCESS_BRIGHT);

        for (int i = 0; i < stepIcons.length; i++) {
            stepIcons[i].setText("\uf058");
            stepIcons[i].setTextColor(SUCCESS_BRIGHT);
            stepIcons[i].clearAnimation();
            stepLabels[i].setTextColor(TEXT_MAIN);
        }
        doneBanner.setVisibility(View.VISIBLE);

        mainBtn.setText("Comenzar a usar la app");
        mainBtn.setClickable(true);
        mainBtn.setFocusable(true);
        mainBtn.setOnClickListener(v -> {
            dialog.dismiss();
            if (onComplete != null) onComplete.run();
        });
        if (closeBtnView != null) { closeBtnView.setClickable(true); closeBtnView.setFocusable(true); closeBtnView.setAlpha(1f); closeBtnView.setOnClickListener(v -> dialog.dismiss()); }
        if (cancelBtnView != null) { cancelBtnView.setClickable(true); cancelBtnView.setFocusable(true); cancelBtnView.setAlpha(1f); cancelBtnView.setOnClickListener(v -> dialog.dismiss()); }
    }

    private void setError(String msg) {
        finished = true;
        statusTitle.setText("Error");
        statusSubtitle.setText(msg == null ? "No se pudieron crear los datos" : msg);
        progressIcon.setText("\uf00d");
        progressIcon.setTextColor(DANGER);
        progressIcon.clearAnimation();
        mainBtn.setText("Cerrar");
        mainBtn.setClickable(true);
        mainBtn.setFocusable(true);
        mainBtn.setOnClickListener(v -> dialog.dismiss());
        if (closeBtnView != null) { closeBtnView.setClickable(true); closeBtnView.setFocusable(true); closeBtnView.setAlpha(1f); closeBtnView.setOnClickListener(v -> dialog.dismiss()); }
        if (cancelBtnView != null) { cancelBtnView.setClickable(true); cancelBtnView.setFocusable(true); cancelBtnView.setAlpha(1f); cancelBtnView.setOnClickListener(v -> dialog.dismiss()); }
    }

    private void updateProgress() {
        progressFill.setScaleX(Math.max(0f, Math.min(1f, progress / 100f)));
        percentText.setText(progress + "%");
    }

    private int dp(int v) {
        return Ui.dp(activity, v);
    }

    private android.graphics.drawable.Drawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private android.graphics.drawable.Drawable gradient(int[] colors, int radius) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, colors);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private android.graphics.drawable.Drawable bottomBorder(int color, float alpha) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        return d;
    }

    private android.graphics.drawable.Drawable topBorder(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(0x26000000);
        return d;
    }
}
