package com.unicorniosoftware.uniinvent;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.MeasureSpec;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Modal nativo para editar un usuario desde la pestana Usuarios.
 * Replica el diseno HTML compacto: cabecera morada, formulario con campos
 * enfocados en morado, filas tactiles de rol/estado, boton Guardar y pie Cancelar.
 */
public final class EditUserModal extends Dialog {
    public interface OnSaveListener {
        void onSave(EditUserModal modal, String name, String pin, String pin2, int roleIndex, boolean active);
    }

    private final Activity host;
    private final OnSaveListener listener;
    private final Palette palette;
    private final String initialName;
    private final String[] roleNames;
    private int roleIndex;
    private boolean active;
    private final boolean allowRoleEdit;

    private FrameLayout rootView;
    private View windowBox;
    private BoundedScrollView bodyScroll;
    private int imeInsetBottom;
    private boolean entranceAnimated;

    private TextView roleIcon;
    private TextView roleText;
    private TextView stateIcon;
    private TextView stateText;
    private LinearLayout roleRow;
    private LinearLayout stateRow;

    private static final class Palette {
        int scrim;
        int modalBg;
        int modalBorder;
        int headerBg;
        int textMain;
        int textMuted;
        int accent;
        int accentSoft;
        int label;
        int inputBg;
        int inputBorder;
        int inputActiveBorder;
        int successStart;
        int successEnd;
        int dangerBg;
        int pressBg;
        int footerBg;
        int btnCloseBg;
        int btnCloseBorder;
        int btnCloseActiveBg;
        int iconStart;
        int iconEnd;
    }

    private EditUserModal(Activity host, String initialName, String[] roleNames,
                          int initialRoleIndex, boolean initialActive, boolean allowRoleEdit, OnSaveListener listener) {
        super(host);
        this.host = host;
        this.listener = listener;
        this.initialName = initialName == null ? "" : initialName;
        this.roleNames = roleNames.clone();
        this.roleIndex = Math.max(0, Math.min(initialRoleIndex, this.roleNames.length - 1));
        this.active = initialActive;
        this.allowRoleEdit = allowRoleEdit;
        this.palette = buildPalette(host);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        build();
    }

