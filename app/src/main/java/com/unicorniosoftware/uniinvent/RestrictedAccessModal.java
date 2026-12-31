package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.text.SpannableStringBuilder;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Modal nativo (sin WebView) que replica el diseño Win11 Dark del HTML entregado
 *  para el caso de usuario con acceso restringido. */
public final class RestrictedAccessModal extends Dialog {
    private static final int SCRIM = 0x8C000000;          // rgba(0,0,0,0.55)
    private static final int WINDOW_BG = 0xFF1F1F1F;
    private static final int TITLE_BG = 0xFF202020;
    private static final int TITLE_BORDER = 0x0FFFFFFF;    // rgba(255,255,255,0.06)
    private static final int TITLE_ICON = 0xFFFBBF24;
    private static final int TITLE_TEXT = 0xFFE8E8E8;
    private static final int CLOSE_TEXT = 0xFFD4D4D4;
    private static final int CLOSE_HOVER = 0xFFC42B1C;
    private static final int CLOSE_ACTIVE = 0xFFA1251A;
    private static final int BODY_TEXT = 0xFFE8E8E8;
    private static final int ICON_CIRCLE_BG = 0x24FBBF24;  // rgba(251,191,36,0.14)
    private static final int ICON_CIRCLE_TEXT = 0xFFFBBF24;
    private static final int MUTED = 0xFFA0A0A0;
    private static final int HIGHLIGHT = 0xFFFBBF24;
    private static final int FOOTER_BG = 0xFF1A1A1A;
    private static final int FOOTER_BORDER = 0x12FFFFFF;   // rgba(255,255,255,0.07)
    private static final int BTN_BG = 0xFF60CDFF;
    private static final int BTN_TEXT = 0xFF0A0A0F;
    private static final int BTN_HOVER = 0xFF7BD8FF;
    private static final int BTN_ACTIVE = 0xFF4AB8E8;

    private View windowBox;
    private View closeButton;
    private View entendidoButton;
    private boolean animated = false;

    private RestrictedAccessModal(Activity activity, String message) {
        super(activity);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(false);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        build(activity, message);
    }

