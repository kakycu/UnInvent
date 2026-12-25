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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Modal nativo del menu de producto en la pestana Inventario.
 * Replica el diseno HTML compacto con cabecera, acciones tactiles, pie y
 * animaciones de pulsacion, adaptado a los temas oscuro y claro.
 */
public final class ProductMenuModal extends Dialog {
    public static final int ACTION_EDIT = 0;
    public static final int ACTION_ADD_STOCK = 1;
    public static final int ACTION_SELL = 2;
    public static final int ACTION_SHARE = 3;
    public static final int ACTION_VIEW_IMAGE = 4;
    public static final int ACTION_DELETE = 5;

    public interface OnActionListener {
        void onAction(int action);
    }

    private final Palette palette;
    private final OnActionListener listener;
    private View windowBox;
    private boolean entranceAnimated = false;

    private static final class Palette {
        int scrim;
        int modalBg;
        int modalBorder;
        int headerBg;
        int textMain;
        int textMuted;
        int accent;
        int danger;
        int dangerSoft;
        int dangerBg;
        int pressBg;
        int iconStart;
        int iconEnd;
        int whatsapp;
        int footerBg;
        int btnCloseBg;
        int btnCloseBorder;
        int btnCloseActiveBg;
    }

    private ProductMenuModal(Activity activity, String productName, OnActionListener listener) {
        super(activity);
        this.listener = listener;
        this.palette = buildPalette(activity);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        build(productName);
    }

