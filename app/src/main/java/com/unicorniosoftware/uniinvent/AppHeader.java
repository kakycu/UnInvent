package com.unicorniosoftware.uniinvent;

import android.content.Context;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Header fijo que aparece en todas las pantallas de la app: negocio y version,
 * fecha, acciones rapidas (tema, Ajustes y Acerca de) y usuario con su rol.
 * Adapta fondo, textos, iconos y bordes al tema claro u oscuro aplicado.
 */
public final class AppHeader extends LinearLayout {
    private static final int DARK_TOP = 0xFF071A31;
    private static final int DARK_BOTTOM = 0xFF0E2A48;
    private static final int DARK_TITLE = 0xFFFFFFFF;
    private static final int DARK_MUTED = 0xFFC7D5E6;
    private static final int DARK_GOLD = 0xFFF5B82E;
    private static final int DARK_PILL_BG = 0x4D4E6A8A;
    private static final int DARK_PILL_BORDER = 0x33FFFFFF;
    private static final int DARK_ROLE = 0xFFD1DDEB;
    private static final int DARK_ICON = 0xFFFFFFFF;
    private static final int DARK_ACTION_BG = 0x334B6B8F;
    private static final int DARK_RIPPLE = 0x55FFFFFF;

    private static final int LIGHT_TOP = 0xFFC9DBF0;
    private static final int LIGHT_BOTTOM = 0xFFADC8E4;
    private static final int LIGHT_TITLE = 0xFF0F2740;
    private static final int LIGHT_MUTED = 0xFF38516B;
    private static final int LIGHT_GOLD = 0xFFA66B00;
    private static final int LIGHT_PILL_BG = 0xFFF2F7FD;
    private static final int LIGHT_PILL_BORDER = 0xFF8FB0D2;
    private static final int LIGHT_PILL_TEXT = 0xFF0F2740;
    private static final int LIGHT_PILL_ROLE = 0xFF4A6480;
    private static final int LIGHT_PILL_ICON = 0xFF1C446B;
    private static final int LIGHT_PILL_ACTION_BG = 0x22466EA0;
    private static final int LIGHT_PILL_RIPPLE = 0x33466EA0;
    private static final int LIGHT_ICON = 0xFF14395E;
    private static final int LIGHT_ACTION_BG = 0x55FFFFFF;
    private static final int LIGHT_RIPPLE = 0x33466EA0;

    private final MainActivity activity;
    private final TextView titleView;
    private final TextView businessChevron;
    private final TextView dateView;
    private final TextView userNameView;
    private final TextView userRoleView;
    private final TextView themeButton;
    private final TextView settingsButton;
    private final TextView reportsButton;
    private final TextView toolsButton;
    private final TextView usersButton;
    private final TextView logoutButton;
    private final LinearLayout userBox;
    private final View accentLine;
    private final ImageView logoView;

    private int titleNormalColor() {
        return Ui.isDark(activity) ? DARK_TITLE : LIGHT_TITLE;
    }

    private int titlePressedColor() {
        return Ui.isDark(activity) ? DARK_GOLD : LIGHT_GOLD;
    }

    private int chevronNormalColor() {
        return Ui.isDark(activity) ? DARK_GOLD : LIGHT_GOLD;
    }

    private int chevronPressedColor() {
        return Ui.isDark(activity) ? DARK_TITLE : LIGHT_TITLE;
    }

    /** Color de la barra de estado acorde con el tema y el header. */
    public static int statusBarColor(Context context) {
        return Ui.isDark(context) ? DARK_TOP : LIGHT_TOP;
    }

