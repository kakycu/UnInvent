package com.unicorniosoftware.uniinvent;

import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Tarjeta "Tipo de Papel Impresion de tickets" en la pestana Ajustes. */
public final class PaperSettings {
    private static final String TAG_SECTION = "paper_section";
    private static final String TAG_CARD = "paper_card";

    private PaperSettings() {
    }

    public static void attachSection(LinearLayout settingsRoot) {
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
        final LinearLayout column = (LinearLayout) child;
        if (column.findViewWithTag(TAG_CARD) != null) {
            return;
        }
        int businessIndex = -1;
        for (int i = 0; i < column.getChildCount(); i++) {
            if (hasDescription(column.getChildAt(i), "campo_negocio")) {
                businessIndex = i;
                break;
            }
        }
        int insertAt = businessIndex >= 0 ? businessIndex + 1 : Math.min(4, column.getChildCount());

        final TextView selected = Ui.tv(a, ReceiptPaper.label(a), 13.0f, Ui.TEXT, false);
        final TextView chevron = Ui.faIcon(a, "\uf078", Ui.ACCENT, 14.0f);
        final LinearLayout options = Ui.column(a);
        options.setVisibility(View.GONE);
        final boolean[] expanded = {false};

        LinearLayout card = Ui.card(a);
        card.setTag(TAG_CARD);
        card.addView(Ui.tv(a, "Tipo de Papel Impresi\u00f3n de tickets", 14.0f, Ui.TEXT, true));
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(-1, -2);
        hintLp.topMargin = Ui.dp(a, 2.0f);
        card.addView(Ui.tv(a, "Elige el papel para imprimir tickets y comprobantes de venta.", 11.0f, Ui.DIM, false), hintLp);

        final LinearLayout header = Ui.row(a);
        header.setContentDescription("tipo_papel_dropdown");
        header.setBackground(Ui.rippleOutline(a, Ui.CARD2, Ui.HAIR, 12.0f, 587202559));
        header.setPadding(Ui.dp(a, 14.0f), Ui.dp(a, 12.0f), Ui.dp(a, 12.0f), Ui.dp(a, 12.0f));
        header.setClickable(true);
        header.addView(selected, new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout.LayoutParams chevronLp = new LinearLayout.LayoutParams(Ui.dp(a, 28.0f), Ui.dp(a, 28.0f));
        chevronLp.leftMargin = Ui.dp(a, 6.0f);
        header.addView(chevron, chevronLp);
        LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(-1, -2);
        headerLp.topMargin = Ui.dp(a, 10.0f);
        card.addView(header, headerLp);

        final String[][] items = {{"a4", "Carta / A4"}, {"80mm", "Ticket 80mm (Impresora T\u00e9rmica)"}, {"58mm", "Ticket 58mm (Impresora T\u00e9rmica)"}};
        final TextView[] checks = new TextView[items.length];
        for (int i = 0; i < items.length; i++) {
            final String value = items[i][0];
            final LinearLayout optionRow = Ui.row(a);
            optionRow.setContentDescription("tipo_papel_" + value);
            optionRow.setBackground(Ui.ripple(a, Ui.CARD2, 10.0f, 587202559));
            optionRow.setPadding(Ui.dp(a, 12.0f), Ui.dp(a, 10.0f), Ui.dp(a, 12.0f), Ui.dp(a, 10.0f));
            optionRow.setClickable(true);
            final TextView check = Ui.faIcon(a, "\uf111", Ui.DIM, 13.0f);
            check.setPadding(Ui.dp(a, 2.0f), Ui.dp(a, 2.0f), Ui.dp(a, 2.0f), Ui.dp(a, 2.0f));
            LinearLayout.LayoutParams checkLp = new LinearLayout.LayoutParams(Ui.dp(a, 24.0f), Ui.dp(a, 24.0f));
            checkLp.rightMargin = Ui.dp(a, 8.0f);
            optionRow.addView(check, checkLp);
            checks[i] = check;
            optionRow.addView(Ui.tv(a, items[i][1], 13.0f, Ui.TEXT, false), new LinearLayout.LayoutParams(0, -2, 1.0f));
            optionRow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ReceiptPaper.set(a, value);
                    selected.setText(ReceiptPaper.label(a));
                    refreshChecks(checks, items, a);
                    expanded[0] = false;
                    options.setVisibility(View.GONE);
                    chevron.animate().rotation(0.0f).setDuration(200).start();
                    Ui.toast(a, "Tipo de papel: " + ReceiptPaper.label(a));
                }
            });
            LinearLayout.LayoutParams optLp = new LinearLayout.LayoutParams(-1, -2);
            optLp.topMargin = Ui.dp(a, 4.0f);
            options.addView(optionRow, optLp);
        }
        refreshChecks(checks, items, a);
        LinearLayout.LayoutParams optionsLp = new LinearLayout.LayoutParams(-1, -2);
        optionsLp.topMargin = Ui.dp(a, 6.0f);
        card.addView(options, optionsLp);

        header.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                expanded[0] = !expanded[0];
                if (expanded[0]) {
                    options.setVisibility(View.VISIBLE);
                    options.setAlpha(0.0f);
                    options.animate().alpha(1.0f).setDuration(180).start();
                } else {
                    options.setVisibility(View.GONE);
                }
                chevron.animate().rotation(expanded[0] ? 180.0f : 0.0f).setDuration(200).start();
            }
        });

        final TextView section = Ui.section(a, "Impresi\u00f3n de tickets");
        section.setTag(TAG_SECTION);
        LinearLayout.LayoutParams sectionLp = new LinearLayout.LayoutParams(-1, -2);
        sectionLp.topMargin = Ui.dp(a, 22.0f);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
        cardLp.topMargin = Ui.dp(a, 8.0f);
        column.addView(section, insertAt, sectionLp);
        column.addView(card, insertAt + 1, cardLp);
    }

    private static void refreshChecks(TextView[] checks, String[][] items, MainActivity a) {
        String current = ReceiptPaper.get(a);
        for (int i = 0; i < items.length; i++) {
            boolean active = items[i][0].equals(current);
            checks[i].setText(active ? "\uf058" : "\uf111");
            checks[i].setTextColor(active ? Ui.ACCENT : Ui.DIM);
        }
    }

    private static boolean hasDescription(View v, String desc) {
        if (desc.equals(v.getContentDescription())) {
            return true;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                if (hasDescription(g.getChildAt(i), desc)) {
                    return true;
                }
            }
        }
        return false;
    }
}
