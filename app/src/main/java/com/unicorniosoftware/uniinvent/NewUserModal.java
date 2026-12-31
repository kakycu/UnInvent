package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

public final class NewUserModal extends Dialog {
    public interface OnSaveListener {
        void onSave(NewUserModal modal, String name, String pin, String pin2, int roleIndex);
    }

    private final Activity host;
    private final List<UserStore.UserType> types;
    private final OnSaveListener listener;

    private int roleIndex = 0;
    private EditText nameInput;
    private EditText pinInput;
    private EditText pin2Input;
    private TextView roleText;

    private FrameLayout rootView;
    private View windowBox;
    private BoundedScrollView bodyScroll;
    private int imeInsetBottom;

    // Fixed colors from the HTML design.
    private static final int SCRIM = 0xB8000000;
    private static final int MODAL_BG = 0xFF1E2029;
    private static final int MODAL_BORDER = 0xFF2E3140;
    private static final int HEADER_BG = 0xFF252836;
    private static final int TEXT_MAIN = 0xFFFFFFFF;
    private static final int TEXT_MUTED = 0xFFB0B4C4;
    private static final int LABEL = 0xFFF59E0B;
    private static final int INPUT_BG = 0xFF262936;
    private static final int INPUT_BORDER = 0xFF333748;
    private static final int INPUT_FOCUS = 0xFF22C55E;
    private static final int SAVE_BG = 0xFF16A34A;
    private static final int SAVE_BG_PRESSED = 0xFF15803D;
    private static final int CLOSE_BG = 0x0FFFFFFF;
    private static final int CLOSE_HOVER = 0xFFDC2626;
    private static final int FOOTER_BG = 0xFF1B1D26;
    private static final int BTN_CANCEL_BG = 0xFF282B3A;
    private static final int BTN_CANCEL_BORDER = 0xFF3A3E52;
    private static final int ICON_PURPLE_START = 0xFF7C3AED;
    private static final int ICON_PURPLE_END = 0xFF6D28D9;

    private NewUserModal(Activity host, List<UserStore.UserType> types, OnSaveListener listener) {
        super(host);
        this.host = host;
        this.types = types;
        this.listener = listener;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        build();
    }

    public static void show(Activity activity, List<UserStore.UserType> types, OnSaveListener listener) {
        if (activity == null || activity.isFinishing()) return;
        if (types == null || types.isEmpty()) return;
        new NewUserModal(activity, types, listener).show();
    }

    private int dp(float v) {
        return Ui.dp(getContext(), v);
    }

