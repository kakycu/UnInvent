package com.unicorniosoftware.uniinvent;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.InputType;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Generador de códigos de barras para productos nuevos. Modal nativo que replica
 * el diseño y la lógica del HTML/CSS/JS entregado (sin WebView ni dependencias
 * externas): nombre del producto, precio de venta, vista previa CODE128,
 * botones Limpiar / Generar / PNG y modal de validación con su mismo estilo.
 */
public final class BarcodeGeneratorModal extends Dialog {
    // Colores exactos del HTML/CSS entregado.
    private static final int SCRIM = 0xB3000000;             // rgba(5,5,10,0.65)
    private static final int PANEL_START = 0xF5262634;       // rgba(38,38,52,0.96)
    private static final int PANEL_END = 0xF5161620;         // rgba(22,22,32,0.96)
    private static final int PANEL_BORDER = 0x14FFFFFF;      // rgba(255,255,255,0.08)
    private static final int TITLE_START = 0xFF198754;
    private static final int TITLE_END = 0xFF146C43;
    private static final int TITLE_LINE = 0x0FFFFFFF;
    private static final int TITLE_ICON = 0xFFD1E7DD;
    private static final int CLOSE_BG = 0x1FFFFFFF;
    private static final int CLOSE_TEXT = 0xFFE5E5E5;
    private static final int CLOSE_PRESSED = 0xFFDC3545;
    private static final int AMBER = 0xFFFBBF24;
    private static final int INPUT_TEXT = 0xFFFFFFFF;
    private static final int INPUT_HINT = 0xFF6B6B7A;
    private static final int INPUT_BG = 0x0AFFFFFF;          // rgba(255,255,255,0.04)
    private static final int INPUT_BORDER = 0x1AFFFFFF;      // rgba(255,255,255,0.10)
    private static final int INPUT_FOCUS_BG = 0x14198754;    // rgba(25,135,84,0.08)
    private static final int INPUT_ERROR_BORDER = 0xFFDC3545;
    private static final int FOOTER_TEXT = 0xFF111827;
    private static final int FOOTER_NAME = 0xFF111827;
    private static final int FOOTER_PLACEHOLDER = 0xFF9CA3AF;
    private static final int FOOTER_SEP = 0xFF9CA3AF;
    private static final int BTN_CLEAR_START = 0xFFFD7E14;
    private static final int BTN_CLEAR_END = 0xFFD95B00;
    private static final int BTN_GENERATE_START = 0xFF198754;
    private static final int BTN_GENERATE_END = 0xFF146C43;
    private static final int BTN_PNG_START = 0xFF20C997;
    private static final int BTN_PNG_END = 0xFF198754;
    private static final int BTN_DISABLED_BG = 0x0FFFFFFF;   // rgba(255,255,255,0.06)
    private static final int BTN_DISABLED_TEXT = 0xFF5A5A6A;
    private static final int ERROR_TEXT = 0xFFA1A1B5;
    private static final int ERROR_ICON = 0xFF20C997;
    private static final int ERROR_ICON_BG = 0x1F198754;     // rgba(25,135,84,0.12)
    private static final int ERROR_ICON_BORDER = 0x40198754; // rgba(25,135,84,0.25)
    private static final int TEXT_WHITE = 0xFFFFFFFF;

    private final Activity activity;
    private View windowBox;
    private boolean entranceAnimated = false;

    private EditText nameInput;
    private EditText priceInput;
    private TextView nameIcon;
    private GradientDrawable nameBg;
    private GradientDrawable nameFocusBg;
    private GradientDrawable priceBg;
    private GradientDrawable priceFocusBg;
    private LinearLayout previewBox;
    private TextView clearBtn;
    private TextView generateBtn;
    private TextView pngBtn;

    private String currentCode = "";
    private String currentPrice = "";
    private Bitmap currentBitmap;

