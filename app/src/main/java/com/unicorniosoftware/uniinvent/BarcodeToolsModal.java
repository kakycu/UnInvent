package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Submenu nativo de «Códigos de Barra»: permite imprimir los códigos de los
 * productos existentes o abrir el generador de códigos para productos nuevos.
 * Usa el mismo diseño que ToolsModal y no usa WebView.
 */
public final class BarcodeToolsModal extends Dialog {
    private final Activity activity;
    private final Palette palette;
    private View windowBox;
    private boolean entranceAnimated = false;
    private boolean actionDispatched = false;

    private static final class Palette {
        int scrim;
        int panelStart;
        int panelEnd;
        int panelBorder;
        int titleBg;
        int titleLine;
        int titleIconBg;
        int titleIconBorder;
        int titleIcon;
        int titleText;
        int closeBg;
        int closeText;
        int closePressedBg;
        int closePressedText;
        int itemBg;
        int itemBorder;
        int itemPressedBg;
        int itemPressedBorder;
        int itemText;
        int arrow;
        int toolIconBg;
        int toolIcon;
    }

    private BarcodeToolsModal(Activity activity) {
        super(activity);
        this.activity = activity;
        this.palette = buildPalette(activity);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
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
        new BarcodeToolsModal(activity).show();
    }