    public static void show(Activity activity, String productName, OnActionListener listener) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        new ProductMenuModal(activity, productName, listener).show();
    }

    private static Palette buildPalette(Context context) {
        Palette p = new Palette();
        // El degradado morado del icono de edicion es el mismo en ambos temas.
        p.iconStart = 0xFFA855F7;
        p.iconEnd = 0xFF7E22CE;
        if (Ui.isDark(context)) {
            p.scrim = 0xB30C0C12;
            p.modalBg = 0xFF16161F;
            p.modalBorder = 0x14FFFFFF;
            p.headerBg = 0x05FFFFFF;
            p.textMain = 0xFFF1F2F6;
            p.textMuted = 0xFF8B8D98;
            p.accent = 0xFFA855F7;
            p.danger = 0xFFF87171;
            p.dangerSoft = 0x24F87171;
            p.dangerBg = 0xFFEF4444;
            p.pressBg = 0x12FFFFFF;
            p.whatsapp = 0xFF25D366;
            p.footerBg = 0x26000000;
            p.btnCloseBg = 0x12FFFFFF;
            p.btnCloseBorder = 0x1AFFFFFF;
            p.btnCloseActiveBg = 0x24FFFFFF;
        } else {
            p.scrim = 0x8C000000;
            p.modalBg = 0xFFFFFFFF;
            p.modalBorder = 0x1A0F172A;
            p.headerBg = 0x050F172A;
            p.textMain = 0xFF1B2A3D;
            p.textMuted = 0xFF64748B;
            p.accent = 0xFF9333EA;
            p.danger = 0xFFDC2626;
            p.dangerSoft = 0x1ADC2626;
            p.dangerBg = 0xFFEF4444;
            p.pressBg = 0x120F172A;
            p.whatsapp = 0xFF1DA851;
            p.footerBg = 0x080F172A;
            p.btnCloseBg = 0x0D0F172A;
            p.btnCloseBorder = 0x1F0F172A;
            p.btnCloseActiveBg = 0x1A0F172A;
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
                    if (ProductMenuModal.this.windowBox == null) {
                        return;
                    }
                    ProductMenuModal.this.windowBox.animate()
                            .alpha(1.0f)
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .translationY(0.0f)
                            .setDuration(200L)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                }
            });
        }
    }

    private int dp(float value) {
        return Ui.dp(getContext(), value);
    }

    private void build(String productName) {
        final Context context = getContext();
        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(this.palette.scrim);
        root.setClipChildren(false);
        root.setClipToPadding(false);
        int rootPadding = dp(16.0f);
        root.setPadding(rootPadding, rootPadding, rootPadding, rootPadding);
        root.setClickable(true);
        root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        int boxWidth = Math.min(Math.max(1, screenWidth - rootPadding * 2), dp(340.0f));

        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setClickable(true);
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setColor(this.palette.modalBg);
        boxBg.setCornerRadius(dp(16.0f));
        boxBg.setStroke(dp(1.0f), this.palette.modalBorder);
        box.setBackground(boxBg);
        box.setClipToOutline(true);
        box.setElevation(dp(20.0f));
        box.setAlpha(0.0f);
        box.setScaleX(0.96f);
        box.setScaleY(0.96f);
        box.setTranslationY(dp(6.0f));
        this.windowBox = box;

        root.addView(box, new FrameLayout.LayoutParams(boxWidth, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        box.addView(buildHeader(context, productName), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View headerLine = new View(context);
        headerLine.setBackgroundColor(this.palette.modalBorder);
        box.addView(headerLine, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1.0f)));

        int screenHeight = context.getResources().getDisplayMetrics().heightPixels;
        int maxBodyHeight = Math.max(dp(120.0f), screenHeight - dp(214.0f));
        ScrollView bodyScroll = Ui.maxHeightScroll(context, maxBodyHeight);
        bodyScroll.setVerticalScrollBarEnabled(false);
        bodyScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        bodyScroll.setFillViewport(false);
        bodyScroll.setClipToPadding(false);
        bodyScroll.addView(buildBody(context), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(bodyScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View footerLine = new View(context);
        footerLine.setBackgroundColor(this.palette.modalBorder);
        box.addView(footerLine, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1.0f)));

        box.addView(buildFooter(context), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(root);
    }

    private View buildHeader(Context context, String productName) {
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(12.0f), dp(10.0f), dp(12.0f), dp(10.0f));
        GradientDrawable headerBg = new GradientDrawable();
        headerBg.setColor(this.palette.headerBg);
        float r = dp(16.0f);
        headerBg.setCornerRadii(new float[]{r, r, r, r, 0.0f, 0.0f, 0.0f, 0.0f});
        header.setBackground(headerBg);

        LinearLayout productInfo = new LinearLayout(context);
        productInfo.setOrientation(LinearLayout.HORIZONTAL);
        productInfo.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        header.addView(productInfo, infoLp);

        TextView productIcon = new TextView(context);
        productIcon.setText("\uf044");
        productIcon.setTypeface(Ui.fa(context));
        productIcon.setTextColor(Color.WHITE);
        productIcon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.6f);
        productIcon.setGravity(Gravity.CENTER);
        productIcon.setIncludeFontPadding(false);
        GradientDrawable iconBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{this.palette.iconStart, this.palette.iconEnd});
        iconBg.setCornerRadius(dp(8.0f));
        productIcon.setBackground(iconBg);
        productInfo.addView(productIcon, new LinearLayout.LayoutParams(dp(30.0f), dp(30.0f)));

        TextView title = new TextView(context);
        title.setText(productName == null ? "" : productName);
        title.setTextColor(this.palette.textMain);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.6f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setIncludeFontPadding(false);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        titleLp.leftMargin = dp(9.0f);
        productInfo.addView(title, titleLp);

        final TextView close = new TextView(context);
        close.setText("\uf00d");
        close.setTypeface(Ui.fa(context));
        close.setTextColor(this.palette.textMuted);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.2f);
        close.setGravity(Gravity.CENTER);
        close.setIncludeFontPadding(false);
        close.setClickable(true);
        close.setFocusable(true);
        close.setContentDescription("cerrar_modal");
        GradientDrawable closeBg = new GradientDrawable();
        closeBg.setColor(Color.TRANSPARENT);
        closeBg.setCornerRadius(dp(8.0f));
        close.setBackground(closeBg);
        new PressFx(close, closeBg, Color.TRANSPARENT, this.palette.dangerBg, 0.94f,
                close, this.palette.textMuted, Color.WHITE);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        header.addView(close, new LinearLayout.LayoutParams(dp(36.0f), dp(36.0f)));
        return header;
    }

    private View buildBody(Context context) {
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(6.0f), dp(6.0f), dp(6.0f), dp(6.0f));

        body.addView(buildActionRow(context, "Editar producto", "\uf044", 0, this.palette.accent,
                false, ACTION_EDIT));
        body.addView(buildActionRow(context, "Agregar stock", "\uf067", 0, this.palette.accent,
                false, ACTION_ADD_STOCK));
        body.addView(buildActionRow(context, "Vender", "\uf07a", 0, this.palette.accent,
                false, ACTION_SELL));
        body.addView(buildActionRow(context, "Compartir por WhatsApp", null, R.drawable.ic_whatsapp,
                this.palette.whatsapp, false, ACTION_SHARE));
        body.addView(buildActionRow(context, "Ver imagen del producto", "\uf03e", 0, this.palette.accent,
                false, ACTION_VIEW_IMAGE));

        View divider = new View(context);
        divider.setBackgroundColor(this.palette.modalBorder);
        LinearLayout.LayoutParams dividerLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1.0f));
        dividerLp.leftMargin = dp(8.0f);
        dividerLp.rightMargin = dp(8.0f);
        dividerLp.topMargin = dp(4.0f);
        dividerLp.bottomMargin = dp(4.0f);
        body.addView(divider, dividerLp);

        body.addView(buildActionRow(context, "Eliminar", "\uf2ed", 0, this.palette.danger,
                true, ACTION_DELETE));
        return body;
    }

    private View buildActionRow(Context context, String label, String glyph, int iconRes, int iconColor,
                                boolean danger, final int action) {
        final LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(44.0f));
        row.setPadding(dp(10.0f), dp(8.0f), dp(10.0f), dp(8.0f));
        row.setClickable(true);
        row.setFocusable(true);
        row.setContentDescription(label);

        GradientDrawable rowBg = new GradientDrawable();
        rowBg.setColor(Color.TRANSPARENT);
        rowBg.setCornerRadius(dp(10.0f));
        row.setBackground(rowBg);

        if (iconRes != 0) {
            ImageView image = new ImageView(context);
            image.setImageResource(iconRes);
            image.setColorFilter(iconColor);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            FrameLayout wrap = new FrameLayout(context);
            wrap.addView(image, new FrameLayout.LayoutParams(dp(15.2f), dp(15.2f), Gravity.CENTER));
            row.addView(wrap, new LinearLayout.LayoutParams(dp(20.0f), dp(20.0f)));
        } else {
            TextView icon = faIcon(context, glyph, iconColor, 15.2f);
            row.addView(icon, new LinearLayout.LayoutParams(dp(20.0f), dp(20.0f)));
        }

        TextView text = new TextView(context);
        text.setText(label);
        text.setTextColor(danger ? this.palette.danger : this.palette.textMain);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.0f);
        text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        text.setSingleLine(true);
        text.setEllipsize(TextUtils.TruncateAt.END);
        text.setIncludeFontPadding(false);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        textLp.leftMargin = dp(11.0f);
        row.addView(text, textLp);

        final int pressedBg = danger ? this.palette.dangerSoft : this.palette.pressBg;
        new PressFx(row, rowBg, Color.TRANSPARENT, pressedBg, 0.985f, null, 0, 0);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                if (ProductMenuModal.this.listener != null) {
                    ProductMenuModal.this.listener.onAction(action);
                }
            }
        });
        return row;
    }

    private View buildFooter(Context context) {
        LinearLayout footer = new LinearLayout(context);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        footer.setPadding(dp(10.0f), dp(8.0f), dp(10.0f), dp(8.0f));
        GradientDrawable footerBg = new GradientDrawable();
        footerBg.setColor(this.palette.footerBg);
        float r = dp(16.0f);
        footerBg.setCornerRadii(new float[]{0.0f, 0.0f, 0.0f, 0.0f, r, r, r, r});
        footer.setBackground(footerBg);

        final LinearLayout closeBtn = new LinearLayout(context);
        closeBtn.setOrientation(LinearLayout.HORIZONTAL);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setMinimumHeight(dp(36.0f));
        closeBtn.setPadding(dp(14.0f), 0, dp(14.0f), 0);
        closeBtn.setClickable(true);
        closeBtn.setFocusable(true);
        closeBtn.setContentDescription("Cerrar");

        GradientDrawable closeBg = new GradientDrawable();
        closeBg.setColor(this.palette.btnCloseBg);
        closeBg.setCornerRadius(dp(9.0f));
        closeBg.setStroke(dp(1.0f), this.palette.btnCloseBorder);
        closeBtn.setBackground(closeBg);

        TextView closeIcon = faIcon(context, "\uf00d", this.palette.textMain, 12.8f);
        closeBtn.addView(closeIcon, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView closeText = new TextView(context);
        closeText.setText("Cerrar");
        closeText.setTextColor(this.palette.textMain);
        closeText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.8f);
        closeText.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        closeText.setSingleLine(true);
        closeText.setIncludeFontPadding(false);
        LinearLayout.LayoutParams closeTextLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        closeTextLp.leftMargin = dp(6.0f);
        closeBtn.addView(closeText, closeTextLp);

        new PressFx(closeBtn, closeBg, this.palette.btnCloseBg, this.palette.btnCloseActiveBg, 0.97f, null, 0, 0);
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        footer.addView(closeBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return footer;
    }

    private TextView faIcon(Context context, String glyph, int color, float sizeSp) {
        TextView icon = new TextView(context);
        icon.setText(glyph);
        icon.setTypeface(Ui.fa(context));
        icon.setTextColor(color);
        icon.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        icon.setGravity(Gravity.CENTER);
        icon.setIncludeFontPadding(false);
        return icon;
    }

    /**
     * Animaciones del HTML: fondo (transition 0.12s ease), color del icono
     * (0.12s ease) y escala al mantener pulsado (0.08s ease).
     */
    private static final class PressFx implements View.OnTouchListener {
        private final View view;
        private final GradientDrawable background;
        private final int normalColor;
        private final int pressedColor;
        private final float pressedScale;
        private final TextView tintTarget;
        private final int normalTint;
        private final int pressedTint;
        private int currentColor;
        private int currentTint;
        private boolean pressed;
        private ValueAnimator colorAnimator;
        private ValueAnimator tintAnimator;

        PressFx(View view, GradientDrawable background, int normalColor, int pressedColor,
                float pressedScale, TextView tintTarget, int normalTint, int pressedTint) {
            this.view = view;
            this.background = background;
            this.normalColor = normalColor;
            this.pressedColor = pressedColor;
            this.pressedScale = pressedScale;
            this.tintTarget = tintTarget;
            this.normalTint = normalTint;
            this.pressedTint = pressedTint;
            this.currentColor = normalColor;
            this.currentTint = normalTint;
            view.setOnTouchListener(this);
        }

        private void animateColor(final boolean pressed) {
            if (this.colorAnimator != null) {
                this.colorAnimator.cancel();
            }
            final int target = pressed ? this.pressedColor : this.normalColor;
            this.colorAnimator = ValueAnimator.ofObject(new ArgbEvaluator(), this.currentColor, target);
            this.colorAnimator.setDuration(120L);
            this.colorAnimator.setInterpolator(new DecelerateInterpolator());
            this.colorAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    int value = (Integer) animation.getAnimatedValue();
                    PressFx.this.currentColor = value;
                    PressFx.this.background.setColor(value);
                }
            });
            this.colorAnimator.start();
        }

        private void animateTint(final boolean pressed) {
            if (this.tintTarget == null) {
                return;
            }
            if (this.tintAnimator != null) {
                this.tintAnimator.cancel();
            }
            final int target = pressed ? this.pressedTint : this.normalTint;
            this.tintAnimator = ValueAnimator.ofObject(new ArgbEvaluator(), this.currentTint, target);
            this.tintAnimator.setDuration(120L);
            this.tintAnimator.setInterpolator(new DecelerateInterpolator());
            this.tintAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    int value = (Integer) animation.getAnimatedValue();
                    PressFx.this.currentTint = value;
                    PressFx.this.tintTarget.setTextColor(value);
                }
            });
            this.tintAnimator.start();
        }

        private void setPressed(boolean pressed) {
            if (this.pressed == pressed) {
                return;
            }
            this.pressed = pressed;
            animateColor(pressed);
            animateTint(pressed);
            this.view.animate().cancel();
            float targetScale = pressed ? this.pressedScale : 1.0f;
            this.view.animate()
                    .scaleX(targetScale)
                    .scaleY(targetScale)
                    .setDuration(80L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                setPressed(true);
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                setPressed(false);
            }
            return false;
        }
    }
}