    public AppHeader(MainActivity activity) {
        super(activity);
        this.activity = activity;
        setOrientation(VERTICAL);
        setPadding(Ui.dp(activity, 14.0f), Ui.dp(activity, 10.0f), Ui.dp(activity, 14.0f), 0);
        setTag("app_header");

        LinearLayout top = Ui.row(activity);
        top.setGravity(Gravity.CENTER_VERTICAL);

        logoView = new ImageView(activity);
        logoView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(Ui.dp(activity, 36.0f), Ui.dp(activity, 36.0f));
        logoLp.rightMargin = Ui.dp(activity, 10.0f);
        top.addView(logoView, logoLp);

        LinearLayout titles = Ui.column(activity);

        LinearLayout titleRow = Ui.row(activity);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        titleRow.setContentDescription("selector_negocio_header");
        titleRow.setClickable(true);
        titleRow.setFocusable(true);
        titleRow.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                BusinessUi.showPicker(activity);
            }
        });
        titleRow.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    titleView.setTextColor(titlePressedColor());
                    businessChevron.setTextColor(chevronPressedColor());
                } else if (action == MotionEvent.ACTION_UP
                        || action == MotionEvent.ACTION_CANCEL) {
                    titleView.setTextColor(titleNormalColor());
                    businessChevron.setTextColor(chevronNormalColor());
                }
                return false;
            }
        });

        titleView = new TextView(activity);
        titleView.setTextSize(2, 17.5f);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        titleView.setContentDescription("header_titulo");
        titleRow.addView(titleView, new LinearLayout.LayoutParams(0, -2, 1.0f));

        businessChevron = Ui.faIcon(activity, "\uf078", 0, 12.0f);
        businessChevron.setGravity(Gravity.CENTER);
        businessChevron.setContentDescription("header_selector_flecha");
        LinearLayout.LayoutParams chevronLp = new LinearLayout.LayoutParams(
                Ui.dp(activity, 24.0f), Ui.dp(activity, 24.0f));
        chevronLp.leftMargin = Ui.dp(activity, 6.0f);
        titleRow.addView(businessChevron, chevronLp);
        titles.addView(titleRow, new LinearLayout.LayoutParams(-1, -2));

        dateView = new TextView(activity);
        dateView.setTextSize(2, 11.5f);
        dateView.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        dateView.setMaxLines(2);
        dateView.setEllipsize(TextUtils.TruncateAt.END);
        dateView.setContentDescription("header_fecha");
        LinearLayout.LayoutParams dateLp = new LinearLayout.LayoutParams(-1, -2);
        dateLp.topMargin = Ui.dp(activity, 1.0f);
        titles.addView(dateView, dateLp);

        LinearLayout.LayoutParams titlesLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        top.addView(titles, titlesLp);

        LinearLayout actions = Ui.row(activity);
        actions.setGravity(Gravity.CENTER_VERTICAL);

        themeButton = actionButton("\uf185", "cambiar_tema", new OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleTheme();
            }
        });
        actions.addView(themeButton);

        settingsButton = actionButton("\uf013", "abrir_ajustes", new OnClickListener() {
            @Override
            public void onClick(View v) {
                activity.show(6);
            }
        });
        actions.addView(settingsButton);

        reportsButton = actionButton("\uf201", "abrir_reportes", new OnClickListener() {
            @Override
            public void onClick(View v) {
                activity.openReports();
            }
        });
        actions.addView(reportsButton);

        top.addView(actions);
        addView(top, new LinearLayout.LayoutParams(-1, -2));

        userBox = Ui.row(activity);
        userBox.setGravity(Gravity.CENTER_VERTICAL);
        userBox.setPadding(Ui.dp(activity, 14.0f), Ui.dp(activity, 8.0f), Ui.dp(activity, 8.0f), Ui.dp(activity, 8.0f));
        userBox.setContentDescription("header_usuario");

        LinearLayout userInfo = Ui.column(activity);
        userNameView = Ui.tv(activity, "", 13.5f, 0, true);
        userNameView.setSingleLine(true);
        userNameView.setEllipsize(TextUtils.TruncateAt.END);
        userInfo.addView(userNameView);

        userRoleView = Ui.tv(activity, "", 12.0f, 0, false);
        userRoleView.setSingleLine(true);
        userRoleView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams roleLp = new LinearLayout.LayoutParams(-1, -2);
        roleLp.topMargin = Ui.dp(activity, 1.0f);
        userInfo.addView(userRoleView, roleLp);
        userBox.addView(userInfo, new LinearLayout.LayoutParams(0, -2, 1.0f));

        toolsButton = Ui.faIcon(activity, "\uf552", 0, 16.0f);
        toolsButton.setGravity(Gravity.CENTER);
        toolsButton.setContentDescription("abrir_herramientas");
        toolsButton.setClickable(true);
        toolsButton.setFocusable(true);
        toolsButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                ToolsModal.show(activity);
            }
        });
        LinearLayout.LayoutParams toolsLp = new LinearLayout.LayoutParams(Ui.dp(activity, 38.0f), Ui.dp(activity, 38.0f));
        toolsLp.leftMargin = Ui.dp(activity, 8.0f);
        userBox.addView(toolsButton, toolsLp);

        usersButton = Ui.faIcon(activity, "\uf0c0", 0, 16.0f);
        usersButton.setGravity(Gravity.CENTER);
        usersButton.setContentDescription("abrir_usuarios");
        usersButton.setClickable(true);
        usersButton.setFocusable(true);
        usersButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                activity.show(5);
            }
        });
        LinearLayout.LayoutParams usersLp = new LinearLayout.LayoutParams(Ui.dp(activity, 38.0f), Ui.dp(activity, 38.0f));
        usersLp.leftMargin = Ui.dp(activity, 8.0f);
        userBox.addView(usersButton, usersLp);

        logoutButton = Ui.faIcon(activity, "\uf2f5", 0, 16.0f);
        logoutButton.setGravity(Gravity.CENTER);
        logoutButton.setContentDescription("cerrar_sesion_header");
        logoutButton.setClickable(true);
        logoutButton.setFocusable(true);
        logoutButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                activity.confirmExit();
            }
        });
        LinearLayout.LayoutParams logoutLp = new LinearLayout.LayoutParams(Ui.dp(activity, 38.0f), Ui.dp(activity, 38.0f));
        logoutLp.leftMargin = Ui.dp(activity, 8.0f);
        userBox.addView(logoutButton, logoutLp);

        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(-1, -2);
        pillLp.topMargin = Ui.dp(activity, 8.0f);
        pillLp.bottomMargin = Ui.dp(activity, 10.0f);
        addView(userBox, pillLp);

        accentLine = new View(activity);
        addView(accentLine, new LinearLayout.LayoutParams(-1, Ui.dp(activity, 2.0f)));

        refreshHeader();
    }

    private TextView actionButton(String glyph, String description, OnClickListener listener) {
        TextView button = Ui.faIcon(activity, glyph, 0, 16.0f);
        button.setGravity(Gravity.CENTER);
        button.setContentDescription(description);
        button.setClickable(true);
        button.setFocusable(true);
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Ui.dp(activity, 34.0f), Ui.dp(activity, 34.0f));
        lp.leftMargin = Ui.dp(activity, 6.0f);
        button.setLayoutParams(lp);
        return button;
    }

    public void refreshHeader() {
        boolean dark = Ui.isDark(activity);
        int top = dark ? DARK_TOP : LIGHT_TOP;
        int bottom = dark ? DARK_BOTTOM : LIGHT_BOTTOM;
        int titleColor = dark ? DARK_TITLE : LIGHT_TITLE;
        int muted = dark ? DARK_MUTED : LIGHT_MUTED;
        int gold = dark ? DARK_GOLD : LIGHT_GOLD;
        int pillBg = dark ? DARK_PILL_BG : LIGHT_PILL_BG;
        int pillBorder = dark ? DARK_PILL_BORDER : LIGHT_PILL_BORDER;
        int icon = dark ? DARK_ICON : LIGHT_ICON;
        int actionBg = dark ? DARK_ACTION_BG : LIGHT_ACTION_BG;
        int ripple = dark ? DARK_RIPPLE : LIGHT_RIPPLE;

        setBackground(Ui.gradient(activity, top, bottom, 0.0f));
        logoView.setImageResource(dark ? R.drawable.logo_tema_dark : R.drawable.logo_tema_light);
        userBox.setBackground(Ui.stroke(activity, pillBg, pillBorder, 20.0f, 1.0f));
        accentLine.setBackgroundColor(gold);
        titleView.setTextColor(titleColor);
        businessChevron.setTextColor(dark ? DARK_GOLD : LIGHT_GOLD);
        businessChevron.setBackground(Ui.stroke(activity,
                dark ? 0x33F5B82E : 0x26A66B00,
                dark ? 0x66F5B82E : 0x55A66B00, 12.0f, 1.0f));
        dateView.setTextColor(muted);
        userNameView.setTextColor(dark ? DARK_TITLE : LIGHT_PILL_TEXT);
        userRoleView.setTextColor(dark ? DARK_ROLE : LIGHT_PILL_ROLE);
        themeButton.setTextColor(gold);
        settingsButton.setTextColor(icon);
        reportsButton.setTextColor(icon);
        usersButton.setTextColor(icon);
        usersButton.setBackground(Ui.ripple(activity,
                dark ? actionBg : LIGHT_PILL_ACTION_BG, 12.0f,
                dark ? ripple : LIGHT_PILL_RIPPLE));
        toolsButton.setTextColor(dark ? DARK_TITLE : LIGHT_PILL_ICON);
        toolsButton.setBackground(Ui.ripple(activity,
                dark ? actionBg : LIGHT_PILL_ACTION_BG, 12.0f,
                dark ? ripple : LIGHT_PILL_RIPPLE));
        logoutButton.setTextColor(dark ? DARK_ROLE : LIGHT_PILL_ICON);
        themeButton.setBackground(Ui.ripple(activity, actionBg, 11.0f, ripple));
        settingsButton.setBackground(Ui.ripple(activity, actionBg, 11.0f, ripple));
        reportsButton.setBackground(Ui.ripple(activity, actionBg, 11.0f, ripple));
        logoutButton.setBackground(Ui.ripple(activity,
                dark ? actionBg : LIGHT_PILL_ACTION_BG, 12.0f,
                dark ? ripple : LIGHT_PILL_RIPPLE));

        Db db = Db.get(activity);
        String business = db.business();
        if (business == null || business.trim().isEmpty()) {
            business = "Mi Negocio";
        }
        SpannableStringBuilder title = new SpannableStringBuilder();
        title.append(business);
        title.setSpan(new StyleSpan(Typeface.BOLD), 0, title.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        titleView.setText(title);
        BusinessManager.BusinessType businessType =
                BusinessManager.typeInfoOf(activity, BusinessManager.activeId(activity));
        businessChevron.setText(businessType.icon);

        dateView.setText(longDate() + " * v." + License.version(activity) + " b" + BuildConfig.APP_BUILD);

        UserStore.User user = UserStore.currentUser(activity);
        if (user == null) {
            userNameView.setText("USUARIO ·");
            userRoleView.setText("");
        } else {
            String name = user.name == null ? "" : user.name.toUpperCase(new Locale("es", "ES"));
            userNameView.setText(name + " ·");
            userRoleView.setText(user.role());
        }

        themeButton.setText(dark ? "\uf185" : "\uf186");
        themeButton.setContentDescription(dark ? "cambiar_a_tema_claro" : "cambiar_a_tema_oscuro");
    }

    private void toggleTheme() {
        Ui.setThemeMode(activity, Ui.isDark(activity) ? "light" : "dark");
        activity.applyThemeInPlace();
    }

    private static String longDate() {
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(Db.today());
            if (date == null) {
                date = new Date();
            }
            String formatted = new SimpleDateFormat("d/MMM/yyyy", new Locale("es", "ES"))
                    .format(date);
            return formatted;
        } catch (Exception e) {
            return Db.today();
        }
    }
}
