package com.unicorniosoftware.uniinvent;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Contador de Dinero nativo que replica la pantalla «Contar dinero» de la app
 * de referencia: denominaciones de CUP en una columna, denominaciones extra,
 * divisas con valor del dia editable por el administrador, totales fijos
 * (Total CUP, Total divisas y TOTAL GENERAL) y boton para limpiar el conteo.
 * Adapta sus colores a los temas oscuro y claro de UnInvent.
 */
public final class MoneyCounterModal extends Dialog {
    private Palette palette;
    private boolean admin;
    private boolean entranceAnimated = false;
    private View windowBox;

    private final Map<String, String> denomValues = new HashMap<>();
    private final Map<String, String> currencyValues = new HashMap<>();
    private final List<EditText> denomQtyInputs = new ArrayList<>();
    private final List<EditText> currencyQtyInputs = new ArrayList<>();

    private LinearLayout denomContainer;
    private LinearLayout currencyContainer;
    private TextView totalCupView;
    private TextView totalDivView;
    private TextView totalGenView;

    private static final class Palette {
        int bgStart;
        int bgMid;
        int bgEnd;
        int card;
        int card2;
        int border;
        int text;
        int muted;
        int place;
        int green;
        int greenDark;
        int gold;
        int secBg;
        int iconStart;
        int iconEnd;
        int totalStart;
        int totalEnd;
        int totalValue;
        int chipStart;
        int chipEnd;
        int closeBg;
        int closeText;
        int closePressedBg;
        int chipText;
    }

    private MoneyCounterModal(Activity activity) {
        super(activity);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(false);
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
        new MoneyCounterModal(activity).show();
    }

    private static Palette buildPalette(Context context) {
        Palette p = new Palette();
        if (Ui.isDark(context)) {
            // Paleta oscura de la app de referencia (CSS variables).
            p.bgStart = 0xFF0D2242;
            p.bgMid = 0xFF081226;
            p.bgEnd = 0xFF060D1D;
            p.card = 0xFF131F36;
            p.card2 = 0xFF0D1830;
            p.border = 0x248CAADC;
            p.text = 0xFFEDF2FA;
            p.muted = 0xFF8BA0C2;
            p.place = 0xFF5A6F93;
            p.green = 0xFF2FB96A;
            p.greenDark = 0xFF249A52;
            p.gold = 0xFFE8B33D;
            p.secBg = 0xFF1D2F52;
            p.closeBg = 0x14FFFFFF;
            p.closeText = 0xFFEDF2FA;
        } else {
            // Paleta clara de la app de referencia.
            p.bgStart = 0xFFFBFDFB;
            p.bgMid = 0xFFF1F6F1;
            p.bgEnd = 0xFFE8EFE8;
            p.card = 0xFFFFFFFF;
            p.card2 = 0xFFE9EEE9;
            p.border = 0x24193723;
            p.text = 0xFF17251A;
            p.muted = 0xFF687D6B;
            p.place = 0xFF9AA89C;
            p.green = 0xFF1E8E4D;
            p.greenDark = 0xFF146C39;
            p.gold = 0xFF9A7414;
            p.secBg = 0xFFE2E9E2;
            p.closeBg = 0x0D0F172A;
            p.closeText = 0xFF334155;
        }
        p.iconStart = 0xFF1D7A44;
        p.iconEnd = 0xFF0D3A20;
        p.totalStart = 0xFF1D7A44;
        p.totalEnd = 0xFF0D3A20;
        p.totalValue = 0xFFFFD76A;
        p.chipStart = 0xFFB8860B;
        p.chipEnd = 0xFFE8B33D;
        p.chipText = 0xFFFFFFFF;
        p.closePressedBg = 0xFFDC2626;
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
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        if (this.windowBox != null && !this.entranceAnimated) {
            this.entranceAnimated = true;
            this.windowBox.post(new Runnable() {
                @Override
                public void run() {
                    if (MoneyCounterModal.this.windowBox == null) {
                        return;
                    }
                    MoneyCounterModal.this.windowBox.animate()
                            .alpha(1.0f)
                            .translationY(0.0f)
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
        this.palette = buildPalette(context);
        this.admin = MoneyCounterData.isAdmin(context);

        FrameLayout root = new FrameLayout(context);
        GradientDrawable rootBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{this.palette.bgStart, this.palette.bgMid, this.palette.bgEnd});
        root.setBackground(rootBg);
        root.setClickable(true);

        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        int panelWidth = Math.min(Math.max(1, screenWidth), dp(484.0f));
        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setAlpha(0.0f);
        panel.setTranslationY(dp(14.0f));
        this.windowBox = panel;
        FrameLayout.LayoutParams panelLp = new FrameLayout.LayoutParams(
                panelWidth, ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.CENTER_HORIZONTAL | Gravity.TOP);
        root.addView(panel, panelLp);

        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(false);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setPadding(dp(12.0f), dp(12.0f), dp(12.0f), dp(4.0f));
        panel.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(this.palette.card);
        cardBg.setCornerRadius(dp(20.0f));
        cardBg.setStroke(dp(1.0f), this.palette.border);
        card.setBackground(cardBg);
        card.setClipToOutline(true);
        card.setElevation(dp(6.0f));
        scroll.addView(card, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Franja superior verde -> oro (.cnt-card:before).
        View stripe = new View(context);
        GradientDrawable stripeBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{this.palette.green, this.palette.gold});
        stripe.setBackground(stripeBg);
        card.addView(stripe, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(4.0f)));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(12.0f), dp(10.0f), dp(12.0f), dp(12.0f));
        card.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Cabecera .cnt-head
        LinearLayout head = new LinearLayout(context);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(dp(2.0f), 0, dp(2.0f), 0);

        TextView headIcon = new TextView(context);
        headIcon.setText("\uf1ec"); // fa-calculator (equivale al icono del contador)
        headIcon.setTypeface(Ui.fa(context));
        headIcon.setTextColor(0xFFFFFFFF);
        headIcon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19.0f);
        headIcon.setGravity(Gravity.CENTER);
        headIcon.setIncludeFontPadding(false);
        GradientDrawable headIconBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{this.palette.iconStart, this.palette.iconEnd});
        headIconBg.setCornerRadius(dp(13.0f));
        headIcon.setBackground(headIconBg);
        headIcon.setClipToOutline(true);
        headIcon.setElevation(dp(4.0f));
        head.addView(headIcon, new LinearLayout.LayoutParams(dp(40.0f), dp(40.0f)));

