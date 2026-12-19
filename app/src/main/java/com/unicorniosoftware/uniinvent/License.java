package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.pm.PackageInfo;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public final class License {
    public static final String COPYRIGHT = "© 2026 UnicornioSoftware. Todos los derechos reservados.";
    private static final String TEXT = "ACUERDO DE LICENCIA DE USUARIO FINAL\n\n1. Titularidad y copyright\nEl software \"UniInvent\" (la \"Aplicación\"), incluido su código, diseño, iconos y textos, es propiedad de UnicornioSoftware y está protegido por las leyes de propiedad intelectual. Copyright © 2026 UnicornioSoftware. Todos los derechos reservados. El nombre y los logotipos de UnicornioSoftware no pueden usarse sin autorización previa y por escrito.\n\n2. Licencia otorgada\nSe concede una licencia personal, no exclusiva, no transferible y revocable para instalar y usar la Aplicación en dispositivos de tu propiedad o bajo tu control, con el fin de gestionar tu negocio. Esta licencia no transfiere la propiedad del software.\n\n3. Restricciones\nNo está permitido: copiar, modificar, distribuir, vender, alquilar, sublicenciar ni publicar la Aplicación o parte de ella sin autorización escrita; realizar ingeniería inversa, descompilar o desensamblar, salvo en la medida permitida por la ley; eliminar o alterar los avisos de copyright; usar la Aplicación para fines ilícitos.\n\n4. Datos y privacidad\nTodos los datos (productos, ventas y ajustes) se guardan localmente en tu dispositivo. La Aplicación no solicita conexión a internet, no envía información a servidores externos y no recopila datos personales. Eres responsable de las copias de seguridad y de la protección de tu equipo. Al borrar los datos desde Ajustes o desinstalar la Aplicación, la información se elimina de forma permanente.\n\n5. Exactitud de la información\nLos cálculos de stock, ingresos, ganancia e inversión son herramientas de apoyo. UnicornioSoftware no garantiza que los resultados estén libres de errores ni se responsabiliza de decisiones comerciales, pérdidas o daños derivados del uso de la información mostrada.\n\n6. Actualizaciones\nUnicornioSoftware puede publicar versiones nuevas o correcciones. Estas condiciones se aplican a las actualizaciones, salvo que se acompañen de una licencia distinta.\n\n7. Garantías y responsabilidad\nLa Aplicación se entrega \"tal cual\" y \"según disponibilidad\", sin garantías de ningún tipo, expresas o implícitas, incluidas las de comerciabilidad, idoneidad para un fin concreto y no infracción. En la máxima medida permitida por la ley, UnicornioSoftware no será responsable de daños directos, indirectos, incidentales o consecuentes, ni de la pérdida de datos o beneficios, derivados del uso o de la imposibilidad de usar la Aplicación.\n\n8. Terminación\nEsta licencia termina automáticamente si incumples sus términos. Al terminar, debes dejar de usar y desinstalar la Aplicación. Las cláusulas sobre titularidad, restricciones y responsabilidad sobreviven a la terminación.\n\n9. Legislación aplicable\nEste acuerdo se rige por las leyes de la República de Cuba, sin perjuicio de las normas de protección al consumidor que resulten aplicables en tu país.\n\n10. Aceptación\nAl pulsar \"Acepto\" confirmas que has leído y aceptas estos términos. Si no estás de acuerdo, pulsa \"No acepto\" y la Aplicación se cerrará.\n\nVersión 1.2 - diciembre de 2026";

    private License() {
    }

    public static void show(final Activity activity, boolean z) {
        LinearLayout linearLayoutColumn = Ui.column(activity);
        linearLayoutColumn.setPadding(Ui.dp(activity, 22.0f), Ui.dp(activity, 4.0f), Ui.dp(activity, 22.0f), Ui.dp(activity, 2.0f));
        linearLayoutColumn.addView(Ui.tv(activity, "UniInvent " + version(activity), 17.0f, -1, true));
        linearLayoutColumn.addView(Ui.tv(activity, COPYRIGHT, 11.0f, Ui.DIM, false), top(activity, 3));
        View viewDivider = Ui.divider(activity);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, Ui.dp(activity, 1.0f));
        layoutParams.topMargin = Ui.dp(activity, 12.0f);
        linearLayoutColumn.addView(viewDivider, layoutParams);
        TextView textViewTv = Ui.tv(activity, TEXT, 12.0f, -3550754, false);
        textViewTv.setLineSpacing(Ui.dp(activity, 3.0f), 1.0f);
        textViewTv.setTextIsSelectable(true);
        linearLayoutColumn.addView(textViewTv, top(activity, 12));
        if (z) {
            linearLayoutColumn.addView(Ui.tv(activity, "Al continuar aceptas los términos anteriores.", 11.0f, Ui.DIM, false), top(activity, 10));
        }
        ScrollView scrollView = new ScrollView(activity);
        scrollView.addView(linearLayoutColumn);
        AlertDialog.Builder cancelable = Ui.builder(activity).setTitle("Acuerdo de licencia").setView(scrollView).setCancelable(!z);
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
        AlertDialog alertDialogCreate = cancelable.create();
        alertDialogCreate.setCanceledOnTouchOutside(!z);
        alertDialogCreate.show();
        Ui.decorateDialog(alertDialogCreate);
    }

    public static String version(Activity activity) {
        try {
            PackageInfo packageInfo = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
            return packageInfo.versionName == null ? "1.0" : packageInfo.versionName;
        } catch (Exception e) {
            return "1.0";
        }
    }

    private static LinearLayout.LayoutParams top(Activity activity, int i) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = Ui.dp(activity, i);
        return layoutParams;
    }
}
