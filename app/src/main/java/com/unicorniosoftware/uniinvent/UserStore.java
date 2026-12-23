package com.unicorniosoftware.uniinvent;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Tablas de usuarios y tipos de usuario dentro de uniinvent.db. */
public final class UserStore {
    private static final String DB_NAME = "uniinvent.db";
    private static final String PREFS = "uniinvent_prefs";
    private static final String KEY_CURRENT_USER = "current_user_id";

    private static final String CREATE_USER_TYPES = "CREATE TABLE IF NOT EXISTS user_types (id INTEGER PRIMARY KEY AUTOINCREMENT,code TEXT NOT NULL UNIQUE,name TEXT NOT NULL,description TEXT NOT NULL DEFAULT '',permissions TEXT NOT NULL DEFAULT '{}',created_at TEXT NOT NULL DEFAULT '')";
    private static final String CREATE_USERS = "CREATE TABLE IF NOT EXISTS users_uninvent (id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,pin TEXT NOT NULL,user_type_id INTEGER NOT NULL DEFAULT 1,active INTEGER NOT NULL DEFAULT 1,biometric_enabled INTEGER NOT NULL DEFAULT 1,permissions TEXT NOT NULL DEFAULT '{}',created_at TEXT NOT NULL DEFAULT '',updated_at TEXT NOT NULL DEFAULT '',last_login TEXT NOT NULL DEFAULT '')";

    private static final String[][] DEFAULT_TYPES = {
        {"administrador", "Administrador", "Control total de la aplicacion", "{\"inventario\":true,\"ventas\":true,\"deudas\":true,\"usuarios\":true,\"ajustes\":true,\"reportes\":true}"},
        {"dependiente", "Dependiente", "Atencion al cliente y ventas", "{\"inventario\":false,\"ventas\":true,\"deudas\":true,\"usuarios\":false,\"ajustes\":false,\"reportes\":true}"},
        {"almacenero", "Almacenero", "Control de inventario y almacen", "{\"inventario\":true,\"ventas\":false,\"deudas\":false,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"},
        {"comercial", "Comercial", "Ventas y relacion con clientes", "{\"inventario\":false,\"ventas\":true,\"deudas\":true,\"usuarios\":false,\"ajustes\":false,\"reportes\":true}"},
        {"comprador", "Comprador", "Compras y reposicion de stock", "{\"inventario\":true,\"ventas\":false,\"deudas\":false,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"},
        {"economico", "Economico", "Control economico y reportes", "{\"inventario\":false,\"ventas\":false,\"deudas\":true,\"usuarios\":false,\"ajustes\":false,\"reportes\":true}"}
    };

    public static class UserType {
        public long id;
        public String code = "";
        public String name = "";
        public String description = "";
        public String permissions = "{}";

        @Override
        public String toString() {
            return name;
        }
    }

    public static class User {
        public long id;
        public String name = "";
        public long typeId;
        public String typeCode = "";
        public String typeName = "";
        public boolean active = true;
        public boolean biometricEnabled = true;
        public String createdAt = "";

        public String role() {
            return (typeName == null || typeName.trim().isEmpty()) ? "Sin rol" : typeName;
        }
    }

    private static UserStore instance;
    private final Context context;

    public static synchronized UserStore get(Context context) {
        if (instance == null) {
            instance = new UserStore(context.getApplicationContext());
        }
        return instance;
    }

    private UserStore(Context context) {
        this.context = context;
    }

    private SQLiteDatabase open() {
        SQLiteDatabase db = context.openOrCreateDatabase(DB_NAME, Context.MODE_PRIVATE, null);
        db.execSQL(CREATE_USER_TYPES);
        db.execSQL(CREATE_USERS);
        seedTypes(db);
        return db;
    }

    private void seedTypes(SQLiteDatabase db) {
        String now = now();
        for (String[] t : DEFAULT_TYPES) {
            ContentValues v = new ContentValues();
            v.put("code", t[0]);
            v.put("name", t[1]);
            v.put("description", t[2]);
            v.put("permissions", t[3]);
            v.put("created_at", now);
            try {
                db.insertWithOnConflict("user_types", null, v, SQLiteDatabase.CONFLICT_IGNORE);
            } catch (Exception ignored) {
            }
        }
    }

    public List<UserType> userTypes() {
        List<UserType> list = new ArrayList<>();
        SQLiteDatabase db = open();
        try {
            Cursor c = db.rawQuery("SELECT id, code, name, description, permissions FROM user_types ORDER BY id ASC", null);
            while (c.moveToNext()) {
                UserType t = new UserType();
                t.id = c.getLong(0);
                t.code = c.getString(1);
                t.name = c.getString(2);
                t.description = c.getString(3);
                t.permissions = c.getString(4);
                list.add(t);
            }
            c.close();
        } finally {
            db.close();
        }
        return list;
    }

    public UserType userTypeByCode(String code) {
        if (code == null) return null;
        SQLiteDatabase db = open();
        try {
            Cursor c = db.rawQuery("SELECT id, code, name, description, permissions FROM user_types WHERE code = ?", new String[]{code});
            try {
                if (c.moveToFirst()) {
                    UserType t = new UserType();
                    t.id = c.getLong(0);
                    t.code = c.getString(1);
                    t.name = c.getString(2);
                    t.description = c.getString(3);
                    t.permissions = c.getString(4);
                    return t;
                }
                return null;
            } finally {
                c.close();
            }
        } finally {
            db.close();
        }
    }

