package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Modal nativo de contraseña con estilo Win11 oscuro (sin WebView). */
public class PasswordModal extends Dialog {

    public interface Listener {
        void onAccept(String password);

        void onCancel();
    }

    private static final int MODAL_BG = 0xFF202020;
    private static final int MODAL_BORDER = 0x14FFFFFF;
    private static final int TITLEBAR_BG = 0xFF1C1C1C;
    private static final int TEXT_WHITE = 0xFFFFFFFF;
    private static final int TEXT_MUTED = 0xFFA0A0A0;
    private static final int YELLOW = 0xFFFBBF24;
    private static final int DESC = 0xFFD4D4D4;
    private static final int INPUT_BG = 0xFF2A2A2A;
    private static final int INPUT_BORDER = 0x1FFFFFFF;
    private static final int INPUT_FOCUS_BORDER = 0xFF3B82F6;
    private static final int INPUT_FOCUS_BG = 0xFF2D2D2D;
    private static final int LOCK_COLOR = 0xFF6A6A6A;
    private static final int BTN_CANCEL_BG = 0xFF2D2D2D;
    private static final int BTN_CANCEL_HOVER = 0xFF3A3A3A;
    private static final int BTN_ACCEPT_BG = 0xFF2563EB;
    private static final int BTN_ACCEPT_HOVER = 0xFF1D4ED8;
    private static final int BTN_BORDER = 0x17FFFFFF;
    private static final int DANGER = 0xFFEF4444;

    private final Activity activity;
    private final boolean restore;
    private final Listener listener;

    private LinearLayout windowBox;
    private EditText passwordInput;
    private TextView eyeIcon;
    private TextView inputBorderView;
    private GradientDrawable inputBg;
    private GradientDrawable inputFocusBg;
    private boolean showing = false;
    private boolean passwordVisible = false;

