package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.ReplacementSpan;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/**
 * Modal nativo estilo Windows 11 Fluent para cerrar sesión o terminar la aplicación.
 * Adapta sus colores al tema claro u oscuro y conserva las animaciones de los botones
 * del diseno original (elevacion, desplazamiento vertical y cambio de estado).
 */
public final class ExitModal extends Dialog {
    private final MainActivity host;
    private final Palette palette;
    private final String userName;
    private View windowBox;
    private boolean entranceAnimated = false;

    private static final class Palette {
        int overlayInner;
        int overlayOuter;
        int titleTop;
        int titleBottom;
        int titleBorder;
        int titleText;
        int titleShadow;
        int titleIcon;
        int titleIconGlow;
        int closeIcon;
        int closeHoverColor;
        int closeHoverBg;
        int contentTop;
        int contentBottom;
        int outerBorder;
        int questionText;
        int pillBg;
        int pillBorder;
        int pillText;
        int orText;
        int terminateText;
        int buttonBg;
        int buttonHoverBg;
        int buttonPressedBg;
        int buttonBorder;
        int buttonHoverBorder;
        int buttonText;
        int cancelIcon;
        int appIcon;
        int sessionIcon;
        int iconShadow;
    }

    private ExitModal(MainActivity host, String userName) {
        super(host);
        this.host = host;
        this.userName = userName;
        this.palette = buildPalette(host);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(false);
        setCanceledOnTouchOutside(false);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        build();
    }

    public static void show(MainActivity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        UserStore.User user = UserStore.currentUser(activity);
        String name = user != null && user.name != null && !user.name.trim().isEmpty()
                ? user.name.trim()
                : "Usuario";
        new ExitModal(activity, name).show();
    }

