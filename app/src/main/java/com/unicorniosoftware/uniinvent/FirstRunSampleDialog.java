package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.text.TextUtils;

public final class FirstRunSampleDialog {

    private FirstRunSampleDialog() {
    }

    public static void show(final Activity activity, final UserStore.User admin, final Runnable onComplete) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface d) {
                if (onComplete != null) onComplete.run();
            }
        });

        final int MODAL_BG = 0xFF16161F;
        final int TEXT_MAIN = 0xFFF1F2F6;
        final int TEXT_MUTED = 0xFF8B8D98;
        final int ACCENT = 0xFFA855F7;
        final int ACCENT_SOFT = 0x24A855F7;
        final int LABEL = 0xFFF59E0B;
        final int ROW_BG = 0x09FFFFFF;
        final int ROW_BORDER = 0x12FFFFFF;
        final int SUCCESS = 0xFF16A34A;
        final int SUCCESS2 = 0xFF15803D;

        int pad14 = Ui.dp(activity, 14.0f);
        int pad12 = Ui.dp(activity, 12.0f);
        int pad10 = Ui.dp(activity, 10.0f);

        // Modal container
        LinearLayout modal = new LinearLayout(activity);
        modal.setOrientation(LinearLayout.VERTICAL);
        android.graphics.drawable.GradientDrawable modalBg = new android.graphics.drawable.GradientDrawable();
        modalBg.setColor(MODAL_BG);
        modalBg.setCornerRadius(Ui.dp(activity, 16.0f));
        modalBg.setStroke(Ui.dp(activity, 1.0f), 0x14FFFFFF);
        modal.setBackground(modalBg);

        // Header
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(pad12, pad10, pad12, pad10);
        android.graphics.drawable.GradientDrawable headerBg = new android.graphics.drawable.GradientDrawable();
        headerBg.setColor(0x05FFFFFF);
        header.setBackground(headerBg);

        TextView headerIcon = Ui.faIcon(activity, "\uf72b", 0xFFFFFFFF, 14.0f);
        headerIcon.setGravity(Gravity.CENTER);
        android.graphics.drawable.GradientDrawable iconBg = new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR, new int[]{0xFFA855F7, 0xFF7E22CE});
        iconBg.setCornerRadius(Ui.dp(activity, 8.0f));
        headerIcon.setBackground(iconBg);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(Ui.dp(activity, 30.0f), Ui.dp(activity, 30.0f));
        iconLp.rightMargin = Ui.dp(activity, 9.0f);
        header.addView(headerIcon, iconLp);

        TextView headerTitle = Ui.tv(activity, "Primer inicio", 13.6f, TEXT_MAIN, true);
        headerTitle.setSingleLine(true);
        headerTitle.setEllipsize(TextUtils.TruncateAt.END);
        header.addView(headerTitle, new LinearLayout.LayoutParams(0, -2, 1.0f));

        TextView closeBtn = Ui.faIcon(activity, "\uf00d", TEXT_MUTED, 15.2f);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setClickable(true);
        closeBtn.setFocusable(true);
        closeBtn.setContentDescription("Cerrar");
        android.graphics.drawable.GradientDrawable closeBg = new android.graphics.drawable.GradientDrawable();
        closeBg.setCornerRadius(Ui.dp(activity, 8.0f));
        closeBtn.setBackground(closeBg);
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                if (onComplete != null) onComplete.run();
            }
        });
        header.addView(closeBtn, new LinearLayout.LayoutParams(Ui.dp(activity, 36.0f), Ui.dp(activity, 36.0f)));
        modal.addView(header);

        // Body
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(pad12, pad12, pad12, pad12);

        // welcome box
        LinearLayout welcomeBox = new LinearLayout(activity);
        welcomeBox.setOrientation(LinearLayout.VERTICAL);
        welcomeBox.setGravity(Gravity.CENTER_HORIZONTAL);
        welcomeBox.setPadding(0, Ui.dp(activity, 4.0f), 0, Ui.dp(activity, 2.0f));

        LinearLayout badge = new LinearLayout(activity);
        badge.setOrientation(LinearLayout.HORIZONTAL);
        badge.setGravity(Gravity.CENTER);
        badge.setPadding(Ui.dp(activity, 10.0f), Ui.dp(activity, 4.0f), Ui.dp(activity, 10.0f), Ui.dp(activity, 4.0f));
        android.graphics.drawable.GradientDrawable badgeBg = new android.graphics.drawable.GradientDrawable();
        badgeBg.setColor(ACCENT_SOFT);
        badgeBg.setCornerRadius(Ui.dp(activity, 999.0f));
        badgeBg.setStroke(Ui.dp(activity, 1.0f), 0x40A855F7);
        badge.setBackground(badgeBg);
        TextView badgeStar = Ui.faIcon(activity, "\uf005", ACCENT, 11.0f);
        badgeStar.setPadding(0, 0, Ui.dp(activity, 6.0f), 0);
        badge.addView(badgeStar);
        badge.addView(Ui.tv(activity, "Bienvenido", 10.9f, ACCENT, true));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(-2, -2);
        badgeLp.bottomMargin = Ui.dp(activity, 7.0f);
        badgeLp.gravity = Gravity.CENTER_HORIZONTAL;
        welcomeBox.addView(badge, badgeLp);

        TextView welcomeTitle = Ui.tv(activity, "Es tu primera vez en la app", 15.7f, TEXT_MAIN, true);
        welcomeTitle.setGravity(Gravity.CENTER);
        welcomeBox.addView(welcomeTitle);

        TextView welcomeSub = Ui.tv(activity, "¿Quieres crear datos de ejemplo para probar el sistema o prefieres empezar con todo vacío?", 12.5f, TEXT_MUTED, false);
        welcomeSub.setGravity(Gravity.CENTER);
        welcomeSub.setLineSpacing(Ui.dp(activity, 2.0f), 1.1f);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-1, -2);
        subLp.topMargin = Ui.dp(activity, 4.0f);
        welcomeBox.addView(welcomeSub, subLp);

        body.addView(welcomeBox);

        // sample card
        LinearLayout sampleCard = new LinearLayout(activity);
        sampleCard.setOrientation(LinearLayout.VERTICAL);
        sampleCard.setPadding(pad12, pad10, pad12, pad10);
        android.graphics.drawable.GradientDrawable sampleBg = new android.graphics.drawable.GradientDrawable();
        sampleBg.setColor(ROW_BG);
        sampleBg.setCornerRadius(Ui.dp(activity, 10.0f));
        sampleBg.setStroke(Ui.dp(activity, 1.0f), ROW_BORDER);
        sampleCard.setBackground(sampleBg);
        LinearLayout.LayoutParams sampleCardLp = new LinearLayout.LayoutParams(-1, -2);
        sampleCardLp.topMargin = Ui.dp(activity, 10.0f);
        body.addView(sampleCard, sampleCardLp);

        LinearLayout sampleHeader = new LinearLayout(activity);
        sampleHeader.setOrientation(LinearLayout.HORIZONTAL);
        sampleHeader.setGravity(Gravity.CENTER_VERTICAL);
        sampleHeader.setPadding(0, 0, 0, Ui.dp(activity, 7.0f));
        TextView sampleHeaderIcon = Ui.faIcon(activity, "\uf49e", LABEL, 12.0f);
        sampleHeaderIcon.setPadding(0, 0, Ui.dp(activity, 7.0f), 0);
        sampleHeader.addView(sampleHeaderIcon);
        sampleHeader.addView(Ui.tv(activity, "Incluye datos de ejemplo", 11.5f, LABEL, true));
        sampleCard.addView(sampleHeader);

        // 2x2 grid
        LinearLayout row1 = new LinearLayout(activity);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.addView(sampleItem(activity, "\uf468", "Productos"));
        row1.addView(sampleItem(activity, "\uf3f5", "Ventas"));
        sampleCard.addView(row1);
        LinearLayout row2 = new LinearLayout(activity);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.addView(sampleItem(activity, "\uf0c0", "Clientes"));
        row2.addView(sampleItem(activity, "\uf200", "Reportes"));
        sampleCard.addView(row2);

        // choice group
        LinearLayout choiceGroup = new LinearLayout(activity);
        choiceGroup.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams cgLp = new LinearLayout.LayoutParams(-1, -2);
        cgLp.topMargin = Ui.dp(activity, 10.0f);
        // choiceGroup se agrega al body al final, despues de sus botones.

        // primary button
        LinearLayout primaryRow = choiceButtonRow(activity, true, "\uf72b", "Crear datos de ejemplo (Recomendado)");
        primaryRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                                dialog.dismiss();
                DemoDataProgressDialog.show(activity, new DemoDataProgressDialog.Runner() {
                    @Override
                    public void run(DemoDataProgressDialog.Progress progress) {
                        SettingsScreen.createDemoData(activity, false, progress);
                    }
                }, onComplete);
            }
        });
        choiceGroup.addView(primaryRow);

        LinearLayout secondaryRow = choiceButtonRow(activity, false, "\uf07c", "Empezar desde cero");
        secondaryRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                if (onComplete != null) onComplete.run();
            }
        });
        LinearLayout.LayoutParams secLp = new LinearLayout.LayoutParams(-1, -2);
        secLp.topMargin = Ui.dp(activity, 8.0f);
        choiceGroup.addView(secondaryRow, secLp);

        // Boton naranja: Importar un respaldo
        LinearLayout importRow = new LinearLayout(activity);
        importRow.setOrientation(LinearLayout.HORIZONTAL);
        importRow.setGravity(Gravity.CENTER);
        importRow.setPadding(Ui.dp(activity, 12.0f), Ui.dp(activity, 10.0f), Ui.dp(activity, 12.0f), Ui.dp(activity, 10.0f));
        importRow.setMinimumHeight(Ui.dp(activity, 46.0f));
        importRow.setClickable(true);
        importRow.setFocusable(true);
        android.graphics.drawable.GradientDrawable importBg = new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR, new int[]{0xFFF97316, 0xFFEA580C});
        importBg.setCornerRadius(Ui.dp(activity, 11.0f));
        importRow.setBackground(importBg);
        TextView importIcon = Ui.faIcon(activity, "\uf0e2", 0xFFFFFFFF, 13.0f);
        importIcon.setPadding(0, 0, Ui.dp(activity, 8.0f), 0);
        importRow.addView(importIcon);
        importRow.addView(Ui.tv(activity, "Importar un respaldo", 13.8f, 0xFFFFFFFF, true));
        LinearLayout.LayoutParams importLp = new LinearLayout.LayoutParams(-1, -2);
        importLp.topMargin = Ui.dp(activity, 8.0f);
        importRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                if (activity instanceof AuthActivity) {
                    ((AuthActivity) activity).openBackupModal(true);
                }
            }
        });
        choiceGroup.addView(importRow, importLp);

        body.addView(choiceGroup, cgLp);
        modal.addView(body);

        // Footer
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setPadding(pad10, Ui.dp(activity, 8.0f), pad10, Ui.dp(activity, 8.0f));
        android.graphics.drawable.GradientDrawable footerBg = new android.graphics.drawable.GradientDrawable();
        footerBg.setColor(0x26000000);
        footer.setBackground(footerBg);

        TextView footerNote = Ui.tv(activity, "Podrás cambiarlo en Ajustes", 13.1f, TEXT_MUTED, false);
        footerNote.setPadding(Ui.dp(activity, 4.0f), 0, 0, 0);
        footer.addView(footerNote, new LinearLayout.LayoutParams(0, -2, 1.0f));

        android.graphics.drawable.GradientDrawable btnCloseBg = new android.graphics.drawable.GradientDrawable();
        btnCloseBg.setColor(0x12FFFFFF);
        btnCloseBg.setCornerRadius(Ui.dp(activity, 9.0f));
        btnCloseBg.setStroke(Ui.dp(activity, 1.0f), 0x1AFFFFFF);

        LinearLayout btnCloseRow = new LinearLayout(activity);
        btnCloseRow.setOrientation(LinearLayout.HORIZONTAL);
        btnCloseRow.setGravity(Gravity.CENTER);
        btnCloseRow.setPadding(Ui.dp(activity, 12.0f), Ui.dp(activity, 6.0f), Ui.dp(activity, 12.0f), Ui.dp(activity, 6.0f));
        btnCloseRow.setBackground(btnCloseBg);
        btnCloseRow.setClickable(true);
        btnCloseRow.setFocusable(true);
        btnCloseRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                if (onComplete != null) onComplete.run();
            }
        });
        TextView xIcon = Ui.faIcon(activity, "\uf00d", TEXT_MAIN, 12.0f);
        xIcon.setPadding(0, 0, Ui.dp(activity, 6.0f), 0);
        btnCloseRow.addView(xIcon);
        btnCloseRow.addView(Ui.tv(activity, "Ahora no", 12.5f, TEXT_MAIN, false));
        footer.addView(btnCloseRow);

        modal.addView(footer);

        // Wrapper
        FrameLayout wrapper = new FrameLayout(activity);
        wrapper.setBackgroundColor(0xFF0C0C12);
        wrapper.setPadding(pad14, pad14, pad14, pad14);
        FrameLayout.LayoutParams modalLp = new FrameLayout.LayoutParams(Ui.dp(activity, 360.0f), FrameLayout.LayoutParams.WRAP_CONTENT);
        modalLp.gravity = Gravity.CENTER;
        wrapper.addView(modal, modalLp);

        dialog.setContentView(wrapper);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0xFF0C0C12));
        }
        dialog.show();
    }

    private static LinearLayout sampleItem(Activity activity, String icon, String label) {
        LinearLayout item = new LinearLayout(activity);
        item.setOrientation(LinearLayout.HORIZONTAL);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(0, Ui.dp(activity, 3.0f), 0, Ui.dp(activity, 3.0f));
        TextView ic = Ui.faIcon(activity, icon, 0xFFA855F7, 12.5f);
        ic.setPadding(0, 0, Ui.dp(activity, 6.0f), 0);
        item.addView(ic);
        item.addView(Ui.tv(activity, label, 12.2f, 0xFFF1F2F6, false));
        item.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        return item;
    }

    private static LinearLayout choiceButtonRow(Activity activity, boolean primary, String icon, String text) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        row.setPadding(Ui.dp(activity, 12.0f), Ui.dp(activity, 10.0f), Ui.dp(activity, 12.0f), Ui.dp(activity, 10.0f));
        row.setMinimumHeight(Ui.dp(activity, 46.0f));
        row.setClickable(true);
        row.setFocusable(true);
        android.graphics.drawable.GradientDrawable bg;
        if (primary) {
            bg = new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR, new int[]{0xFF16A34A, 0xFF15803D});
            bg.setCornerRadius(Ui.dp(activity, 11.0f));
        } else {
            bg = new android.graphics.drawable.GradientDrawable();
            bg.setColor(0x0DFFFFFF);
            bg.setCornerRadius(Ui.dp(activity, 11.0f));
            bg.setStroke(Ui.dp(activity, 1.0f), 0x1AFFFFFF);
        }
        row.setBackground(bg);
        TextView ic = Ui.faIcon(activity, icon, 0xFFFFFFFF, 13.0f);
        ic.setPadding(0, 0, Ui.dp(activity, 8.0f), 0);
        row.addView(ic);
        TextView tx = Ui.tv(activity, text, 13.8f, 0xFFFFFFFF, true);
        row.addView(tx);
        return row;
    }
}