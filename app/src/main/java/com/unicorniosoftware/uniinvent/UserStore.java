package com.unicorniosoftware.uniinvent;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Tablas de usuarios y tipos de usuario dentro de uniinvent.db. */
public final class UserStore {
    private static final String DB_NAME = "uniinvent.db";
    private static final String PREFS = "uniinvent_prefs";
    private static final String KEY_CURRENT_USER = "current_user_id";
    private static final int PIN_ITERATIONS = 4096;
    private static final int SALT_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    private static final String CREATE_USER_TYPES = "CREATE TABLE IF NOT EXISTS user_types (id INTEGER PRIMARY KEY AUTOINCREMENT,code TEXT NOT NULL UNIQUE,name TEXT NOT NULL,description TEXT NOT NULL DEFAULT '',permissions TEXT NOT NULL DEFAULT '{}',created_at TEXT NOT NULL DEFAULT '')";
    private static final String CREATE_USERS = "CREATE TABLE IF NOT EXISTS users_uninvent (id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,pin TEXT NOT NULL,pin_salt TEXT NOT NULL DEFAULT '',user_type_id INTEGER NOT NULL DEFAULT 1,active INTEGER NOT NULL DEFAULT 1,biometric_enabled INTEGER NOT NULL DEFAULT 1,permissions TEXT NOT NULL DEFAULT '{}',created_at TEXT NOT NULL DEFAULT '',updated_at TEXT NOT NULL DEFAULT '',last_login TEXT NOT NULL DEFAULT '')";

    private static final String[][] DEFAULT_TYPES = {
        {"administrador", "Administrador", "Control total de la aplicacion", "{\"inventario\":true,\"ventas\":true,\"caja\":true,\"deudas\":true,\"usuarios\":true,\"ajustes\":true,\"reportes\":true}"},
        {"dependiente", "Dependiente", "Atencion al cliente y ventas", "{\"inventario\":false,\"ventas\":true,\"caja\":true,\"deudas\":true,\"usuarios\":false,\"ajustes\":false,\"reportes\":true}"},
        {"almacenero", "Almacenero", "Control de inventario y almacen", "{\"inventario\":true,\"ventas\":false,\"caja\":false,\"deudas\":false,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"},
        {"comercial", "Comercial", "Ventas y relacion con clientes", "{\"inventario\":true,\"ventas\":false,\"caja\":false,\"deudas\":false,\"usuarios\":false,\"ajustes\":false,\"reportes\":true}"},
        {"comprador", "Comprador", "Compras y reposicion de stock", "{\"inventario\":true,\"ventas\":false,\"caja\":false,\"deudas\":false,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"},
        {"economico", "Economico", "Control economico y reportes", "{\"inventario\":false,\"ventas\":false,\"caja\":false,\"deudas\":true,\"usuarios\":false,\"ajustes\":false,\"reportes\":true}"}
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

    public static final String[] PERM_KEYS = {"inventario", "ventas", "caja", "deudas", "usuarios", "ajustes", "reportes"};
    public static final String[] PERM_LABELS = {"Inventario", "Ventas", "Caja", "Deudas", "Usuarios", "Ajustes", "Reportes"};
    public static final String[] PERM_ICONS = {"\uf468", "\uf07a", "\uf788", "\uf571", "\uf0c0", "\uf1de", "\uf200"};

    public static class User {
        public long id;
        public String name = "";
        public long typeId;
        public String typeCode = "";
        public String typeName = "";
        public boolean active = true;
        public boolean biometricEnabled = true;
        public String createdAt = "";
        public String permissions = "{}";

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
        ensureColumn(db, "users_uninvent", "pin_salt", "TEXT NOT NULL DEFAULT ''");
        seedDefaultTypes(db);
        migratePermissions(db);
        return db;
    }

    private void ensureColumn(SQLiteDatabase db, String table, String column, String definition) {
        boolean found = false;
        Cursor c = db.rawQuery("PRAGMA table_info(" + table + ")", null);
        try {
            while (c.moveToNext()) {
                if (column.equalsIgnoreCase(c.getString(1))) {
                    found = true;
                    break;
                }
            }
        } finally {
            c.close();
        }
        if (!found) {
            try {
                db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
            } catch (Exception ignored) {
            }
        }
    }

    /** Re-inserta los tipos de usuario por defecto que falten (CONFLICT_IGNORE por código único). */
    public static void seedDefaultTypes(SQLiteDatabase db) {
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
            try {
                ContentValues up = new ContentValues();
                up.put("permissions", t[3]);
                db.update("user_types", up, "code = ?", new String[]{t[0]});
            } catch (Exception ignored) {
            }
        }
    }