    public List<User> users() {
        List<User> list = new ArrayList<>();
        SQLiteDatabase db = open();
        try {
            Cursor c = db.rawQuery("SELECT u.id, u.name, u.user_type_id, IFNULL(t.code,''), IFNULL(t.name,''), u.active, u.biometric_enabled, IFNULL(u.created_at,'') FROM users_uninvent u LEFT JOIN user_types t ON t.id = u.user_type_id ORDER BY u.name COLLATE NOCASE ASC", null);
            while (c.moveToNext()) {
                list.add(readUser(c));
            }
            c.close();
        } finally {
            db.close();
        }
        return list;
    }

    public User user(long id) {
        if (id <= 0) return null;
        SQLiteDatabase db = open();
        try {
            Cursor c = db.rawQuery("SELECT u.id, u.name, u.user_type_id, IFNULL(t.code,''), IFNULL(t.name,''), u.active, u.biometric_enabled, IFNULL(u.created_at,'') FROM users_uninvent u LEFT JOIN user_types t ON t.id = u.user_type_id WHERE u.id = ?", new String[]{String.valueOf(id)});
            try {
                return c.moveToFirst() ? readUser(c) : null;
            } finally {
                c.close();
            }
        } finally {
            db.close();
        }
    }

    private User readUser(Cursor c) {
        User u = new User();
        u.id = c.getLong(0);
        u.name = c.getString(1);
        u.typeId = c.getLong(2);
        u.typeCode = c.getString(3);
        u.typeName = c.getString(4);
        u.active = c.getInt(5) != 0;
        u.biometricEnabled = c.getInt(6) != 0;
        u.createdAt = c.getString(7);
        return u;
    }

    public int userCount() {
        SQLiteDatabase db = open();
        try {
            Cursor c = db.rawQuery("SELECT COUNT(*) FROM users_uninvent", null);
            try {
                return c.moveToFirst() ? c.getInt(0) : 0;
            } finally {
                c.close();
            }
        } finally {
            db.close();
        }
    }

    public boolean nameExists(String name, long excludeId) {
        if (name == null || name.trim().isEmpty()) return false;
        SQLiteDatabase db = open();
        try {
            Cursor c = db.rawQuery("SELECT COUNT(*) FROM users_uninvent WHERE LOWER(TRIM(name)) = LOWER(?) AND id != ?", new String[]{name.trim(), String.valueOf(excludeId)});
            try {
                return c.moveToFirst() && c.getInt(0) > 0;
            } finally {
                c.close();
            }
        } finally {
            db.close();
        }
    }

    public long createUser(String name, String pin, String typeCode) {
        UserType type = userTypeByCode(typeCode);
        if (type == null) return -1;
        return createUser(name, pin, type.id);
    }

    public long createUser(String name, String pin, long typeId) {
        if (name == null || name.trim().isEmpty()) return -1;
        if (pin == null || !pin.matches("\\d{4}")) return -1;
        if (typeId <= 0) return -1;
        String clean = name.trim();
        if (nameExists(clean, 0)) return -1;
        SQLiteDatabase db = open();
        try {
            String now = now();
            ContentValues v = new ContentValues();
            v.put("name", clean);
            v.put("pin", hashPin(pin));
            v.put("user_type_id", typeId);
            v.put("active", 1);
            v.put("biometric_enabled", 1);
            v.put("permissions", "{}");
            v.put("created_at", now);
            v.put("updated_at", now);
            v.put("last_login", "");
            return db.insert("users_uninvent", null, v);
        } finally {
            db.close();
        }
    }

    public User login(long userId, String pin) {
        if (userId <= 0 || pin == null || !pin.matches("\\d{4}")) return null;
        SQLiteDatabase db = open();
        boolean ok = false;
        try {
            Cursor c = db.rawQuery("SELECT pin, active FROM users_uninvent WHERE id = ?", new String[]{String.valueOf(userId)});
            try {
                if (c.moveToFirst()) {
                    ok = c.getInt(1) != 0 && hashPin(pin).equals(c.getString(0));
                }
            } finally {
                c.close();
            }
        } finally {
            db.close();
        }
        return ok ? user(userId) : null;
    }

    public void touchLogin(long userId) {
        if (userId <= 0) return;
        SQLiteDatabase db = open();
        try {
            ContentValues v = new ContentValues();
            v.put("last_login", now());
            db.update("users_uninvent", v, "id=?", new String[]{String.valueOf(userId)});
        } finally {
            db.close();
        }
    }

    private static String hashPin(String pin) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] data = md.digest((pin + "|uninvent").getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : data) {
                sb.append(String.format(Locale.US, "%02x", b & 0xff));
            }
            return sb.toString();
        } catch (Exception e) {
            return pin;
        }
    }

    public static long currentUserId(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(KEY_CURRENT_USER, 0L);
    }

    public static void setCurrentUser(Context context, long userId) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putLong(KEY_CURRENT_USER, userId).apply();
    }

    public static void logout(Context context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY_CURRENT_USER).apply();
    }

    public static User currentUser(Context context) {
        long id = currentUserId(context);
        if (id <= 0) return null;
        return get(context).user(id);
    }

    private static String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
    }
}
