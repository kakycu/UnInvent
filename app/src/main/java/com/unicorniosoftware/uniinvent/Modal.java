package com.unicorniosoftware.uniinvent;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Build;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.View.MeasureSpec;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/* Ventana modal con estilo de aplicación de escritorio (titlebar, cuerpo y pie). */
public class Modal extends Dialog {
    private static int BG = 0xFF232332;
    private static int TITLE_BG_TOP = 0xFF2D2D42;
    private static int TITLE_BG_BOTTOM = 0xFF26263A;
    private static int BORDER = 0xFF3A3A55;
    private static int FOOTER_BG = 0xFF20202E;
    private static int TITLE_TEXT = 0xFFD6D6E6;
    private static int TITLE_ICON_TEXT = 0xFFA0A0B8;
    private static int BODY_TEXT = 0xFFC8C8D8;
    private static int ITEM_TEXT = 0xFFE4E4E7;
    private static int ITEM_ICON = 0xFFA78BFA;

    private static void applyTheme(Context context) {
        if (Ui.isDark(context)) {
            BG = 0xFF232332; TITLE_BG_TOP = 0xFF2D2D42; TITLE_BG_BOTTOM = 0xFF26263A; BORDER = 0xFF3A3A55;
            FOOTER_BG = 0xFF20202E; TITLE_TEXT = 0xFFD6D6E6; TITLE_ICON_TEXT = 0xFFA0A0B8; BODY_TEXT = 0xFFC8C8D8;
            ITEM_TEXT = 0xFFE4E4E7; ITEM_ICON = 0xFFA78BFA;
        } else {
            BG = 0xFFFFFFFF; TITLE_BG_TOP = 0xFFF2F2F7; TITLE_BG_BOTTOM = 0xFFE8E8EE; BORDER = 0xFFD1D5DB;
            FOOTER_BG = 0xFFF2F2F7; TITLE_TEXT = 0xFF1F2937; TITLE_ICON_TEXT = 0xFF6B7280; BODY_TEXT = 0xFF374151;
            ITEM_TEXT = 0xFF1F2937; ITEM_ICON = 0xFF6D5EFC;
        }
    }

    private final Builder config;
    private final Button[] buttons = new Button[3];
    private FrameLayout rootView;
    private BoundedScrollView bodyScroll;
    private View windowBox;
    private int imeInsetBottom;