    public PasswordModal(Activity activity, boolean restore, Listener listener) {
        super(activity);
        this.activity = activity;
        this.restore = restore;
        this.listener = listener;

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(false);
        setCanceledOnTouchOutside(false);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        build();
        setOnKeyListener(new OnKeyListener() {
            @Override
            public boolean onKey(android.content.DialogInterface dialog, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                    cancel();
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        Window window = getWindow();
        if (window != null) {
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.width = dp(280.0f);
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            lp.dimAmount = 0.55f;
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setAttributes(lp);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
    }

    @Override
    public void show() {
        super.show();
        if (this.windowBox != null) {
            this.windowBox.setAlpha(0f);
            this.windowBox.setScaleX(0.9f);
            this.windowBox.setScaleY(0.9f);
            this.windowBox.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(200)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
        if (this.passwordInput != null) {
            this.passwordVisible = false;
            this.passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            this.passwordInput.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());
            this.eyeIcon.setText("\uf070");
            this.passwordInput.requestFocus();
        }
    }

    private int dp(float value) {
        return Ui.dp(this.activity, value);
    }

    private TextView faText(String glyph, float sizeSp, int color) {
        TextView tv = new TextView(this.activity);
        tv.setText(glyph);
        tv.setTypeface(Ui.fa(this.activity));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setTextColor(color);
        tv.setGravity(Gravity.CENTER);
        tv.setIncludeFontPadding(false);
        return tv;
    }

    private TextView text(String value, float sizeSp, int color, boolean medium) {
        TextView tv = new TextView(this.activity);
        tv.setText(value);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setTextColor(color);
        tv.setTypeface(Typeface.create(medium ? "sans-serif-medium" : "sans-serif",
                medium ? Typeface.BOLD : Typeface.NORMAL));
        tv.setIncludeFontPadding(false);
        return tv;
    }

    private void build() {
        FrameLayout root = new FrameLayout(this.activity);
        root.setBackgroundColor(Color.TRANSPARENT);
        root.setPadding(dp(0), dp(0), dp(0), dp(0));

        LinearLayout box = new LinearLayout(this.activity);
        box.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setColor(MODAL_BG);
        boxBg.setCornerRadius(dp(10.0f));
        boxBg.setStroke(dp(1.0f), MODAL_BORDER);
        box.setBackground(boxBg);
        box.setClipToOutline(true);
        this.windowBox = box;

        // Titlebar
        LinearLayout titlebar = new LinearLayout(this.activity);
        titlebar.setOrientation(LinearLayout.HORIZONTAL);
        titlebar.setGravity(Gravity.CENTER_VERTICAL);
        titlebar.setBackgroundColor(TITLEBAR_BG);
        titlebar.setPadding(dp(12.0f), dp(8.0f), dp(8.0f), dp(8.0f));
        box.addView(titlebar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout titleInfo = new LinearLayout(this.activity);
        titleInfo.setOrientation(LinearLayout.HORIZONTAL);
        titleInfo.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        titlebar.addView(titleInfo, infoParams);

        TextView shieldIcon = faText("\uf3ed", 11.0f, TEXT_MUTED);
        titleInfo.addView(shieldIcon, new LinearLayout.LayoutParams(dp(16.0f), ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView titleText = text(this.restore ? "Restaurar Datos Cifrados" : "Respaldar Datos Cifrados",
                12.0f, TEXT_WHITE, true);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.leftMargin = dp(6.0f);
        titleInfo.addView(titleText, titleParams);

        // close button
        TextView closeBtn = faText("\uf00d", 12.0f, TEXT_MUTED);
        closeBtn.setClickable(true);
        closeBtn.setFocusable(true);
        closeBtn.setPadding(dp(6.0f), dp(6.0f), dp(6.0f), dp(6.0f));
        closeBtn.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, android.view.MotionEvent event) {
                int action = event.getActionMasked();
                if (action == android.view.MotionEvent.ACTION_DOWN) {
                    v.setBackgroundColor(DANGER);
                    ((TextView) v).setTextColor(TEXT_WHITE);
                } else if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL) {
                    v.setBackgroundColor(Color.TRANSPARENT);
                    ((TextView) v).setTextColor(TEXT_MUTED);
                }
                return false;
            }
        });
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doCancel();
            }
        });
        titlebar.addView(closeBtn, new LinearLayout.LayoutParams(dp(24.0f), dp(24.0f)));

        // titlebar bottom divider
        View titleDivider = new View(this.activity);
        titleDivider.setBackgroundColor(MODAL_BORDER);
        box.addView(titleDivider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1.0f)));

        // body
        LinearLayout body = new LinearLayout(this.activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16.0f), dp(14.0f), dp(16.0f), dp(16.0f));
        box.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // subtitle
        LinearLayout subtitleRow = new LinearLayout(this.activity);
        subtitleRow.setOrientation(LinearLayout.HORIZONTAL);
        subtitleRow.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subtitleRowParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleRowParams.bottomMargin = dp(2.0f);
        body.addView(subtitleRow, subtitleRowParams);

        TextView warnIcon = faText("\uf071", 11.0f, YELLOW);
        subtitleRow.addView(warnIcon, new LinearLayout.LayoutParams(dp(14.0f), ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView subtitleText = text("Contraseña Requerida", 11.5f, YELLOW, true);
        LinearLayout.LayoutParams subtitleTextParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleTextParams.leftMargin = dp(5.0f);
        subtitleRow.addView(subtitleText, subtitleTextParams);

        // desc text
        TextView descText = text(this.restore
                ? "Este Respaldo está cifrado, Introduce la contraseña proporcionada"
                : "Ha Seleccionado Cifrar Respaldo. Introduce la contraseña que proporcionarás.",
                11.5f, DESC, false);
        descText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        descParams.bottomMargin = dp(12.0f);
        body.addView(descText, descParams);

        // password field
        FrameLayout fieldWrap = new FrameLayout(this.activity);
        LinearLayout.LayoutParams fieldWrapParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fieldWrapParams.bottomMargin = dp(14.0f);
        body.addView(fieldWrap, fieldWrapParams);

        this.inputBg = new GradientDrawable();
        this.inputBg.setColor(INPUT_BG);
        this.inputBg.setCornerRadius(dp(6.0f));
        this.inputBg.setStroke(dp(1.0f), INPUT_BORDER);

        this.inputFocusBg = new GradientDrawable();
        this.inputFocusBg.setColor(INPUT_FOCUS_BG);
        this.inputFocusBg.setCornerRadius(dp(6.0f));
        this.inputFocusBg.setStroke(dp(1.0f), INPUT_FOCUS_BORDER);

        this.passwordInput = new EditText(this.activity);
        this.passwordInput.setHint("Contraseña");
        this.passwordInput.setHintTextColor(LOCK_COLOR);
        this.passwordInput.setTextColor(TEXT_WHITE);
        this.passwordInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        this.passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        this.passwordInput.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());
        this.passwordInput.setBackground(this.inputBg);
        this.passwordInput.setPadding(dp(32.0f), dp(8.0f), dp(34.0f), dp(8.0f));
        this.passwordInput.setMaxLines(1);
        this.passwordInput.setHorizontallyScrolling(true);
        this.passwordInput.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                v.setBackground(hasFocus ? PasswordModal.this.inputFocusBg : PasswordModal.this.inputBg);
            }
        });
        FrameLayout.LayoutParams inputParams = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fieldWrap.addView(this.passwordInput, inputParams);

        // lock icon (left)
        TextView lockIcon = faText("\uf023", 12.0f, LOCK_COLOR);
        FrameLayout.LayoutParams lockParams = new FrameLayout.LayoutParams(dp(16.0f), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.LEFT | Gravity.CENTER_VERTICAL);
        lockParams.leftMargin = dp(10.0f);
        fieldWrap.addView(lockIcon, lockParams);

        // eye button (right)
        this.eyeIcon = faText("\uf070", 13.0f, TEXT_MUTED);
        TextView eyeBtn = this.eyeIcon;
        eyeBtn.setClickable(true);
        eyeBtn.setFocusable(true);
        eyeBtn.setPadding(dp(4.0f), dp(4.0f), dp(4.0f), dp(4.0f));
        eyeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleEye();
            }
        });
        FrameLayout.LayoutParams eyeParams = new FrameLayout.LayoutParams(dp(28.0f), dp(28.0f), Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        eyeParams.rightMargin = dp(4.0f);
        fieldWrap.addView(eyeBtn, eyeParams);

        // button row
        LinearLayout btnRow = new LinearLayout(this.activity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams btnRowParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        body.addView(btnRow, btnRowParams);

        // cancel button
        LinearLayout cancelBtn = new LinearLayout(this.activity);
        cancelBtn.setOrientation(LinearLayout.HORIZONTAL);
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setPadding(dp(10.0f), dp(7.0f), dp(10.0f), dp(7.0f));
        GradientDrawable cancelBg = new GradientDrawable();
        cancelBg.setColor(BTN_CANCEL_BG);
        cancelBg.setCornerRadius(dp(6.0f));
        cancelBg.setStroke(dp(1.0f), BTN_BORDER);
        cancelBtn.setBackground(cancelBg);
        cancelBtn.setClickable(true);
        cancelBtn.setFocusable(true);
        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doCancel();
            }
        });
        TextView cancelIcon = faText("\uf00d", 11.0f, TEXT_WHITE);
        cancelBtn.addView(cancelIcon, new LinearLayout.LayoutParams(dp(12.0f), ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView cancelLabel = text("Cancelar", 12.5f, TEXT_WHITE, false);
        LinearLayout.LayoutParams cancelLabelParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cancelLabelParams.leftMargin = dp(5.0f);
        cancelBtn.addView(cancelLabel, cancelLabelParams);

        // accept button
        LinearLayout acceptBtn = new LinearLayout(this.activity);
        acceptBtn.setOrientation(LinearLayout.HORIZONTAL);
        acceptBtn.setGravity(Gravity.CENTER);
        acceptBtn.setPadding(dp(10.0f), dp(7.0f), dp(10.0f), dp(7.0f));
        GradientDrawable acceptBg = new GradientDrawable();
        acceptBg.setColor(BTN_ACCEPT_BG);
        acceptBg.setCornerRadius(dp(6.0f));
        acceptBg.setStroke(dp(1.0f), BTN_BORDER);
        acceptBtn.setBackground(acceptBg);
        acceptBtn.setClickable(true);
        acceptBtn.setFocusable(true);
        acceptBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                accept();
            }
        });
        TextView acceptIcon = faText("\uf00c", 11.0f, TEXT_WHITE);
        acceptBtn.addView(acceptIcon, new LinearLayout.LayoutParams(dp(12.0f), ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView acceptLabel = text("Aceptar", 12.5f, TEXT_WHITE, false);
        LinearLayout.LayoutParams acceptLabelParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        acceptLabelParams.leftMargin = dp(5.0f);
        acceptBtn.addView(acceptLabel, acceptLabelParams);

        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        cancelParams.rightMargin = dp(8.0f);
        btnRow.addView(cancelBtn, cancelParams);
        LinearLayout.LayoutParams acceptParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        btnRow.addView(acceptBtn, acceptParams);

        // enter key handling
        this.passwordInput.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_UP) {
                    accept();
                    return true;
                }
                return false;
            }
        });

        root.addView(box, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        setContentView(root);
    }

    private void toggleEye() {
        this.passwordVisible = !this.passwordVisible;
        if (this.passwordVisible) {
            this.passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            this.passwordInput.setTransformationMethod(null);
            this.eyeIcon.setText("\uf06e");
        } else {
            this.passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            this.passwordInput.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());
            this.eyeIcon.setText("\uf070");
        }
        this.passwordInput.setSelection(this.passwordInput.getText().length());
        this.passwordInput.requestFocus();
    }

    private void accept() {
        String password = this.passwordInput.getText() == null ? "" : this.passwordInput.getText().toString().trim();
        if (password.isEmpty()) {
            this.passwordInput.requestFocus();
            this.passwordInput.setBackground(this.inputBg);
            // flash red border
            GradientDrawable redBg = new GradientDrawable();
            redBg.setColor(INPUT_BG);
            redBg.setCornerRadius(dp(6.0f));
            redBg.setStroke(dp(1.0f), DANGER);
            this.passwordInput.setBackground(redBg);
            this.passwordInput.postDelayed(new Runnable() {
                @Override
                public void run() {
                    PasswordModal.this.passwordInput.setBackground(PasswordModal.this.inputBg);
                }
            }, 1200);
            return;
        }
        if (this.listener != null) {
            this.listener.onAccept(password);
        }
        dismiss();
    }

    private void doCancel() {
        if (this.listener != null) {
            this.listener.onCancel();
        }
        dismiss();
    }

    @Override
    public void onBackPressed() {
        doCancel();
    }
}
