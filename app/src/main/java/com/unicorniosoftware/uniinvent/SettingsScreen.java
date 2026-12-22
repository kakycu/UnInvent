package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.text.InputFilter;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class SettingsScreen extends MainActivity.BaseScreen {
    private EditText fBusiness;
    private EditText fCurrency;
    private EditText fAddress;
    private EditText fPhone;
    private EditText fEmail;
    private EditText fWhatsapp;
    private EditText fWaMessage;
    private EditText fMin;
    private Switch fNegative;

    public SettingsScreen(Activity activity) {
        super(activity);
    }

    @Override // com.unicorniosoftware.uniinvent.MainActivity.BaseScreen
    public void refresh() {
        removeAllViews();
        final MainActivity mainActivityActivity = activity();
        Db db = Db.get(mainActivityActivity);
        ScrollView scrollView = new ScrollView(mainActivityActivity);
        scrollView.setFillViewport(true);
        scrollView.setClipToPadding(false);
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 2.0f), Ui.dp(mainActivityActivity, 2.0f), Ui.dp(mainActivityActivity, 2.0f), Ui.dp(mainActivityActivity, 28.0f));
        TextView titleSettings = Ui.title(mainActivityActivity, "Ajustes");
        Ui.iconText(titleSettings, "\uf013", "Ajustes");
        linearLayoutColumn.addView(titleSettings);
        linearLayoutColumn.addView(Ui.tv(mainActivityActivity, "Configura tu negocio y tus datos", 12.0f, Ui.DIM, false), top(mainActivityActivity, 2));
        linearLayoutColumn.addView(Ui.section(mainActivityActivity, "Negocio"), top(mainActivityActivity, 22));
        LinearLayout linearLayoutCard = Ui.card(mainActivityActivity);
        this.fBusiness = Ui.input(mainActivityActivity, "Nombre del negocio", db.business());
        EditText editTextInput = Ui.input(mainActivityActivity, "Símbolo (ej: $, S/, EUR)", db.currency());
        this.fCurrency = editTextInput;
        editTextInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
        this.fAddress = Ui.input(mainActivityActivity, "Dirección física del negocio", db.address());
        this.fPhone = Ui.input(mainActivityActivity, "Ej: +53 5 555 1234", db.phone());
        this.fPhone.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        this.fEmail = Ui.input(mainActivityActivity, "Ej: contacto@negocio.com", db.email());
        this.fEmail.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        this.fWhatsapp = Ui.input(mainActivityActivity, "Ej: +5355551234", db.whatsapp());
        this.fWhatsapp.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        this.fBusiness.setContentDescription("campo_negocio");
        this.fCurrency.setContentDescription("campo_moneda");
        this.fAddress.setContentDescription("campo_direccion");
        this.fPhone.setContentDescription("campo_telefono");
        this.fEmail.setContentDescription("campo_correo");
        this.fWhatsapp.setContentDescription("campo_whatsapp");
        field(linearLayoutCard, "Nombre", this.fBusiness);
        field(linearLayoutCard, "Moneda", this.fCurrency);
        field(linearLayoutCard, "Dirección física", this.fAddress);
        field(linearLayoutCard, "Teléfono", this.fPhone);
        field(linearLayoutCard, "Correo electrónico", this.fEmail);
        field(linearLayoutCard, "Número de WhatsApp", this.fWhatsapp);
        linearLayoutColumn.addView(linearLayoutCard, top(mainActivityActivity, 8));
        linearLayoutColumn.addView(Ui.section(mainActivityActivity, "WhatsApp"), top(mainActivityActivity, 22));
        LinearLayout linearLayoutWa = Ui.card(mainActivityActivity);
        linearLayoutWa.addView(Ui.tv(mainActivityActivity, "Personaliza el mensaje. Usa {negocio}, {direccion}, {telefono}, {correo} y {whatsapp} para insertar los datos automáticamente.", 11.0f, Ui.DIM, false));
        this.fWaMessage = Ui.textArea(mainActivityActivity, "Mensaje para WhatsApp", db.waMessage());
        this.fWaMessage.setContentDescription("campo_mensaje_wa");
        linearLayoutWa.addView(this.fWaMessage, top(mainActivityActivity, 8));
        LinearLayout linearLayoutWaRow = Ui.row(mainActivityActivity);
        TextView textViewWaCopy = Ui.button(mainActivityActivity, "Copiar mensaje", false, 46.0f);
        textViewWaCopy.setTextSize(2, 13.0f);
        textViewWaCopy.setContentDescription("copiar_wa");
        textViewWaCopy.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.14
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsScreen.this.copyWaMessage();
            }
        });
        TextView textViewWaSend = Ui.button(mainActivityActivity, "Enviar a WhatsApp", true, 46.0f);
        textViewWaSend.setTextSize(2, 13.0f);
        textViewWaSend.setContentDescription("enviar_wa");
        textViewWaSend.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.15
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsScreen.this.sendWhatsApp();
            }
        });
        linearLayoutWaRow.addView(textViewWaCopy, weight(mainActivityActivity, 1.0f, 0, 4));
        linearLayoutWaRow.addView(textViewWaSend, weight(mainActivityActivity, 1.0f, 4, 0));
        linearLayoutWa.addView(linearLayoutWaRow, top(mainActivityActivity, 10));
        linearLayoutWa.addView(Ui.tv(mainActivityActivity, "El botón abre WhatsApp con el mensaje listo para enviar.", 10.0f, Ui.DIM, false), top(mainActivityActivity, 8));
        linearLayoutColumn.addView(linearLayoutWa, top(mainActivityActivity, 8));
        linearLayoutColumn.addView(Ui.section(mainActivityActivity, "Inventario"), top(mainActivityActivity, 22));
        LinearLayout linearLayoutCard2 = Ui.card(mainActivityActivity);
        EditText editTextNumber = Ui.number(mainActivityActivity, "5", Ui.qty(db.defaultMinStock()));
        this.fMin = editTextNumber;
        editTextNumber.setContentDescription("campo_minimo_default");
        field(linearLayoutCard2, "Stock mínimo por defecto", this.fMin);
        linearLayoutCard2.addView(Ui.tv(mainActivityActivity, "Se usa cuando un producto tiene mínimo 0.", 11.0f, Ui.DIM, false), top(mainActivityActivity, 4));
        View viewDivider = Ui.divider(mainActivityActivity);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, Ui.dp(mainActivityActivity, 1.0f));
        layoutParams.topMargin = Ui.dp(mainActivityActivity, 14.0f);
        linearLayoutCard2.addView(viewDivider, layoutParams);
        LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
        LinearLayout linearLayoutColumn2 = Ui.column(mainActivityActivity);
        linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, "Permitir vender sin stock", 14.0f, Ui.TEXT, false));
        linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, "El stock puede quedar en negativo.", 11.0f, Ui.DIM, false), top(mainActivityActivity, 2));
        linearLayoutRow.addView(linearLayoutColumn2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        Switch r4 = new Switch(mainActivityActivity);
        this.fNegative = r4;
        r4.setChecked(db.allowNegative());
        linearLayoutRow.addView(this.fNegative);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = Ui.dp(mainActivityActivity, 12.0f);
        linearLayoutCard2.addView(linearLayoutRow, layoutParams2);
        TextView textViewButton = Ui.button(mainActivityActivity, "Gestionar categorías (" + db.categoryCount() + ")", false, 46.0f);
        textViewButton.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsScreen settingsScreen = SettingsScreen.this;
                settingsScreen.manageCategories(settingsScreen.activity());
            }
        });
        linearLayoutCard2.addView(textViewButton, top(mainActivityActivity, 14));
        TextView textViewCustomers = Ui.button(mainActivityActivity, "Gestionar clientes (" + db.customerCount() + ")", false, 46.0f);
        TextView textViewReports = Ui.button(mainActivityActivity, "Reporte de ventas del mes", false, 46.0f);
        textViewReports.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.getDefault());
                String month = sdf.format(new java.util.Date());
                double[] t = db.totalsForMonth(month);
                Activity a = activity();
                LinearLayout col = Ui.column(a);
                col.setPadding(Ui.dp(a, 16.0f), Ui.dp(a, 8.0f), Ui.dp(a, 16.0f), Ui.dp(a, 8.0f));
                col.addView(Ui.tv(a, "Ventas: " + Ui.money(a, t[1]), 14.0f, Ui.TEXT, true));
                col.addView(Ui.tv(a, "Ganancia: " + Ui.money(a, t[2]), 14.0f, Ui.TEXT, false), top(a, 4));
                col.addView(Ui.tv(a, "Unidades: " + Ui.qty(t[3]), 14.0f, Ui.TEXT, false), top(a, 4));

                java.util.Calendar cal = java.util.Calendar.getInstance();
                int year = cal.get(java.util.Calendar.YEAR);
                int mon = cal.get(java.util.Calendar.MONTH) + 1;
                int lastDay = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
                List<String> labels = new java.util.ArrayList<>();
                List<Double> vals = new java.util.ArrayList<>();
                for (int d = 1; d <= lastDay; d++) {
                    String ds = String.format("%04d-%02d-%02d", year, mon, d);
                    labels.add(String.valueOf(d));
                    vals.add(db.totalsForDate(ds)[1]);
                }
                BarChartView chart = new BarChartView(a);
                chart.setData(labels, vals);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Ui.dp(a, 160));
                lp.topMargin = Ui.dp(a, 8);
                col.addView(chart, lp);

                ScrollView scroll = new ScrollView(a);
                scroll.addView(col);
                Ui.builder(a).setTitle("Reporte " + month).setView(scroll)
                        .setPositiveButton("Cerrar", (android.content.DialogInterface.OnClickListener) null).show();
            }
        });

        linearLayoutCard2.addView(textViewReports, top(mainActivityActivity, 13));
        TextView textViewMargins = Ui.button(mainActivityActivity, "Margen por categoría", false, 46.0f);
        textViewMargins.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Db db = Db.get(activity());
                java.util.Map<String, double[]> map = new java.util.HashMap<>();
                for (Db.Product p : db.products("", false)) {
                    String cat = (p.category == null || p.category.isEmpty()) ? "General" : p.category;
                    if (!map.containsKey(cat)) {
                        map.put(cat, new double[]{0.0, 0.0});
                    }
                    double[] v = map.get(cat);
                    v[0] += 1.0;
                    if (p.price > 0.0) {
                        v[1] += (p.price - p.cost) / p.price * 100.0;
                    }
                }
                StringBuilder sb = new StringBuilder();
                for (java.util.Map.Entry<String, double[]> e : map.entrySet()) {
                    double avg = e.getValue()[0] > 0 ? e.getValue()[1] / e.getValue()[0] : 0.0;
                    sb.append(e.getKey()).append(": ").append(String.format(java.util.Locale.getDefault(), "%.1f", avg)).append("%\n");
                }
                if (sb.length() == 0) {
                    sb.append("Sin productos");
                }
                Ui.builder(activity()).setTitle("Margen por categoría").setMessage(sb.toString()).setPositiveButton("Cerrar", (android.content.DialogInterface.OnClickListener) null).show();
            }
        });
        linearLayoutCard2.addView(textViewMargins, top(mainActivityActivity, 13));
        textViewCustomers.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.21
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsScreen.this.activity().manageCustomers();
            }
        });
        linearLayoutCard2.addView(textViewCustomers, top(mainActivityActivity, 8));
        linearLayoutColumn.addView(linearLayoutCard2, top(mainActivityActivity, 8));
        linearLayoutColumn.addView(Ui.section(mainActivityActivity, "Tema"), top(mainActivityActivity, 22));
        LinearLayout linearLayoutTheme = Ui.card(mainActivityActivity);
        String currentTheme = Ui.themeMode(mainActivityActivity);
        LinearLayout linearLayoutThemeRow = Ui.row(mainActivityActivity);
        TextView btnSystem = Ui.button(mainActivityActivity, "Sistema", "system".equals(currentTheme), 46.0f);
        Ui.iconText(btnSystem, "\uf53f", "Sistema");
        btnSystem.setTextSize(2, 13.0f);
        btnSystem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Ui.setThemeMode(mainActivityActivity, "system");
                Ui.applyTheme(mainActivityActivity);
                mainActivityActivity.recreate();
            }
        });
        TextView btnLight = Ui.button(mainActivityActivity, "Claro", "light".equals(currentTheme), 46.0f);
        Ui.iconText(btnLight, "\uf53f", "Claro");
        btnLight.setTextSize(2, 13.0f);
        btnLight.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Ui.setThemeMode(mainActivityActivity, "light");
                Ui.applyTheme(mainActivityActivity);
                mainActivityActivity.recreate();
            }
        });
        TextView btnDark = Ui.button(mainActivityActivity, "Oscuro", "dark".equals(currentTheme), 46.0f);
        Ui.iconText(btnDark, "\uf53f", "Oscuro");
        btnDark.setTextSize(2, 13.0f);
        btnDark.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Ui.setThemeMode(mainActivityActivity, "dark");
                Ui.applyTheme(mainActivityActivity);
                mainActivityActivity.recreate();
            }
        });
        linearLayoutThemeRow.addView(btnSystem, weight(mainActivityActivity, 1.0f, 0, 4));
        linearLayoutThemeRow.addView(btnLight, weight(mainActivityActivity, 1.0f, 4, 4));
        linearLayoutThemeRow.addView(btnDark, weight(mainActivityActivity, 1.0f, 4, 0));
        linearLayoutTheme.addView(linearLayoutThemeRow);
        linearLayoutTheme.addView(Ui.tv(mainActivityActivity, "Elige si la app sigue el sistema, o fuerza tema claro u oscuro.", 11.0f, Ui.DIM, false), top(mainActivityActivity, 8));
        linearLayoutColumn.addView(linearLayoutTheme, top(mainActivityActivity, 8));
        linearLayoutColumn.addView(Ui.section(mainActivityActivity, "Datos"), top(mainActivityActivity, 26));
        LinearLayout linearLayoutCard3 = Ui.card(mainActivityActivity);
        LinearLayout linearLayoutRow2 = Ui.row(mainActivityActivity);
        linearLayoutRow2.addView(miniStat("Productos", String.valueOf(db.productCount())), weight(mainActivityActivity, 1.0f, 0, 5));
        linearLayoutRow2.addView(miniStat("Ventas", String.valueOf(db.saleCount())), weight(mainActivityActivity, 1.0f, 5, 0));
        linearLayoutCard3.addView(linearLayoutRow2);
        View viewDivider2 = Ui.divider(mainActivityActivity);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, Ui.dp(mainActivityActivity, 1.0f));
        layoutParams3.topMargin = Ui.dp(mainActivityActivity, 13.0f);
        linearLayoutCard3.addView(viewDivider2, layoutParams3);
        LinearLayout linearLayoutCsv = Ui.row(mainActivityActivity);
        TextView textViewButton2 = Ui.button(mainActivityActivity, "Exportar CSV", false, 46.0f);
        textViewButton2.setTextSize(2, 13.0f);
        textViewButton2.setContentDescription("exportar_csv");
        // Si no hay productos en la base de datos, deshabilitar Exportar CSV
        if (db.productCount() <= 0) {
            textViewButton2.setEnabled(false);
            textViewButton2.setAlpha(0.4f);
        }
        textViewButton2.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (db.productCount() <= 0) return;
                SettingsScreen.this.exportCsv(mainActivityActivity);
            }
        });
        TextView textViewButton3 = Ui.button(mainActivityActivity, "Importar CSV", false, 46.0f);
        textViewButton3.setTextSize(2, 13.0f);
        textViewButton3.setContentDescription("importar_csv");
        textViewButton3.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsScreen.this.pickCsv(mainActivityActivity);
            }
        });
        linearLayoutCsv.addView(textViewButton2, weight(mainActivityActivity, 1.0f, 0, 4));
        linearLayoutCsv.addView(textViewButton3, weight(mainActivityActivity, 1.0f, 4, 0));
        linearLayoutCard3.addView(linearLayoutCsv, top(mainActivityActivity, 13));
        TextView textViewDemo = Ui.button(mainActivityActivity, "Crear Datos de Ejemplo", false, 46.0f);
        textViewDemo.setTextSize(2, 13.0f);
        textViewDemo.setTextColor(Ui.GREEN);
        textViewDemo.setContentDescription("crear_datos_ejemplo");
        textViewDemo.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.16
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsScreen.this.confirmDemoData(mainActivityActivity);
            }
        });
        linearLayoutCard3.addView(textViewDemo, top(mainActivityActivity, 8));
        TextView textViewButton4 = Ui.button(mainActivityActivity, "Borrar todos los datos", false, 46.0f);
        textViewButton4.setTextColor(Ui.RED);
        textViewButton4.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsScreen.this.confirmWipe(mainActivityActivity);
            }
        });
        linearLayoutCard3.addView(textViewButton4, top(mainActivityActivity, 8));
        linearLayoutColumn.addView(linearLayoutCard3, top(mainActivityActivity, 8));
        linearLayoutColumn.addView(Ui.section(mainActivityActivity, "Acerca de"), top(mainActivityActivity, 26));
        LinearLayout linearLayoutCard4 = Ui.card(mainActivityActivity);
        LinearLayout linearLayoutRow3 = Ui.row(mainActivityActivity);
        linearLayoutRow3.addView(Ui.faIcon(mainActivityActivity, "\uf466", Ui.ACCENT, 26.0f));
        LinearLayout linearLayoutColumn3 = Ui.column(mainActivityActivity);
        linearLayoutColumn3.addView(Ui.tv(mainActivityActivity, "UnInvent® " + License.version(mainActivityActivity), 16.0f, Ui.TEXT, true));
        linearLayoutColumn3.addView(Ui.tv(mainActivityActivity, License.COPYRIGHT, 11.0f, Ui.DIM, false), top(mainActivityActivity, 3));
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams4.leftMargin = Ui.dp(mainActivityActivity, 12.0f);
        linearLayoutRow3.addView(linearLayoutColumn3, layoutParams4);
        linearLayoutCard4.addView(linearLayoutRow3);
        TextView textViewAbout = Ui.button(mainActivityActivity, "Sobre y Actualiz.", false, 46.0f);
        textViewAbout.setContentDescription("sobre_y_actualizar");
        textViewAbout.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.22
            @Override
            public void onClick(View view) {
                SettingsScreen.this.activity().showAbout();
            }
        });
        linearLayoutCard4.addView(textViewAbout, top(mainActivityActivity, 13));
        TextView textViewChangelog = Ui.button(mainActivityActivity, "Control de cambios", false, 46.0f);
        textViewChangelog.setContentDescription("control_de_cambios");
        textViewChangelog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW,
                            android.net.Uri.parse("https://github.com/kakycu/UnInvent/releases"));
                    SettingsScreen.this.activity().startActivity(intent);
                } catch (Exception e) {
                    Ui.toast(SettingsScreen.this.activity(), "No se pudo abrir el navegador.");
                }
            }
        });
        linearLayoutCard4.addView(textViewChangelog, top(mainActivityActivity, 13));
        TextView textViewButton5 = Ui.button(mainActivityActivity, "Ver acuerdo de licencia", false, 46.0f);
        textViewButton5.setContentDescription("ver_licencia");
        textViewButton5.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                License.show(SettingsScreen.this.activity(), false);
            }
        });
        linearLayoutCard4.addView(textViewButton5, top(mainActivityActivity, 13));
        TextView textViewClose = Ui.button(mainActivityActivity, "Cerrar aplicación", false, 46.0f);
        textViewClose.setTextColor(Ui.RED);
        textViewClose.setContentDescription("cerrar_app");
        textViewClose.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.19
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsScreen.this.confirmClose(mainActivityActivity);
            }
        });
        linearLayoutCard4.addView(textViewClose, top(mainActivityActivity, 10));
        linearLayoutCard4.addView(Ui.tv(mainActivityActivity, "Producto registrado a nombre de UnicornioSoftware. El uso de esta aplicación implica la aceptación del acuerdo de licencia.", 10.0f, Ui.DIM, false), top(mainActivityActivity, 10));
        linearLayoutColumn.addView(linearLayoutCard4, top(mainActivityActivity, 8));
        scrollView.addView(linearLayoutColumn);
        addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        addView(Ui.divider(mainActivityActivity), new LinearLayout.LayoutParams(-1, Ui.dp(mainActivityActivity, 1.0f)));
        LinearLayout linearLayoutRow4 = Ui.row(mainActivityActivity);
        linearLayoutRow4.setPadding(0, Ui.dp(mainActivityActivity, 9.0f), 0, Ui.dp(mainActivityActivity, 10.0f));
        TextView textViewButton6 = Ui.button(mainActivityActivity, "Guardar ajustes", true, 50.0f);
        textViewButton6.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsScreen.this.saveSettings(mainActivityActivity);
            }
        });
        linearLayoutRow4.addView(textViewButton6, new LinearLayout.LayoutParams(-1, -2));
        addView(linearLayoutRow4);
    }

    private View miniStat(String str, String str2) {
        MainActivity mainActivityActivity = activity();
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setGravity(17);
        linearLayoutColumn.setBackground(Ui.bg(mainActivityActivity, Ui.CARD2, 12.0f));
        linearLayoutColumn.setPadding(0, Ui.dp(mainActivityActivity, 10.0f), 0, Ui.dp(mainActivityActivity, 10.0f));
        TextView textViewTv = Ui.tv(mainActivityActivity, str2, 20.0f, Ui.TEXT, true);
        textViewTv.setGravity(17);
        linearLayoutColumn.addView(textViewTv);
        TextView textViewTv2 = Ui.tv(mainActivityActivity, str, 10.0f, Ui.DIM, true);
        textViewTv2.setGravity(17);
        linearLayoutColumn.addView(textViewTv2, top(mainActivityActivity, 2));
        return linearLayoutColumn;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void manageCategories(final Activity activity) {
        List<Db.Category> listCategories = Db.get(activity).categories();
        LinearLayout linearLayoutColumn = Ui.column(activity);
        linearLayoutColumn.setPadding(Ui.dp(activity, 20.0f), Ui.dp(activity, 4.0f), Ui.dp(activity, 20.0f), Ui.dp(activity, 4.0f));
        if (listCategories.isEmpty()) {
            linearLayoutColumn.addView(Ui.tv(activity, "Aún no hay categorías.", 13.0f, Ui.DIM, false));
            linearLayoutColumn.addView(Ui.tv(activity, "Crea una aquí o escribiendo la categoría al guardar un producto.", 11.0f, Ui.DIM, false), top(activity, 4));
        }
        for (final Db.Category category : listCategories) {
            LinearLayout linearLayoutRow = Ui.row(activity);
            linearLayoutRow.setBackground(Ui.rippleOutline(activity, Ui.CARD2, Ui.HAIR, 12.0f, 587202559));
            linearLayoutRow.setPadding(Ui.dp(activity, 12.0f), Ui.dp(activity, 11.0f), Ui.dp(activity, 12.0f), Ui.dp(activity, 11.0f));
            LinearLayout linearLayoutColumn2 = Ui.column(activity);
            linearLayoutColumn2.addView(Ui.tv(activity, category.name, 14.0f, Ui.TEXT, true));
            linearLayoutColumn2.addView(Ui.tv(activity, "costo " + Ui.money(activity, category.cost) + "  -  precio " + Ui.money(activity, category.price), 10.0f, Ui.DIM, false), top(activity, 2));
            linearLayoutRow.addView(linearLayoutColumn2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayoutRow.addView(Ui.faIcon(activity, "\uf044", Ui.DIM, 13.0f));
            linearLayoutRow.setClickable(true);
            linearLayoutRow.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.7
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsScreen.this.categoryDialog(activity, category.id);
                }
            });
            linearLayoutColumn.addView(linearLayoutRow, top(activity, 7));
        }
        ScrollView scrollView = new ScrollView(activity);
        scrollView.addView(linearLayoutColumn);
        Ui.builder(activity).setTitle("Categorias").setView(scrollView).setPositiveButton("Nueva", new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.8
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                SettingsScreen.this.categoryDialog(activity, 0L);
            }
        }).setNegativeButton("Cerrar", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void categoryDialog(Activity activity, long j) {
        Db db = Db.get(activity);
        Db.Category categoryCategoryById = j > 0 ? db.categoryById(j) : null;
        boolean z = categoryCategoryById == null;
        if (z) {
            categoryCategoryById = new Db.Category();
        }
        Db.Category category = categoryCategoryById;
        LinearLayout linearLayoutColumn = Ui.column(activity);
        linearLayoutColumn.setPadding(Ui.dp(activity, 20.0f), Ui.dp(activity, 4.0f), Ui.dp(activity, 20.0f), 0);
        EditText editTextInput = Ui.input(activity, "Ej: Bebidas", z ? "" : category.name);
        EditText editTextNumber = Ui.number(activity, "0.00", z ? "" : Ui.num(category.cost));
        EditText editTextNumber2 = Ui.number(activity, "0.00", z ? "" : Ui.num(category.price));
        editTextInput.setContentDescription("campo_cat_nombre");
        editTextNumber.setContentDescription("campo_cat_costo");
        editTextNumber2.setContentDescription("campo_cat_precio");
        field(linearLayoutColumn, "Nombre de la categoría", editTextInput);
        LinearLayout linearLayoutRow = Ui.row(activity);
        LinearLayout linearLayoutColumn2 = Ui.column(activity);
        linearLayoutColumn2.addView(Ui.tv(activity, "Costo unitario", 11.0f, Ui.DIM, false), top(activity, 12));
        linearLayoutColumn2.addView(editTextNumber, top(activity, 5));
        linearLayoutRow.addView(linearLayoutColumn2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout linearLayoutColumn3 = Ui.column(activity);
        linearLayoutColumn3.addView(Ui.tv(activity, "Precio de venta", 11.0f, Ui.DIM, false), top(activity, 12));
        linearLayoutColumn3.addView(editTextNumber2, top(activity, 5));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = Ui.dp(activity, 10.0f);
        linearLayoutRow.addView(linearLayoutColumn3, layoutParams);
        linearLayoutColumn.addView(linearLayoutRow);
        linearLayoutColumn.addView(Ui.tv(activity, "Al guardar, los productos de esta categoría toman estos precios (el stock no cambia).", 10.0f, Ui.DIM, false), top(activity, 10));
        ScrollView scrollView = new ScrollView(activity);
        scrollView.addView(linearLayoutColumn);
        Modal.Builder negativeButton = Ui.builder(activity).setTitle(z ? "Nueva categoria" : "Editar categoria").setView(scrollView).setPositiveButton("Guardar", (DialogInterface.OnClickListener) null).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null);
        if (!z) {
            negativeButton.setNeutralButton("Eliminar", (DialogInterface.OnClickListener) null);
        }
        Modal alertDialogCreate = negativeButton.create();
        alertDialogCreate.setOnShowListener(new AnonymousClass9(alertDialogCreate, editTextInput, activity, category, editTextNumber, editTextNumber2, z, db));
        alertDialogCreate.show();
        Ui.decorateDialog(alertDialogCreate);
    }

    /* JADX INFO: renamed from: com.unicorniosoftware.uniinvent.SettingsScreen$9, reason: invalid class name */
    class AnonymousClass9 implements DialogInterface.OnShowListener {
        final /* synthetic */ Activity val$a;
        final /* synthetic */ Db.Category val$c;
        final /* synthetic */ Db val$db;
        final /* synthetic */ Modal val$dialog;
        final /* synthetic */ EditText val$fCost;
        final /* synthetic */ EditText val$fName;
        final /* synthetic */ EditText val$fPrice;
        final /* synthetic */ boolean val$isNew;

        AnonymousClass9(Modal alertDialog, EditText editText, Activity activity, Db.Category category, EditText editText2, EditText editText3, boolean z, Db db) {
            this.val$dialog = alertDialog;
            this.val$fName = editText;
            this.val$a = activity;
            this.val$c = category;
            this.val$fCost = editText2;
            this.val$fPrice = editText3;
            this.val$isNew = z;
            this.val$db = db;
        }

        @Override // android.content.DialogInterface.OnShowListener
        public void onShow(DialogInterface dialogInterface) {
            this.val$dialog.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.9.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    String strTrim = AnonymousClass9.this.val$fName.getText().toString().trim();
                    if (strTrim.isEmpty()) {
                        Ui.toast(AnonymousClass9.this.val$a, "Escribe un nombre");
                        return;
                    }
                    AnonymousClass9.this.val$c.name = strTrim;
                    AnonymousClass9.this.val$c.cost = Math.max(0.0d, Ui.parse(AnonymousClass9.this.val$fCost.getText().toString()));
                    AnonymousClass9.this.val$c.price = Math.max(0.0d, Ui.parse(AnonymousClass9.this.val$fPrice.getText().toString()));
                    if (AnonymousClass9.this.val$isNew) {
                        AnonymousClass9.this.val$db.insertCategory(AnonymousClass9.this.val$c);
                    } else {
                        AnonymousClass9.this.val$db.updateCategory(AnonymousClass9.this.val$c);
                    }
                    AnonymousClass9.this.val$dialog.dismiss();
                    Ui.toast(AnonymousClass9.this.val$a, AnonymousClass9.this.val$isNew ? "Categoria creada" : "Categoria actualizada");
                    SettingsScreen.this.activity().refreshAll();
                }
            });
            Button button = this.val$dialog.getButton(-3);
            if (button != null) {
                button.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.9.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        Ui.builder(AnonymousClass9.this.val$a).setTitle("Eliminar categoría").setMessage("Los productos de \"" + AnonymousClass9.this.val$c.name + "\" se conservan, pero quedan sin categoría.").setPositiveButton("Eliminar", new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.9.2.1
                            @Override // android.content.DialogInterface.OnClickListener
                            public void onClick(DialogInterface dialogInterface2, int i) {
                                AnonymousClass9.this.val$db.deleteCategory(AnonymousClass9.this.val$c.id);
                                AnonymousClass9.this.val$dialog.dismiss();
                                SettingsScreen.this.activity().refreshAll();
                            }
                        }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
                    }
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveSettings(Activity activity) {
        Db db = Db.get(activity);
        String strTrim = this.fBusiness.getText().toString().trim();
        String strTrim2 = this.fCurrency.getText().toString().trim();
        double d = Ui.parse(this.fMin.getText().toString());
        if (strTrim.isEmpty()) {
            strTrim = "Mi negocio";
        }
        db.setBusiness(strTrim);
        db.setCurrency(strTrim2);
        db.setAddress(this.fAddress.getText().toString().trim());
        db.setPhone(this.fPhone.getText().toString().trim());
        db.setEmail(this.fEmail.getText().toString().trim());
        db.setWhatsapp(this.fWhatsapp.getText().toString().trim());
        db.setWaMessage(this.fWaMessage.getText().toString());
        db.setDefaultMinStock(Math.max(0.0d, d));
        db.setAllowNegative(this.fNegative.isChecked());
        Ui.toast(activity, "Ajustes guardados");
        activity().refreshAll();
    }

    private static String textOf(EditText editText) {
        return editText == null ? "" : editText.getText().toString().trim();
    }

    private String buildWaMessage() {
        String template = this.fWaMessage == null ? "" : this.fWaMessage.getText().toString();
        if (template.trim().isEmpty()) {
            template = Db.DEFAULT_WA_MESSAGE;
        }
        return template.replace("{negocio}", textOf(this.fBusiness))
                .replace("{direccion}", textOf(this.fAddress))
                .replace("{telefono}", textOf(this.fPhone))
                .replace("{correo}", textOf(this.fEmail))
                .replace("{whatsapp}", textOf(this.fWhatsapp));
    }

    private void copyWaMessage() {
        MainActivity mainActivityActivity = activity();
        ClipboardManager clipboardManager = (ClipboardManager) mainActivityActivity.getSystemService("clipboard");
        if (clipboardManager == null) {
            return;
        }
        clipboardManager.setPrimaryClip(ClipData.newPlainText("Mensaje WhatsApp", buildWaMessage()));
        Ui.toast(mainActivityActivity, "Mensaje copiado");
    }

    private void sendWhatsApp() {
        MainActivity mainActivityActivity = activity();
        String digits = textOf(this.fWhatsapp).replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            Ui.toast(mainActivityActivity, "Escribe el número de WhatsApp");
            return;
        }
        String message = buildWaMessage();
        if (message.trim().isEmpty()) {
            Ui.toast(mainActivityActivity, "Escribe un mensaje para WhatsApp");
            return;
        }
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/" + digits + "?text=" + Uri.encode(message)));
        try {
            mainActivityActivity.startActivity(intent);
        } catch (Exception e) {
            Ui.toast(mainActivityActivity, "No se pudo abrir WhatsApp");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pickCsv(Activity activity) {
        Intent intent = new Intent("android.intent.action.GET_CONTENT");
        intent.addCategory("android.intent.category.OPENABLE");
        intent.setType("*/*");
        try {
            activity.startActivityForResult(Intent.createChooser(intent, "Elegir archivo CSV"), MainActivity.REQ_IMPORT_CSV);
        } catch (Exception e) {
            Ui.toast(activity, "No hay un explorador de archivos disponible");
        }
    }

    /* JADX WARN: Code duplicated, block: B:13:0x002d  */
    public void onCsvPicked(final Uri uri) {
        final MainActivity mainActivityActivity = activity();
        String name = null;
        Cursor cursor = null;
        try {
            cursor = mainActivityActivity.getContentResolver().query(uri, new String[]{"_display_name"}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                name = cursor.getString(0);
            }
        } catch (Exception e) {
            name = null;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        if (name == null || name.length() == 0) {
            name = uri.getLastPathSegment();
            if (name != null && name.indexOf('/') >= 0) {
                name = name.substring(name.lastIndexOf('/') + 1);
            }
        }
        final String fileName = name;
        Ui.builder(mainActivityActivity).setTitle("Importar CSV").setMessage((fileName == null ? "" : "Archivo: " + fileName + "\n\n") + "Reemplazar: borra los productos, ventas, clientes y deudas actuales y restaura el archivo.\n\nAgregar: conserva lo actual y añade lo nuevo. Los productos con el mismo nombre no se duplican.").setPositiveButton("Reemplazar", new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.11
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                SettingsScreen.this.doImport(mainActivityActivity, uri, true);
            }
        }).setNeutralButton("Agregar", new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.10
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                SettingsScreen.this.doImport(mainActivityActivity, uri, false);
            }
        }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doImport(Activity activity, Uri uri, boolean z) {
        try {
            CsvImport.Result resultImportFrom = CsvImport.importFrom(activity, uri, z);
            activity().refreshAll();
            String str = (z ? "Datos reemplazados." : "Datos agregados.") + "\n\nProductos: " + resultImportFrom.products + "\nVentas: " + resultImportFrom.sales + "\nCategorías: " + resultImportFrom.categories + "\nClientes: " + resultImportFrom.customers + "\nDeudas: " + resultImportFrom.debts;
            if (resultImportFrom.skipped > 0) {
                str = str + "\n\nFilas omitidas: " + resultImportFrom.skipped;
            }
            Ui.builder(activity).setTitle("Importación completada").setMessage(str).setPositiveButton("Aceptar", (DialogInterface.OnClickListener) null).show();
        } catch (Exception e) {
            Ui.builder(activity).setTitle("No se pudo importar").setMessage(e.getMessage() == null ? "El archivo no es válido." : e.getMessage()).setPositiveButton("Cerrar", (DialogInterface.OnClickListener) null).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void exportCsv(Activity activity) {
        try {
            String fileName = "uninvent_" + new SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(new Date()) + ".csv";
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("text/csv");
            intent.putExtra(Intent.EXTRA_TITLE, fileName);
            activity.startActivityForResult(intent, MainActivity.REQ_EXPORT_CSV);
        } catch (Exception e) {
            Ui.toast(activity, "No hay un explorador de archivos disponible");
        }
    }

    public void onCsvExportPicked(final Uri uri) {
        final MainActivity mainActivityActivity = activity();
        try {
            OutputStream outputStream = mainActivityActivity.getContentResolver().openOutputStream(uri);
            if (outputStream == null) {
                throw new Exception("No se pudo abrir el archivo.");
            }
            OutputStreamWriter outputStreamWriter = new OutputStreamWriter(outputStream, "UTF-8");
            writeCsv(outputStreamWriter, mainActivityActivity);
            outputStreamWriter.close();
            Ui.builder(mainActivityActivity)
                    .setTitle("CSV exportado")
                    .setMessage("El archivo se guardó correctamente.\n\nIncluye productos, ventas con su hora, clientes y deudas.")
                    .setPositiveButton("Aceptar", (DialogInterface.OnClickListener) null)
                    .setNeutralButton("Compartir", new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.17
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialogInterface, int i) {
                            shareCsv(mainActivityActivity, uri);
                        }
                    }).show();
        } catch (Exception e) {
            Ui.toast(mainActivityActivity, "Error al exportar: " + e.getMessage());
        }
    }

    private void writeCsv(OutputStreamWriter outputStreamWriter, Activity activity) throws Exception {
        Db db = Db.get(activity);
        outputStreamWriter.write(65279);
        outputStreamWriter.write("Producto,Categoría,Código de barras,Costo,Precio,Stock,Mínimo\n");
        for (Db.Product product : db.products(null, false)) {
            outputStreamWriter.write(csv(product.name) + "," + csv(product.category) + "," + csv(product.barcode) + "," + Ui.csvNum(product.cost) + "," + Ui.csvNum(product.price) + "," + Ui.csvNum(product.stock) + "," + Ui.csvNum(product.minStock) + "\n");
        }
        outputStreamWriter.write("\nFecha,Producto,Cantidad,PrecioUnitario,CostoUnitario,Total,Ganancia,Hora\n");
        for (Db.Sale sale : db.allSales()) {
            outputStreamWriter.write(sale.date + "," + csv(sale.productName) + "," + Ui.csvNum(sale.qty) + "," + Ui.csvNum(sale.unitPrice) + "," + Ui.csvNum(sale.unitCost) + "," + Ui.csvNum(sale.total) + "," + Ui.csvNum(sale.profit) + "," + timeOf(sale.createdAt) + "\n");
        }
        outputStreamWriter.write("\nCliente,Teléfono,Dirección,WhatsApp,Nota\n");
        for (Db.Customer customer : db.customers()) {
            outputStreamWriter.write(csv(customer.name) + "," + csv(customer.phone) + "," + csv(customer.address) + "," + csv(customer.whatsapp) + "," + csv(customer.note) + "\n");
        }
        outputStreamWriter.write("\nFecha,Cliente,Monto,Abonado,Vence,Nota\n");
        for (Db.Debt debt : db.debts(false)) {
            outputStreamWriter.write(debt.date + "," + csv(debt.customerName) + "," + Ui.csvNum(debt.amount) + "," + Ui.csvNum(debt.paid) + "," + csv(debt.dueDate) + "," + csv(debt.note) + "\n");
        }
    }

    private static String timeOf(long millis) {
        if (millis <= 0) {
            return "";
        }
        return new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date(millis));
    }

    private void shareCsv(Activity activity, Uri uri) {
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/csv");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivity(Intent.createChooser(intent, "Compartir CSV"));
        } catch (Exception e) {
            Ui.toast(activity, "No se pudo compartir el archivo");
        }
    }

    private void confirmClose(final Activity activity) {
        Ui.builder(activity).setTitle("Cerrar aplicación").setMessage("¿Seguro que desea Cerrar la Aplicación UnInvent® de Inventarios y ventas?").setPositiveButton("Cerrar", new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.20
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                activity.finishAffinity();
            }
        }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    private void confirmDemoData(final Activity activity) {
        Ui.builder(activity).setTitle("Crear Datos de Ejemplo").setMessage("Se agregarán 150 productos de impresión, ropa, calzado y aseo, 30 categorías, 30 clientes, 250 ventas con horas distintas y 75 deudas de todos los tipos.\n\nSe conservan los datos actuales; los productos con el mismo nombre no se duplican.").setPositiveButton("Crear", new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.18
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                SettingsScreen.this.createDemoData(activity);
            }
        }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    private void createDemoData(Activity activity) {
        File temp = new File(activity.getCacheDir(), "datos_ejemplo.csv");
        try {
            InputStream inputStream = activity.getAssets().open("datos_ejemplo.csv");
            FileOutputStream fileOutputStream = new FileOutputStream(temp);
            byte[] buffer = new byte[8192];
            int read;
            while ((read = inputStream.read(buffer)) != -1) {
                fileOutputStream.write(buffer, 0, read);
            }
            inputStream.close();
            fileOutputStream.close();
            CsvImport.Result result = CsvImport.importFrom(activity, Uri.fromFile(temp), false);
            temp.delete();
            activity().refreshAll();
            String message = "Productos: " + result.products + "\nVentas: " + result.sales + "\nCategorías: " + result.categories + "\nClientes: " + result.customers + "\nDeudas: " + result.debts;
            Ui.builder(activity).setTitle("Datos de ejemplo creados").setMessage(message).setPositiveButton("Aceptar", (DialogInterface.OnClickListener) null).show();
        } catch (Exception e) {
            temp.delete();
            Ui.toast(activity, "No se pudieron crear los datos: " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmWipe(final Activity activity) {
        Db db = Db.get(activity);
        String detail = "Se borrarán " + db.productCount() + " productos, " + db.saleCount() + " ventas y " + db.customerCount() + " clientes, incluyendo imágenes.";
        ConfirmDialog.show(activity,
                "Confirmar operación",
                detail,
                "¿Está seguro que desea proceder?",
                "Esta operación es irreversible a menos que tenga una copia anterior.",
                "Cancelar",
                "CONTINUAR",
                new Runnable() {
                    @Override
                    public void run() {
                        Db.get(activity).clearAll();
                        ProductImages.clearAll(activity);
                        Ui.toast(activity, "Datos borrados");
                        SettingsScreen.this.activity().refreshAll();
                    }
                });
    }

    private void field(LinearLayout linearLayout, String str, View view) {
        MainActivity mainActivityActivity = activity();
        linearLayout.addView(Ui.tv(mainActivityActivity, str, 11.0f, Ui.DIM, false), top(mainActivityActivity, 12));
        linearLayout.addView(view, top(mainActivityActivity, 5));
    }

    private static String csv(String str) {
        if (str == null) {
            return "";
        }
        String strReplace = str.replace("\"", "\"\"");
        if (strReplace.contains(",") || strReplace.contains("\"") || strReplace.contains("\n")) {
            return "\"" + strReplace + "\"";
        }
        return strReplace;
    }

    private LinearLayout.LayoutParams weight(Activity activity, float f, int i, int i2) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, f);
        layoutParams.setMargins(Ui.dp(activity, i), 0, Ui.dp(activity, i2), 0);
        return layoutParams;
    }

    private LinearLayout.LayoutParams top(Activity activity, int i) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = Ui.dp(activity, i);
        return layoutParams;
    }
}
