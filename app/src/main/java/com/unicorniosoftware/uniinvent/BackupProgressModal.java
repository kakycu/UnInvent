package com.unicorniosoftware.uniinvent;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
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
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Ventana modal de respaldo y restauración con barra de progreso real. */
public class BackupProgressModal extends Dialog {
    public interface Listener {
        void onPrimary();
        void onDismiss();
    }

    private final Context context;
    private final boolean restore;
    private final Listener listener;
    private boolean compressed = true;
    private boolean encrypted = false;

    private final int modalBg;
    private final int modalBorder;
    private final int textMain;
    private final int textMuted;
    private final int accent;
    private final int labelColor;
    private final int rowBg;
    private final int rowBorder;
    private final int successBright;
    private final int dangerBg;
    private final int headerBg;
    private final int footerBtnBg;
    private final int footerBtnPress;
    private final int cardIconAccentBg;
    private final int cardIconDoneBg;

    private LinearLayout windowBox;
    private TextView closeIcon;
    private TextView cardIcon;
    private GradientDrawable cardIconDrawable;
    private TextView statusTitle;
    private TextView statusSubtitle;
    private TextView percentText;
    private ProgressFillView progressFill;
    private LinearLayout doneBanner;
    private TextView bannerText;
    private LinearLayout primaryBtn;
    private TextView primaryIcon;
    private TextView primaryLabel;
    private LinearLayout footerBtn;
    private TextView footerIcon;
    private TextView footerLabel;
    private LinearLayout compressRow;
    private TextView compressCheck;
    private TextView compressHint;
    private LinearLayout encryptRow;
    private TextView encryptCheck;
    private TextView encryptHint;

    private ObjectAnimator cardSpin;
    private ObjectAnimator buttonSpin;

    private boolean running;
    private boolean confirmMode;
    private Runnable confirmAction;

    public BackupProgressModal(Activity activity, boolean restore, Listener listener) {
        super(activity);
        this.context = activity;
        this.restore = restore;
        this.listener = listener;
        this.compressed = activity.getSharedPreferences("config", Context.MODE_PRIVATE)
                .getBoolean("backup_compressed", true);
        this.encrypted = activity.getSharedPreferences("config", Context.MODE_PRIVATE)
                .getBoolean("backup_encrypted", false);
        boolean dark = Ui.isDark(activity);
        this.modalBg = dark ? 0xFF16161F : 0xFFFFFFFF;
        this.modalBorder = dark ? 0x14FFFFFF : 0x14000000;
        this.textMain = dark ? 0xFFF1F2F6 : 0xFF1F2937;
        this.textMuted = dark ? 0xFF8B8D98 : 0xFF6B7280;
        this.accent = dark ? 0xFFA855F7 : 0xFF7C3AED;
        this.labelColor = dark ? 0xFFF59E0B : 0xFFD97706;
        this.rowBg = dark ? 0x09FFFFFF : 0xFFF7F8FA;
        this.rowBorder = dark ? 0x12FFFFFF : 0x14000000;
        this.successBright = dark ? 0xFF22C55E : 0xFF15803D;
        this.dangerBg = 0xFFEF4444;
        this.headerBg = dark ? 0x05FFFFFF : 0x05000000;
        this.footerBtnBg = dark ? 0x12FFFFFF : 0x0A000000;
        this.footerBtnPress = dark ? 0x24FFFFFF : 0x1A000000;
        this.cardIconAccentBg = 0x24A855F7;
        this.cardIconDoneBg = 0x2922C55E;

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(false);
        setCanceledOnTouchOutside(false);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        build();
        setOnDismissListener(new OnDismissListener() {
            @Override
            public void onDismiss(android.content.DialogInterface dialog) {
                if (BackupProgressModal.this.listener != null) {
                    BackupProgressModal.this.listener.onDismiss();
                }
            }
        });
        setReady();
    }

    @Override
    protected void onStart() {
        super.onStart();
        Window window = getWindow();
        if (window != null) {
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.dimAmount = 0.55f;
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setAttributes(lp);
        }
    }

