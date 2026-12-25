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
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/**
 * Modal nativo para asignar permisos a un usuario desde la pestana Usuarios.
 * Replica el diseno HTML "Touch Moderno": cabecera con icono escudo y titulo
 * "Permisos", lista de permisos con interruptor, boton Guardar y pie Cancelar.
 * Aplica el tema claro u oscuro segun Ui.isDark.
 */
public final class PermissionsModal extends Dialog {
    public interface OnSaveListener {
        void onSave(PermissionsModal modal, boolean[] permState);
    }

    private final Activity host;
    private final String userName;
    private final boolean[] permState;
    private final boolean isAdmin;
    private final OnSaveListener listener;
    private final Palette palette;

    private FrameLayout rootView;
    private View windowBox;
    private BoundedScrollView bodyScroll;
    private int imeInsetBottom;
    private boolean entranceAnimated;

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
        int rowBg;
        int rowBorder;
        int pressBg;
        int successStart;
        int successEnd;
        int dangerBg;
        int footerBg;
        int btnCloseBg;
        int btnCloseBorder;
        int btnCloseActiveBg;
        int iconStart;
        int iconEnd;
    }

    private PermissionsModal(Activity host, String userName, boolean[] permState,
                             boolean isAdmin, OnSaveListener listener) {
        super(host);
        this.host = host;
        this.userName = userName == null ? "" : userName;
        this.permState = permState == null ? new boolean[UserStore.PERM_KEYS.length] : permState;
        this.isAdmin = isAdmin;
        this.listener = listener;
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

    public static void show(Activity activity, String userName, boolean[] permState,
                            boolean isAdmin, OnSaveListener listener) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        new PermissionsModal(activity, userName, permState, isAdmin, listener).show();
    }

    private static Palette buildPalette(Context context) {
        Palette p = new Palette();
        p.iconStart = 0xFFA855F7;
        p.iconEnd = 0xFF7E22CE;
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
            p.rowBg = 0x09FFFFFF;
            p.rowBorder = 0x12FFFFFF;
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
            p.rowBg = 0x0A0F172A;
            p.rowBorder = 0x1A0F172A;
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
                    PermissionsModal.this.imeInsetBottom = keyboardInset(insets);
                    PermissionsModal.this.fitBodyToVisibleArea();
                    return insets;
                }
            });
            Window w = getWindow();
            if (w != null) {
                w.getDecorView().post(new Runnable() {
                    @Override
                    public void run() {
                        root.requestApplyInsets();
                        PermissionsModal.this.fitBodyToVisibleArea();
                    }
                });
            }
            root.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    PermissionsModal.this.fitBodyToVisibleArea();
                }
            });
        }
        if (windowBox != null && !entranceAnimated) {
            entranceAnimated = true;
            windowBox.post(new Runnable() {
                @Override
                public void run() {
                    if (PermissionsModal.this.windowBox == null) {
                        return;
                    }
                    PermissionsModal.this.windowBox.animate()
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

        LinearLayout info = new LinearLayout(context);
        info.setOrientation(LinearLayout.HORIZONTAL);
        info.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView icon = new TextView(context);
        icon.setText("\uf3ed"); // shield-halved
        icon.setTypeface(Ui.fa(context));
        icon.setTextColor(Color.WHITE);
        icon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.6f);
        icon.setGravity(Gravity.CENTER);
        icon.setIncludeFontPadding(false);
        GradientDrawable iconBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{palette.iconStart, palette.iconEnd});
        iconBg.setCornerRadius(dp(8.0f));
        icon.setBackground(iconBg);
        info.addView(icon, new LinearLayout.LayoutParams(dp(30.0f), dp(30.0f)));

        TextView title = new TextView(context);
        title.setText("Permisos");
        title.setTextColor(palette.textMain);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.6f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setIncludeFontPadding(false);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        titleLp.leftMargin = dp(9.0f);
        info.addView(title, titleLp);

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

        TextView sectionLabel = new TextView(context);
        sectionLabel.setText("Permisos de " + userName);
        sectionLabel.setTextColor(palette.label);
        sectionLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.52f);
        sectionLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        sectionLabel.setLetterSpacing(0.01f);
        sectionLabel.setIncludeFontPadding(false);
        body.addView(sectionLabel, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // icon map per permission
        String[] icons = new String[]{
                "\uf468", // Inventario - boxes-stacked
                "\uf07a", // Ventas - cart-shopping
                "\uf788", // Caja - cash-register
                "\uf571", // Deudas - file-invoice-dollar
                "\uf0c0", // Usuarios - users
                "\uf1de", // Ajustes - sliders
                "\uf200"  // Reportes - chart-pie
        };

        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        int gap = dp(6.0f);
        for (int pi = 0; pi < UserStore.PERM_KEYS.length; pi++) {
            final int pidx = pi;
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(44.0f));
            row.setPadding(dp(12.0f), dp(6.0f), dp(12.0f), dp(6.0f));
            row.setClickable(true);
            row.setFocusable(true);
            row.setContentDescription(UserStore.PERM_LABELS[pi]);

            GradientDrawable rowBg = new GradientDrawable();
            rowBg.setColor(palette.rowBg);
            rowBg.setCornerRadius(dp(10.0f));
            rowBg.setStroke(dp(1.0f), palette.rowBorder);
            row.setBackground(rowBg);

            LinearLayout left = new LinearLayout(context);
            left.setOrientation(LinearLayout.HORIZONTAL);
            left.setGravity(Gravity.CENTER_VERTICAL);
            row.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

            TextView rowIcon = new TextView(context);
            rowIcon.setText(icons[pi]);
            rowIcon.setTypeface(Ui.fa(context));
            rowIcon.setTextColor(palette.accent);
            rowIcon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.4f);
            rowIcon.setGravity(Gravity.CENTER);
            rowIcon.setIncludeFontPadding(false);
            left.addView(rowIcon, new LinearLayout.LayoutParams(dp(18.0f), ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView rowLabel = new TextView(context);
            rowLabel.setText(UserStore.PERM_LABELS[pi]);
            rowLabel.setTextColor(palette.textMain);
            rowLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.76f);
            rowLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            rowLabel.setSingleLine(true);
            rowLabel.setEllipsize(TextUtils.TruncateAt.END);
            rowLabel.setIncludeFontPadding(false);
            LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            labelLp.leftMargin = dp(10.0f);
            left.addView(rowLabel, labelLp);

            final Switch sw = new Switch(context);
            Ui.styleSwitch(sw);
            sw.setChecked(permState[pi]);
            sw.setEnabled(!isAdmin);
            sw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                    permState[pidx] = isChecked;
                }
            });
            row.addView(sw, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // clicking row toggles switch
            if (!isAdmin) {
                row.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        sw.setChecked(!sw.isChecked());
                    }
                });
                new PressFx(row, rowBg, palette.rowBg, palette.pressBg,
                        palette.rowBorder, palette.rowBorder, dp(1.0f), 0.985f,
                        null, 0, 0);
            }

            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (pi > 0) {
                rowLp.topMargin = gap;
            }
            list.addView(row, rowLp);
        }

        if (isAdmin) {
            for (int pi = 0; pi < UserStore.PERM_KEYS.length; pi++) {
                permState[pi] = true;
            }
        }

        body.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final LinearLayout save = buildSaveButton(context);
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (listener != null) {
                    listener.onSave(PermissionsModal.this, permState);
                }
            }
        });
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveLp.topMargin = dp(13.0f);
        body.addView(save, saveLp);

        return body;
    }

    private LinearLayout buildSaveButton(Context context) {
        final LinearLayout save = new LinearLayout(context);
        save.setOrientation(LinearLayout.HORIZONTAL);
        save.setGravity(Gravity.CENTER);
        save.setMinimumHeight(dp(46.0f));
        save.setClickable(true);
        save.setFocusable(true);
        save.setContentDescription("Guardar permisos");
        GradientDrawable saveBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{palette.successStart, palette.successEnd});
        saveBg.setCornerRadius(dp(11.0f));
        save.setBackground(saveBg);
        save.setElevation(dp(6.0f));

        TextView icon = faIcon(context, "\uf0c7", Color.WHITE, 14.4f);
        save.addView(icon, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView text = new TextView(context);
        text.setText("Guardar permisos");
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

    // nested helper classes reused (PressFx, SavePressFx, BoundedScrollView)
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
