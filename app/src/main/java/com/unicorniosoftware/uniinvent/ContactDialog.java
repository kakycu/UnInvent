package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Modal "Contactar al autor" con el estilo de ventana de Windows 11.
 * Replica el diseno HTML con vistas nativas y respeta el tema claro/oscuro.
 * Version y compilacion se leen del APK instalado, nunca son fijas.
 */
final class ContactDialog {

    private static final String WHATSAPP_1 = "5352712861";
    private static final String WHATSAPP_2 = "5359860773";
    private static final String CORREO = "unicorniosoftwarecuba@gmail.com";
    private static final String CORREO_COPIA = "kakycu@gmail.com";
    private static final String SITIO_WEB = "https://www.unicorniosoftware.gt.tc/";

    private ContactDialog() { }

    static void show(final Activity activity) {
        final boolean dark = Ui.isDark(activity);

        final int cardBg = dark ? 0xFF202020 : 0xFFFFFFFF;
        final int captionBg = dark ? 0xFF2B2B33 : 0xFFF3F3F5;
        final int textColor = dark ? 0xFFFFFFFF : 0xFF1F2937;
        final int captionColor = dark ? 0xFFE6E6E6 : 0xFF202020;
        final int secondary = dark ? 0xFFCFCFCF : 0xFF43474E;
        final int dim = dark ? 0xFF8A8A8A : 0xFF6B7280;
        final int boxBg = dark ? 0xFF2A2A2A : 0xFFF3F4F6;
        final int boxBorder = dark ? 0x0FFFFFFF : 0x14000000;
        final int rowBg = dark ? 0xFF2A2A2A : 0xFFF7F8FA;
        final int rowBorder = dark ? 0x0FFFFFFF : 0x14000000;
        final int itemText = dark ? 0xFFFFFFFF : 0xFF111827;
        final int noteBg = dark ? 0x142B7FFF : 0x142B7FFF;
        final int noteBorder = dark ? 0x332B7FFF : 0x402B7FFF;
        final int noteText = dark ? 0xFFB0C8E8 : 0xFF35538A;
        final int windowBorder = dark ? 0x14FFFFFF : 0x1A000000;
        final int divider = dark ? 0x12FFFFFF : 0x14000000;
        final int secondaryBtnBg = dark ? 0xFF2D2D2D : 0xFFE9EDF2;
        final int secondaryBtnBorder = dark ? 0x14FFFFFF : 0x1A000000;
        final int blue = 0xFF2B7FFF;
        final int whatsapp = 0xFF25D366;

        final AlertDialog dialog = new AlertDialog.Builder(activity).create();

        FrameLayout card = new FrameLayout(activity);
        GradientDrawable cardBgDrawable = new GradientDrawable();
        cardBgDrawable.setColor(cardBg);
        cardBgDrawable.setCornerRadius(Ui.dp(activity, 8));
        cardBgDrawable.setStroke(1, windowBorder);
        card.setBackground(cardBgDrawable);
        card.setClipToOutline(true);
        card.setOutlineProvider(android.view.ViewOutlineProvider.BACKGROUND);

        LinearLayout window = new LinearLayout(activity);
        window.setOrientation(LinearLayout.VERTICAL);
        window.setBackgroundColor(cardBg);
        card.addView(window, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // ==================== BARRA DE TITULO ====================
        LinearLayout caption = new LinearLayout(activity);
        caption.setOrientation(LinearLayout.HORIZONTAL);
        caption.setGravity(Gravity.CENTER_VERTICAL);
        caption.setBackgroundColor(captionBg);
        caption.setPadding(Ui.dp(activity, 14), 0, 0, 0);
        window.addView(caption, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(activity, 40)));

        TextView captionTitle = new TextView(activity);
        captionTitle.setText("UnInvent® v" + License.version(activity)
                + " Compilación " + AppUpdater.installedBuild(activity));
        captionTitle.setTextSize(12.5f);
        captionTitle.setTextColor(captionColor);
        captionTitle.setSingleLine(true);
        captionTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        caption.addView(captionTitle, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView btnX = new TextView(activity);
        btnX.setText("\uf00d");
        btnX.setTypeface(Ui.fa(activity));
        btnX.setTextSize(12f);
        btnX.setTextColor(captionColor);
        btnX.setGravity(Gravity.CENTER);
        btnX.setClickable(true);
        btnX.setBackgroundColor(Color.TRANSPARENT);
        caption.addView(btnX, new LinearLayout.LayoutParams(
                Ui.dp(activity, 46), ViewGroup.LayoutParams.MATCH_PARENT));

        View captionLine = new View(activity);
        captionLine.setBackgroundColor(divider);
        window.addView(captionLine, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(activity, 1))));