    private static Palette buildPalette(Context context) {
        Palette p = new Palette();
        if (Ui.isDark(context)) {
            p.scrim = 0xB3000000;
            p.panelStart = 0xFF143A22;
            p.panelEnd = 0xFF0D2717;
            p.panelBorder = 0x14FFFFFF;
            p.titleBg = 0x40000000;
            p.titleLine = 0x0FFFFFFF;
            p.titleIconBg = 0xE6166534;
            p.titleIconBorder = 0x4086EFAC;
            p.titleIcon = 0xFF86EFAC;
            p.titleText = 0xFFFFFFFF;
            p.closeBg = 0x14FFFFFF;
            p.closeText = 0xD9FFFFFF;
            p.closePressedBg = 0x1FFFFFFF;
            p.closePressedText = 0xFFFFFFFF;
            p.itemBg = 0x0DFFFFFF;
            p.itemBorder = 0x0FFFFFFF;
            p.itemPressedBg = 0xD9166534;
            p.itemPressedBorder = 0x664ADE80;
            p.itemText = 0xFFFFFFFF;
            p.arrow = 0x59FFFFFF;
            p.toolIconBg = 0xD9166534;
            p.toolIcon = 0xFF86EFAC;
        } else {
            p.scrim = 0xB3000000;
            p.panelStart = 0xFFFFFFFF;
            p.panelEnd = 0xFFEAF5EE;
            p.panelBorder = 0x1F0F2740;
            p.titleBg = 0x0A0F172A;
            p.titleLine = 0x140F172A;
            p.titleIconBg = 0xE6166534;
            p.titleIconBorder = 0x4086EFAC;
            p.titleIcon = 0xFF86EFAC;
            p.titleText = 0xFF0F2740;
            p.closeBg = 0x0D0F172A;
            p.closeText = 0xFF475569;
            p.closePressedBg = 0xFFDC2626;
            p.closePressedText = 0xFFFFFFFF;
            p.itemBg = 0xFFFFFFFF;
            p.itemBorder = 0x1A0F172A;
            p.itemPressedBg = 0xD9166534;
            p.itemPressedBorder = 0x664ADE80;
            p.itemText = 0xFF0F2740;
            p.arrow = 0x660F172A;
            p.toolIconBg = 0xD9166534;
            p.toolIcon = 0xFF86EFAC;
        }
        return p;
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
        if (this.windowBox != null && !this.entranceAnimated) {
            this.entranceAnimated = true;
            this.windowBox.post(new Runnable() {
                @Override
                public void run() {
                    if (BarcodeToolsModal.this.windowBox == null) {
                        return;
                    }
                    BarcodeToolsModal.this.windowBox.animate()
                            .alpha(1.0f)
                            .translationY(0.0f)
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(180L)
                            .setInterpolator(new android.view.animation.DecelerateInterpolator())
                            .start();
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
        root.setBackgroundColor(this.palette.scrim);
        root.setClickable(true);
        root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        float density = context.getResources().getDisplayMetrics().density;
        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = context.getResources().getDisplayMetrics().heightPixels;
        int widthDp = Math.round(screenWidth / density);
        int rootPadding = dp(16.0f);
        root.setPadding(rootPadding, rootPadding, rootPadding, rootPadding);
        int panelWidth = Math.min(Math.max(1, screenWidth - rootPadding * 2), dp(400.0f));

        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setClickable(true);
        panel.setFocusable(true);
        GradientDrawable panelBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{this.palette.panelStart, this.palette.panelEnd});
        panelBg.setStroke(dp(1.0f), this.palette.panelBorder);
        panelBg.setCornerRadius(dp(18.0f));
        panel.setBackground(panelBg);
        panel.setClipToOutline(true);
        panel.setElevation(dp(20.0f));
        panel.setAlpha(0.0f);
        panel.setTranslationY(dp(12.0f));
        panel.setScaleX(0.98f);
        panel.setScaleY(0.98f);
        this.windowBox = panel;
        FrameLayout.LayoutParams panelLp = new FrameLayout.LayoutParams(
                panelWidth, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        root.addView(panel, panelLp);

        panel.addView(buildTitlebar(context), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View titleLine = new View(context);
        titleLine.setBackgroundColor(this.palette.titleLine);
        panel.addView(titleLine, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1.0f)));

        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(12.0f), dp(10.0f), dp(12.0f), dp(14.0f));

        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        addToolItem(context, list, "Imprimir Existentes", "\uf02f", 0, 0);
        addToolItem(context, list, "Generar Nuevos", "\uf055", 1, 1);

        body.addView(list, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        panel.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(root);
    }

    private View buildTitlebar(Context context) {
        LinearLayout titlebar = new LinearLayout(context);
        titlebar.setOrientation(LinearLayout.HORIZONTAL);
        titlebar.setGravity(Gravity.CENTER_VERTICAL);
        titlebar.setPadding(dp(14.0f), dp(10.0f), dp(14.0f), dp(10.0f));
        titlebar.setBackgroundColor(this.palette.titleBg);

        LinearLayout left = new LinearLayout(context);
        left.setOrientation(LinearLayout.HORIZONTAL);
        left.setGravity(Gravity.CENTER_VERTICAL);

        TextView iconBox = new TextView(context);
        iconBox.setText("\uf02a");
        iconBox.setTypeface(Ui.fa(context));
        iconBox.setTextColor(this.palette.titleIcon);
        iconBox.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.0f);
        iconBox.setGravity(Gravity.CENTER);
        iconBox.setIncludeFontPadding(false);
        GradientDrawable iconBg = new GradientDrawable();
        iconBg.setColor(this.palette.titleIconBg);
        iconBg.setCornerRadius(dp(8.0f));
        iconBg.setStroke(dp(1.0f), this.palette.titleIconBorder);
        iconBox.setBackground(iconBg);
        left.addView(iconBox, new LinearLayout.LayoutParams(dp(30.0f), dp(30.0f)));

        TextView title = new TextView(context);
        title.setText("Códigos de Barra");
        title.setTextColor(this.palette.titleText);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.0f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setIncludeFontPadding(false);
        title.setLetterSpacing(0.02f);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        titleLp.leftMargin = dp(10.0f);
        left.addView(title, titleLp);

        titlebar.addView(left, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        final TextView close = new TextView(context);
        close.setText("\uf00d");
        close.setTypeface(Ui.fa(context));
        close.setTextColor(this.palette.closeText);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.0f);
        close.setGravity(Gravity.CENTER);
        close.setIncludeFontPadding(false);
        close.setClickable(true);
        close.setFocusable(true);
        close.setContentDescription("cerrar_codigos_barras");
        GradientDrawable closeBg = new GradientDrawable();
        closeBg.setColor(this.palette.closeBg);
        closeBg.setCornerRadius(dp(10.0f));
        close.setBackground(closeBg);
        close.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(dp(10.0f));
                if (action == MotionEvent.ACTION_DOWN) {
                    bg.setColor(BarcodeToolsModal.this.palette.closePressedBg);
                    close.setTextColor(BarcodeToolsModal.this.palette.closePressedText);
                    v.setBackground(bg);
                    v.setScaleX(0.92f);
                    v.setScaleY(0.92f);
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    bg.setColor(BarcodeToolsModal.this.palette.closeBg);
                    close.setTextColor(BarcodeToolsModal.this.palette.closeText);
                    v.setBackground(bg);
                    v.setScaleX(1.0f);
                    v.setScaleY(1.0f);
                }
                return false;
            }
        });
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(dp(40.0f), dp(40.0f));
        closeLp.leftMargin = dp(10.0f);
        titlebar.addView(close, closeLp);
        return titlebar;
    }

    private void addToolItem(Context context, LinearLayout list, String label, String glyph,
                             final int option, int index) {
        final LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(54.0f));
        row.setPadding(dp(12.0f), dp(10.0f), dp(12.0f), dp(10.0f));
        row.setClickable(true);
        row.setFocusable(true);
        row.setContentDescription("codigos_barras_" + option);

        final GradientDrawable rowBg = new GradientDrawable();
        rowBg.setColor(this.palette.itemBg);
        rowBg.setCornerRadius(dp(12.0f));
        rowBg.setStroke(dp(1.0f), this.palette.itemBorder);
        row.setBackground(rowBg);

        TextView toolIcon = new TextView(context);
        toolIcon.setText(glyph);
        toolIcon.setTypeface(Ui.fa(context));
        toolIcon.setTextColor(this.palette.toolIcon);
        toolIcon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.0f);
        toolIcon.setGravity(Gravity.CENTER);
        toolIcon.setIncludeFontPadding(false);
        GradientDrawable toolIconBg = new GradientDrawable();
        toolIconBg.setColor(this.palette.toolIconBg);
        toolIconBg.setCornerRadius(dp(10.0f));
        toolIcon.setBackground(toolIconBg);
        row.addView(toolIcon, new LinearLayout.LayoutParams(dp(36.0f), dp(36.0f)));

        final TextView name = new TextView(context);
        name.setText(label);
        name.setTextColor(this.palette.itemText);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.0f);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        nameLp.leftMargin = dp(12.0f);
        row.addView(name, nameLp);

        final TextView arrow = new TextView(context);
        arrow.setText("\uf054");
        arrow.setTypeface(Ui.fa(context));
        arrow.setTextColor(this.palette.arrow);
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.0f);
        arrow.setGravity(Gravity.CENTER);
        arrow.setIncludeFontPadding(false);
        LinearLayout.LayoutParams arrowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        arrowLp.leftMargin = dp(12.0f);
        row.addView(arrow, arrowLp);

        final boolean[] persistent = {false};
        row.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (persistent[0]) {
                    return false;
                }
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    rowBg.setColor(BarcodeToolsModal.this.palette.itemPressedBg);
                    rowBg.setStroke(dp(1.0f), BarcodeToolsModal.this.palette.itemPressedBorder);
                    name.setTextColor(0xFFFFFFFF);
                    arrow.setTextColor(0xFFFFFFFF);
                    v.setScaleX(0.98f);
                    v.setScaleY(0.98f);
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    rowBg.setColor(BarcodeToolsModal.this.palette.itemBg);
                    rowBg.setStroke(dp(1.0f), BarcodeToolsModal.this.palette.itemBorder);
                    name.setTextColor(BarcodeToolsModal.this.palette.itemText);
                    arrow.setTextColor(BarcodeToolsModal.this.palette.arrow);
                    v.setScaleX(1.0f);
                    v.setScaleY(1.0f);
                }
                return false;
            }
        });

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (BarcodeToolsModal.this.actionDispatched) {
                    return;
                }
                BarcodeToolsModal.this.actionDispatched = true;
                persistent[0] = true;
                rowBg.setColor(BarcodeToolsModal.this.palette.itemPressedBg);
                rowBg.setStroke(dp(1.0f), BarcodeToolsModal.this.palette.itemPressedBorder);
                name.setTextColor(0xFFFFFFFF);
                arrow.setTextColor(0xFFFFFFFF);
                row.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        dismiss();
                        if (option == 0) {
                            ((MainActivity) BarcodeToolsModal.this.activity).getReportsScreen().printBarcodeLabels();
                        } else {
                            BarcodeGeneratorModal.show(BarcodeToolsModal.this.activity);
                        }
                    }
                }, 140L);
            }
        });

        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (index > 0) {
            rowLp.topMargin = dp(8.0f);
        }
        list.addView(row, rowLp);
    }
}
