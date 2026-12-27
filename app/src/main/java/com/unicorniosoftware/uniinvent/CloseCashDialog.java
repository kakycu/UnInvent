package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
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
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Modal nativo de «Cerrar caja» con el diseño oscuro de la referencia:
 * cabecera con icono morado y botón de cierre, resumen de efectivo, advertencia y pie con acciones.
 */
public class CloseCashDialog extends Dialog {

    public interface OnConfirmListener {
        void onConfirm();
    }

    private static final int MODAL_BG = 0xFF1F212B;
    private static final int BORDER = 0xFF2F3242;
    private static final int HEADER_BG = 0xFF252836;
    private static final int FOOTER_BG = 0xFF1B1D26;
    private static final int SUMMARY_BG = 0x06FFFFFF;
    private static final int SUMMARY_BORDER = 0x0DFFFFFF;
    private static final int TEXT_WHITE = 0xFFFFFFFF;
    private static final int TEXT_SOFT = 0xFFD1D5DB;
    private static final int TEXT_MUTED = 0xFF9CA3AF;
    private static final int SUMMARY_TITLE = 0xFFF3F4F6;
    private static final int SUMMARY_VALUE = 0xFFF9FAFB;
    private static final int DIFF_LABEL = 0xFFF87171;
    private static final int DIFF_VALUE = 0xFFEF4444;
    private static final int DIFF_LINE = 0x59EF4444;
    private static final int CLOSE_ICON = 0xFFB0B4C4;
    private static final int FAIL_RED = 0xFFDC2626;
    private static final int CANCEL_BG = 0xFF282B3A;
    private static final int CANCEL_BORDER = 0xFF3A3E52;
    private static final int CANCEL_BG_PRESSED = 0xFF33374A;
    private static final int CANCEL_BORDER_PRESSED = 0xFF4B5068;
    private static final int PURPLE_START = 0xFF7C3AED;
    private static final int PURPLE_END = 0xFF6D28D9;
    private static final int PURPLE_PRESSED_START = 0xFF8B5CF6;
    private static final int PURPLE_PRESSED_END = 0xFF7C3AED;

    private final Activity activity;
    private final Db db;
    private final double expected;
    private final double counted;
    private final double difference;
    private final OnConfirmListener confirmListener;

    public CloseCashDialog(Activity activity, Db db, double expected, double counted, double difference,
            OnConfirmListener confirmListener) {
        super(activity);
        this.activity = activity;
        this.db = db;
        this.expected = expected;
        this.counted = counted;
        this.difference = difference;
        this.confirmListener = confirmListener;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        build();
    }

    @Override
    protected void onStart() {
        super.onStart();
        Window window = getWindow();
        if (window != null) {
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.dimAmount = 0.0f;
            window.setAttributes(lp);
        }
    }

    private int dp(float value) {
        return Ui.dp(activity, value);
    }