    @Override
    public void show() {
        super.show();
        if (this.windowBox != null) {
            this.windowBox.setAlpha(0f);
            this.windowBox.setScaleX(0.96f);
            this.windowBox.setScaleY(0.96f);
            this.windowBox.setTranslationY(dp(6.0f));
            this.windowBox.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .translationY(0f)
                    .setDuration(200)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    @Override
    public void onBackPressed() {
        if (this.running) {
            return;
        }
        dismiss();
    }

    @Override
    protected void onStop() {
        super.onStop();
        stopSpinners();
        this.progressFill.release();
    }

    private int dp(float value) {
        return Ui.dp(this.context, value);
    }

    private TextView text(String value, float sizeSp, int color, boolean medium) {
        TextView tv = new TextView(this.context);
        tv.setText(value);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setTextColor(color);
        tv.setTypeface(Typeface.create(medium ? "sans-serif-medium" : "sans-serif",
                medium ? Typeface.BOLD : Typeface.NORMAL));
        tv.setIncludeFontPadding(false);
        return tv;
    }

    private TextView icon(String glyph, float sizeSp, int color) {
        TextView tv = new TextView(this.context);
        tv.setText(glyph);
        tv.setTypeface(Ui.fa(this.context));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setTextColor(color);
        tv.setGravity(Gravity.CENTER);
        tv.setIncludeFontPadding(false);
        return tv;
    }

    private void build() {
        FrameLayout root = new FrameLayout(this.context);
        root.setBackgroundColor(Color.TRANSPARENT);
        root.setPadding(dp(14.0f), dp(14.0f), dp(14.0f), dp(14.0f));

        int screenWidth = this.context.getResources().getDisplayMetrics().widthPixels;
        int boxWidth = Math.min(dp(360.0f), Math.max(dp(200.0f), screenWidth - dp(28.0f)));

        LinearLayout box = new LinearLayout(this.context);
        box.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setColor(this.modalBg);
        boxBg.setCornerRadius(dp(16.0f));
        boxBg.setStroke(dp(1.0f), this.modalBorder);
        box.setBackground(boxBg);
        box.setClipToOutline(true);
        box.setElevation(dp(18.0f));
        this.windowBox = box;
        root.addView(box, new FrameLayout.LayoutParams(boxWidth, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        // Cabecera compacta
        LinearLayout titlebar = new LinearLayout(this.context);
        titlebar.setOrientation(LinearLayout.HORIZONTAL);
        titlebar.setGravity(Gravity.CENTER_VERTICAL);
        titlebar.setBackgroundColor(this.headerBg);
        titlebar.setPadding(dp(12.0f), dp(10.0f), dp(12.0f), dp(10.0f));
        box.addView(titlebar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout productInfo = new LinearLayout(this.context);
        productInfo.setOrientation(LinearLayout.HORIZONTAL);
        productInfo.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        titlebar.addView(productInfo, infoParams);

        TextView productIcon = icon(this.restore ? "\uf0ed" : "\uf0ee", 13.6f, Color.WHITE);
        GradientDrawable iconBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFFA855F7, 0xFF7E22CE});
        iconBg.setCornerRadius(dp(8.0f));
        productIcon.setBackground(iconBg);
        productInfo.addView(productIcon, new LinearLayout.LayoutParams(dp(30.0f), dp(30.0f)));

        TextView productTitle = text(this.restore ? "Restaurar datos" : "Respaldar datos", 13.6f, this.textMain, true);
        productTitle.setSingleLine(true);
        productTitle.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        titleParams.leftMargin = dp(9.0f);
        productInfo.addView(productTitle, titleParams);

        this.closeIcon = icon("\uf00d", 15.2f, this.textMuted);
        this.closeIcon.setContentDescription("cerrar_modal");
        this.closeIcon.setClickable(true);
        this.closeIcon.setFocusable(true);
        this.closeIcon.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    v.setBackground(Ui.bg(BackupProgressModal.this.context, BackupProgressModal.this.dangerBg, 8.0f));
                    ((TextView) v).setTextColor(Color.WHITE);
                    v.animate().scaleX(0.94f).scaleY(0.94f).setDuration(80).start();
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    v.setBackgroundColor(Color.TRANSPARENT);
                    ((TextView) v).setTextColor(BackupProgressModal.this.textMuted);
                    v.animate().scaleX(1f).scaleY(1f).setDuration(80).start();
                }
                return false;
            }
        });
        this.closeIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (BackupProgressModal.this.running) {
                    return;
                }
                dismiss();
            }
        });
        titlebar.addView(this.closeIcon, new LinearLayout.LayoutParams(dp(36.0f), dp(36.0f)));

        View headerDivider = new View(this.context);
        headerDivider.setBackgroundColor(this.modalBorder);
        box.addView(headerDivider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1.0f)));

        // Cuerpo
        LinearLayout body = new LinearLayout(this.context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(12.0f), dp(12.0f), dp(12.0f), dp(12.0f));
        box.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView sectionLabel = text(
                this.restore ? "Copia de seguridad seleccionada" : "Copia de seguridad de la base de datos",
                11.5f, this.labelColor, true);
        body.addView(sectionLabel);

        if (this.restore) {
            boolean dark = Ui.isDark(this.context);
            LinearLayout warningBox = new LinearLayout(this.context);
            warningBox.setOrientation(LinearLayout.HORIZONTAL);
            warningBox.setGravity(Gravity.TOP);
            GradientDrawable warningBg = new GradientDrawable();
            warningBg.setColor(0x1FF59E0B);
            warningBg.setCornerRadius(dp(10.0f));
            warningBg.setStroke(dp(1.0f), 0x47F59E0B);
            warningBox.setBackground(warningBg);
            warningBox.setPadding(dp(11.0f), dp(9.0f), dp(11.0f), dp(9.0f));
            TextView warningIcon = icon("\uf071", 14.4f, this.labelColor);
            LinearLayout.LayoutParams warningIconParams = new LinearLayout.LayoutParams(dp(18.0f), ViewGroup.LayoutParams.WRAP_CONTENT);
            warningIconParams.topMargin = dp(1.0f);
            warningBox.addView(warningIcon, warningIconParams);
            TextView warningText = text(
                    "Esta acción reemplazará los datos actuales. Asegúrate de tener un respaldo reciente.",
                    12.5f, dark ? 0xFFFCD34D : 0xFF92400E, false);
            warningText.setLineSpacing(dp(2.0f), 1.2f);
            LinearLayout.LayoutParams warningTextParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            warningTextParams.leftMargin = dp(9.0f);
            warningBox.addView(warningText, warningTextParams);
            LinearLayout.LayoutParams warningParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            warningParams.topMargin = dp(10.0f);
            body.addView(warningBox, warningParams);
        }

        LinearLayout card = new LinearLayout(this.context);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(this.rowBg);
        cardBg.setCornerRadius(dp(10.0f));
        cardBg.setStroke(dp(1.0f), this.rowBorder);
        card.setBackground(cardBg);
        card.setPadding(dp(12.0f), dp(10.0f), dp(12.0f), dp(10.0f));
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.topMargin = dp(10.0f);
        body.addView(card, cardParams);

        LinearLayout cardTop = new LinearLayout(this.context);
        cardTop.setOrientation(LinearLayout.HORIZONTAL);
        cardTop.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(cardTop, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        this.cardIcon = icon(this.restore ? "\uf0ee" : "\uf1c0", 15.2f, this.accent);
        this.cardIconDrawable = Ui.bg(this.context, this.cardIconAccentBg, 9.0f);
        this.cardIcon.setBackground(this.cardIconDrawable);
        cardTop.addView(this.cardIcon, new LinearLayout.LayoutParams(dp(34.0f), dp(34.0f)));

        LinearLayout backupText = new LinearLayout(this.context);
        backupText.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        textParams.leftMargin = dp(10.0f);
        cardTop.addView(backupText, textParams);

        this.statusTitle = text("Listo para respaldar", 13.6f, this.textMain, true);
        backupText.addView(this.statusTitle);
        this.statusSubtitle = text("Pulsa el botón para iniciar el proceso", 11.8f, this.textMuted, false);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = dp(1.0f);
        backupText.addView(this.statusSubtitle, subtitleParams);

        this.percentText = text("0%", 13.8f, this.accent, true);
        this.percentText.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        this.percentText.setMinWidth(dp(42.0f));
        LinearLayout.LayoutParams percentParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        percentParams.leftMargin = dp(10.0f);
        cardTop.addView(this.percentText, percentParams);

        this.progressFill = new ProgressFillView(this.context,
                Ui.isDark(this.context) ? 0x14FFFFFF : 0x14000000);
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(10.0f));
        progressParams.topMargin = dp(10.0f);
        card.addView(this.progressFill, progressParams);

        this.doneBanner = new LinearLayout(this.context);
        this.doneBanner.setOrientation(LinearLayout.HORIZONTAL);
        this.doneBanner.setGravity(Gravity.CENTER);
        this.doneBanner.setMinimumHeight(dp(40.0f));
        GradientDrawable bannerBg = new GradientDrawable();
        bannerBg.setColor(0x1F22C55E);
        bannerBg.setCornerRadius(dp(10.0f));
        bannerBg.setStroke(dp(1.0f), 0x4022C55E);
        this.doneBanner.setBackground(bannerBg);
        this.doneBanner.setVisibility(View.GONE);
        TextView bannerIcon = icon("\uf058", 13.1f, this.successBright);
        this.doneBanner.addView(bannerIcon, new LinearLayout.LayoutParams(dp(16.0f), ViewGroup.LayoutParams.WRAP_CONTENT));
        this.bannerText = text("Proceso terminado correctamente", 13.1f, this.successBright, true);
        LinearLayout.LayoutParams bannerTextParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bannerTextParams.leftMargin = dp(8.0f);
        this.doneBanner.addView(this.bannerText, bannerTextParams);
        LinearLayout.LayoutParams bannerParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40.0f));
        bannerParams.topMargin = dp(10.0f);
        card.addView(this.doneBanner, bannerParams);

        if (!this.restore) {
            this.compressRow = new LinearLayout(this.context);
            this.compressRow.setOrientation(LinearLayout.HORIZONTAL);
            this.compressRow.setGravity(Gravity.CENTER_VERTICAL);
            this.compressRow.setPadding(dp(11.0f), dp(9.0f), dp(11.0f), dp(9.0f));
            this.compressRow.setClickable(true);
            this.compressRow.setFocusable(true);
            this.compressRow.setContentDescription("respaldo_comprimido");
            final GradientDrawable compressNormal = Ui.stroke(this.context, this.rowBg, this.rowBorder, 10.0f, 1.0f);
            final GradientDrawable compressPressed = Ui.stroke(this.context, Ui.accentTint(0x22), this.accent, 10.0f, 1.0f);
            this.compressRow.setBackground(compressNormal);
            this.compressRow.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (!v.isEnabled()) {
                        return false;
                    }
                    int action = event.getActionMasked();
                    if (action == MotionEvent.ACTION_DOWN) {
                        v.setBackground(compressPressed);
                    } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                        v.setBackground(compressNormal);
                    }
                    return false;
                }
            });
            this.compressRow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (BackupProgressModal.this.running || !v.isEnabled()) {
                        return;
                    }
                    BackupProgressModal.this.compressed = !BackupProgressModal.this.compressed;
                    BackupProgressModal.this.context.getSharedPreferences("config", Context.MODE_PRIVATE)
                            .edit().putBoolean("backup_compressed", BackupProgressModal.this.compressed).apply();
                    BackupProgressModal.this.updateCompressUi();
                    BackupProgressModal.this.compressCheck.animate().scaleX(0.86f).scaleY(0.86f).setDuration(70)
                            .withEndAction(new Runnable() {
                                @Override
                                public void run() {
                                    BackupProgressModal.this.compressCheck.animate()
                                            .scaleX(1f).scaleY(1f).setDuration(110).start();
                                }
                            }).start();
                }
            });

            this.compressCheck = new TextView(this.context);
            this.compressCheck.setGravity(Gravity.CENTER);
            this.compressCheck.setTypeface(Ui.fa(this.context));
            this.compressCheck.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.0f);
            this.compressCheck.setIncludeFontPadding(false);
            this.compressRow.addView(this.compressCheck, new LinearLayout.LayoutParams(dp(24.0f), dp(24.0f)));

            LinearLayout compressText = new LinearLayout(this.context);
            compressText.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams compressTextParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            compressTextParams.leftMargin = dp(10.0f);
            this.compressRow.addView(compressText, compressTextParams);

            TextView compressLabel = text("Respaldo comprimido", 13.0f, this.textMain, true);
            compressText.addView(compressLabel);
            this.compressHint = text("", 11.2f, this.textMuted, false);
            LinearLayout.LayoutParams compressHintParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            compressHintParams.topMargin = dp(1.0f);
            compressText.addView(this.compressHint, compressHintParams);

            LinearLayout.LayoutParams compressParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            compressParams.topMargin = dp(10.0f);
            body.addView(this.compressRow, compressParams);
            updateCompressUi();

            // Fila de cifrado opcional
            this.encryptRow = new LinearLayout(this.context);
            this.encryptRow.setOrientation(LinearLayout.HORIZONTAL);
            this.encryptRow.setGravity(Gravity.CENTER_VERTICAL);
            this.encryptRow.setPadding(dp(11.0f), dp(9.0f), dp(11.0f), dp(9.0f));
            this.encryptRow.setClickable(true);
            this.encryptRow.setFocusable(true);
            this.encryptRow.setContentDescription("respaldo_cifrado");
            final GradientDrawable encryptNormal = Ui.stroke(this.context, this.rowBg, this.rowBorder, 10.0f, 1.0f);
            final GradientDrawable encryptPressed = Ui.stroke(this.context, Ui.accentTint(0x22), this.accent, 10.0f, 1.0f);
            this.encryptRow.setBackground(encryptNormal);
            this.encryptRow.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (!v.isEnabled()) {
                        return false;
                    }
                    int action = event.getActionMasked();
                    if (action == MotionEvent.ACTION_DOWN) {
                        v.setBackground(encryptPressed);
                    } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                        v.setBackground(encryptNormal);
                    }
                    return false;
                }
            });
            this.encryptRow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (BackupProgressModal.this.running || !v.isEnabled()) {
                        return;
                    }
                    BackupProgressModal.this.encrypted = !BackupProgressModal.this.encrypted;
                    BackupProgressModal.this.context.getSharedPreferences("config", Context.MODE_PRIVATE)
                            .edit().putBoolean("backup_encrypted", BackupProgressModal.this.encrypted).apply();
                    BackupProgressModal.this.updateEncryptUi();
                    BackupProgressModal.this.encryptCheck.animate().scaleX(0.86f).scaleY(0.86f).setDuration(70)
                            .withEndAction(new Runnable() {
                                @Override
                                public void run() {
                                    BackupProgressModal.this.encryptCheck.animate()
                                            .scaleX(1f).scaleY(1f).setDuration(110).start();
                                }
                            }).start();
                }
            });

            this.encryptCheck = new TextView(this.context);
            this.encryptCheck.setGravity(Gravity.CENTER);
            this.encryptCheck.setTypeface(Ui.fa(this.context));
            this.encryptCheck.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.0f);
            this.encryptCheck.setIncludeFontPadding(false);
            this.encryptRow.addView(this.encryptCheck, new LinearLayout.LayoutParams(dp(24.0f), dp(24.0f)));

            LinearLayout encryptText = new LinearLayout(this.context);
            encryptText.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams encryptTextParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            encryptTextParams.leftMargin = dp(10.0f);
            this.encryptRow.addView(encryptText, encryptTextParams);

            TextView encryptLabel = text("Cifrar respaldo con contraseña", 13.0f, this.textMain, true);
            encryptText.addView(encryptLabel);
            this.encryptHint = text("", 11.2f, this.textMuted, false);
            LinearLayout.LayoutParams encryptHintParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            encryptHintParams.topMargin = dp(1.0f);
            encryptText.addView(this.encryptHint, encryptHintParams);

            LinearLayout.LayoutParams encryptParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            encryptParams.topMargin = dp(10.0f);
            body.addView(this.encryptRow, encryptParams);
            updateEncryptUi();
        }

        // Botón principal
        this.primaryBtn = new LinearLayout(this.context);
        this.primaryBtn.setOrientation(LinearLayout.HORIZONTAL);
        this.primaryBtn.setGravity(Gravity.CENTER);
        this.primaryBtn.setMinimumHeight(dp(46.0f));
        this.primaryBtn.setPadding(dp(14.0f), 0, dp(14.0f), 0);
        GradientDrawable primaryBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                this.restore
                        ? new int[]{0xFFDC2626, 0xFFB91C1C}
                        : new int[]{0xFF16A34A, 0xFF15803D});
        primaryBg.setCornerRadius(dp(11.0f));
        this.primaryBtn.setBackground(primaryBg);
        this.primaryBtn.setElevation(dp(4.0f));
        this.primaryBtn.setClickable(true);
        this.primaryBtn.setFocusable(true);
        this.primaryBtn.setContentDescription("iniciar_respaldo");
        this.primaryBtn.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    if (v.isEnabled()) {
                        v.animate().scaleX(0.98f).scaleY(0.98f).setDuration(80).start();
                        v.setAlpha(0.92f);
                    }
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(80).start();
                    v.setAlpha(v.isEnabled() ? 1f : 0.6f);
                }
                return false;
            }
        });
        this.primaryIcon = icon("\uf0ee", 14.4f, Color.WHITE);
        this.primaryBtn.addView(this.primaryIcon, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        this.primaryLabel = text("Iniciar respaldo", 14.4f, Color.WHITE, true);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        labelParams.leftMargin = dp(8.0f);
        this.primaryBtn.addView(this.primaryLabel, labelParams);
        this.primaryBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (BackupProgressModal.this.running) {
                    return;
                }
                if (BackupProgressModal.this.confirmMode && BackupProgressModal.this.confirmAction != null) {
                    Runnable action = BackupProgressModal.this.confirmAction;
                    BackupProgressModal.this.confirmAction = null;
                    BackupProgressModal.this.confirmMode = false;
                    action.run();
                    return;
                }
                if (BackupProgressModal.this.listener != null) {
                    BackupProgressModal.this.listener.onPrimary();
                }
            }
        });
        LinearLayout.LayoutParams primaryParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        primaryParams.topMargin = dp(12.0f);
        body.addView(this.primaryBtn, primaryParams);

        // Pie
        View footerDivider = new View(this.context);
        footerDivider.setBackgroundColor(this.modalBorder);
        box.addView(footerDivider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1.0f)));

        LinearLayout footer = new LinearLayout(this.context);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        footer.setBackgroundColor(0x26000000);
        footer.setPadding(dp(10.0f), dp(8.0f), dp(10.0f), dp(8.0f));
        box.addView(footer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        this.footerBtn = new LinearLayout(this.context);
        this.footerBtn.setOrientation(LinearLayout.HORIZONTAL);
        this.footerBtn.setGravity(Gravity.CENTER);
        this.footerBtn.setMinimumHeight(dp(36.0f));
        this.footerBtn.setPadding(dp(14.0f), 0, dp(14.0f), 0);
        this.footerBtn.setClickable(true);
        this.footerBtn.setFocusable(true);
        this.footerBtn.setContentDescription("cancelar_respaldo");
        final GradientDrawable footerNormal = Ui.stroke(this.context, this.footerBtnBg, this.modalBorder, 9.0f, 1.0f);
        final GradientDrawable footerPressed = Ui.stroke(this.context, this.footerBtnPress, this.modalBorder, 9.0f, 1.0f);
        this.footerBtn.setBackground(footerNormal);
        this.footerBtn.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    v.setBackground(footerPressed);
                    v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(80).start();
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    v.setBackground(footerNormal);
                    v.animate().scaleX(1f).scaleY(1f).setDuration(80).start();
                }
                return false;
            }
        });
        this.footerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (BackupProgressModal.this.running) {
                    return;
                }
                dismiss();
            }
        });
        this.footerIcon = icon("\uf00d", 12.8f, this.textMain);
        this.footerBtn.addView(this.footerIcon, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        this.footerLabel = text("Cerrar", 12.8f, this.textMain, true);
        LinearLayout.LayoutParams footerLabelParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footerLabelParams.leftMargin = dp(6.0f);
        this.footerBtn.addView(this.footerLabel, footerLabelParams);
        footer.addView(this.footerBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(root);
    }

    private void setCardDone(boolean done) {
        this.cardIconDrawable.setColor(done ? this.cardIconDoneBg : this.cardIconAccentBg);
        this.cardIcon.setTextColor(done ? this.successBright : this.accent);
        this.percentText.setTextColor(done ? this.successBright : this.accent);
    }

    /** Indica si el respaldo se guardará comprimido en gzip (.json.gz). */
    public boolean isCompressed() {
        return this.compressed;
    }

    private void updateCompressUi() {
        if (this.compressRow == null || this.compressCheck == null) {
            return;
        }
        if (this.compressed) {
            this.compressCheck.setText("\uf00c");
            this.compressCheck.setTextColor(Color.WHITE);
            this.compressCheck.setBackground(Ui.bg(this.context, this.accent, 6.0f));
        } else {
            this.compressCheck.setText("");
            this.compressCheck.setTextColor(this.textMuted);
            this.compressCheck.setBackground(Ui.stroke(this.context, Color.TRANSPARENT, this.textMuted, 6.0f, 1.5f));
        }
        if (this.compressHint != null) {
            this.compressHint.setText(this.compressed
                    ? "Archivo .json.gz más pequeño"
                    : "Archivo .json sin comprimir");
        }
        this.compressRow.setSelected(this.compressed);
    }

    private void setCompressEnabled(boolean enabled) {
        if (this.compressRow == null) {
            return;
        }
        this.compressRow.setEnabled(enabled);
        this.compressRow.setClickable(enabled);
        this.compressRow.setFocusable(enabled);
        this.compressRow.setAlpha(enabled ? 1f : 0.55f);
    }

    private void updateEncryptUi() {
        if (this.encryptRow == null || this.encryptCheck == null) {
            return;
        }
        if (this.encrypted) {
            this.encryptCheck.setText("\uf023");
            this.encryptCheck.setTextColor(Color.WHITE);
            this.encryptCheck.setBackground(Ui.bg(this.context, this.accent, 6.0f));
        } else {
            this.encryptCheck.setText("");
            this.encryptCheck.setTextColor(this.textMuted);
            this.encryptCheck.setBackground(Ui.stroke(this.context, Color.TRANSPARENT, this.textMuted, 6.0f, 1.5f));
        }
        if (this.encryptHint != null) {
            this.encryptHint.setText(this.encrypted
                    ? "Se pedirá contraseña al restaurar"
                    : "Sin cifrado (más rápido)");
        }
        this.encryptRow.setSelected(this.encrypted);
    }

    private void setEncryptEnabled(boolean enabled) {
        if (this.encryptRow == null) {
            return;
        }
        this.encryptRow.setEnabled(enabled);
        this.encryptRow.setClickable(enabled);
        this.encryptRow.setFocusable(enabled);
        this.encryptRow.setAlpha(enabled ? 1f : 0.55f);
    }

    /** Indica si el respaldo se guardará cifrado con contraseña. */
    public boolean isBackupEncrypted() {
        return this.encrypted;
    }

    private void setButton(String glyph, String label, boolean enabled, boolean spinning) {
        this.primaryIcon.setText(glyph);
        this.primaryLabel.setText(label);
        this.primaryBtn.setEnabled(enabled);
        this.primaryBtn.setClickable(enabled);
        this.primaryBtn.setAlpha(enabled ? 1f : 0.6f);
        this.primaryBtn.setElevation(enabled ? dp(4.0f) : 0f);
        stopButtonSpin();
        if (spinning) {
            startButtonSpin();
        }
    }

    private void startCardSpin() {
        this.cardSpin = ObjectAnimator.ofFloat(this.cardIcon, "rotation", 0f, 360f);
        this.cardSpin.setDuration(900);
        this.cardSpin.setRepeatCount(ObjectAnimator.INFINITE);
        this.cardSpin.setInterpolator(new LinearInterpolator());
        this.cardSpin.start();
    }

    private void startButtonSpin() {
        this.primaryIcon.setRotation(0f);
        this.buttonSpin = ObjectAnimator.ofFloat(this.primaryIcon, "rotation", 0f, 360f);
        this.buttonSpin.setDuration(900);
        this.buttonSpin.setRepeatCount(ObjectAnimator.INFINITE);
        this.buttonSpin.setInterpolator(new LinearInterpolator());
        this.buttonSpin.start();
    }

    private void stopButtonSpin() {
        if (this.buttonSpin != null) {
            this.buttonSpin.cancel();
            this.buttonSpin = null;
        }
        this.primaryIcon.setRotation(0f);
    }

    private void stopSpinners() {
        if (this.cardSpin != null) {
            this.cardSpin.cancel();
            this.cardSpin = null;
        }
        this.cardIcon.setRotation(0f);
        stopButtonSpin();
    }

    /** Estado inicial: listo para respaldar o restaurar. */
    public void setReady() {
        this.running = false;
        this.confirmMode = false;
        this.confirmAction = null;
        stopSpinners();
        this.progressFill.setShimmer(false);
        this.progressFill.setProgress(0);
        this.percentText.setText("0%");
        setCardDone(false);
        this.cardIcon.setText(this.restore ? "\uf0ee" : "\uf1c0");
        this.statusTitle.setText(this.restore ? "Listo para restaurar" : "Listo para respaldar");
        this.statusSubtitle.setText(this.restore
                ? "Ningún archivo seleccionado"
                : "Pulsa el botón para iniciar el proceso");
        this.doneBanner.setVisibility(View.GONE);
        setButton(this.restore ? "\uf0ed" : "\uf0ee",
                this.restore ? "Seleccionar ubicación" : "Seleccionar Ubicación", true, false);
        setCompressEnabled(true);
        setEncryptEnabled(true);
        this.closeIcon.setEnabled(true);
        this.closeIcon.setAlpha(1f);
    }

    /** Paso previo a restaurar: confirmación dentro del mismo modal. */
    public void showConfirm(String title, String subtitle, String buttonLabel, Runnable action) {
        this.running = false;
        this.confirmMode = true;
        this.confirmAction = action;
        stopSpinners();
        this.progressFill.setShimmer(false);
        this.progressFill.setProgress(0);
        this.percentText.setText("0%");
        setCardDone(false);
        this.cardIcon.setText(this.restore ? "\uf0ee" : "\uf1c0");
        this.statusTitle.setText(title);
        this.statusSubtitle.setText(subtitle);
        this.doneBanner.setVisibility(View.GONE);
        setButton("\uf0ed", buttonLabel, true, false);
        setCompressEnabled(false);
        setEncryptEnabled(false);
        this.closeIcon.setEnabled(true);
        this.closeIcon.setAlpha(1f);
    }

    /** El proceso real empezó: barra en 0%, spinner y botón deshabilitado. */
    public void setWorking() {
        if (!isShowing()) {
            return;
        }
        this.running = true;
        this.confirmMode = false;
        this.confirmAction = null;
        stopSpinners();
        this.progressFill.setProgress(0);
        this.progressFill.setShimmer(true);
        this.percentText.setText("0%");
        setCardDone(false);
        this.cardIcon.setText("\uf110");
        startCardSpin();
        this.statusTitle.setText(this.restore ? "Restaurando..." : "Respaldando...");
        this.statusSubtitle.setText("No cierres esta ventana");
        this.doneBanner.setVisibility(View.GONE);
        setButton("\uf110", this.restore ? "Restaurando..." : "Respaldando...", false, true);
        setCompressEnabled(false);
        setEncryptEnabled(false);
        this.closeIcon.setAlpha(0.5f);
    }

    /** Avance real del proceso (0 a 100). */
    public void setProgress(int percent) {
        if (!isShowing() || !this.running) {
            return;
        }
        int value = Math.max(0, Math.min(100, percent));
        this.percentText.setText(value + "%");
        this.progressFill.setProgress(value);
    }

    /** Proceso terminado: barra al 100%, estado verde y botón para repetir. */
    public void setDone() {
        if (!isShowing()) {
            return;
        }
        this.running = false;
        this.confirmMode = false;
        this.confirmAction = null;
        stopSpinners();
        this.progressFill.setProgress(100);
        this.progressFill.setShimmer(false);
        this.percentText.setText("100%");
        setCardDone(true);
        this.cardIcon.setText("\uf058");
        this.statusTitle.setText(this.restore ? "Datos restaurados" : "Respaldo completado");
        this.statusSubtitle.setText(this.restore
                ? "Base de datos actualizada"
                : (this.compressed ? "Archivo .json.gz guardado" : "Archivo .json guardado"));
        this.bannerText.setText(this.restore
                ? "Restauración terminada correctamente"
                : "Proceso terminado correctamente");
        this.doneBanner.setVisibility(View.VISIBLE);
        setButton("\uf2f9", this.restore ? "Restaurar de nuevo" : "Respaldar de nuevo", true, false);
        setCompressEnabled(true);
        setEncryptEnabled(true);
        this.closeIcon.setAlpha(1f);
    }

    /** Error durante el proceso: se muestra el motivo y se permite reintentar. */
    public void setError(String message) {
        if (!isShowing()) {
            return;
        }
        this.running = false;
        this.confirmMode = false;
        this.confirmAction = null;
        stopSpinners();
        this.progressFill.setShimmer(false);
        setCardDone(false);
        this.cardIcon.setText("\uf071");
        this.statusTitle.setText(this.restore ? "No se pudo restaurar" : "No se pudo respaldar");
        this.statusSubtitle.setText(message == null || message.trim().isEmpty()
                ? "Ocurrió un error inesperado"
                : message);
        this.doneBanner.setVisibility(View.GONE);
        setButton("\uf2f9", "Reintentar", true, false);
        setCompressEnabled(true);
        setEncryptEnabled(true);
        this.closeIcon.setAlpha(1f);
    }

    /** Barra con degradado rojo -> ámbar -> amarillo -> verde y brillo animado. */
    private static class ProgressFillView extends View {
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint shinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Path pill = new Path();
        private final int trackColor;
        private LinearGradient fillShader;
        private int shaderWidth = -1;
        private float target;
        private float shown;
        private ValueAnimator progressAnimator;
        private ValueAnimator shimmerAnimator;
        private boolean shimmer;
        private float shimmerT;

        ProgressFillView(Context context, int trackColor) {
            super(context);
            this.trackColor = trackColor;
            this.trackPaint.setColor(trackColor);
        }

        void setProgress(int percent) {
            float value = Math.max(0f, Math.min(1f, percent / 100f));
            this.target = value;
            if (this.progressAnimator != null) {
                this.progressAnimator.cancel();
            }
            this.progressAnimator = ValueAnimator.ofFloat(this.shown, value);
            this.progressAnimator.setDuration(250);
            this.progressAnimator.setInterpolator(new LinearInterpolator());
            this.progressAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    ProgressFillView.this.shown = (float) animation.getAnimatedValue();
                    ProgressFillView.this.invalidate();
                }
            });
            this.progressAnimator.start();
        }

        void setShimmer(boolean enabled) {
            if (this.shimmer == enabled) {
                return;
            }
            this.shimmer = enabled;
            if (enabled) {
                this.shimmerAnimator = ValueAnimator.ofFloat(0f, 1f);
                this.shimmerAnimator.setDuration(1400);
                this.shimmerAnimator.setRepeatCount(ValueAnimator.INFINITE);
                this.shimmerAnimator.setInterpolator(new LinearInterpolator());
                this.shimmerAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override
                    public void onAnimationUpdate(ValueAnimator animation) {
                        ProgressFillView.this.shimmerT = (float) animation.getAnimatedValue();
                        ProgressFillView.this.invalidate();
                    }
                });
                this.shimmerAnimator.start();
            } else {
                if (this.shimmerAnimator != null) {
                    this.shimmerAnimator.cancel();
                    this.shimmerAnimator = null;
                }
                this.shimmerT = 0f;
                invalidate();
            }
        }

        void release() {
            if (this.progressAnimator != null) {
                this.progressAnimator.cancel();
                this.progressAnimator = null;
            }
            setShimmer(false);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float radius = h / 2f;
            this.rect.set(0f, 0f, w, h);
            canvas.drawRoundRect(this.rect, radius, radius, this.trackPaint);
            float fillWidth = w * this.shown;
            if (fillWidth <= 0f) {
                return;
            }
            if (this.fillShader == null || this.shaderWidth != w) {
                this.fillShader = new LinearGradient(0f, 0f, w, 0f,
                        new int[]{0xFFEF4444, 0xFFF59E0B, 0xFFEAB308, 0xFF22C55E},
                        new float[]{0f, 0.35f, 0.60f, 1f}, Shader.TileMode.CLAMP);
                this.shaderWidth = w;
            }
            this.fillPaint.setShader(this.fillShader);
            canvas.save();
            this.pill.reset();
            this.rect.set(0f, 0f, fillWidth, h);
            this.pill.addRoundRect(this.rect, radius, radius, Path.Direction.CW);
            canvas.clipPath(this.pill);
            canvas.drawRect(this.rect, this.fillPaint);
            if (this.shimmer && this.target > 0f) {
                float offset = -fillWidth + this.shimmerT * (2f * fillWidth);
                LinearGradient shine = new LinearGradient(offset, 0f, offset + fillWidth, 0f,
                        new int[]{0x00FFFFFF, 0x40FFFFFF, 0x00FFFFFF},
                        new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
                this.shinePaint.setShader(shine);
                canvas.drawRect(this.rect, this.shinePaint);
            }
            canvas.restore();
        }
    }
}
