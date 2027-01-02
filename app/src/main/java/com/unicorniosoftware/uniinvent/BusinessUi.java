package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.text.InputFilter;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Dialogos y tarjeta de gestion de varios negocios. */
public final class BusinessUi {
    private static String pendingExportId;
    private static String pendingExportName;
    private static BackupProgressModal backupModal;
    private static boolean pendingExportCompressed = true;
    private static String pendingWipeBusinessId;

    private BusinessUi() {
    }

    private static int dp(Activity a, float value) {
        return Ui.dp(a, value);
    }

    private static LinearLayout.LayoutParams topGap(int dp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp;
        return lp;
    }

    private static LinearLayout.LayoutParams weighted(float weight, int leftDp, int rightDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, weight);
        lp.leftMargin = leftDp;
        lp.rightMargin = rightDp;
        return lp;
    }

    // ==================== Selector (header / login) ====================

    public static void showPicker(final Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        final List<BusinessManager.Business> list = BusinessManager.activeList(activity);
        final String activeId = BusinessManager.activeId(activity);
        final Win11Modal modal = new Win11Modal(activity, "Seleccione un Negocio/Local/Kiosco", "\uf54e");
        LinearLayout body = modal.body();

        ScrollView scroll = Ui.maxHeightScroll(activity, dp(activity, 280));
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setClipToPadding(false);
        LinearLayout listBox = Ui.column(activity);
        for (int i = 0; i < list.size(); i++) {
            final BusinessManager.Business business = list.get(i);
            final boolean active = business.id.equals(activeId);
            LinearLayout card = buildBusinessCard(activity, modal, business, active);
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardLp.bottomMargin = dp(activity, i == list.size() - 1 ? 0 : 8);
            listBox.addView(card, cardLp);
        }
        scroll.addView(listBox, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        body.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView create = Win11Modal.button(activity, "Nuevo negocio", "\uf067",
                Win11Modal.BTN_PRIMARY_BG, Win11Modal.BTN_PRIMARY_PRESSED, Win11Modal.TEXT_WHITE);
        create.setContentDescription("nuevo_negocio_modal");
        create.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                modal.dismiss();
                promptCreate(activity);
            }
        });
        LinearLayout.LayoutParams createLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        createLp.topMargin = dp(activity, 12);
        body.addView(create, createLp);
        modal.show();
    }

    private static LinearLayout buildBusinessCard(final Activity activity,
                                                   final Win11Modal modal,
                                                   final BusinessManager.Business business,
                                                   final boolean active) {
        final LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 12), dp(activity, 10));
        card.setBackground(Win11Modal.pressable(activity,
                Win11Modal.CARD_BG, Win11Modal.CARD_PRESSED, 8.0f,
                Win11Modal.CARD_BORDER, Win11Modal.CARD_PRESSED_BORDER));
        card.setClickable(true);
        card.setFocusable(true);
        card.setContentDescription("negocio_" + business.id);

        String typeIcon = BusinessManager.typeInfo(business.type).icon;
        TextView iconBox = Win11Modal.fa(activity, typeIcon, 14.0f, Win11Modal.YELLOW);
        iconBox.setBackground(Win11Modal.round(activity, Win11Modal.ICON_BG, 8.0f, 0, 0));
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(activity, 32), dp(activity, 32));
        card.addView(iconBox, iconLp);

        LinearLayout info = Ui.column(activity);
        info.setMinimumWidth(0);
        TextView name = Win11Modal.text(activity, business.name, 12.5f, Win11Modal.TEXT_WHITE, true);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        info.addView(name, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView typeLine = Win11Modal.text(activity,
                "Tipo: " + BusinessManager.typeInfo(business.type).label,
                11.0f, Win11Modal.TEXT_MUTED, false);
        typeLine.setSingleLine(true);
        typeLine.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams typeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        typeLp.topMargin = dp(activity, 2);
        info.addView(typeLine, typeLp);

        String address = "";
        try {
            address = BusinessManager.configPrefs(activity, business.id).getString("address", "");
        } catch (Exception ignored) {
        }
        if (address == null || address.trim().isEmpty()) {
            address = active ? "Negocio activo" : "Disponible";
        }
        TextView sub = Win11Modal.text(activity, address.trim(), 11.0f,
                active ? Win11Modal.YELLOW : Win11Modal.TEXT_MUTED, false);
        sub.setSingleLine(true);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = dp(activity, 2);
        info.addView(sub, subLp);

        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        infoLp.leftMargin = dp(activity, 10);
        card.addView(info, infoLp);

        TextView chevron = Win11Modal.fa(activity, "\uf054", 11.0f, Win11Modal.CHEVRON);
        LinearLayout.LayoutParams chevronLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chevronLp.leftMargin = dp(activity, 10);
        card.addView(chevron, chevronLp);

        card.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    v.animate().scaleX(0.98f).scaleY(0.98f).setDuration(80L).start();
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100L).start();
                }
                return false;
            }
        });
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (active) {
                    Ui.toast(activity, "Este es el negocio activo");
                    return;
                }
                // El selector se cierra antes de mostrar la confirmacion de cambio.
                modal.dismiss();
                confirmSwitch(activity, business);
            }
        });
        return card;
    }

    private static void confirmSwitch(final Activity activity, final BusinessManager.Business target) {
        showConfirm(activity, "Cambiar de negocio", "\uf071",
                "¿Cambiar a \"" + target.name + "\"?\n\nSe cerrará la sesión actual y deberás iniciar sesión con un usuario de ese negocio.",
                "Cambiar", false, new Runnable() {
                    @Override
                    public void run() {
                        switchNow(activity, target.id);
                    }
                });
    }

    private static void switchNow(final Activity activity, String id) {
        String error = BusinessManager.setActive(activity, id);
        if (error != null) {
            Ui.toast(activity, error);
            return;
        }
        UserStore.logout(activity);
        try {
            // Garantiza que la base y las tablas del negocio destino existan antes de entrar.
            Db.get(activity).getWritableDatabase();
            UserStore.get(activity).userTypes();
        } catch (Exception ignored) {
        }
        Intent intent = new Intent(activity, AuthActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }

    // ==================== Crear / renombrar / archivar ====================

    /** En la app iniciada solo un usuario con permiso de usuarios puede crear/archivar. */
    private static boolean requireManager(final Activity activity, String message) {
        UserStore.User current = null;
        try {
            current = UserStore.currentUser(activity);
        } catch (Exception ignored) {
        }
        if (current != null && !UserStore.allowed(activity, "usuarios")) {
            Ui.toast(activity, message);
            return false;
        }
        return true;
    }

    /** Interfaz para devolver el tipo de negocio elegido en Ajustes. */
    public interface TypeListener {
        void onPicked(String code);
    }

    /** Selector de tipo de negocio con iconos, mismo estilo Win11 Dark. */
    public static void showTypePicker(final Activity activity, final String currentCode,
                                      final TypeListener listener) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        final Win11Modal modal = new Win11Modal(activity, "Tipo de negocio", "\uf54e");
        LinearLayout body = modal.body();
        String current = BusinessManager.typeInfo(currentCode).code;

        ScrollView scroll = Ui.maxHeightScroll(activity, dp(activity, 360));
        scroll.setVerticalScrollBarEnabled(true);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setClipToPadding(false);
        LinearLayout listBox = Ui.column(activity);
        BusinessManager.BusinessType[] types = BusinessManager.types();
        for (int i = 0; i < types.length; i++) {
            final BusinessManager.BusinessType type = types[i];
            final boolean selected = type.code.equals(current);
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 12), dp(activity, 10));
            card.setBackground(Win11Modal.pressable(activity,
                    selected ? Win11Modal.CARD_PRESSED : Win11Modal.CARD_BG,
                    Win11Modal.CARD_PRESSED, 8.0f,
                    selected ? Win11Modal.YELLOW : Win11Modal.CARD_BORDER,
                    Win11Modal.CARD_PRESSED_BORDER));
            card.setClickable(true);
            card.setFocusable(true);
            card.setContentDescription("tipo_negocio_" + type.code);

            TextView iconBox = Win11Modal.fa(activity, type.icon, 14.0f, Win11Modal.YELLOW);
            iconBox.setBackground(Win11Modal.round(activity, Win11Modal.ICON_BG, 8.0f, 0, 0));
            card.addView(iconBox, new LinearLayout.LayoutParams(dp(activity, 32), dp(activity, 32)));

            TextView label = Win11Modal.text(activity, type.label, 12.5f,
                    Win11Modal.TEXT_WHITE, selected);
            label.setSingleLine(true);
            label.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            labelLp.leftMargin = dp(activity, 10);
            card.addView(label, labelLp);

            if (selected) {
                TextView check = Win11Modal.fa(activity, "\uf00c", 11.0f, Win11Modal.YELLOW);
                card.addView(check, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }

            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    modal.dismiss();
                    if (listener != null) {
                        listener.onPicked(type.code);
                    }
                }
            });
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardLp.bottomMargin = dp(activity, i == types.length - 1 ? 0 : 8);
            listBox.addView(card, cardLp);
        }
        scroll.addView(listBox, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        body.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        modal.show();
    }

    private static void promptCreate(final Activity activity) {
        promptAdminPin(activity, "Crear un negocio", new Runnable() {
            @Override
            public void run() {
                showCreateModal(activity);
            }
        });
    }

    /** Pide el PIN de un administrador antes de continuar. */
    public static void promptAdminPin(final Activity activity, final String action,
                                      final Runnable onVerified) {
        final Win11Modal modal = new Win11Modal(activity, "Contraseña de administrador", "\uf023");
        LinearLayout body = modal.body();

        TextView msg = Win11Modal.text(activity,
                "Escribe el nombre de usuario y la contraseña (PIN de 6 dígitos) de un usuario administrador para "
                        + action.toLowerCase(Locale.getDefault()) + ".",
                11.5f, Win11Modal.TEXT_MUTED, false);
        msg.setLineSpacing(dp(activity, 2), 1.0f);
        body.addView(msg, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView userLabel = Win11Modal.text(activity, "Nombre de usuario", 11.0f, Win11Modal.TEXT_MUTED, false);
        LinearLayout.LayoutParams userLabelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        userLabelLp.topMargin = dp(activity, 8);
        body.addView(userLabel, userLabelLp);

        final EditText userInput = Win11Modal.input(activity, "Nombre de usuario", "", 60);
        userInput.setContentDescription("usuario_admin_negocio");
        LinearLayout.LayoutParams userInputLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        userInputLp.topMargin = dp(activity, 6);
        body.addView(userInput, userInputLp);

        TextView pinLabel = Win11Modal.text(activity, "PIN de 6 dígitos", 11.0f, Win11Modal.TEXT_MUTED, false);
        LinearLayout.LayoutParams pinLabelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pinLabelLp.topMargin = dp(activity, 10);
        body.addView(pinLabel, pinLabelLp);

        final EditText input = Win11Modal.input(activity, "PIN de 6 dígitos", "", 6);
        input.setContentDescription("pin_admin_negocio");
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setKeyListener(android.text.method.DigitsKeyListener.getInstance("0123456789"));
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(6)});
        input.setPadding(dp(activity, 14), dp(activity, 10), dp(activity, 40), dp(activity, 10));
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inputLp.topMargin = dp(activity, 6);
        // wrapper con toggle de ojito
        FrameLayout pinWrapper = new FrameLayout(activity);
        pinWrapper.setLayoutParams(inputLp);
        pinWrapper.addView(input, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView eye = new TextView(activity);
        eye.setText("\uf070");
        eye.setTypeface(Ui.fa(activity));
        eye.setTextColor(Ui.DIM);
        eye.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14);
        eye.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams eyeLp = new FrameLayout.LayoutParams(
                dp(activity, 36), ViewGroup.LayoutParams.MATCH_PARENT, Gravity.END | Gravity.CENTER_VERTICAL);
        eyeLp.rightMargin = dp(activity, 6);
        eye.setLayoutParams(eyeLp);
        eye.setClickable(true);
        eye.setFocusable(true);
        eye.setOnClickListener(v -> {
            boolean hidden = input.getTransformationMethod() instanceof android.text.method.PasswordTransformationMethod;
            if (hidden) {
                input.setTransformationMethod(null);
                input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                        | android.text.InputType.TYPE_NUMBER_VARIATION_NORMAL);
                eye.setText("\uf06e");
            } else {
                input.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());
                input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                        | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
                eye.setText("\uf070");
            }
            input.setSelection(input.getText().length());
        });
        pinWrapper.addView(eye);
        body.addView(pinWrapper, inputLp);

        final TextView error = Win11Modal.text(activity, "", 11.0f, Win11Modal.DANGER, false);
        error.setVisibility(View.GONE);
        LinearLayout.LayoutParams errorLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        errorLp.topMargin = dp(activity, 5);
        body.addView(error, errorLp);

        LinearLayout buttons = new LinearLayout(activity);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams buttonsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonsLp.topMargin = dp(activity, 14);
        body.addView(buttons, buttonsLp);

        TextView cancel = Win11Modal.button(activity, "Cancelar", "\uf00d",
                Win11Modal.BTN_SECONDARY_BG, Win11Modal.BTN_SECONDARY_PRESSED, Win11Modal.TEXT_WHITE);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                modal.dismiss();
            }
        });
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        cancelLp.rightMargin = dp(activity, 4);
        buttons.addView(cancel, cancelLp);

        TextView verify = Win11Modal.button(activity, "Verificar", "\uf00c",
                Win11Modal.BTN_PRIMARY_BG, Win11Modal.BTN_PRIMARY_PRESSED, Win11Modal.TEXT_WHITE);
        verify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String userName = userInput.getText() == null ? "" : userInput.getText().toString().trim();
                String pin = input.getText() == null ? "" : input.getText().toString().trim();
                if (userName.isEmpty()) {
                    error.setText("Escribe el nombre de usuario");
                    error.setVisibility(View.VISIBLE);
                    userInput.requestFocus();
                    return;
                }
                if (!pin.matches("\\d{6}")) {
                    error.setText("El PIN debe tener 6 dígitos");
                    error.setVisibility(View.VISIBLE);
                    input.requestFocus();
                    return;
                }
                boolean ok = false;
                try {
                    ok = UserStore.get(activity).verifyAdminCredentials(userName, pin);
                } catch (Exception ignored) {
                }
                if (!ok) {
                    error.setText("Nombre de usuario o PIN incorrectos");
                    error.setVisibility(View.VISIBLE);
                    userInput.requestFocus();
                    return;
                }
                error.setVisibility(View.GONE);
                modal.dismiss();
                if (onVerified != null) {
                    onVerified.run();
                }
            }
        });
        LinearLayout.LayoutParams verifyLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        verifyLp.leftMargin = dp(activity, 4);
        buttons.addView(verify, verifyLp);

        modal.showForInput(userInput);
    }

    private static void showCreateModal(final Activity activity) {
        final Win11Modal modal = new Win11Modal(activity, "Nuevo negocio", "\uf055");
        LinearLayout body = modal.body();

        TextView label = Win11Modal.text(activity, "Nombre del negocio", 11.0f, Win11Modal.TEXT_MUTED, false);
        body.addView(label, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final EditText input = Win11Modal.input(activity, "Ej: Tienda La Esquina", "", 60);
        input.setContentDescription("campo_nuevo_negocio");
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inputLp.topMargin = dp(activity, 6);
        body.addView(input, inputLp);

        final TextView error = Win11Modal.text(activity, "", 11.0f, Win11Modal.DANGER, false);
        error.setVisibility(View.GONE);
        LinearLayout.LayoutParams errorLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        errorLp.topMargin = dp(activity, 5);
        body.addView(error, errorLp);

        final String[] selectedType = new String[]{"tienda"};

        TextView typeLabel = Win11Modal.text(activity, "Tipo de negocio", 11.0f, Win11Modal.TEXT_MUTED, false);
        LinearLayout.LayoutParams typeLabelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        typeLabelLp.topMargin = dp(activity, 10);
        body.addView(typeLabel, typeLabelLp);

        final TextView typeSelector = Win11Modal.text(activity, "", 12.5f, Win11Modal.TEXT_WHITE, false);
        typeSelector.setBackground(Win11Modal.round(activity, Win11Modal.CARD_BG, 8.0f,
                Win11Modal.CARD_BORDER, 1.0f));
        typeSelector.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 12), dp(activity, 10));
        typeSelector.setClickable(true);
        typeSelector.setFocusable(true);
        BusinessManager.BusinessType initialType = BusinessManager.typeInfo(selectedType[0]);
        Ui.iconText(typeSelector, initialType.icon, initialType.label + "   ▾");
        typeSelector.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                BusinessUi.showTypePicker(activity, selectedType[0], new BusinessUi.TypeListener() {
                    @Override
                    public void onPicked(String code) {
                        selectedType[0] = code;
                        BusinessManager.BusinessType picked = BusinessManager.typeInfo(code);
                        Ui.iconText(typeSelector, picked.icon, picked.label + "   ▾");
                    }
                });
            }
        });
        LinearLayout.LayoutParams typeSelectorLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        typeSelectorLp.topMargin = dp(activity, 6);
        body.addView(typeSelector, typeSelectorLp);

        TextView helper = Win11Modal.text(activity,
                "Cada negocio guarda por separado sus productos, ventas, caja, deudas, usuarios y ajustes.",
                11.0f, Win11Modal.TEXT_MUTED, false);
        helper.setLineSpacing(dp(activity, 2), 1.0f);
        LinearLayout.LayoutParams helperLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        helperLp.topMargin = dp(activity, 8);
        body.addView(helper, helperLp);

        LinearLayout buttons = new LinearLayout(activity);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams buttonsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonsLp.topMargin = dp(activity, 14);
        body.addView(buttons, buttonsLp);

        TextView cancel = Win11Modal.button(activity, "Cancelar", "\uf00d",
                Win11Modal.BTN_SECONDARY_BG, Win11Modal.BTN_SECONDARY_PRESSED, Win11Modal.TEXT_WHITE);
        cancel.setContentDescription("cancelar_nuevo_negocio");
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                modal.dismiss();
            }
        });
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        cancelLp.rightMargin = dp(activity, 4);
        buttons.addView(cancel, cancelLp);

        TextView create = Win11Modal.button(activity, "Crear", "\uf00c",
                Win11Modal.BTN_PRIMARY_BG, Win11Modal.BTN_PRIMARY_PRESSED, Win11Modal.TEXT_WHITE);
        create.setContentDescription("confirmar_nuevo_negocio");
        create.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = input.getText() == null ? "" : input.getText().toString();
                String type = selectedType[0];
                if (name.trim().isEmpty()) {
                    error.setText("Pon el nombre del negocio");
                    error.setVisibility(View.VISIBLE);
                    input.requestFocus();
                    return;
                }
                if (type == null || type.trim().isEmpty()) {
                    error.setText("Selecciona el tipo de negocio");
                    error.setVisibility(View.VISIBLE);
                    return;
                }
                try {
                    BusinessManager.Business created = BusinessManager.create(activity, name, type);
                    error.setVisibility(View.GONE);
                    modal.dismiss();
                    Ui.toast(activity, "Negocio creado. Inicia sesion con un administrador.");
                    switchNow(activity, created.id);
                } catch (Exception e) {
                    String message = e.getMessage() == null ? "No se pudo crear el negocio" : e.getMessage();
                    error.setText(message);
                    error.setVisibility(View.VISIBLE);
                    input.requestFocus();
                }
            }
        });
        LinearLayout.LayoutParams createLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        createLp.leftMargin = dp(activity, 4);
        buttons.addView(create, createLp);

        modal.showForInput(input);
    }

    private static void promptRename(final Activity activity, final BusinessManager.Business business, final Runnable onChange) {
        if (!requireManager(activity, "Solo el administrador puede renombrar negocios")) {
            return;
        }
        final Win11Modal modal = new Win11Modal(activity, "Renombrar negocio", "\uf044");
        LinearLayout body = modal.body();
        body.addView(Win11Modal.text(activity, "Nuevo nombre del negocio", 11.0f, Win11Modal.TEXT_MUTED, false));

        final EditText input = Win11Modal.input(activity, "Nombre del negocio", business.name, 60);
        input.setContentDescription("campo_renombrar_negocio");
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inputLp.topMargin = dp(activity, 6);
        body.addView(input, inputLp);

        final TextView error = Win11Modal.text(activity, "", 11.0f, Win11Modal.DANGER, false);
        error.setVisibility(View.GONE);
        LinearLayout.LayoutParams errorLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        errorLp.topMargin = dp(activity, 5);
        body.addView(error, errorLp);

        LinearLayout buttons = new LinearLayout(activity);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams buttonsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonsLp.topMargin = dp(activity, 14);
        body.addView(buttons, buttonsLp);

        TextView cancel = Win11Modal.button(activity, "Cancelar", "\uf00d",
                Win11Modal.BTN_SECONDARY_BG, Win11Modal.BTN_SECONDARY_PRESSED, Win11Modal.TEXT_WHITE);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                modal.dismiss();
            }
        });
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        cancelLp.rightMargin = dp(activity, 4);
        buttons.addView(cancel, cancelLp);

        TextView save = Win11Modal.button(activity, "Guardar", "\uf00c",
                Win11Modal.BTN_PRIMARY_BG, Win11Modal.BTN_PRIMARY_PRESSED, Win11Modal.TEXT_WHITE);
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = input.getText() == null ? "" : input.getText().toString();
                try {
                    BusinessManager.rename(activity, business.id, name);
                    error.setVisibility(View.GONE);
                    modal.dismiss();
                    Ui.toast(activity, "Negocio renombrado");
                    if (onChange != null) {
                        onChange.run();
                    }
                } catch (Exception e) {
                    String message = e.getMessage() == null ? "No se pudo renombrar el negocio" : e.getMessage();
                    error.setText(message);
                    error.setVisibility(View.VISIBLE);
                    input.requestFocus();
                }
            }
        });
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        saveLp.leftMargin = dp(activity, 4);
        buttons.addView(save, saveLp);

        modal.showForInput(input);
    }

    private static void confirmArchive(final Activity activity, final BusinessManager.Business business, final boolean archive, final Runnable onChange) {
        if (!requireManager(activity, "Solo el administrador puede archivar negocios")) {
            return;
        }
        String title = archive ? "Archivar negocio" : "Desarchivar negocio";
        String message = archive
                ? "¿Archivar \"" + business.name + "\"?\n\nSus datos se conservan y podrás reactivarlo cuando quieras."
                : "¿Reactivar \"" + business.name + "\"?\n\nVolverá a aparecer en el selector de negocios.";
        showConfirm(activity, title, "\uf071", message, archive ? "Archivar" : "Desarchivar", archive, new Runnable() {
            @Override
            public void run() {
                String error = BusinessManager.setArchived(activity, business.id, archive);
                if (error != null) {
                    Ui.toast(activity, error);
                    return;
                }
                Ui.toast(activity, archive ? "Negocio archivado" : "Negocio desarchivado");
                if (onChange != null) {
                    onChange.run();
                }
            }
        });
    }

    /** Modal de confirmacion con el mismo estilo Win11 Dark. */
    private static void showConfirm(final Activity activity, String title, String iconGlyph,
                                    String message, String positiveLabel, boolean danger,
                                    final Runnable onConfirm) {
        final Win11Modal modal = new Win11Modal(activity, title, iconGlyph);
        LinearLayout body = modal.body();

        TextView msg = Win11Modal.text(activity, message, 12.0f, 0xFFD4D4D4, false);
        msg.setLineSpacing(dp(activity, 2), 1.0f);
        body.addView(msg, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout buttons = new LinearLayout(activity);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams buttonsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonsLp.topMargin = dp(activity, 14);
        body.addView(buttons, buttonsLp);

        TextView cancel = Win11Modal.button(activity, "Cancelar", "\uf00d",
                Win11Modal.BTN_SECONDARY_BG, Win11Modal.BTN_SECONDARY_PRESSED, Win11Modal.TEXT_WHITE);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                modal.dismiss();
            }
        });
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        cancelLp.rightMargin = dp(activity, 4);
        buttons.addView(cancel, cancelLp);

        TextView accept = Win11Modal.button(activity, positiveLabel, "\uf00c",
                danger ? Win11Modal.BTN_DANGER_BG : Win11Modal.BTN_PRIMARY_BG,
                danger ? Win11Modal.BTN_DANGER_PRESSED : Win11Modal.BTN_PRIMARY_PRESSED,
                Win11Modal.TEXT_WHITE);
        accept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                modal.dismiss();
                if (onConfirm != null) {
                    onConfirm.run();
                }
            }
        });
        LinearLayout.LayoutParams acceptLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        acceptLp.leftMargin = dp(activity, 4);
        buttons.addView(accept, acceptLp);
        modal.show();
    }

    // ==================== Respaldo por negocio ====================

    private static boolean exportBusiness(final Activity activity, final BusinessManager.Business business) {
        if (!requireManager(activity, "Solo el administrador puede respaldar otros negocios")) {
            return false;
        }
        if (backupModal != null) {
            try {
                backupModal.dismiss();
            } catch (Exception ignored) {
            }
            backupModal = null;
        }
        pendingExportId = business.id;
        pendingExportName = business.name;
        BackupProgressModal modal = new BackupProgressModal(activity, false, new BackupProgressModal.Listener() {
            @Override
            public void onPrimary() {
                pickBusinessBackupFile(activity, business);
            }

            @Override
            public void onDismiss() {
                backupModal = null;
                pendingExportId = null;
                pendingExportName = null;
                if (pendingWipeBusinessId != null && pendingWipeBusinessId.equals(business.id)) {
                    pendingWipeBusinessId = null;
                }
            }
        });
        backupModal = modal;
        modal.show();
        return true;
    }

    private static void promptDeleteBusiness(final Activity activity, final BusinessManager.Business business,
                                            final Runnable onChange) {
        if (!requireManager(activity, "Solo el administrador puede borrar negocios")) {
            return;
        }
        final Win11Modal modal = new Win11Modal(activity, "Borrar negocio", "\uf1f8");
        LinearLayout body = modal.body();
        body.addView(Ui.tv(activity,
                "Se borrará por completo el negocio \"" + business.name + "\" "
                        + "(datos, base, preferencias e imágenes). Esta acción es irreversible.",
                12.5f, Ui.DIM, false));
        final CheckBox backupCheck = new CheckBox(activity);
        backupCheck.setText("Hacer una salva antes de borrar");
        backupCheck.setTextColor(Win11Modal.TEXT_WHITE);
        backupCheck.setChecked(true);
        LinearLayout.LayoutParams checkLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        checkLp.topMargin = dp(activity, 12);
        body.addView(backupCheck, checkLp);

        LinearLayout buttons = Ui.row(activity);
        TextView cancel = Win11Modal.button(activity, "Cancelar", "\uf00d",
                Win11Modal.BTN_SECONDARY_BG, Win11Modal.BTN_SECONDARY_PRESSED, Win11Modal.TEXT_WHITE);
        TextView confirm = Win11Modal.button(activity, "Borrar", "\uf1f8",
                Win11Modal.BTN_DANGER_BG, Win11Modal.BTN_DANGER_PRESSED, Win11Modal.TEXT_WHITE);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                modal.dismiss();
            }
        });
        confirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                modal.dismiss();
                if (backupCheck.isChecked()) {
                    pendingWipeBusinessId = business.id;
                    boolean started = exportBusiness(activity, business);
                    if (!started) {
                        pendingWipeBusinessId = null;
                    }
                } else {
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            final String err = BusinessManager.deleteBusiness(activity, business.id);
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (err != null) {
                                        Ui.toast(activity, err);
                                    } else {
                                        Ui.toast(activity, "Negocio borrado");
                                        if (onChange != null) {
                                            onChange.run();
                                        }
                                    }
                                }
                            });
                        }
                    }).start();
                }
            }
        });
        LinearLayout.LayoutParams halfLeft = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        halfLeft.rightMargin = dp(activity, 4);
        LinearLayout.LayoutParams halfRight = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        halfRight.leftMargin = dp(activity, 4);
        buttons.addView(cancel, halfLeft);
        buttons.addView(confirm, halfRight);
        body.addView(buttons, topGap(dp(activity, 12)));
        modal.show();
    }

    private static void pickBusinessBackupFile(final Activity activity, final BusinessManager.Business business) {
        try {
            boolean compressed = backupModal == null || backupModal.isCompressed();
            pendingExportCompressed = compressed;
            boolean encrypted = backupModal != null && backupModal.isBackupEncrypted();
            String date = new SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(new Date());
            String fileName = "uninvent_respaldo_" + BusinessManager.slug(business.name) + "_" + date
                    + ((encrypted || compressed) ? ".json.gz" : ".json");
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType(encrypted ? "application/gzip" : "application/json");
            intent.putExtra(Intent.EXTRA_TITLE, fileName);
            activity.startActivityForResult(intent, MainActivity.REQ_EXPORT_BUSINESS_BACKUP);
        } catch (Exception e) {
            if (backupModal != null) {
                backupModal.setError("No hay un explorador de archivos disponible");
            } else {
                Ui.toast(activity, "No hay un explorador de archivos disponible");
            }
        }
    }

    public static void onExportPicked(final Activity activity, Uri uri) {
        final String id = pendingExportId;
        final String name = pendingExportName;
        final BackupProgressModal modal = backupModal;
        if (id == null || uri == null || modal == null) {
            return;
        }
        String fileName = uri.getLastPathSegment();
        if (fileName == null || fileName.trim().isEmpty()) {
            fileName = "Copia de seguridad seleccionada";
        } else {
            int slash = fileName.lastIndexOf('/');
            if (slash >= 0) {
                fileName = fileName.substring(slash + 1);
            }
            int colon = fileName.lastIndexOf(':');
            if (colon >= 0) {
                fileName = fileName.substring(colon + 1);
            }
        }
        String desiredExt = (modal.isBackupEncrypted() || modal.isCompressed()) ? ".json.gz" : ".json";
        Uri pickedUri = uri;
        if (fileName.indexOf('.') < 0) {
            String newName = fileName + desiredExt;
            try {
                if (android.provider.DocumentsContract.isDocumentUri(activity, uri)) {
                    Uri renamed = android.provider.DocumentsContract.renameDocument(
                            activity.getContentResolver(), uri, newName);
                    if (renamed != null) {
                        pickedUri = renamed;
                    }
                }
            } catch (Exception ignored) {
            }
            fileName = newName;
        }
        final Uri finalPickedUri = pickedUri;
        final String finalName = fileName;
        modal.showConfirm(
                "Listo para respaldar",
                finalName,
                "Iniciar respaldo",
                new Runnable() {
                    @Override
                    public void run() {
                        if (modal.isBackupEncrypted()) {
                            UpdateSettingsScreen.askPassword(activity, false, true,
                                    new UpdateSettingsScreen.PasswordCallback() {
                                        @Override
                                        public void onResult(String password) {
                                            if (password == null) return;
                                            doExportBusiness(activity, id, name, finalPickedUri, modal,
                                                    pendingExportCompressed, password);
                                        }
                                    });
                        } else {
                            doExportBusiness(activity, id, name, finalPickedUri, modal,
                                    pendingExportCompressed, null);
                        }
                    }
                });
    }

    private static void doExportBusiness(final Activity activity, final String id, final String name,
                                         final Uri uri, final BackupProgressModal modal,
                                         final boolean compressed, final String password) {
        modal.setWorking();
        final android.content.Context app = activity.getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    BackupJson.exportBusinessToUri(app, id, uri, compressed, password,
                            new BackupJson.ProgressListener() {
                                @Override
                                public void onProgress(final int percent) {
                                    activity.runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            modal.setProgress(percent);
                                        }
                                    });
                                }
                            });
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            modal.setDone();
                            if (pendingWipeBusinessId != null && pendingWipeBusinessId.equals(id)) {
                                pendingWipeBusinessId = null;
                                new Thread(new Runnable() {
                                    @Override
                                    public void run() {
                                        final String err = BusinessManager.deleteBusiness(activity, id);
                                        activity.runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                if (err == null) {
                                                    Ui.toast(activity, "Negocio borrado");
                                                    if (activity instanceof MainActivity) {
                                                        ((MainActivity) activity).refreshAll();
                                                    }
                                                } else {
                                                    Ui.toast(activity, err);
                                                }
                                            }
                                        });
                                    }
                                }).start();
                            }
                        }
                    });
                } catch (final Exception e) {
                    if (pendingWipeBusinessId != null && pendingWipeBusinessId.equals(id)) {
                        pendingWipeBusinessId = null;
                    }
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            modal.setError(e.getMessage() == null
                                    ? "No se pudo crear el respaldo" : e.getMessage());
                        }
                    });
                }
            }
        }).start();
    }

    // ==================== Tarjeta de Ajustes ====================

    public static LinearLayout buildCard(final Activity a, final Runnable onChange) {
        final boolean readOnly = !UserStore.isCurrentUserAdmin(a);
        final LinearLayout card = Ui.card(a);
        card.addView(Ui.tv(a,
                "Cada negocio guarda por separado sus productos, ventas, caja, deudas, usuarios y ajustes. Al cambiar de negocio se cierra la sesión actual.",
                11.5f, Ui.DIM, false));

        List<BusinessManager.Business> list = BusinessManager.list(a);
        String activeId = BusinessManager.activeId(a);
        for (int i = 0; i < list.size(); i++) {
            final BusinessManager.Business b = list.get(i);
            final boolean active = b.id.equals(activeId);
            LinearLayout item = Ui.column(a);
            item.setBackground(Ui.stroke(a, Ui.CARD2, Ui.HAIR, 12.0f, 1.0f));
            item.setPadding(dp(a, 12), dp(a, 10), dp(a, 12), dp(a, 10));
            LinearLayout.LayoutParams itemLp = topGap(dp(a, i == 0 ? 12 : 8));
            card.addView(item, itemLp);

            LinearLayout head = Ui.row(a);
            TextView typeIcon = Ui.faIcon(a, BusinessManager.typeInfo(b.type).icon, Ui.ACCENT, 18.0f);
            LinearLayout.LayoutParams typeIconLp = new LinearLayout.LayoutParams(
                    Ui.dp(a, 26.0f), Ui.dp(a, 26.0f));
            typeIconLp.rightMargin = Ui.dp(a, 8.0f);
            head.addView(typeIcon, typeIconLp);
            LinearLayout texts = Ui.column(a);
            TextView nameView = Ui.tv(a, b.name, 14.5f, Ui.TEXT, true);
            nameView.setSingleLine(true);
            nameView.setEllipsize(android.text.TextUtils.TruncateAt.END);
            texts.addView(nameView);
            String status = active ? "Negocio activo" : (b.archived ? "Archivado" : "Disponible");
            texts.addView(Ui.tv(a, status, 11.0f, active ? Ui.GREEN : Ui.DIM, false), topGap(dp(a, 2)));
            head.addView(texts, new LinearLayout.LayoutParams(0, -2, 1.0f));
            if (active) {
                head.addView(Ui.pill(a, "ACTIVO", Ui.GREEN));
            }
            item.addView(head);

            if (!active && !b.archived) {
                LinearLayout row = Ui.row(a);
                TextView enter = Ui.button(a, "Entrar", true, 38.0f);
                enter.setTextSize(2, 12.0f);
                Ui.iconText(enter, "\uf2f5", "Entrar");
                enter.setContentDescription("entrar_negocio_" + b.id);
                enter.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        confirmSwitch(a, b);
                    }
                });
                TextView rename = Ui.button(a, "Renombrar", false, 38.0f);
                rename.setTextSize(2, 12.0f);
                Ui.iconText(rename, "\uf044", "Renombrar");
                if (readOnly) { rename.setEnabled(false); rename.setAlpha(0.4f); }
                rename.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        promptRename(a, b, onChange);
                    }
                });
                row.addView(enter, weighted(1.0f, 0, 4));
                row.addView(rename, weighted(1.0f, 4, 0));
                item.addView(row, topGap(dp(a, 10)));
            } else {
                LinearLayout row = Ui.row(a);
                TextView rename = Ui.button(a, "Renombrar", false, 38.0f);
                rename.setTextSize(2, 12.0f);
                Ui.iconText(rename, "\uf044", "Renombrar");
                if (readOnly) { rename.setEnabled(false); rename.setAlpha(0.4f); }
                rename.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        promptRename(a, b, onChange);
                    }
                });
                TextView backup = Ui.button(a, "Respaldar", false, 38.0f);
                backup.setTextSize(2, 12.0f);
                Ui.iconText(backup, "\uf56e", "Respaldar");
                backup.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        exportBusiness(a, b);
                    }
                });
                row.addView(rename, weighted(1.0f, 0, 4));
                row.addView(backup, weighted(1.0f, 4, 0));
                item.addView(row, topGap(dp(a, 10)));
            }

            if (!active) {
                LinearLayout row2 = Ui.row(a);
                if (!b.archived) {
                    TextView backup = Ui.button(a, "Respaldar", false, 38.0f);
                    backup.setTextSize(2, 12.0f);
                    Ui.iconText(backup, "\uf56e", "Respaldar");
                    backup.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            exportBusiness(a, b);
                        }
                    });
                    TextView archive = Ui.button(a, "Archivar", false, 38.0f);
                    archive.setTextSize(2, 12.0f);
                    archive.setTextColor(Ui.RED);
                    if (readOnly) { archive.setEnabled(false); archive.setAlpha(0.4f); }
                    archive.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            confirmArchive(a, b, true, onChange);
                        }
                    });
                    row2.addView(backup, weighted(1.0f, 0, 4));
                    row2.addView(archive, weighted(1.0f, 4, 0));
                } else {
                    TextView unarchive = Ui.button(a, "Desarchivar", false, 38.0f);
                    unarchive.setTextSize(2, 12.0f);
                    unarchive.setTextColor(Ui.GREEN);
                    if (readOnly) { unarchive.setEnabled(false); unarchive.setAlpha(0.4f); }
                    unarchive.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            confirmArchive(a, b, false, onChange);
                        }
                    });
                    row2.addView(unarchive, new LinearLayout.LayoutParams(-1, -2));
                }
                item.addView(row2, topGap(dp(a, 6)));

                LinearLayout row3 = Ui.row(a);
                TextView wipe = Ui.button(a, "Borrar negocio", false, 38.0f);
                wipe.setTextSize(2, 12.0f);
                wipe.setTextColor(Ui.RED);
                if (readOnly) { wipe.setEnabled(false); wipe.setAlpha(0.4f); }
                wipe.setContentDescription("borrar_negocio_" + b.id);
                wipe.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        promptDeleteBusiness(a, b, onChange);
                    }
                });
                row3.addView(wipe, new LinearLayout.LayoutParams(-1, -2));
                item.addView(row3, topGap(dp(a, 6)));
            }
        }

        TextView create = Ui.button(a, "Crear negocio nuevo", true, 44.0f);
        if (readOnly) { create.setEnabled(false); create.setAlpha(0.4f); }
        create.setTextSize(2, 13.5f);
        Ui.iconText(create, "\uf055", "Crear negocio nuevo");
        create.setContentDescription("crear_negocio");
        create.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                promptCreate(a);
            }
        });
        card.addView(create, topGap(dp(a, 12)));
        return card;
    }

    // ==================== Chip para AuthActivity ====================

    public static void addAuthChip(final Activity activity, LinearLayout col) {
        String name = BusinessManager.activeName(activity);
        TextView chip = Ui.tv(activity, "Negocio: " + name + "   ▾", 13.0f, 0xFFF5B82E, true);
        chip.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD));
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(dp(activity, 16), dp(activity, 8), dp(activity, 16), dp(activity, 8));
        chip.setBackground(Ui.stroke(activity, 0xFF14243D, 0xFF2A4466, 20.0f, 1.0f));
        chip.setClickable(true);
        chip.setFocusable(true);
        chip.setContentDescription("selector_negocio");
        chip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPicker(activity);
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        lp.topMargin = dp(activity, 10);
        col.addView(chip, lp);
    }
}