        LinearLayout titles = new LinearLayout(context);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(context);
        title.setText("Contar dinero");
        title.setTextColor(this.palette.text);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.0f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setIncludeFontPadding(false);
        titles.addView(title);
        TextView subtitle = new TextView(context);
        subtitle.setText("Escribe cuántos billetes hay de cada denominación y la app suma sola.");
        subtitle.setTextColor(this.palette.muted);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.0f);
        subtitle.setLineSpacing(0.0f, 1.1f);
        LinearLayout.LayoutParams subtitleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleLp.topMargin = dp(1.0f);
        titles.addView(subtitle, subtitleLp);
        LinearLayout.LayoutParams titlesLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        titlesLp.leftMargin = dp(10.0f);
        head.addView(titles, titlesLp);

        final TextView close = new TextView(context);
        close.setText("\uf00d");
        close.setTypeface(Ui.fa(context));
        close.setTextColor(this.palette.closeText);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.0f);
        close.setGravity(Gravity.CENTER);
        close.setIncludeFontPadding(false);
        close.setClickable(true);
        close.setFocusable(true);
        close.setContentDescription("cerrar_contador");
        GradientDrawable closeBg = new GradientDrawable();
        closeBg.setColor(this.palette.closeBg);
        closeBg.setCornerRadius(dp(10.0f));
        close.setBackground(closeBg);
        new SimplePress(close, closeBg, this.palette.closeBg, this.palette.closePressedBg,
                close, this.palette.closeText, 0xFFFFFFFF, 0.94f);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(dp(36.0f), dp(36.0f));
        closeLp.leftMargin = dp(8.0f);
        head.addView(close, closeLp);

        LinearLayout.LayoutParams headLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        headLp.bottomMargin = dp(4.0f);
        content.addView(head, headLp);

        addSection(content, "\uf0d6", "Pesos cubanos");
        this.denomContainer = new LinearLayout(context);
        this.denomContainer.setOrientation(LinearLayout.VERTICAL);
        content.addView(this.denomContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        content.addView(buildAddDenomRow(context), topMargin(context, 8.0f));

        addSection(content, "\uf362", "Divisas");

        TextView note = new TextView(context);
        SpannableStringBuilder noteText = new SpannableStringBuilder(
                "El administrador pone el valor del día (pesos cubanos por unidad) y puede variarlo durante el horario; ese valor se usa al cobrar en divisa.");
        int boldStart = noteText.toString().indexOf("administrador");
        if (boldStart >= 0) {
            noteText.setSpan(new StyleSpan(Typeface.BOLD), boldStart, boldStart + "administrador".length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        note.setText(noteText);
        note.setTextColor(this.palette.muted);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.0f);
        note.setLineSpacing(0.0f, 1.45f);
        LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        noteLp.leftMargin = dp(2.0f);
        noteLp.rightMargin = dp(2.0f);
        noteLp.bottomMargin = dp(8.0f);
        content.addView(note, noteLp);

        this.currencyContainer = new LinearLayout(context);
        this.currencyContainer.setOrientation(LinearLayout.VERTICAL);
        content.addView(this.currencyContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (this.admin) {
            content.addView(buildAddCurrencyRow(context), topMargin(context, 8.0f));
        }

        // Pie fijo con totales siempre visibles (.cnt-tots.cnt-sticky) y Limpiar conteo.
        LinearLayout footer = new LinearLayout(context);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setPadding(dp(12.0f), dp(4.0f), dp(12.0f), dp(12.0f));
        panel.addView(footer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout sticky = new LinearLayout(context);
        sticky.setOrientation(LinearLayout.VERTICAL);
        sticky.setPadding(dp(10.0f), dp(8.0f), dp(10.0f), dp(10.0f));
        GradientDrawable stickyBg = new GradientDrawable();
        stickyBg.setColor(this.palette.card);
        stickyBg.setCornerRadius(dp(16.0f));
        stickyBg.setStroke(dp(1.0f), this.palette.border);
        sticky.setBackground(stickyBg);
        sticky.setClipToOutline(true);
        sticky.setElevation(dp(6.0f));
        footer.addView(sticky, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView totalCupLabel = totalLabel(context, "Total CUP");
        this.totalCupView = totalValueView(context);
        sticky.addView(totalRow(context, totalCupLabel, this.totalCupView));

        TextView totalDivLabel = totalLabel(context, "Total divisas");
        this.totalDivView = totalValueView(context);
        sticky.addView(totalRow(context, totalDivLabel, this.totalDivView));

        LinearLayout gen = new LinearLayout(context);
        gen.setOrientation(LinearLayout.HORIZONTAL);
        gen.setGravity(Gravity.CENTER_VERTICAL);
        gen.setPadding(dp(14.0f), dp(11.0f), dp(14.0f), dp(11.0f));
        GradientDrawable genBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{this.palette.totalStart, this.palette.totalEnd});
        genBg.setCornerRadius(dp(14.0f));
        gen.setBackground(genBg);
        gen.setClipToOutline(true);
        gen.setElevation(dp(4.0f));
        TextView genLabel = new TextView(context);
        genLabel.setText("TOTAL GENERAL");
        genLabel.setTextColor(0xFFFFFFFF);
        genLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.0f);
        genLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        genLabel.setLetterSpacing(0.03f);
        genLabel.setIncludeFontPadding(false);
        gen.addView(genLabel, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        this.totalGenView = new TextView(context);
        this.totalGenView.setText("$0");
        this.totalGenView.setTextColor(this.palette.totalValue);
        this.totalGenView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24.0f);
        this.totalGenView.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        this.totalGenView.setSingleLine(true);
        this.totalGenView.setIncludeFontPadding(false);
        LinearLayout.LayoutParams genValueLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        genValueLp.leftMargin = dp(8.0f);
        gen.addView(this.totalGenView, genValueLp);
        LinearLayout.LayoutParams genLp = topMargin(context, 9.0f);
        sticky.addView(gen, genLp);

        final TextView clearBtn = new TextView(context);
        clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.0f);
        clearBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        clearBtn.setTextColor(this.palette.text);
        clearBtn.setGravity(Gravity.CENTER);
        clearBtn.setIncludeFontPadding(false);
        clearBtn.setMinHeight(dp(42.0f));
        clearBtn.setPadding(dp(10.0f), dp(10.0f), dp(10.0f), dp(10.0f));
        clearBtn.setClickable(true);
        clearBtn.setFocusable(true);
        clearBtn.setContentDescription("limpiar_conteo");
        Ui.iconText(clearBtn, "\uf51a", "Limpiar conteo");
        GradientDrawable clearBg = new GradientDrawable();
        clearBg.setColor(this.palette.secBg);
        clearBg.setCornerRadius(dp(10.0f));
        clearBg.setStroke(dp(1.0f), this.palette.border);
        clearBtn.setBackground(clearBg);
        new SimplePress(clearBtn, clearBg, this.palette.secBg, this.palette.greenDark,
                clearBtn, this.palette.text, 0xFFFFFFFF, 0.98f);
        clearBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                clearQtyInputs(MoneyCounterModal.this.denomQtyInputs);
                clearQtyInputs(MoneyCounterModal.this.currencyQtyInputs);
                updateTotals();
            }
        });
        LinearLayout.LayoutParams clearLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clearLp.topMargin = dp(10.0f);
        footer.addView(clearBtn, clearLp);

        setContentView(root);

        renderDenoms();
        renderCurrencies();
        updateTotals();
    }

    private LinearLayout.LayoutParams topMargin(Context context, float dpValue) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(context, dpValue);
        return lp;
    }

    private void addSection(LinearLayout parent, String glyph, String label) {
        Context context = getContext();
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(2.0f), 0, dp(2.0f), 0);

        TextView icon = new TextView(context);
        icon.setText(glyph);
        icon.setTypeface(Ui.fa(context));
        icon.setTextColor(this.palette.gold);
        icon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.0f);
        icon.setIncludeFontPadding(false);
        row.addView(icon, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(context);
        title.setText(label.toUpperCase(new Locale("es", "ES")));
        title.setTextColor(this.palette.gold);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.0f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setLetterSpacing(0.1f);
        title.setSingleLine(true);
        title.setIncludeFontPadding(false);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.leftMargin = dp(8.0f);
        row.addView(title, titleLp);

        View line = new View(context);
        line.setBackgroundColor(this.palette.border);
        LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(0, dp(1.0f), 1.0f);
        lineLp.leftMargin = dp(8.0f);
        row.addView(line, lineLp);

        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = dp(12.0f);
        rowLp.bottomMargin = dp(8.0f);
        parent.addView(row, rowLp);
    }

    private GradientDrawable roundBg(int color, float radiusDp, int borderColor, float borderDp) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(radiusDp));
        if (borderDp > 0) {
            bg.setStroke(dp(borderDp), borderColor);
        }
        return bg;
    }

    private EditText numericInput(Context context, String hint, int widthDp, int heightDp,
                                  float textSizeSp, int gravity, float radiusDp, float paddingH, float paddingV) {
        EditText input = new EditText(context);
        input.setHint(hint);
        input.setSingleLine(true);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setTextColor(this.palette.text);
        input.setHintTextColor(this.palette.place);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp);
        input.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        input.setGravity(gravity);
        input.setIncludeFontPadding(false);
        input.setPadding(dp(paddingH), dp(paddingV), dp(paddingH), dp(paddingV));
        input.setBackground(roundBg(this.palette.card2, radiusDp, this.palette.border, 1.0f));
        input.setSelectAllOnFocus(false);
        if (widthDp > 0) {
            input.setLayoutParams(new LinearLayout.LayoutParams(
                    dp(widthDp), heightDp > 0 ? dp(heightDp) : ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        return input;
    }

    private View buildAddDenomRow(final Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        final EditText input = numericInput(context, "Otra denominación (ej: 3000)",
                0, 36, 14.0f, Gravity.CENTER_VERTICAL, 10.0f, 10.0f, 8.0f);
        input.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        row.addView(input, new LinearLayout.LayoutParams(0, dp(36.0f), 1.0f));

        final TextView add = new TextView(context);
        add.setText("+ Añadir");
        add.setTextColor(this.palette.text);
        add.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.0f);
        add.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        add.setGravity(Gravity.CENTER);
        add.setIncludeFontPadding(false);
        add.setPadding(dp(10.0f), dp(8.0f), dp(10.0f), dp(8.0f));
        add.setClickable(true);
        add.setFocusable(true);
        add.setContentDescription("agregar_denominacion");
        GradientDrawable addBg = roundBg(this.palette.secBg, 8.0f, this.palette.border, 1.0f);
        add.setBackground(addBg);
        new SimplePress(add, addBg, this.palette.secBg, this.palette.greenDark,
                add, this.palette.text, 0xFFFFFFFF, 0.97f);
        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                double value = MoneyCounterData.parseQty(input.getText().toString());
                if (!(value > 0)) {
                    Ui.toast(context, "Escribe la denominación");
                    return;
                }
                for (double existing : MoneyCounterData.denominations(context)) {
                    if (Double.compare(existing, value) == 0) {
                        Ui.toast(context, "Esa denominación ya está");
                        return;
                    }
                }
                MoneyCounterData.addDenomination(context, value);
                input.setText("");
                renderDenoms();
                updateTotals();
            }
        });
        LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(36.0f));
        addLp.leftMargin = dp(7.0f);
        row.addView(add, addLp);
        return row;
    }

    private View buildAddCurrencyRow(final Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        final EditText codeInput = new EditText(context);
        codeInput.setHint("Otra divisa (ej: MLC)");
        codeInput.setSingleLine(true);
        codeInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        codeInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        codeInput.setTextColor(this.palette.text);
        codeInput.setHintTextColor(this.palette.place);
        codeInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.0f);
        codeInput.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        codeInput.setIncludeFontPadding(false);
        codeInput.setPadding(dp(10.0f), dp(8.0f), dp(10.0f), dp(8.0f));
        codeInput.setBackground(roundBg(this.palette.card2, 10.0f, this.palette.border, 1.0f));
        codeInput.setContentDescription("nueva_divisa_codigo");
        row.addView(codeInput, new LinearLayout.LayoutParams(0, dp(36.0f), 1.2f));

        final EditText valueInput = numericInput(context, "Valor CUP",
                0, 36, 14.0f, Gravity.CENTER_VERTICAL, 10.0f, 10.0f, 8.0f);
        valueInput.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        valueInput.setContentDescription("nueva_divisa_valor");
        LinearLayout.LayoutParams valueLp = new LinearLayout.LayoutParams(0, dp(36.0f), 1.0f);
        valueLp.leftMargin = dp(7.0f);
        row.addView(valueInput, valueLp);

        final TextView add = new TextView(context);
        add.setText("+ Añadir");
        add.setTextColor(this.palette.text);
        add.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.0f);
        add.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        add.setGravity(Gravity.CENTER);
        add.setIncludeFontPadding(false);
        add.setPadding(dp(10.0f), dp(8.0f), dp(10.0f), dp(8.0f));
        add.setClickable(true);
        add.setFocusable(true);
        add.setContentDescription("agregar_divisa");
        GradientDrawable addBg = roundBg(this.palette.secBg, 8.0f, this.palette.border, 1.0f);
        add.setBackground(addBg);
        new SimplePress(add, addBg, this.palette.secBg, this.palette.greenDark,
                add, this.palette.text, 0xFFFFFFFF, 0.97f);
        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!MoneyCounterModal.this.admin) {
                    Ui.toast(context, "Solo el administrador agrega divisas");
                    return;
                }
                String code = codeInput.getText().toString().trim().toUpperCase(Locale.US);
                if (code.isEmpty()) {
                    Ui.toast(context, "Escribe el código de la divisa");
                    return;
                }
                List<MoneyCounterData.Currency> list = MoneyCounterData.currencies(context);
                for (MoneyCounterData.Currency currency : list) {
                    if (code.equalsIgnoreCase(currency.code)) {
                        Ui.toast(context, "Esa divisa ya está");
                        return;
                    }
                }
                double value = MoneyCounterData.parseQty(valueInput.getText().toString());
                list.add(new MoneyCounterData.Currency(code, value));
                MoneyCounterData.saveCurrencies(context, list);
                codeInput.setText("");
                valueInput.setText("");
                renderCurrencies();
                updateTotals();
            }
        });
        LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(36.0f));
        addLp.leftMargin = dp(7.0f);
        row.addView(add, addLp);
        return row;
    }

    private void renderDenoms() {
        if (this.denomContainer == null) {
            return;
        }
        final Context context = getContext();
        this.denomContainer.removeAllViews();
        this.denomQtyInputs.clear();
        List<Double> denominations = MoneyCounterData.denominations(context);
        for (int i = 0; i < denominations.size(); i++) {
            final double value = denominations.get(i);
            LinearLayout tile = new LinearLayout(context);
            tile.setOrientation(LinearLayout.HORIZONTAL);
            tile.setGravity(Gravity.CENTER_VERTICAL);
            tile.setPadding(dp(9.0f), dp(6.0f), dp(9.0f), dp(6.0f));
            GradientDrawable tileBg = roundBg(this.palette.card2, 13.0f, this.palette.border, 1.0f);
            tile.setBackground(tileBg);

            final TextView label = new TextView(context);
            SpannableStringBuilder text = new SpannableStringBuilder();
            text.append(MoneyCounterData.fmt(value));
            int smallStart = text.length();
            text.append(" CUP");
            text.setSpan(new AbsoluteSizeSpan(11, true), smallStart, text.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            text.setSpan(new ForegroundColorSpan(this.palette.muted), smallStart, text.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            text.setSpan(new StyleSpan(Typeface.BOLD), 0, smallStart, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            label.setText(text);
            label.setTextColor(this.palette.text);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.0f);
            label.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            label.setSingleLine(true);
            label.setIncludeFontPadding(false);
            LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            labelLp.rightMargin = dp(10.0f);
            tile.addView(label, labelLp);

            LinearLayout right = new LinearLayout(context);
            right.setOrientation(LinearLayout.HORIZONTAL);
            right.setGravity(Gravity.CENTER_VERTICAL);

            final EditText qty = numericInput(context, "0", 70, 34, 16.0f, Gravity.CENTER,
                    9.0f, 8.0f, 6.0f);
            final String key = MoneyCounterData.plainNum(value);
            String saved = this.denomValues.get(key);
            if (saved != null) {
                qty.setText(saved);
            }
            right.addView(qty, new LinearLayout.LayoutParams(dp(70.0f), dp(34.0f)));
            this.denomQtyInputs.add(qty);

            final TextView subtotal = new TextView(context);
            subtotal.setText(MoneyCounterData.fmt(value * MoneyCounterData.parseQty(saved)));
            subtotal.setTextColor(this.palette.green);
            subtotal.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.0f);
            subtotal.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            subtotal.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            subtotal.setSingleLine(true);
            subtotal.setMinWidth(dp(88.0f));
            subtotal.setIncludeFontPadding(false);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            subLp.leftMargin = dp(8.0f);
            right.addView(subtotal, subLp);

            qty.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    String current = s == null ? "" : s.toString();
                    MoneyCounterModal.this.denomValues.put(key, current);
                    subtotal.setText(MoneyCounterData.fmt(value * MoneyCounterData.parseQty(current)));
                    MoneyCounterModal.this.updateTotals();
                }
            });

            tile.addView(right, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout.LayoutParams tileLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < denominations.size() - 1) {
                tileLp.bottomMargin = dp(6.0f);
            }
            this.denomContainer.addView(tile, tileLp);
        }
    }

    private void renderCurrencies() {
        if (this.currencyContainer == null) {
            return;
        }
        final Context context = getContext();
        this.currencyContainer.removeAllViews();
        this.currencyQtyInputs.clear();
        final List<MoneyCounterData.Currency> currencies = MoneyCounterData.currencies(context);
        for (int i = 0; i < currencies.size(); i++) {
            final MoneyCounterData.Currency currency = currencies.get(i);
            LinearLayout box = new LinearLayout(context);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(9.0f), dp(8.0f), dp(9.0f), dp(8.0f));
            GradientDrawable boxBg = roundBg(this.palette.card2, 13.0f, this.palette.border, 1.0f);
            box.setBackground(boxBg);

            LinearLayout r1 = new LinearLayout(context);
            r1.setOrientation(LinearLayout.HORIZONTAL);
            r1.setGravity(Gravity.CENTER_VERTICAL);

            TextView chip = new TextView(context);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.0f);
            chip.setTextColor(this.palette.chipText);
            chip.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            chip.setGravity(Gravity.CENTER);
            chip.setIncludeFontPadding(false);
            Ui.iconText(chip, "\uf362", currency.code);
            chip.setPadding(dp(9.0f), dp(5.0f), dp(9.0f), dp(5.0f));
            GradientDrawable chipBg = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{this.palette.chipStart, this.palette.chipEnd});
            chipBg.setCornerRadius(dp(9.0f));
            chip.setBackground(chipBg);
            r1.addView(chip, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            final EditText qty = numericInput(context, "0", 74, 34, 16.0f, Gravity.CENTER,
                    9.0f, 8.0f, 6.0f);
            String saved = this.currencyValues.get(currency.code);
            if (saved != null) {
                qty.setText(saved);
            }
            LinearLayout.LayoutParams qtyLp = new LinearLayout.LayoutParams(dp(74.0f), dp(34.0f));
            qtyLp.leftMargin = dp(7.0f);
            r1.addView(qty, qtyLp);
            this.currencyQtyInputs.add(qty);

            final TextView subtotal = new TextView(context);
            subtotal.setText(MoneyCounterData.fmt(
                    MoneyCounterData.convert(MoneyCounterData.parseQty(saved), currency.value)));
            subtotal.setTextColor(this.palette.green);
            subtotal.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.0f);
            subtotal.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            subtotal.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            subtotal.setSingleLine(true);
            subtotal.setIncludeFontPadding(false);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            subLp.leftMargin = dp(8.0f);
            r1.addView(subtotal, subLp);

            qty.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    String current = s == null ? "" : s.toString();
                    MoneyCounterModal.this.currencyValues.put(currency.code, current);
                    subtotal.setText(MoneyCounterData.fmt(
                            MoneyCounterData.convert(MoneyCounterData.parseQty(current), currency.value)));
                    MoneyCounterModal.this.updateTotals();
                }
            });

            box.addView(r1, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout r2 = new LinearLayout(context);
            r2.setOrientation(LinearLayout.HORIZONTAL);
            r2.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams r2Lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            r2Lp.topMargin = dp(6.0f);

            TextView valueLabel = new TextView(context);
            valueLabel.setText("Valor del día:");
            valueLabel.setTextColor(this.palette.muted);
            valueLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.0f);
            valueLabel.setIncludeFontPadding(false);
            r2.addView(valueLabel, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            if (this.admin) {
                final EditText rateInput = numericInput(context, "0", 92, 30, 14.0f,
                        Gravity.END | Gravity.CENTER_VERTICAL, 8.0f, 8.0f, 5.0f);
                rateInput.setText(MoneyCounterData.plainNum(currency.value));
                rateInput.setContentDescription("valor_divisa_" + currency.code);
                LinearLayout.LayoutParams rateLp = new LinearLayout.LayoutParams(dp(92.0f), dp(30.0f));
                rateLp.leftMargin = dp(7.0f);
                r2.addView(rateInput, rateLp);

                TextView cup = new TextView(context);
                cup.setText("CUP");
                cup.setTextColor(this.palette.muted);
                cup.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.0f);
                cup.setIncludeFontPadding(false);
                LinearLayout.LayoutParams cupLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cupLp.leftMargin = dp(7.0f);
                r2.addView(cup, cupLp);

                TextView save = new TextView(context);
                save.setText("Guardar");
                save.setTextColor(0xFFFFFFFF);
                save.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.0f);
                save.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                save.setGravity(Gravity.CENTER);
                save.setIncludeFontPadding(false);
                save.setPadding(dp(10.0f), dp(8.0f), dp(10.0f), dp(8.0f));
                save.setClickable(true);
                save.setFocusable(true);
                save.setContentDescription("guardar_valor_" + currency.code);
                GradientDrawable saveBg = new GradientDrawable();
                saveBg.setColor(this.palette.green);
                saveBg.setCornerRadius(dp(8.0f));
                save.setBackground(saveBg);
                new SimplePress(save, saveBg, this.palette.green, this.palette.greenDark,
                        save, 0xFFFFFFFF, 0xFFFFFFFF, 0.97f);
                save.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (!MoneyCounterModal.this.admin) {
                            Ui.toast(context, "Solo el administrador pone el valor de la divisa");
                            return;
                        }
                        double value = MoneyCounterData.parseQty(rateInput.getText().toString());
                        if (value < 0) {
                            Ui.toast(context, "Valor inválido");
                            return;
                        }
                        MoneyCounterData.setRate(context, currency.code, value);
                        renderCurrencies();
                        updateTotals();
                        Ui.toast(context, "Valor de " + currency.code + " actualizado: "
                                + MoneyCounterData.fmt(value) + " por unidad");
                    }
                });
                LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                saveLp.leftMargin = dp(7.0f);
                r2.addView(save, saveLp);
            } else {
                TextView rateText = new TextView(context);
                rateText.setText(MoneyCounterData.fmt(currency.value) + " CUP");
                rateText.setTextColor(this.palette.text);
                rateText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.0f);
                rateText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                rateText.setIncludeFontPadding(false);
                LinearLayout.LayoutParams rateLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rateLp.leftMargin = dp(7.0f);
                r2.addView(rateText, rateLp);
            }

            box.addView(r2, r2Lp);

            LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < currencies.size() - 1) {
                boxLp.bottomMargin = dp(7.0f);
            } else {
                boxLp.bottomMargin = dp(7.0f);
            }
            this.currencyContainer.addView(box, boxLp);
        }
    }

    private TextView totalLabel(Context context, String text) {
        TextView label = new TextView(context);
        label.setText(text);
        label.setTextColor(this.palette.muted);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.0f);
        label.setIncludeFontPadding(false);
        return label;
    }

    private TextView totalValueView(Context context) {
        TextView value = new TextView(context);
        value.setText("$0");
        value.setTextColor(this.palette.text);
        value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.0f);
        value.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        value.setIncludeFontPadding(false);
        return value;
    }

    private View totalRow(Context context, TextView label, TextView value) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(2.0f), dp(3.0f), dp(2.0f), dp(3.0f));
        row.addView(label, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        row.addView(value, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return row;
    }

    private void updateTotals() {
        if (this.totalCupView == null || this.totalDivView == null || this.totalGenView == null) {
            return;
        }
        Context context = getContext();
        double totalCup = 0;
        for (double value : MoneyCounterData.denominations(context)) {
            String raw = this.denomValues.get(MoneyCounterData.plainNum(value));
            totalCup += value * MoneyCounterData.parseQty(raw);
        }
        double totalDiv = 0;
        for (MoneyCounterData.Currency currency : MoneyCounterData.currencies(context)) {
            String raw = this.currencyValues.get(currency.code);
            totalDiv += MoneyCounterData.convert(MoneyCounterData.parseQty(raw), currency.value);
        }
        this.totalCupView.setText(MoneyCounterData.fmt(totalCup));
        this.totalDivView.setText(MoneyCounterData.fmt(totalDiv));
        this.totalGenView.setText(MoneyCounterData.fmt(totalCup + totalDiv));
    }

    private static void clearQtyInputs(List<EditText> inputs) {
        if (inputs == null) {
            return;
        }
        for (EditText input : inputs) {
            if (input != null) {
                input.setText("");
            }
        }
    }

    /** Cambio de color y escala al pulsar botones nativos del contador. */
    private static final class SimplePress implements View.OnTouchListener {
        private final View view;
        private final GradientDrawable background;
        private final int normalBg;
        private final int pressedBg;
        private final TextView tintView;
        private final int normalTint;
        private final int pressedTint;
        private final float pressedScale;
        private boolean pressed;
        private ValueAnimator animator;
        private final android.animation.ArgbEvaluator argb = new android.animation.ArgbEvaluator();

        SimplePress(View view, GradientDrawable background, int normalBg, int pressedBg,
                    TextView tintView, int normalTint, int pressedTint, float pressedScale) {
            this.view = view;
            this.background = background;
            this.normalBg = normalBg;
            this.pressedBg = pressedBg;
            this.tintView = tintView;
            this.normalTint = normalTint;
            this.pressedTint = pressedTint;
            this.pressedScale = pressedScale;
            view.setOnTouchListener(this);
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

        private void setPressed(boolean value) {
            if (this.pressed == value) {
                return;
            }
            this.pressed = value;
            if (this.animator != null) {
                this.animator.cancel();
            }
            final int targetBg = value ? this.pressedBg : this.normalBg;
            final int targetTint = value ? this.pressedTint : this.normalTint;
            this.animator = ValueAnimator.ofFloat(0.0f, 1.0f);
            this.animator.setDuration(130L);
            this.animator.setInterpolator(new DecelerateInterpolator());
            this.animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    float f = (Float) animation.getAnimatedValue();
                    int bg = (Integer) SimplePress.this.argb.evaluate(f, SimplePress.this.normalBg, targetBg);
                    SimplePress.this.background.setColor(bg);
                    if (SimplePress.this.tintView != null) {
                        int tint = (Integer) SimplePress.this.argb.evaluate(
                                f, SimplePress.this.normalTint, targetTint);
                        SimplePress.this.tintView.setTextColor(tint);
                    }
                }
            });
            this.animator.start();
            this.view.animate().cancel();
            float scale = value ? this.pressedScale : 1.0f;
            this.view.animate()
                    .scaleX(scale)
                    .scaleY(scale)
                    .setDuration(100L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }
}