    private void build() {
        Context context = getContext();
        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(SCRIM);
        root.setPadding(dp(14), dp(14), dp(14), dp(14));
        root.setClickable(true);
        root.setOnClickListener(v -> dismiss());
        rootView = root;

        int screenW = context.getResources().getDisplayMetrics().widthPixels;
        int boxW = Math.min(screenW - dp(28), dp(400));

        LinearLayout box = new LinearLayout(context);
        windowBox = box;
        box.setOrientation(LinearLayout.VERTICAL);
        box.setClickable(true);
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setColor(MODAL_BG);
        boxBg.setCornerRadius(dp(18));
        boxBg.setStroke(dp(1), MODAL_BORDER);
        box.setBackground(boxBg);
        box.setClipToOutline(true);
        box.setElevation(dp(20));

        FrameLayout.LayoutParams boxLp = new FrameLayout.LayoutParams(boxW, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        root.addView(box, boxLp);

        box.addView(buildHeader(context), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        View headerLine = new View(context);
        headerLine.setBackgroundColor(MODAL_BORDER);
        box.addView(headerLine, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(14), dp(16), dp(6));
        LinearLayout f1 = field(context, "Nombre y Apellidos", input(context, "Nombre y apellidos del usuario", false));
        body.addView(f1);
        LinearLayout f2 = field(context, "PIN (6 dígitos)", inputPin(context, "PIN"));
        LinearLayout.LayoutParams f2p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        f2p.topMargin = dp(12);
        body.addView(f2, f2p);
        LinearLayout f3 = field(context, "Repite el PIN", inputPin(context, "Repite el PIN"));
        LinearLayout.LayoutParams f3p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        f3p.topMargin = dp(12);
        body.addView(f3, f3p);
        View f4 = roleField(context);
        LinearLayout.LayoutParams f4p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        f4p.topMargin = dp(12);
        body.addView(f4, f4p);
        int screenHeight = context.getResources().getDisplayMetrics().heightPixels;
        int initialMaxBody = Math.max(dp(120), screenHeight - dp(214));
        BoundedScrollView bodyScrollView = new BoundedScrollView(context, initialMaxBody);
        bodyScrollView.setVerticalScrollBarEnabled(false);
        bodyScrollView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        bodyScrollView.setFillViewport(false);
        bodyScrollView.setClipToPadding(false);
        bodyScroll = bodyScrollView;
        bodyScrollView.addView(body, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(bodyScrollView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Save button
        LinearLayout save = new LinearLayout(context);
        save.setOrientation(LinearLayout.HORIZONTAL);
        save.setGravity(Gravity.CENTER);
        save.setMinimumHeight(dp(48));
        save.setClickable(true);
        save.setFocusable(true);
        save.setContentDescription("Guardar usuario");
        GradientDrawable saveBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{SAVE_BG, SAVE_BG});
        saveBg.setCornerRadius(dp(12));
        save.setBackground(saveBg);
        save.setElevation(dp(4));
        TextView saveIcon = faIcon(context, "\uf0c7", Color.WHITE, 15);
        save.addView(saveIcon, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView saveText = new TextView(context);
        saveText.setText("Guardar usuario");
        saveText.setTextColor(Color.WHITE);
        saveText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        saveText.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        saveText.setSingleLine(true);
        saveText.setIncludeFontPadding(false);
        LinearLayout.LayoutParams saveTextLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveTextLp.leftMargin = dp(8);
        save.addView(saveText, saveTextLp);
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveLp.leftMargin = dp(16);
        saveLp.rightMargin = dp(16);
        saveLp.topMargin = dp(4);
        saveLp.bottomMargin = dp(12);
        save.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSave(NewUserModal.this,
                        nameInput.getText().toString(),
                        pinInput.getText().toString(),
                        pin2Input.getText().toString(),
                        roleIndex);
            }
        });
        box.addView(save, saveLp);

        // Footer cancel
        View footerLine = new View(context);
        footerLine.setBackgroundColor(MODAL_BORDER);
        box.addView(footerLine, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

        LinearLayout footer = new LinearLayout(context);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        footer.setBackgroundColor(FOOTER_BG);
        footer.setPadding(dp(16), dp(10), dp(16), dp(14));
        LinearLayout cancel = new LinearLayout(context);
        cancel.setOrientation(LinearLayout.HORIZONTAL);
        cancel.setGravity(Gravity.CENTER);
        cancel.setMinimumHeight(dp(40));
        cancel.setPadding(dp(18), 0, dp(18), 0);
        cancel.setClickable(true);
        cancel.setFocusable(true);
        cancel.setContentDescription("Cancelar");
        GradientDrawable cancelBg = new GradientDrawable();
        cancelBg.setColor(BTN_CANCEL_BG);
        cancelBg.setCornerRadius(dp(10));
        cancelBg.setStroke(dp(1), BTN_CANCEL_BORDER);
        cancel.setBackground(cancelBg);
        TextView cancelIcon = faIcon(context, "\uf00d", TEXT_MAIN, 13.5f);
        cancel.addView(cancelIcon, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView cancelText = new TextView(context);
        cancelText.setText("Cancelar");
        cancelText.setTextColor(TEXT_MAIN);
        cancelText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        cancelText.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        cancelText.setSingleLine(true);
        cancelText.setIncludeFontPadding(false);
        LinearLayout.LayoutParams cancelTextLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cancelTextLp.leftMargin = dp(6);
        cancel.addView(cancelText, cancelTextLp);
        cancel.setOnClickListener(v -> dismiss());
        footer.addView(cancel, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(footer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(root);
    }

    private View buildHeader(Context context) {
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(12), dp(16), dp(12));
        header.setBackgroundColor(HEADER_BG);

        LinearLayout left = new LinearLayout(context);
        left.setOrientation(LinearLayout.HORIZONTAL);
        left.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // icon box
        TextView icon = new TextView(context);
        icon.setText("\uf234");
        icon.setTypeface(Ui.fa(context));
        icon.setTextColor(Color.WHITE);
        icon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        icon.setGravity(Gravity.CENTER);
        icon.setIncludeFontPadding(false);
        GradientDrawable iconBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{ICON_PURPLE_START, ICON_PURPLE_END});
        iconBg.setCornerRadius(dp(8));
        icon.setBackground(iconBg);
        left.addView(icon, new LinearLayout.LayoutParams(dp(32), dp(32)));

        TextView title = new TextView(context);
        title.setText("Nuevo usuario");
        title.setTextColor(TEXT_MAIN);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        title.setSingleLine(true);
        title.setIncludeFontPadding(false);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.leftMargin = dp(10);
        left.addView(title, titleLp);

        final TextView close = new TextView(context);
        close.setText("\uf00d");
        close.setTypeface(Ui.fa(context));
        close.setTextColor(TEXT_MUTED);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        close.setGravity(Gravity.CENTER);
        close.setIncludeFontPadding(false);
        close.setClickable(true);
        close.setFocusable(true);
        close.setContentDescription("Cerrar");
        GradientDrawable closeBg = new GradientDrawable();
        closeBg.setColor(CLOSE_BG);
        closeBg.setCornerRadius(dp(10));
        close.setBackground(closeBg);
        close.setOnClickListener(v -> dismiss());
        header.addView(close, new LinearLayout.LayoutParams(dp(36), dp(36)));
        return header;
    }

    private LinearLayout field(Context context, String labelText, View input) {
        LinearLayout f = new LinearLayout(context);
        f.setOrientation(LinearLayout.VERTICAL);
        f.setPadding(0, 0, 0, 0);
        TextView label = new TextView(context);
        label.setText(labelText);
        label.setTextColor(LABEL);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        label.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        label.setIncludeFontPadding(false);
        f.addView(label, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inputLp.topMargin = dp(5);
        f.addView(input, inputLp);
        LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fLp.topMargin = dp(0);
        // spacing handled by parent gap via margins on fields
        f.setTag(labelText);
        return f;
    }

    private EditText input(Context context, String hint, boolean password) {
        EditText e = new EditText(context);
        e.setSingleLine(true);
        e.setHint(hint);
        e.setHintTextColor(TEXT_MUTED);
        e.setTextColor(TEXT_MAIN);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        e.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        e.setMinHeight(dp(46));
        e.setIncludeFontPadding(false);
        e.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        e.setPadding(dp(14), 0, dp(14), 0);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(INPUT_BG);
        bg.setCornerRadius(dp(10));
        bg.setStroke(dp(1), INPUT_BORDER);
        e.setBackground(bg);
        e.setOnFocusChangeListener((v, hasFocus) -> {
            bg.setStroke(dp(1), hasFocus ? INPUT_FOCUS : INPUT_BORDER);
            if (hasFocus) {
                bg.setColor(0xFF222531);
            } else {
                bg.setColor(INPUT_BG);
            }
        });
        if (password) {
            e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
            e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(6)});
        } else {
            e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        }
        if (hint.startsWith("Nombre")) {
            nameInput = e;
        }
        return e;
    }

    private View inputPin(Context context, String hint) {
        EditText e = input(context, hint, true);
        if (hint.startsWith("PIN")) {
            pinInput = e;
        } else {
            pin2Input = e;
        }
        // toggle de ojito para mostrar/ocultar PIN
        FrameLayout wrapper = new FrameLayout(context);
        wrapper.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        e.setPadding(dp(14), 0, dp(40), 0);
        wrapper.addView(e, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView eye = new TextView(context);
        eye.setText("\uf070");
        eye.setTypeface(Ui.fa(context));
        eye.setTextColor(TEXT_MUTED);
        eye.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        eye.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams eyeLp = new FrameLayout.LayoutParams(dp(36), ViewGroup.LayoutParams.MATCH_PARENT, Gravity.END | Gravity.CENTER_VERTICAL);
        eyeLp.rightMargin = dp(6);
        eye.setLayoutParams(eyeLp);
        eye.setClickable(true);
        eye.setFocusable(true);
        eye.setOnClickListener(v -> {
            boolean hidden = e.getTransformationMethod() instanceof android.text.method.PasswordTransformationMethod;
            if (hidden) {
                e.setTransformationMethod(null);
                e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_NORMAL);
                eye.setText("\uf06e");
            } else {
                e.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());
                e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
                eye.setText("\uf070");
            }
            e.setSelection(e.getText().length());
        });
        wrapper.addView(eye);
        return wrapper;
    }

    private View roleField(Context context) {
        LinearLayout group = new LinearLayout(context);
        group.setOrientation(LinearLayout.VERTICAL);
        TextView label = new TextView(context);
        label.setText("Tipo de usuario");
        label.setTextColor(LABEL);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        label.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        label.setIncludeFontPadding(false);
        group.addView(label, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout wrapper = new LinearLayout(context);
        wrapper.setOrientation(LinearLayout.HORIZONTAL);
        wrapper.setGravity(Gravity.CENTER_VERTICAL);
        wrapper.setMinimumHeight(dp(46));
        wrapper.setPadding(dp(14), 0, dp(14), 0);
        GradientDrawable wBg = new GradientDrawable();
        wBg.setColor(INPUT_BG);
        wBg.setCornerRadius(dp(10));
        wBg.setStroke(dp(1), INPUT_BORDER);
        wrapper.setBackground(wBg);
        wrapper.setClickable(true);
        wrapper.setFocusable(true);

        TextView leftIcon = new TextView(context);
        leftIcon.setText("\uf111"); // circle-user not in FA? use user
        leftIcon.setText("\uf007");
        leftIcon.setTypeface(Ui.fa(context));
        leftIcon.setTextColor(Color.WHITE);
        leftIcon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        leftIcon.setGravity(Gravity.CENTER);
        leftIcon.setIncludeFontPadding(false);
        wrapper.addView(leftIcon, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        roleText = new TextView(context);
        roleText.setText("Rol: " + types.get(0).name);
        roleText.setTextColor(TEXT_MAIN);
        roleText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        roleText.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        roleText.setSingleLine(true);
        roleText.setIncludeFontPadding(false);
        LinearLayout.LayoutParams roleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        roleLp.leftMargin = dp(8);
        wrapper.addView(roleText, roleLp);

        TextView chevron = new TextView(context);
        chevron.setText("\uf078");
        chevron.setTypeface(Ui.fa(context));
        chevron.setTextColor(TEXT_MUTED);
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        chevron.setGravity(Gravity.CENTER);
        chevron.setIncludeFontPadding(false);
        wrapper.addView(chevron, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        wrapper.setOnClickListener(v -> {
            String[] names = new String[types.size()];
            for (int i = 0; i < types.size(); i++) names[i] = types.get(i).name;
            Ui.builder(host).setTitle("Tipo de usuario").setItems(names, (dialog, which) -> {
                roleIndex = which;
                roleText.setText("Rol: " + types.get(which).name);
            }).show();
        });

        LinearLayout.LayoutParams wLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wLp.topMargin = dp(5);
        group.addView(wrapper, wLp);
        LinearLayout.LayoutParams gLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        gLp.topMargin = dp(12);
        // no extra
        return group;
    }

    private static final class BoundedScrollView extends ScrollView {
        private int maxHeight;
        BoundedScrollView(Context context, int maxHeight) {
            super(context);
            this.maxHeight = Math.max(1, maxHeight);
        }
        int getMaxHeight() { return maxHeight; }
        void setMaxHeight(int maxHeight) {
            this.maxHeight = Math.max(1, maxHeight);
            requestLayout();
        }
        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int limit = maxHeight;
            if (android.view.View.MeasureSpec.getMode(heightMeasureSpec) != android.view.View.MeasureSpec.UNSPECIFIED) {
                limit = Math.min(limit, android.view.View.MeasureSpec.getSize(heightMeasureSpec));
            }
            int spec = android.view.View.MeasureSpec.makeMeasureSpec(Math.max(0, limit), android.view.View.MeasureSpec.AT_MOST);
            super.onMeasure(widthMeasureSpec, spec);
        }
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

    @Override
    protected void onStart() {
        super.onStart();
        Window window = getWindow();
        if (window != null) {
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.dimAmount = 0.72f;
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setAttributes(lp);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        if (rootView != null) {
            final View root = rootView;
            root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public android.view.WindowInsets onApplyWindowInsets(View view, android.view.WindowInsets insets) {
                    NewUserModal.this.imeInsetBottom = keyboardInset(insets);
                    NewUserModal.this.fitBodyToVisibleArea();
                    return insets;
                }
            });
            if (window != null) {
                window.getDecorView().post(new Runnable() {
                    @Override
                    public void run() {
                        root.requestApplyInsets();
                        NewUserModal.this.fitBodyToVisibleArea();
                    }
                });
            }
            root.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    NewUserModal.this.fitBodyToVisibleArea();
                }
            });
        }
    }