    private void migratePermissions(SQLiteDatabase db) {
        try {
            Cursor c = db.rawQuery("SELECT id, permissions FROM user_types", null);
            List<Long> ids = new ArrayList<Long>();
            List<String> perms = new ArrayList<String>();
            while (c.moveToNext()) {
                ids.add(Long.valueOf(c.getLong(0)));
                perms.add(c.getString(1));
            }
            c.close();
            for (int i = 0; i < ids.size(); i++) {
                try {
                    String raw = perms.get(i);
                    org.json.JSONObject o = new org.json.JSONObject(raw == null ? "{}" : raw);
                    if (!o.has("caja")) {
                        o.put("caja", o.optBoolean("ventas", false));
                    }
                    if (!o.has("reportes")) {
                        o.put("reportes", false);
                    }
                    ContentValues v = new ContentValues();
                    v.put("permissions", o.toString());
                    db.update("user_types", v, "id=?", new String[]{String.valueOf(ids.get(i))});
                } catch (Exception ignored) {
                }
            }
            Cursor c2 = db.rawQuery("SELECT id, permissions FROM users_uninvent", null);
            ids.clear();
            perms.clear();
            while (c2.moveToNext()) {
                ids.add(Long.valueOf(c2.getLong(0)));
                perms.add(c2.getString(1));
            }
            c2.close();
            for (int i = 0; i < ids.size(); i++) {
                try {
                    String raw = perms.get(i);
                    org.json.JSONObject o = new org.json.JSONObject(raw == null ? "{}" : raw);
                    if (!o.has("caja")) {
                        o.put("caja", o.optBoolean("ventas", false));
                    }
                    if (!o.has("reportes")) {
                        o.put("reportes", false);
                    }
                    ContentValues v = new ContentValues();
                    v.put("permissions", o.toString());
                    db.update("users_uninvent", v, "id=?", new String[]{String.valueOf(ids.get(i))});
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }
    }

    public long createUserType(String name, String description, String permissionsJson) {
        if (name == null || name.trim().isEmpty()) return -1;
        SQLiteDatabase db = open();
        try {
            ContentValues v = new ContentValues();
            v.put("code", "custom_" + System.currentTimeMillis());
            v.put("name", name.trim());
            v.put("description", description == null ? "" : description.trim());
            v.put("permissions", permissionsJson == null ? "{}" : permissionsJson);
            v.put("created_at", now());
            long id = db.insert("user_types", null, v);
            return id;
        } finally {
            db.close();
        }
    }

    public boolean deleteUserType(long id) {
        SQLiteDatabase db = open();
        try {
            db.beginTransaction();
            long depId = -1;
            Cursor c = db.rawQuery("SELECT id FROM user_types WHERE code = 'dependiente' LIMIT 1", null);
            try {
                if (c.moveToFirst()) depId = c.getLong(0);
            } finally {
                c.close();
            }
            if (depId > 0) {
                ContentValues v = new ContentValues();
                v.put("user_type_id", depId);
                v.put("permissions", "{}");
                v.put("updated_at", now());
                db.update("users_uninvent", v, "user_type_id = ?", new String[]{String.valueOf(id)});
            }
            int rows = db.delete("user_types", "id = ?", new String[]{String.valueOf(id)});
            db.setTransactionSuccessful();
            return rows > 0;
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    public boolean updateUserType(long id, String name, String description, String permissionsJson) {
        if (id <= 0 || name == null || name.trim().isEmpty()) return false;
        SQLiteDatabase db = open();
        try {
            ContentValues v = new ContentValues();
            v.put("name", name.trim());
            v.put("description", description == null ? "" : description.trim());
            if (permissionsJson != null && !permissionsJson.trim().isEmpty()) {
                v.put("permissions", permissionsJson.trim());
            }
            return db.update("user_types", v, "id=?", new String[]{String.valueOf(id)}) > 0;
        } finally {
            db.close();
        }
    }

    public List<UserType> userTypes() {
        List<UserType> list = new ArrayList<>();
        SQLiteDatabase db = open();
        try {
            Cursor c = db.rawQuery("SELECT id, code, name, description, permissions FROM user_types ORDER BY id ASC", null);
            while (c.moveToNext()) {
                list.add(readType(c));
            }
            c.close();
        } finally {
            db.close();
        }
        return list;
    }

    private UserType readType(Cursor c) {
        UserType t = new UserType();
        t.id = c.getLong(0);
        t.code = c.getString(1);
        t.name = c.getString(2);
        t.description = c.getString(3);
        t.permissions = c.getString(4);
        return t;
    }

    public UserType userTypeByCode(String code) {
        if (code == null) return null;
        SQLiteDatabase db = open();
        try {
            Cursor c = db.rawQuery("SELECT id, code, name, description, permissions FROM user_types WHERE code = ?", new String[]{code});
            try {
                return c.moveToFirst() ? readType(c) : null;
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
            Cursor c = db.rawQuery("SELECT u.id, u.name, u.user_type_id, IFNULL(t.code,''), IFNULL(t.name,''), u.active, u.biometric_enabled, IFNULL(u.created_at,''), IFNULL(u.permissions,'{}') FROM users_uninvent u LEFT JOIN user_types t ON t.id = u.user_type_id ORDER BY u.name COLLATE NOCASE ASC", null);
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
            Cursor c = db.rawQuery("SELECT u.id, u.name, u.user_type_id, IFNULL(t.code,''), IFNULL(t.name,''), u.active, u.biometric_enabled, IFNULL(u.created_at,''), IFNULL(u.permissions,'{}') FROM users_uninvent u LEFT JOIN user_types t ON t.id = u.user_type_id WHERE u.id = ?", new String[]{String.valueOf(id)});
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
        u.permissions = c.getString(8);
        if (u.permissions == null) u.permissions = "{}";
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

    /** Guarda los nombres con la primera letra de cada palabra en mayúscula. */
    public static String titleCase(String name) {
        if (name == null) return "";
        String clean = name.trim().replaceAll("\\s+", " ");
        StringBuilder sb = new StringBuilder(clean.length());
        boolean upper = true;
        for (int i = 0; i < clean.length(); i++) {
            char c = clean.charAt(i);
            if (Character.isLetter(c)) {
                sb.append(upper ? Character.toUpperCase(c) : Character.toLowerCase(c));
                upper = false;
            } else {
                sb.append(c);
                upper = !Character.isLetterOrDigit(c);
            }
        }
        return sb.toString();
    }

    public long createUser(String name, String pin, String typeCode) {
        return createUser(name, pin, typeCode, null);
    }

    public long createUser(String name, String pin, String typeCode, String permissionsJson) {
        UserType type = userTypeByCode(typeCode);
        if (type == null) return -1;
        return createUser(name, pin, type.id, permissionsJson);
    }

    public long createUser(String name, String pin, long typeId) {
        return createUser(name, pin, typeId, null);
    }

    public long createUser(String name, String pin, long typeId, String permissionsJson) {
        if (name == null || name.trim().isEmpty()) return -1;
        if (pin == null || !pin.matches("\\d{6}")) return -1;
        if (typeId <= 0) return -1;
        String clean = titleCase(name);
        if (clean.isEmpty()) return -1;
        if (nameExists(clean, 0)) return -1;
        String perms = (permissionsJson == null || permissionsJson.trim().isEmpty()) ? "{}" : permissionsJson.trim();
        SQLiteDatabase db = open();
        try {
            String now = now();
            String salt = newSalt();
            ContentValues v = new ContentValues();
            v.put("name", clean);
            v.put("pin", hashPin(pin, salt));
            v.put("pin_salt", salt);
            v.put("user_type_id", typeId);
            v.put("active", 1);
            v.put("biometric_enabled", 1);
            v.put("permissions", perms);
            v.put("created_at", now);
            v.put("updated_at", now);
            v.put("last_login", "");
            return db.insert("users_uninvent", null, v);
        } finally {
            db.close();
        }
    }

    public boolean updateUser(long userId, String name, String newPin, long typeId, boolean active) {
        return updateUser(userId, name, newPin, typeId, active, null);
    }

    public boolean updateUser(long userId, String name, String newPin, long typeId, boolean active, String permissionsJson) {
        if (userId <= 0) return false;
        if (name == null || name.trim().isEmpty()) return false;
        if (typeId <= 0) return false;
        String clean = titleCase(name);
        if (clean.isEmpty()) return false;
        if (nameExists(clean, userId)) return false;
        boolean changePin = newPin != null && !newPin.isEmpty();
        if (changePin && !newPin.matches("\\d{6}")) return false;
        SQLiteDatabase db = open();
        try {
            ContentValues v = new ContentValues();
            v.put("name", clean);
            v.put("user_type_id", typeId);
            v.put("active", active ? 1 : 0);
            if (changePin) {
                String salt = newSalt();
                v.put("pin", hashPin(newPin, salt));
                v.put("pin_salt", salt);
            }
            if (permissionsJson != null && !permissionsJson.trim().isEmpty()) {
                v.put("permissions", permissionsJson.trim());
            }
            v.put("updated_at", now());
            return db.update("users_uninvent", v, "id=?", new String[]{String.valueOf(userId)}) > 0;
        } finally {
            db.close();
        }
    }

    public boolean deleteUser(long userId) {
        if (userId <= 0) return false;
        SQLiteDatabase db = open();
        try {
            return db.delete("users_uninvent", "id=?", new String[]{String.valueOf(userId)}) > 0;
        } finally {
            db.close();
        }
    }

    public User login(long userId, String pin) {
        if (userId <= 0 || pin == null || !pin.matches("\\d{6}")) return null;
        SQLiteDatabase db = open();
        String storedPin = null;
        String salt = null;
        boolean active = false;
        try {
            Cursor c = db.rawQuery("SELECT pin, pin_salt, active FROM users_uninvent WHERE id = ?", new String[]{String.valueOf(userId)});
            try {
                if (c.moveToFirst()) {
                    storedPin = c.getString(0);
                    salt = c.getString(1);
                    active = c.getInt(2) != 0;
                }
            } finally {
                c.close();
            }
        } finally {
            db.close();
        }
        if (storedPin == null || !active) return null;
        boolean ok = false;
        boolean needsUpgrade = false;
        if (salt != null && !salt.trim().isEmpty()) {
            ok = verifyPin(pin, salt, storedPin);
        } else if (isLegacyHash(storedPin)) {
            ok = constantTimeEquals(legacyHash(pin), storedPin);
            needsUpgrade = ok;
        }
        if (ok && needsUpgrade) {
            upgradePin(userId, pin);
        }
        return ok ? user(userId) : null;
    }

    /** Convierte un PIN guardado con el metodo antiguo (sin sal) al formato con sal aleatoria. */
    private void upgradePin(long userId, String pin) {
        SQLiteDatabase db = open();
        try {
            String salt = newSalt();
            ContentValues v = new ContentValues();
            v.put("pin", hashPin(pin, salt));
            v.put("pin_salt", salt);
            v.put("updated_at", now());
            db.update("users_uninvent", v, "id=?", new String[]{String.valueOf(userId)});
        } catch (Exception ignored) {
        } finally {
            db.close();
        }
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

    // ---------- Seguridad del PIN ----------

    private static boolean isLegacyHash(String stored) {
        return stored != null && !stored.startsWith("pbkdf2$") && stored.matches("[0-9a-f]{64}");
    }

    private static boolean verifyPin(String pin, String saltHex, String stored) {
        try {
            if (stored == null) return false;
            if (stored.startsWith("pbkdf2$")) {
                String[] parts = stored.split("\\$");
                if (parts.length < 3) return false;
                int iterations = Integer.parseInt(parts[1]);
                String expected = parts[2];
                String calc = pbkdf2(pin, hexToBytes(saltHex), iterations);
                return constantTimeEquals(calc, expected);
            }
            if (isLegacyHash(stored)) {
                return constantTimeEquals(sha256(saltHex + "|" + pin), stored);
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private static String hashPin(String pin, String saltHex) {
        try {
            return "pbkdf2$" + PIN_ITERATIONS + "$" + pbkdf2(pin, hexToBytes(saltHex), PIN_ITERATIONS);
        } catch (Exception e) {
            try {
                return sha256(saltHex + "|" + pin);
            } catch (Exception ignored) {
                return pin;
            }
        }
    }

    private static String pbkdf2(String pin, byte[] salt, int iterations) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(), salt, iterations, 256);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            byte[] key = factory.generateSecret(spec).getEncoded();
            return bytesToHex(key);
        } finally {
            spec.clearPassword();
        }
    }

    private static String newSalt() {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        return bytesToHex(salt);
    }

    private static String bytesToHex(byte[] data) {
        StringBuilder sb = new StringBuilder();
        for (byte b : data) {
            sb.append(String.format(Locale.US, "%02x", b & 0xff));
        }
        return sb.toString();
    }

    private static byte[] hexToBytes(String hex) {
        String clean = hex == null ? "" : hex.trim();
        int len = clean.length() / 2;
        byte[] out = new byte[len];
        for (int i = 0; i < len; i++) {
            out[i] = (byte) Integer.parseInt(clean.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }

    private static String legacyHash(String pin) {
        try {
            return sha256(pin + "|uninvent");
        } catch (Exception e) {
            return "";
        }
    }

    private static String sha256(String value) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        return bytesToHex(md.digest(value.getBytes(StandardCharsets.UTF_8)));
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null) return false;
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }

    // ---------- Permisos por tipo de usuario ----------

    public boolean hasPermission(User user, String key) {
        if (user == null || key == null) return false;
        if ("administrador".equals(user.typeCode)) return true;
        JSONObject perms = new JSONObject();
        SQLiteDatabase db = open();
        try {
            Cursor c = db.rawQuery("SELECT permissions FROM user_types WHERE id = ?", new String[]{String.valueOf(user.typeId)});
            try {
                if (c.moveToFirst()) mergeJson(perms, c.getString(0));
            } finally {
                c.close();
            }
            Cursor u = db.rawQuery("SELECT permissions FROM users_uninvent WHERE id = ?", new String[]{String.valueOf(user.id)});
            try {
                if (u.moveToFirst()) mergeJson(perms, u.getString(0));
            } finally {
                u.close();
            }
        } finally {
            db.close();
        }
        return perms.optBoolean(key, false);
    }

    private static void mergeJson(JSONObject target, String raw) {
        if (raw == null || raw.trim().isEmpty()) return;
        try {
            JSONObject o = new JSONObject(raw);
            Iterator<String> it = o.keys();
            while (it.hasNext()) {
                String k = it.next();
                target.put(k, o.opt(k));
            }
        } catch (Exception ignored) {
        }
    }

    /** Convierte un arreglo de permisos seleccionados a JSON. */
    public static String permissionsJson(boolean[] selected) {
        org.json.JSONObject o = new org.json.JSONObject();
        for (int i = 0; i < PERM_KEYS.length; i++) {
            try {
                o.put(PERM_KEYS[i], selected != null && i < selected.length && selected[i]);
            } catch (Exception ignored) {
            }
        }
        return o.toString();
    }

    /** Permisos por defecto de un tipo de usuario. */
    public boolean[] typePermissions(UserType type) {
        boolean[] out = new boolean[PERM_KEYS.length];
        if (type == null) return out;
        if ("administrador".equals(type.code)) {
            for (int i = 0; i < out.length; i++) out[i] = true;
            return out;
        }
        org.json.JSONObject perms = new org.json.JSONObject();
        mergeJson(perms, type.permissions);
        for (int i = 0; i < PERM_KEYS.length; i++) {
            out[i] = perms.optBoolean(PERM_KEYS[i], false);
        }
        return out;
    }

    /** Permisos efectivos de un usuario (tipo + permisos propios). */
    public boolean[] effectivePermissions(User user) {
        boolean[] out = new boolean[PERM_KEYS.length];
        if (user == null) return out;
        if ("administrador".equals(user.typeCode)) {
            for (int i = 0; i < out.length; i++) out[i] = true;
            return out;
        }
        org.json.JSONObject perms = new org.json.JSONObject();
        SQLiteDatabase db = open();
        try {
            Cursor c = db.rawQuery("SELECT permissions FROM user_types WHERE id = ?", new String[]{String.valueOf(user.typeId)});
            try {
                if (c.moveToFirst()) mergeJson(perms, c.getString(0));
            } finally {
                c.close();
            }
            Cursor u = db.rawQuery("SELECT permissions FROM users_uninvent WHERE id = ?", new String[]{String.valueOf(user.id)});
            try {
                if (u.moveToFirst()) mergeJson(perms, u.getString(0));
            } finally {
                u.close();
            }
        } finally {
            db.close();
        }
        for (int i = 0; i < PERM_KEYS.length; i++) {
            out[i] = perms.optBoolean(PERM_KEYS[i], false);
        }
        return out;
    }

    /** Actualiza solo los permisos de un usuario. */
    public boolean updateUserPermissions(long userId, String permissionsJson) {
        if (userId <= 0) return false;
        SQLiteDatabase db = open();
        try {
            ContentValues v = new ContentValues();
            v.put("permissions", (permissionsJson == null || permissionsJson.trim().isEmpty()) ? "{}" : permissionsJson.trim());
            v.put("updated_at", now());
            return db.update("users_uninvent", v, "id=?", new String[]{String.valueOf(userId)}) > 0;
        } finally {
            db.close();
        }
    }

    /** Indica si el usuario con la sesion actual tiene el permiso indicado. */
    public static boolean allowed(Context context, String key) {
        if (context == null || key == null) return false;
        User u = currentUser(context);
        if (u == null || !u.active) return false;
        try {
            return get(context).hasPermission(u, key);
        } catch (Exception e) {
            return false;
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
