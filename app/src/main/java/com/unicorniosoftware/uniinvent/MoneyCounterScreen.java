package com.unicorniosoftware.uniinvent;



import android.animation.ValueAnimator;

import android.app.Activity;

import android.content.Context;

import android.graphics.Typeface;

import android.graphics.drawable.GradientDrawable;

import android.text.Editable;

import android.text.SpannableStringBuilder;

import android.text.Spanned;

import android.text.TextWatcher;

import android.text.style.AbsoluteSizeSpan;

import android.text.style.ForegroundColorSpan;

import android.text.style.StyleSpan;

import android.util.TypedValue;

import android.view.Gravity;

import android.view.MotionEvent;

import android.view.View;

import android.view.ViewGroup;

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

 * Pantalla nativa del Contador de Dinero que replica «Contar dinero» de la app

 * de referencia: denominaciones de CUP en una columna, denominaciones extra,

 * divisas con valor del dia editable por el administrador, totales fijos

 * (Total CUP, Total divisas y TOTAL GENERAL) y boton para limpiar el conteo.

 * Se muestra dentro de MainActivity como una pantalla mas: el header y el

 * footer de opciones de la app permanecen fijos. Adapta sus colores a los

 * temas oscuro y claro de UnInvent.

 */

public final class MoneyCounterScreen extends MainActivity.BaseScreen {

    private Palette palette;

    private boolean admin;



    private final Map<String, String> denomValues = new HashMap<>();

    private final Map<String, String> currencyValues = new HashMap<>();

    private final List<EditText> denomQtyInputs = new ArrayList<>();

    private final List<EditText> currencyQtyInputs = new ArrayList<>();



    private LinearLayout denomContainer;

    private LinearLayout currencyContainer;

        private TextView totalCupView;

    private TextView totalDivView;

    private TextView totalGenView;

    private TextView arqDetail;

    private TextView arqExpected;

    private TextView arqCounted;

    private TextView arqDiff;
    private TextView arqFormas;
    private TextView arqPagos;
    private double expectedTm;
    private double expectedCheque;
    private double expectedFiado;
    private double expectedEz;
    private double expectedPagoLinea;

    private EditText arqTm;

    private EditText arqEz;

    private EditText arqPagoLinea;

    private EditText arqResp;

    private EditText arqTurno;

    private double lastTotalCup;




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

        int button;