    private static Palette buildPalette(Context context) {
        Palette p = new Palette();
        if (Ui.isDark(context)) {
            p.overlayInner = 0xBF000000;
            p.overlayOuter = 0xEB000000;
            p.titleTop = 0xFF1A2634;
            p.titleBottom = 0xFF16202B;
            p.titleBorder = 0x4064A0DC;
            p.titleText = 0xFFE6EDF3;
            p.titleShadow = 0x99000000;
            p.titleIcon = 0xFFFF5C5C;
            p.titleIconGlow = 0x80FF5C5C;
            p.closeIcon = 0xFF9AA8B5;
            p.closeHoverColor = 0xFFFF5C5C;
            p.closeHoverBg = 0x1AFF5C5C;
            p.contentTop = 0xFF2E2E2E;
            p.contentBottom = 0xFF282828;
            p.outerBorder = 0x14FFFFFF;
            p.questionText = 0xFFFFFFFF;
            p.pillBg = 0x14FFFFFF;
            p.pillBorder = 0x1FFFFFFF;
            p.pillText = 0xFFFFFFFF;
            p.orText = 0xFFA8A8A8;
            p.terminateText = 0xFFFFB74D;
            p.buttonBg = 0xFF3A3A3A;
            p.buttonHoverBg = 0xFF4A4A4A;
            p.buttonPressedBg = 0xFF2E2E2E;
            p.buttonBorder = 0x1AFFFFFF;
            p.buttonHoverBorder = 0x33FFFFFF;
            p.buttonText = 0xFFF0F0F0;
            p.cancelIcon = 0xFFB0B0B0;
            p.appIcon = 0xFFFF8A5C;
            p.sessionIcon = 0xFF6CB4EE;
            p.iconShadow = 0x66000000;
        } else {
            p.overlayInner = 0x99101828;
            p.overlayOuter = 0xE6101828;
            p.titleTop = 0xFFEDF2F9;
            p.titleBottom = 0xFFDEE7F3;
            p.titleBorder = 0x40466EA0;
            p.titleText = 0xFF1A2634;
            p.titleShadow = 0x33000000;
            p.titleIcon = 0xFFD64545;
            p.titleIconGlow = 0x59D64545;
            p.closeIcon = 0xFF64748B;
            p.closeHoverColor = 0xFFD64545;
            p.closeHoverBg = 0x1AD64545;
            p.contentTop = 0xFFFFFFFF;
            p.contentBottom = 0xFFF3F5F9;
            p.outerBorder = 0x1A000000;
            p.questionText = 0xFF1F2937;
            p.pillBg = 0xFFE8EEF7;
            p.pillBorder = 0xFFC8D4E3;
            p.pillText = 0xFF111827;
            p.orText = 0xFF6B7280;
            p.terminateText = 0xFFB45309;
            p.buttonBg = 0xFFF0F3F8;
            p.buttonHoverBg = 0xFFE4EAF2;
            p.buttonPressedBg = 0xFFD9E1EB;
            p.buttonBorder = 0xFFC9D3DF;
            p.buttonHoverBorder = 0xFF9FB0C4;
            p.buttonText = 0xFF1F2937;
            p.cancelIcon = 0xFF6B7280;
            p.appIcon = 0xFFD9480F;
            p.sessionIcon = 0xFF1D6FB8;
            p.iconShadow = 0x33000000;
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
                    if (ExitModal.this.windowBox == null) {
                        return;
                    }
                    ExitModal.this.windowBox.animate()
                            .alpha(1.0f)
                            .scaleX(1.0f)
                            .scaleY(1.0f)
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

    private void build() {
        Context context = getContext();
        FrameLayout root = new FrameLayout(context);
        root.setClipChildren(false);
        root.setClipToPadding(false);
        int rootPadding = dp(16.0f);
        root.setPadding(rootPadding, rootPadding, rootPadding, rootPadding);
        root.setBackground(new RadialOverlayDrawable(this.palette.overlayInner, this.palette.overlayOuter));

        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        float density = context.getResources().getDisplayMetrics().density;
        int widthDp = density > 0.0f ? Math.round(screenWidth / density) : 0;
        boolean compact = widthDp <= 480;
        int boxWidth = Math.min(screenWidth - rootPadding * 2, dp(520.0f));

        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setColor(this.palette.contentBottom);
        boxBg.setCornerRadius(dp(12.0f));
        boxBg.setStroke(dp(1.0f), this.palette.outerBorder);
        box.setBackground(boxBg);
        box.setClipToOutline(true);
        box.setElevation(dp(24.0f));
        box.setAlpha(0.0f);
        box.setScaleX(0.97f);
        box.setScaleY(0.97f);
        this.windowBox = box;

        FrameLayout.LayoutParams boxLp = new FrameLayout.LayoutParams(boxWidth, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        root.addView(box, boxLp);

        box.addView(buildTitlebar(context), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View titleLine = new View(context);
        titleLine.setBackgroundColor(this.palette.titleBorder);
        box.addView(titleLine, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1.0f)));

        box.addView(buildContent(context, compact), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(root);
    }

    private View buildTitlebar(Context context) {
        LinearLayout titlebar = new LinearLayout(context);
        titlebar.setOrientation(LinearLayout.HORIZONTAL);
        titlebar.setGravity(Gravity.CENTER_VERTICAL);
        titlebar.setPadding(dp(18.0f), dp(12.0f), dp(8.0f), dp(12.0f));
        titlebar.setMinimumHeight(dp(54.0f));

        GradientDrawable titleBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{this.palette.titleTop, this.palette.titleBottom});
        float r = dp(12.0f);
        titleBg.setCornerRadii(new float[]{r, r, r, r, 0.0f, 0.0f, 0.0f, 0.0f});
        titlebar.setBackground(titleBg);

        TextView icon = Ui.faIcon(context, "\uf011", this.palette.titleIcon, 22.0f);
        icon.setIncludeFontPadding(false);
        icon.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        icon.setShadowLayer(dp(6.0f), 0.0f, 0.0f, this.palette.titleIconGlow);
        titlebar.addView(icon, new LinearLayout.LayoutParams(dp(30.0f), dp(30.0f)));

        TextView title = new TextView(context);
        title.setText("Cerrar Sesión / Aplicación");
        title.setTextColor(this.palette.titleText);
        title.setTextSize(2, 16.5f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setLetterSpacing(0.02f);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        title.setShadowLayer(dp(2.0f), 0.0f, dp(1.0f), this.palette.titleShadow);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        titleLp.leftMargin = dp(10.0f);
        titlebar.addView(title, titleLp);

        final TextView close = new TextView(context);
        close.setText("\uf00d");
        close.setTypeface(Ui.fa(context));
        close.setTextSize(2, 18.0f);
        close.setGravity(Gravity.CENTER);
        close.setIncludeFontPadding(false);
        close.setContentDescription("cerrar_modal");
        int[][] states = new int[][]{
                new int[]{android.R.attr.state_pressed},
                new int[]{android.R.attr.state_hovered},
                new int[]{}
        };
        close.setTextColor(new ColorStateList(states, new int[]{
                this.palette.closeHoverColor,
                this.palette.closeHoverColor,
                this.palette.closeIcon
        }));
        GradientDrawable closeHover = new GradientDrawable();
        closeHover.setColor(this.palette.closeHoverBg);
        closeHover.setCornerRadius(dp(6.0f));
        StateListDrawable closeBg = new StateListDrawable();
        closeBg.addState(new int[]{android.R.attr.state_pressed}, closeHover);
        closeBg.addState(new int[]{android.R.attr.state_hovered}, closeHover);
        closeBg.addState(new int[]{}, new ColorDrawable(Color.TRANSPARENT));
        close.setBackground(closeBg);
        close.setClickable(true);
        close.setFocusable(true);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(dp(36.0f), dp(36.0f));
        closeLp.leftMargin = dp(4.0f);
        titlebar.addView(close, closeLp);

        return titlebar;
    }

    private View buildContent(Context context, boolean compact) {
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(28.0f), dp(24.0f), dp(28.0f), dp(28.0f));
        content.setClipChildren(false);

        GradientDrawable contentBg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{this.palette.contentTop, this.palette.contentBottom});
        float r = dp(12.0f);
        contentBg.setCornerRadii(new float[]{0.0f, 0.0f, 0.0f, 0.0f, r, r, r, r});
        content.setBackground(contentBg);

        TextView question = new TextView(context);
        SpannableStringBuilder text = new SpannableStringBuilder();
        text.append("¿Desea Cerrar la sesión de:");
        text.append("\n");
        int pillStart = text.length();
        text.append(this.userName);
        text.setSpan(new PillSpan(context, this.palette), pillStart, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.append("  ");
        int orStart = text.length();
        text.append("o");
        text.setSpan(new ForegroundColorSpan(this.palette.orText), orStart, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.append("\n");
        int terminateStart = text.length();
        text.append("¿Termina Aplicación?");
        text.setSpan(new ForegroundColorSpan(this.palette.terminateText), terminateStart, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        question.setText(text);
        question.setTextColor(this.palette.questionText);
        question.setTextSize(2, 20.0f);
        question.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        question.setLineSpacing(dp(6.0f), 1.15f);
        question.setPadding(0, dp(2.0f), 0, 0);
        LinearLayout.LayoutParams questionLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        questionLp.bottomMargin = dp(26.0f);
        content.addView(question, questionLp);

        ButtonRow row = new ButtonRow(context, dp(12.0f), compact);
        row.setClipChildren(false);
        row.setClipToPadding(false);

        row.addView(createWinButton(context, "Cancelar", "\uf05e", this.palette.cancelIcon, compact, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        }));
        row.addView(createWinButton(context, "APP", "\uf410", this.palette.appIcon, compact, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                ExitModal.this.host.finishAffinity();
            }
        }));
        row.addView(createWinButton(context, "Sesión", "\uf2f5", this.palette.sessionIcon, compact, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                UserStore.logout(ExitModal.this.host);
                Intent intent = new Intent(ExitModal.this.host, AuthActivity.class);
                ExitModal.this.host.startActivity(intent);
                ExitModal.this.host.finishAffinity();
            }
        }));
        content.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return content;
    }

    private View createWinButton(Context context, String label, String glyph, int iconColor, boolean compact, View.OnClickListener listener) {
        final LinearLayout button = new LinearLayout(context);
        button.setOrientation(LinearLayout.HORIZONTAL);
        button.setGravity(Gravity.CENTER);
        button.setClickable(true);
        button.setFocusable(true);
        button.setContentDescription(label);
        button.setMinimumHeight(0);
        button.setMinimumWidth(compact ? 0 : dp(100.0f));
        button.setPadding(dp(compact ? 12.0f : 20.0f), dp(10.0f), dp(compact ? 12.0f : 20.0f), dp(10.0f));
        button.setBackground(buttonBackground());
        button.setTranslationZ(dp(2.0f));

        TextView icon = Ui.faIcon(context, glyph, iconColor, 16.0f);
        icon.setIncludeFontPadding(false);
        icon.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        icon.setShadowLayer(dp(4.0f), 0.0f, 0.0f, this.palette.iconShadow);
        button.addView(icon, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView text = new TextView(context);
        text.setText(label);
        text.setTextColor(this.palette.buttonText);
        text.setTextSize(2, compact ? 14.4f : 15.2f);
        text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        text.setLetterSpacing(0.01f);
        text.setSingleLine(true);
        text.setIncludeFontPadding(false);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        textLp.leftMargin = dp(8.0f);
        button.addView(text, textLp);

        button.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    animateButton(button, dp(1.0f), dp(1.0f));
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    animateButton(button, 0.0f, dp(2.0f));
                }
                return false;
            }
        });
        button.setOnHoverListener(new View.OnHoverListener() {
            @Override
            public boolean onHover(View view, MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_HOVER_ENTER) {
                    animateButton(button, -dp(1.0f), dp(4.0f));
                } else if (action == MotionEvent.ACTION_HOVER_EXIT) {
                    animateButton(button, 0.0f, dp(2.0f));
                }
                return false;
            }
        });
        button.setOnClickListener(listener);
        return button;
    }

    private Drawable buttonBackground() {
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(this.palette.buttonBg);
        normal.setCornerRadius(dp(8.0f));
        normal.setStroke(dp(1.0f), this.palette.buttonBorder);

        GradientDrawable hover = new GradientDrawable();
        hover.setColor(this.palette.buttonHoverBg);
        hover.setCornerRadius(dp(8.0f));
        hover.setStroke(dp(1.0f), this.palette.buttonHoverBorder);

        GradientDrawable pressed = new GradientDrawable();
        pressed.setColor(this.palette.buttonPressedBg);
        pressed.setCornerRadius(dp(8.0f));
        pressed.setStroke(dp(1.0f), this.palette.buttonBorder);

        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, pressed);
        states.addState(new int[]{android.R.attr.state_hovered}, hover);
        states.addState(new int[]{}, normal);
        return states;
    }

    private void animateButton(View view, float translationY, float translationZ) {
        view.animate().cancel();
        view.animate()
                .translationY(translationY)
                .translationZ(translationZ)
                .setDuration(150L)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    /** Fondo radial oscuro, similar al overlay de Windows 11 del diseno HTML. */
    private static final class RadialOverlayDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int innerColor;
        private final int outerColor;

        RadialOverlayDrawable(int innerColor, int outerColor) {
            this.innerColor = innerColor;
            this.outerColor = outerColor;
        }

        @Override
        protected void onBoundsChange(android.graphics.Rect bounds) {
            super.onBoundsChange(bounds);
            float width = bounds.width();
            float height = bounds.height();
            if (width > 0.0f && height > 0.0f) {
                float radius = Math.max(width, height) * 1.05f;
                this.paint.setShader(new RadialGradient(
                        width * 0.2f,
                        height * 0.3f,
                        radius,
                        new int[]{this.innerColor, this.outerColor},
                        new float[]{0.0f, 1.0f},
                        Shader.TileMode.CLAMP));
            }
        }

        @Override
        public void draw(Canvas canvas) {
            canvas.drawRect(getBounds(), this.paint);
        }

        @Override
        public void setAlpha(int alpha) {
            this.paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter colorFilter) {
            this.paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    /** Pildora redondeada del nombre de usuario dentro del texto de la pregunta. */
    private final class PillSpan extends ReplacementSpan {
        private final int padH;
        private final int padV;
        private final int marginH;
        private final float radius;
        private final float stroke;

        PillSpan(Context context, Palette palette) {
            this.padH = Ui.dp(context, 12.0f);
            this.padV = Ui.dp(context, 3.0f);
            this.marginH = Ui.dp(context, 6.0f);
            this.radius = Ui.dp(context, 40.0f);
            this.stroke = Ui.dp(context, 1.0f);
        }

        private void configure(Paint paint) {
            paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        }

        @Override
        public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
            Paint p = new Paint(paint);
            configure(p);
            int width = (int) Math.ceil(p.measureText(text, start, end));
            if (fm != null) {
                Paint.FontMetricsInt metrics = p.getFontMetricsInt();
                fm.ascent = Math.min(fm.ascent, metrics.ascent - this.padV);
                fm.descent = Math.max(fm.descent, metrics.descent + this.padV);
                fm.top = Math.min(fm.top, metrics.top - this.padV);
                fm.bottom = Math.max(fm.bottom, metrics.bottom + this.padV);
            }
            return width + this.padH * 2 + this.marginH * 2;
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {
            Paint p = new Paint(paint);
            configure(p);
            float textWidth = p.measureText(text, start, end);
            float left = x + this.marginH;
            float right = left + textWidth + this.padH * 2;
            Paint.FontMetricsInt metrics = p.getFontMetricsInt();
            float rectTop = y + metrics.ascent - this.padV;
            float rectBottom = y + metrics.descent + this.padV;

            Paint shape = new Paint(Paint.ANTI_ALIAS_FLAG);
            shape.setStyle(Paint.Style.FILL);
            shape.setColor(ExitModal.this.palette.pillBg);
            canvas.drawRoundRect(new RectF(left, rectTop, right, rectBottom), this.radius, this.radius, shape);
            shape.setStyle(Paint.Style.STROKE);
            shape.setStrokeWidth(this.stroke);
            shape.setColor(ExitModal.this.palette.pillBorder);
            float inset = this.stroke / 2.0f;
            canvas.drawRoundRect(new RectF(left + inset, rectTop + inset, right - inset, rectBottom - inset), this.radius, this.radius, shape);

            p.setColor(ExitModal.this.palette.pillText);
            canvas.drawText(text, start, end, left + this.padH, y, p);
        }
    }

    /** Fila de botones con salto de linea adaptable, al estilo flex-wrap del diseno HTML. */
    private final class ButtonRow extends ViewGroup {
        private final int gap;
        private final boolean grow;
        private final List<List<View>> lines = new ArrayList<>();

        ButtonRow(Context context, int gap, boolean grow) {
            super(context);
            this.gap = gap;
            this.grow = grow;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int widthMode = MeasureSpec.getMode(widthMeasureSpec);
            int widthSize = MeasureSpec.getSize(widthMeasureSpec);
            int available = widthMode == MeasureSpec.UNSPECIFIED
                    ? Integer.MAX_VALUE
                    : Math.max(0, widthSize - getPaddingLeft() - getPaddingRight());
            this.lines.clear();
            List<View> current = new ArrayList<>();
            int currentWidth = 0;

            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == GONE) {
                    continue;
                }
                child.measure(
                        MeasureSpec.makeMeasureSpec(available, MeasureSpec.AT_MOST),
                        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                int childWidth = child.getMeasuredWidth();
                if (!current.isEmpty() && currentWidth + this.gap + childWidth > available) {
                    this.lines.add(current);
                    current = new ArrayList<>();
                    currentWidth = 0;
                }
                if (!current.isEmpty()) {
                    currentWidth += this.gap;
                }
                current.add(child);
                currentWidth += childWidth;
            }
            if (!current.isEmpty()) {
                this.lines.add(current);
            }

            int totalHeight = getPaddingTop() + getPaddingBottom();
            for (int lineIndex = 0; lineIndex < this.lines.size(); lineIndex++) {
                List<View> line = this.lines.get(lineIndex);
                int lineWidth = 0;
                for (int i = 0; i < line.size(); i++) {
                    if (i > 0) {
                        lineWidth += this.gap;
                    }
                    lineWidth += line.get(i).getMeasuredWidth();
                }
                if (this.grow && available != Integer.MAX_VALUE && lineWidth < available) {
                    int count = line.size();
                    int extra = available - lineWidth;
                    int base = extra / count;
                    int remainder = extra % count;
                    for (int i = 0; i < count; i++) {
                        View child = line.get(i);
                        int newWidth = child.getMeasuredWidth() + base + (i < remainder ? 1 : 0);
                        child.measure(
                                MeasureSpec.makeMeasureSpec(newWidth, MeasureSpec.EXACTLY),
                                MeasureSpec.makeMeasureSpec(child.getMeasuredHeight(), MeasureSpec.EXACTLY));
                    }
                }
                int lineHeight = 0;
                for (View child : line) {
                    lineHeight = Math.max(lineHeight, child.getMeasuredHeight());
                }
                totalHeight += lineHeight;
                if (lineIndex > 0) {
                    totalHeight += this.gap;
                }
            }

            int measuredWidth = widthMode == MeasureSpec.UNSPECIFIED ? getPaddingLeft() + getPaddingRight() : widthSize;
            setMeasuredDimension(measuredWidth, resolveSize(totalHeight, heightMeasureSpec));
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            int available = right - left - getPaddingLeft() - getPaddingRight();
            int y = getPaddingTop();
            for (int lineIndex = 0; lineIndex < this.lines.size(); lineIndex++) {
                List<View> line = this.lines.get(lineIndex);
                int lineWidth = 0;
                for (int i = 0; i < line.size(); i++) {
                    if (i > 0) {
                        lineWidth += this.gap;
                    }
                    lineWidth += line.get(i).getMeasuredWidth();
                }
                int x = this.grow
                        ? getPaddingLeft()
                        : getPaddingLeft() + Math.max(0, available - lineWidth);
                int lineHeight = 0;
                for (View child : line) {
                    int childWidth = child.getMeasuredWidth();
                    int childHeight = child.getMeasuredHeight();
                    child.layout(x, y, x + childWidth, y + childHeight);
                    x += childWidth + this.gap;
                    lineHeight = Math.max(lineHeight, childHeight);
                }
                y += lineHeight + this.gap;
            }
        }
    }
}