    public static void show(Activity activity, String initialName, String[] roleNames,
                            int initialRoleIndex, boolean initialActive, boolean allowRoleEdit, OnSaveListener listener) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        if (roleNames == null || roleNames.length == 0) {
            return;
        }
        new EditUserModal(activity, initialName, roleNames, initialRoleIndex, initialActive, allowRoleEdit, listener).show();
    }

    private static Palette buildPalette(Context context) {
        Palette p = new Palette();
        // El degradado morado del icono de cabecera es igual en ambos temas.
        p.iconStart = 0xFFA855F7;
        p.iconEnd = 0xFF7E22CE;
        // El boton Guardar conserva el verde del diseno en ambos temas.
        p.successStart = 0xFF16A34A;
        p.successEnd = 0xFF15803D;
        p.dangerBg = 0xFFEF4444;
        if (Ui.isDark(context)) {
            p.scrim = 0xB30C0C12;
            p.modalBg = 0xFF16161F;
            p.modalBorder = 0x14FFFFFF;
            p.headerBg = 0x05FFFFFF;
            p.textMain = 0xFFF1F2F6;
            p.textMuted = 0xFF8B8D98;
            p.accent = 0xFFA855F7;
            p.accentSoft = 0x0FA855F7;
            p.label = 0xFFF59E0B;
            p.inputBg = 0x0AFFFFFF;
            p.inputBorder = 0x17FFFFFF;
            p.inputActiveBorder = 0x2EFFFFFF;
            p.pressBg = 0x12FFFFFF;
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
            p.accentSoft = 0x0F9333EA;
            p.label = 0xFFB45309;
            p.inputBg = 0x0A0F172A;
            p.inputBorder = 0x1A0F172A;
            p.inputActiveBorder = 0x2E0F172A;
            p.pressBg = 0x120F172A;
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
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        if (rootView != null) {
            final View root = rootView;
            root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
                    EditUserModal.this.imeInsetBottom = keyboardInset(insets);
                    EditUserModal.this.fitBodyToVisibleArea();
                    return insets;
                }
            });
            Window w = getWindow();
            if (w != null) {
                w.getDecorView().post(new Runnable() {
                    @Override
                    public void run() {
                        root.requestApplyInsets();
                        EditUserModal.this.fitBodyToVisibleArea();
                    }
                });
            }
            root.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    EditUserModal.this.fitBodyToVisibleArea();
                }
            });
        }
        if (windowBox != null && !entranceAnimated) {
            entranceAnimated = true;
            windowBox.post(new Runnable() {
                @Override
                public void run() {
                    if (EditUserModal.this.windowBox == null) {
                        return;
                    }
                    EditUserModal.this.windowBox.animate()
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

    @SuppressWarnings("deprecation")
    private static int keyboardInset(WindowInsets insets) {
        if (insets == null) {
            return 0;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return insets.getInsets(WindowInsets.Type.ime()).bottom;
        }
        return insets.getSystemWindowInsetBottom();
    }

    private void fitBodyToVisibleArea() {
        if (rootView == null || windowBox == null || bodyScroll == null) {
            return;
        }
        int rootHeight = rootView.getHeight();
        if (rootHeight <= 0) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            WindowInsets rootInsets = rootView.getRootWindowInsets();
            if (rootInsets != null) {
                imeInsetBottom = keyboardInset(rootInsets);
            }
        }
        int basePadding = dp(16.0f);
        Rect visible = new Rect();
        rootView.getWindowVisibleDisplayFrame(visible);
        int visibleHeight = visible.height();
        int screenHeight = getContext().getResources().getDisplayMetrics().heightPixels;
        int occludedBottom = 0;
        int frameOccluded = visibleHeight > 0 ? rootHeight - visibleHeight : 0;
        if (frameOccluded > dp(100.0f)) {
            occludedBottom = frameOccluded;
        } else if (imeInsetBottom > 0 && rootHeight >= screenHeight - dp(120.0f)) {
            occludedBottom = imeInsetBottom;
        }
        int available = Math.max(dp(160.0f), rootHeight - occludedBottom);
        int targetBottomPadding = basePadding + Math.max(0, occludedBottom);
        if (rootView.getPaddingBottom() != targetBottomPadding) {
            rootView.setPadding(basePadding, basePadding, basePadding, targetBottomPadding);
        }
        int chrome = 0;
        if (windowBox instanceof ViewGroup) {
            ViewGroup box = (ViewGroup) windowBox;
            int width = rootView.getWidth();
            if (width <= 0) {
                width = box.getWidth();
            }
            for (int i = 0; i < box.getChildCount(); i++) {
                View child = box.getChildAt(i);
                if (child == bodyScroll) {
                    continue;
                }
                int childWidthSpec = MeasureSpec.makeMeasureSpec(Math.max(0, width), MeasureSpec.AT_MOST);
                child.measure(childWidthSpec, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                chrome += child.getMeasuredHeight();
            }
        }
        int maxBody = Math.max(1, available - basePadding * 2 - chrome);
        int max = Math.max(dp(80.0f), Math.min(maxBody, screenHeight - dp(200.0f)));
        if (max != bodyScroll.getMaxHeight()) {
            bodyScroll.setMaxHeight(max);
        }
    }

    private int dp(float value) {
        return Ui.dp(getContext(), value);
    }

    private void build() {
        Context context = getContext();
        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(palette.scrim);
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
        rootView = root;

        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        int boxWidth = Math.min(Math.max(1, screenWidth - rootPadding * 2), dp(360.0f));

        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setClickable(true);
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setColor(palette.modalBg);
        boxBg.setCornerRadius(dp(16.0f));
        boxBg.setStroke(dp(1.0f), palette.modalBorder);
        box.setBackground(boxBg);
        box.setClipToOutline(true);
        box.setElevation(dp(20.0f));
        box.setAlpha(0.0f);
        box.setScaleX(0.96f);
        box.setScaleY(0.96f);
        box.setTranslationY(dp(6.0f));
        windowBox = box;

        root.addView(box, new FrameLayout.LayoutParams(boxWidth, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        box.addView(buildHeader(context), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View headerLine = new View(context);
        headerLine.setBackgroundColor(palette.modalBorder);
        box.addView(headerLine, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1.0f)));

        int screenHeight = context.getResources().getDisplayMetrics().heightPixels;
        int initialMaxBody = Math.max(dp(120.0f), screenHeight - dp(214.0f));
        BoundedScrollView bodyScrollView = new BoundedScrollView(context, initialMaxBody);
        bodyScrollView.setVerticalScrollBarEnabled(false);
        bodyScrollView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        bodyScrollView.setFillViewport(false);
        bodyScrollView.setClipToPadding(false);
        bodyScroll = bodyScrollView;
        bodyScrollView.addView(buildBody(context), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(bodyScrollView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View footerLine = new View(context);
        footerLine.setBackgroundColor(palette.modalBorder);
        box.addView(footerLine, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1.0f)));

        box.addView(buildFooter(context), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(root);
    }

    private View buildHeader(Context context) {
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(12.0f), dp(10.0f), dp(12.0f), dp(10.0f));
        GradientDrawable headerBg = new GradientDrawable();
        headerBg.setColor(palette.headerBg);
        float r = dp(16.0f);
        headerBg.setCornerRadii(new float[]{r, r, r, r, 0.0f, 0.0f, 0.0f, 0.0f});
        header.setBackground(headerBg);

        LinearLayout productInfo = new LinearLayout(context);
        productInfo.setOrientation(LinearLayout.HORIZONTAL);
        productInfo.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(productInfo, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView productIcon = new TextView(context);
        productIcon.setText("\uf044");
        productIcon.setTypeface(Ui.fa(context));
        productIcon.setTextColor(Color.WHITE);
        productIcon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.6f);
        productIcon.setGravity(Gravity.CENTER);
        productIcon.setIncludeFontPadding(false);
        GradientDrawable iconBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{palette.iconStart, palette.iconEnd});
        iconBg.setCornerRadius(dp(8.0f));
        productIcon.setBackground(iconBg);
        productInfo.addView(productIcon, new LinearLayout.LayoutParams(dp(30.0f), dp(30.0f)));

        TextView title = new TextView(context);
        title.setText("Editar usuario");
        title.setTextColor(palette.textMain);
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
        close.setTextColor(palette.textMuted);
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
        new PressFx(close, closeBg, Color.TRANSPARENT, palette.dangerBg,
                Color.TRANSPARENT, Color.TRANSPARENT, 0, 0.94f,
                close, palette.textMuted, Color.WHITE);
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
        body.setPadding(dp(12.0f), dp(12.0f), dp(12.0f), dp(12.0f));

        final EditText nameInput = buildInput(context, "Nombre y apellidos del usuario", initialName, false);
        nameInput.setContentDescription("campo_nombre");
        body.addView(buildField(context, "Nombre y Apellidos", nameInput), fieldLp(0));

        final EditText pinInput = buildInput(context, "PIN", "", true);
        pinInput.setContentDescription("campo_pin");
        body.addView(buildField(context, "Nuevo PIN (déjalo vacío para no cambiar)",
                pinWithEye(context, pinInput)), fieldLp(11));

        final EditText pin2Input = buildInput(context, "Repite el PIN", "", true);
        pin2Input.setContentDescription("campo_pin_repetir");
        body.addView(buildField(context, "Repite el nuevo PIN",
                pinWithEye(context, pin2Input)), fieldLp(11));

        if (allowRoleEdit) {
        LinearLayout typeField = new LinearLayout(context);
        typeField.setOrientation(LinearLayout.VERTICAL);
        typeField.addView(buildLabel(context, "Tipo de usuario"), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        roleRow = buildTouchRow(context, "\uf2bd", "Rol: " + roleNames[roleIndex], new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Ui.builder(host).setTitle("Tipo de usuario").setItems(roleNames, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        roleIndex = which;
                        updateRoleRow();
                    }
                }).show();
            }
        });
        roleIcon = (TextView) roleRow.getChildAt(0);
        roleText = (TextView) roleRow.getChildAt(1);
        LinearLayout.LayoutParams roleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        roleLp.topMargin = dp(5.0f);
        typeField.addView(roleRow, roleLp);

        stateRow = buildTouchRow(context, active ? "\uf205" : "\uf204",
                "Estado: " + (active ? "Activo" : "Inactivo"), new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        active = !active;
                        updateStateRow();
                    }
                });
        stateIcon = (TextView) stateRow.getChildAt(0);
        stateText = (TextView) stateRow.getChildAt(1);
        LinearLayout.LayoutParams stateLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stateLp.topMargin = dp(7.0f);
        typeField.addView(stateRow, stateLp);

        body.addView(typeField, fieldLp(11));
        }

        final LinearLayout save = buildSaveButton(context);
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (listener != null) {
                    listener.onSave(EditUserModal.this,
                            nameInput.getText().toString(),
                            pinInput.getText().toString(),
                            pin2Input.getText().toString(),
                            roleIndex,
                            active);
                }
            }
        });
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveLp.topMargin = dp(13.0f);
        body.addView(save, saveLp);
        return body;
    }

    private LinearLayout.LayoutParams fieldLp(float topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(topDp);
        return lp;
    }

    private TextView buildLabel(Context context, String text) {
        TextView label = new TextView(context);
        label.setText(text);
        label.setTextColor(palette.label);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.52f);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        label.setLetterSpacing(0.01f);
        label.setIncludeFontPadding(false);
        return label;
    }

    private LinearLayout buildField(Context context, String labelText, View input) {
        LinearLayout field = new LinearLayout(context);
        field.setOrientation(LinearLayout.VERTICAL);
        field.addView(buildLabel(context, labelText), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inputLp.topMargin = dp(5.0f);
        field.addView(input, inputLp);
        return field;
    }

    private EditText buildInput(Context context, String hint, String value, boolean pin) {
        EditText input = new EditText(context);
        input.setSingleLine(true);
        if (pin) {
            input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
            input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(6)});
        }
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.76f);
        input.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        input.setTextColor(palette.textMain);
        input.setHintTextColor(palette.textMuted);
        input.setHint(hint);
        input.setText(value == null ? "" : value);
        input.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        input.setMinHeight(dp(42.0f));
        input.setIncludeFontPadding(false);
        input.setHighlightColor(palette.accentSoft);

        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(palette.inputBg);
        inputBg.setCornerRadius(dp(10.0f));
        inputBg.setStroke(dp(1.0f), palette.inputBorder);
        input.setBackground(inputBg);
        input.setPadding(dp(12.0f), 0, dp(12.0f), 0);
        input.setOnFocusChangeListener(new FocusBg(inputBg,
                palette.inputBg, palette.accentSoft,
                palette.inputBorder, palette.accent, dp(1.0f)));
        return input;
    }

    private View pinWithEye(Context context, final EditText input) {
        FrameLayout wrapper = new FrameLayout(context);
        input.setPadding(dp(12.0f), 0, dp(42.0f), 0);
        wrapper.addView(input, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final TextView eye = faIcon(context, "\uf070", palette.textMuted, 14.0f);
        eye.setContentDescription("mostrar_ocultar_pin");
        eye.setClickable(true);
        eye.setFocusable(true);
        eye.setPadding(dp(6.0f), dp(6.0f), dp(6.0f), dp(6.0f));
        FrameLayout.LayoutParams eyeLp = new FrameLayout.LayoutParams(
                dp(40.0f), ViewGroup.LayoutParams.MATCH_PARENT, Gravity.END | Gravity.CENTER_VERTICAL);
        eyeLp.rightMargin = dp(2.0f);
        eye.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean hidden = input.getTransformationMethod()
                        instanceof android.text.method.PasswordTransformationMethod;
                if (hidden) {
                    input.setTransformationMethod(null);
                    input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_NORMAL);
                    eye.setText("\uf06e");
                } else {
                    input.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());
                    input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
                    eye.setText("\uf070");
                }
                input.setSelection(input.getText().length());
            }
        });
        wrapper.addView(eye, eyeLp);
        return wrapper;
    }

    private LinearLayout buildTouchRow(Context context, String glyph, String text, View.OnClickListener click) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        row.setMinimumHeight(dp(44.0f));
        row.setPadding(dp(12.0f), dp(8.0f), dp(12.0f), dp(8.0f));
        row.setClickable(true);
        row.setFocusable(true);
        row.setContentDescription(text);

        GradientDrawable rowBg = new GradientDrawable();
        rowBg.setColor(palette.inputBg);
        rowBg.setCornerRadius(dp(10.0f));
        rowBg.setStroke(dp(1.0f), palette.inputBorder);
        row.setBackground(rowBg);

        TextView icon = new TextView(context);
        icon.setText(glyph);
        icon.setTypeface(Ui.fa(context));
        icon.setTextColor(palette.textMain);
        icon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.4f);
        icon.setGravity(Gravity.CENTER);
        icon.setIncludeFontPadding(false);
        row.addView(icon, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView label = new TextView(context);
        label.setText(text);
        label.setTextColor(palette.textMain);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.76f);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        label.setIncludeFontPadding(false);
        LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        labelLp.leftMargin = dp(9.0f);
        row.addView(label, labelLp);

        new PressFx(row, rowBg, palette.inputBg, palette.pressBg,
                palette.inputBorder, palette.inputActiveBorder, dp(1.0f), 0.985f,
                null, 0, 0);
        row.setOnClickListener(click);
        return row;
    }

    private void updateRoleRow() {
        if (roleIcon != null) {
            roleIcon.setText("\uf2bd");
        }
        String text = "Rol: " + roleNames[roleIndex];
        if (roleText != null) {
            roleText.setText(text);
        }
        if (roleRow != null) {
            roleRow.setContentDescription(text);
        }
    }

    private void updateStateRow() {
        String text = "Estado: " + (active ? "Activo" : "Inactivo");
        if (stateIcon != null) {
            stateIcon.setText(active ? "\uf205" : "\uf204");
        }
        if (stateText != null) {
            stateText.setText(text);
        }
        if (stateRow != null) {
            stateRow.setContentDescription(text);
        }
    }

    private LinearLayout buildSaveButton(final Context context) {
        final LinearLayout save = new LinearLayout(context);
        save.setOrientation(LinearLayout.HORIZONTAL);
        save.setGravity(Gravity.CENTER);
        save.setMinimumHeight(dp(46.0f));
        save.setClickable(true);
        save.setFocusable(true);
        save.setContentDescription("Guardar cambios");
        GradientDrawable saveBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{palette.successStart, palette.successEnd});
        saveBg.setCornerRadius(dp(11.0f));
        save.setBackground(saveBg);
        save.setElevation(dp(6.0f));

        TextView icon = faIcon(context, "\uf0c7", Color.WHITE, 14.4f);
        save.addView(icon, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView text = new TextView(context);
        text.setText("Guardar cambios");
        text.setTextColor(Color.WHITE);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.4f);
        text.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        text.setSingleLine(true);
        text.setIncludeFontPadding(false);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        textLp.leftMargin = dp(8.0f);
        save.addView(text, textLp);

        new SavePressFx(save, saveBg);
        return save;
    }

    private View buildFooter(Context context) {
        LinearLayout footer = new LinearLayout(context);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        footer.setPadding(dp(10.0f), dp(8.0f), dp(10.0f), dp(8.0f));
        GradientDrawable footerBg = new GradientDrawable();
        footerBg.setColor(palette.footerBg);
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
        closeBtn.setContentDescription("Cancelar");

        GradientDrawable closeBg = new GradientDrawable();
        closeBg.setColor(palette.btnCloseBg);
        closeBg.setCornerRadius(dp(9.0f));
        closeBg.setStroke(dp(1.0f), palette.btnCloseBorder);
        closeBtn.setBackground(closeBg);

        TextView closeIcon = faIcon(context, "\uf00d", palette.textMain, 12.8f);
        closeBtn.addView(closeIcon, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView closeText = new TextView(context);
        closeText.setText("Cancelar");
        closeText.setTextColor(palette.textMain);
        closeText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.8f);
        closeText.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        closeText.setSingleLine(true);
        closeText.setIncludeFontPadding(false);
        LinearLayout.LayoutParams closeTextLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        closeTextLp.leftMargin = dp(6.0f);
        closeBtn.addView(closeText, closeTextLp);

        new PressFx(closeBtn, closeBg, palette.btnCloseBg, palette.btnCloseActiveBg,
                palette.btnCloseBorder, palette.btnCloseBorder, dp(1.0f), 0.97f,
                null, 0, 0);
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

    /** Borde y fondo del campo: transicion de 0.15 s al enfocar, como el CSS. */
    private static final class FocusBg implements View.OnFocusChangeListener {
        private final GradientDrawable background;
        private final int normalFill;
        private final int focusFill;
        private final int normalStroke;
        private final int focusStroke;
        private final int strokeWidth;
        private int currentFill;
        private int currentStroke;
        private ValueAnimator fillAnimator;
        private ValueAnimator strokeAnimator;

        FocusBg(GradientDrawable background, int normalFill, int focusFill,
                int normalStroke, int focusStroke, int strokeWidth) {
            this.background = background;
            this.normalFill = normalFill;
            this.focusFill = focusFill;
            this.normalStroke = normalStroke;
            this.focusStroke = focusStroke;
            this.strokeWidth = strokeWidth;
            this.currentFill = normalFill;
            this.currentStroke = normalStroke;
        }

        @Override
        public void onFocusChange(View view, boolean hasFocus) {
            animateFill(hasFocus ? focusFill : normalFill);
            animateStroke(hasFocus ? focusStroke : normalStroke);
        }

        private void animateFill(final int target) {
            if (fillAnimator != null) {
                fillAnimator.cancel();
            }
            fillAnimator = ValueAnimator.ofObject(new ArgbEvaluator(), currentFill, target);
            fillAnimator.setDuration(150L);
            fillAnimator.setInterpolator(new DecelerateInterpolator());
            fillAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    currentFill = (Integer) animation.getAnimatedValue();
                    background.setColor(currentFill);
                }
            });
            fillAnimator.start();
        }

        private void animateStroke(final int target) {
            if (strokeAnimator != null) {
                strokeAnimator.cancel();
            }
            strokeAnimator = ValueAnimator.ofObject(new ArgbEvaluator(), currentStroke, target);
            strokeAnimator.setDuration(150L);
            strokeAnimator.setInterpolator(new DecelerateInterpolator());
            strokeAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    currentStroke = (Integer) animation.getAnimatedValue();
                    background.setStroke(strokeWidth, currentStroke);
                }
            });
            strokeAnimator.start();
        }
    }

    /**
     * Animaciones del HTML: fondo/borde (0.12 s ease), color del icono
     * (0.12 s ease) y escala al mantener pulsado (0.08 s ease).
     */
    private static final class PressFx implements View.OnTouchListener {
        private final View view;
        private final GradientDrawable background;
        private final int normalFill;
        private final int pressedFill;
        private final int normalBorder;
        private final int pressedBorder;
        private final int strokeWidth;
        private final float pressedScale;
        private final TextView tintTarget;
        private final int normalTint;
        private final int pressedTint;
        private int currentFill;
        private int currentBorder;
        private int currentTint;
        private boolean pressed;
        private ValueAnimator fillAnimator;
        private ValueAnimator borderAnimator;
        private ValueAnimator tintAnimator;

        PressFx(View view, GradientDrawable background,
                int normalFill, int pressedFill,
                int normalBorder, int pressedBorder, int strokeWidth,
                float pressedScale, TextView tintTarget, int normalTint, int pressedTint) {
            this.view = view;
            this.background = background;
            this.normalFill = normalFill;
            this.pressedFill = pressedFill;
            this.normalBorder = normalBorder;
            this.pressedBorder = pressedBorder;
            this.strokeWidth = strokeWidth;
            this.pressedScale = pressedScale;
            this.tintTarget = tintTarget;
            this.normalTint = normalTint;
            this.pressedTint = pressedTint;
            this.currentFill = normalFill;
            this.currentBorder = normalBorder;
            this.currentTint = normalTint;
            view.setOnTouchListener(this);
        }

        private void animateFill(final boolean pressed) {
            if (fillAnimator != null) {
                fillAnimator.cancel();
            }
            final int target = pressed ? pressedFill : normalFill;
            fillAnimator = ValueAnimator.ofObject(new ArgbEvaluator(), currentFill, target);
            fillAnimator.setDuration(120L);
            fillAnimator.setInterpolator(new DecelerateInterpolator());
            fillAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    currentFill = (Integer) animation.getAnimatedValue();
                    background.setColor(currentFill);
                }
            });
            fillAnimator.start();
        }

        private void animateBorder(final boolean pressed) {
            if (strokeWidth <= 0 || normalBorder == pressedBorder) {
                return;
            }
            if (borderAnimator != null) {
                borderAnimator.cancel();
            }
            final int target = pressed ? pressedBorder : normalBorder;
            borderAnimator = ValueAnimator.ofObject(new ArgbEvaluator(), currentBorder, target);
            borderAnimator.setDuration(120L);
            borderAnimator.setInterpolator(new DecelerateInterpolator());
            borderAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    currentBorder = (Integer) animation.getAnimatedValue();
                    background.setStroke(strokeWidth, currentBorder);
                }
            });
            borderAnimator.start();
        }

        private void animateTint(final boolean pressed) {
            if (tintTarget == null) {
                return;
            }
            if (tintAnimator != null) {
                tintAnimator.cancel();
            }
            final int target = pressed ? pressedTint : normalTint;
            tintAnimator = ValueAnimator.ofObject(new ArgbEvaluator(), currentTint, target);
            tintAnimator.setDuration(120L);
            tintAnimator.setInterpolator(new DecelerateInterpolator());
            tintAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    currentTint = (Integer) animation.getAnimatedValue();
                    tintTarget.setTextColor(currentTint);
                }
            });
            tintAnimator.start();
        }

        private void setPressed(boolean pressed) {
            if (this.pressed == pressed) {
                return;
            }
            this.pressed = pressed;
            animateFill(pressed);
            animateBorder(pressed);
            animateTint(pressed);
            view.animate().cancel();
            float targetScale = pressed ? pressedScale : 1.0f;
            view.animate()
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

    /** Boton Guardar: escala 0.98 y brillo 1.1 al pulsar, como filter: brightness(). */
    private static final class SavePressFx implements View.OnTouchListener {
        private final View view;
        private final GradientDrawable background;
        private float brightness = 1.0f;
        private boolean pressed;
        private ValueAnimator brightnessAnimator;

        SavePressFx(View view, GradientDrawable background) {
            this.view = view;
            this.background = background;
            view.setOnTouchListener(this);
        }

        private void setPressed(boolean pressed) {
            if (this.pressed == pressed) {
                return;
            }
            this.pressed = pressed;
            float targetBrightness = pressed ? 1.1f : 1.0f;
            if (brightnessAnimator != null) {
                brightnessAnimator.cancel();
            }
            brightnessAnimator = ValueAnimator.ofFloat(brightness, targetBrightness);
            brightnessAnimator.setDuration(120L);
            brightnessAnimator.setInterpolator(new DecelerateInterpolator());
            brightnessAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    brightness = (Float) animation.getAnimatedValue();
                    if (brightness >= 0.9995f) {
                        background.setColorFilter(null);
                    } else {
                        ColorMatrix matrix = new ColorMatrix();
                        matrix.setScale(brightness, brightness, brightness, 1.0f);
                        background.setColorFilter(new ColorMatrixColorFilter(matrix));
                    }
                }
            });
            brightnessAnimator.start();

            view.animate().cancel();
            float targetScale = pressed ? 0.98f : 1.0f;
            view.animate()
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

    private static final class BoundedScrollView extends ScrollView {
        private int maxHeight;

        BoundedScrollView(Context context, int maxHeight) {
            super(context);
            this.maxHeight = Math.max(1, maxHeight);
        }

        int getMaxHeight() {
            return maxHeight;
        }

        void setMaxHeight(int maxHeight) {
            this.maxHeight = Math.max(1, maxHeight);
            requestLayout();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int limit = maxHeight;
            if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.UNSPECIFIED) {
                limit = Math.min(limit, MeasureSpec.getSize(heightMeasureSpec));
            }
            int spec = MeasureSpec.makeMeasureSpec(Math.max(0, limit), MeasureSpec.AT_MOST);
            super.onMeasure(widthMeasureSpec, spec);
        }
    }
}