    private Modal(Context context, Builder builder) {
        super(context);
        this.config = builder;
        applyTheme(context);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(false);
        setCanceledOnTouchOutside(false);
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
            lp.dimAmount = 0.55f;
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setAttributes(lp);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            final View decor = window.getDecorView();
            if (this.rootView != null) {
                final View root = this.rootView;
                root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                    @Override
                    public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
                        Modal.this.imeInsetBottom = keyboardInset(insets);
                        Modal.this.fitBodyToVisibleArea();
                        return insets;
                    }
                });
                decor.post(new Runnable() {
                    @Override
                    public void run() {
                        root.requestApplyInsets();
                        fitBodyToVisibleArea();
                    }
                });
            }
            decor.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    fitBodyToVisibleArea();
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
        if (this.rootView == null || this.windowBox == null || this.bodyScroll == null) {
            return;
        }
        int rootHeight = this.rootView.getHeight();
        if (rootHeight <= 0) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            WindowInsets rootInsets = this.rootView.getRootWindowInsets();
            if (rootInsets != null) {
                this.imeInsetBottom = keyboardInset(rootInsets);
            }
        }
        int basePadding = dp(20.0f);
        Rect visible = new Rect();
        this.rootView.getWindowVisibleDisplayFrame(visible);
        int visibleHeight = visible.height();
        int screenHeight = getContext().getResources().getDisplayMetrics().heightPixels;
        int occludedBottom = 0;
        int frameOccluded = visibleHeight > 0 ? rootHeight - visibleHeight : 0;
        if (frameOccluded > dp(100.0f)) {
            occludedBottom = frameOccluded;
        } else if (this.imeInsetBottom > 0 && rootHeight >= screenHeight - dp(120.0f)) {
            occludedBottom = this.imeInsetBottom;
        }
        int available = Math.max(dp(160.0f), rootHeight - occludedBottom);
        int targetBottomPadding = basePadding + Math.max(0, occludedBottom);
        if (this.rootView.getPaddingBottom() != targetBottomPadding) {
            this.rootView.setPadding(basePadding, basePadding, basePadding, targetBottomPadding);
        }
        int chrome = 0;
        if (this.windowBox instanceof ViewGroup) {
            ViewGroup box = (ViewGroup) this.windowBox;
            int width = this.rootView.getWidth();
            if (width <= 0) {
                width = box.getWidth();
            }
            for (int i = 0; i < box.getChildCount(); i++) {
                View child = box.getChildAt(i);
                if (child == this.bodyScroll) {
                    continue;
                }
                int childWidthSpec = MeasureSpec.makeMeasureSpec(Math.max(0, width), MeasureSpec.AT_MOST);
                child.measure(childWidthSpec, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                chrome += child.getMeasuredHeight();
            }
        }
        int maxBody = Math.max(1, available - basePadding * 2 - chrome);
        int max = Math.min(maxBodyHeight(getContext()), maxBody);
        if (max != this.bodyScroll.getMaxHeight()) {
            this.bodyScroll.setMaxHeight(max);
        }
    }

    public Button getButton(int whichButton) {
        int slot = slot(whichButton);
        return slot < 0 ? null : this.buttons[slot];
    }

    private static int slot(int whichButton) {
        if (whichButton == DialogInterface.BUTTON_POSITIVE) {
            return 0;
        }
        if (whichButton == DialogInterface.BUTTON_NEGATIVE) {
            return 1;
        }
        if (whichButton == DialogInterface.BUTTON_NEUTRAL) {
            return 2;
        }
        return -1;
    }

    private int dp(float value) {
        return Ui.dp(getContext(), value);
    }

    private void build() {
        Context context = getContext();
        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(Color.TRANSPARENT);
        root.setPadding(dp(20.0f), dp(20.0f), dp(20.0f), dp(20.0f));
        this.rootView = root;

        LinearLayout windowBox = new LinearLayout(context);
        windowBox.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable windowBg = new GradientDrawable();
        windowBg.setColor(BG);
        windowBg.setCornerRadius(dp(12.0f));
        windowBg.setStroke(dp(1.0f), BORDER);
        windowBox.setBackground(windowBg);
        windowBox.setClipToOutline(true);
        this.windowBox = windowBox;
        root.addView(windowBox, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER));

        // Barra de título
        int titleTop = TITLE_BG_TOP;
        int titleBottom = TITLE_BG_BOTTOM;
        GradientDrawable titleBg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{titleTop, titleBottom});
        float r = dp(12.0f);
        titleBg.setCornerRadii(new float[]{r, r, r, r, 0.0f, 0.0f, 0.0f, 0.0f});
        LinearLayout titlebar = new LinearLayout(context);
        titlebar.setOrientation(LinearLayout.HORIZONTAL);
        titlebar.setGravity(Gravity.CENTER_VERTICAL);
        titlebar.setBackground(titleBg);
        titlebar.setPadding(dp(14.0f), 0, dp(8.0f), 0);
        windowBox.addView(titlebar, new LinearLayout.LayoutParams(-1, dp(42.0f)));

        TextView iconView = new TextView(context);
        String title = this.config.title == null ? "UnInvent" : this.config.title;
        String glyph = this.config.icon != null ? this.config.icon : Ui.titleGlyph(title);
        iconView.setText(glyph);
        iconView.setTypeface(Ui.fa(context));
        iconView.setTextColor(Color.WHITE);
        iconView.setTextSize(2, 11.0f);
        iconView.setGravity(Gravity.CENTER);
        iconView.setIncludeFontPadding(false);
        GradientDrawable iconBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFF6D5EFC, 0xFFA855F7});
        iconBg.setCornerRadius(dp(6.0f));
        iconView.setBackground(iconBg);
        titlebar.addView(iconView, new LinearLayout.LayoutParams(dp(22.0f), dp(22.0f)));

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextColor(TITLE_TEXT);
        titleView.setTextSize(2, 13.0f);
        titleView.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        titleParams.leftMargin = dp(10.0f);
        titlebar.addView(titleView, titleParams);

        if (this.config.cancelable) {
            TextView close = new TextView(context);
            close.setText("\uf00d");
            close.setTypeface(Ui.fa(context));
            close.setTextColor(TITLE_ICON_TEXT);
            close.setTextSize(2, 14.0f);
            close.setGravity(Gravity.CENTER);
            close.setIncludeFontPadding(false);
            close.setBackground(Ui.ripple(context, 0, 7.0f, 0x33FFFFFF));
            close.setClickable(true);
            close.setFocusable(true);
            close.setContentDescription("cerrar_modal");
            close.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dismiss();
                }
            });
            LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(dp(30.0f), dp(30.0f));
            closeParams.leftMargin = dp(4.0f);
            titlebar.addView(close, closeParams);
        }

        windowBox.addView(divider(context), new LinearLayout.LayoutParams(-1, dp(1.0f)));

        // Cuerpo
        View body = null;
        if (this.config.items != null && this.config.items.length > 0) {
            body = buildItems(context);
        } else if (this.config.view != null) {
            body = wrapScroll(context, this.config.view);
        } else if (this.config.message != null && this.config.message.length() > 0) {
            TextView message = Ui.tv(context, this.config.message, 14.0f, BODY_TEXT, false);
            message.setLineSpacing(dp(4.0f), 1.15f);
            message.setPadding(dp(20.0f), dp(20.0f), dp(20.0f), dp(20.0f));
            body = wrapScroll(context, message);
        }
        if (body != null) {
            windowBox.addView(body, new LinearLayout.LayoutParams(-1, -2));
        }

        // Pie con acciones
        boolean hasPositive = this.config.positiveText != null && this.config.positiveText.length() > 0;
        boolean hasNegative = this.config.negativeText != null && this.config.negativeText.length() > 0;
        boolean hasNeutral = this.config.neutralText != null && this.config.neutralText.length() > 0;
        if (hasPositive || hasNegative || hasNeutral) {
            windowBox.addView(divider(context), new LinearLayout.LayoutParams(-1, dp(1.0f)));
            LinearLayout footer = new LinearLayout(context);
            footer.setOrientation(LinearLayout.HORIZONTAL);
            footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            footer.setBackgroundColor(FOOTER_BG);
            footer.setPadding(dp(20.0f), dp(14.0f), dp(20.0f), dp(14.0f));
            windowBox.addView(footer, new LinearLayout.LayoutParams(-1, -2));
            if (this.config.footerText != null && this.config.footerText.length() > 0) {
                CharSequence footerValue = this.config.footerText;
                TextView footerLabel = Ui.tv(context, footerValue.toString(), 11.5f, TITLE_ICON_TEXT, false);
                footerLabel.setText(footerValue);
                footerLabel.setMaxLines(2);
                footerLabel.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams footerTextParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
                footerTextParams.rightMargin = dp(12.0f);
                footer.addView(footerLabel, footerTextParams);
            }
            boolean first = true;
            first = addButton(footer, DialogInterface.BUTTON_NEUTRAL, this.config.neutralText, this.config.neutralListener, first);
            first = addButton(footer, DialogInterface.BUTTON_NEGATIVE, this.config.negativeText, this.config.negativeListener, first);
            addButton(footer, DialogInterface.BUTTON_POSITIVE, this.config.positiveText, this.config.positiveListener, first);
        }

        setContentView(root);
    }

    private View divider(Context context) {
        View view = new View(context);
        view.setBackgroundColor(BORDER);
        return view;
    }

    private View buildItems(Context context) {
        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, dp(6.0f), 0, dp(6.0f));
        final String[] items = this.config.items;
        String fallbackGlyph = "\uf0da";
        String titleLower = this.config.title == null ? "" : this.config.title.toLowerCase(java.util.Locale.US);
        if (titleLower.contains("cliente")) {
            fallbackGlyph = "\uf007";
        } else if (titleLower.contains("categor")) {
            fallbackGlyph = "\uf02c";
        } else if (titleLower.contains("pago")) {
            fallbackGlyph = "\uf0d6";
        } else if (titleLower.contains("usuario") || titleLower.contains("rol")) {
            fallbackGlyph = "\uf2bd";
        }
        for (int i = 0; i < items.length; i++) {
            if (i > 0) {
                View line = divider(context);
                LinearLayout.LayoutParams lineParams = new LinearLayout.LayoutParams(-1, dp(1.0f));
                lineParams.leftMargin = dp(48.0f);
                lineParams.rightMargin = dp(12.0f);
                list.addView(line, lineParams);
            }
            final int index = i;
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(18.0f), dp(13.0f), dp(16.0f), dp(13.0f));
            final int rippleColor = Ui.isDark(context) ? 0x55A78BFA : 0x406D5EFC;
            final int pressedColor = Ui.isDark(context) ? 0x33A78BFA : 0x266D5EFC;
            final int selectedColor = Ui.isDark(context) ? 0x66A78BFA : 0x4D6D5EFC;
            final android.graphics.drawable.Drawable normalBg = Ui.ripple(context, 0, 0.0f, rippleColor);
            final android.graphics.drawable.Drawable pressedBg = Ui.ripple(context, pressedColor, 10.0f, rippleColor);
            final android.graphics.drawable.Drawable selectedBg = Ui.bg(context, selectedColor, 10.0f);
            row.setBackground(normalBg);
            row.setClickable(true);
            final boolean[] selected = {false};
            row.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View view, android.view.MotionEvent event) {
                    if (selected[0]) {
                        return false;
                    }
                    int action = event.getActionMasked();
                    if (action == android.view.MotionEvent.ACTION_DOWN) {
                        view.setBackground(pressedBg);
                    } else if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL) {
                        view.setBackground(normalBg);
                    }
                    return false;
                }
            });

            TextView icon = new TextView(context);
            String itemGlyph = Ui.faGlyphFor(items[i]);
            icon.setText((itemGlyph == null || itemGlyph.isEmpty()) ? fallbackGlyph : itemGlyph);
            icon.setTypeface(Ui.fa(context));
            icon.setTextColor(ITEM_ICON);
            icon.setTextSize(2, 13.0f);
            icon.setGravity(Gravity.CENTER);
            icon.setIncludeFontPadding(false);
            row.addView(icon, new LinearLayout.LayoutParams(dp(28.0f), -2));

            TextView label = new TextView(context);
            label.setText(items[i]);
            label.setTextColor(ITEM_TEXT);
            label.setTextSize(2, 14.0f);
            label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            row.addView(label, new LinearLayout.LayoutParams(0, -2, 1.0f));

            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(final View view) {
                    if (selected[0]) {
                        return;
                    }
                    selected[0] = true;
                    view.setBackground(selectedBg);
                    view.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            dismiss();
                            if (Modal.this.config.itemsListener != null) {
                                Modal.this.config.itemsListener.onClick(Modal.this, index);
                            }
                        }
                    }, 130L);
                }
            });
            list.addView(row, new LinearLayout.LayoutParams(-1, -2));
        }
        return wrapScroll(context, list);
    }

    private View wrapScroll(Context context, View content) {
        if (content instanceof ScrollView) {
            ScrollView inner = (ScrollView) content;
            if (inner.getChildCount() > 0) {
                View innerChild = inner.getChildAt(0);
                inner.removeViewAt(0);
                int pl = inner.getPaddingLeft();
                int pt = inner.getPaddingTop();
                int pr = inner.getPaddingRight();
                int pb = inner.getPaddingBottom();
                if (pl != 0 || pt != 0 || pr != 0 || pb != 0) {
                    FrameLayout holder = new FrameLayout(context);
                    holder.setPadding(pl, pt, pr, pb);
                    holder.addView(innerChild, new FrameLayout.LayoutParams(-1, -2));
                    content = holder;
                } else {
                    content = innerChild;
                }
            }
        }
        BoundedScrollView scroll = new BoundedScrollView(context, maxBodyHeight(context));
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setFillViewport(false);
        scroll.setClipToPadding(false);
        scroll.setPadding(0, 0, 0, dp(12.0f));
        this.bodyScroll = scroll;
        ViewGroup parent = (ViewGroup) content.getParent();
        if (parent != null) {
            parent.removeView(content);
        }
        ViewGroup.LayoutParams existing = content.getLayoutParams();
        if (existing == null) {
            existing = new ViewGroup.LayoutParams(-1, -2);
        }
        scroll.addView(content, existing);
        return scroll;
    }

    private static int maxBodyHeight(Context context) {
        int screen = context.getResources().getDisplayMetrics().heightPixels;
        int available = screen - Ui.dp(context, 170.0f);
        return Math.max(Ui.dp(context, 180.0f), available);
    }

    private static class BoundedScrollView extends ScrollView {
        private int maxHeight;

        BoundedScrollView(Context context, int maxHeight) {
            super(context);
            this.maxHeight = maxHeight;
        }

        int getMaxHeight() {
            return this.maxHeight;
        }

        void setMaxHeight(int maxHeight) {
            this.maxHeight = Math.max(1, maxHeight);
            requestLayout();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int limit = this.maxHeight;
            if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.UNSPECIFIED) {
                limit = Math.min(limit, MeasureSpec.getSize(heightMeasureSpec));
            }
            int spec = MeasureSpec.makeMeasureSpec(Math.max(0, limit), MeasureSpec.AT_MOST);
            super.onMeasure(widthMeasureSpec, spec);
        }
    }

    private boolean addButton(LinearLayout footer, final int which, String text, final DialogInterface.OnClickListener listener, boolean first) {
        if (text == null || text.length() == 0) {
            return first;
        }
        Context context = getContext();
        Button button = new Button(context);
        button.setAllCaps(false);
        button.setTextSize(2, 13.0f);
        button.setGravity(Gravity.CENTER);
        button.setIncludeFontPadding(false);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setPadding(dp(16.0f), dp(9.0f), dp(16.0f), dp(9.0f));
        button.setStateListAnimator(null);
        boolean primary = which == DialogInterface.BUTTON_POSITIVE;
        if (primary) {
            GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFF6D5EFC, 0xFF8B5CF6});
            bg.setCornerRadius(dp(7.0f));
            button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), bg, null));
            button.setTextColor(Color.WHITE);
        } else {
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF2E2E44);
            bg.setCornerRadius(dp(7.0f));
            bg.setStroke(dp(1.0f), 0xFF44445E);
            button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x26FFFFFF), bg, null));
            button.setTextColor(0xFFCFCFE2);
        }
        Ui.iconText(button, Ui.faGlyphFor(text), text);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (listener != null) {
                    listener.onClick(Modal.this, which);
                }
                if (isShowing()) {
                    dismiss();
                }
            }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
        if (!first) {
            params.leftMargin = dp(10.0f);
        }
        footer.addView(button, params);
        this.buttons[slot(which)] = button;
        return false;
    }

    public static class Builder {
        final Context context;
        String title;
        String message;
        String icon;
        View view;
        String[] items;
        DialogInterface.OnClickListener itemsListener;
        String positiveText;
        String negativeText;
        String neutralText;
        CharSequence footerText;
        DialogInterface.OnClickListener positiveListener;
        DialogInterface.OnClickListener negativeListener;
        DialogInterface.OnClickListener neutralListener;
        boolean cancelable = true;

        public Builder(Context context) {
            this.context = context;
        }

        public Builder setTitle(CharSequence title) {
            this.title = title == null ? null : title.toString();
            return this;
        }

        public Builder setMessage(CharSequence message) {
            this.message = message == null ? null : message.toString();
            return this;
        }

        public Builder setView(View view) {
            this.view = view;
            return this;
        }

        public Builder setIcon(String glyph) {
            this.icon = glyph;
            return this;
        }

        public Builder setItems(String[] items, DialogInterface.OnClickListener listener) {
            this.items = items;
            this.itemsListener = listener;
            return this;
        }

        public Builder setPositiveButton(CharSequence text, DialogInterface.OnClickListener listener) {
            this.positiveText = text == null ? null : text.toString();
            this.positiveListener = listener;
            return this;
        }

        public Builder setNegativeButton(CharSequence text, DialogInterface.OnClickListener listener) {
            this.negativeText = text == null ? null : text.toString();
            this.negativeListener = listener;
            return this;
        }

        public Builder setNeutralButton(CharSequence text, DialogInterface.OnClickListener listener) {
            this.neutralText = text == null ? null : text.toString();
            this.neutralListener = listener;
            return this;
        }

        public Builder setFooterText(CharSequence text) {
            this.footerText = text;
            return this;
        }

        public Builder setCancelable(boolean cancelable) {
            this.cancelable = cancelable;
            return this;
        }

        public Builder setCanceledOnTouchOutside(boolean canceledOnTouchOutside) {
            return this;
        }

        public Modal create() {
            return new Modal(this.context, this);
        }

        public Modal show() {
            Modal modal = create();
            modal.show();
            return modal;
        }
    }
}
