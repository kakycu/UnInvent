package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.view.ViewGroup;
import android.webkit.WebView;

/* JADX INFO: loaded from: classes.dex */
public final class License {
    public static final String COPYRIGHT = "© 2026 UnicornioSoftware. Todos los derechos reservados.";
    private static final String TEXT = "ACUERDO DE LICENCIA DE USUARIO FINAL\n\n1. Titularidad y copyright\nEl software \"UnInvent\" (la \"Aplicación\"), incluido su código, diseño, iconos y textos, es propiedad de UnicornioSoftware y está protegido por las leyes de propiedad intelectual. Copyright © 2026 UnicornioSoftware. Todos los derechos reservados. El nombre y los logotipos de UnicornioSoftware no pueden usarse sin autorización previa y por escrito.\n\n2. Licencia otorgada\nSe concede una licencia personal, no exclusiva, no transferible y revocable para instalar y usar la Aplicación en dispositivos de tu propiedad o bajo tu control, con el fin de gestionar tu negocio. Esta licencia no transfiere la propiedad del software.\n\n3. Restricciones\nNo está permitido: copiar, modificar, distribuir, vender, alquilar, sublicenciar ni publicar la Aplicación o parte de ella sin autorización escrita; realizar ingeniería inversa, descompilar o desensamblar, salvo en la medida permitida por la ley; eliminar o alterar los avisos de copyright; usar la Aplicación para fines ilícitos.\n\n4. Datos y privacidad\nTodos los datos (productos, ventas y ajustes) se guardan localmente en tu dispositivo. La Aplicación no solicita conexión a internet, no envía información a servidores externos y no recopila datos personales. Eres responsable de las copias de seguridad y de la protección de tu equipo. Al borrar los datos desde Ajustes o desinstalar la Aplicación, la información se elimina de forma permanente.\n\n5. Exactitud de la información\nLos cálculos de stock, ingresos, ganancia e inversión son herramientas de apoyo. UnicornioSoftware no garantiza que los resultados estén libres de errores ni se responsabiliza de decisiones comerciales, pérdidas o daños derivados del uso de la información mostrada.\n\n6. Actualizaciones\nUnicornioSoftware puede publicar versiones nuevas o correcciones. Estas condiciones se aplican a las actualizaciones, salvo que se acompañen de una licencia distinta.\n\n7. Garantías y responsabilidad\nLa Aplicación se entrega \"tal cual\" y \"según disponibilidad\", sin garantías de ningún tipo, expresas o implícitas, incluidas las de comerciabilidad, idoneidad para un fin concreto y no infracción. En la máxima medida permitida por la ley, UnicornioSoftware no será responsable de daños directos, indirectos, incidentales o consecuentes, ni de la pérdida de datos o beneficios, derivados del uso o de la imposibilidad de usar la Aplicación.\n\n8. Terminación\nEsta licencia termina automáticamente si incumples sus términos. Al terminar, debes dejar de usar y desinstalar la Aplicación. Las cláusulas sobre titularidad, restricciones y responsabilidad sobreviven a la terminación.\n\n9. Legislación aplicable\nEste acuerdo se rige por las leyes de la República de Cuba, sin perjuicio de las normas de protección al consumidor que resulten aplicables en tu país.\n\n10. Aceptación\nAl pulsar \"Acepto\" confirmas que has leído y aceptas estos términos. Si no estás de acuerdo, pulsa \"No acepto\" y la Aplicación se cerrará.";

    private License() {
    }

    public static void show(final Activity activity, boolean z) {
        String html = buildHtml(activity, z);
        WebView webView = new WebView(activity);
        webView.setBackgroundColor(Color.TRANSPARENT);
        webView.setVerticalScrollBarEnabled(false);
        webView.getSettings().setSupportZoom(false);
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
        int screenHeight = activity.getResources().getDisplayMetrics().heightPixels;
        int height = Math.min(Ui.dp(activity, 430.0f), (int) (screenHeight * 0.55f));
        webView.setLayoutParams(new ViewGroup.LayoutParams(-1, height));
        Modal.Builder cancelable = Ui.builder(activity).setTitle("Acuerdo de licencia").setView(webView).setCancelable(!z);
        if (z) {
            cancelable.setPositiveButton("Acepto", new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.License.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    Db.get(activity).setLicenseAccepted(true);
                }
            });
            cancelable.setNegativeButton("No acepto", new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.License.2
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    activity.finish();
                }
            });
        } else {
            cancelable.setPositiveButton("Cerrar", (DialogInterface.OnClickListener) null);
        }
        Modal modal = cancelable.create();
        modal.setCanceledOnTouchOutside(false);
        modal.show();
    }

    private static String buildHtml(Activity activity, boolean z) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        sb.append("<style>");
        boolean dark = Ui.isDark(activity);
        String bodyColor = dark ? "#c8c8d8" : "#374151";
        String titleColor = dark ? "#ffffff" : "#1f2937";
        String copyColor = dark ? "#8a8a9a" : "#6b7280";
        sb.append("body{margin:0;padding:20px;background:transparent;color:").append(bodyColor).append(";font-family:sans-serif;font-size:12px;line-height:1.55;text-align:justify;text-justify:inter-word;word-wrap:break-word;}");
        sb.append(".title{font-size:17px;font-weight:700;color:").append(titleColor).append(";text-align:left;margin:0 0 3px 0;}");
        sb.append(".copy{font-size:11px;color:").append(copyColor).append(";text-align:left;margin:0;}");
        sb.append("hr{border:none;border-top:1px solid #3a3a55;margin:12px 0;}");
        sb.append("p{margin:0 0 10px 0;text-align:justify;}b{color:#e4e4e7;}");
        sb.append(".note{font-size:11px;color:#8a8a9a;text-align:left;margin-top:10px;}");
        sb.append("</style></head><body>");
        sb.append("<div class=\"title\">UnInvent® ").append(esc(version(activity))).append("</div>");
        sb.append("<div class=\"copy\">").append(esc(COPYRIGHT)).append("</div><hr>");
        String[] blocks = TEXT.split("\\n\\n");
        for (String block : blocks) {
            int nl = block.indexOf('\n');
            String head = nl >= 0 ? block.substring(0, nl) : "";
            String body = nl >= 0 ? block.substring(nl + 1) : block;
            sb.append("<p>");
            if (head.length() > 0) {
                sb.append("<b>").append(esc(head)).append("</b><br>");
            }
            sb.append(esc(body).replace("\n", "<br>")).append("</p>");
        }
        String monthYear = new java.text.SimpleDateFormat("MMMM yyyy", new java.util.Locale("es", "ES"))
                .format(new java.util.Date());
        monthYear = monthYear.substring(0, 1).toUpperCase(new java.util.Locale("es", "ES")) + monthYear.substring(1);
        sb.append("<p>Versión ").append(esc(version(activity))).append(" - ").append(esc(monthYear)).append("</p>");
        if (z) {
            sb.append("<p class=\"note\">Al continuar aceptas los términos anteriores.</p>");
        }
        sb.append("</body></html>");
        return sb.toString();
    }

    private static String esc(String str) {
        if (str == null) {
            return "";
        }
        return str.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static String version(Activity activity) {
        try {
            PackageInfo packageInfo = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
            return packageInfo.versionName == null ? BuildConfig.VERSION_NAME : packageInfo.versionName;
        } catch (Exception e) {
            return BuildConfig.VERSION_NAME;
        }
    }
}
