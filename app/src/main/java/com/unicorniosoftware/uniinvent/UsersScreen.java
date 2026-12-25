package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Switch;
import java.util.List;

/** Tab Usuarios: lista los usuarios creados y permite agregar, editar y eliminar usuarios. */
public class UsersScreen extends MainActivity.BaseScreen {
    public UsersScreen(Activity activity) {
        super(activity);
    }

    @Override
    public void refresh() {
        removeAllViews();
        final Activity a = activity();
        final UserStore store = UserStore.get(a);
        final UserStore.User current = UserStore.currentUser(a);
        final boolean isAdmin = current != null && "administrador".equals(current.typeCode);
        final boolean canManage = isAdmin || UserStore.allowed(a, "usuarios");
        final List<UserStore.User> users = store.users();
        final String business = Db.get(a).business();

        ScrollView scroll = new ScrollView(a);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        LinearLayout col = Ui.column(a);
        col.setPadding(Ui.dp(a, 2), Ui.dp(a, 2), Ui.dp(a, 2), Ui.dp(a, 28));

        LinearLayout header = Ui.row(a);
        TextView title = Ui.title(a, "Usuarios");
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(Ui.pill(a, users.size() == 1 ? "1 usuario" : users.size() + " usuarios", Ui.DIM));
        col.addView(header);

        LinearLayout currentCard = Ui.card(a);
        currentCard.addView(Ui.section(a, "Sesion actual"));
        if (current != null) {
            LinearLayout row = Ui.row(a);
            row.setPadding(0, Ui.dp(a, 8), 0, 0);
            row.addView(Ui.faIcon(a, "\uf2bd", Ui.ACCENT, 24f));
            LinearLayout texts = Ui.column(a);
            texts.setPadding(Ui.dp(a, 10), 0, 0, 0);
            texts.addView(Ui.tv(a, current.name, 16f, Ui.TEXT, true));
            texts.addView(Ui.tv(a, "Rol: " + current.role(), 12f, Ui.AMBER, true), top(2));
            row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView logout = Ui.faIcon(a, "\uf2f5", Ui.RED, 18f);
            logout.setContentDescription("cerrar_sesion");
            logout.setGravity(Gravity.CENTER);
            logout.setClickable(true);
            logout.setFocusable(true);
            logout.setPadding(Ui.dp(a, 9), Ui.dp(a, 9), Ui.dp(a, 9), Ui.dp(a, 9));
            logout.setBackground(Ui.ripple(a, Ui.CARD2, 10f, 587202559));
            logout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    confirmLogout(a);
                }
            });
            LinearLayout.LayoutParams logoutLp = new LinearLayout.LayoutParams(Ui.dp(a, 40), Ui.dp(a, 40));
            logoutLp.leftMargin = Ui.dp(a, 8);
            row.addView(logout, logoutLp);
            currentCard.addView(row);
        } else {
            currentCard.addView(Ui.tv(a, "Sin sesion activa", 13f, Ui.DIM, false), top(6));
        }
        col.addView(currentCard, top(14));

        LinearLayout usersCard = Ui.card(a);
        usersCard.setPadding(Ui.dp(a, 18), Ui.dp(a, 18), Ui.dp(a, 18), Ui.dp(a, 18));

        LinearLayout cardHead = Ui.row(a);
        cardHead.setGravity(Gravity.CENTER_VERTICAL);
        cardHead.addView(Ui.faIcon(a, "\uf0c0", Ui.DIM, 22f));
        TextView cardTitle = Ui.tv(a, "Usuarios", 23f, Ui.TEXT, true);
        LinearLayout.LayoutParams ctlp = new LinearLayout.LayoutParams(-2, -2);
        ctlp.leftMargin = Ui.dp(a, 10);
        cardHead.addView(cardTitle, ctlp);
        usersCard.addView(cardHead);

        TextView subtitle = Ui.tv(a, "Solo el administrador puede crear usuarios y darles permiso según su cargo.", 13.5f, Ui.DIM, false);
        subtitle.setLineSpacing(Ui.dp(a, 2), 1.1f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
        slp.topMargin = Ui.dp(a, 10);
        usersCard.addView(subtitle, slp);

        if (users.isEmpty()) {
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(-1, -2);
            elp.topMargin = Ui.dp(a, 16);
            usersCard.addView(Ui.tv(a, "No hay usuarios creados.", 13f, Ui.DIM, false), elp);
        } else {
            for (int i = 0; i < users.size(); i++) {
                final UserStore.User u = users.get(i);
                LinearLayout row = Ui.row(a);
                row.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
                rlp.topMargin = Ui.dp(a, 18);

                LinearLayout texts = Ui.column(a);
                texts.addView(Ui.tv(a, u.name.toUpperCase(), 16.5f, Ui.TEXT, true));

                LinearLayout subRow = Ui.row(a);
                subRow.setGravity(Gravity.CENTER_VERTICAL);
                subRow.setPadding(0, Ui.dp(a, 3), 0, 0);
                subRow.addView(Ui.tv(a, u.role() + "  ·", 12.5f, Ui.DIM, false));
                String biz = business == null ? "" : business.trim();
                if (!biz.isEmpty()) {
                    TextView bizTv = Ui.tv(a, "", 12.5f, Ui.DIM, false);
                    Ui.iconText(bizTv, "\uf015", biz);
                    LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-2, -2);
                    blp.leftMargin = Ui.dp(a, 6);
                    subRow.addView(bizTv, blp);
                }
                texts.addView(subRow);
                row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                if (canManage) {
                    TextView edit = actionIcon(a, "\uf044", Ui.AMBER, "editar_usuario_" + u.id);
                    edit.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            openEditUserDialog(a, store, u);
                        }
                    });
                    LinearLayout.LayoutParams editLp = new LinearLayout.LayoutParams(Ui.dp(a, 44), Ui.dp(a, 44));
                    editLp.leftMargin = Ui.dp(a, 10);
                    row.addView(edit, editLp);

                    TextView perm = actionIcon(a, "\uf084", Ui.BLUE, "permisos_usuario_" + u.id);
                    perm.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            openPermissionsDialog(a, store, u);
                        }
                    });
                    LinearLayout.LayoutParams permLp = new LinearLayout.LayoutParams(Ui.dp(a, 44), Ui.dp(a, 44));
                    permLp.leftMargin = Ui.dp(a, 8);
                    row.addView(perm, permLp);

                    TextView del = actionIcon(a, "\uf2ed", Ui.TEXT, "eliminar_usuario_" + u.id);
                    del.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            confirmDeleteUser(a, store, u);
                        }
                    });
                    LinearLayout.LayoutParams delLp = new LinearLayout.LayoutParams(Ui.dp(a, 44), Ui.dp(a, 44));
                    delLp.leftMargin = Ui.dp(a, 8);
                    row.addView(del, delLp);
                }
                usersCard.addView(row, rlp);
            }
        }

        if (canManage) {
            TextView add = Ui.button(a, "+ Nuevo usuario", true, 50f);
            add.setBackground(Ui.ripple(a, Ui.GREEN, 14f, 1157627903));
            add.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openNewUserDialog(a, store);
                }
            });
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(-1, -2);
            alp.topMargin = Ui.dp(a, 20);
            usersCard.addView(add, alp);
        } else {
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(-1, -2);
            nlp.topMargin = Ui.dp(a, 16);
            usersCard.addView(Ui.tv(a, "Tu rol no permite crear ni modificar usuarios.", 13f, Ui.AMBER, true), nlp);
        }
        col.addView(usersCard, top(14));

        scroll.addView(col);
        addView(scroll, new LinearLayout.LayoutParams(-1, -1));
    }

    private TextView actionIcon(Activity a, String glyph, int color, String desc) {
        TextView v = Ui.faIcon(a, glyph, color, 18f);
        v.setContentDescription(desc);
        v.setGravity(Gravity.CENTER);
        v.setClickable(true);
        v.setFocusable(true);
        v.setPadding(Ui.dp(a, 12), Ui.dp(a, 12), Ui.dp(a, 12), Ui.dp(a, 12));
        v.setBackground(Ui.ripple(a, Ui.CARD2, 12f, 587202559));
        return v;
    }

    private boolean isLastAdmin(UserStore store, UserStore.User target) {
        if (!"administrador".equals(target.typeCode)) {
            return false;
        }
        int admins = 0;
        for (UserStore.User u : store.users()) {
            if (u.active && "administrador".equals(u.typeCode)) {
                admins++;
            }
        }
        return admins <= 1;
    }

    private void confirmDeleteUser(final Activity a, final UserStore store, final UserStore.User target) {
        if (!UserStore.allowed(a, "usuarios")) {
            Ui.toast(a, "Tu rol no permite eliminar usuarios");
            return;
        }
        if (target.id == UserStore.currentUserId(a)) {
            Ui.toast(a, "No puedes eliminar tu propio usuario");
            return;
        }
        if (isLastAdmin(store, target)) {
            Ui.toast(a, "Debe existir al menos un administrador");
            return;
        }
        Ui.builder(a).setTitle("Eliminar usuario")
                .setMessage("¿Seguro que deseas eliminar a \"" + target.name + "\"? Esta acción no se puede deshacer.")
                .setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        if (store.deleteUser(target.id)) {
                            Ui.toast(a, "Usuario eliminado");
                            refresh();
                        } else {
                            Ui.toast(a, "No se pudo eliminar el usuario");
                        }
                    }
                })
                .setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    private void confirmLogout(final Activity a) {
        Ui.builder(a).setTitle("Cerrar sesión")
                .setMessage("¿Seguro que deseas cerrar sesión?")
                .setPositiveButton("Cerrar sesión", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        UserStore.logout(a);
                        a.startActivity(new Intent(a, AuthActivity.class));
                        a.finish();
                    }
                })
                .setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    private void openNewUserDialog(final Activity a, final UserStore store) {
        if (!UserStore.allowed(a, "usuarios")) {
            UserStore.User current = UserStore.currentUser(a);
            String role = current == null ? "tu rol" : current.role();
            Ui.builder(a).setTitle("Acceso restringido")
                    .setMessage("Tu rol (" + role + ") no tiene permiso para crear usuarios. Pide al administrador que active el permiso \"usuarios\".")
                    .setPositiveButton("Entendido", null).show();
            return;
        }
        final List<UserStore.UserType> types = store.userTypes();
        if (types.isEmpty()) {
            Ui.toast(a, "No hay tipos de usuario");
            return;
        }
        final int[] typeIndex = {0};

        LinearLayout form = Ui.column(a);
        form.setPadding(Ui.dp(a, 4), 0, Ui.dp(a, 4), 0);

        form.addView(Ui.tv(a, "Nombre y Apellidos", 12f, Ui.AMBER, true), top(2));
        final EditText name = Ui.input(a, "Nombre y apellidos del usuario", "");
        form.addView(name, top(6));

        form.addView(Ui.tv(a, "PIN (6 digitos)", 12f, Ui.AMBER, true), top(12));
        final EditText pin = Ui.input(a, "PIN", "");
        pin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pin.setFilters(new InputFilter[]{new InputFilter.LengthFilter(6)});
        form.addView(pin, top(6));

        form.addView(Ui.tv(a, "Repite el PIN", 12f, Ui.AMBER, true), top(12));
        final EditText pin2 = Ui.input(a, "Repite el PIN", "");
        pin2.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pin2.setFilters(new InputFilter[]{new InputFilter.LengthFilter(6)});
        form.addView(pin2, top(6));

        form.addView(Ui.tv(a, "Tipo de usuario", 12f, Ui.AMBER, true), top(12));
        final TextView role = Ui.button(a, "Rol: " + types.get(0).name, false, 44f);
        role.setGravity(Gravity.CENTER);
        role.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String[] names = new String[types.size()];
                for (int i = 0; i < types.size(); i++) {
                    names[i] = types.get(i).name;
                }
                Ui.builder(a).setTitle("Tipo de usuario").setItems(names, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        typeIndex[0] = which;
                        Ui.iconText(role, "\uf2bd", "Rol: " + types.get(which).name);
                    }
                }).show();
            }
        });
        Ui.iconText(role, "\uf2bd", "Rol: " + types.get(0).name);
        form.addView(role, top(6));

        final Modal[] holder = new Modal[1];
        TextView save = Ui.button(a, "Guardar usuario", true, 46f);
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String n = UserStore.titleCase(name.getText().toString());
                String p1 = pin.getText().toString();
                String p2 = pin2.getText().toString();
                if (n.isEmpty()) {
                    Ui.toast(a, "Escribe el nombre del usuario");
                    return;
                }
                if (!p1.matches("\\d{6}")) {
                    Ui.toast(a, "El PIN debe tener 6 digitos");
                    return;
                }
                if (!p1.equals(p2)) {
                    Ui.toast(a, "Los PIN no coinciden");
                    return;
                }
                long id = store.createUser(n, p1, types.get(typeIndex[0]).id);
                if (id <= 0) {
                    Ui.toast(a, "No se pudo crear. Ese nombre ya existe.");
                    return;
                }
                if (holder[0] != null) {
                    holder[0].dismiss();
                }
                Ui.toast(a, "Usuario creado");
                refresh();
            }
        });
        form.addView(save, top(16));

        holder[0] = Ui.builder(a).setTitle("Nuevo usuario").setView(form)
                .setNegativeButton("Cancelar", null).create();
        holder[0].show();
    }

    private void openEditUserDialog(final Activity a, final UserStore store, final UserStore.User target) {
        if (!UserStore.allowed(a, "usuarios")) {
            Ui.toast(a, "Tu rol no permite modificar usuarios");
            return;
        }
        final List<UserStore.UserType> types = store.userTypes();
        if (types.isEmpty()) {
            Ui.toast(a, "No hay tipos de usuario");
            return;
        }
        int start = 0;
        for (int i = 0; i < types.size(); i++) {
            if (types.get(i).id == target.typeId) {
                start = i;
                break;
            }
        }
        final int[] typeIndex = {start};
        final boolean[] activeState = {target.active};

        LinearLayout form = Ui.column(a);
        form.setPadding(Ui.dp(a, 4), 0, Ui.dp(a, 4), 0);

        form.addView(Ui.tv(a, "Nombre y Apellidos", 12f, Ui.AMBER, true), top(2));
        final EditText name = Ui.input(a, "Nombre y apellidos del usuario", target.name);
        form.addView(name, top(6));

        form.addView(Ui.tv(a, "Nuevo PIN (dejalo vacio para no cambiar)", 12f, Ui.AMBER, true), top(12));
        final EditText pin = Ui.input(a, "PIN", "");
        pin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pin.setFilters(new InputFilter[]{new InputFilter.LengthFilter(6)});
        form.addView(pin, top(6));

        form.addView(Ui.tv(a, "Repite el nuevo PIN", 12f, Ui.AMBER, true), top(12));
        final EditText pin2 = Ui.input(a, "Repite el PIN", "");
        pin2.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pin2.setFilters(new InputFilter[]{new InputFilter.LengthFilter(6)});
        form.addView(pin2, top(6));

        form.addView(Ui.tv(a, "Tipo de usuario", 12f, Ui.AMBER, true), top(12));
        final TextView role = Ui.button(a, "Rol: " + types.get(start).name, false, 44f);
        role.setGravity(Gravity.CENTER);
        role.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String[] names = new String[types.size()];
                for (int i = 0; i < types.size(); i++) {
                    names[i] = types.get(i).name;
                }
                Ui.builder(a).setTitle("Tipo de usuario").setItems(names, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        typeIndex[0] = which;
                        Ui.iconText(role, "\uf2bd", "Rol: " + types.get(which).name);
                    }
                }).show();
            }
        });
        Ui.iconText(role, "\uf2bd", "Rol: " + types.get(start).name);
        form.addView(role, top(6));

        final TextView activeBtn = Ui.button(a, "Estado: " + (target.active ? "Activo" : "Inactivo"), false, 44f);
        activeBtn.setGravity(Gravity.CENTER);
        activeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activeState[0] = !activeState[0];
                Ui.iconText(activeBtn, activeState[0] ? "\uf205" : "\uf204", "Estado: " + (activeState[0] ? "Activo" : "Inactivo"));
            }
        });
        Ui.iconText(activeBtn, target.active ? "\uf205" : "\uf204", "Estado: " + (target.active ? "Activo" : "Inactivo"));
        form.addView(activeBtn, top(6));

        final Modal[] holder = new Modal[1];
        TextView save = Ui.button(a, "Guardar cambios", true, 46f);
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String n = UserStore.titleCase(name.getText().toString());
                String p1 = pin.getText().toString();
                String p2 = pin2.getText().toString();
                if (n.isEmpty()) {
                    Ui.toast(a, "Escribe el nombre del usuario");
                    return;
                }
                boolean changePin = !p1.isEmpty() || !p2.isEmpty();
                if (changePin) {
                    if (!p1.matches("\\d{6}")) {
                        Ui.toast(a, "El PIN debe tener 6 digitos");
                        return;
                    }
                    if (!p1.equals(p2)) {
                        Ui.toast(a, "Los PIN no coinciden");
                        return;
                    }
                }
                if (target.id == UserStore.currentUserId(a) && !activeState[0]) {
                    Ui.toast(a, "No puedes desactivar tu propio usuario");
                    return;
                }
                final String finalPin = changePin ? p1 : "";
                final UserStore.UserType newType = types.get(typeIndex[0]);
                final boolean newActive = activeState[0];
                if ("administrador".equals(target.typeCode) && !"administrador".equals(newType.code)) {
                    String msg = "Vas a cambiar a \"" + target.name + "\" de Administrador a " + newType.name
                            + ".\n\nSi el usuario cambia de rol podría quedarse sin un administrador activo "
                            + "y nadie podría gestionar usuarios, permisos ni ajustes.";
                    if (isLastAdmin(store, target)) {
                        msg += "\n\n\"" + target.name + "\" es el único administrador activo.";
                    }
                    msg += "\n\n¿Deseas guardar los cambios?";
                    Ui.builder(a).setTitle("Confirmar cambio de rol")
                            .setMessage(msg)
                            .setPositiveButton("Guardar cambios", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface d, int w) {
                                    applyEditedUser(a, store, target, holder, n, finalPin, newType.id, newActive);
                                }
                            })
                            .setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
                    return;
                }
                applyEditedUser(a, store, target, holder, n, finalPin, newType.id, newActive);
            }
        });
        form.addView(save, top(16));

        holder[0] = Ui.builder(a).setTitle("Editar usuario").setView(form)
                .setNegativeButton("Cancelar", null).create();
        holder[0].show();
    }

    private void openPermissionsDialog(final Activity a, final UserStore store, final UserStore.User target) {
        if (!UserStore.allowed(a, "usuarios")) {
            Ui.toast(a, "Tu rol no permite modificar permisos");
            return;
        }
        final boolean[] permState = store.effectivePermissions(target).clone();
        LinearLayout form = Ui.column(a);
        form.setPadding(Ui.dp(a, 4), 0, Ui.dp(a, 4), 0);
        form.addView(Ui.tv(a, "Permisos de " + target.name, 12f, Ui.AMBER, true), top(2));
        boolean isAdmin = "administrador".equals(target.typeCode);
        for (int pi = 0; pi < UserStore.PERM_KEYS.length; pi++) {
            LinearLayout prow = Ui.row(a);
            prow.setGravity(Gravity.CENTER_VERTICAL);
            TextView plabel = Ui.tv(a, UserStore.PERM_LABELS[pi], 13f, Ui.TEXT, false);
            prow.addView(plabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            Switch sw = new Switch(a);
            Ui.styleSwitch(sw);
            sw.setChecked(permState[pi]);
            final int pidx = pi;
            sw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                    permState[pidx] = isChecked;
                }
            });
            sw.setEnabled(!isAdmin);
            prow.addView(sw);
            form.addView(prow, top(4));
        }
        if (isAdmin) {
            for (int pi = 0; pi < UserStore.PERM_KEYS.length; pi++) {
                permState[pi] = true;
            }
        }

        final Modal[] holder = new Modal[1];
        TextView save = Ui.button(a, "Guardar permisos", true, 46f);
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String permsJson = UserStore.permissionsJson(permState);
                boolean ok = store.updateUserPermissions(target.id, permsJson);
                if (!ok) {
                    Ui.toast(a, "No se pudo guardar los permisos");
                    return;
                }
                if (target.id == UserStore.currentUserId(a)) {
                    ((MainActivity) a).updateTabPermissions();
                }
                if (holder[0] != null) {
                    holder[0].dismiss();
                }
                Ui.toast(a, "Permisos actualizados");
                refresh();
            }
        });
        form.addView(save, top(16));

        holder[0] = Ui.builder(a).setTitle("Permisos").setView(form)
                .setNegativeButton("Cancelar", null).create();
        holder[0].show();
    }

    private void applyEditedUser(Activity a, UserStore store, UserStore.User target, Modal[] holder,
                                 String n, String pin, long typeId, boolean active) {
        boolean ok = store.updateUser(target.id, n, pin, typeId, active);
        if (!ok) {
            Ui.toast(a, "No se pudo guardar. Revisa el nombre o el PIN.");
            return;
        }
        if (holder[0] != null) {
            holder[0].dismiss();
        }
        Ui.toast(a, "Usuario actualizado");
        refresh();
    }

    private LinearLayout.LayoutParams top(int dp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = Ui.dp(activity(), dp);
        return p;
    }
}