        // ==================== CONTENIDO ====================
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(Ui.dp(activity, 24), Ui.dp(activity, 20),
                Ui.dp(activity, 24), Ui.dp(activity, 20));

        final ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        window.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Cabecera: icono + titulo + subtitulo
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lpHeader = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpHeader.bottomMargin = Ui.dp(activity, 16);
        content.addView(header, lpHeader);

        FrameLayout iconBox = new FrameLayout(activity);
        GradientDrawable iconBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF2B7FFF, 0xFF1A5FD4});
        iconBg.setCornerRadius(Ui.dp(activity, 10));
        iconBox.setBackground(iconBg);
        TextView iconGlyph = new TextView(activity);
        iconGlyph.setText("\uf590"); // fa-headset
        iconGlyph.setTypeface(Ui.fa(activity));
        iconGlyph.setTextSize(19f);
        iconGlyph.setTextColor(0xFFFFFFFF);
        iconGlyph.setGravity(Gravity.CENTER);
        iconBox.addView(iconGlyph, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout.LayoutParams lpIcon = new LinearLayout.LayoutParams(
                Ui.dp(activity, 44), Ui.dp(activity, 44));
        lpIcon.rightMargin = Ui.dp(activity, 14);
        header.addView(iconBox, lpIcon);

        LinearLayout titleGroup = new LinearLayout(activity);
        titleGroup.setOrientation(LinearLayout.VERTICAL);
        TextView appName = new TextView(activity);
        appName.setText("¿Necesitas ayuda?");
        appName.setTextSize(16f);
        appName.setTypeface(null, Typeface.BOLD);
        appName.setTextColor(textColor);
        titleGroup.addView(appName);
        TextView appSubtitle = new TextView(activity);
        appSubtitle.setText("Contacta directamente con el autor");
        appSubtitle.setTextSize(12f);
        appSubtitle.setTextColor(dim);
        LinearLayout.LayoutParams lpSub = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpSub.topMargin = Ui.dp(activity, 2);
        titleGroup.addView(appSubtitle, lpSub);
        header.addView(titleGroup, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        content.addView(divider(activity, divider), dividerParams(activity, 0, 16));

        // Autor y compania
        LinearLayout authorBox = new LinearLayout(activity);
        authorBox.setOrientation(LinearLayout.VERTICAL);
        authorBox.setPadding(Ui.dp(activity, 14), Ui.dp(activity, 12),
                Ui.dp(activity, 14), Ui.dp(activity, 12));
        authorBox.setBackground(createBox(activity, boxBg, boxBorder, 6));
        authorBox.addView(authorRow(activity, "\uf508", "Autor:",
                "Ms.C. Franklin Ramos Lamadrid", dim, blue, itemText, dark));
        LinearLayout.LayoutParams lpCompany = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpCompany.topMargin = Ui.dp(activity, 6);
        authorBox.addView(authorRow(activity, "\uf1ad", "Compañía:",
                "Unicornio Software® CUBA.", dim, blue, itemText, dark), lpCompany);
        LinearLayout.LayoutParams lpWeb = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpWeb.topMargin = Ui.dp(activity, 6);
        authorBox.addView(authorRow(activity, "\uf0ac", "Sitio web:",
                SITIO_WEB, dim, blue, itemText, dark, SITIO_WEB), lpWeb);
        LinearLayout.LayoutParams lpAuthorBox = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpAuthorBox.bottomMargin = Ui.dp(activity, 16);
        content.addView(authorBox, lpAuthorBox);

        // WhatsApp
        content.addView(sectionLabel(activity, "\uf232", "WhatsApp", dim));
        LinearLayout waList = new LinearLayout(activity);
        waList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lpWa = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpWa.bottomMargin = Ui.dp(activity, 16);
        content.addView(waList, lpWa);
        addContactItem(activity, waList, "\uf232", whatsapp, "WhatsApp 1", "+53 5271 2861",
                waLink(WHATSAPP_1), rowBg, rowBorder, itemText, dim, blue, dark, true);
        addContactItem(activity, waList, "\uf232", whatsapp, "WhatsApp 2", "+53 5986 0773",
                waLink(WHATSAPP_2), rowBg, rowBorder, itemText, dim, blue, dark, false);

        // Correo
        content.addView(sectionLabel(activity, "\uf0e0", "Correo electrónico", dim));
        LinearLayout mailList = new LinearLayout(activity);
        mailList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lpMail = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpMail.bottomMargin = Ui.dp(activity, 16);
        content.addView(mailList, lpMail);
        addContactItem(activity, mailList, "\uf0e0", blue, "Correo principal", CORREO,
                mailLink(), rowBg, rowBorder, itemText, dim, blue, dark, true);

        // Nota de copia
        LinearLayout note = new LinearLayout(activity);
        note.setOrientation(LinearLayout.HORIZONTAL);
        note.setPadding(Ui.dp(activity, 12), Ui.dp(activity, 10),
                Ui.dp(activity, 12), Ui.dp(activity, 10));
        note.setBackground(createBox(activity, noteBg, noteBorder, 6));
        TextView noteIcon = new TextView(activity);
        noteIcon.setText("\uf05a");
        noteIcon.setTypeface(Ui.fa(activity));
        noteIcon.setTextSize(12f);
        noteIcon.setTextColor(blue);
        LinearLayout.LayoutParams lpNoteIcon = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpNoteIcon.rightMargin = Ui.dp(activity, 8);
        lpNoteIcon.topMargin = Ui.dp(activity, 2);
        note.addView(noteIcon, lpNoteIcon);
        TextView notaView = new TextView(activity);
        SpannableString nota = new SpannableString("El correo se abrirá con copia automática a "
                + CORREO_COPIA + " para garantizar respuesta rápida.");
        int ini = nota.toString().indexOf(CORREO_COPIA);
        nota.setSpan(new StyleSpan(Typeface.BOLD), ini, ini + CORREO_COPIA.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        notaView.setText(nota);
        notaView.setTextSize(11.5f);
        notaView.setTextColor(noteText);
        notaView.setLineSpacing(0, 1.5f);
        note.addView(notaView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        content.addView(note, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // ==================== PIE ====================
        final LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setPadding(Ui.dp(activity, 24), 0, Ui.dp(activity, 24), Ui.dp(activity, 16));
        window.addView(footer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        footer.addView(divider(activity, divider), dividerParams(activity, 0, 16));

        LinearLayout buttons = new LinearLayout(activity);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.END);
        footer.addView(buttons, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView btnClose = button(activity, "\uf00d", "CERRAR",
                secondaryBtnBg, secondaryBtnBorder, textColor);
        buttons.addView(btnClose, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // ==================== ACCIONES ====================
        View.OnClickListener close = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try { dialog.dismiss(); } catch (Exception ignored) { }
            }
        };
        btnX.setOnClickListener(close);
        btnClose.setOnClickListener(close);

        dialog.setView(card);
        dialog.setCancelable(true);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setDimAmount(0.60f);
        }
        dialog.show();
        final int ancho = Math.min(Ui.dp(activity, 480),
                activity.getResources().getDisplayMetrics().widthPixels - Ui.dp(activity, 32));
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ancho, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        // Limita la altura para que el contenido haga scroll en pantallas pequenas
        final int maxAlto = (int) (activity.getResources().getDisplayMetrics().heightPixels * 0.88f);
        card.post(new Runnable() {
            @Override
            public void run() {
                if (dialog.getWindow() == null) return;
                int alto = card.getHeight();
                if (alto > maxAlto) {
                    int chrome = caption.getHeight() + captionLine.getHeight() + footer.getHeight();
                    int scrollMax = Math.max(Ui.dp(activity, 120),
                            maxAlto - chrome);
                    LinearLayout.LayoutParams slp = (LinearLayout.LayoutParams) scroll.getLayoutParams();
                    slp.height = scrollMax;
                    scroll.setLayoutParams(slp);
                    dialog.getWindow().setLayout(ancho, ViewGroup.LayoutParams.WRAP_CONTENT);
                }
            }
        });

        // Animacion de entrada (windowIn)
        card.setAlpha(0f);
        card.setScaleX(0.96f);
        card.setScaleY(0.96f);
        card.setTranslationY(Ui.dp(activity, 8));
        card.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                .setDuration(250).setInterpolator(new DecelerateInterpolator()).start();
    }

    // ==================== AYUDANTES ====================

    private static String waLink(String numero) {
        return "https://wa.me/" + numero;
    }

    private static String mailLink() {
        return "mailto:" + CORREO + "?cc=" + CORREO_COPIA;
    }

    private static LinearLayout authorRow(Activity activity, String glyph, String label, String value,
            int dim, int blue, int textColor, boolean dark) {
        return authorRow(activity, glyph, label, value, dim, blue, textColor, dark, null);
    }

    private static LinearLayout authorRow(final Activity activity, String glyph, String label,
            String value, int dim, int blue, int textColor, boolean dark, final String link) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView icon = new TextView(activity);
        icon.setText(glyph);
        icon.setTypeface(Ui.fa(activity));
        icon.setTextSize(11f);
        icon.setTextColor(blue);
        icon.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpIcon = new LinearLayout.LayoutParams(
                Ui.dp(activity, 16), ViewGroup.LayoutParams.WRAP_CONTENT);
        lpIcon.rightMargin = Ui.dp(activity, 8);
        row.addView(icon, lpIcon);

        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(11f);
        labelView.setTextColor(dim);
        labelView.setAllCaps(true);
        labelView.setLetterSpacing(0.04f);
        LinearLayout.LayoutParams lpLabel = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpLabel.rightMargin = Ui.dp(activity, 6);
        row.addView(labelView, lpLabel);

        TextView valueView = new TextView(activity);
        if (link != null) {
            SpannableString linkText = new SpannableString(value);
            linkText.setSpan(new android.text.style.UnderlineSpan(), 0, value.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            valueView.setText(linkText);
            valueView.setTextColor(blue);
            row.setClickable(true);
            row.setFocusable(true);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    abrirEnlace(activity, link);
                }
            });
            row.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, android.view.MotionEvent event) {
                    int action = event.getAction();
                    if (action == android.view.MotionEvent.ACTION_DOWN) {
                        row.setAlpha(0.7f);
                    } else if (action == android.view.MotionEvent.ACTION_UP
                            || action == android.view.MotionEvent.ACTION_CANCEL) {
                        row.setAlpha(1f);
                    }
                    return false;
                }
            });
        } else {
            valueView.setText(value);
            valueView.setTextColor(textColor);
        }
        valueView.setTextSize(12.5f);
        valueView.setTypeface(null, Typeface.BOLD);
        row.addView(valueView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    private static TextView sectionLabel(Activity activity, String glyph, String text, int dim) {
        TextView label = new TextView(activity);
        Ui.iconText(label, glyph, text.toUpperCase(java.util.Locale.US));
        label.setTextSize(11f);
        label.setTypeface(null, Typeface.BOLD);
        label.setTextColor(dim);
        label.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(activity, 10);
        label.setLayoutParams(lp);
        return label;
    }

    private static void addContactItem(final Activity activity, LinearLayout parent, String glyph,
            int iconColor, String label, String value, final String link, int rowBg, int rowBorder,
            int itemText, int dim, final int blue, boolean dark, boolean first) {
        final LinearLayout item = new LinearLayout(activity);
        item.setOrientation(LinearLayout.HORIZONTAL);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(Ui.dp(activity, 12), Ui.dp(activity, 10),
                Ui.dp(activity, 12), Ui.dp(activity, 10));
        item.setBackground(createBox(activity, rowBg, rowBorder, 6));
        item.setClickable(true);
        item.setFocusable(true);

        FrameLayout iconBox = new FrameLayout(activity);
        GradientDrawable iconBg = new GradientDrawable();
        iconBg.setColor(iconColor);
        iconBg.setCornerRadius(Ui.dp(activity, 6));
        iconBox.setBackground(iconBg);
        TextView iconGlyph = new TextView(activity);
        iconGlyph.setText(glyph);
        iconGlyph.setTypeface(Ui.fa(activity));
        iconGlyph.setTextSize(14f);
        iconGlyph.setTextColor(0xFFFFFFFF);
        iconGlyph.setGravity(Gravity.CENTER);
        iconBox.addView(iconGlyph, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout.LayoutParams lpIcon = new LinearLayout.LayoutParams(
                Ui.dp(activity, 32), Ui.dp(activity, 32));
        lpIcon.rightMargin = Ui.dp(activity, 12);
        item.addView(iconBox, lpIcon);

        LinearLayout info = new LinearLayout(activity);
        info.setOrientation(LinearLayout.VERTICAL);
        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(10.5f);
        labelView.setTextColor(dim);
        labelView.setAllCaps(true);
        labelView.setLetterSpacing(0.05f);
        info.addView(labelView);
        TextView valueView = new TextView(activity);
        valueView.setText(value);
        valueView.setTextSize(13f);
        valueView.setTypeface(null, Typeface.BOLD);
        valueView.setTextColor(itemText);
        valueView.setSingleLine(true);
        valueView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        info.addView(valueView);
        item.addView(info, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView arrow = new TextView(activity);
        arrow.setText("\uf35d");
        arrow.setTypeface(Ui.fa(activity));
        arrow.setTextSize(11f);
        arrow.setTextColor(dim);
        LinearLayout.LayoutParams lpArrow = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpArrow.leftMargin = Ui.dp(activity, 8);
        item.addView(arrow, lpArrow);

        // La flecha se mueve al pulsar el elemento
        item.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, android.view.MotionEvent event) {
                int action = event.getAction();
                if (action == android.view.MotionEvent.ACTION_DOWN) {
                    arrow.setTextColor(blue);
                    arrow.animate().translationX(Ui.dp(activity, 2)).setDuration(150).start();
                    item.setAlpha(0.85f);
                } else if (action == android.view.MotionEvent.ACTION_UP
                        || action == android.view.MotionEvent.ACTION_CANCEL) {
                    arrow.setTextColor(dim);
                    arrow.animate().translationX(0f).setDuration(150).start();
                    item.setAlpha(1f);
                }
                return false;
            }
        });
        item.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirEnlace(activity, link);
            }
        });

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(activity, first ? 0 : 8);
        parent.addView(item, lp);
    }

    static void abrirEnlace(Activity activity, String link) {
        try {
            Intent intent;
            if (link.startsWith("mailto:")) {
                intent = new Intent(Intent.ACTION_SENDTO, Uri.parse(link));
            } else {
                intent = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Ui.toast(activity, "No hay una aplicación para abrir este enlace.");
        } catch (Exception e) {
            Ui.toast(activity, "No se pudo abrir el enlace.");
        }
    }

    private static View divider(Activity activity, int color) {
        View view = new View(activity);
        view.setBackgroundColor(color);
        return view;
    }

    private static LinearLayout.LayoutParams dividerParams(Activity activity, int marginTopDp, int marginBottomDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(activity, 1)));
        lp.topMargin = Ui.dp(activity, marginTopDp);
        lp.bottomMargin = Ui.dp(activity, marginBottomDp);
        return lp;
    }

    private static GradientDrawable createBox(Activity activity, int bg, int border, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bg);
        gd.setCornerRadius(Ui.dp(activity, radiusDp));
        gd.setStroke(1, border);
        return gd;
    }

    private static TextView button(Activity activity, String glyph, String text, int bg, int border,
            int textColor) {
        TextView btn = new TextView(activity);
        Ui.iconText(btn, glyph, text);
        btn.setTextSize(12.5f);
        btn.setTextColor(textColor);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(Ui.dp(activity, 16), Ui.dp(activity, 9),
                Ui.dp(activity, 16), Ui.dp(activity, 9));
        btn.setSingleLine(true);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bg);
        gd.setCornerRadius(Ui.dp(activity, 5));
        gd.setStroke(1, border);
        int rippleColor = Ui.isDark(activity) ? 0x33FFFFFF : 0x33000000;
        btn.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(rippleColor), gd, null));
        return btn;
    }
}