    private BarcodeGeneratorModal(Activity activity) {
        super(activity);
        this.activity = activity;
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
        new BarcodeGeneratorModal(activity).show();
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
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                    | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        }
        if (this.windowBox != null && !this.entranceAnimated) {
            this.entranceAnimated = true;
            this.windowBox.post(new Runnable() {
                @Override
                public void run() {
                    if (BarcodeGeneratorModal.this.windowBox == null) {
                        return;
                    }
                    BarcodeGeneratorModal.this.windowBox.animate()
                            .alpha(1.0f)
                            .translationY(0.0f)
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(220L)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                }
            });
        }
        if (this.nameInput != null) {
            this.nameInput.requestFocus();
        }
    }

    private int dp(float value) {
        return Ui.dp(getContext(), value);
    }

    private TextView fa(String glyph, float sizeSp, int color) {
        TextView tv = new TextView(getContext());
        tv.setText(glyph);
        tv.setTypeface(Ui.fa(getContext()));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setTextColor(color);
        tv.setGravity(Gravity.CENTER);
        tv.setIncludeFontPadding(false);
        return tv;
    }

    // ==================== Construcción del modal ====================

    private void build() {
        final Context context = getContext();
        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(SCRIM);
        root.setClickable(true);
        root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = context.getResources().getDisplayMetrics().heightPixels;
        int rootPadding = dp(16.0f);
        root.setPadding(rootPadding, rootPadding, rootPadding, rootPadding);
        int panelWidth = Math.min(Math.max(1, screenWidth - rootPadding * 2), dp(370.0f));

        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setClickable(true);
        panel.setFocusable(true);
        GradientDrawable panelBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{PANEL_START, PANEL_END});
        panelBg.setStroke(dp(1.0f), PANEL_BORDER);
        panelBg.setCornerRadius(dp(20.0f));
        panel.setBackground(panelBg);
        panel.setClipToOutline(true);
        panel.setElevation(dp(24.0f));
        panel.setAlpha(0.0f);
        panel.setTranslationY(dp(8.0f));
        panel.setScaleX(0.92f);
        panel.setScaleY(0.92f);
        this.windowBox = panel;

        panel.addView(buildTitlebar(context), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View titleLine = new View(context);
        titleLine.setBackgroundColor(TITLE_LINE);
        panel.addView(titleLine, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1.0f)));

        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(18.0f), dp(18.0f), dp(18.0f), dp(20.0f));

        // ---- Nombre del producto ----
        body.addView(buildFieldLabel(context, "\uf02b", "Nombre del Producto"), bottomGap(dp(6.0f)));
        FrameLayout nameField = new FrameLayout(context);
        this.nameBg = inputBg(INPUT_BG, INPUT_BORDER, 12.0f);
        this.nameFocusBg = inputBg(INPUT_FOCUS_BG, TITLE_START, 12.0f);
        this.nameInput = new EditText(context);
        this.nameInput.setHint("Ej: PanIntegral2024");
        this.nameInput.setHintTextColor(INPUT_HINT);
        this.nameInput.setTextColor(INPUT_TEXT);
        this.nameInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.0f);
        this.nameInput.setSingleLine(true);
        this.nameInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        this.nameInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        this.nameInput.setBackground(this.nameBg);
        this.nameInput.setPadding(dp(36.0f), dp(11.0f), dp(12.0f), dp(11.0f));
        this.nameInput.setIncludeFontPadding(false);
        this.nameInput.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                v.setBackground(hasFocus ? nameFocusBg : nameBg);
                nameIcon.setTextColor(hasFocus ? TITLE_START : INPUT_HINT);
            }
        });
        this.nameInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_UP)) {
                    generate();
                    return true;
                }
                return false;
            }
        });
        nameField.addView(this.nameInput, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        this.nameIcon = fa("\uf466", 12.0f, INPUT_HINT);
        this.nameIcon.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams nameIconLp = new FrameLayout.LayoutParams(
                dp(20.0f), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.LEFT | Gravity.CENTER_VERTICAL);
        nameIconLp.leftMargin = dp(10.0f);
        nameIcon.setLayoutParams(nameIconLp);
        nameField.addView(this.nameIcon);
        body.addView(nameField, bottomGap(dp(14.0f)));

        // ---- Precio de venta ----
        body.addView(buildFieldLabel(context, "\uf155", "Precio de Venta"), bottomGap(dp(6.0f)));
        FrameLayout priceField = new FrameLayout(context);
        this.priceBg = inputBg(INPUT_BG, INPUT_BORDER, 12.0f);
        this.priceFocusBg = inputBg(INPUT_FOCUS_BG, TITLE_START, 12.0f);
        this.priceInput = new EditText(context);
        this.priceInput.setHint("0.00");
        this.priceInput.setHintTextColor(INPUT_HINT);
        this.priceInput.setTextColor(INPUT_TEXT);
        this.priceInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.0f);
        this.priceInput.setSingleLine(true);
        this.priceInput.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        this.priceInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        this.priceInput.setBackground(this.priceBg);
        this.priceInput.setPadding(dp(34.0f), dp(11.0f), dp(12.0f), dp(11.0f));
        this.priceInput.setIncludeFontPadding(false);
        this.priceInput.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                v.setBackground(hasFocus ? priceFocusBg : priceBg);
            }
        });
        this.priceInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_UP)) {
                    generate();
                    return true;
                }
                return false;
            }
        });
        priceField.addView(this.priceInput, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView priceSymbol = new TextView(context);
        priceSymbol.setText("$");
        priceSymbol.setTextColor(AMBER);
        priceSymbol.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.0f);
        priceSymbol.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        priceSymbol.setIncludeFontPadding(false);
        FrameLayout.LayoutParams symbolLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.LEFT | Gravity.CENTER_VERTICAL);
        symbolLp.leftMargin = dp(12.0f);
        priceField.addView(priceSymbol, symbolLp);
        body.addView(priceField, bottomGap(dp(16.0f)));

        // ---- Vista previa ----
        this.previewBox = new LinearLayout(context);
        this.previewBox.setOrientation(LinearLayout.VERTICAL);
        this.previewBox.setGravity(Gravity.CENTER);
        GradientDrawable previewBg = new GradientDrawable();
        previewBg.setColor(0xFFFFFFFF);
        previewBg.setCornerRadius(dp(14.0f));
        this.previewBox.setBackground(previewBg);
        this.previewBox.setPadding(dp(12.0f), dp(14.0f), dp(12.0f), dp(14.0f));
        this.previewBox.setMinimumHeight(dp(96.0f));
        this.previewBox.setClipToOutline(true);
        body.addView(this.previewBox, bottomGap(dp(16.0f)));
        showPlaceholder();

        // ---- Botones ----
        LinearLayout btnRow = new LinearLayout(context);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.CENTER_VERTICAL);

        this.clearBtn = buildActionButton(context, "\uf12d", "Limpiar",
                BTN_CLEAR_START, BTN_CLEAR_END);
        this.clearBtn.setContentDescription("barcode_limpiar");
        this.clearBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clear();
            }
        });
        this.generateBtn = buildActionButton(context, "\uf02a", "Generar",
                BTN_GENERATE_START, BTN_GENERATE_END);
        this.generateBtn.setContentDescription("barcode_generar");
        this.generateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                generate();
            }
        });
        this.pngBtn = buildActionButton(context, "\uf019", "PNG",
                BTN_PNG_START, BTN_PNG_END);
        this.pngBtn.setContentDescription("barcode_png");
        this.pngBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                savePng();
            }
        });

        LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        b1.rightMargin = dp(5.0f);
        LinearLayout.LayoutParams b2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        b2.leftMargin = dp(5.0f);
        b2.rightMargin = dp(5.0f);
        LinearLayout.LayoutParams b3 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        b3.leftMargin = dp(5.0f);
        btnRow.addView(this.clearBtn, b1);
        btnRow.addView(this.generateBtn, b2);
        btnRow.addView(this.pngBtn, b3);
        body.addView(btnRow);

        setPngEnabled(false);

        panel.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Scroll para que el teclado nunca tape el modal: el panel conserva su
        // altura completa, se centra si cabe y se puede desplazar si no cabe.
        final ScrollView scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        final FrameLayout.LayoutParams panelLp = new FrameLayout.LayoutParams(
                panelWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        panelLp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        scroll.addView(panel, panelLp);
        scroll.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                int viewport = bottom - top;
                int panelHeight = panel.getHeight();
                int margin = panelHeight > 0 && viewport > panelHeight
                        ? (viewport - panelHeight) / 2 : 0;
                if (panelLp.topMargin != margin) {
                    panelLp.topMargin = margin;
                    panel.setLayoutParams(panelLp);
                }
            }
        });
        root.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);
        this.windowBox = panel;
    }

    private LinearLayout.LayoutParams bottomGap(int px) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = px;
        return lp;
    }

    private GradientDrawable inputBg(int color, int stroke, float radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(radius));
        bg.setStroke(dp(1.0f), stroke);
        return bg;
    }

    private LinearLayout buildFieldLabel(Context context, String glyph, String text) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView icon = fa(glyph, 10.0f, AMBER);
        icon.setIncludeFontPadding(false);
        row.addView(icon);
        TextView label = new TextView(context);
        label.setText(text.toUpperCase(new Locale("es", "ES")));
        label.setTextColor(AMBER);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.0f);
        label.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        label.setLetterSpacing(0.06f);
        label.setIncludeFontPadding(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(6.0f);
        row.addView(label, lp);
        return row;
    }

    private View buildTitlebar(Context context) {
        LinearLayout titlebar = new LinearLayout(context);
        titlebar.setOrientation(LinearLayout.HORIZONTAL);
        titlebar.setGravity(Gravity.CENTER_VERTICAL);
        titlebar.setPadding(dp(18.0f), dp(14.0f), dp(14.0f), dp(14.0f));
        GradientDrawable barBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{TITLE_START, TITLE_END});
        titlebar.setBackground(barBg);

        LinearLayout left = new LinearLayout(context);
        left.setOrientation(LinearLayout.HORIZONTAL);
        left.setGravity(Gravity.CENTER_VERTICAL);
        TextView icon = fa("\uf02a", 13.0f, TITLE_ICON);
        left.addView(icon);
        TextView title = new TextView(context);
        title.setText("Generador de Código de Barras");
        title.setTextColor(TEXT_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.0f);
        title.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        title.setSingleLine(true);
        title.setIncludeFontPadding(false);
        title.setLetterSpacing(0.01f);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        titleLp.leftMargin = dp(8.0f);
        left.addView(title, titleLp);
        titlebar.addView(left, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        final TextView close = new TextView(context);
        close.setText("\uf00d");
        close.setTypeface(Ui.fa(context));
        close.setTextColor(CLOSE_TEXT);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.0f);
        close.setGravity(Gravity.CENTER);
        close.setIncludeFontPadding(false);
        close.setClickable(true);
        close.setFocusable(true);
        close.setContentDescription("cerrar_generador_barras");
        final GradientDrawable closeBg = new GradientDrawable();
        closeBg.setColor(CLOSE_BG);
        closeBg.setCornerRadius(dp(8.0f));
        close.setBackground(closeBg);
        close.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    closeBg.setColor(CLOSE_PRESSED);
                    close.setTextColor(TEXT_WHITE);
                    v.setScaleX(0.9f);
                    v.setScaleY(0.9f);
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    closeBg.setColor(CLOSE_BG);
                    close.setTextColor(CLOSE_TEXT);
                    v.setScaleX(1.0f);
                    v.setScaleY(1.0f);
                }
                return false;
            }
        });
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(dp(28.0f), dp(28.0f));
        closeLp.leftMargin = dp(8.0f);
        titlebar.addView(close, closeLp);
        return titlebar;
    }

    private TextView buildActionButton(Context context, String glyph, String label,
                                       final int startColor, final int endColor) {
        final TextView btn = new TextView(context);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        btn.setGravity(Gravity.CENTER);
        btn.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        btn.setTextColor(TEXT_WHITE);
        Ui.iconText(btn, glyph, label);
        btn.setPadding(dp(10.0f), dp(11.0f), dp(10.0f), dp(11.0f));
        btn.setMinHeight(dp(42.0f));
        btn.setSingleLine(true);
        btn.setIncludeFontPadding(false);
        btn.setClickable(true);
        btn.setFocusable(true);
        final GradientDrawable normal = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{startColor, endColor});
        normal.setCornerRadius(dp(12.0f));
        final GradientDrawable pressed = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{endColor, startColor});
        pressed.setCornerRadius(dp(12.0f));
        btn.setBackground(normal);
        btn.setTag(normal);
        btn.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                if (!btn.isEnabled()) {
                    return false;
                }
                if (action == MotionEvent.ACTION_DOWN) {
                    btn.setBackground(pressed);
                    v.setScaleX(0.96f);
                    v.setScaleY(0.96f);
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    btn.setBackground(normal);
                    v.setScaleX(1.0f);
                    v.setScaleY(1.0f);
                }
                return false;
            }
        });
        return btn;
    }

    // ==================== Lógica del generador ====================

    private void showPlaceholder() {
        this.previewBox.removeAllViews();
        TextView placeholder = new TextView(getContext());
        placeholder.setText("El código de barras aparecerá aquí");
        placeholder.setTextColor(FOOTER_PLACEHOLDER);
        placeholder.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        placeholder.setGravity(Gravity.CENTER);
        placeholder.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        this.previewBox.addView(placeholder, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void setPngEnabled(boolean enabled) {
        this.pngBtn.setEnabled(enabled);
        this.pngBtn.setClickable(enabled);
        if (enabled) {
            GradientDrawable normal = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR, new int[]{BTN_PNG_START, BTN_PNG_END});
            normal.setCornerRadius(dp(12.0f));
            this.pngBtn.setBackground(normal);
            this.pngBtn.setTextColor(TEXT_WHITE);
            this.pngBtn.setAlpha(1.0f);
        } else {
            GradientDrawable disabled = new GradientDrawable();
            disabled.setColor(BTN_DISABLED_BG);
            disabled.setCornerRadius(dp(12.0f));
            this.pngBtn.setBackground(disabled);
            this.pngBtn.setTextColor(BTN_DISABLED_TEXT);
            this.pngBtn.setAlpha(0.75f);
        }
    }

    private void clear() {
        this.nameInput.setText("");
        this.priceInput.setText("");
        this.nameInput.setBackground(this.nameBg);
        this.priceInput.setBackground(this.priceBg);
        this.nameIcon.setTextColor(INPUT_HINT);
        showPlaceholder();
        setPngEnabled(false);
        this.currentCode = "";
        this.currentPrice = "";
        this.currentBitmap = null;
        this.nameInput.requestFocus();
    }

    private void generate() {
        String name = this.nameInput.getText() == null ? "" : this.nameInput.getText().toString().trim();
        String price = this.priceInput.getText() == null ? "" : this.priceInput.getText().toString().trim();

        if (name.isEmpty() && price.isEmpty()) {
            showError("Datos Incompletos",
                    new String[]{"Debe ingresar al menos el ", "Nombre del Producto", " o el ",
                            "Precio de Venta", " para generar el código de barras."},
                    new boolean[]{false, true, false, true, false});
            return;
        }
        if (!name.isEmpty() && !name.matches("^[A-Za-z0-9 ]+$")) {
            showError("Nombre Inválido",
                    new String[]{"El ", "Nombre del Producto", " solo puede contener ",
                            "letras (mayúsculas/minúsculas), números y espacios", ", sin otros símbolos."},
                    new boolean[]{false, true, false, true, false});
            return;
        }
        if (!price.isEmpty()) {
            double parsed;
            try {
                parsed = Double.parseDouble(price);
            } catch (Exception e) {
                parsed = Double.NaN;
            }
            if (Double.isNaN(parsed) || parsed <= 0.0d) {
                showError("Precio Inválido",
                        new String[]{"El ", "Precio de Venta", " debe ser un número mayor a ", "0", "."},
                        new boolean[]{false, true, false, true, false});
                return;
            }
        }

        String baseName = name.isEmpty() ? price : name;
        String code = buildSaleCode(baseName, price);
        Bitmap bitmap = makeBarcode(code);
        if (bitmap == null) {
            showError("Error al Generar",
                    new String[]{"No se pudo generar el código de barras. Verifique los datos e intente nuevamente."},
                    new boolean[]{false});
            setPngEnabled(false);
            return;
        }
        this.currentCode = code;
        this.currentPrice = price;
        this.currentBitmap = bitmap;

        this.previewBox.removeAllViews();
        if (!name.isEmpty()) {
            TextView nameText = new TextView(getContext());
            nameText.setText(name);
            nameText.setTextColor(FOOTER_NAME);
            nameText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.0f);
            nameText.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            nameText.setGravity(Gravity.CENTER);
            nameText.setMaxLines(3);
            LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nameLp.bottomMargin = dp(6.0f);
            this.previewBox.addView(nameText, nameLp);
        }
        ImageView image = new ImageView(getContext());
        image.setImageBitmap(bitmap);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        this.previewBox.addView(image, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(62.0f)));

        LinearLayout footer = new LinearLayout(getContext());
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER);
        TextView codeText = new TextView(getContext());
        codeText.setText(code);
        codeText.setTextColor(FOOTER_TEXT);
        codeText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.0f);
        codeText.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        codeText.setLetterSpacing(0.1f);
        codeText.setIncludeFontPadding(false);
        footer.addView(codeText);
        if (!price.isEmpty()) {
            TextView sep = new TextView(getContext());
            sep.setText("-");
            sep.setTextColor(FOOTER_SEP);
            sep.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.0f);
            sep.setIncludeFontPadding(false);
            LinearLayout.LayoutParams sepLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sepLp.leftMargin = dp(8.0f);
            sepLp.rightMargin = dp(8.0f);
            footer.addView(sep, sepLp);
            TextView priceText = new TextView(getContext());
            priceText.setText("$ " + formatPrice(price));
            priceText.setTextColor(FOOTER_TEXT);
            priceText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.0f);
            priceText.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            priceText.setIncludeFontPadding(false);
            footer.addView(priceText);
        }
        LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footerLp.topMargin = dp(6.0f);
        this.previewBox.addView(footer, footerLp);

        setPngEnabled(true);
    }

    /** Igual que buildSaleCode() del HTML/JS (hash de 32 bits y 8 dígitos). */
    private static String buildSaleCode(String name, String price) {
        String base = (name + " " + price).trim();
        if (base.isEmpty()) {
            return "";
        }
        int hash = 0;
        for (int i = 0; i < base.length(); i++) {
            hash = ((hash << 5) - hash) + base.charAt(i);
        }
        String digits = Long.toString(Math.abs((long) hash));
        while (digits.length() < 8) {
            digits = "0" + digits;
        }
        return digits.substring(0, 8);
    }

    /** Igual que formatPrice() del HTML/JS (locale es-ES, dos decimales, coma a espacio). */
    private static String formatPrice(String price) {
        try {
            double num = Double.parseDouble(price);
            if (Double.isNaN(num)) {
                return "";
            }
            DecimalFormat format = new DecimalFormat("#,##0.00",
                    new DecimalFormatSymbols(new Locale("es", "ES")));
            return format.format(num).replace(',', ' ');
        } catch (Exception e) {
            return "";
        }
    }

    /** Código CODE128 (JsBarcode CODE128, width 1.6, height 62, margin 0, #111827). */
    private static Bitmap makeBarcode(String value) {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.MARGIN, 0);
            BitMatrix matrix = new MultiFormatWriter().encode(
                    value, BarcodeFormat.CODE_128, 600, 186, hints);
            int width = matrix.getWidth();
            int height = matrix.getHeight();
            int[] pixels = new int[width * height];
            for (int y = 0; y < height; y++) {
                int offset = y * width;
                for (int x = 0; x < width; x++) {
                    pixels[offset + x] = matrix.get(x, y) ? 0xFF111827 : 0xFFFFFFFF;
                }
            }
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
            return bitmap;
        } catch (Exception e) {
            return null;
        }
    }

    /** Guarda el código de barras como PNG en Descargas (barcode_<codigo>.png). */
    private void savePng() {
        if (this.currentBitmap == null || this.currentCode.isEmpty()) {
            return;
        }
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            this.currentBitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            byte[] bytes = out.toByteArray();
            String fileName = "barcode_" + this.currentCode + ".png";
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                values.put(MediaStore.Downloads.MIME_TYPE, "image/png");
                values.put(MediaStore.Downloads.IS_PENDING, 1);
                Uri uri = activity.getContentResolver().insert(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) {
                    throw new Exception("No se pudo crear el archivo");
                }
                OutputStream os = activity.getContentResolver().openOutputStream(uri);
                if (os == null) {
                    throw new Exception("No se pudo abrir el archivo");
                }
                os.write(bytes);
                os.flush();
                os.close();
                values.clear();
                values.put(MediaStore.Downloads.IS_PENDING, 0);
                activity.getContentResolver().update(uri, values, null, null);
            } else {
                if (Build.VERSION.SDK_INT >= 23 && activity.checkSelfPermission(
                        Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    activity.requestPermissions(
                            new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 7111);
                    Ui.toast(activity, "Concede el permiso de almacenamiento y pulsa PNG de nuevo.");
                    return;
                }
                File downloads = Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS);
                if (!downloads.exists()) {
                    downloads.mkdirs();
                }
                File dest = new File(downloads, fileName);
                FileOutputStream fos = new FileOutputStream(dest);
                fos.write(bytes);
                fos.flush();
                fos.close();
            }
            Ui.toast(activity, "PNG guardado en Descargas: " + fileName);
        } catch (Exception e) {
            Ui.toast(activity, "No se pudo guardar el PNG: " + e.getMessage());
        }
    }

    // ==================== Modal de validación ====================

    private void showError(String title, String[] parts, boolean[] strong) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        final Context context = activity;
        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(0xB3000000);
        root.setClickable(true);
        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        int pad = dp(16.0f);
        root.setPadding(pad, pad, pad, pad);
        int panelWidth = Math.min(Math.max(1, screenWidth - pad * 2), dp(320.0f));

        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setClickable(true);
        GradientDrawable panelBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xFA262634, 0xFA161620});
        panelBg.setStroke(dp(1.0f), PANEL_BORDER);
        panelBg.setCornerRadius(dp(20.0f));
        panel.setBackground(panelBg);
        panel.setClipToOutline(true);
        panel.setElevation(dp(24.0f));
        panel.setAlpha(0.0f);
        panel.setScaleX(0.92f);
        panel.setScaleY(0.92f);

        // Titlebar verde con icono de alerta y X.
        LinearLayout titlebar = new LinearLayout(context);
        titlebar.setOrientation(LinearLayout.HORIZONTAL);
        titlebar.setGravity(Gravity.CENTER_VERTICAL);
        titlebar.setPadding(dp(18.0f), dp(14.0f), dp(14.0f), dp(14.0f));
        GradientDrawable barBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{TITLE_START, TITLE_END});
        titlebar.setBackground(barBg);
        TextView barIcon = fa("\uf071", 13.0f, TITLE_ICON);
        titlebar.addView(barIcon);
        TextView barTitle = new TextView(context);
        barTitle.setText(title);
        barTitle.setTextColor(TEXT_WHITE);
        barTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.0f);
        barTitle.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        barTitle.setSingleLine(true);
        barTitle.setIncludeFontPadding(false);
        LinearLayout.LayoutParams barTitleLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        barTitleLp.leftMargin = dp(8.0f);
        titlebar.addView(barTitle, barTitleLp);
        final TextView close = new TextView(context);
        close.setText("\uf00d");
        close.setTypeface(Ui.fa(context));
        close.setTextColor(CLOSE_TEXT);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.0f);
        close.setGravity(Gravity.CENTER);
        close.setIncludeFontPadding(false);
        close.setClickable(true);
        final GradientDrawable closeBg = new GradientDrawable();
        closeBg.setColor(CLOSE_BG);
        closeBg.setCornerRadius(dp(8.0f));
        close.setBackground(closeBg);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(dp(28.0f), dp(28.0f));
        closeLp.leftMargin = dp(8.0f);
        titlebar.addView(close, closeLp);
        panel.addView(titlebar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Cuerpo.
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding(dp(18.0f), dp(20.0f), dp(18.0f), dp(20.0f));

        LinearLayout headerRow = new LinearLayout(context);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout iconBox = new FrameLayout(context);
        GradientDrawable iconBg = new GradientDrawable();
        iconBg.setColor(ERROR_ICON_BG);
        iconBg.setCornerRadius(dp(12.0f));
        iconBg.setStroke(dp(1.0f), ERROR_ICON_BORDER);
        iconBox.setBackground(iconBg);
        TextView icon = fa("\uf06a", 18.0f, ERROR_ICON);
        iconBox.addView(icon, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.CENTER));
        headerRow.addView(iconBox, new LinearLayout.LayoutParams(dp(40.0f), dp(40.0f)));

        TextView heading = new TextView(context);
        heading.setText(title.toUpperCase(new Locale("es", "ES")) + "!");
        heading.setTextColor(TEXT_WHITE);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.0f);
        heading.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        heading.setLetterSpacing(0.05f);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams headingLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        headingLp.leftMargin = dp(10.0f);
        headerRow.addView(heading, headingLp);
        LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        headerLp.bottomMargin = dp(12.0f);
        body.addView(headerRow, headerLp);

        TextView message = new TextView(context);
        SpannableStringBuilder sb = new SpannableStringBuilder();
        for (int i = 0; i < parts.length; i++) {
            boolean bold = strong != null && i < strong.length && strong[i];
            int start = sb.length();
            sb.append(parts[i]);
            if (bold) {
                sb.setSpan(new ForegroundColorSpan(AMBER), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                sb.setSpan(new StyleSpan(Typeface.BOLD), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        message.setText(sb);
        message.setTextColor(ERROR_TEXT);
        message.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.0f);
        message.setLineSpacing(dp(2.0f), 1.1f);
        message.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        msgLp.bottomMargin = dp(18.0f);
        body.addView(message, msgLp);

        TextView accept = buildActionButton(context, "\uf00c", "Entendido",
                BTN_GENERATE_START, BTN_GENERATE_END);
        accept.setContentDescription("error_entendido");
        accept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        body.addView(accept, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        panel.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout.LayoutParams panelLp = new FrameLayout.LayoutParams(
                panelWidth, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        root.addView(panel, panelLp);
        dialog.setContentView(root);
        dialog.show();
        Window dw = dialog.getWindow();
        if (dw != null) {
            dw.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams lp = dw.getAttributes();
            lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.dimAmount = 0.0f;
            dw.setAttributes(lp);
            dw.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        panel.animate()
                .alpha(1.0f)
                .scaleX(1.0f)
                .scaleY(1.0f)
                .setDuration(220L)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }
}
