package com.unicorniosoftware.uniinvent;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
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
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Modal nativo de seleccion de herramientas. Replica el diseno HTML/CSS
 * entregado (overlay oscuro, panel verde, cabecera con icono de caja de
 * herramientas y boton X rojo al pulsar, lista tactil) sin usar WebView y
 * adaptado a los temas claro y oscuro de la app.
 */
public final class ToolsModal extends Dialog {
    private static final int TOOL_PRICES = 0;
    private static final int TOOL_BARCODES = 1;
    private static final int TOOL_COUNTER = 2;
    private static final int TOOL_LEGAL = 3;
    private static final int TOOL_BACKUP = 4;

    private final Palette palette;
    private final Activity activity;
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
        int itemPressedText;
        int arrow;
        int toolIconBg;
        int toolIcon;
    }

    private ToolsModal(Activity activity) {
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
        build(activity);
    }

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        new ToolsModal(activity).show();
    }

    private static Palette buildPalette(Context context) {
        Palette p = new Palette();
        if (Ui.isDark(context)) {
            // Colores exactos del HTML/CSS entregado.
            p.scrim = 0xB3000000;               // rgba(0,0,0,0.7)
            p.panelStart = 0xFF143A22;
            p.panelEnd = 0xFF0D2717;
            p.panelBorder = 0x14FFFFFF;         // rgba(255,255,255,0.08)
            p.titleBg = 0x40000000;             // rgba(0,0,0,0.25)
            p.titleLine = 0x0FFFFFFF;           // rgba(255,255,255,0.06)
            p.titleIconBg = 0xE6166534;         // rgba(22,101,52,0.9)
            p.titleIconBorder = 0x4086EFAC;     // rgba(134,239,172,0.25)
            p.titleIcon = 0xFF86EFAC;
            p.titleText = 0xFFFFFFFF;
            p.closeBg = 0x14FFFFFF;             // rgba(255,255,255,0.08)
            p.closeText = 0xD9FFFFFF;           // rgba(255,255,255,0.85)
            p.closePressedBg = 0xFFDC2626;
            p.closePressedText = 0xFFFFFFFF;
            p.itemBg = 0x0DFFFFFF;              // rgba(255,255,255,0.05)
            p.itemBorder = 0x0FFFFFFF;          // rgba(255,255,255,0.06)
            p.itemPressedBg = 0xD9166534;       // rgba(22,101,52,0.85)
            p.itemPressedBorder = 0x664ADE80;   // rgba(74,222,128,0.4)
            p.itemText = 0xFFFFFFFF;
            p.itemPressedText = 0xFFFFFFFF;
            p.arrow = 0x59FFFFFF;               // rgba(255,255,255,0.35)
            p.toolIconBg = 0xD9166534;          // rgba(22,101,52,0.85)
            p.toolIcon = 0xFF86EFAC;
        } else {
            // Adaptacion clara conservando estructura, iconos verdes y X roja al pulsar.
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
            p.itemPressedText = 0xFFFFFFFF;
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
                    if (ToolsModal.this.windowBox == null) {
                        return;
                    }
                    ToolsModal.this.windowBox.animate()
                            .alpha(1.0f)
                            .translationY(0.0f)
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(180L)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                }
            });
        }
    }

    private int dp(float value) {
        return Ui.dp(getContext(), value);
    }

    private void build(final Activity activity) {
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
        int heightDp = Math.round(screenHeight / density);
        boolean bottomSheet = widthDp < 360 || heightDp < 560;
        int rootPadding = bottomSheet ? 0 : dp(16.0f);
        root.setPadding(rootPadding, rootPadding, rootPadding, rootPadding);

        int panelWidth = Math.min(Math.max(1, screenWidth - rootPadding * 2), dp(420.0f));

        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setClickable(true);
        panel.setFocusable(true);
        GradientDrawable panelBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{this.palette.panelStart, this.palette.panelEnd});
        panelBg.setStroke(dp(1.0f), this.palette.panelBorder);
        if (bottomSheet) {
            float r = dp(18.0f);
            panelBg.setCornerRadii(new float[]{r, r, r, r, 0.0f, 0.0f, 0.0f, 0.0f});
        } else {
            panelBg.setCornerRadius(dp(18.0f));
        }
        panel.setBackground(panelBg);
        panel.setClipToOutline(true);
        panel.setElevation(dp(20.0f));
        panel.setAlpha(0.0f);
        panel.setTranslationY(dp(bottomSheet ? 24.0f : 12.0f));
        panel.setScaleX(0.98f);
        panel.setScaleY(0.98f);
        this.windowBox = panel;
        FrameLayout.LayoutParams panelLp = new FrameLayout.LayoutParams(
                panelWidth, ViewGroup.LayoutParams.WRAP_CONTENT,
                bottomSheet ? (Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL) : Gravity.CENTER);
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
        addToolItem(context, list, "Listado de Precios", "\uf02c", TOOL_PRICES, 0);
        addToolItem(context, list, "Generar Códigos de Barra Imprimibles", "\uf02a", TOOL_BARCODES, 1);
        addToolItem(context, list, "Contador de Dinero", "\uf1ec", TOOL_COUNTER, 2);
        addToolItem(context, list, "Base Legal", "\uf24e", TOOL_LEGAL, 3);
        addToolItem(context, list, "Respaldar datos", "\uf56e", TOOL_BACKUP, 4);

        int maxListHeight = Math.max(dp(110.0f), screenHeight - rootPadding * 2 - dp(190.0f));
        ScrollView scroll = Ui.maxHeightScroll(context, maxListHeight);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setFillViewport(false);
        scroll.setClipToPadding(false);
        scroll.addView(list, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        body.addView(scroll, new LinearLayout.LayoutParams(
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
        iconBox.setText("\uf552");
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
        title.setText("Herramientas");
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

        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        titlebar.addView(left, leftLp);

        final TextView close = new TextView(context);
        close.setText("\uf00d");
        close.setTypeface(Ui.fa(context));
        close.setTextColor(this.palette.closeText);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.0f);
        close.setGravity(Gravity.CENTER);
        close.setIncludeFontPadding(false);
        close.setClickable(true);
        close.setFocusable(true);
        close.setContentDescription("cerrar_herramientas");
        GradientDrawable closeBg = new GradientDrawable();
        closeBg.setColor(this.palette.closeBg);
        closeBg.setCornerRadius(dp(10.0f));
        close.setBackground(closeBg);
        new PressFx(close, closeBg,
                this.palette.closeBg, this.palette.closePressedBg,
                new int[]{this.palette.closePressedBg}, new int[]{this.palette.closePressedBg},
                new TextView[]{close},
                new int[]{this.palette.closeText}, new int[]{this.palette.closePressedText},
                0, 0.94f);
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
                             final int tool, int index) {
        final LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(54.0f));
        row.setPadding(dp(12.0f), dp(10.0f), dp(12.0f), dp(10.0f));
        row.setClickable(true);
        row.setFocusable(true);
        row.setContentDescription("herramienta_" + tool);

        GradientDrawable rowBg = new GradientDrawable();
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

        TextView name = new TextView(context);
        name.setText(label);
        name.setTextColor(this.palette.itemText);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.0f);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        name.setMaxLines(2);
        name.setEllipsize(TextUtils.TruncateAt.END);
        name.setLineSpacing(0.0f, 1.05f);
        LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        nameLp.leftMargin = dp(12.0f);
        row.addView(name, nameLp);

        TextView arrow = new TextView(context);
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

        final PressFx fx = new PressFx(row, rowBg,
                this.palette.itemBg, this.palette.itemPressedBg,
                new int[]{this.palette.itemBorder}, new int[]{this.palette.itemPressedBorder},
                new TextView[]{name, arrow},
                new int[]{this.palette.itemText, this.palette.arrow},
                new int[]{this.palette.itemPressedText, this.palette.itemPressedText},
                dp(1.0f), 0.98f);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ToolsModal.this.actionDispatched) {
                    return;
                }
                ToolsModal.this.actionDispatched = true;
                fx.selectPersistent();
                row.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        dismiss();
                        dispatch(ToolsModal.this.activity, tool);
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

    private void dispatch(Activity activity, int tool) {
        try {
            if (tool == TOOL_PRICES) {
                ((MainActivity) activity).show(7);
                ((MainActivity) activity).getReportsScreen().showPriceList();
            } else if (tool == TOOL_BARCODES) {
                BarcodeToolsModal.show(activity);
            } else if (tool == TOOL_COUNTER) {
                ((MainActivity) activity).showMoneyCounter();
            } else if (tool == TOOL_LEGAL) {
                ((MainActivity) activity).openControlLegal();
            } else if (tool == TOOL_BACKUP) {
                try {
                    com.unicorniosoftware.uniinvent.SettingsScreen screen =
                            ((MainActivity) activity).getSettingsScreen();
                    if (screen instanceof UpdateSettingsScreen) {
                        ((UpdateSettingsScreen) screen).openBackupModal(false);
                    } else {
                        Ui.toast(activity, "No se pudo abrir el respaldo.");
                    }
                } catch (Exception e) {
                    Ui.toast(activity, "No se pudo abrir el respaldo.");
                }
            }
        } catch (Exception e) {
            Ui.toast(activity, "No se pudo abrir la herramienta.");
        }
    }

    /**
     * Efecto tactil equivalente al HTML: cambio animado de fondo y borde,
     * cambio de color del texto/icono y escala al pulsar.
     */
    private static final class PressFx implements View.OnTouchListener {
        private final View view;
        private final GradientDrawable background;
        private final int normalBg;
        private final int pressedBg;
        private final int[] normalBorders;
        private final int[] pressedBorders;
        private final TextView[] tintViews;
        private final int[] normalTints;
        private final int[] pressedTints;
        private final int borderWidth;
        private final float pressedScale;
        private final ArgbEvaluator argb = new ArgbEvaluator();
        private int currentBg;
        private int[] currentBorders;
        private int[] currentTints;
        private boolean pressed;
        private boolean persistent;
        private ValueAnimator animator;

        PressFx(View view, GradientDrawable background, int normalBg, int pressedBg,
                int[] normalBorders, int[] pressedBorders, TextView[] tintViews,
                int[] normalTints, int[] pressedTints, int borderWidth, float pressedScale) {
            this.view = view;
            this.background = background;
            this.normalBg = normalBg;
            this.pressedBg = pressedBg;
            this.normalBorders = normalBorders;
            this.pressedBorders = pressedBorders;
            this.tintViews = tintViews;
            this.normalTints = normalTints;
            this.pressedTints = pressedTints;
            this.borderWidth = borderWidth;
            this.pressedScale = pressedScale;
            this.currentBg = normalBg;
            this.currentBorders = normalBorders.clone();
            this.currentTints = normalTints == null ? new int[0] : normalTints.clone();
            view.setOnTouchListener(this);
        }

        void selectPersistent() {
            this.persistent = true;
            setPressed(true);
        }

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            if (this.persistent) {
                return false;
            }
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                setPressed(true);
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                setPressed(false);
            }
            return false;
        }

        private void setPressed(boolean value) {
            if (this.pressed == value) {
                return;
            }
            this.pressed = value;
            final int fromBg = this.currentBg;
            final int toBg = value ? this.pressedBg : this.normalBg;
            final int[] fromBorders = this.currentBorders.clone();
            final int[] toBorders = value ? this.pressedBorders : this.normalBorders;
            final int[] fromTints = this.currentTints.clone();
            final int[] toTints = value ? this.pressedTints : this.normalTints;
            if (this.animator != null) {
                this.animator.cancel();
            }
            this.animator = ValueAnimator.ofFloat(0.0f, 1.0f);
            this.animator.setDuration(140L);
            this.animator.setInterpolator(new DecelerateInterpolator());
            this.animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    float f = (Float) animation.getAnimatedValue();
                    int bg = blend(fromBg, toBg, f);
                    PressFx.this.currentBg = bg;
                    PressFx.this.background.setColor(bg);
                    if (PressFx.this.borderWidth > 0 && fromBorders.length > 0 && toBorders.length > 0) {
                        int border = blend(fromBorders[0], toBorders[0], f);
                        PressFx.this.currentBorders[0] = border;
                        PressFx.this.background.setStroke(PressFx.this.borderWidth, border);
                    }
                    if (PressFx.this.tintViews != null && fromTints.length == PressFx.this.tintViews.length
                            && toTints != null && toTints.length == fromTints.length) {
                        for (int i = 0; i < PressFx.this.tintViews.length; i++) {
                            int tint = blend(fromTints[i], toTints[i], f);
                            PressFx.this.currentTints[i] = tint;
                            PressFx.this.tintViews[i].setTextColor(tint);
                        }
                    }
                }
            });
            this.animator.start();
            this.view.animate().cancel();
            float targetScale = value ? this.pressedScale : 1.0f;
            this.view.animate()
                    .scaleX(targetScale)
                    .scaleY(targetScale)
                    .setDuration(100L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }

        private int blend(int from, int to, float fraction) {
            if (this.argb == null) {
                return to;
            }
            return (Integer) this.argb.evaluate(fraction, from, to);
        }
    }
}
