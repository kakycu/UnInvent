package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.app.DatePickerDialog;
import android.graphics.PorterDuff;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.ForegroundColorSpan;
import android.text.style.MetricAffectingSpan;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.widget.Button;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Calendar;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public final class Ui {
    public static int ACCENT = -12877066;
    public static int AMBER = -680437;
    public static int BG = -15855338;
    public static int BLUE = 0xFF3B82F6;
    public static int CARD = -15262426;
    public static int CARD2 = -14669772;
    public static int DIM = -7695194;
    public static int GREEN = -14498466;
    public static int HAIR = 536870911;
    public static int LINE = -14011584;
    public static int RED = -1096636;
    public static int TEXT = -1;
    // Textos para superficies oscuras fijas (visibles tanto en tema claro como oscuro).
    public static final int ON_DARK = 0xFFF8FAFC;
    public static final int ON_DARK_DIM = 0xFFD1D5DB;
    /** Naranja oscuro usado para alertas de stock en cero en ambos temas. */
    public static final int ORANGE_DARK = 0xFFC2410C;
    private static final DecimalFormat FMT = new DecimalFormat("#,##0.00", new DecimalFormatSymbols(Locale.US));
    private static final DecimalFormat CSV_FMT = new DecimalFormat("0.##", new DecimalFormatSymbols(Locale.US));
    private static Typeface FA_TYPEFACE;

    private Ui() {
    }

    public static Typeface fa(Context context) {
        if (FA_TYPEFACE == null) {
            try {
                FA_TYPEFACE = Typeface.createFromAsset(context.getApplicationContext().getAssets(), "fonts/fa-solid-900.ttf");
            } catch (Exception e) {
                FA_TYPEFACE = Typeface.DEFAULT;
            }
        }
        return FA_TYPEFACE;
    }

    private static class FaSpan extends MetricAffectingSpan {
        private final Typeface typeface;

        FaSpan(Typeface typeface) {
            this.typeface = typeface;
        }

        @Override // android.text.style.MetricAffectingSpan
        public void updateMeasureState(TextPaint textPaint) {
            textPaint.setTypeface(this.typeface);
        }

        @Override // android.text.style.CharacterStyle
        public void updateDrawState(TextPaint textPaint) {
            textPaint.setTypeface(this.typeface);
        }
    }

    public static String faGlyphFor(String str) {
        String s = str == null ? "" : str.trim().toLowerCase(Locale.US);
        if (s.equals("sí") || s.equals("si") || s.equals("sí.") || s.equals("si.")) {
            return "\uf00c";
        }
        if (s.equals("no") || s.equals("no.")) {
            return "\uf00d";
        }
        if (s.equals("bajo")) {
            return "\uf071";
        }
        if (s.equals("cero")) {
            return "\uf057";
        }
        if (s.equals("normal")) {
            return "\uf058";
        }
        if (s.contains("foto") || s.contains("camara") || s.contains("cámara")) {
            return "\uf030";
        }
        if (s.contains("galer")) {
            return "\uf03e";
        }
        if (s.contains("huella") || s.contains("rostro") || s.contains("biometr")) {
            return "\uf577";
        }
        if (s.startsWith("cambiar")) {
            return "\uf362";
        }
        if (s.startsWith("editar")) {
            return "\uf044";
        }
        if (s.contains("estado") || s.equals("activo") || s.equals("inactivo") || s.equals("activa") || s.equals("inactiva")) {
            return (s.contains("inactivo") || s.contains("inactiva")) ? "\uf204" : "\uf205";
        }
        if (s.equals("sistema")) {
            return "\uf108";
        }
        if (s.equals("claro")) {
            return "\uf185";
        }
        if (s.equals("oscuro")) {
            return "\uf186";
        }
        if (s.equals("todo") || s.equals("todos") || s.equals("todas")) {
            return "\uf058";
        }
        if (s.equals("mitad")) {
            return "\uf1ec";
        }
        if (s.equals("administrador") || s.equals("dependiente") || s.equals("almacenero") || s.equals("comercial")
                || s.equals("comprador") || s.equals("economico") || s.equals("económico") || s.equals("vendedor")
                || s.equals("estibador") || s.equals("custodio") || s.equals("procesador")
                || s.equals("auxlimpieza") || s.equals("auxiliar de limpieza") || s.equals("juridico")
                || s.equals("jurídico") || s.equals("transportista") || s.equals("fregador")
                || s.equals("chef") || s.equals("cocinero") || s.equals("auxcocina")
                || s.equals("auxiliar de cocina") || s.equals("capitan") || s.equals("capitán de salon")
                || s.equals("gastronomica") || s.equals("barman") || s.equals("espmantenimiento")
                || s.equals("esp. mantenimiento")) {
            return "\uf2bd";
        }
        if (s.contains("efectivo")) {
            return "\uf155";
        }
        if (s.contains("transferencia")) {
            return "\uf362";
        }
        if (s.contains("cheque")) {
            return "\uf53c";
        }
        if (s.contains("pago en linea") || s.contains("pago en línea") || s.equals("pago") || s.equals("pagadas") || s.equals("pagada")) {
            return "\uf09d";
        }
        if (s.contains("reporte")) {
            return "\uf201";
        }
        if (s.contains("margen")) {
            return "\uf295";
        }
        if (s.contains("escanea") || s.contains("escanear") || s.contains("scan") || s.contains("barcode") || s.contains("codigo de barras") || s.contains("código de barras")) {
            return "\uf02a";
        }
        if (s.contains("cerrar aplicación") || s.contains("cerrar aplicacion") || s.contains("cerrar app")) {
            return "\uf011";
        }
        if (s.contains("cerrar sesión") || s.contains("cerrar sesion") || s.contains("cerrar secion")
                || s.equals("sesión") || s.equals("sesion") || s.startsWith("salir")) {
            return "\uf2f5";
        }
        if (s.contains("descargar") || s.contains("download")) {
            return "\uf019";
        }
        if (s.contains("generar") || s.contains("recibo") || s.contains("pdf")) {
            return "\uf1c1";
        }
        if (s.contains("actualiz")) {
            return "\uf021";
        }
        if (s.contains("sobre")) {
            return "\uf05a";
        }
        if (s.contains("control de cambios") || s.contains("cambios")) {
            return "\uf1da";
        }
        if (s.contains("acceso directo") || s.contains("icono") || s.contains("pantalla de inicio")) {
            return "\uf015";
        }
        if (s.startsWith("+")) {
            return "\uf067";
        }
        if (s.contains("filtro") || s.contains("filtrar")) {
            return "\uf0b0";
        }
        if (s.contains("anular") || s.contains("anulada") || s.contains("anulado")) {
            return "\uf05e";
        }
        if (s.contains("comprobar") || s.contains("reintentar")) {
            return "\uf021";
        }
        if (s.contains("más tarde") || s.contains("mas tarde")) {
            return "\uf017";
        }
        if (s.contains("entendido")) {
            return "\uf00c";
        }
        if (s.contains("eliminar") || s.contains("borrar")) {
            return "\uf2ed";
        }
        if (s.contains("no acepto") || s.contains("cancelar") || s.contains("cerrar")) {
            return "\uf00d";
        }
        if (s.contains("acept") || s.contains("exacto")) {
            return "\uf00c";
        }
        if (s.contains("reemplazar")) {
            return "\uf021";
        }
        if (s.contains("deshacer")) {
            return "\uf0e2";
        }
        if (s.contains("rehacer")) {
            return "\uf01e";
        }
        if (s.contains("exportar")) {
            return "\uf56e";
        }
        if (s.contains("importar")) {
            return "\uf56f";
        }
        if (s.contains("restaurar")) {
            return "\uf0e2";
        }
        if (s.contains("copiar")) {
            return "\uf0c5";
        }
        if (s.contains("enviar") || s.contains("whatsapp")) {
            return "\uf1d8";
        }
        if (s.contains("compartir")) {
            return "\uf1e0";
        }
        if (s.contains("teléfono") || s.contains("telefono")) {
            return "\uf095";
        }
        if (s.contains("correo") || s.contains("email")) {
            return "\uf0e0";
        }
        if (s.contains("dirección") || s.contains("direccion")) {
            return "\uf3c5";
        }
        if (s.contains("nota")) {
            return "\uf249";
        }
        if (s.contains("ejemplo")) {
            return "\uf0c3";
        }
        if (s.contains("saldo") || s.contains("pagar")) {
            return "\uf0d6";
        }
        if (s.contains("vaciar")) {
            return "\uf51a";
        }
        if (s.contains("nuev") || s.contains("crear") || s.contains("nueva")) {
            return "\uf067";
        }
        if (s.contains("cobrar")) {
            return "\uf155";
        }
        if (s.contains("abonar") || s.contains("abono")) {
            return "\uf0d6";
        }
        if (s.contains("registrar venta") || s.contains("vender") || s.contains("venta")) {
            return "\uf07a";
        }
        if (s.contains("guardar") || s.contains("registrar") || s.contains("actualizar")) {
            return "\uf0c7";
        }
        if (s.contains("reponer")) {
            return "\uf2f1";
        }
        if (s.contains("agregar")) {
            return "\uf067";
        }
        if (s.contains("editar")) {
            return "\uf044";
        }
        if (s.contains("categor")) {
            return "\uf02c";
        }
        if (s.contains("clientes")) {
            return "\uf0c0";
        }
        if (s.contains("cliente")) {
            return "\uf007";
        }
        if (s.contains("deuda") || s.contains("fiado")) {
            return "\uf4c0";
        }
        if (s.contains("producto") || s.contains("inventario") || s.contains("stock")) {
            return "\uf468";
        }
        if (s.contains("licencia")) {
            return "\uf56c";
        }
        if (s.contains("calendario")) {
            return "\uf073";
        }
        if (s.contains("ocultar")) {
            return "\uf070";
        }
        if (s.contains("aviso")) {
            return "\uf071";
        }
        if (s.contains("hoy")) {
            return "\uf073";
        }
        if (s.contains("ver") || s.contains("detalle")) {
            return "\uf06e";
        }
        if (s.contains("ajuste")) {
            return "\uf013";
        }
        if (s.contains("confirmar") || s.contains("confirmación") || s.contains("confirmacion")) {
            return "\uf00c";
        }
        if (s.contains("cerrar período") || s.contains("cerrar periodo") || s.contains("cierre")) {
            return "\uf023";
        }
        if (s.contains("reabrir")) {
            return "\uf021";
        }
        if (s.contains("imprimir")) {
            return "\uf02f";
        }
        if (s.contains("excel") || s.contains("csv")) {
            return "\uf1c3";
        }
        if (s.contains("whatsapp")) {
            return "\uf232";
        }
        if (s.contains("pdf")) {
            return "\uf1c1";
        }
        if (s.contains("siguiente") || s.contains("continuar")) {
            return "\uf054";
        }
        if (s.contains("anterior")) {
            return "\uf053";
        }
        if (s.contains("finalizar") || s.contains("terminar")) {
            return "\uf058";
        }
        if (s.contains("abrir")) {
            return "\uf07c";
        }
        if (s.contains("reporte") || s.contains("informe")) {
            return "\uf201";
        }
        if (s.contains("caja")) {
            return "\uf555";
        }
        if (s.contains("gasto")) {
            return "\uf0d6";
        }
        if (s.contains("precio")) {
            return "\uf155";
        }
        if (s.contains("historial")) {
            return "\uf1da";
        }
        if (s.contains("arqueo")) {
            return "\uf0d6";
        }
        return "";
    }

    public static String titleGlyph(String str) {
        String s = str == null ? "" : str.toLowerCase(Locale.US);
        if (s.contains("licencia") || s.contains("acuerdo")) {
            return "\uf56c";
        }
        if (s.contains("abono")) {
            return s.contains("eliminar") ? "\uf2ed" : "\uf0d6";
        }
        if (s.contains("deuda")) {
            return s.contains("eliminar") ? "\uf2ed" : "\uf4c0";
        }
        if (s.contains("producto")) {
            return s.contains("eliminar") ? "\uf2ed" : "\uf468";
        }
        if (s.contains("venta")) {
            return s.contains("eliminar") ? "\uf2ed" : "\uf07a";
        }
        if (s.contains("cliente")) {
            return s.contains("eliminar") ? "\uf2ed" : "\uf0c0";
        }
        if (s.contains("categor")) {
            return s.contains("eliminar") ? "\uf2ed" : "\uf02c";
        }
        if (s.contains("reponer")) {
            return "\uf2f1";
        }
        if (s.contains("importar") || s.contains("importaci")) {
            if (s.contains("completada")) {
                return "\uf058";
            }
            return s.contains("no se pudo") ? "\uf071" : "\uf56f";
        }
        if (s.contains("csv exportado")) {
            return "\uf56e";
        }
        if (s.contains("borrar")) {
            return "\uf2ed";
        }
        if (s.contains("pago")) {
            return "\uf0d6";
        }
        if (s.contains("reporte")) {
            return "\uf201";
        }
        if (s.contains("margen")) {
            return "\uf295";
        }
        if (s.contains("ejemplo")) {
            return "\uf0c3";
        }
        if (s.contains("todo actualizado")) {
            return "\uf058";
        }
        if (s.contains("deshacer")) {
            return "\uf0e2";
        }
        if (s.contains("usuario")) {
            return "\uf0c0";
        }
        String glyph = faGlyphFor(str);
        return (glyph == null || glyph.isEmpty()) ? "\uf466" : glyph;
    }

    public static CharSequence boldPrefix(String prefix, String rest) {
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
        spannableStringBuilder.append(prefix);
        spannableStringBuilder.setSpan(new StyleSpan(Typeface.BOLD), 0, prefix.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (rest != null) {
            spannableStringBuilder.append(rest);
        }
        return spannableStringBuilder;
    }

    public static CharSequence boldSuffix(String prefix, String boldRest) {
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
        String safePrefix = prefix == null ? "" : prefix;
        String safeRest = boldRest == null ? "" : boldRest;
        spannableStringBuilder.append(safePrefix).append(safeRest);
        if (safeRest.length() > 0) {
            spannableStringBuilder.setSpan(new StyleSpan(Typeface.BOLD),
                    safePrefix.length(), safePrefix.length() + safeRest.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return spannableStringBuilder;
    }

    public static void iconText(TextView textView, String glyph, String text) {
        if (glyph == null || glyph.isEmpty()) {
            textView.setText(text == null ? "" : text);
            return;
        }
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
        spannableStringBuilder.append(glyph);
        spannableStringBuilder.setSpan(new FaSpan(fa(textView.getContext())), 0, glyph.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (text != null && text.length() > 0) {
            spannableStringBuilder.append("  ").append(text);
        }
        textView.setText(spannableStringBuilder);
    }

    /** Añade un icono FontAwesome coloreado dentro de un SpannableStringBuilder. */
    public static void appendFaIcon(SpannableStringBuilder sb, Context context, String glyph, int color) {
        if (sb == null || glyph == null || glyph.isEmpty()) {
            return;
        }
        int start = sb.length();
        sb.append(glyph);
        sb.setSpan(new FaSpan(fa(context)), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.setSpan(new ForegroundColorSpan(color), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    private static boolean isFaIcon(String s) {
        return s != null && s.length() > 0 && s.charAt(0) >= 0xE000 && s.charAt(0) <= 0xF8FF;
    }

    public static void applyButtonIcon(TextView textView) {
        if (textView == null) {
            return;
        }
        CharSequence charSequence = textView.getText();
        if (charSequence == null) {
            return;
        }
        String s = charSequence.toString();
        if (s.trim().isEmpty() || isFaIcon(s)) {
            return;
        }
        String glyph = faGlyphFor(s);
        if (glyph == null || glyph.isEmpty()) {
            return;
        }
        String text = s.trim();
        if ("\uf067".equals(glyph) && text.startsWith("+")) {
            text = text.substring(1).trim();
        }
        iconText(textView, glyph, text);
    }

    public static TextView faIcon(Context context, String glyph, int i, float f) {
        TextView textViewTv = tv(context, glyph, f, i, false);
        textViewTv.setTypeface(fa(context));
        textViewTv.setGravity(17);
        textViewTv.setIncludeFontPadding(false);
        return textViewTv;
    }

    public static Modal.Builder builder(Context context) {
        return new Modal.Builder(context);
    }

    public static void decorateDialog(Modal modal) {
    }

    public static int dp(Context context, float f) {
        return Math.round(TypedValue.applyDimension(1, f, context.getResources().getDisplayMetrics()));
    }

    public static String num(double d) {
        String str;
        DecimalFormat decimalFormat = FMT;
        synchronized (decimalFormat) {
            str = decimalFormat.format(d);
        }
        return str;
    }

    public static String money(Context context, double d) {
        String strCurrency = Db.get(context).currency();
        StringBuilder sb = new StringBuilder();
        if (strCurrency == null) {
            strCurrency = "";
        }
        return sb.append(strCurrency).append(num(d)).toString();
    }

    public static String csvNum(double d) {
        String str;
        DecimalFormat decimalFormat = CSV_FMT;
        synchronized (decimalFormat) {
            str = decimalFormat.format(d);
        }
        return str;
    }

    public static GradientDrawable bg(Context context, int i, float f) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(context, f));
        return gradientDrawable;
    }

    public static GradientDrawable gradient(Context context, int i, int i2, float f) {
        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{i, i2});
        gradientDrawable.setCornerRadius(dp(context, f));
        return gradientDrawable;
    }

    public static GradientDrawable stroke(Context context, int i, int i2, float f, float f2) {
        GradientDrawable gradientDrawableBg = bg(context, i, f);
        gradientDrawableBg.setStroke(dp(context, f2), i2);
        return gradientDrawableBg;
    }

    /** Indica si un color de fondo es claro o translucido (superficie clara). */
    private static boolean isLightSurface(int color) {
        if ((color >>> 24) < 0x80) {
            return true;
        }
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        return (r * 299 + g * 587 + b * 114) / 1000 >= 170;
    }

    /** En tema claro, un ripple blanco sobre superficie clara no se ve: se usa negro. */
    private static int adaptRipple(Context context, int backgroundColor, int rippleColor) {
        if ((rippleColor & 0x00FFFFFF) != 0x00FFFFFF) {
            return rippleColor;
        }
        if (isDark(context) || !isLightSurface(backgroundColor)) {
            return rippleColor;
        }
        return rippleColor & 0xFF000000;
    }

    public static RippleDrawable ripple(Context context, int i, float f, int i2) {
        return new RippleDrawable(ColorStateList.valueOf(adaptRipple(context, i, i2)), bg(context, i, f), bg(context, i, f));
    }

    /** Tinte translúcido del acento activo (verde en oscuro, azul en claro). */
    public static int accentTint(int alpha) {
        return (ACCENT & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }

    /** Colorea los interruptores con el acento del tema activo. */
    public static void styleSwitch(android.widget.Switch sw) {
        if (sw == null || android.os.Build.VERSION.SDK_INT < 23) {
            return;
        }
        boolean dark = isDark(sw.getContext());
        int accent = ACCENT;
        int offThumb = dark ? 0xFF9AA7B8 : 0xFF7C8CA1;
        int offTrack = dark ? 0xFF334155 : 0xFFB6C6D9;
        int onTrack = accentTint(0x80);
        ColorStateList thumb = new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{accent, offThumb});
        ColorStateList track = new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{onTrack, offTrack});
        sw.setThumbTintList(thumb);
        sw.setTrackTintList(track);
    }

    public static RippleDrawable rippleOutline(Context context, int i, int i2, float f, int i3) {
        return new RippleDrawable(ColorStateList.valueOf(adaptRipple(context, i, i3)), stroke(context, i, i2, f, 1.0f), null);
    }

    public static void pad(View view, Context context, float f, float f2, float f3, float f4) {
        view.setPadding(dp(context, f), dp(context, f2), dp(context, f3), dp(context, f4));
    }

    public static TextView tv(Context context, String str, float f, int i, boolean z) {
        TextView textView = new TextView(context);
        String glyph = null;
        if ("<".equals(str)) {
            glyph = "\uf053";
        } else if (">".equals(str)) {
            glyph = "\uf054";
        } else if ("+".equals(str)) {
            glyph = "\uf067";
        } else if ("-".equals(str)) {
            glyph = "\uf068";
        } else if ("x".equals(str) || "×".equals(str)) {
            glyph = "\uf00d";
        }
        if (glyph != null) {
            textView.setText(glyph);
        } else {
            textView.setText(str);
        }
        textView.setTextSize(2, f);
        if (!isDark(context) && i == -1) {
            i = TEXT;
        }
        textView.setTextColor(i);
        if (glyph != null) {
            textView.setTypeface(fa(context));
        } else {
            textView.setTypeface(Typeface.create(z ? "sans-serif-medium" : "sans-serif", 0));
        }
        return textView;
    }

    public static TextView title(Context context, String str) {
        return tv(context, str, 24.0f, TEXT, true);
    }

    public static TextView section(Context context, String str) {
        TextView textViewTv = tv(context, str.toUpperCase(Locale.US), 11.0f, DIM, true);
        textViewTv.setLetterSpacing(0.16f);
        return textViewTv;
    }

    public static LinearLayout column(Context context) {
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(1);
        return linearLayout;
    }

    public static LinearLayout row(Context context) {
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        return linearLayout;
    }

    public static LinearLayout card(Context context) {
        LinearLayout linearLayoutColumn = column(context);
        linearLayoutColumn.setBackground(stroke(context, CARD, HAIR, 18.0f, 1.0f));
        pad(linearLayoutColumn, context, 16.0f, 14.0f, 16.0f, 14.0f);
        return linearLayoutColumn;
    }

    public static View divider(Context context) {
        View view = new View(context);
        view.setBackgroundColor(LINE);
        return view;
    }

    public static ImageView icon(Context context, int i, int i2, float f) {
        ImageView imageView = new ImageView(context);
        imageView.setImageResource(i);
        imageView.setColorFilter(i2);
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        imageView.setLayoutParams(new LinearLayout.LayoutParams(dp(context, f), dp(context, f)));
        return imageView;
    }

    public static TextView pill(Context context, String str, int i) {
        TextView textViewTv = tv(context, str, 11.0f, i, true);
        textViewTv.setBackground(bg(context, (i & 16777215) | 570425344, 10.0f));
        pad(textViewTv, context, 9.0f, 4.0f, 9.0f, 4.0f);
        return textViewTv;
    }

    private static class MaxHeightScrollView extends ScrollView {
        private final int maxHeight;

        MaxHeightScrollView(Context context, int maxHeight) {
            super(context);
            this.maxHeight = Math.max(1, maxHeight);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int spec = MeasureSpec.makeMeasureSpec(this.maxHeight, MeasureSpec.AT_MOST);
            super.onMeasure(widthMeasureSpec, spec);
        }
    }

    public static ScrollView maxHeightScroll(Context context, int maxHeight) {
        ScrollView scroll = new MaxHeightScrollView(context, maxHeight);
        scroll.setVerticalScrollBarEnabled(true);
        return scroll;
    }

    public static TextView button(Context context, String str, boolean z, float f) {
        TextView textViewTv = tv(context, str, 15.0f, z ? -1 : TEXT, true);
        textViewTv.setGravity(17);
        // En tema claro el fondo del boton secundario es claro: el ripple debe ser oscuro.
        int rippleColor = z
                ? 1157627903
                : (isDark(context) ? 587202559 : 0x33000000);
        textViewTv.setBackground(ripple(context, z ? ACCENT : CARD2, 14.0f, rippleColor));
        if (z) {
            textViewTv.setTextColor(-1);
        }
        textViewTv.setClickable(true);
        textViewTv.setFocusable(true);
        textViewTv.setMinHeight(dp(context, f));
        applyButtonIcon(textViewTv);
        return textViewTv;
    }

    /** Callback al cambiar de página; el índice de página empieza en cero. */
    public interface PageListener {
        void onPageSelected(int page);
    }

    private static TextView pagerButton(Context context, String glyph, String label, boolean iconRight, boolean enabled) {
        TextView button = tv(context, label, 12.0f, enabled ? ACCENT : DIM, true);
        if (glyph != null && glyph.length() > 0) {
            if (iconRight) {
                SpannableStringBuilder sb = new SpannableStringBuilder();
                sb.append(label).append("  ").append(glyph);
                sb.setSpan(new FaSpan(fa(context)), label.length() + 2, label.length() + 2 + glyph.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                button.setText(sb);
            } else {
                iconText(button, glyph, label);
            }
        }
        button.setGravity(17);
        button.setSingleLine(true);
        button.setPadding(dp(context, 9.0f), dp(context, 8.0f), dp(context, 9.0f), dp(context, 8.0f));
        button.setMinHeight(dp(context, 38.0f));
        button.setBackground(ripple(context, enabled ? accentTint(0x22) : CARD2, 10.0f,
                enabled ? accentTint(0x66) : 587202559));
        if (enabled) {
            button.setClickable(true);
            button.setFocusable(true);
        } else {
            button.setAlpha(0.42f);
        }
        return button;
    }

    /**
     * Barra de paginación: «Anterior», «Página X de Y» con el rango visible y «Siguiente».
     * Devuelve null cuando todos los elementos caben en una sola página.
     */
    public static View pager(Context context, int page, int totalItems, int pageSize, final PageListener listener) {
        if (context == null || pageSize <= 0 || totalItems <= pageSize) {
            return null;
        }
        final int totalPages = (totalItems + pageSize - 1) / pageSize;
        int current = Math.max(0, Math.min(page, totalPages - 1));
        final int safePage = current;
        int first = (current * pageSize) + 1;
        int last = Math.min(totalItems, (current + 1) * pageSize);

        LinearLayout bar = row(context);
        bar.setBackground(stroke(context, CARD, HAIR, 12.0f, 1.0f));
        bar.setPadding(dp(context, 8.0f), dp(context, 6.0f), dp(context, 8.0f), dp(context, 6.0f));
        bar.setContentDescription("paginacion");

        final boolean hasPrev = current > 0;
        final boolean hasNext = current < totalPages - 1;
        TextView prev = pagerButton(context, "\uf053", "Anterior", false, hasPrev);
        prev.setContentDescription("pagina_anterior");
        if (hasPrev) {
            prev.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (listener != null) {
                        listener.onPageSelected(safePage - 1);
                    }
                }
            });
        }
        bar.addView(prev);

        LinearLayout center = column(context);
        center.setGravity(17);
        center.setPadding(dp(context, 6.0f), 0, dp(context, 6.0f), 0);
        TextView pageLabel = tv(context, "Página " + (current + 1) + " de " + totalPages, 11.5f, TEXT, true);
        pageLabel.setGravity(17);
        pageLabel.setSingleLine(true);
        center.addView(pageLabel);
        TextView rangeLabel = tv(context, first + "–" + last + " de " + totalItems, 9.5f, DIM, false);
        rangeLabel.setGravity(17);
        rangeLabel.setSingleLine(true);
        LinearLayout.LayoutParams rangeLp = new LinearLayout.LayoutParams(-2, -2);
        rangeLp.topMargin = dp(context, 1.0f);
        center.addView(rangeLabel, rangeLp);
        bar.addView(center, new LinearLayout.LayoutParams(0, -2, 1.0f));

        TextView next = pagerButton(context, "\uf054", "Siguiente", true, hasNext);
        next.setContentDescription("pagina_siguiente");
        if (hasNext) {
            next.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (listener != null) {
                        listener.onPageSelected(safePage + 1);
                    }
                }
            });
        }
        bar.addView(next);
        return bar;
    }

    public static EditText input(Context context, String str, String str2) {
        EditText editText = new EditText(context);
        editText.setHint(str);
        if (str2 == null) {
            str2 = "";
        }
        editText.setText(str2);
        editText.setTextSize(2, 15.0f);
        editText.setTextColor(TEXT);
        editText.setHintTextColor(DIM);
        editText.setBackground(bg(context, CARD2, 12.0f));
        pad(editText, context, 14.0f, 10.0f, 14.0f, 10.0f);
        editText.setSingleLine(true);
        return editText;
    }

    public static void attachDatePicker(Activity activity, EditText editText) {
        try {
            android.graphics.drawable.Drawable icon = activity.getResources().getDrawable(android.R.drawable.ic_menu_my_calendar);
            icon.setColorFilter(DIM, PorterDuff.Mode.SRC_IN);
            editText.setCompoundDrawablesWithIntrinsicBounds(null, null, icon, null);
            editText.setCompoundDrawablePadding(dp(activity, 8.0f));
        } catch (Exception ignored) {
        }
        editText.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, android.view.MotionEvent motionEvent) {
                if (motionEvent.getAction() == android.view.MotionEvent.ACTION_UP) {
                    android.graphics.drawable.Drawable[] drawables = editText.getCompoundDrawables();
                    android.graphics.drawable.Drawable d = drawables[2];
                    if (d != null) {
                        int x = (int) motionEvent.getX();
                        if (x >= editText.getWidth() - editText.getPaddingRight() - d.getIntrinsicWidth()) {
                            showDatePicker(activity, editText);
                            return true;
                        }
                    }
                }
                return false;
            }
        });
    }

    public static void openDatePicker(Activity activity, EditText editText) {
        showDatePicker(activity, editText);
    }

    public interface DatePickListener {
        void onDatePicked(String date);
    }

    /** Abre el selector de fecha (diseño calendario modal) y devuelve la fecha elegida en formato yyyy-MM-dd. */
    public static void pickDate(Activity activity, String currentDate, final DatePickListener listener) {
        if (activity == null) {
            return;
        }
        String current = currentDate == null ? "" : currentDate.trim();
        if (!current.matches("\\d{4}-\\d{2}-\\d{2}")) {
            current = "";
        }
        final String initial = current;
        final android.app.Dialog dialog = new android.app.Dialog(activity);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        final android.webkit.WebView webView = new android.webkit.WebView(activity);
        webView.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        webView.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        webView.setBackgroundResource(0);
        android.webkit.WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setAllowFileAccess(true);

        final boolean[] done = { false };
        class Bridge {
            @android.webkit.JavascriptInterface
            public void onDateSelected(final String date) {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (done[0]) return;
                        done[0] = true;
                        if (listener != null) listener.onDatePicked(date);
                        if (dialog.isShowing()) dialog.dismiss();
                    }
                });
            }
            @android.webkit.JavascriptInterface
            public void onCancel() {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (done[0]) return;
                        done[0] = true;
                        if (dialog.isShowing()) dialog.dismiss();
                    }
                });
            }
        }
        webView.addJavascriptInterface(new Bridge(), "Android");

        webView.setWebViewClient(new android.webkit.WebViewClient() {
            @Override
            public void onPageFinished(android.webkit.WebView view, String url) {
                if (initial.length() > 0) {
                    view.evaluateJavascript("setInitialDate('" + initial + "')", null);
                }
            }
        });

        webView.loadUrl("file:///android_asset/calendar_modal.html");

        dialog.setContentView(webView);
        android.view.Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
            w.clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            w.setDimAmount(0f);
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        dialog.show();
    }

    private static void showDatePicker(Activity activity, final EditText editText) {
        pickDate(activity, editText.getText() == null ? "" : editText.getText().toString(), new DatePickListener() {
            @Override
            public void onDatePicked(String date) {
                editText.setText(date);
            }
        });
    }

    public static EditText number(Context context, String str, String str2) {
        EditText editTextInput = input(context, str, str2);
        editTextInput.setInputType(8194);
        return editTextInput;
    }

    public static EditText textArea(Context context, String str, String str2) {
        EditText editText = input(context, str, str2);
        editText.setSingleLine(false);
        editText.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        editText.setMinLines(5);
        editText.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        editText.setHorizontallyScrolling(false);
        editText.setPadding(dp(context, 14.0f), dp(context, 10.0f), dp(context, 14.0f), dp(context, 10.0f));
        return editText;
    }

    public static LinearLayout.LayoutParams lp(int i, int i2) {
        return new LinearLayout.LayoutParams(i, i2);
    }

    public static LinearLayout.LayoutParams lp(int i, int i2, float f) {
        return new LinearLayout.LayoutParams(i, i2, f);
    }

    public static void margin(View view, Context context, float f, float f2, float f3, float f4) {
        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        if (layoutParams instanceof LinearLayout.LayoutParams) {
            ((LinearLayout.LayoutParams) layoutParams).setMargins(dp(context, f), dp(context, f2), dp(context, f3), dp(context, f4));
        }
    }

    public static void toast(Context context, String str) {
        AppToast.show(context, str);
    }

    public static double parse(String str) {
        if (str == null) {
            return 0.0d;
        }
        String strReplace = str.trim().replace(",", ".");
        if (strReplace.isEmpty()) {
            return 0.0d;
        }
        try {
            return Double.parseDouble(strReplace);
        } catch (Exception e) {
            return 0.0d;
        }
    }

    public static String qty(double d) {
        return d == Math.rint(d) ? String.valueOf((long) d) : num(d);
    }

    public static boolean validDate(String str) {
        if (str == null || !str.trim().matches("\\d{4}-\\d{2}-\\d{2}")) {
            return false;
        }
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            simpleDateFormat.setLenient(false);
            simpleDateFormat.parse(str.trim());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static String prettyShortDate(String str) {
        if (str == null || str.trim().isEmpty()) {
            return "";
        }
        try {
            String formatted = new SimpleDateFormat("d MMM yyyy", new Locale("es", "ES")).format(new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(str));
            if (str.equals(Db.today())) {
                return "Hoy, " + formatted;
            }
            if (str.equals(Db.shiftDate(Db.today(), -1))) {
                return "Ayer, " + formatted;
            }
            return formatted;
        } catch (Exception e) {
            return str;
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("uniinvent_prefs", Context.MODE_PRIVATE);
    }

    public static String themeMode(Context context) {
        return prefs(context).getString("theme_mode", "dark");
    }

    public static void setThemeMode(Context context, String mode) {
        prefs(context).edit().putString("theme_mode", mode).apply();
    }

    public static boolean isDark(Context context) {
        String mode = themeMode(context);
        if ("light".equals(mode)) {
            return false;
        }
        if ("dark".equals(mode)) {
            return true;
        }
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    public static void applyTheme(Context context) {
        if (isDark(context)) {
            BG = -15855338;
            CARD = -15262426;
            CARD2 = -14669772;
            DIM = -7695194;
            TEXT = -1;
            LINE = -14011584;
            HAIR = 536870911;
            // En tema oscuro los acentos y botones marcados usan el verde de Bootstrap.
            ACCENT = 0xFF198754;
            BLUE = 0xFF198754;
            GREEN = 0xFF22C55E;
        } else {
            BG = 0xFFDCE5F1;
            CARD = 0xFFFFFFFF;
            CARD2 = 0xFFC5D4E6;
            DIM = 0xFF5A687C;
            TEXT = 0xFF1B2A3D;
            LINE = 0xFF9FB0C4;
            HAIR = 0x40000000;
            // En tema claro se conserva el azul de siempre.
            ACCENT = 0xFF3B82F6;
            BLUE = 0xFF3B82F6;
            GREEN = 0xFF15803D;
        }
    }
}
