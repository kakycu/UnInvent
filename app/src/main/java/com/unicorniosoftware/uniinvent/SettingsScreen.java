package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.Editable;
import android.text.InputFilter;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.StyleSpan;
import android.view.View;
import android.view.Window;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class SettingsScreen extends MainActivity.BaseScreen {
    private EditText fBusiness;
    private String fType = BusinessManager.DEFAULT_TYPE;
    private EditText fCurrency;
    private EditText fAddress;
    private EditText fPhone;
    private EditText fEmail;
    private EditText fWhatsapp;
    private EditText fWaMessage;
    private EditText fMin;
    private EditText fUsdRate;
    private EditText fEurRate;
    private Switch fNegative;
    private Runnable categoryListRefresh;
    private final java.util.Set<String> expandedCards = new java.util.HashSet<>();

    public SettingsScreen(Activity activity) {
        super(activity);
    }

    @Override // com.unicorniosoftware.uniinvent.MainActivity.BaseScreen
    public void refresh() {
        int restoreScroll = -1;
        if (isShown() && getChildCount() > 0 && getChildAt(0) instanceof ScrollView) {
            restoreScroll = ((ScrollView) getChildAt(0)).getScrollY();
        }
        removeAllViews();
        final MainActivity mainActivityActivity = activity();
        Db db = Db.get(mainActivityActivity);
        final boolean isAdmin = UserStore.isCurrentUserAdmin(mainActivityActivity);
        ScrollView scrollView = new ScrollView(mainActivityActivity);
        scrollView.setFillViewport(true);
        scrollView.setClipToPadding(false);
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 2.0f), Ui.dp(mainActivityActivity, 2.0f), Ui.dp(mainActivityActivity, 2.0f), Ui.dp(mainActivityActivity, 28.0f));
        TextView titleSettings = Ui.title(mainActivityActivity, "Ajustes");
        Ui.iconText(titleSettings, "\uf013", "Ajustes");
        linearLayoutColumn.addView(titleSettings);
        linearLayoutColumn.addView(Ui.tv(mainActivityActivity, "Configura tu negocio y tus datos", 12.0f, Ui.DIM, false), top(mainActivityActivity, 2));
        TextView activeBusinessView = Ui.tv(mainActivityActivity, "", 13.0f, Ui.TEXT, false);
        activeBusinessView.setText(Ui.boldSuffix("Negocio: ", BusinessManager.activeName(mainActivityActivity)));
        linearLayoutColumn.addView(activeBusinessView, top(mainActivityActivity, 4));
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
        field(linearLayoutCard, "Nombre y Datos del Negocio", this.fBusiness);
        final String activeBusinessIdForType = BusinessManager.activeId(mainActivityActivity);
        this.fType = BusinessManager.typeOf(mainActivityActivity, activeBusinessIdForType);
        final TextView typeSelector = Ui.tv(mainActivityActivity, "", 14.0f, Ui.TEXT, true);
        typeSelector.setBackground(Ui.stroke(mainActivityActivity, Ui.CARD2, Ui.HAIR, 12.0f, 1.0f));
        typeSelector.setPadding(Ui.dp(mainActivityActivity, 14.0f), Ui.dp(mainActivityActivity, 12.0f),
                Ui.dp(mainActivityActivity, 14.0f), Ui.dp(mainActivityActivity, 12.0f));
        typeSelector.setClickable(true);
        typeSelector.setFocusable(true);
        typeSelector.setContentDescription("campo_tipo_negocio");
        paintBusinessType(typeSelector, this.fType);
        typeSelector.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                BusinessUi.showTypePicker(mainActivityActivity, SettingsScreen.this.fType,
                        new BusinessUi.TypeListener() {
                            @Override
                            public void onPicked(String code) {
                                SettingsScreen.this.fType = code;
                                paintBusinessType(typeSelector, code);
                            }
                        });
            }
        });
        field(linearLayoutCard, "Tipo de negocio", typeSelector);
        field(linearLayoutCard, "Moneda", this.fCurrency);
        field(linearLayoutCard, "Dirección física", this.fAddress);
        field(linearLayoutCard, "Teléfono", this.fPhone);
        field(linearLayoutCard, "Correo electrónico", this.fEmail);
        field(linearLayoutCard, "Número de WhatsApp", this.fWhatsapp);
        if (!isAdmin) {
            this.fBusiness.setEnabled(false);
            this.fBusiness.setAlpha(0.55f);
            typeSelector.setEnabled(false);
            typeSelector.setClickable(false);
            typeSelector.setAlpha(0.55f);
            this.fCurrency.setEnabled(false);
            this.fCurrency.setAlpha(0.55f);
            this.fAddress.setEnabled(false);
            this.fAddress.setAlpha(0.55f);
            this.fPhone.setEnabled(false);
            this.fPhone.setAlpha(0.55f);
            this.fEmail.setEnabled(false);
            this.fEmail.setAlpha(0.55f);
            this.fWhatsapp.setEnabled(false);
            this.fWhatsapp.setAlpha(0.55f);
        }
        linearLayoutCard.addView(Ui.section(mainActivityActivity, "Negocio"), 0);
        makeCollapsible("negocio", linearLayoutCard);
        linearLayoutColumn.addView(linearLayoutCard, top(mainActivityActivity, 8));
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
        if (!isAdmin) {
            this.fWaMessage.setEnabled(false);
            this.fWaMessage.setAlpha(0.55f);
            textViewWaCopy.setEnabled(false);
            textViewWaCopy.setAlpha(0.4f);
            textViewWaSend.setEnabled(false);
            textViewWaSend.setAlpha(0.4f);
        }
        linearLayoutWa.addView(Ui.section(mainActivityActivity, "WhatsApp"), 0);
        makeCollapsible("whatsapp", linearLayoutWa);
        linearLayoutColumn.addView(linearLayoutWa, top(mainActivityActivity, 8));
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
        Ui.styleSwitch(r4);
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
        linearLayoutCard2.addView(textViewCustomers, top(mainActivityActivity, 8));
        // Reporte de ventas y Margen por categoría se movieron a la pestaña Informes.
        textViewCustomers.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.21
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsScreen.this.activity().manageCustomers();
            }
        });
        if (!isAdmin) {
            this.fMin.setEnabled(false);
            this.fMin.setAlpha(0.55f);
            this.fNegative.setEnabled(false);
            this.fNegative.setAlpha(0.55f);
        }
        boolean canManageCatCust = isAdmin || (UserStore.allowed(mainActivityActivity, "ventas") && UserStore.allowed(mainActivityActivity, "deudas") && UserStore.allowed(mainActivityActivity, "inventario"));
        if (!canManageCatCust) {
            textViewButton.setEnabled(false);
            textViewButton.setAlpha(0.4f);
            textViewCustomers.setEnabled(false);
            textViewCustomers.setAlpha(0.4f);
        }
        linearLayoutCard2.addView(Ui.section(mainActivityActivity, "Inventario"), 0);
        makeCollapsible("inventario", linearLayoutCard2);
        linearLayoutColumn.addView(linearLayoutCard2, top(mainActivityActivity, 8));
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
                mainActivityActivity.applyThemeInPlace();
            }
        });
        TextView btnLight = Ui.button(mainActivityActivity, "Claro", "light".equals(currentTheme), 46.0f);
        Ui.iconText(btnLight, "\uf53f", "Claro");
        btnLight.setTextSize(2, 13.0f);
        btnLight.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Ui.setThemeMode(mainActivityActivity, "light");
                mainActivityActivity.applyThemeInPlace();
            }
        });
        TextView btnDark = Ui.button(mainActivityActivity, "Oscuro", "dark".equals(currentTheme), 46.0f);
        Ui.iconText(btnDark, "\uf53f", "Oscuro");
        btnDark.setTextSize(2, 13.0f);
        btnDark.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Ui.setThemeMode(mainActivityActivity, "dark");
                mainActivityActivity.applyThemeInPlace();
            }
        });
        linearLayoutThemeRow.addView(btnSystem, weight(mainActivityActivity, 1.0f, 0, 4));
        linearLayoutThemeRow.addView(btnLight, weight(mainActivityActivity, 1.0f, 4, 4));
        linearLayoutThemeRow.addView(btnDark, weight(mainActivityActivity, 1.0f, 4, 0));
        linearLayoutTheme.addView(linearLayoutThemeRow);
        linearLayoutTheme.addView(Ui.tv(mainActivityActivity, "Elige si la app sigue el sistema, o fuerza tema claro u oscuro.", 11.0f, Ui.DIM, false), top(mainActivityActivity, 8));
        linearLayoutTheme.addView(Ui.section(mainActivityActivity, "Tema"), 0);
        makeCollapsible("tema", linearLayoutTheme);
        linearLayoutColumn.addView(linearLayoutTheme, top(mainActivityActivity, 8));
        LinearLayout linearLayoutRates = Ui.card(mainActivityActivity);
        linearLayoutRates.addView(Ui.tv(mainActivityActivity,
                "Precio del día en pesos cubanos (MN CUP) por unidad de divisa. El administrador puede variarlo; se usa al cobrar en divisa y en el Contador de Dinero.",
                11.0f, Ui.DIM, false));
        final boolean canEditRates = MoneyCounterData.isAdmin(mainActivityActivity);
        this.fUsdRate = Ui.number(mainActivityActivity, "Ej: 780",
                MoneyCounterData.plainNum(MoneyCounterData.rate(mainActivityActivity, MoneyCounterData.USD)));
        this.fUsdRate.setContentDescription("campo_tasa_usd");
        this.fUsdRate.setEnabled(canEditRates);
        this.fEurRate = Ui.number(mainActivityActivity, "Ej: 850",
                MoneyCounterData.plainNum(MoneyCounterData.rate(mainActivityActivity, MoneyCounterData.EUR)));
        this.fEurRate.setContentDescription("campo_tasa_eur");
        this.fEurRate.setEnabled(canEditRates);
        if (!canEditRates) {
            this.fUsdRate.setAlpha(0.55f);
            this.fEurRate.setAlpha(0.55f);
        }
        LinearLayout linearLayoutRatesRow = Ui.row(mainActivityActivity);
        LinearLayout colUsd = Ui.column(mainActivityActivity);
        colUsd.addView(Ui.tv(mainActivityActivity, "USD a CUP", 11.0f, Ui.DIM, false), top(mainActivityActivity, 0));
        colUsd.addView(this.fUsdRate, top(mainActivityActivity, 5));
        LinearLayout colEur = Ui.column(mainActivityActivity);
        colEur.addView(Ui.tv(mainActivityActivity, "EUR a CUP", 11.0f, Ui.DIM, false), top(mainActivityActivity, 0));
        colEur.addView(this.fEurRate, top(mainActivityActivity, 5));
        linearLayoutRatesRow.addView(colUsd, weight(mainActivityActivity, 1.0f, 0, 6));
        linearLayoutRatesRow.addView(colEur, weight(mainActivityActivity, 1.0f, 6, 0));
        linearLayoutRates.addView(linearLayoutRatesRow, top(mainActivityActivity, 12));
        if (!canEditRates) {
            linearLayoutRates.addView(Ui.tv(mainActivityActivity,
                    "Solo el administrador puede modificar las tasas de cambio.",
                    11.0f, Ui.DIM, false), top(mainActivityActivity, 8));
        }
        linearLayoutRates.addView(Ui.section(mainActivityActivity, "Divisas"), 0);
        makeCollapsible("divisas", linearLayoutRates);
        linearLayoutColumn.addView(linearLayoutRates, top(mainActivityActivity, 8));
        LinearLayout linearLayoutCard3 = Ui.card(mainActivityActivity);
        LinearLayout linearLayoutRow2 = Ui.row(mainActivityActivity);
        linearLayoutRow2.addView(miniStat("Productos", String.valueOf(db.productCount()), 1), weight(mainActivityActivity, 1.0f, 0, 5));
        linearLayoutRow2.addView(miniStat("Ventas", String.valueOf(db.saleCount()), 2), weight(mainActivityActivity, 1.0f, 5, 0));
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
        TextView textViewButton3 = Ui.button(mainActivityActivity, "Restaurar CSV", false, 46.0f);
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
        if (!isAdmin) {
            textViewButton3.setEnabled(false);
            textViewButton3.setAlpha(0.4f);
            textViewDemo.setEnabled(false);
            textViewDemo.setAlpha(0.4f);
            textViewButton4.setEnabled(false);
            textViewButton4.setAlpha(0.4f);
        }
        linearLayoutCard3.addView(Ui.section(mainActivityActivity, "DATOS NEGOCIO ACTIVO"), 0);
        makeCollapsible("datos_negocio", linearLayoutCard3);
        linearLayoutColumn.addView(linearLayoutCard3, top(mainActivityActivity, 8));
        LinearLayout businessCard = BusinessUi.buildCard(mainActivityActivity, new Runnable() {
            @Override
            public void run() {
                SettingsScreen.this.activity().refreshAll();
            }
        });
        TextView wipeAllButton = Ui.button(mainActivityActivity, "BORRAR TODO LOS DATOS DEL SISTEMA (Nuevo)", false, 46.0f);
        Ui.iconText(wipeAllButton, "\uf1f8", "BORRAR TODO LOS DATOS DEL SISTEMA (Nuevo)");
        wipeAllButton.setTextSize(2, 13.0f);
        wipeAllButton.setTextColor(-1);
        wipeAllButton.setBackground(Ui.ripple(mainActivityActivity, Ui.ORANGE_DARK, 14.0f, 0x33FFFFFF));
        wipeAllButton.setContentDescription("borrar_todo");
        wipeAllButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SettingsScreen.this.confirmWipeAll(mainActivityActivity);
            }
        });
        if (!isAdmin) {
            wipeAllButton.setEnabled(false);
            wipeAllButton.setAlpha(0.4f);
        }
        businessCard.addView(Ui.section(mainActivityActivity, "Varios negocios"), 0);
        businessCard.addView(wipeAllButton, top(mainActivityActivity, 8));
        makeCollapsible("varios_negocios", businessCard);
        linearLayoutColumn.addView(businessCard, top(mainActivityActivity, 8));
        LinearLayout linearLayoutCard4 = Ui.card(mainActivityActivity);
        LinearLayout linearLayoutRow3 = Ui.row(mainActivityActivity);
        linearLayoutRow3.addView(Ui.faIcon(mainActivityActivity, "\uf466", Ui.ACCENT, 26.0f));
        LinearLayout linearLayoutColumn3 = Ui.column(mainActivityActivity);
        linearLayoutColumn3.addView(Ui.tv(mainActivityActivity, "UnInvent® " + License.version(mainActivityActivity), 16.0f, Ui.TEXT, true));
        TextView copyrightView = Ui.tv(mainActivityActivity, "", 11.0f, Ui.DIM, false);
        copyrightView.setText(brandedLegalText(License.COPYRIGHT));
        linearLayoutColumn3.addView(copyrightView, top(mainActivityActivity, 3));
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
        TextView textViewShortcut = Ui.button(mainActivityActivity, "Crear acceso directo en Inicio", false, 46.0f);
        textViewShortcut.setContentDescription("crear_acceso_directo");
        textViewShortcut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SettingsScreen.this.createHomeShortcut();
            }
        });
        linearLayoutCard4.addView(textViewShortcut, top(mainActivityActivity, 8));
        TextView textViewButton5 = Ui.button(mainActivityActivity, "Ver acuerdo de licencia", false, 46.0f);
        textViewButton5.setContentDescription("ver_licencia");
        textViewButton5.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                License.show(SettingsScreen.this.activity(), false);
            }
        });
        linearLayoutCard4.addView(textViewButton5, top(mainActivityActivity, 13));
        TextView legalView = Ui.tv(mainActivityActivity, "", 10.0f, Ui.DIM, false);
        legalView.setText(brandedLegalText("Producto registrado a nombre de UnicornioSoftware. El uso de esta aplicación implica la aceptación del acuerdo de licencia."));
        linearLayoutCard4.addView(legalView, top(mainActivityActivity, 10));
        linearLayoutCard4.addView(Ui.section(mainActivityActivity, "Acerca de"), 0);
        makeCollapsible("acerca_de", linearLayoutCard4);
        linearLayoutColumn.addView(linearLayoutCard4, top(mainActivityActivity, 8));
        scrollView.addView(linearLayoutColumn);
        addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        final int scrollTarget = restoreScroll;
        if (scrollTarget > 0) {
            scrollView.post(new Runnable() {
                @Override
                public void run() {
                    scrollView.scrollTo(0, scrollTarget);
                }
            });
        }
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

    /**
     * Pide al lanzador crear un icono de acceso directo a la app en la pantalla de inicio.
     * En Android 8+ usa el dialogo oficial requestPinShortcut; en versiones anteriores
     * envia la accion clasica INSTALL_SHORTCUT.
     */
    private void createHomeShortcut() {
        final Activity a = activity();
        try {
            Intent launch = new Intent(a, SplashActivity.class);
            launch.setAction(Intent.ACTION_MAIN);
            launch.addCategory(Intent.CATEGORY_LAUNCHER);
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

            if (android.os.Build.VERSION.SDK_INT >= 26) {
                android.content.pm.ShortcutManager sm = (android.content.pm.ShortcutManager)
                        a.getSystemService(Activity.SHORTCUT_SERVICE);
                if (sm == null || !sm.isRequestPinShortcutSupported()) {
                    Ui.toast(a, "El lanzador no permite crear accesos directos.");
                    return;
                }
                String id = "uninvent_inicio";
                for (android.content.pm.ShortcutInfo existing : sm.getPinnedShortcuts()) {
                    if (id.equals(existing.getId())) {
                        Ui.toast(a, "El acceso directo ya está en la pantalla de inicio.");
                        return;
                    }
                }
                android.content.pm.ShortcutInfo info = new android.content.pm.ShortcutInfo.Builder(a, id)
                        .setShortLabel("UnInvent")
                        .setLongLabel("Sistema Control Ventas e Inventarios")
                        .setIcon(android.graphics.drawable.Icon.createWithResource(a, R.mipmap.ic_launcher))
                        .setIntent(launch)
                        .build();
                boolean solicitado = sm.requestPinShortcut(info, null);
                if (solicitado) {
                    Ui.toast(a, "Confirma la creación del acceso directo en el cuadro que aparece.");
                } else {
                    Ui.toast(a, "No se pudo solicitar el acceso directo.");
                }
            } else {
                Intent add = new Intent("com.android.launcher.action.INSTALL_SHORTCUT");
                add.putExtra(Intent.EXTRA_SHORTCUT_NAME, "UnInvent");
                add.putExtra(Intent.EXTRA_SHORTCUT_INTENT, launch);
                add.putExtra(Intent.EXTRA_SHORTCUT_ICON_RESOURCE,
                        Intent.ShortcutIconResource.fromContext(a, R.mipmap.ic_launcher));
                add.putExtra("duplicate", false);
                a.sendBroadcast(add);
                Ui.toast(a, "Solicitud de acceso directo enviada al inicio.");
            }
        } catch (Exception e) {
            Ui.toast(a, "No se pudo crear el acceso directo.");
        }
    }

    private View miniStat(String str, String str2, final int targetTab) {
        final MainActivity mainActivityActivity = activity();
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setGravity(17);
        android.graphics.drawable.StateListDrawable states = new android.graphics.drawable.StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, Ui.bg(mainActivityActivity, Ui.ACCENT, 12.0f));
        states.addState(new int[]{}, Ui.bg(mainActivityActivity, Ui.CARD2, 12.0f));
        linearLayoutColumn.setBackground(states);
        linearLayoutColumn.setPadding(0, Ui.dp(mainActivityActivity, 10.0f), 0, Ui.dp(mainActivityActivity, 10.0f));
        linearLayoutColumn.setClickable(true);
        linearLayoutColumn.setFocusable(true);
        linearLayoutColumn.setContentDescription(targetTab == 1 ? "ir_inventario" : "ir_ventas");
        linearLayoutColumn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (targetTab == 1) {
                    mainActivityActivity.goToInventory(false);
                } else if (targetTab == 2) {
                    mainActivityActivity.goToSalesList();
                }
            }
        });
        int[][] colorStates = new int[][]{new int[]{android.R.attr.state_pressed}, new int[]{}};
        android.content.res.ColorStateList textColors = new android.content.res.ColorStateList(colorStates, new int[]{-1, Ui.TEXT});
        TextView textViewTv = Ui.tv(mainActivityActivity, str2, 20.0f, Ui.TEXT, true);
        textViewTv.setGravity(17);
        textViewTv.setTextColor(textColors);
        linearLayoutColumn.addView(textViewTv);
        TextView textViewTv2 = Ui.tv(mainActivityActivity, str, 10.0f, Ui.DIM, true);
        textViewTv2.setGravity(17);
        textViewTv2.setTextColor(textColors);
        linearLayoutColumn.addView(textViewTv2, top(mainActivityActivity, 2));
        return linearLayoutColumn;
    }

    private CharSequence brandedLegalText(String text) {
        if (text == null) {
            return "";
        }
        String brand = "UnicornioSoftware®";
        String branded = text.replace("UnicornioSoftware", brand);
        SpannableStringBuilder builder = new SpannableStringBuilder(branded);
        int start = branded.indexOf(brand);
        while (start >= 0) {
            builder.setSpan(new StyleSpan(Typeface.BOLD), start, start + brand.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            start = branded.indexOf(brand, start + brand.length());
        }
        return builder;
    }

    private PopupWindow attachCategorySearchDropdown(final EditText input) {
        final MainActivity a = activity();
        final LinearLayout content = Ui.column(a);
        content.setPadding(Ui.dp(a, 8.0f), Ui.dp(a, 8.0f), Ui.dp(a, 8.0f), Ui.dp(a, 8.0f));
        final ScrollView scroll = Ui.maxHeightScroll(a, Ui.dp(a, 240.0f));
        scroll.addView(content);
        android.graphics.drawable.GradientDrawable background = new android.graphics.drawable.GradientDrawable();
        background.setColor(Ui.CARD);
        background.setCornerRadius(Ui.dp(a, 12.0f));
        background.setStroke(Ui.dp(a, 1.0f), Ui.HAIR);
        final PopupWindow popup = new PopupWindow(scroll, Ui.dp(a, 240.0f), ViewGroup.LayoutParams.WRAP_CONTENT, false);
        popup.setBackgroundDrawable(background);
        popup.setOutsideTouchable(true);
        popup.setInputMethodMode(PopupWindow.INPUT_METHOD_NEEDED);
        popup.setElevation(Ui.dp(a, 8.0f));
        final boolean[] suppressAutoShow = {false};
        final Runnable rebuild = new Runnable() {
            @Override
            public void run() {
                content.removeAllViews();
                String query = input.getText() == null ? "" : input.getText().toString().trim().toLowerCase(Locale.US);
                List<Db.Category> categories = Db.get(a).categories();
                int shown = 0;
                for (final Db.Category category : categories) {
                    if (!query.isEmpty() && (category.name == null || !category.name.toLowerCase(Locale.US).contains(query))) {
                        continue;
                    }
                    String label = category.name + "  ·  " + Ui.money(a, category.price);
                    TextView item = Ui.tv(a, label, 13.0f, Ui.TEXT, false);
                    Ui.iconText(item, "\uf02c", label);
                    item.setPadding(Ui.dp(a, 12.0f), Ui.dp(a, 10.0f), Ui.dp(a, 12.0f), Ui.dp(a, 10.0f));
                    item.setBackground(Ui.ripple(a, Ui.CARD2, 10.0f, 587202559));
                    item.setClickable(true);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                    lp.bottomMargin = Ui.dp(a, 4.0f);
                    item.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            suppressAutoShow[0] = true;
                            if (popup.isShowing()) {
                                popup.dismiss();
                            }
                            input.setText(category.name);
                            input.setSelection(input.getText().length());
                            suppressAutoShow[0] = false;
                        }
                    });
                    content.addView(item, lp);
                    shown++;
                }
                if (shown == 0) {
                    String message = categories.isEmpty() ? "Aún no hay categorías creadas" : "Sin categorías que coincidan";
                    TextView empty = Ui.tv(a, message, 12.0f, Ui.DIM, false);
                    empty.setPadding(Ui.dp(a, 10.0f), Ui.dp(a, 8.0f), Ui.dp(a, 10.0f), Ui.dp(a, 8.0f));
                    content.addView(empty);
                }
            }
        };
        input.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                rebuild.run();
                if (!popup.isShowing() && input.isShown()) {
                    popup.setWidth(Math.max(Ui.dp(a, 240.0f), input.getWidth()));
                    popup.showAsDropDown(input, 0, Ui.dp(a, 4.0f));
                }
            }
        });
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable editable) {
                if (suppressAutoShow[0]) {
                    return;
                }
                if (editable.length() == 0) {
                    if (popup.isShowing()) {
                        popup.dismiss();
                    }
                    return;
                }
                if (popup.isShowing()) {
                    rebuild.run();
                    popup.update(input, Math.max(Ui.dp(a, 240.0f), input.getWidth()), ViewGroup.LayoutParams.WRAP_CONTENT);
                } else if (input.hasFocus() && input.isShown()) {
                    rebuild.run();
                    popup.setWidth(Math.max(Ui.dp(a, 240.0f), input.getWidth()));
                    popup.showAsDropDown(input, 0, Ui.dp(a, 4.0f));
                }
            }
        });
        return popup;
    }

    public void showSalesReport(final int initialMode) {
        final Activity a = activity();
        final Db db = Db.get(a);
        final String[] modeLabels = {"Hoy", "Mes", "Año"};
        final java.util.Calendar cal = java.util.Calendar.getInstance();
        final int year = cal.get(java.util.Calendar.YEAR);
        final int month = cal.get(java.util.Calendar.MONTH) + 1;
        final int[] currentMode = {initialMode < 0 || initialMode > 2 ? 1 : initialMode};
        final String[] specificDate = {Db.today()};

        final LinearLayout col = Ui.column(a);
        col.setPadding(Ui.dp(a, 16), Ui.dp(a, 8), Ui.dp(a, 16), Ui.dp(a, 8));

        // Dropdown con chevron animado: un solo modal que se actualiza en el mismo lugar.
        final LinearLayout dropdown = new LinearLayout(a);
        dropdown.setOrientation(LinearLayout.VERTICAL);
        dropdown.setGravity(android.view.Gravity.END);
        final LinearLayout trigger = new LinearLayout(a);
        trigger.setOrientation(LinearLayout.HORIZONTAL);
        trigger.setGravity(android.view.Gravity.CENTER_VERTICAL);
        trigger.setBackground(Ui.ripple(a, Ui.ACCENT, 14.0f, 1157627903));
        trigger.setPadding(Ui.dp(a, 14), Ui.dp(a, 8), Ui.dp(a, 12), Ui.dp(a, 8));
        trigger.setClickable(true);
        trigger.setFocusable(true);
        final TextView triggerLabel = Ui.tv(a, modeLabels[currentMode[0]], 13.0f, -1, true);
        triggerLabel.setGravity(android.view.Gravity.END);
        final TextView triggerChevron = Ui.tv(a, "\uf078", 11.0f, -1, true);
        triggerChevron.setTypeface(Ui.fa(a));
        triggerChevron.setPadding(Ui.dp(a, 20), 0, 0, 0);
        trigger.addView(triggerLabel, new LinearLayout.LayoutParams(0, -2, 1.0f));
        trigger.addView(triggerChevron);
        dropdown.addView(trigger, new LinearLayout.LayoutParams(Ui.dp(a, 142), -2));

        final LinearLayout options = new LinearLayout(a);
        options.setOrientation(LinearLayout.VERTICAL);
        options.setBackground(Ui.stroke(a, Ui.CARD, Ui.HAIR, 12.0f, 1.0f));
        options.setVisibility(View.GONE);
        final boolean[] open = {false};
        final Runnable[] updateContent = new Runnable[1];
        final Runnable[] syncModeUi = new Runnable[1];
        final TextView[] optViews = new TextView[modeLabels.length];
        final TextView[] dateLabelRef = new TextView[1];
        for (int mi = 0; mi < modeLabels.length; mi++) {
            final int m = mi;
            final TextView opt = Ui.tv(a, modeLabels[mi], 13.0f, Ui.TEXT, (m == currentMode[0]));
            opt.setPadding(Ui.dp(a, 14), Ui.dp(a, 10), Ui.dp(a, 14), Ui.dp(a, 10));
            opt.setClickable(true);
            opt.setFocusable(true);
            optViews[mi] = opt;
            opt.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    currentMode[0] = m;
                    syncModeUi[0].run();
                    open[0] = false;
                    options.setVisibility(View.GONE);
                    triggerChevron.animate().rotation(0f).setDuration(180).start();
                    specificDate[0] = Db.today();
                    if (dateLabelRef[0] != null) dateLabelRef[0].setText("Buscar fecha específica");
                    updateContent[0].run();
                }
            });
            options.addView(opt, new LinearLayout.LayoutParams(-1, -2));
        }
        syncModeUi[0] = new Runnable() {
            @Override
            public void run() {
                triggerLabel.setText(modeLabels[currentMode[0]]);
                for (int oi = 0; oi < optViews.length; oi++) {
                    optViews[oi].setTypeface(Typeface.create(oi == currentMode[0] ? "sans-serif-medium" : "sans-serif", 0));
                }
            }
        };
        dropdown.addView(options, new LinearLayout.LayoutParams(Ui.dp(a, 142), -2));

        trigger.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                open[0] = !open[0];
                if (open[0]) {
                    options.setVisibility(View.VISIBLE);
                    triggerChevron.animate().rotation(180f).setDuration(180).start();
                } else {
                    options.setVisibility(View.GONE);
                    triggerChevron.animate().rotation(0f).setDuration(180).start();
                }
            }
        });

        LinearLayout headerRow = Ui.row(a);
        TextView titleTv = Ui.section(a, "Reporte de ventas");
        headerRow.addView(titleTv, new LinearLayout.LayoutParams(0, -2, 1.0f));
        headerRow.addView(dropdown, new LinearLayout.LayoutParams(-2, -2));
        col.addView(headerRow, top(a, 4));

        final TextView scopeTv = Ui.tv(a, "", 12.5f, Ui.TEXT, true);
        col.addView(scopeTv, top(a, 6));

        // Segundo dropdown: buscar una fecha específica dentro del mismo modal.
        final TextView dateLabel = Ui.tv(a, "Buscar fecha específica", 12.5f, Ui.TEXT, true);
        dateLabelRef[0] = dateLabel;
        final LinearLayout dateDropdown = Ui.row(a);
        dateDropdown.setBackground(Ui.rippleOutline(a, Ui.CARD, Ui.HAIR, 12.0f, 587202559));
        dateDropdown.setPadding(Ui.dp(a, 12), Ui.dp(a, 9), Ui.dp(a, 12), Ui.dp(a, 9));
        dateDropdown.setClickable(true);
        dateDropdown.setFocusable(true);
        dateDropdown.setContentDescription("buscar_fecha_reporte");
        dateDropdown.addView(Ui.faIcon(a, "\uf073", Ui.ACCENT, 15.0f));
        LinearLayout.LayoutParams dateLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        dateLp.leftMargin = Ui.dp(a, 10);
        dateDropdown.addView(dateLabel, dateLp);
        TextView dateChevron = Ui.faIcon(a, "\uf078", Ui.DIM, 12.0f);
        dateChevron.setPadding(Ui.dp(a, 12), 0, 0, 0);
        dateDropdown.addView(dateChevron);
        dateDropdown.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.pickDate(a, specificDate[0], new Ui.DatePickListener() {
                    @Override
                    public void onDatePicked(String picked) {
                        specificDate[0] = picked;
                        currentMode[0] = 0;
                        dateLabel.setText("Fecha: " + Ui.prettyShortDate(picked));
                        syncModeUi[0].run();
                        updateContent[0].run();
                    }
                });
            }
        });
        col.addView(dateDropdown, top(a, 10));

        final LinearLayout contentBox = Ui.column(a);
        col.addView(contentBox);

        updateContent[0] = new Runnable() {
            @Override
            public void run() {
                int mode = currentMode[0];
                contentBox.removeAllViews();
                if (mode == 0) {
                    String day = specificDate[0];
                    double[] t = db.totalsForDate(day);
                    scopeTv.setText("Reporte de Ventas del Día: " + Ui.prettyShortDate(day));
                    contentBox.addView(Ui.tv(a, "Ventas: " + Ui.money(a, t[1]), 14.0f, Ui.TEXT, true), top(a, 8));
                    contentBox.addView(Ui.tv(a, "Ganancia: " + Ui.money(a, t[2]), 14.0f, Ui.TEXT, false), top(a, 4));
                    contentBox.addView(Ui.tv(a, "Unidades: " + Ui.qty(t[3]), 14.0f, Ui.TEXT, false), top(a, 4));
                    String dayLabel = day.length() >= 10 ? day.substring(8, 10) : day;
                    try {
                        dayLabel = String.valueOf(Integer.parseInt(dayLabel));
                    } catch (Exception ignored) {
                    }
                    List<String> labels = new java.util.ArrayList<>();
                    List<Double> vals = new java.util.ArrayList<>();
                    labels.add(dayLabel);
                    vals.add(t[1]);
                    BarChartView chart = new BarChartView(a);
                    chart.setData(labels, vals);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Ui.dp(a, 160));
                    lp.topMargin = Ui.dp(a, 8);
                    contentBox.addView(chart, lp);
                } else if (mode == 1) {
                    String monthStr = String.format(java.util.Locale.US, "%04d-%02d", year, month);
                    double[] t = db.totalsForMonth(monthStr);
                    scopeTv.setText("Reportes de Ventas del Mes: " + monthTitle(year, month));
                    contentBox.addView(Ui.tv(a, "Ventas: " + Ui.money(a, t[1]), 14.0f, Ui.TEXT, true), top(a, 8));
                    contentBox.addView(Ui.tv(a, "Ganancia: " + Ui.money(a, t[2]), 14.0f, Ui.TEXT, false), top(a, 4));
                    contentBox.addView(Ui.tv(a, "Unidades: " + Ui.qty(t[3]), 14.0f, Ui.TEXT, false), top(a, 4));

                    int lastDay = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
                    List<String> labels = new java.util.ArrayList<>();
                    List<Double> vals = new java.util.ArrayList<>();
                    for (int d = 1; d <= lastDay; d++) {
                        String ds = String.format("%04d-%02d-%02d", year, month, d);
                        labels.add(String.valueOf(d));
                        vals.add(db.totalsForDate(ds)[1]);
                    }
                    BarChartView chart = new BarChartView(a);
                    chart.setData(labels, vals);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Ui.dp(a, 160));
                    lp.topMargin = Ui.dp(a, 8);
                    contentBox.addView(chart, lp);
                } else {
                    double totalVentas = 0, totalGan = 0, totalUnid = 0;
                    String[] monthShort = {"Ene","Feb","Mar","Abr","May","Jun","Jul","Ago","Sep","Oct","Nov","Dic"};
                    List<String> labels = new java.util.ArrayList<>();
                    List<Double> vals = new java.util.ArrayList<>();
                    for (int m = 1; m <= 12; m++) {
                        String key = String.format("%04d-%02d", year, m);
                        double[] t = db.totalsForMonth(key);
                        totalVentas += t[1];
                        totalGan += t[2];
                        totalUnid += t[3];
                        labels.add(monthShort[m-1]);
                        vals.add(t[1]);
                    }
                    scopeTv.setText("Reportes de Ventas del año: " + year);
                    contentBox.addView(Ui.tv(a, "Ventas: " + Ui.money(a, totalVentas), 14.0f, Ui.TEXT, true), top(a, 8));
                    contentBox.addView(Ui.tv(a, "Ganancia: " + Ui.money(a, totalGan), 14.0f, Ui.TEXT, false), top(a, 4));
                    contentBox.addView(Ui.tv(a, "Unidades: " + Ui.qty(totalUnid), 14.0f, Ui.TEXT, false), top(a, 4));
                    BarChartView chart = new BarChartView(a);
                    chart.setData(labels, vals);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Ui.dp(a, 160));
                    lp.topMargin = Ui.dp(a, 8);
                    contentBox.addView(chart, lp);
                }
            }
        };
        updateContent[0].run();

        LinearLayout exportRow = Ui.row(a);
        TextView pdfBtn = Ui.button(a, "PDF", false, 44.0f);
        Ui.iconText(pdfBtn, "\uf1c1", "PDF");
        pdfBtn.setTextSize(2, 13.0f);
        pdfBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SettingsScreen.this.shareSalesReport(a, db, currentMode[0], specificDate[0], "pdf");
            }
        });
        TextView csvBtn = Ui.button(a, "Excel", false, 44.0f);
        Ui.iconText(csvBtn, "\uf1c3", "Excel");
        csvBtn.setTextSize(2, 13.0f);
        csvBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SettingsScreen.this.shareSalesReport(a, db, currentMode[0], specificDate[0], "csv");
            }
        });
        TextView textBtn = Ui.button(a, "Enviar", false, 44.0f);
        Ui.iconText(textBtn, "\uf1d8", "Enviar");
        textBtn.setTextSize(2, 13.0f);
        textBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SettingsScreen.this.shareSalesReport(a, db, currentMode[0], specificDate[0], "text");
            }
        });
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        elp.rightMargin = Ui.dp(a, 4.0f);
        LinearLayout.LayoutParams elp2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        elp2.leftMargin = Ui.dp(a, 4.0f);
        exportRow.addView(pdfBtn, elp);
        exportRow.addView(csvBtn, elp);
        exportRow.addView(textBtn, elp2);
        col.addView(exportRow, top(a, 12));

        ScrollView scroll = new ScrollView(a);
        scroll.addView(col);
        Ui.builder(a).setTitle("Reporte de ventas").setView(scroll)
                .setPositiveButton("Cerrar", (android.content.DialogInterface.OnClickListener) null).show();
    }

    private static String monthTitle(int year, int month) {
        try {
            java.util.Calendar c = java.util.Calendar.getInstance();
            c.set(year, month - 1, 1);
            String s = new SimpleDateFormat("MMMM yyyy", new Locale("es", "ES")).format(c.getTime());
            return s.substring(0, 1).toUpperCase(new Locale("es", "ES")) + s.substring(1);
        } catch (Exception e) {
            return month + "/" + year;
        }
    }

    private void shareSalesReport(final Activity a, final Db db, int mode, String specificDate, String kind) {
        String baseName = "reporte-ventas";
        ReportsScreen rs = ((MainActivity) a).getReportsScreen();
        if ("pdf".equals(kind)) {
            rs.sharePdf(a, baseName, ReportsCalc.salesReportHtml(db, mode, specificDate), "Reporte de ventas");
        } else if ("csv".equals(kind)) {
            rs.shareCsv(a, baseName, ReportsCalc.salesReportCsv(db, mode, specificDate), "Reporte de ventas");
        } else {
            rs.shareText(a, ReportsCalc.salesReportText(db, mode, specificDate), "Reporte de ventas");
        }
    }

    public void manageCategories(final Activity activity) {
        final MainActivity a = activity();
        final LinearLayout root = Ui.column(a);
        root.setPadding(Ui.dp(a, 20.0f), Ui.dp(a, 4.0f), Ui.dp(a, 20.0f), Ui.dp(a, 4.0f));

        final EditText search = Ui.input(a, "Buscar categoría", "");
        search.setContentDescription("buscar_categoria");
        LinearLayout searchRow = Ui.row(a);
        searchRow.addView(search, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final TextView clearSearch = Ui.faIcon(a, "\uf00d", Ui.DIM, 14.0f);
        clearSearch.setContentDescription("limpiar_filtro");
        clearSearch.setPadding(Ui.dp(a, 10.0f), Ui.dp(a, 8.0f), Ui.dp(a, 10.0f), Ui.dp(a, 8.0f));
        clearSearch.setBackground(Ui.ripple(a, Ui.CARD2, 10.0f, 587202559));
        clearSearch.setClickable(true);
        clearSearch.setVisibility(View.GONE);
        clearSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                search.setText("");
            }
        });
        searchRow.addView(clearSearch, new LinearLayout.LayoutParams(Ui.dp(a, 40.0f), Ui.dp(a, 40.0f)));
        root.addView(searchRow, top(a, 4));

        final LinearLayout listContainer = Ui.column(a);
        listContainer.setPadding(0, 0, 0, Ui.dp(a, 4.0f));
        final Runnable[] render = new Runnable[1];
        render[0] = new Runnable() {
            @Override
            public void run() {
                listContainer.removeAllViews();
                String q = (search.getText() == null) ? "" : search.getText().toString().trim().toLowerCase(Locale.US);
                clearSearch.setVisibility(q.length() > 0 ? View.VISIBLE : View.GONE);
                List<Db.Category> categories = Db.get(a).categories();
                List<Db.Category> filtered = new ArrayList<>();
                for (Db.Category category : categories) {
                    if (q.isEmpty() || (category.name != null && category.name.toLowerCase(Locale.US).contains(q))) {
                        filtered.add(category);
                    }
                }
                if (filtered.isEmpty()) {
                    if (categories.isEmpty()) {
                        listContainer.addView(Ui.tv(a, "Aún no hay categorías.", 13.0f, Ui.DIM, false));
                        listContainer.addView(Ui.tv(a, "Crea una aquí o escribiendo la categoría al guardar un producto.", 11.0f, Ui.DIM, false), top(a, 4));
                    } else {
                        listContainer.addView(Ui.tv(a, "Sin categorías que coincidan", 13.0f, Ui.DIM, false));
                    }
                }
                for (final Db.Category category : filtered) {
                    LinearLayout linearLayoutRow = Ui.row(a);
                    linearLayoutRow.setBackground(Ui.rippleOutline(a, Ui.CARD2, Ui.HAIR, 12.0f, 587202559));
                    linearLayoutRow.setPadding(Ui.dp(a, 12.0f), Ui.dp(a, 11.0f), Ui.dp(a, 12.0f), Ui.dp(a, 11.0f));
                    LinearLayout linearLayoutColumn2 = Ui.column(a);
                    linearLayoutColumn2.addView(Ui.tv(a, category.name, 14.0f, Ui.TEXT, true));
                    linearLayoutColumn2.addView(Ui.tv(a, "costo " + Ui.money(a, category.cost) + "  -  precio " + Ui.money(a, category.price), 10.0f, Ui.DIM, false), top(a, 2));
                    linearLayoutRow.addView(linearLayoutColumn2, new LinearLayout.LayoutParams(0, -2, 1.0f));
                    linearLayoutRow.addView(Ui.faIcon(a, "\uf044", Ui.DIM, 13.0f));
                    linearLayoutRow.setClickable(true);
                    linearLayoutRow.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.7
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            SettingsScreen.this.categoryDialog(a, category.id);
                        }
                    });
                    listContainer.addView(linearLayoutRow, top(a, 7));
                }
            }
        };
        final PopupWindow searchPopup = attachCategorySearchDropdown(search);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                render[0].run();
            }
        });
        render[0].run();
        categoryListRefresh = render[0];

        ScrollView listScroll = new ScrollView(a);
        listScroll.setFillViewport(false);
        listScroll.setClipToPadding(false);
        listScroll.addView(listContainer);
        int screenHeight = a.getResources().getDisplayMetrics().heightPixels;
        int listHeight = Math.max(Ui.dp(a, 150.0f), Math.min(Ui.dp(a, 360.0f), (int) (screenHeight * 0.42f)));
        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(-1, listHeight);
        listLp.topMargin = Ui.dp(a, 8.0f);
        root.addView(listScroll, listLp);

        Modal m = Ui.builder(a).setTitle("Categorías").setView(root)
                .setPositiveButton("Nueva", new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.8
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        SettingsScreen.this.categoryDialog(a, 0L);
                    }
                }).setNegativeButton("Cerrar", (DialogInterface.OnClickListener) null).create();
        m.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                if (SettingsScreen.this.categoryListRefresh == render[0]) {
                    SettingsScreen.this.categoryListRefresh = null;
                }
                if (searchPopup.isShowing()) {
                    searchPopup.dismiss();
                }
            }
        });
        if (m.getWindow() != null) {
            m.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
        m.show();
        Ui.decorateDialog(m);
        search.requestFocus();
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
                    if (SettingsScreen.this.categoryListRefresh != null) {
                        SettingsScreen.this.categoryListRefresh.run();
                    }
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
                                if (SettingsScreen.this.categoryListRefresh != null) {
                                    SettingsScreen.this.categoryListRefresh.run();
                                }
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
        String activeBusinessId = BusinessManager.activeId(activity);
        for (BusinessManager.Business other : BusinessManager.activeList(activity)) {
            if (!other.id.equals(activeBusinessId) && other.name.equalsIgnoreCase(strTrim)) {
                Ui.toast(activity, "Ya hay un negocio con ese nombre");
                return;
            }
        }
        db.setBusiness(strTrim);
        BusinessManager.updateActiveName(activity, strTrim);
        BusinessManager.setType(activity, activeBusinessId, this.fType);
        db.setCurrency(strTrim2);
        db.setAddress(this.fAddress.getText().toString().trim());
        db.setPhone(this.fPhone.getText().toString().trim());
        db.setEmail(this.fEmail.getText().toString().trim());
        db.setWhatsapp(this.fWhatsapp.getText().toString().trim());
        db.setWaMessage(this.fWaMessage.getText().toString());
        db.setDefaultMinStock(Math.max(0.0d, d));
        db.setAllowNegative(this.fNegative.isChecked());
        if (MoneyCounterData.isAdmin(activity) && this.fUsdRate != null && this.fEurRate != null) {
            double usdRate = MoneyCounterData.parseQty(this.fUsdRate.getText().toString());
            double eurRate = MoneyCounterData.parseQty(this.fEurRate.getText().toString());
            if (usdRate >= 0) {
                MoneyCounterData.setRate(activity, MoneyCounterData.USD, usdRate);
            }
            if (eurRate >= 0) {
                MoneyCounterData.setRate(activity, MoneyCounterData.EUR, eurRate);
            }
        }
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
        Ui.builder(mainActivityActivity).setTitle("Restaurar CSV").setMessage((fileName == null ? "" : "Archivo: " + fileName + "\n\n") + "Reemplazar: borra los productos, ventas, clientes y deudas actuales y restaura el archivo.\n\nAgregar: conserva lo actual y añade lo nuevo. Los productos con el mismo nombre no se duplican.").setPositiveButton("Reemplazar", new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.11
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
                    .setMessage("El archivo se guardó correctamente.\n\nIncluye productos, ventas con su hora y usuario, clientes y deudas.")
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
        outputStreamWriter.write("\nFecha,Producto,Cantidad,PrecioUnitario,CostoUnitario,Total,Ganancia,Usuario,Forma de Pago,Referencia de Pago,Hora\n");
        for (Db.Sale sale : db.allSales()) {
            outputStreamWriter.write(sale.date + "," + csv(sale.productName) + "," + Ui.csvNum(sale.qty) + "," + Ui.csvNum(sale.unitPrice) + "," + Ui.csvNum(sale.unitCost) + "," + Ui.csvNum(sale.total) + "," + Ui.csvNum(sale.profit) + "," + csv(sale.userName) + "," + csv(Db.paymentLabel(sale.payment)) + "," + csv(sale.paymentReference) + "," + timeOf(sale.createdAt) + "\n");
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
        Ui.builder(activity).setTitle("Crear Datos de Ejemplo").setMessage("Se crearán 150 productos con imágenes reales, 30 categorías, 30 clientes, 1200 ventas distribuidas de enero a diciembre de 2026 y 75 deudas de todos los tipos.\n\nSe eliminarán todos los datos actuales en la base de datos y se reemplazarán.\n\nLas imágenes de los 150 productos se cargan automáticamente sin necesidad de internet.\n\n¿Deseas continuar?").setPositiveButton("Crear", new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.SettingsScreen.18
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                SettingsScreen.this.createDemoData(activity);
            }
        }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    public static void createDemoData(Activity activity) {
        createDemoData(activity, true);
    }

    public static void createDemoData(Activity activity, boolean showDialog) {
        createDemoData(activity, showDialog, null);
    }

    public static void createDemoData(Activity activity, boolean showDialog, DemoDataProgressDialog.Progress progress) {
        Db.reset();
        Db db = Db.get(activity);
        if (progress != null) progress.step(0);
        db.clearAll();
        ProductImages.clearAll(activity);
        MoneyCounterData.resetDefaults(activity);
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
            if (progress != null) progress.step(1);
            CsvImport.Result result = CsvImport.importFrom(activity, Uri.fromFile(temp), false);
            temp.delete();
            if (progress != null) progress.step(2);
            int images = applyDemoImages(activity, db);
            if (progress != null) progress.step(3);
            int[] cashDemo = db.seedDemoCashData();
            if (activity instanceof MainActivity) {
                ((MainActivity) activity).refreshAll();
            }
            String message = "Productos: " + result.products + "\nImágenes: " + images
                    + "\nVentas: " + result.sales + "\nCategorías: " + result.categories
                    + "\nClientes: " + result.customers + "\nDeudas: " + result.debts
                    + "\nSesiones de caja: " + (cashDemo == null ? 0 : cashDemo[0])
                    + "\nGastos: " + (cashDemo == null ? 0 : cashDemo[1])
                    + "\nMovimientos: " + (cashDemo == null ? 0 : cashDemo[2])
                    + "\nCierres contables: " + (cashDemo == null ? 0 : cashDemo[3]);
            if (progress != null) {
                progress.done();
            } else if (showDialog) {
                Ui.builder(activity).setTitle("Datos de ejemplo creados").setMessage(message).setPositiveButton("Aceptar", (DialogInterface.OnClickListener) null).show();
            } else {
                // Silencioso en primer arranque; el llamador muestra el resultado.
            }
        } catch (Exception e) {
            temp.delete();
            if (progress != null) {
                progress.error(e.getMessage());
            } else if (showDialog) {
                Ui.toast(activity, "No se pudieron crear los datos: " + e.getMessage());
            } else {
                android.util.Log.e("SettingsScreen", "No se pudieron crear los datos", e);
            }
        }
    }

    /** Asigna a cada producto de ejemplo su imagen incluida en assets/demo_images. */
    private static int applyDemoImages(Activity activity, Db db) {
        int count = 0;
        for (Db.Product product : db.products(null, false)) {
            String barcode = product.barcode == null ? "" : product.barcode.trim();
            if (barcode.isEmpty()) {
                continue;
            }
            String asset = "demo_images/" + barcode + ".jpg";
            try {
                activity.getAssets().open(asset).close();
            } catch (Exception ignored) {
                continue;
            }
            if (!ProductImages.saveBundled(activity, product.id, asset).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    private void makeCollapsible(final String cardKey, final LinearLayout card) {
        if (card == null || card.getChildCount() == 0) return;
        final MainActivity a = (MainActivity) card.getContext();
        final View titleView = card.getChildAt(0);
        card.removeView(titleView);
        final LinearLayout body = new LinearLayout(a);
        body.setOrientation(LinearLayout.VERTICAL);
        while (card.getChildCount() > 0) {
            View v = card.getChildAt(0);
            card.removeView(v);
            body.addView(v);
        }
        LinearLayout header = Ui.row(a);
        header.setGravity(android.view.Gravity.CENTER_VERTICAL);
        header.setClickable(true);
        header.setFocusable(true);
        header.addView(titleView, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final TextView chevron = Ui.faIcon(a, "\uf078", Ui.DIM, 14.0f);
        chevron.setPadding(Ui.dp(a, 8.0f), 0, 0, 0);
        header.addView(chevron);
        final boolean[] expanded = {expandedCards.contains(cardKey)};
        body.setVisibility(expanded[0] ? View.VISIBLE : View.GONE);
        chevron.setRotation(expanded[0] ? 180f : 0f);
        header.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                expanded[0] = !expanded[0];
                if (expanded[0]) {
                    expandedCards.add(cardKey);
                } else {
                    expandedCards.remove(cardKey);
                }
                body.setVisibility(expanded[0] ? View.VISIBLE : View.GONE);
                chevron.animate().rotation(expanded[0] ? 180f : 0f).setDuration(180).start();
            }
        });
        card.addView(header);
        card.addView(body);
    }

    /* JADX INFO: Access modifiers changed from: private */
    protected void wipeAllDataAndRestart() {
        final Activity a = activity();
        final android.content.Context app = a.getApplicationContext();
        try {
            UserStore.logout(app);
            for (BusinessManager.Business b : BusinessManager.list(app)) {
                app.deleteDatabase(BusinessManager.dbNameFor(b.id));
                try {
                    app.getSharedPreferences(BusinessManager.configPrefsName(b.id), android.content.Context.MODE_PRIVATE)
                            .edit().clear().commit();
                } catch (Exception ignored) {
                }
                deleteDirRecursive(new java.io.File(app.getFilesDir(), BusinessManager.imagesFolderName(b.id)));
                deleteDirRecursive(new java.io.File(app.getFilesDir(), BusinessManager.backupImagesFolderName(b.id)));
            }
            try {
                app.getSharedPreferences("business_registry", android.content.Context.MODE_PRIVATE)
                        .edit().clear().commit();
            } catch (Exception ignored) {
            }
            app.deleteDatabase("uniinvent_admins.db");
            Db.reset();
        } catch (Exception ignored) {
        }
        Intent intent = new Intent(a, SplashActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        a.startActivity(intent);
        a.finish();
    }

    private static void deleteDirRecursive(java.io.File dir) {
        if (dir == null || !dir.exists()) return;
        java.io.File[] files = dir.listFiles();
        if (files != null) {
            for (java.io.File f : files) {
                if (f.isDirectory()) deleteDirRecursive(f);
                else f.delete();
            }
        }
        dir.delete();
    }

    /* JADX INFO: Access modifiers changed from: private */
    private void confirmWipeAll(final Activity activity) {
        if (!UserStore.isCurrentUserAdmin(activity)) {
            Ui.toast(activity, "Solo un administrador puede borrar todo.");
            return;
        }
        BusinessUi.promptAdminPin(activity, "Borrar todo", new Runnable() {
            @Override
            public void run() {
                SettingsScreen.this.askBackupBeforeWipe(activity);
            }
        });
    }

    private void askBackupBeforeWipe(final Activity activity) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        android.view.Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        }

        final float d = Ui.dp(activity, 1.0f);
        // Overlay
        android.widget.FrameLayout overlay = new android.widget.FrameLayout(activity);
        overlay.setBackgroundColor(0xB305050A);
        overlay.setPadding(Ui.dp(activity, 16), Ui.dp(activity, 16), Ui.dp(activity, 16), Ui.dp(activity, 16));
        overlay.setClickable(true);

        // Modal container
        android.widget.LinearLayout modal = new android.widget.LinearLayout(activity);
        modal.setOrientation(android.widget.LinearLayout.VERTICAL);
        modal.setClipToOutline(true);
        android.graphics.drawable.GradientDrawable modalBg = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFA262634, 0xFA161620});
        modalBg.setCornerRadius(Ui.dp(activity, 24));
        modalBg.setStroke(Ui.dp(activity, 1), 0x14FFFFFF);
        modal.setBackground(modalBg);
        modal.setElevation(Ui.dp(activity, 24));
        android.widget.FrameLayout.LayoutParams modalLp = new android.widget.FrameLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        modalLp.gravity = android.view.Gravity.CENTER;
        int maxWidth = Ui.dp(activity, 420);
        modalLp.width = Math.min(maxWidth, activity.getResources().getDisplayMetrics().widthPixels - Ui.dp(activity, 32));
        modal.setLayoutParams(modalLp);

        // Titlebar
        android.widget.LinearLayout titlebar = new android.widget.LinearLayout(activity);
        titlebar.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        titlebar.setGravity(android.view.Gravity.CENTER_VERTICAL);
        android.graphics.drawable.GradientDrawable titleBg = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF5C0A0A, 0xFF3A0606});
        titlebar.setBackground(titleBg);
        titlebar.setPadding(Ui.dp(activity, 18), Ui.dp(activity, 14), Ui.dp(activity, 14), Ui.dp(activity, 14));
        // bottom border via extra view

        TextView titleText = new TextView(activity);
        android.text.SpannableStringBuilder tsb = new android.text.SpannableStringBuilder();
        Ui.appendFaIcon(tsb, activity, "\uf071", 0xFFFFB3B3);
        tsb.append("  BORRAR TODO?");
        titleText.setText(tsb);
        titleText.setTextSize(2, 13.0f);
        titleText.setTextColor(0xFFFFFFFF);
        titleText.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        titleText.setLetterSpacing(0.046f);
        titleText.setAllCaps(true);
        android.widget.LinearLayout.LayoutParams titleLp = new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f);
        titlebar.addView(titleText, titleLp);

        TextView closeBtn = new TextView(activity);
        closeBtn.setText("\uf00d");
        closeBtn.setTypeface(Ui.fa(activity));
        closeBtn.setTextSize(2, 12.0f);
        closeBtn.setTextColor(0xFFE5E5E5);
        closeBtn.setGravity(android.view.Gravity.CENTER);
        android.graphics.drawable.GradientDrawable closeBg = new android.graphics.drawable.GradientDrawable();
        closeBg.setColor(0x1FFFFFFF);
        closeBg.setCornerRadius(Ui.dp(activity, 8));
        closeBtn.setBackground(closeBg);
        android.widget.LinearLayout.LayoutParams closeLp = new android.widget.LinearLayout.LayoutParams(Ui.dp(activity, 28), Ui.dp(activity, 28));
        closeBtn.setLayoutParams(closeLp);
        closeBtn.setClickable(true);
        closeBtn.setFocusable(true);
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        titlebar.addView(closeBtn);

        modal.addView(titlebar, new android.widget.LinearLayout.LayoutParams(-1, -2));

        // Body
        android.widget.LinearLayout body = new android.widget.LinearLayout(activity);
        body.setOrientation(android.widget.LinearLayout.VERTICAL);
        body.setPadding(Ui.dp(activity, 22), Ui.dp(activity, 22), Ui.dp(activity, 22), 0);

        android.widget.LinearLayout warnRow = new android.widget.LinearLayout(activity);
        warnRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        warnRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
        android.widget.LinearLayout.LayoutParams warnRowLp = new android.widget.LinearLayout.LayoutParams(-1, -2);
        warnRowLp.bottomMargin = Ui.dp(activity, 14);

        android.widget.TextView warnIcon = new TextView(activity);
        warnIcon.setText("\uf2ed");
        warnIcon.setTypeface(Ui.fa(activity));
        warnIcon.setTextSize(2, 19.0f);
        warnIcon.setTextColor(0xFFF87171);
        warnIcon.setGravity(android.view.Gravity.CENTER);
        android.graphics.drawable.GradientDrawable warnIconBg = new android.graphics.drawable.GradientDrawable();
        warnIconBg.setColor(0x1EDC3545);
        warnIconBg.setCornerRadius(Ui.dp(activity, 14));
        warnIconBg.setStroke(Ui.dp(activity, 1), 0x40DC3545);
        warnIcon.setBackground(warnIconBg);
        android.widget.LinearLayout.LayoutParams warnIconLp = new android.widget.LinearLayout.LayoutParams(Ui.dp(activity, 44), Ui.dp(activity, 44));
        warnIconLp.rightMargin = Ui.dp(activity, 12);
        warnRow.addView(warnIcon, warnIconLp);

        TextView warnTitle = Ui.tv(activity, "¿Deseas hacer una Salva Total del sistema antes de proceder?", 14.0f, 0xFFFFFFFF, true);
        warnTitle.setGravity(android.view.Gravity.LEFT);
        warnTitle.setLineSpacing(Ui.dp(activity, 2), 1.0f); // approx 1.35
        android.widget.LinearLayout.LayoutParams warnTitleLp = new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f);
        warnRow.addView(warnTitle, warnTitleLp);
        body.addView(warnRow, warnRowLp);

        // warn text with strong spans
        TextView warnText = new TextView(activity);
        String full = "Esta acción eliminará todos los datos del sistema de forma irreversible. Puedes crear una salva total antes de continuar.";
        android.text.SpannableString span = new android.text.SpannableString(full);
        int i1 = full.indexOf("todos los datos");
        if (i1 >= 0) span.setSpan(new android.text.style.ForegroundColorSpan(0xFFFBBF24), i1, i1 + "todos los datos".length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        int i2 = full.indexOf("salva total");
        if (i2 >= 0) span.setSpan(new android.text.style.ForegroundColorSpan(0xFFFBBF24), i2, i2 + "salva total".length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        warnText.setText(span);
        warnText.setTextSize(2, 12.5f);
        warnText.setTextColor(0xFFA1A1B5);
        warnText.setGravity(android.view.Gravity.CENTER);
        warnText.setLineSpacing(Ui.dp(activity, 3), 1.0f);
        android.widget.LinearLayout.LayoutParams warnTextLp = new android.widget.LinearLayout.LayoutParams(-1, -2);
        warnTextLp.bottomMargin = Ui.dp(activity, 20);
        body.addView(warnText, warnTextLp);

        modal.addView(body, new android.widget.LinearLayout.LayoutParams(-1, -2));

        // Footer border
        View border = new View(activity);
        border.setBackgroundColor(0x14FFFFFF);
        modal.addView(border, new android.widget.LinearLayout.LayoutParams(-1, Ui.dp(activity, 1)));

        // Footer
        android.widget.LinearLayout footer = new android.widget.LinearLayout(activity);
        footer.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        footer.setPadding(Ui.dp(activity, 22), Ui.dp(activity, 16), Ui.dp(activity, 22), Ui.dp(activity, 22));

        // helper to make button
        // Save button (green)
        TextView btnSave = new TextView(activity);
        Ui.iconText(btnSave, "\uf3ed", "Sí, Hacer Salva");
        btnSave.setTextSize(2, 11.5f);
        btnSave.setTextColor(0xFFFFFFFF);
        btnSave.setGravity(android.view.Gravity.CENTER);
        btnSave.setPadding(Ui.dp(activity, 8), Ui.dp(activity, 10), Ui.dp(activity, 8), Ui.dp(activity, 10));
        android.graphics.drawable.GradientDrawable saveBg = new android.graphics.drawable.GradientDrawable();
        saveBg.setColor(0xFF198754);
        saveBg.setCornerRadius(Ui.dp(activity, 12));
        btnSave.setBackground(saveBg);
        btnSave.setClickable(true);
        btnSave.setFocusable(true);
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); SettingsScreen.this.activity().openGeneralBackupThenWipe(); }
        });

        TextView btnContinue = new TextView(activity);
        Ui.iconText(btnContinue, "\uf2ed", "No, continuar");
        btnContinue.setTextSize(2, 11.5f);
        btnContinue.setTextColor(0xFFFFFFFF);
        btnContinue.setGravity(android.view.Gravity.CENTER);
        btnContinue.setPadding(Ui.dp(activity, 8), Ui.dp(activity, 10), Ui.dp(activity, 8), Ui.dp(activity, 10));
        android.graphics.drawable.GradientDrawable contBg = new android.graphics.drawable.GradientDrawable();
        contBg.setColor(0xFFDC3545);
        contBg.setCornerRadius(Ui.dp(activity, 12));
        btnContinue.setBackground(contBg);
        btnContinue.setClickable(true);
        btnContinue.setFocusable(true);
        btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); SettingsScreen.this.wipeAllDataAndRestart(); }
        });

        TextView btnCancel = new TextView(activity);
        Ui.iconText(btnCancel, "\uf00d", "Cancelar");
        btnCancel.setTextSize(2, 11.5f);
        btnCancel.setTextColor(0xFFE5E5E5);
        btnCancel.setGravity(android.view.Gravity.CENTER);
        btnCancel.setPadding(Ui.dp(activity, 8), Ui.dp(activity, 10), Ui.dp(activity, 8), Ui.dp(activity, 10));
        android.graphics.drawable.GradientDrawable cancelBg = new android.graphics.drawable.GradientDrawable();
        cancelBg.setColor(0x0FFFFFFF);
        cancelBg.setCornerRadius(Ui.dp(activity, 12));
        cancelBg.setStroke(Ui.dp(activity, 1), 0x1AFFFFFF);
        btnCancel.setBackground(cancelBg);
        btnCancel.setClickable(true);
        btnCancel.setFocusable(true);
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });

        android.widget.LinearLayout.LayoutParams btnLp = new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f);
        btnLp.rightMargin = Ui.dp(activity, 4);
        footer.addView(btnSave, btnLp);
        android.widget.LinearLayout.LayoutParams btnLp2 = new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f);
        btnLp2.leftMargin = Ui.dp(activity, 4);
        btnLp2.rightMargin = Ui.dp(activity, 4);
        footer.addView(btnContinue, btnLp2);
        android.widget.LinearLayout.LayoutParams btnLp3 = new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f);
        btnLp3.leftMargin = Ui.dp(activity, 4);
        footer.addView(btnCancel, btnLp3);

        modal.addView(footer, new android.widget.LinearLayout.LayoutParams(-1, -2));

        overlay.addView(modal);
        dialog.setContentView(overlay);

        // Animation modalPop + fadeIn
        overlay.setAlpha(0f);
        modal.setScaleX(0.92f);
        modal.setScaleY(0.92f);
        modal.setTranslationY(Ui.dp(activity, 8));
        modal.setAlpha(0f);
        overlay.animate().alpha(1f).setDuration(250).start();
        modal.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f).setDuration(300).setInterpolator(new android.view.animation.OvershootInterpolator(1.2f)).start();

        dialog.show();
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

    private void paintBusinessType(TextView view, String code) {
        if (view == null) return;
        BusinessManager.BusinessType type = BusinessManager.typeInfo(code);
        Ui.iconText(view, type.icon, type.label + "   ▾");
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
