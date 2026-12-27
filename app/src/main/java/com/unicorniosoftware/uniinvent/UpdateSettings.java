package com.unicorniosoftware.uniinvent;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/** Preferencias de actualizaciones y tarjeta de ajuste en la pestana Ajustes. */
public final class UpdateSettings {
    private static final String PREFS = "uniinvent_prefs";
    private static final String KEY_AUTO_CHECK = "auto_check_updates";
    private static final String KEY_STOCK_ALERTS = "stock_alerts_enabled";
    private static final String KEY_DEBT_ALERTS = "debt_alerts_enabled";
    private static final String TAG_CARD = "auto_update_card";

    private UpdateSettings() {
    }

    public static boolean autoCheckEnabled(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_AUTO_CHECK, true);
    }

    public static void setAutoCheckEnabled(Context context, boolean enabled) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_AUTO_CHECK, enabled).apply();
    }

    public static boolean stockAlertsEnabled(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_STOCK_ALERTS, true);
    }

    public static void setStockAlertsEnabled(Context context, boolean enabled) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_STOCK_ALERTS, enabled).apply();
    }

    public static boolean debtAlertsEnabled(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_DEBT_ALERTS, true);
    }

    public static void setDebtAlertsEnabled(Context context, boolean enabled) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_DEBT_ALERTS, enabled).apply();
    }

    /** Agrega la tarjeta de Actualizaciones al final de la pestana Ajustes. */
    public static void attachCard(LinearLayout settingsRoot) {
        if (!(settingsRoot.getContext() instanceof MainActivity)) {
            return;
        }
        final MainActivity a = (MainActivity) settingsRoot.getContext();
        if (settingsRoot.getChildCount() == 0) {
            return;
        }
        View first = settingsRoot.getChildAt(0);
        if (!(first instanceof ScrollView) || ((ScrollView) first).getChildCount() == 0) {
            return;
        }
        View child = ((ScrollView) first).getChildAt(0);
        if (!(child instanceof LinearLayout)) {
            return;
        }
        LinearLayout column = (LinearLayout) child;
        if (column.findViewWithTag(TAG_CARD) != null) {
            return;
        }

        LinearLayout.LayoutParams sectionLp = new LinearLayout.LayoutParams(-1, -2);
        sectionLp.topMargin = Ui.dp(a, 22.0f);
        TextView sectionView = Ui.section(a, "Actualizaciones y Notificaciones");
        int insertIndex = column.getChildCount();
        for (int i = 0; i < column.getChildCount(); i++) {
            View childView = column.getChildAt(i);
            if (childView instanceof TextView) {
                CharSequence t = ((TextView) childView).getText();
                if (t != null && t.toString().trim().equalsIgnoreCase("Acerca de")) {
                    insertIndex = i;
                    break;
                }
            }
        }
        column.addView(sectionView, insertIndex, sectionLp);

        LinearLayout card = Ui.card(a);
        card.setTag(TAG_CARD);

        // Version y compilacion instaladas, visibles en la tarjeta de Actualizaciones.
        LinearLayout versionRow = Ui.row(a);
        versionRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
        versionRow.addView(Ui.faIcon(a, "\uf05a", Ui.ACCENT, 14.0f));
        TextView installedVersion = Ui.tv(a, "Versión " + License.version(a)
                + " · Compilación " + AppUpdater.installedBuild(a), 13.0f, Ui.TEXT, true);
        installedVersion.setContentDescription("version_instalada");
        LinearLayout.LayoutParams versionLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        versionLp.leftMargin = Ui.dp(a, 8.0f);
        versionRow.addView(installedVersion, versionLp);
        card.addView(versionRow);

        View versionDivider = Ui.divider(a);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(-1, Ui.dp(a, 1.0f));
        divLp.topMargin = Ui.dp(a, 10.0f);
        divLp.bottomMargin = Ui.dp(a, 10.0f);
        card.addView(versionDivider, divLp);

        LinearLayout row = Ui.row(a);

        row.addView(Ui.faIcon(a, "\uf021", Ui.ACCENT, 14.0f));

        LinearLayout textCol = Ui.column(a);
        textCol.setPadding(Ui.dp(a, 8.0f), 0, 0, 0);
        textCol.addView(Ui.tv(a, "Buscar actualizaciones al iniciar", 14.0f, Ui.TEXT, false));
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-1, -2);
        subLp.topMargin = Ui.dp(a, 2.0f);
        textCol.addView(Ui.tv(a, "Comprueba si hay una version nueva al abrir la aplicacion.", 11.0f, Ui.DIM, false), subLp);
        row.addView(textCol, new LinearLayout.LayoutParams(0, -2, 1.0f));

        Switch sw = new Switch(a);
        sw.setContentDescription("buscar_actualizaciones_al_iniciar");
        Ui.styleSwitch(sw);
        sw.setChecked(autoCheckEnabled(a));
        sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setAutoCheckEnabled(a, isChecked);
            }
        });
        row.addView(sw);
        card.addView(row);

        // Opcion de avisos de stock minimo en el movil.
        LinearLayout stockRow = Ui.row(a);
        stockRow.setPadding(0, Ui.dp(a, 8.0f), 0, 0);

        LinearLayout stockTextCol = Ui.column(a);
        stockTextCol.addView(Ui.tv(a, "\uD83D\uDD14 Aviso de stock mínimo", 14.0f, Ui.TEXT, false));
        LinearLayout.LayoutParams stockSubLp = new LinearLayout.LayoutParams(-1, -2);
        stockSubLp.topMargin = Ui.dp(a, 2.0f);
        stockTextCol.addView(Ui.tv(a, "Activar Avisos en el movil", 11.0f, Ui.DIM, false), stockSubLp);
        stockRow.addView(stockTextCol, new LinearLayout.LayoutParams(0, -2, 1.0f));

        Switch stockSw = new Switch(a);
        stockSw.setContentDescription("aviso_stock_minimo");
        Ui.styleSwitch(stockSw);
        stockSw.setChecked(stockAlertsEnabled(a));
        stockSw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setStockAlertsEnabled(a, isChecked);
            }
        });
        stockRow.addView(stockSw);
        card.addView(stockRow);

        // Opcion de avisos de deudas por vencer en el movil.
        LinearLayout debtRow = Ui.row(a);
        debtRow.setPadding(0, Ui.dp(a, 8.0f), 0, 0);

        LinearLayout debtTextCol = Ui.column(a);
        debtTextCol.addView(Ui.tv(a, "\uD83D\uDCB8 Aviso de deudas por vencer", 14.0f, Ui.TEXT, false));
        LinearLayout.LayoutParams debtSubLp = new LinearLayout.LayoutParams(-1, -2);
        debtSubLp.topMargin = Ui.dp(a, 2.0f);
        debtTextCol.addView(Ui.tv(a, "Activar Avisos en el movil", 11.0f, Ui.DIM, false), debtSubLp);
        debtRow.addView(debtTextCol, new LinearLayout.LayoutParams(0, -2, 1.0f));

        Switch debtSw = new Switch(a);
        debtSw.setContentDescription("aviso_deudas_por_vencer");
        Ui.styleSwitch(debtSw);
        debtSw.setChecked(debtAlertsEnabled(a));
        debtSw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setDebtAlertsEnabled(a, isChecked);
            }
        });
        debtRow.addView(debtSw);
        card.addView(debtRow);

        TextView btnCheck = Ui.button(a, "Buscar Nueva Actualizacion", false, 46.0f);
        btnCheck.setContentDescription("buscar_nueva_actualizacion");
        btnCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AppUpdater.check(a);
            }
        });
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(-1, -2);
        btnLp.topMargin = Ui.dp(a, 12.0f);
        card.addView(btnCheck, btnLp);

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
        cardLp.topMargin = Ui.dp(a, 8.0f);
        column.addView(card, insertIndex + 1, cardLp);
    }
}