    @SuppressWarnings("deprecation")
    private static int keyboardInset(android.view.WindowInsets insets) {
        if (insets == null) return 0;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            return insets.getInsets(android.view.WindowInsets.Type.ime()).bottom;
        }
        return insets.getSystemWindowInsetBottom();
    }

    private void fitBodyToVisibleArea() {
        if (rootView == null || windowBox == null || bodyScroll == null) return;
        int rootHeight = rootView.getHeight();
        if (rootHeight <= 0) return;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            android.view.WindowInsets rootInsets = rootView.getRootWindowInsets();
            if (rootInsets != null) imeInsetBottom = keyboardInset(rootInsets);
        }
        int basePadding = dp(16);
        android.graphics.Rect visible = new android.graphics.Rect();
        rootView.getWindowVisibleDisplayFrame(visible);
        int visibleHeight = visible.height();
        int screenHeight = getContext().getResources().getDisplayMetrics().heightPixels;
        int occludedBottom = 0;
        int frameOccluded = visibleHeight > 0 ? rootHeight - visibleHeight : 0;
        if (frameOccluded > dp(100)) occludedBottom = frameOccluded;
        else if (imeInsetBottom > 0 && rootHeight >= screenHeight - dp(120)) occludedBottom = imeInsetBottom;
        int available = Math.max(dp(160), rootHeight - occludedBottom);
        int targetBottomPadding = basePadding + Math.max(0, occludedBottom);
        if (rootView.getPaddingBottom() != targetBottomPadding) rootView.setPadding(basePadding, basePadding, basePadding, targetBottomPadding);
        int chrome = 0;
        if (windowBox instanceof ViewGroup) {
            ViewGroup box = (ViewGroup) windowBox;
            int width = rootView.getWidth();
            if (width <= 0) width = box.getWidth();
            for (int i = 0; i < box.getChildCount(); i++) {
                View child = box.getChildAt(i);
                if (child == bodyScroll) continue;
                int childWidthSpec = android.view.View.MeasureSpec.makeMeasureSpec(Math.max(0, width), android.view.View.MeasureSpec.AT_MOST);
                child.measure(childWidthSpec, android.view.View.MeasureSpec.makeMeasureSpec(0, android.view.View.MeasureSpec.UNSPECIFIED));
                chrome += child.getMeasuredHeight();
            }
        }
        int maxBody = Math.max(1, available - basePadding * 2 - chrome);
        int max = Math.max(dp(80), Math.min(maxBody, screenHeight - dp(200)));
        if (max != bodyScroll.getMaxHeight()) bodyScroll.setMaxHeight(max);
    }
}
