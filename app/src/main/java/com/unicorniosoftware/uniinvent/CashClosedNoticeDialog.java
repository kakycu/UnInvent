package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.Dialog;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CashClosedNoticeDialog {
    public static void show(Activity activity, String extraMessage, Runnable onGoToCash) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        int dp14 = Ui.dp(activity, 14f);
        int dp12 = Ui.dp(activity, 12f);
        int dp10 = Ui.dp(activity, 10f);
        boolean dark = Ui.isDark(activity);

        final int MODAL_BG = dark ? 0xFF16161F : 0xFFFFFFFF;
        final int TEXT_MAIN = dark ? 0xFFF1F2F6 : 0xFF1F2937;
        final int TEXT_MUTED = dark ? 0xFF8B8D98 : 0xFF6B7280;
        final int LABEL = 0xFFF59E0B;
        final int WARNING = 0xFFF59E0B;
        final int WARNING_SOFT = dark ? 0x1FF59E0B : 0x1FF59E0B;
        final int WARNING_BORDER = dark ? 0x47F59E0B : 0x47F59E0B;
        final int DATE_COLOR = 0xFF38BDF8;
        final int DATE_SOFT = dark ? 0x2438BDF8 : 0x2438BDF8;
        final int DANGER = 0xFFEF4444;
        final int SUCCESS = 0xFF16A34A;
        final int SUCCESS2 = 0xFF15803D;
        final int MODAL_STROKE = dark ? 0x14FFFFFF : 0x1A000000;
        final int HEADER_BG = dark ? 0x05FFFFFF : 0x05000000;
        final int BTN_CANCEL_BG = dark ? 0x0FFFFFFF : 0x0F000000;
        final int BTN_CANCEL_STROKE = dark ? 0x1AFFFFFF : 0x1A000000;
        final int BTN_CANCEL_PRESSED = dark ? 0x1AFFFFFF : 0x1A000000;

        // fecha completa capitalizada
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", new Locale("es", "ES"));
        String fecha = sdf.format(new Date());
        if (fecha.length() > 0) {
            fecha = fecha.substring(0, 1).toUpperCase() + fecha.substring(1);
        }

        LinearLayout modal = new LinearLayout(activity);
        modal.setOrientation(LinearLayout.VERTICAL);
        android.graphics.drawable.GradientDrawable modalBg = new android.graphics.drawable.GradientDrawable();
        modalBg.setColor(MODAL_BG);
        modalBg.setCornerRadius(Ui.dp(activity, 16f));
        modalBg.setStroke(Ui.dp(activity, 1f), MODAL_STROKE);
        modal.setBackground(modalBg);

        // Header
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp12, dp10, dp12, dp10);
        android.graphics.drawable.GradientDrawable headerBg = new android.graphics.drawable.GradientDrawable();
        headerBg.setColor(HEADER_BG);
        header.setBackground(headerBg);

        TextView headerIcon = Ui.faIcon(activity, "\uf4b2", 0xFFFFFFFF, 14f);
        headerIcon.setGravity(Gravity.CENTER);
        android.graphics.drawable.GradientDrawable iconBg = new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR, new int[]{0xFFA855F7, 0xFF7E22CE});
        iconBg.setCornerRadius(Ui.dp(activity, 8f));
        headerIcon.setBackground(iconBg);
        LinearLayout.LayoutParams hiLp = new LinearLayout.LayoutParams(Ui.dp(activity, 30f), Ui.dp(activity, 30f));
        hiLp.rightMargin = Ui.dp(activity, 9f);
        header.addView(headerIcon, hiLp);

        TextView headerTitle = Ui.tv(activity, "Caja cerrada", 13.6f, TEXT_MAIN, true);
        header.addView(headerTitle, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView closeBtn = Ui.faIcon(activity, "\uf00d", TEXT_MUTED, 15.2f);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setClickable(true);
        closeBtn.setFocusable(true);
        android.graphics.drawable.StateListDrawable closeStates = new android.graphics.drawable.StateListDrawable();
        android.graphics.drawable.GradientDrawable closePressed = new android.graphics.drawable.GradientDrawable();
        closePressed.setColor(DANGER);
        closePressed.setCornerRadius(Ui.dp(activity, 8f));
        android.graphics.drawable.GradientDrawable closeNormal = new android.graphics.drawable.GradientDrawable();
        closeNormal.setColor(0x00000000);
        closeNormal.setCornerRadius(Ui.dp(activity, 8f));
        closeStates.addState(new int[]{android.R.attr.state_pressed}, closePressed);
        closeStates.addState(new int[]{}, closeNormal);
        closeBtn.setBackground(closeStates);
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        header.addView(closeBtn, new LinearLayout.LayoutParams(Ui.dp(activity, 36f), Ui.dp(activity, 36f)));
        modal.addView(header);

        // Body
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp12, dp14, dp12, dp12);

        // Notice card
        LinearLayout notice = new LinearLayout(activity);
        notice.setOrientation(LinearLayout.HORIZONTAL);
        notice.setPadding(dp12, dp12, dp12, dp12);
        android.graphics.drawable.GradientDrawable noticeBg = new android.graphics.drawable.GradientDrawable();
        noticeBg.setColor(WARNING_SOFT);
        noticeBg.setCornerRadius(Ui.dp(activity, 12f));
        noticeBg.setStroke(Ui.dp(activity, 1f), WARNING_BORDER);
        notice.setBackground(noticeBg);

        TextView noticeIcon = Ui.faIcon(activity, "\uf071", WARNING, 16f);
        noticeIcon.setGravity(Gravity.CENTER);
        android.graphics.drawable.GradientDrawable niBg = new android.graphics.drawable.GradientDrawable();
        niBg.setColor(0x33F59E0B);
        niBg.setCornerRadius(Ui.dp(activity, 10f));
        noticeIcon.setBackground(niBg);
        LinearLayout.LayoutParams niLp = new LinearLayout.LayoutParams(Ui.dp(activity, 36f), Ui.dp(activity, 36f));
        niLp.rightMargin = Ui.dp(activity, 11f);
        notice.addView(noticeIcon, niLp);

        LinearLayout noticeContent = new LinearLayout(activity);
        noticeContent.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams ncLp = new LinearLayout.LayoutParams(0, -2, 1f);
        notice.addView(noticeContent, ncLp);

        TextView noticeTitle = Ui.tv(activity, "No puedes efectuar ventas para el día:", 13.8f, 0xFFFCD34D, true);
        noticeContent.addView(noticeTitle);

        TextView dateHighlight = Ui.tv(activity, fecha, 13.8f, DATE_COLOR, true);
        android.graphics.drawable.GradientDrawable dateBg = new android.graphics.drawable.GradientDrawable();
        dateBg.setColor(DATE_SOFT);
        dateBg.setCornerRadius(Ui.dp(activity, 6f));
        dateBg.setStroke(Ui.dp(activity, 1f), 0x4D38BDF8);
        dateHighlight.setBackground(dateBg);
        dateHighlight.setPadding(Ui.dp(activity, 6f), Ui.dp(activity, 1f), Ui.dp(activity, 6f), Ui.dp(activity, 1f));
        LinearLayout.LayoutParams dhLp = new LinearLayout.LayoutParams(-2, -2);
        dhLp.topMargin = Ui.dp(activity, 4f);
        noticeContent.addView(dateHighlight, dhLp);

        TextView noticeText = Ui.tv(activity, "hasta tanto no abras la Caja.", 12.5f, TEXT_MAIN, false);
        LinearLayout.LayoutParams ntLp = new LinearLayout.LayoutParams(-1, -2);
        ntLp.topMargin = Ui.dp(activity, 5f);
        noticeContent.addView(noticeText, ntLp);

        if (extraMessage != null && !extraMessage.trim().isEmpty()) {
            TextView extra = Ui.tv(activity, extraMessage, 12f, TEXT_MUTED, false);
            LinearLayout.LayoutParams exLp = new LinearLayout.LayoutParams(-1, -2);
            exLp.topMargin = Ui.dp(activity, 4f);
            noticeContent.addView(extra, exLp);
        }

        body.addView(notice);

        // Action group
        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(-1, -2);
        actLp.topMargin = Ui.dp(activity, 10f);
        body.addView(actions, actLp);

        LinearLayout cancelBtn = new LinearLayout(activity);
        cancelBtn.setOrientation(LinearLayout.HORIZONTAL);
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setPadding(0, Ui.dp(activity, 12f), 0, Ui.dp(activity, 12f));
        android.graphics.drawable.GradientDrawable cancelBg = new android.graphics.drawable.GradientDrawable();
        cancelBg.setColor(BTN_CANCEL_BG);
        cancelBg.setCornerRadius(Ui.dp(activity, 11f));
        cancelBg.setStroke(Ui.dp(activity, 1f), BTN_CANCEL_STROKE);
        android.graphics.drawable.StateListDrawable cancelStates = new android.graphics.drawable.StateListDrawable();
        android.graphics.drawable.GradientDrawable cancelPressed = new android.graphics.drawable.GradientDrawable();
        cancelPressed.setColor(BTN_CANCEL_PRESSED);
        cancelPressed.setCornerRadius(Ui.dp(activity, 11f));
        cancelPressed.setStroke(Ui.dp(activity, 1f), BTN_CANCEL_STROKE);
        cancelStates.addState(new int[]{android.R.attr.state_pressed}, cancelPressed);
        cancelStates.addState(new int[]{}, cancelBg);
        cancelBtn.setBackground(cancelStates);
        cancelBtn.setClickable(true);
        cancelBtn.setFocusable(true);
        TextView cancelIcon = Ui.faIcon(activity, "\uf00d", TEXT_MAIN, 13f);
        cancelIcon.setPadding(0, 0, Ui.dp(activity, 7f), 0);
        cancelBtn.addView(cancelIcon);
        TextView cancelLabel = Ui.tv(activity, "CANCELAR", 13.6f, TEXT_MAIN, true);
        cancelBtn.addView(cancelLabel);
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0, -2, 1f);
        cancelLp.rightMargin = Ui.dp(activity, 8f);
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        actions.addView(cancelBtn, cancelLp);

        LinearLayout goBtn = new LinearLayout(activity);
        goBtn.setOrientation(LinearLayout.HORIZONTAL);
        goBtn.setGravity(Gravity.CENTER);
        goBtn.setPadding(0, Ui.dp(activity, 12f), 0, Ui.dp(activity, 12f));
        android.graphics.drawable.GradientDrawable goBg = new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR, new int[]{SUCCESS, SUCCESS2});
        goBg.setCornerRadius(Ui.dp(activity, 11f));
        android.graphics.drawable.StateListDrawable goStates = new android.graphics.drawable.StateListDrawable();
        android.graphics.drawable.GradientDrawable goPressed = new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR, new int[]{0xFF22C55E, 0xFF16A34A});
        goPressed.setCornerRadius(Ui.dp(activity, 11f));
        goStates.addState(new int[]{android.R.attr.state_pressed}, goPressed);
        goStates.addState(new int[]{}, goBg);
        goBtn.setBackground(goStates);
        goBtn.setClickable(true);
        goBtn.setFocusable(true);
        TextView goIcon = Ui.faIcon(activity, "\uf788", 0xFFFFFFFF, 13f);
        goIcon.setPadding(0, 0, Ui.dp(activity, 7f), 0);
        goBtn.addView(goIcon);
        TextView goLabel = Ui.tv(activity, "IR A CAJA", 13.6f, 0xFFFFFFFF, true);
        goBtn.addView(goLabel);
        LinearLayout.LayoutParams goLp = new LinearLayout.LayoutParams(0, -2, 1f);
        goBtn.setOnClickListener(v -> {
            dialog.dismiss();
            if (onGoToCash != null) onGoToCash.run();
        });
        actions.addView(goBtn, goLp);

        modal.addView(body);

        FrameLayout wrapper = new FrameLayout(activity);
        wrapper.setBackgroundColor(0x66000000);
        wrapper.setPadding(dp14, dp14, dp14, dp14);
        FrameLayout.LayoutParams modalLp = new FrameLayout.LayoutParams(Ui.dp(activity, 320f), FrameLayout.LayoutParams.WRAP_CONTENT);
        modalLp.gravity = Gravity.CENTER;
        wrapper.addView(modal, modalLp);

        dialog.setContentView(wrapper);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0x00000000));
        }
        dialog.show();
    }
}