    public static void show(Activity activity, String message) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        new RestrictedAccessModal(activity, message == null ? "" : message).show();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event != null && event.getAction() == KeyEvent.ACTION_UP
                && event.getKeyCode() == KeyEvent.KEYCODE_ESCAPE) {
            dismiss();
            return true;
        }
        return super.dispatchKeyEvent(event);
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
        }
        if (this.windowBox != null && !this.animated) {
            this.animated = true;
            this.windowBox.post(new Runnable() {
                @Override
                public void run() {
                    if (RestrictedAccessModal.this.windowBox == null) {
                        return;
                    }
                    RestrictedAccessModal.this.windowBox.animate()
                            .alpha(1.0f)
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .translationY(0.0f)
                            .setDuration(180L)
                            .start();
                }
            });
        }
        if (this.entendidoButton != null) {
            this.entendidoButton.post(new Runnable() {
                @Override
                public void run() {
                    if (RestrictedAccessModal.this.entendidoButton != null && isShowing()) {
                        RestrictedAccessModal.this.entendidoButton.requestFocus();
                    }
                }
            });
        }
    }

    private int dp(Context context, float value) {
        return Ui.dp(context, value);
    }

    private void build(Activity activity, String message) {
        final Context context = activity;
        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(SCRIM);
        root.setClickable(true);

        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = context.getResources().getDisplayMetrics().heightPixels;
        int rootPadding = dp(context, 16.0f);
        root.setPadding(rootPadding, rootPadding, rootPadding, rootPadding);

        LinearLayout window = new LinearLayout(context);
        window.setOrientation(LinearLayout.VERTICAL);
        window.setClickable(true);
        window.setFocusable(true);
        GradientDrawable windowBg = new GradientDrawable();
        windowBg.setColor(WINDOW_BG);
        windowBg.setCornerRadius(dp(context, 8.0f));
        window.setBackground(windowBg);
        window.setElevation(dp(context, 24.0f));
        window.setAlpha(0.0f);
        window.setScaleX(0.97f);
        window.setScaleY(0.97f);
        window.setTranslationY(dp(context, 6.0f));
        this.windowBox = window;

        int windowWidth = Math.min(Math.max(1, screenWidth - rootPadding * 2), dp(context, 520.0f));
        LinearLayout.LayoutParams windowLp = new LinearLayout.LayoutParams(windowWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        windowLp.gravity = Gravity.CENTER;

        // Title bar
        LinearLayout titlebar = new LinearLayout(context);
        titlebar.setOrientation(LinearLayout.HORIZONTAL);
        titlebar.setGravity(Gravity.CENTER_VERTICAL);
        titlebar.setPadding(dp(context, 14.0f), 0, 0, 0);
        GradientDrawable titleBg = new GradientDrawable();
        titleBg.setColor(TITLE_BG);
        titlebar.setBackground(titleBg);
        titlebar.setMinimumHeight(dp(context, 40.0f));

        LinearLayout titleLeft = new LinearLayout(context);
        titleLeft.setOrientation(LinearLayout.HORIZONTAL);
        titleLeft.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams titleLeftLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);

        TextView titleIcon = new TextView(context);
        titleIcon.setText("\uf502"); // fa-user-lock
        titleIcon.setTypeface(Ui.fa(context));
        titleIcon.setTextSize(14.0f);
        titleIcon.setTextColor(TITLE_ICON);
        titleIcon.setGravity(Gravity.CENTER);
        titleIcon.setPadding(0, 0, dp(context, 10.0f), 0);
        titleLeft.addView(titleIcon);

        TextView titleText = new TextView(context);
        titleText.setText("Usuario con Acceso Restringido");
        titleText.setTextColor(TITLE_TEXT);
        titleText.setTextSize(12.5f);
        titleText.setSingleLine(true);
        titleText.setEllipsize(android.text.TextUtils.TruncateAt.END);
        titleLeft.addView(titleText);
        titlebar.addView(titleLeft, titleLeftLp);

        this.closeButton = createCloseButton(context);
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(dp(context, 46.0f), dp(context, 40.0f));
        titlebar.addView(this.closeButton, closeLp);

        // bottom border on titlebar
        View titleBorder = new View(context);
        titleBorder.setBackgroundColor(TITLE_BORDER);

        LinearLayout titleWrapper = new LinearLayout(context);
        titleWrapper.setOrientation(LinearLayout.VERTICAL);
        titleWrapper.addView(titlebar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        View line = new View(context);
        line.setBackgroundColor(TITLE_BORDER);
        titleWrapper.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 1.0f)));
        window.addView(titleWrapper, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Body
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setBackgroundColor(WINDOW_BG);
        body.setPadding(dp(context, 24.0f), dp(context, 26.0f), dp(context, 24.0f), dp(context, 22.0f));

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.TOP);

        // icon circle
        FrameLayout iconCircle = new FrameLayout(context);
        GradientDrawable circleBg = new GradientDrawable();
        circleBg.setShape(GradientDrawable.OVAL);
        circleBg.setColor(ICON_CIRCLE_BG);
        iconCircle.setBackground(circleBg);
        LinearLayout.LayoutParams circleLp = new LinearLayout.LayoutParams(dp(context, 34.0f), dp(context, 34.0f));
        circleLp.rightMargin = dp(context, 14.0f);
        circleLp.topMargin = dp(context, 1.0f);

        TextView circleIcon = new TextView(context);
        circleIcon.setText("\uf071"); // fa-exclamation-triangle
        circleIcon.setTypeface(Ui.fa(context));
        circleIcon.setTextSize(15.0f);
        circleIcon.setTextColor(ICON_CIRCLE_TEXT);
        circleIcon.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams circleIconLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        iconCircle.addView(circleIcon, circleIconLp);
        row.addView(iconCircle, circleLp);

        // text block
        LinearLayout textBlock = new LinearLayout(context);
        textBlock.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textBlockLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);

        TextView mainText = new TextView(context);
        mainText.setText(message);
        mainText.setTextColor(BODY_TEXT);
        mainText.setTextSize(14.0f);
        mainText.setLineSpacing(dp(context, 2.0f), 1.0f);
        textBlock.addView(mainText, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView muted = new TextView(context);
        muted.setText("Tu cuenta tiene privilegios limitados.");
        muted.setTextColor(MUTED);
        muted.setTextSize(13.0f);
        muted.setLineSpacing(dp(context, 2.0f), 1.0f);
        LinearLayout.LayoutParams mutedLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mutedLp.topMargin = dp(context, 6.0f);
        textBlock.addView(muted, mutedLp);

        row.addView(textBlock, textBlockLp);
        body.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        window.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Footer
        LinearLayout footer = new LinearLayout(context);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        footer.setBackgroundColor(FOOTER_BG);
        footer.setPadding(dp(context, 24.0f), dp(context, 16.0f), dp(context, 24.0f), dp(context, 20.0f));
        GradientDrawable footerBg = new GradientDrawable();
        footerBg.setColor(FOOTER_BG);
        footer.setBackground(footerBg);

        // top border
        View footerBorder = new View(context);
        footerBorder.setBackgroundColor(FOOTER_BORDER);
        LinearLayout footerWrapper = new LinearLayout(context);
        footerWrapper.setOrientation(LinearLayout.VERTICAL);
        footerWrapper.addView(footerBorder, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 1.0f)));
        footerWrapper.addView(footer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        window.addView(footerWrapper, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        this.entendidoButton = createEntendidoButton(context);
        footer.addView(this.entendidoButton, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(window, windowLp);

        root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // no-op: only buttons close
            }
        });
        window.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // consume
            }
        });

        setContentView(root);
    }

    private View createCloseButton(final Context context) {
        final TextView btn = new TextView(context);
        btn.setText("\uf00d"); // fa-xmark
        btn.setTypeface(Ui.fa(context));
        btn.setTextSize(11.0f);
        btn.setTextColor(CLOSE_TEXT);
        btn.setGravity(Gravity.CENTER);
        btn.setClickable(true);
        btn.setFocusable(true);
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(Color.TRANSPARENT);
        btn.setBackground(normal);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        // hover not available easily; keep simple
        return btn;
    }

    private View createEntendidoButton(final Context context) {
        final TextView btn = new TextView(context);
        btn.setVisibility(View.GONE);

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.HORIZONTAL);
        container.setGravity(Gravity.CENTER_VERTICAL);
        container.setPadding(dp(context, 22.0f), dp(context, 9.0f), dp(context, 22.0f), dp(context, 9.0f));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(BTN_BG);
        bg.setCornerRadius(dp(context, 4.0f));
        container.setBackground(bg);
        container.setClickable(true);
        container.setFocusable(true);

        TextView iconTv = new TextView(context);
        iconTv.setText("\uf00c");
        iconTv.setTypeface(Ui.fa(context));
        iconTv.setTextSize(13.0f);
        iconTv.setTextColor(BTN_TEXT);
        iconTv.setGravity(Gravity.CENTER);
        iconTv.setPadding(0, 0, dp(context, 8.0f), 0);
        container.addView(iconTv);

        TextView label = new TextView(context);
        label.setText("Entendido");
        label.setTextColor(BTN_TEXT);
        label.setTextSize(13.0f);
        label.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);
        container.addView(label);

        container.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        // store reference via tag not needed; return container but method declared View
        return container;
    }
}
