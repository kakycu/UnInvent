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

            TextView addUser = Ui.faIcon(a, "\uf067", Ui.ACCENT, 18f);

            addUser.setContentDescription("agregar_usuario");

            addUser.setGravity(Gravity.CENTER);

            addUser.setClickable(true);

            addUser.setFocusable(true);

            addUser.setPadding(Ui.dp(a, 9), Ui.dp(a, 9), Ui.dp(a, 9), Ui.dp(a, 9));

            addUser.setBackground(Ui.ripple(a, Ui.CARD2, 10f, 587202559));

            addUser.setOnClickListener(new View.OnClickListener() {

                @Override

                public void onClick(View v) {

                    openNewUserDialog(a, store);

                }

            });

            LinearLayout.LayoutParams addUserLp = new LinearLayout.LayoutParams(Ui.dp(a, 40), Ui.dp(a, 40));

            addUserLp.leftMargin = Ui.dp(a, 8);

            row.addView(addUser, addUserLp);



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

            add.setBackground(Ui.ripple(a, Ui.ACCENT, 14f, 1157627903));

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



        // Card de cargos personalizados

        LinearLayout rolesCard = Ui.card(a);

        rolesCard.setPadding(Ui.dp(a, 18), Ui.dp(a, 18), Ui.dp(a, 18), Ui.dp(a, 18));

        LinearLayout rolesHead = Ui.row(a);

        rolesHead.setGravity(Gravity.CENTER_VERTICAL);

        rolesHead.addView(Ui.faIcon(a, "\uf02b", Ui.DIM, 22f));

        TextView rolesTitle = Ui.tv(a, "Cargos personalizados", 23f, Ui.TEXT, true);

        LinearLayout.LayoutParams rtlp = new LinearLayout.LayoutParams(-2, -2);

        rtlp.leftMargin = Ui.dp(a, 10);

        rolesHead.addView(rolesTitle, rtlp);

        rolesCard.addView(rolesHead);



        TextView rolesSub = Ui.tv(a, "Crea los cargos que necesite tu negocio. Sirven de plantilla al crear usuarios.", 13.5f, Ui.DIM, false);

        rolesSub.setLineSpacing(Ui.dp(a, 2), 1.1f);

        LinearLayout.LayoutParams rslp = new LinearLayout.LayoutParams(-1, -2);

        rslp.topMargin = Ui.dp(a, 10);

        rolesCard.addView(rolesSub, rslp);



        List<UserStore.UserType> customRoles = new java.util.ArrayList<UserStore.UserType>();

        for (UserStore.UserType t : store.userTypes()) {

            if (t.code != null && t.code.startsWith("custom_")) {

                customRoles.add(t);

            }

        }



        if (customRoles.isEmpty()) {

            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(-1, -2);

            elp.topMargin = Ui.dp(a, 16);

            rolesCard.addView(Ui.tv(a, "No hay cargos personalizados. Usa \"+ Nuevo cargo\".", 13f, Ui.DIM, false), elp);

        } else {

            for (int i = 0; i < customRoles.size(); i++) {

                final UserStore.UserType rt = customRoles.get(i);

                LinearLayout row = Ui.row(a);

                row.setGravity(Gravity.CENTER_VERTICAL);

                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);

                rlp.topMargin = Ui.dp(a, 14);

                LinearLayout texts = Ui.column(a);

                texts.addView(Ui.tv(a, rt.name, 16f, Ui.TEXT, true));

                if (rt.description != null && !rt.description.trim().isEmpty()) {

                    texts.addView(Ui.tv(a, rt.description, 12f, Ui.DIM, false), top(2));

                }

                row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                if (canManage) {

                    TextView edit = actionIcon(a, "", Ui.AMBER, "editar_cargo_" + rt.id);

                    edit.setOnClickListener(new View.OnClickListener() {

                        @Override

                        public void onClick(View v) {

                            openRoleDialog(a, store, rt);

                        }

                    });

                    LinearLayout.LayoutParams editLp = new LinearLayout.LayoutParams(Ui.dp(a, 44), Ui.dp(a, 44));

                    editLp.leftMargin = Ui.dp(a, 8);

                    row.addView(edit, editLp);



                    TextView del = actionIcon(a, "", Ui.TEXT, "eliminar_cargo_" + rt.id);

                    del.setOnClickListener(new View.OnClickListener() {

                        @Override

                        public void onClick(View v) {

                            confirmDeleteRole(a, store, rt);

                        }

                    });

                    LinearLayout.LayoutParams delLp = new LinearLayout.LayoutParams(Ui.dp(a, 44), Ui.dp(a, 44));

                    delLp.leftMargin = Ui.dp(a, 8);

                    row.addView(del, delLp);

                }

                rolesCard.addView(row, rlp);

            }

        }



        if (canManage) {

            TextView addRole = Ui.button(a, "+ Nuevo cargo", true, 50f);

            addRole.setBackground(Ui.ripple(a, Ui.ACCENT, 14f, 1157627903));

            addRole.setOnClickListener(new View.OnClickListener() {

                @Override

                public void onClick(View v) {

                    openRoleDialog(a, store, null);

                }

            });

            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(-1, -2);

            alp.topMargin = Ui.dp(a, 20);

            rolesCard.addView(addRole, alp);

        }

        col.addView(rolesCard, top(14));



        scroll.addView(col);

        addView(scroll, new LinearLayout.LayoutParams(-1, -1));

    }



    private void openRoleDialog(final Activity a, final UserStore store, final UserStore.UserType existing) {

        if (!UserStore.allowed(a, "usuarios")) {

            UserStore.User current = UserStore.currentUser(a);

            String role = current == null ? "tu rol" : current.role();

            Ui.builder(a).setTitle("Acceso restringido")

                    .setMessage("Tu rol (" + role + ") no tiene permiso para crear cargos. Pide al administrador que active el permiso \"usuarios\".")

                    .setPositiveButton("Entendido", null).show();

            return;

        }

        LinearLayout form = Ui.column(a);

        form.setPadding(Ui.dp(a, 4), 0, Ui.dp(a, 4), 0);



        form.addView(Ui.tv(a, "Nombre del cargo", 12f, Ui.AMBER, true), top(2));

        final EditText name = Ui.input(a, "Nombre del cargo", "");

        if (existing != null) name.setText(existing.name);

        form.addView(name, top(6));



        form.addView(Ui.tv(a, "Descripcion (opcional)", 12f, Ui.AMBER, true), top(12));

        final EditText desc = Ui.input(a, "Descripcion", "");

        if (existing != null) desc.setText(existing.description);

        form.addView(desc, top(6));



        form.addView(Ui.tv(a, "Permisos", 12f, Ui.AMBER, true), top(12));

        final boolean[] existingPerms = (existing == null) ? null : store.typePermissions(existing);

        final java.util.List<android.widget.CheckBox> checks = new java.util.ArrayList<android.widget.CheckBox>();

        for (int i = 0; i < UserStore.PERM_KEYS.length; i++) {

            LinearLayout permRow = new LinearLayout(a);

            permRow.setOrientation(LinearLayout.HORIZONTAL);

            permRow.setGravity(Gravity.CENTER_VERTICAL);

            permRow.setPadding(0, Ui.dp(a, 4), 0, 0);

            TextView permIcon = Ui.faIcon(a, UserStore.PERM_ICONS[i], Ui.ACCENT, 16f);

            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(Ui.dp(a, 28), Ui.dp(a, 28));

            iconLp.rightMargin = Ui.dp(a, 8);

            permRow.addView(permIcon, iconLp);

            android.widget.CheckBox cb = new android.widget.CheckBox(a);

            cb.setText(UserStore.PERM_LABELS[i]);

            cb.setTextColor(Ui.TEXT);

            cb.setChecked(existingPerms != null && i < existingPerms.length && existingPerms[i]);

            checks.add(cb);

            permRow.addView(cb, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            form.addView(permRow, top(0));

        }



        final Modal[] holder = new Modal[1];

        TextView save = Ui.button(a, (existing == null ? "Guardar cargo" : "Guardar cambios"), true, 46f);

        save.setOnClickListener(new View.OnClickListener() {

            @Override

            public void onClick(View v) {

                String n = name.getText().toString().trim();

                if (n.isEmpty()) {

                    Ui.toast(a, "Escribe el nombre del cargo");

                    return;

                }

                org.json.JSONObject o = new org.json.JSONObject();

                try {

                    for (int i = 0; i < UserStore.PERM_KEYS.length; i++) {

                        o.put(UserStore.PERM_KEYS[i], checks.get(i).isChecked());

                    }

                } catch (Exception ignored) {

                }

                if (existing == null) {

                    long id = store.createUserType(n, desc.getText().toString(), o.toString());

                    if (id <= 0) {

                        Ui.toast(a, "No se pudo crear el cargo");

                        return;

                    }

                } else {

                    boolean ok = store.updateUserType(existing.id, n, desc.getText().toString(), o.toString());

                    if (!ok) {

                        Ui.toast(a, "No se pudo actualizar el cargo");

                        return;

                    }

                }

                if (holder[0] != null) {

                    holder[0].dismiss();

                }

                Ui.toast(a, (existing == null ? "Cargo creado" : "Cargo actualizado"));

                refresh();

            }

        });

        form.addView(save, top(16));



        holder[0] = Ui.builder(a).setTitle((existing == null ? "Nuevo cargo" : "Editar cargo")).setView(form)

                .setNegativeButton("Cancelar", null).create();

        holder[0].show();

    }



        private void confirmDeleteRole(final Activity a, final UserStore store, final UserStore.UserType t) {
        final long currentId = UserStore.currentUserId(a);
        final UserStore.User currentUser = (currentId > 0) ? store.user(currentId) : null;
        final boolean affected = currentUser != null && currentUser.typeId == t.id;
        Ui.builder(a).setTitle("Eliminar cargo")
                .setMessage("¿Seguro que deseas eliminar el cargo \"" + t.name + "\"?")
                .setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        store.deleteUserType(t.id);
                        if (affected) {
                            ((MainActivity) a).updateTabPermissions();
                        }
                        Ui.toast(a, "Cargo eliminado");
                        refresh();
                    }
                })
                .setNegativeButton("Cancelar", null).show();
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

        String[] roleNames = new String[types.size()];

        for (int i = 0; i < types.size(); i++) {

            roleNames[i] = types.get(i).name;

        }

        EditUserModal.show(a, target.name, roleNames, start, target.active,

                new EditUserModal.OnSaveListener() {

                    @Override

                    public void onSave(final EditUserModal modal, String rawName, String p1, String p2,

                                       int roleIdx, boolean active) {

                        final String n = UserStore.titleCase(rawName);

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

                        if (target.id == UserStore.currentUserId(a) && !active) {

                            Ui.toast(a, "No puedes desactivar tu propio usuario");

                            return;

                        }

                        final String finalPin = changePin ? p1 : "";

                        final UserStore.UserType newType = types.get(roleIdx);

                        final boolean newActive = active;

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

                                            applyEditedUser(a, store, target, modal, n, finalPin, newType.id, newActive);

                                        }

                                    })

                                    .setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();

                            return;

                        }

                        applyEditedUser(a, store, target, modal, n, finalPin, newType.id, newActive);

                    }

                });

    }



    private void openPermissionsDialog(final Activity a, final UserStore store, final UserStore.User target) {

        if (!UserStore.allowed(a, "usuarios")) {

            Ui.toast(a, "Tu rol no permite modificar permisos");

            return;

        }

        boolean hasOverride = target.permissions != null && !target.permissions.trim().isEmpty()

                && !target.permissions.trim().equals("{}");

        final boolean[] permState;

        if (hasOverride) {

            permState = store.effectivePermissions(target).clone();

        } else {

            UserStore.UserType t = null;

            for (UserStore.UserType ut : store.userTypes()) {

                if (ut.id == target.typeId) { t = ut; break; }

            }

            permState = (t == null) ? store.effectivePermissions(target).clone() : store.typePermissions(t).clone();

        }

        final boolean isAdmin = "administrador".equals(target.typeCode);

        if (isAdmin) {

            for (int pi = 0; pi < UserStore.PERM_KEYS.length; pi++) {

                permState[pi] = true;

            }

        }

        PermissionsModal.show(a, target.name, permState, isAdmin, new PermissionsModal.OnSaveListener() {

            @Override

            public void onSave(PermissionsModal modal, boolean[] state) {

                String permsJson = UserStore.permissionsJson(state);

                boolean ok = store.updateUserPermissions(target.id, permsJson);

                if (!ok) {

                    Ui.toast(a, "No se pudo guardar los permisos");

                    return;

                }

                if (target.id == UserStore.currentUserId(a)) {

                    ((MainActivity) a).updateTabPermissions();

                }

                modal.dismiss();

                Ui.toast(a, "Permisos actualizados");

                refresh();

            }

        });

    }



    private void applyEditedUser(Activity a, UserStore store, UserStore.User target, final EditUserModal modal,

                                 String n, String pin, long typeId, boolean active) {

        // Al cambiar de rol, se limpian los permisos propios (override) para que se usen los del nuevo cargo.

        String permsToSave = (typeId != target.typeId) ? "{}" : null;

        boolean ok = store.updateUser(target.id, n, pin, typeId, active, permsToSave);

        if (!ok) {

            Ui.toast(a, "No se pudo guardar. Revisa el nombre o el PIN.");

            return;

        }

                if (modal != null) {
            modal.dismiss();
        }
        if (target.id == UserStore.currentUserId(a)) {
            ((MainActivity) a).updateTabPermissions();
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

