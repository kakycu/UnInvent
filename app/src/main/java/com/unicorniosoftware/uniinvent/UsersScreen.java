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
import java.util.List;

/** Tab Usuarios: lista los usuarios creados y permite agregar y editar usuarios. */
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
        List<UserStore.User> users = store.users();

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

        if (canManage) {
            TextView add = Ui.button(a, "+ Nuevo usuario", true, 46f);
            add.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openNewUserDialog(a, store);
                }
            });
            col.addView(add, top(12));
        } else {
            LinearLayout notice = Ui.card(a);
            notice.addView(Ui.tv(a, "Tu rol no permite crear ni modificar usuarios.", 13f, Ui.AMBER, true));
            col.addView(notice, top(12));
        }

        col.addView(Ui.section(a, "Usuarios creados"), top(22));
        LinearLayout listCard = Ui.card(a);
        if (users.isEmpty()) {
            listCard.addView(Ui.tv(a, "No hay usuarios creados.", 13f, Ui.DIM, false));
        } else {
            for (int i = 0; i < users.size(); i++) {
                final UserStore.User u = users.get(i);
                if (i > 0) {
                    View div = Ui.divider(a);
                    LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, Ui.dp(a, 1));
                    dlp.topMargin = Ui.dp(a, 9);
                    dlp.bottomMargin = Ui.dp(a, 9);
                    listCard.addView(div, dlp);
                }
                LinearLayout row = Ui.row(a);
                row.addView(Ui.faIcon(a, "\uf007", Ui.ACCENT, 20f));
                LinearLayout texts = Ui.column(a);
                texts.setPadding(Ui.dp(a, 10), 0, 0, 0);
                texts.addView(Ui.tv(a, u.name, 14f, Ui.TEXT, true));
                texts.addView(Ui.tv(a, u.role(), 11.5f, Ui.DIM, false), top(2));
                row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                if (current != null && current.id == u.id) {
                    row.addView(Ui.pill(a, "Actual", Ui.GREEN));
                }
                if (canManage) {
                    TextView edit = Ui.faIcon(a, "\uf044", Ui.ACCENT, 16f);
                    edit.setContentDescription("editar_usuario_" + u.id);
                    edit.setGravity(Gravity.CENTER);
                    edit.setClickable(true);
                    edit.setFocusable(true);
                    edit.setPadding(Ui.dp(a, 9), Ui.dp(a, 9), Ui.dp(a, 9), Ui.dp(a, 9));
                    edit.setBackground(Ui.ripple(a, Ui.CARD2, 10f, 587202559));
                    edit.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            openEditUserDialog(a, store, u);
                        }
                    });
                    LinearLayout.LayoutParams editLp = new LinearLayout.LayoutParams(Ui.dp(a, 38), Ui.dp(a, 38));
                    editLp.leftMargin = Ui.dp(a, 6);
                    row.addView(edit, editLp);
                }
                listCard.addView(row);
            }
        }
        col.addView(listCard, top(8));

        scroll.addView(col);
        addView(scroll, new LinearLayout.LayoutParams(-1, -1));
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

        form.addView(Ui.tv(a, "Nombre", 12f, Ui.AMBER, true), top(2));
        final EditText name = Ui.input(a, "Nombre del usuario", "");
        form.addView(name, top(6));

        form.addView(Ui.tv(a, "PIN (4 digitos)", 12f, Ui.AMBER, true), top(12));
        final EditText pin = Ui.input(a, "PIN", "");
        pin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pin.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
        form.addView(pin, top(6));

        form.addView(Ui.tv(a, "Repite el PIN", 12f, Ui.AMBER, true), top(12));
        final EditText pin2 = Ui.input(a, "Repite el PIN", "");
        pin2.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pin2.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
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
                String n = name.getText().toString().trim();
                String p1 = pin.getText().toString();
                String p2 = pin2.getText().toString();
                if (n.isEmpty()) {
                    Ui.toast(a, "Escribe el nombre del usuario");
                    return;
                }
                if (!p1.matches("\\d{4}")) {
                    Ui.toast(a, "El PIN debe tener 4 digitos");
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

        form.addView(Ui.tv(a, "Nombre", 12f, Ui.AMBER, true), top(2));
        final EditText name = Ui.input(a, "Nombre del usuario", target.name);
        form.addView(name, top(6));

        form.addView(Ui.tv(a, "Nuevo PIN (dejalo vacio para no cambiar)", 12f, Ui.AMBER, true), top(12));
        final EditText pin = Ui.input(a, "PIN", "");
        pin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pin.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
        form.addView(pin, top(6));

        form.addView(Ui.tv(a, "Repite el nuevo PIN", 12f, Ui.AMBER, true), top(12));
        final EditText pin2 = Ui.input(a, "Repite el PIN", "");
        pin2.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pin2.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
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
                Ui.iconText(activeBtn, "\uf2bd", "Estado: " + (activeState[0] ? "Activo" : "Inactivo"));
            }
        });
        Ui.iconText(activeBtn, "\uf2bd", "Estado: " + (target.active ? "Activo" : "Inactivo"));
        form.addView(activeBtn, top(6));

        final Modal[] holder = new Modal[1];
        TextView save = Ui.button(a, "Guardar cambios", true, 46f);
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String n = name.getText().toString().trim();
                String p1 = pin.getText().toString();
                String p2 = pin2.getText().toString();
                if (n.isEmpty()) {
                    Ui.toast(a, "Escribe el nombre del usuario");
                    return;
                }
                boolean changePin = !p1.isEmpty() || !p2.isEmpty();
                if (changePin) {
                    if (!p1.matches("\\d{4}")) {
                        Ui.toast(a, "El PIN debe tener 4 digitos");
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
                boolean ok = store.updateUser(target.id, n, changePin ? p1 : "", types.get(typeIndex[0]).id, activeState[0]);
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
        });
        form.addView(save, top(16));

        holder[0] = Ui.builder(a).setTitle("Editar usuario").setView(form)
                .setNegativeButton("Cancelar", null).create();
        holder[0].show();
    }

    private LinearLayout.LayoutParams top(int dp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = Ui.dp(activity(), dp);
        return p;
    }
}