        int buttonPressed;

    }



    private MoneyCounterScreen(Activity activity) {

        super(activity);

        setPadding(0, 0, 0, 0);

        setBackgroundColor(Ui.BG);

    }



    public static MoneyCounterScreen create(Activity activity) {

        return new MoneyCounterScreen(activity);

    }



    @Override

    public void refresh() {

        build();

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

            p.button = 0xFF2FB96A;

            p.buttonPressed = 0xFF1E8E4D;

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

            p.button = 0xFF2563EB;

            p.buttonPressed = 0xFF1D4ED8;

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



    private int dp(float value) {

        return Ui.dp(getContext(), value);

    }



    /** Colores del chip de cada tipo de moneda, con variante para tema claro y oscuro. */

    private int[] chipColors(Context context, String code) {

        boolean dark = Ui.isDark(context);

        int[][] darkPalette = {

                {0xFF0284C7, 0xFF0369A1}, // azul

                {0xFF7C3AED, 0xFF5B21B6}, // violeta

                {0xFFD97706, 0xFF92400E}, // ambar

                {0xFFDB2777, 0xFF9D174D}, // rosa

                {0xFF0D9488, 0xFF115E59}, // verde azulado

                {0xFF4F46E5, 0xFF3730A3}  // indigo

        };

        int[][] lightPalette = {

                {0xFF0EA5E9, 0xFF0369A1},

                {0xFF8B5CF6, 0xFF6D28D9},

                {0xFFF59E0B, 0xFFB45309},

                {0xFFEC4899, 0xFFBE185D},

                {0xFF14B8A6, 0xFF0F766E},

                {0xFF6366F1, 0xFF4338CA}

        };

        int[][] palette = dark ? darkPalette : lightPalette;

        String normalized = code == null ? "" : code.trim().toUpperCase(Locale.US);

        if (MoneyCounterData.USD.equals(normalized)) {

            return palette[0];

        }

        if (MoneyCounterData.EUR.equals(normalized)) {

            return palette[1];

        }

        int index = 2 + (Math.abs(normalized.hashCode()) % (palette.length - 2));

        return palette[index];

    }



    private void build() {

        removeAllViews();

        final Context context = getContext();

        this.palette = buildPalette(context);

        this.admin = MoneyCounterData.isAdmin(context);

        if (Db.get(context).openSession() == null) {
            this.denomValues.clear();
            this.currencyValues.clear();
            this.lastTotalCup = 0.0d;
            this.expectedTm = 0.0d;
            this.expectedEz = 0.0d;
            this.expectedPagoLinea = 0.0d;
            this.expectedCheque = 0.0d;
            this.expectedFiado = 0.0d;
        }

        this.denomQtyInputs.clear();

        this.currencyQtyInputs.clear();

        setPadding(dp(12.0f), dp(10.0f), dp(12.0f), 0);

        setBackgroundColor(Ui.BG);



        LinearLayout panel = this;

        panel.setOrientation(LinearLayout.VERTICAL);



        ScrollView scroll = new ScrollView(context);

        scroll.setFillViewport(false);

        scroll.setClipToPadding(false);

        scroll.setVerticalScrollBarEnabled(false);

        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);

        scroll.setPadding(0, 0, 0, dp(200.0f));

        FrameLayout frame = new FrameLayout(context);

        frame.setLayoutParams(new LinearLayout.LayoutParams(

                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        scroll.setLayoutParams(new FrameLayout.LayoutParams(

                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        frame.addView(scroll);

        panel.addView(frame, new LinearLayout.LayoutParams(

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

        scroll.addView(card, new LinearLayout.LayoutParams(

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

                if (getContext() instanceof MainActivity) {

                    ((MainActivity) getContext()).closeMoneyCounter();

                }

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



        // Arqueo contra la caja (como en mercadito).

        addSection(content, "\u2696", "Arqueo contra la caja");

        LinearLayout arqueoCard = new LinearLayout(context);

        arqueoCard.setOrientation(LinearLayout.VERTICAL);

        arqueoCard.setPadding(dp(12.0f), dp(10.0f), dp(12.0f), dp(10.0f));

        GradientDrawable arqueoBg = new GradientDrawable();

        arqueoBg.setColor(this.palette.card2);

        arqueoBg.setCornerRadius(dp(14.0f));

        arqueoBg.setStroke(dp(1.0f), this.palette.border);

        arqueoCard.setBackground(arqueoBg);

        this.arqDetail = Ui.tv(context, "", 12.0f, this.palette.muted, false);

        this.arqDetail.setLineSpacing(0.0f, 1.3f);

        arqueoCard.addView(this.arqDetail);

        this.arqExpected = Ui.tv(context, "Esperado en caja: $0", 14.0f, this.palette.text, true);

        arqueoCard.addView(this.arqExpected, topMargin(context, 6.0f));

        this.arqCounted = Ui.tv(context, "Contado en CUP: $0", 14.0f, this.palette.text, true);

        arqueoCard.addView(this.arqCounted, topMargin(context, 2.0f));

                this.arqDiff = Ui.tv(context, "Diferencia: $0", 15.0f, this.palette.green, true);
        arqueoCard.addView(this.arqDiff, topMargin(context, 2.0f));
        this.arqFormas = Ui.tv(context, "Transfermóvil: —  ·  EnZona: —  ·  Pago en Línea: —", 12.0f, this.palette.muted, false);
        arqueoCard.addView(this.arqFormas, topMargin(context, 2.0f));
        this.arqPagos = Ui.tv(context, "", 11.0f, this.palette.muted, false);
        this.arqPagos.setLineSpacing(0.0f, 1.3f);
        arqueoCard.addView(this.arqPagos, topMargin(context, 2.0f));



        TextView tmLabel = Ui.tv(context, "Transfermóvil confirmado (banco)", 11.0f, this.palette.muted, false);

        arqueoCard.addView(tmLabel, topMargin(context, 8.0f));

        this.arqTm = numericInput(context, "0", 0, 34, 14.0f, Gravity.END | Gravity.CENTER_VERTICAL, 8.0f, 8.0f, 6.0f);

                this.arqTm.setContentDescription("arqueo_transfermovil");
        arqueoCard.addView(this.arqTm, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(34.0f)));
        this.arqTm.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override public void afterTextChanged(android.text.Editable s) { updateArqueoFormas(); }
        });



        TextView ezLabel = Ui.tv(context, "EnZona confirmado (banco)", 11.0f, this.palette.muted, false);

        arqueoCard.addView(ezLabel, topMargin(context, 6.0f));

        this.arqEz = numericInput(context, "0", 0, 34, 14.0f, Gravity.END | Gravity.CENTER_VERTICAL, 8.0f, 8.0f, 6.0f);

                this.arqEz.setContentDescription("arqueo_enzona");
        arqueoCard.addView(this.arqEz, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(34.0f)));
        this.arqEz.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override public void afterTextChanged(android.text.Editable s) { updateArqueoFormas(); }
        });



        TextView plLabel = Ui.tv(context, "Pago en Línea confirmado (banco)", 11.0f, this.palette.muted, false);

        arqueoCard.addView(plLabel, topMargin(context, 6.0f));

        this.arqPagoLinea = numericInput(context, "0", 0, 34, 14.0f, Gravity.END | Gravity.CENTER_VERTICAL, 8.0f, 8.0f, 6.0f);

                this.arqPagoLinea.setContentDescription("arqueo_pago_linea");
        arqueoCard.addView(this.arqPagoLinea, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(34.0f)));
        this.arqPagoLinea.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override public void afterTextChanged(android.text.Editable s) { updateArqueoFormas(); }
        });



        TextView respLabel = Ui.tv(context, "Responsable", 11.0f, this.palette.muted, false);

        arqueoCard.addView(respLabel, topMargin(context, 6.0f));

        this.arqResp = numericInput(context, "", 0, 34, 14.0f, Gravity.START | Gravity.CENTER_VERTICAL, 8.0f, 8.0f, 6.0f);

        this.arqResp.setInputType(android.text.InputType.TYPE_CLASS_TEXT);

        UserStore.User user = UserStore.currentUser(context);

        this.arqResp.setText(user != null && user.name != null ? user.name : "");

        this.arqResp.setContentDescription("arqueo_responsable");

        arqueoCard.addView(this.arqResp, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(34.0f)));



        TextView turnoLabel = Ui.tv(context, "Turno", 11.0f, this.palette.muted, false);

        arqueoCard.addView(turnoLabel, topMargin(context, 6.0f));

        this.arqTurno = numericInput(context, "Ej: mañana, tarde, noche", 0, 34, 14.0f, Gravity.START | Gravity.CENTER_VERTICAL, 8.0f, 8.0f, 6.0f);

        this.arqTurno.setInputType(android.text.InputType.TYPE_CLASS_TEXT);

        this.arqTurno.setContentDescription("arqueo_turno");

        arqueoCard.addView(this.arqTurno, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(34.0f)));



        LinearLayout btnRow = new LinearLayout(context);

        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        btnRow.setGravity(Gravity.CENTER);

        TextView saveArq = Ui.button(context, "Guardar arqueo", false, 40.0f);

        Ui.iconText(saveArq, "\uf0c7", "Guardar arqueo");

                saveArq.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveArqueo(false);
            }
        });

        btnRow.addView(saveArq, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView actaBtn = Ui.button(context, "Acta PDF", false, 40.0f);

        Ui.iconText(actaBtn, "\uf1c1", "Acta PDF");

        actaBtn.setOnClickListener(new View.OnClickListener() {

            @Override

            public void onClick(View v) {

                if (getContext() instanceof MainActivity) {

                    ((MainActivity) getContext()).show(1);

                }

            }

        });

        LinearLayout.LayoutParams actaLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);

        actaLp.leftMargin = dp(6.0f);

        btnRow.addView(actaBtn, actaLp);

        arqueoCard.addView(btnRow, topMargin(context, 8.0f));



        Db.CashSession openSession = Db.get(context).openSession();

        if (openSession != null) {

            TextView closeCajaBtn = Ui.button(context, "Cerrar caja con este conteo", true, 44.0f);

            Ui.iconText(closeCajaBtn, "\uf023", "Cerrar caja con este conteo");

            final Db.CashSession sessionRef = openSession;

                        closeCajaBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    closeCajaWithArqueo(sessionRef);
                }
            });

            arqueoCard.addView(closeCajaBtn, topMargin(context, 8.0f));

        }



        LinearLayout.LayoutParams arqueoLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        arqueoLp.topMargin = dp(8.0f);

        arqueoLp.bottomMargin = dp(8.0f);

        content.addView(arqueoCard, arqueoLp);



        // Pie fijo con totales siempre visibles (.cnt-tots.cnt-sticky) y Limpiar conteo.

        LinearLayout footer = new LinearLayout(context);

        footer.setOrientation(LinearLayout.VERTICAL);

        footer.setPadding(dp(12.0f), dp(4.0f), dp(12.0f), dp(12.0f));

        FrameLayout.LayoutParams footerLp = new FrameLayout.LayoutParams(

                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);

        footerLp.setMargins(dp(12.0f), 0, dp(12.0f), dp(12.0f));

        frame.addView(footer, footerLp);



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

        clearBtn.setTextColor(0xFFFFFFFF);

        clearBtn.setGravity(Gravity.CENTER);

        clearBtn.setIncludeFontPadding(false);

        clearBtn.setMinHeight(dp(42.0f));

        clearBtn.setPadding(dp(10.0f), dp(10.0f), dp(10.0f), dp(10.0f));

        clearBtn.setClickable(true);

        clearBtn.setFocusable(true);

        clearBtn.setContentDescription("limpiar_conteo");

        Ui.iconText(clearBtn, "\uf51a", "Limpiar conteo");

        GradientDrawable clearBg = new GradientDrawable();

        clearBg.setColor(this.palette.button);

        clearBg.setCornerRadius(dp(10.0f));

        clearBtn.setBackground(clearBg);

        new SimplePress(clearBtn, clearBg, this.palette.button, this.palette.buttonPressed,

                clearBtn, 0xFFFFFFFF, 0xFFFFFFFF, 0.98f);

        clearBtn.setOnClickListener(new View.OnClickListener() {

            @Override

            public void onClick(View view) {

                clearQtyInputs(MoneyCounterScreen.this.denomQtyInputs);

                clearQtyInputs(MoneyCounterScreen.this.currencyQtyInputs);

                if (MoneyCounterScreen.this.arqTm != null) MoneyCounterScreen.this.arqTm.setText("");

                if (MoneyCounterScreen.this.arqEz != null) MoneyCounterScreen.this.arqEz.setText("");

                if (MoneyCounterScreen.this.arqPagoLinea != null) MoneyCounterScreen.this.arqPagoLinea.setText("");

                updateTotals();

                updateArqueoFormas();

            }

        });

        LinearLayout.LayoutParams clearLp = new LinearLayout.LayoutParams(

                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        clearLp.topMargin = dp(10.0f);

        arqueoCard.addView(clearBtn, clearLp);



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

        Ui.iconText(add, "\uf067", "Añadir");

        add.setTextColor(0xFFFFFFFF);

        add.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.0f);

        add.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));

        add.setGravity(Gravity.CENTER);

        add.setIncludeFontPadding(false);

        add.setPadding(dp(10.0f), dp(8.0f), dp(10.0f), dp(8.0f));

        add.setClickable(true);

        add.setFocusable(true);

        add.setContentDescription("agregar_denominacion");

        GradientDrawable addBg = roundBg(this.palette.button, 8.0f, this.palette.button, 0);

        add.setBackground(addBg);

        new SimplePress(add, addBg, this.palette.button, this.palette.buttonPressed,

                add, 0xFFFFFFFF, 0xFFFFFFFF, 0.97f);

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

        Ui.iconText(add, "\uf067", "Añadir");

        add.setTextColor(0xFFFFFFFF);

        add.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.0f);

        add.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));

        add.setGravity(Gravity.CENTER);

        add.setIncludeFontPadding(false);

        add.setPadding(dp(10.0f), dp(8.0f), dp(10.0f), dp(8.0f));

        add.setClickable(true);

        add.setFocusable(true);

        add.setContentDescription("agregar_divisa");

        GradientDrawable addBg = roundBg(this.palette.button, 8.0f, this.palette.button, 0);

        add.setBackground(addBg);

        new SimplePress(add, addBg, this.palette.button, this.palette.buttonPressed,

                add, 0xFFFFFFFF, 0xFFFFFFFF, 0.97f);

        add.setOnClickListener(new View.OnClickListener() {

            @Override

            public void onClick(View view) {

                if (!MoneyCounterScreen.this.admin) {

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

                    MoneyCounterScreen.this.denomValues.put(key, current);

                    subtotal.setText(MoneyCounterData.fmt(value * MoneyCounterData.parseQty(current)));

                    MoneyCounterScreen.this.updateTotals();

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

            chip.setTextColor(0xFFFFFFFF);

            chip.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));

            chip.setGravity(Gravity.CENTER);

            chip.setIncludeFontPadding(false);

            Ui.iconText(chip, "\uf362", currency.code);

            chip.setPadding(dp(9.0f), dp(5.0f), dp(9.0f), dp(5.0f));

            int[] chipPalette = chipColors(context, currency.code);

            GradientDrawable chipBg = new GradientDrawable(

                    GradientDrawable.Orientation.TL_BR,

                    new int[]{chipPalette[0], chipPalette[1]});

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



            if (this.admin && !MoneyCounterData.isBaseCurrency(currency.code)) {

                final TextView remove = new TextView(context);

                remove.setText("\uf2ed");

                remove.setTypeface(Ui.fa(context));

                remove.setTextColor(0xFFDC2626);

                remove.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.0f);

                remove.setGravity(Gravity.CENTER);

                remove.setIncludeFontPadding(false);

                remove.setClickable(true);

                remove.setFocusable(true);

                remove.setContentDescription("eliminar_divisa_" + currency.code);

                GradientDrawable removeBg = new GradientDrawable();

                removeBg.setColor(0x22DC2626);

                removeBg.setCornerRadius(dp(8.0f));

                remove.setBackground(removeBg);

                new SimplePress(remove, removeBg, 0x22DC2626, 0xFFDC2626,

                        remove, 0xFFDC2626, 0xFFFFFFFF, 0.92f);

                remove.setOnClickListener(new View.OnClickListener() {

                    @Override

                    public void onClick(View view) {

                        MoneyCounterData.removeCurrency(context, currency.code);

                        MoneyCounterScreen.this.currencyValues.remove(currency.code);

                        MoneyCounterScreen.this.renderCurrencies();

                        MoneyCounterScreen.this.updateTotals();

                        Ui.toast(context, "Divisa " + currency.code + " eliminada");

                    }

                });

                LinearLayout.LayoutParams removeLp = new LinearLayout.LayoutParams(dp(30.0f), dp(30.0f));

                removeLp.leftMargin = dp(6.0f);

                r1.addView(remove, removeLp);

            }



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

                    MoneyCounterScreen.this.currencyValues.put(currency.code, current);

                    subtotal.setText(MoneyCounterData.fmt(

                            MoneyCounterData.convert(MoneyCounterData.parseQty(current), currency.value)));

                    MoneyCounterScreen.this.updateTotals();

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

                Ui.iconText(save, "\uf0c7", "Guardar");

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

                saveBg.setColor(this.palette.button);

                saveBg.setCornerRadius(dp(8.0f));

                save.setBackground(saveBg);

                new SimplePress(save, saveBg, this.palette.button, this.palette.buttonPressed,

                        save, 0xFFFFFFFF, 0xFFFFFFFF, 0.97f);

                save.setOnClickListener(new View.OnClickListener() {

                    @Override

                    public void onClick(View view) {

                        if (!MoneyCounterScreen.this.admin) {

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

        this.lastTotalCup = totalCup;

        updateArqueo();

    }



    private void updateArqueo() {

        if (this.arqCounted == null) {

            return;

        }

        Context context = getContext();

        Db db = Db.get(context);

        Db.CashSession open = db.openSession();

        Db.CashSession s = open;

        double fondo = 0, ventas = 0, entradas = 0, salidas = 0, gastos = 0, expected = 0;

        boolean abierta = open != null;

        MoneyCounterScreen.this.expectedTm = 0.0d;
        MoneyCounterScreen.this.expectedEz = 0.0d;
        MoneyCounterScreen.this.expectedPagoLinea = 0.0d;
        MoneyCounterScreen.this.expectedCheque = 0.0d;
        MoneyCounterScreen.this.expectedFiado = 0.0d;
        if (abierta) {

            fondo = s.openingAmount;

            ventas = db.sessionCashSales(s.id);

            entradas = db.sessionMoves(s.id, "in");

            salidas = db.sessionMoves(s.id, "out");

            gastos = db.sessionCashExpenses(s.id, s.date);
            expected = db.sessionExpected(s.id);
            MoneyCounterScreen.this.expectedTm = db.sessionTransfermovilSales(s.id);
            MoneyCounterScreen.this.expectedEz = db.sessionEnzonaSales(s.id);
            MoneyCounterScreen.this.expectedPagoLinea = db.sessionPagoLineaSales(s.id);
            MoneyCounterScreen.this.expectedCheque = db.sessionChequeSales(s.id);
            MoneyCounterScreen.this.expectedFiado = db.sessionFiadoSales(s.id);

        }

        if (this.arqDetail != null) {

            this.arqDetail.setText("Fondo " + MoneyCounterData.fmt(fondo) + " + ventas efectivo "

                    + MoneyCounterData.fmt(ventas) + " + entradas " + MoneyCounterData.fmt(entradas)

                    + " − salidas " + MoneyCounterData.fmt(salidas) + " − gastos " + MoneyCounterData.fmt(gastos)

                    + (abierta ? "" : " (caja cerrada)"));

        }

        if (this.arqExpected != null) {

            this.arqExpected.setText("Esperado en caja: " + MoneyCounterData.fmt(expected));

        }

        if (this.arqCounted != null) {

            this.arqCounted.setText("Contado en CUP: " + MoneyCounterData.fmt(this.lastTotalCup));

        }

                if (this.arqDiff != null) {
            double diff = Db.round2(this.lastTotalCup - expected);
            this.arqDiff.setText("Diferencia: " + MoneyCounterData.fmt(diff));
            this.arqDiff.setTextColor(Math.abs(diff) < 0.005d ? this.palette.green : Ui.RED);
        }
        if (this.arqPagos != null) {
            this.arqPagos.setText("Efectivo esperado: " + MoneyCounterData.fmt(expected)
                    + "  ·  Cheque: " + MoneyCounterData.fmt(this.expectedCheque)
                    + "  ·  Fiado: " + MoneyCounterData.fmt(this.expectedFiado)
                    + "  ·  Pago en Línea: " + MoneyCounterData.fmt(this.expectedPagoLinea));
        }
        updateArqueoFormas();
    }



    private double parseArqueoInput(EditText input) {
        if (input == null || input.getText() == null) return 0.0d;
        String raw = input.getText().toString().trim();
        if (raw.isEmpty()) return 0.0d;
        try { return Ui.parse(raw); } catch (Exception e) { return 0.0d; }
    }

    private void updateArqueoFormas() {
        if (this.arqFormas == null) return;
        double tmConfirmed = parseArqueoInput(this.arqTm);
        double ezConfirmed = parseArqueoInput(this.arqEz);
        double plConfirmed = parseArqueoInput(this.arqPagoLinea);
        double tmDiff = Db.round2(tmConfirmed - this.expectedTm);
        double ezDiff = Db.round2(ezConfirmed - this.expectedEz);
        double plDiff = Db.round2(plConfirmed - this.expectedPagoLinea);
        boolean tmOk = Math.abs(tmDiff) < 0.005d;
        boolean ezOk = Math.abs(ezDiff) < 0.005d;
        boolean plOk = Math.abs(plDiff) < 0.005d;
        android.text.SpannableStringBuilder sb = new android.text.SpannableStringBuilder();
        sb.append("Transfermóvil: ");
        Ui.appendFaIcon(sb, getContext(), tmOk ? "\uf058" : "\uf057", tmOk ? Ui.GREEN : Ui.RED);
        sb.append(" ");
        int t0 = sb.length();
        sb.append(tmOk ? "cuadra" : "diferencia " + MoneyCounterData.fmt(tmDiff));
        sb.setSpan(new android.text.style.ForegroundColorSpan(tmOk ? Ui.GREEN : Ui.RED), t0, sb.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.append("  ·  EnZona: ");
        Ui.appendFaIcon(sb, getContext(), ezOk ? "\uf058" : "\uf057", ezOk ? Ui.GREEN : Ui.RED);
        sb.append(" ");
        int e0 = sb.length();
        sb.append(ezOk ? "cuadra" : "diferencia " + MoneyCounterData.fmt(ezDiff));
        sb.setSpan(new android.text.style.ForegroundColorSpan(ezOk ? Ui.GREEN : Ui.RED), e0, sb.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.append("  ·  Pago en Línea: ");
        Ui.appendFaIcon(sb, getContext(), plOk ? "\uf058" : "\uf057", plOk ? Ui.GREEN : Ui.RED);
        sb.append(" ");
        int p0 = sb.length();
        sb.append(plOk ? "cuadra" : "diferencia " + MoneyCounterData.fmt(plDiff));
        sb.setSpan(new android.text.style.ForegroundColorSpan(plOk ? Ui.GREEN : Ui.RED), p0, sb.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        this.arqFormas.setText(sb);
    }

    private String arqueoFormasMismatch(double tmConfirmed, double ezConfirmed, double plConfirmed) {
        StringBuilder b = new StringBuilder();
        double tmDiff = Db.round2(tmConfirmed - this.expectedTm);
        if (Math.abs(tmDiff) >= 0.005d) {
            b.append("\nTransfermóvil: confirmado ").append(MoneyCounterData.fmt(tmConfirmed))
             .append(" / esperado ").append(MoneyCounterData.fmt(this.expectedTm))
             .append(" (dif. ").append(MoneyCounterData.fmt(tmDiff)).append(")");
        }
        double ezDiff = Db.round2(ezConfirmed - this.expectedEz);
        if (Math.abs(ezDiff) >= 0.005d) {
            b.append("\nEnZona: confirmado ").append(MoneyCounterData.fmt(ezConfirmed))
             .append(" / esperado ").append(MoneyCounterData.fmt(this.expectedEz))
             .append(" (dif. ").append(MoneyCounterData.fmt(ezDiff)).append(")");
        }
        double plDiff = Db.round2(plConfirmed - this.expectedPagoLinea);
        if (Math.abs(plDiff) >= 0.005d) {
            b.append("\nPago en Línea: confirmado ").append(MoneyCounterData.fmt(plConfirmed))
             .append(" / esperado ").append(MoneyCounterData.fmt(this.expectedPagoLinea))
             .append(" (dif. ").append(MoneyCounterData.fmt(plDiff)).append(")");
        }
        return b.toString();
    }

    private void saveArqueo(final boolean closeCaja) {
        final Context context = getContext();
        Db db = Db.get(context);
        Db.CashSession open = db.openSession();
        double expected = open != null ? db.sessionExpected(open.id) : 0.0d;
        double counted = this.lastTotalCup;
        double diff = Db.round2(counted - expected);
        double tmConfirmed = parseArqueoInput(this.arqTm);
        double ezConfirmed = parseArqueoInput(this.arqEz);
        double plConfirmed = parseArqueoInput(this.arqPagoLinea);
        double tmDiff = Db.round2(tmConfirmed - this.expectedTm);
        double ezDiff = Db.round2(ezConfirmed - this.expectedEz);
        double plDiff = Db.round2(plConfirmed - this.expectedPagoLinea);
        boolean cuadra = Math.abs(diff) < 0.005d && Math.abs(tmDiff) < 0.005d && Math.abs(ezDiff) < 0.005d && Math.abs(plDiff) < 0.005d;
        if (!cuadra) {
            String msg = "⚠️ El arqueo NO cuadra.\nEsperado: " + MoneyCounterData.fmt(expected)
                    + "\nContado: " + MoneyCounterData.fmt(counted)
                    + "\nDiferencia: " + MoneyCounterData.fmt(diff)
                    + arqueoFormasMismatch(tmConfirmed, ezConfirmed, plConfirmed)
                    + "\n¿Guardarlo así, con la diferencia registrada?";
            Ui.builder(context).setTitle("Arqueo").setMessage(msg)
                    .setPositiveButton("Guardar", new android.content.DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(android.content.DialogInterface dialog, int which) {
                            doSaveArqueo(closeCaja);
                        }
                    })
                    .setNegativeButton("Cancelar", (android.content.DialogInterface.OnClickListener) null)
                    .show();
        } else {
            doSaveArqueo(closeCaja);
        }
    }

    private void doSaveArqueo(boolean closeCaja) {
        final Context context = getContext();
        if (closeCaja) {
            Db db = Db.get(context);
            Db.CashSession open = db.openSession();
            if (open != null) {
                UserStore.User u = UserStore.currentUser(context);
                String userName = u != null && u.name != null ? u.name : "";
                boolean ok = db.closeCashSession(open.id, this.lastTotalCup, userName, "Arqueo en contar");
                if (!ok) { Ui.toast(context, "No se pudo cerrar la caja"); return; }
                Ui.toast(context, "Caja cerrada");
                this.refresh();
                return;
            }
        }
        Ui.toast(context, "Arqueo guardado" + (Math.abs(Db.round2(this.lastTotalCup - (Db.get(context).openSession() != null ? Db.get(context).sessionExpected(Db.get(context).openSession().id) : 0))) < 0.005d ? " · 🟢 Cuadra." : ""));
    }

    private void closeCajaWithArqueo(final Db.CashSession session) {
        final Context context = getContext();
        Db db = Db.get(context);
        double expected = db.sessionExpected(session.id);
        double diff = Db.round2(this.lastTotalCup - expected);
        double tmConfirmed = parseArqueoInput(this.arqTm);
        double ezConfirmed = parseArqueoInput(this.arqEz);
        double plConfirmed = parseArqueoInput(this.arqPagoLinea);
        double tmDiff = Db.round2(tmConfirmed - this.expectedTm);
        double ezDiff = Db.round2(ezConfirmed - this.expectedEz);
        double plDiff = Db.round2(plConfirmed - this.expectedPagoLinea);
        boolean cuadra = Math.abs(diff) < 0.005d && Math.abs(tmDiff) < 0.005d && Math.abs(ezDiff) < 0.005d && Math.abs(plDiff) < 0.005d;
        if (!cuadra) {
            String msg = "⚠️ El arqueo NO cuadra.\nEsperado: " + MoneyCounterData.fmt(expected)
                    + "\nContado: " + MoneyCounterData.fmt(this.lastTotalCup)
                    + "\nDiferencia: " + MoneyCounterData.fmt(diff)
                    + arqueoFormasMismatch(tmConfirmed, ezConfirmed, plConfirmed)
                    + "\n¿Guardarlo así, con la diferencia registrada?";
            Ui.builder(context).setTitle("Cerrar caja").setMessage(msg)
                    .setPositiveButton("Confirmar", new android.content.DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(android.content.DialogInterface dialog, int which) {
                            doCloseCaja(session);
                        }
                    })
                    .setNegativeButton("Cancelar", (android.content.DialogInterface.OnClickListener) null)
                    .show();
        } else {
            doCloseCaja(session);
        }
    }

    private void doCloseCaja(Db.CashSession session) {
        final Context context = getContext();
        UserStore.User u = UserStore.currentUser(context);
        String userName = u != null && u.name != null ? u.name : "";
        boolean ok = Db.get(context).closeCashSession(session.id, MoneyCounterScreen.this.lastTotalCup, userName, "Arqueo en contar");
        if (!ok) { Ui.toast(context, "No se pudo cerrar la caja"); return; }
        Ui.toast(context, "Caja cerrada");
        MoneyCounterScreen.this.refresh();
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