    private void build() {
        boolean compact = activity.getResources().getConfiguration().screenHeightDp <= 420;

        FrameLayout root = new FrameLayout(activity);
        root.setBackgroundColor(0xB8000000);
        int rootPad = dp(14.0f);
        root.setPadding(rootPad, rootPad, rootPad, rootPad);
        root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        LinearLayout modal = new LinearLayout(activity);
        modal.setOrientation(LinearLayout.VERTICAL);
        modal.setClickable(true);
        modal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Consume clics dentro del modal para que no cierren el diálogo.
            }
        });
        GradientDrawable modalBg = new GradientDrawable();
        modalBg.setColor(MODAL_BG);
        modalBg.setCornerRadius(dp(16.0f));
        modalBg.setStroke(dp(1.0f), BORDER);
        modal.setBackground(modalBg);
        modal.setClipToOutline(true);
        modal.setElevation(dp(18.0f));

        int screenWidth = activity.getResources().getDisplayMetrics().widthPixels;
        int modalWidth = Math.min(screenWidth - rootPad * 2, dp(400.0f));

        // Cabecera.
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackgroundColor(HEADER_BG);
        header.setPadding(dp(16.0f), dp(12.0f), dp(16.0f), dp(12.0f));

        LinearLayout headerLeft = new LinearLayout(activity);
        headerLeft.setOrientation(LinearLayout.HORIZONTAL);
        headerLeft.setGravity(Gravity.CENTER_VERTICAL);

        TextView headerIcon = Ui.faIcon(activity, "\uf00d", TEXT_WHITE, 13.0f);
        GradientDrawable iconBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{PURPLE_START, PURPLE_END});
        iconBg.setCornerRadius(dp(8.0f));
        headerIcon.setBackground(iconBg);
        headerIcon.setElevation(dp(2.0f));
        headerLeft.addView(headerIcon, new LinearLayout.LayoutParams(dp(30.0f), dp(30.0f)));

        TextView title = new TextView(activity);
        title.setText("Cerrar caja");
        title.setTextColor(TEXT_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.0f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setLetterSpacing(0.013f);
        title.setSingleLine(true);
        title.setIncludeFontPadding(false);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        titleLp.leftMargin = dp(10.0f);
        header.addView(headerLeft, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        header.addView(title, titleLp);

        TextView close = Ui.faIcon(activity, "\uf00d", CLOSE_ICON, 15.0f);
        close.setBackground(pressedBackground(
                rounded(0x0FFFFFFF, 10.0f, 0.0f, 0),
                rounded(FAIL_RED, 10.0f, 0.0f, 0)));
        close.setTextColor(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_pressed}, new int[]{}},
                new int[]{TEXT_WHITE, CLOSE_ICON}));
        close.setClickable(true);
        close.setFocusable(true);
        close.setContentDescription("Cerrar");
        addPressScale(close, 0.94f);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(dp(36.0f), dp(36.0f));
        closeLp.leftMargin = dp(4.0f);
        header.addView(close, closeLp);

        modal.addView(header, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        modal.addView(divider(), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1.0f)));

        // Cuerpo desplazable si la pantalla es muy baja.
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(compact ? 14.0f : 18.0f), dp(compact ? 12.0f : 16.0f),
                dp(compact ? 14.0f : 18.0f), dp(compact ? 12.0f : 16.0f));

        LinearLayout summary = new LinearLayout(activity);
        summary.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable summaryBg = rounded(SUMMARY_BG, 10.0f, 1.0f, SUMMARY_BORDER);
        summary.setBackground(summaryBg);
        summary.setPadding(dp(12.0f), dp(10.0f), dp(12.0f), dp(10.0f));

        TextView summaryTitle = new TextView(activity);
        summaryTitle.setText("Cerrar caja.");
        summaryTitle.setTextColor(SUMMARY_TITLE);
        summaryTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        summaryTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams summaryTitleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        summaryTitleLp.bottomMargin = dp(2.0f);
        summary.addView(summaryTitle, summaryTitleLp);

        summary.addView(cashRow("Esperado:", ReportsCalc.money(db, expected), false), rowParams(4.0f));
        summary.addView(cashRow("Contado:", ReportsCalc.money(db, counted), false), rowParams(4.0f));

        View diffLine = new DashedLine(activity, DIFF_LINE, dp(4.0f), dp(4.0f));
        LinearLayout.LayoutParams diffLineLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1.0f));
        diffLineLp.topMargin = dp(8.0f);
        summary.addView(diffLine, diffLineLp);

        LinearLayout diffRow = cashRow("Diferencia:", ReportsCalc.money(db, difference), true);
        diffRow.setPadding(0, dp(6.0f), 0, 0);
        summary.addView(diffRow, rowParams(0.0f));

        body.addView(summary, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView warning = new TextView(activity);
        warning.setText("Al cerrar la caja no se podrán registrar más ventas hasta abrirla de nuevo.");
        warning.setTextColor(TEXT_SOFT);
        warning.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.0f);
        warning.setLineSpacing(dp(4.0f), 1.0f);
        LinearLayout.LayoutParams warningLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        warningLp.topMargin = dp(14.0f);
        body.addView(warning, warningLp);

        TextView question = new TextView(activity);
        question.setText("¿Confirmar?");
        question.setTextColor(TEXT_WHITE);
        question.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        question.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams questionLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        questionLp.topMargin = dp(16.0f);
        body.addView(question, questionLp);

        int screenHeight = activity.getResources().getDisplayMetrics().heightPixels;
        int maxModalHeight = Math.round(screenHeight * 0.94f);
        int bodyMaxHeight = Math.max(dp(100.0f), maxModalHeight - dp(61.0f) - dp(compact ? 63.0f : 67.0f));
        ScrollView bodyScroll = Ui.maxHeightScroll(activity, bodyMaxHeight);
        bodyScroll.setVerticalScrollBarEnabled(false);
        bodyScroll.setFillViewport(false);
        bodyScroll.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        modal.addView(bodyScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        // Pie.
        modal.addView(divider(), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1.0f)));
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        footer.setBackgroundColor(FOOTER_BG);
        footer.setPadding(dp(16.0f), dp(12.0f), dp(16.0f), dp(12.0f));

        int buttonHeight = dp(compact ? 38.0f : 42.0f);
        float buttonTextSize = compact ? 13.5f : 14.0f;

        TextView cancel = actionButton("Cancelar", "\uf00d", buttonHeight, buttonTextSize,
                pressedBackground(
                        rounded(CANCEL_BG, 10.0f, 1.0f, CANCEL_BORDER),
                        rounded(CANCEL_BG_PRESSED, 10.0f, 1.0f, CANCEL_BORDER_PRESSED)),
                new ColorStateList(new int[][]{new int[]{android.R.attr.state_pressed}, new int[]{}},
                        new int[]{TEXT_WHITE, TEXT_SOFT}),
                Typeface.create("sans-serif-medium", Typeface.NORMAL));
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        addPressScale(cancel, 0.97f);
        footer.addView(cancel, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, buttonHeight));

        TextView confirm = actionButton("Confirmar", "\uf00c", buttonHeight, buttonTextSize,
                pressedBackground(
                        purpleGradient(PURPLE_START, PURPLE_END),
                        purpleGradient(PURPLE_PRESSED_START, PURPLE_PRESSED_END)),
                ColorStateList.valueOf(TEXT_WHITE),
                Typeface.create("sans-serif", Typeface.BOLD));
        confirm.setElevation(dp(3.0f));
        confirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
                if (confirmListener != null) {
                    confirmListener.onConfirm();
                }
            }
        });
        addPressScale(confirm, 0.97f);
        LinearLayout.LayoutParams confirmLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, buttonHeight);
        confirmLp.leftMargin = dp(10.0f);
        footer.addView(confirm, confirmLp);

        modal.addView(footer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(modal, new FrameLayout.LayoutParams(modalWidth, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER));
        setContentView(root);
    }

    private View divider() {
        View view = new View(activity);
        view.setBackgroundColor(BORDER);
        return view;
    }

    private LinearLayout.LayoutParams rowParams(float topMargin) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(topMargin);
        return lp;
    }

    private LinearLayout cashRow(String labelText, String valueText, boolean difference) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView label = new TextView(activity);
        label.setText(labelText);
        label.setTextColor(difference ? DIFF_LABEL : TEXT_MUTED);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        label.setTypeface(difference
                ? Typeface.create("sans-serif", Typeface.BOLD)
                : Typeface.create("sans-serif", Typeface.NORMAL));
        row.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView value = new TextView(activity);
        value.setText(valueText);
        value.setTextColor(difference ? DIFF_VALUE : SUMMARY_VALUE);
        value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        value.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        value.setSingleLine(true);
        value.setEllipsize(TextUtils.TruncateAt.END);
        if (difference) {
            value.setShadowLayer(dp(5.0f), 0.0f, 0.0f, 0x40EF4444);
        }
        LinearLayout.LayoutParams valueLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        valueLp.leftMargin = dp(12.0f);
        row.addView(value, valueLp);
        return row;
    }

    private TextView actionButton(String text, String glyph, int height, float textSize,
            android.graphics.drawable.Drawable background, ColorStateList textColors, Typeface typeface) {
        TextView button = new TextView(activity);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSize);
        button.setTypeface(typeface);
        button.setGravity(Gravity.CENTER);
        button.setIncludeFontPadding(false);
        button.setSingleLine(true);
        button.setBackground(background);
        button.setTextColor(textColors);
        button.setClickable(true);
        button.setFocusable(true);
        button.setPadding(dp(16.0f), 0, dp(16.0f), 0);
        Ui.iconText(button, glyph, text);
        return button;
    }

    private GradientDrawable rounded(int color, float radiusDp, float strokeDp, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0.0f) {
            drawable.setStroke(dp(strokeDp), strokeColor);
        }
        return drawable;
    }

    private GradientDrawable purpleGradient(int start, int end) {
        GradientDrawable drawable = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{start, end});
        drawable.setCornerRadius(dp(10.0f));
        return drawable;
    }

    private StateListDrawable pressedBackground(GradientDrawable normal, GradientDrawable pressed) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, pressed);
        states.addState(new int[]{android.R.attr.state_focused}, pressed);
        states.addState(new int[]{}, normal);
        return states;
    }

    private void addPressScale(final View view, final float scale) {
        view.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    v.animate().scaleX(scale).scaleY(scale).setDuration(100L).start();
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100L).start();
                }
                return false;
            }
        });
    }

    /** Línea horizontal discontinua para separar la diferencia del resto del resumen. */
    private class DashedLine extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        DashedLine(Context context, int color, float dashPx, float gapPx) {
            super(context);
            this.paint.setColor(color);
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(Math.max(1.0f, dp(1.0f)));
            this.paint.setPathEffect(new DashPathEffect(new float[]{dashPx, gapPx}, 0.0f));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float y = getHeight() * 0.5f;
            canvas.drawLine(0.0f, y, getWidth(), y, paint);
        }
    }
}
