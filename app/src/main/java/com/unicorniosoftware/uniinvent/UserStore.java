package com.unicorniosoftware.uniinvent;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import org.json.JSONObject;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Tablas de usuarios y tipos de usuario dentro de la base del negocio activo. */
public final class UserStore {
    private static final String PREFS = "uniinvent_prefs";
    private static final String KEY_CURRENT_USER = "current_user_id";
    private static final String GLOBAL_DB = "uniinvent_admins.db";
    private static final int PIN_ITERATIONS = 4096;
    private static final int SALT_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    private static final String CREATE_USER_TYPES = "CREATE TABLE IF NOT EXISTS user_types (id INTEGER PRIMARY KEY AUTOINCREMENT,code TEXT NOT NULL UNIQUE,name TEXT NOT NULL,description TEXT NOT NULL DEFAULT '',permissions TEXT NOT NULL DEFAULT '{}',created_at TEXT NOT NULL DEFAULT '')";
    private static final String CREATE_USERS = "CREATE TABLE IF NOT EXISTS users_uninvent (id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,pin TEXT NOT NULL,pin_salt TEXT NOT NULL DEFAULT '',user_type_id INTEGER NOT NULL DEFAULT 1,active INTEGER NOT NULL DEFAULT 1,biometric_enabled INTEGER NOT NULL DEFAULT 1,permissions TEXT NOT NULL DEFAULT '{}',created_at TEXT NOT NULL DEFAULT '',updated_at TEXT NOT NULL DEFAULT '',last_login TEXT NOT NULL DEFAULT '',admin_guid TEXT NOT NULL DEFAULT '')";
    private static final String CREATE_GLOBAL_ADMINS = "CREATE TABLE IF NOT EXISTS global_admins (guid TEXT PRIMARY KEY,name TEXT NOT NULL,pin TEXT NOT NULL,pin_salt TEXT NOT NULL DEFAULT '',active INTEGER NOT NULL DEFAULT 1,biometric_enabled INTEGER NOT NULL DEFAULT 1,permissions TEXT NOT NULL DEFAULT '{}',created_at TEXT NOT NULL DEFAULT '',updated_at TEXT NOT NULL DEFAULT '',last_login TEXT NOT NULL DEFAULT '')";

    private static final String[][] DEFAULT_TYPES = {
        {"administrador", "Administrador", "Control total de la aplicacion", "{\"inventario\":true,\"ventas\":true,\"caja\":true,\"deudas\":true,\"usuarios\":true,\"ajustes\":true,\"reportes\":true}"},
        {"vendedor", "Vendedor", "Ventas y comandas", "{\"inventario\":false,\"ventas\":true,\"caja\":false,\"deudas\":true,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"},
        {"dependiente", "Dependiente", "Atencion al cliente y ventas", "{\"inventario\":false,\"ventas\":true,\"caja\":false,\"deudas\":true,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"},
        {"almacenero", "Almacenero", "Control de inventario y almacen", "{\"inventario\":true,\"ventas\":false,\"caja\":false,\"deudas\":false,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"},
        {"comercial", "Comercial", "Ventas y relacion con clientes", "{\"inventario\":true,\"ventas\":true,\"caja\":false,\"deudas\":true,\"usuarios\":false,\"ajustes\":false,\"reportes\":true}"},
        {"comprador", "Comprador", "Compras y reposicion de stock", "{\"inventario\":true,\"ventas\":false,\"caja\":true,\"deudas\":false,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"},
        {"economico", "Economico", "Control economico y reportes", "{\"inventario\":true,\"ventas\":false,\"caja\":true,\"deudas\":false,\"usuarios\":true,\"ajustes\":false,\"reportes\":true}"},
        {"estibador", "Estibador", "Movimiento de almacen", "{\"inventario\":true,\"ventas\":false,\"caja\":false,\"deudas\":false,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"},
        {"custodio", "Custodio", "Custodia de bienes", "{\"inventario\":false,\"ventas\":false,\"caja\":false,\"deudas\":false,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"},
        {"procesador", "Procesador", "Procesamiento de productos", "{\"inventario\":false,\"ventas\":false,\"caja\":false,\"deudas\":false,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"},
        {"auxLimpieza", "Auxiliar de limpieza", "Limpieza y apoyo", "{\"inventario\":false,\"ventas\":false,\"caja\":false,\"deudas\":false,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"},
        {"juridico", "Juridico", "Gastos, reportes y tributos", "{\"inventario\":false,\"ventas\":false,\"caja\":true,\"deudas\":false,\"usuarios\":false,\"ajustes\":false,\"reportes\":true}"},
        {"transportista", "Transportista", "Transporte y almacen", "{\"inventario\":true,\"ventas\":false,\"caja\":false,\"deudas\":false,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"},
        {"fregador", "Fregador", "Limpieza", "{\"inventario\":false,\"ventas\":false,\"caja\":false,\"deudas\":false,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"},
        {"chef", "Chef", "Cocina y precios", "{\"inventario\":true,\"ventas\":false,\"caja\":false,\"deudas\":false,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"},
        {"cocinero", "Cocinero", "Cocina y ventas", "{\"inventario\":true,\"ventas\":true,\"caja\":false,\"deudas\":true,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"},
        {"auxCocina", "Auxiliar de cocina", "Existencias", "{\"inventario\":true,\"ventas\":false,\"caja\":false,\"deudas\":false,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"},
        {"capitan", "Capitan de salon", "Ventas y caja", "{\"inventario\":false,\"ventas\":true,\"caja\":true,\"deudas\":true,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"},
        {"gastronomica", "Gastronomica", "Ventas, inventario y reportes", "{\"inventario\":true,\"ventas\":true,\"caja\":false,\"deudas\":true,\"usuarios\":false,\"ajustes\":false,\"reportes\":true}"},
        {"barman", "Barman", "Ventas y existencias", "{\"inventario\":true,\"ventas\":true,\"caja\":false,\"deudas\":true,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"},
        {"espMantenimiento", "Esp. mantenimiento", "Almacen y existencias", "{\"inventario\":true,\"ventas\":false,\"caja\":false,\"deudas\":false,\"usuarios\":false,\"ajustes\":false,\"reportes\":false}"}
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

    private static final class AdminRow {
        String guid = "";
        String name = "";
        String pin = "";
        String pinSalt = "";
        String permissions = "{}";
        String createdAt = "";
        String updatedAt = "";
        String lastLogin = "";
        int active = 1;
        int biometricEnabled = 1;
        long localId;
    }

    private static final class UserRow {
        long id;
        String name = "";
        String pin = "";
        String pinSalt = "";
        long typeId;
        boolean active = true;
        boolean biometricEnabled = true;
        String permissions = "{}";
        String createdAt = "";
        String updatedAt = "";
        String lastLogin = "";
        String adminGuid = "";
        String typeCode = "";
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
        ensureGlobalAdminsSchema();
        SQLiteDatabase db = context.openOrCreateDatabase(BusinessManager.dbName(context), Context.MODE_PRIVATE, null);
        ensureLocalSchema(db);
        try {
            syncAdminsIntoLocal(db);
        } catch (Exception ignored) {
        }
        return db;
    }

    private SQLiteDatabase openLocalRaw() {
        SQLiteDatabase db = context.openOrCreateDatabase(BusinessManager.dbName(context), Context.MODE_PRIVATE, null);
        ensureLocalSchema(db);
        return db;
    }

    private void ensureLocalSchema(SQLiteDatabase db) {
        db.execSQL(CREATE_USER_TYPES);
        db.execSQL(CREATE_USERS);
        ensureColumn(db, "users_uninvent", "pin_salt", "TEXT NOT NULL DEFAULT ''");
        ensureColumn(db, "users_uninvent", "admin_guid", "TEXT NOT NULL DEFAULT ''");
        seedDefaultTypes(db);
        migratePermissions(db);
    }

    private SQLiteDatabase openGlobal() {
        SQLiteDatabase db = context.openOrCreateDatabase(GLOBAL_DB, Context.MODE_PRIVATE, null);
        db.execSQL(CREATE_GLOBAL_ADMINS);
        return db;
    }

    private void ensureGlobalAdminsSchema() {
        SQLiteDatabase g = openGlobal();
        try {
            boolean empty = false;
            Cursor c = g.rawQuery("SELECT COUNT(*) FROM global_admins", null);
            try {
                empty = c.moveToFirst() && c.getInt(0) == 0;
            } finally {
                c.close();
            }
            if (empty) {
                seedGlobalFromExistingBusinesses(g);
            }
        } finally {
            g.close();
        }
    }

    private void seedGlobalFromExistingBusinesses(SQLiteDatabase g) {
        List<BusinessManager.Business> businesses = BusinessManager.list(context);
        for (BusinessManager.Business b : businesses) {
            if (b == null || b.id == null) continue;
            File file = context.getDatabasePath(BusinessManager.dbNameFor(b.id));
            if (file == null || !file.exists()) continue;
            SQLiteDatabase local = null;
            try {
                local = SQLiteDatabase.openDatabase(file.getAbsolutePath(), null, SQLiteDatabase.OPEN_READWRITE);
                ensureLocalSchema(local);
                List<AdminRow> rows = readLocalAdminRows(local);
                for (AdminRow a : rows) {
                    if (a.name == null || a.name.trim().isEmpty()) continue;
                    if (findGlobalAdminByName(g, a.name) != null) continue;
                    a.guid = newAdminGuid();
                    insertGlobalAdmin(g, a);
                }
            } catch (Exception ignored) {
            } finally {
                if (local != null) {
                    try { local.close(); } catch (Exception ignored) {}
                }
            }
        }
    }

    private static String newAdminGuid() {
        return "a" + Long.toString(System.currentTimeMillis(), 36) + Long.toString((long) (RANDOM.nextDouble() * 2176782336L), 36);
    }

    private static AdminRow readGlobalAdmin(Cursor c) {
        AdminRow a = new AdminRow();
        a.guid = c.getString(0);
        a.name = c.getString(1);
        a.pin = c.getString(2);
        a.pinSalt = c.getString(3);
        a.active = c.getInt(4);
        a.biometricEnabled = c.getInt(5);
        a.permissions = c.getString(6);
        a.createdAt = c.getString(7);
        a.updatedAt = c.getString(8);
        a.lastLogin = c.getString(9);
        if (a.permissions == null) a.permissions = "{}";
        return a;
    }

    private List<AdminRow> readGlobalAdmins(SQLiteDatabase g) {
        List<AdminRow> list = new ArrayList<AdminRow>();
        Cursor c = g.rawQuery("SELECT guid,name,pin,pin_salt,active,biometric_enabled,permissions,created_at,updated_at,last_login FROM global_admins ORDER BY name COLLATE NOCASE ASC", null);
        try {
            while (c.moveToNext()) {
                list.add(readGlobalAdmin(c));
            }
        } finally {
            c.close();
        }
        return list;
    }

    private AdminRow findGlobalAdminByGuid(SQLiteDatabase g, String guid) {
        if (guid == null || guid.trim().isEmpty()) return null;
        Cursor c = g.rawQuery("SELECT guid,name,pin,pin_salt,active,biometric_enabled,permissions,created_at,updated_at,last_login FROM global_admins WHERE guid = ? LIMIT 1", new String[]{guid});
        try {
            return c.moveToFirst() ? readGlobalAdmin(c) : null;
        } finally {
            c.close();
        }
    }

    private AdminRow findGlobalAdminByName(SQLiteDatabase g, String name) {
        if (name == null || name.trim().isEmpty()) return null;
        Cursor c = g.rawQuery("SELECT guid,name,pin,pin_salt,active,biometric_enabled,permissions,created_at,updated_at,last_login FROM global_admins WHERE UPPER(TRIM(name)) = UPPER(TRIM(?)) LIMIT 1", new String[]{name});
        try {
            return c.moveToFirst() ? readGlobalAdmin(c) : null;
        } finally {
            c.close();
        }
    }

    private boolean globalAdminNameExists(SQLiteDatabase g, String name, String excludeGuid) {
        AdminRow row = findGlobalAdminByName(g, name);
        return row != null && (excludeGuid == null || !excludeGuid.equals(row.guid));
    }

    private long insertGlobalAdmin(SQLiteDatabase g, AdminRow a) {
        ContentValues v = new ContentValues();
        v.put("guid", a.guid);
        v.put("name", a.name);
        v.put("pin", a.pin);
        v.put("pin_salt", a.pinSalt);
        v.put("active", a.active);
        v.put("biometric_enabled", a.biometricEnabled);
        v.put("permissions", a.permissions);
        v.put("created_at", a.createdAt);
        v.put("updated_at", a.updatedAt);
        v.put("last_login", a.lastLogin);
        return g.insert("global_admins", null, v);
    }

    private int updateGlobalAdmin(SQLiteDatabase g, AdminRow a) {
        ContentValues v = new ContentValues();
        v.put("name", a.name);
        v.put("pin", a.pin);
        v.put("pin_salt", a.pinSalt);
        v.put("active", a.active);
        v.put("biometric_enabled", a.biometricEnabled);
        v.put("permissions", a.permissions);
        v.put("updated_at", a.updatedAt);
        v.put("last_login", a.lastLogin);
        return g.update("global_admins", v, "guid = ?", new String[]{a.guid});
    }

    private void deleteGlobalAdminByGuid(SQLiteDatabase g, String guid) {
        if (guid == null || guid.trim().isEmpty()) return;
        g.delete("global_admins", "guid = ?", new String[]{guid});
    }

    private List<AdminRow> readLocalAdminRows(SQLiteDatabase db) {
        List<AdminRow> list = new ArrayList<AdminRow>();
        Cursor c = db.rawQuery("SELECT u.id,u.name,u.pin,u.pin_salt,u.active,u.biometric_enabled,IFNULL(u.permissions,'{}'),IFNULL(u.created_at,''),IFNULL(u.updated_at,''),IFNULL(u.last_login,''),IFNULL(u.admin_guid,''),IFNULL(t.code,'') FROM users_uninvent u LEFT JOIN user_types t ON t.id = u.user_type_id WHERE IFNULL(t.code,'') = 'administrador' OR IFNULL(u.admin_guid,'') <> ''", null);
        try {
            while (c.moveToNext()) {
                AdminRow a = new AdminRow();
                a.localId = c.getLong(0);
                a.name = c.getString(1);
                a.pin = c.getString(2);
                a.pinSalt = c.getString(3);
                a.active = c.getInt(4);
                a.biometricEnabled = c.getInt(5);
                a.permissions = c.getString(6);
                a.createdAt = c.getString(7);
                a.updatedAt = c.getString(8);
                a.lastLogin = c.getString(9);
                a.guid = c.getString(10);
                if (a.guid == null) a.guid = "";
                list.add(a);
            }
        } finally {
            c.close();
        }
        return list;
    }

    private long adminTypeId(SQLiteDatabase db) {
        Cursor c = db.rawQuery("SELECT id FROM user_types WHERE code = 'administrador' LIMIT 1", null);
        try {
            return c.moveToFirst() ? c.getLong(0) : -1L;
        } finally {
            c.close();
        }
    }

    private String typeCodeForId(SQLiteDatabase db, long typeId) {
        if (typeId <= 0) return null;
        Cursor c = db.rawQuery("SELECT code FROM user_types WHERE id = ? LIMIT 1", new String[]{String.valueOf(typeId)});
        try {
            return c.moveToFirst() ? c.getString(0) : null;
        } finally {
            c.close();
        }
    }

    private void linkUnlinkedLocalAdmins(SQLiteDatabase localDb, SQLiteDatabase globalDb) {
        List<AdminRow> rows = readLocalAdminRows(localDb);
        for (AdminRow a : rows) {
            if (a.guid != null && !a.guid.trim().isEmpty()) continue;
            AdminRow global = findGlobalAdminByName(globalDb, a.name);
            String guid;
            if (global == null) {
                a.guid = newAdminGuid();
                insertGlobalAdmin(globalDb, a);
                guid = a.guid;
            } else {
                guid = global.guid;
            }
            ContentValues v = new ContentValues();
            v.put("admin_guid", guid);
            localDb.update("users_uninvent", v, "id = ?", new String[]{String.valueOf(a.localId)});
        }
    }

    private void applyGlobalAdmins(SQLiteDatabase localDb, List<AdminRow> admins) {
        long adminType = adminTypeId(localDb);
        if (adminType <= 0) return;
        Set<String> valid = new HashSet<String>();
        for (AdminRow a : admins) {
            if (a.guid == null || a.guid.trim().isEmpty()) continue;
            valid.add(a.guid);
            long existingId = -1;
            Cursor c = localDb.rawQuery("SELECT id FROM users_uninvent WHERE admin_guid = ? LIMIT 1", new String[]{a.guid});
            try {
                if (c.moveToFirst()) existingId = c.getLong(0);
            } finally {
                c.close();
            }
            ContentValues v = new ContentValues();
            v.put("name", a.name);
            v.put("pin", a.pin);
            v.put("pin_salt", a.pinSalt);
            v.put("user_type_id", adminType);
            v.put("active", a.active);
            v.put("biometric_enabled", a.biometricEnabled);
            v.put("permissions", a.permissions == null ? "{}" : a.permissions);
            v.put("created_at", a.createdAt);
            v.put("updated_at", a.updatedAt);
            v.put("last_login", a.lastLogin);
            v.put("admin_guid", a.guid);
            if (existingId > 0) {
                localDb.update("users_uninvent", v, "id = ?", new String[]{String.valueOf(existingId)});
            } else {
                localDb.insert("users_uninvent", null, v);
            }
        }
        List<Long> stale = new ArrayList<Long>();
        Cursor c = localDb.rawQuery("SELECT id, IFNULL(admin_guid,'') FROM users_uninvent WHERE IFNULL(admin_guid,'') <> ''", null);
        try {
            while (c.moveToNext()) {
                long id = c.getLong(0);
                String guid = c.getString(1);
                if (!valid.contains(guid)) stale.add(Long.valueOf(id));
            }
        } finally {
            c.close();
        }
        for (Long id : stale) {
            localDb.delete("users_uninvent", "id = ?", new String[]{String.valueOf(id.longValue())});
        }
    }

    private void syncAdminsIntoLocal(SQLiteDatabase localDb) {
        SQLiteDatabase g = openGlobal();
        try {
            linkUnlinkedLocalAdmins(localDb, g);
            List<AdminRow> admins = readGlobalAdmins(g);
            applyGlobalAdmins(localDb, admins);
        } finally {
            g.close();
        }
    }

    private void syncAdminsAllBusinesses() {
        SQLiteDatabase g = openGlobal();
        try {
            List<BusinessManager.Business> businesses = BusinessManager.list(context);
            for (BusinessManager.Business b : businesses) {
                if (b == null || b.id == null) continue;
                File file = context.getDatabasePath(BusinessManager.dbNameFor(b.id));
                if (file == null || !file.exists()) continue;
                SQLiteDatabase local = null;
                try {
                    local = SQLiteDatabase.openDatabase(file.getAbsolutePath(), null, SQLiteDatabase.OPEN_READWRITE);
                    ensureLocalSchema(local);
                    linkUnlinkedLocalAdmins(local, g);
                    List<AdminRow> admins = readGlobalAdmins(g);
                    applyGlobalAdmins(local, admins);
                } catch (Exception ignored) {
                } finally {
                    if (local != null) {
                        try { local.close(); } catch (Exception ignored) {}
                    }
                }
            }
        } finally {
            g.close();
        }
    }

    /** Tras restaurar un respaldo, convierte los administradores restaurados en los administradores globales. */
    public static void onDatabaseRestored(Context context) {
        if (context == null) return;
        try {
            get(context).replaceGlobalAdminsFromActiveRestore();
        } catch (Exception ignored) {
        }
    }

    private void replaceGlobalAdminsFromActiveRestore() {
        SQLiteDatabase local = openLocalRaw();
        List<AdminRow> restored = readLocalAdminRows(local);
        if (restored.isEmpty()) {
            local.close();
            return;
        }
        SQLiteDatabase g = openGlobal();
        try {
            g.beginTransaction();
            try {
                g.delete("global_admins", null, null);
                Set<String> usedGuids = new HashSet<String>();
                Set<String> usedNames = new HashSet<String>();
                for (AdminRow a : restored) {
                    if (a.name == null || a.name.trim().isEmpty()) continue;
                    String key = a.name.trim().toLowerCase(Locale.ROOT);
                    if (usedNames.contains(key)) {
                        AdminRow existing = findGlobalAdminByName(g, a.name);
                        String guid = existing == null ? newAdminGuid() : existing.guid;
                        ContentValues v = new ContentValues();
                        v.put("admin_guid", guid);
                        local.update("users_uninvent", v, "id = ?", new String[]{String.valueOf(a.localId)});
                        continue;
                    }
                    usedNames.add(key);
                    String guid = a.guid == null ? "" : a.guid.trim();
                    if (guid.isEmpty() || usedGuids.contains(guid)) guid = newAdminGuid();
                    usedGuids.add(guid);
                    a.guid = guid;
                    insertGlobalAdmin(g, a);
                    ContentValues v = new ContentValues();
                    v.put("admin_guid", guid);
                    local.update("users_uninvent", v, "id = ?", new String[]{String.valueOf(a.localId)});
                }
                g.setTransactionSuccessful();
            } finally {
                g.endTransaction();
            }
        } finally {
            g.close();
            local.close();
        }
        syncAdminsAllBusinesses();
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

    /** Crea/actualiza las tablas de usuarios en una base de negocio concreto. */
    public static void ensureSchema(SQLiteDatabase db) {
        if (db == null) {
            return;
        }
        try {
            db.execSQL(CREATE_USER_TYPES);
            db.execSQL(CREATE_USERS);
            ensureColumnStatic(db, "users_uninvent", "pin_salt", "TEXT NOT NULL DEFAULT ''");
            ensureColumnStatic(db, "users_uninvent", "admin_guid", "TEXT NOT NULL DEFAULT ''");
            seedDefaultTypes(db);
        } catch (Exception ignored) {
        }
    }

    private static void ensureColumnStatic(SQLiteDatabase db, String table, String column, String definition) {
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
            return nameExists(db, name, excludeId);
        } finally {
            db.close();
        }
    }

    private boolean nameExists(SQLiteDatabase db, String name, long excludeId) {
        if (db == null || name == null || name.trim().isEmpty()) return false;
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM users_uninvent WHERE LOWER(TRIM(name)) = LOWER(?) AND id != ?", new String[]{name.trim(), String.valueOf(excludeId)});
        try {
            return c.moveToFirst() && c.getInt(0) > 0;
        } finally {
            c.close();
        }
    }

    private UserRow readUserRow(SQLiteDatabase db, long userId) {
        if (db == null || userId <= 0) return null;
        Cursor c = db.rawQuery("SELECT u.id,u.name,u.pin,IFNULL(u.pin_salt,''),u.user_type_id,u.active,u.biometric_enabled,IFNULL(u.permissions,'{}'),IFNULL(u.created_at,''),IFNULL(u.updated_at,''),IFNULL(u.last_login,''),IFNULL(u.admin_guid,''),IFNULL(t.code,'') FROM users_uninvent u LEFT JOIN user_types t ON t.id = u.user_type_id WHERE u.id = ? LIMIT 1", new String[]{String.valueOf(userId)});
        try {
            if (!c.moveToFirst()) return null;
            UserRow row = new UserRow();
            row.id = c.getLong(0);
            row.name = c.getString(1);
            row.pin = c.getString(2);
            row.pinSalt = c.getString(3);
            row.typeId = c.getLong(4);
            row.active = c.getInt(5) != 0;
            row.biometricEnabled = c.getInt(6) != 0;
            row.permissions = c.getString(7);
            row.createdAt = c.getString(8);
            row.updatedAt = c.getString(9);
            row.lastLogin = c.getString(10);
            row.adminGuid = c.getString(11);
            row.typeCode = c.getString(12);
            if (row.permissions == null) row.permissions = "{}";
            if (row.adminGuid == null) row.adminGuid = "";
            return row;
        } finally {
            c.close();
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
        String perms = (permissionsJson == null || permissionsJson.trim().isEmpty()) ? "{}" : permissionsJson.trim();
        SQLiteDatabase db = open();
        long result = -1;
        boolean adminChanged = false;
        try {
            if (nameExists(db, clean, 0)) return -1;
            String typeCode = typeCodeForId(db, typeId);
            if (typeCode == null) return -1;
            String now = now();
            String salt = newSalt();
            String hash = hashPin(pin, salt);
            boolean isAdmin = "administrador".equals(typeCode);
            String guid = null;
            if (isAdmin) {
                SQLiteDatabase g = openGlobal();
                try {
                    if (globalAdminNameExists(g, clean, null)) return -1;
                    guid = newAdminGuid();
                    AdminRow a = new AdminRow();
                    a.guid = guid;
                    a.name = clean;
                    a.pin = hash;
                    a.pinSalt = salt;
                    a.active = 1;
                    a.biometricEnabled = 1;
                    a.permissions = perms;
                    a.createdAt = now;
                    a.updatedAt = now;
                    a.lastLogin = "";
                    if (insertGlobalAdmin(g, a) <= 0) return -1;
                } finally {
                    g.close();
                }
            }
            ContentValues v = new ContentValues();
            v.put("name", clean);
            v.put("pin", hash);
            v.put("pin_salt", salt);
            v.put("user_type_id", typeId);
            v.put("active", 1);
            v.put("biometric_enabled", 1);
            v.put("permissions", perms);
            v.put("created_at", now);
            v.put("updated_at", now);
            v.put("last_login", "");
            if (isAdmin) v.put("admin_guid", guid);
            result = db.insert("users_uninvent", null, v);
            if (result > 0 && isAdmin) {
                adminChanged = true;
            } else if (result <= 0 && isAdmin && guid != null) {
                SQLiteDatabase g = openGlobal();
                try {
                    deleteGlobalAdminByGuid(g, guid);
                } finally {
                    g.close();
                }
            }
        } finally {
            db.close();
        }
        if (adminChanged) syncAdminsAllBusinesses();
        return result;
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
        boolean changePin = newPin != null && !newPin.isEmpty();
        if (changePin && !newPin.matches("\\d{6}")) return false;
        SQLiteDatabase db = open();
        boolean ok = false;
        boolean adminChanged = false;
        try {
            if (nameExists(db, clean, userId)) return false;
            UserRow old = readUserRow(db, userId);
            if (old == null) return false;
            String newTypeCode = typeCodeForId(db, typeId);
            if (newTypeCode == null) return false;
            boolean wasAdmin = "administrador".equals(old.typeCode) || (old.adminGuid != null && !old.adminGuid.trim().isEmpty());
            boolean willAdmin = "administrador".equals(newTypeCode);
            String now = now();
            String salt = changePin ? newSalt() : old.pinSalt;
            String hash = changePin ? hashPin(newPin, salt) : old.pin;
            String perms = (permissionsJson != null && !permissionsJson.trim().isEmpty()) ? permissionsJson.trim() : old.permissions;

            if (wasAdmin && willAdmin) {
                String guid = old.adminGuid == null ? "" : old.adminGuid.trim();
                if (guid.isEmpty()) guid = newAdminGuid();
                SQLiteDatabase g = openGlobal();
                try {
                    AdminRow current = findGlobalAdminByGuid(g, guid);
                    if (current == null) {
                        AdminRow byName = findGlobalAdminByName(g, old.name);
                        if (byName != null) {
                            current = byName;
                            guid = byName.guid;
                        }
                    }
                    if (globalAdminNameExists(g, clean, guid)) return false;
                    AdminRow a = current == null ? new AdminRow() : current;
                    a.guid = guid;
                    a.name = clean;
                    a.pin = hash;
                    a.pinSalt = salt;
                    a.active = active ? 1 : 0;
                    a.biometricEnabled = old.biometricEnabled ? 1 : 0;
                    a.permissions = perms;
                    if (a.createdAt == null || a.createdAt.trim().isEmpty()) a.createdAt = old.createdAt;
                    a.updatedAt = now;
                    if (current == null) {
                        if (insertGlobalAdmin(g, a) <= 0) return false;
                    } else if (updateGlobalAdmin(g, a) <= 0) {
                        return false;
                    }
                    adminChanged = true;
                    ok = true;
                } finally {
                    g.close();
                }
            } else if (wasAdmin && !willAdmin) {
                SQLiteDatabase g = openGlobal();
                try {
                    String guid = old.adminGuid == null ? "" : old.adminGuid.trim();
                    if (guid.isEmpty()) {
                        AdminRow byName = findGlobalAdminByName(g, old.name);
                        if (byName != null) guid = byName.guid;
                    }
                    if (!guid.isEmpty()) deleteGlobalAdminByGuid(g, guid);
                } finally {
                    g.close();
                }
                ContentValues v = new ContentValues();
                v.put("name", clean);
                v.put("user_type_id", typeId);
                v.put("active", active ? 1 : 0);
                v.put("admin_guid", "");
                if (changePin) {
                    v.put("pin", hash);
                    v.put("pin_salt", salt);
                }
                if (permissionsJson != null && !permissionsJson.trim().isEmpty()) {
                    v.put("permissions", permissionsJson.trim());
                }
                v.put("updated_at", now);
                ok = db.update("users_uninvent", v, "id=?", new String[]{String.valueOf(userId)}) > 0;
                adminChanged = true;
            } else if (!wasAdmin && willAdmin) {
                String guid = newAdminGuid();
                SQLiteDatabase g = openGlobal();
                try {
                    if (globalAdminNameExists(g, clean, null)) return false;
                    AdminRow a = new AdminRow();
                    a.guid = guid;
                    a.name = clean;
                    a.pin = hash;
                    a.pinSalt = salt;
                    a.active = active ? 1 : 0;
                    a.biometricEnabled = old.biometricEnabled ? 1 : 0;
                    a.permissions = perms;
                    a.createdAt = old.createdAt == null || old.createdAt.trim().isEmpty() ? now : old.createdAt;
                    a.updatedAt = now;
                    a.lastLogin = old.lastLogin == null ? "" : old.lastLogin;
                    if (insertGlobalAdmin(g, a) <= 0) return false;
                } finally {
                    g.close();
                }
                ContentValues v = new ContentValues();
                v.put("name", clean);
                v.put("user_type_id", typeId);
                v.put("active", active ? 1 : 0);
                v.put("admin_guid", guid);
                if (changePin) {
                    v.put("pin", hash);
                    v.put("pin_salt", salt);
                }
                if (permissionsJson != null && !permissionsJson.trim().isEmpty()) {
                    v.put("permissions", permissionsJson.trim());
                }
                v.put("updated_at", now);
                ok = db.update("users_uninvent", v, "id=?", new String[]{String.valueOf(userId)}) > 0;
                adminChanged = true;
            } else {
                ContentValues v = new ContentValues();
                v.put("name", clean);
                v.put("user_type_id", typeId);
                v.put("active", active ? 1 : 0);
                if (changePin) {
                    v.put("pin", hash);
                    v.put("pin_salt", salt);
                }
                if (permissionsJson != null && !permissionsJson.trim().isEmpty()) {
                    v.put("permissions", permissionsJson.trim());
                }
                v.put("updated_at", now);
                ok = db.update("users_uninvent", v, "id=?", new String[]{String.valueOf(userId)}) > 0;
            }
        } finally {
            db.close();
        }
        if (adminChanged) syncAdminsAllBusinesses();
        return ok;
    }

    public boolean deleteUser(long userId) {
        if (userId <= 0) return false;
        SQLiteDatabase db = open();
        boolean wasAdmin = false;
        boolean ok = false;
        try {
            UserRow old = readUserRow(db, userId);
            if (old == null) return false;
            wasAdmin = "administrador".equals(old.typeCode) || (old.adminGuid != null && !old.adminGuid.trim().isEmpty());
            if (wasAdmin) {
                SQLiteDatabase g = openGlobal();
                try {
                    String guid = old.adminGuid == null ? "" : old.adminGuid.trim();
                    if (guid.isEmpty()) {
                        AdminRow byName = findGlobalAdminByName(g, old.name);
                        if (byName != null) guid = byName.guid;
                    }
                    if (!guid.isEmpty()) deleteGlobalAdminByGuid(g, guid);
                } finally {
                    g.close();
                }
            }
            ok = db.delete("users_uninvent", "id=?", new String[]{String.valueOf(userId)}) > 0;
        } finally {
            db.close();
        }
        if (wasAdmin) syncAdminsAllBusinesses();
        return ok;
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
            String now = now();
            ContentValues v = new ContentValues();
            v.put("pin", hashPin(pin, salt));
            v.put("pin_salt", salt);
            v.put("updated_at", now);
            db.update("users_uninvent", v, "id=?", new String[]{String.valueOf(userId)});
            UserRow row = readUserRow(db, userId);
            if (row != null && row.adminGuid != null && !row.adminGuid.trim().isEmpty()) {
                SQLiteDatabase g = openGlobal();
                try {
                    AdminRow a = findGlobalAdminByGuid(g, row.adminGuid);
                    if (a != null) {
                        a.pin = hashPin(pin, salt);
                        a.pinSalt = salt;
                        a.updatedAt = now;
                        updateGlobalAdmin(g, a);
                    }
                } finally {
                    g.close();
                }
            }
        } catch (Exception ignored) {
        } finally {
            db.close();
        }
    }

    /** Verifica el PIN de cualquier administrador activo (global). */
    public boolean verifyAdminPin(String pin) {
        if (pin == null || !pin.matches("\\d{6}")) return false;
        SQLiteDatabase g = openGlobal();
        try {
            List<AdminRow> admins = readGlobalAdmins(g);
            for (AdminRow a : admins) {
                if (a == null || a.active == 0) continue;
                boolean ok = false;
                if (a.pinSalt != null && !a.pinSalt.trim().isEmpty()) {
                    ok = verifyPin(pin, a.pinSalt, a.pin);
                } else if (isLegacyHash(a.pin)) {
                    ok = constantTimeEquals(legacyHash(pin), a.pin);
                }
                if (ok) return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        } finally {
            g.close();
        }
    }

    /** Verifica nombre de usuario exacto + PIN de un administrador activo. */
    public boolean verifyAdminCredentials(String name, String pin) {
        if (name == null || name.trim().isEmpty() || pin == null || !pin.matches("\\d{6}")) {
            return false;
        }
        String wanted = name.trim();
        SQLiteDatabase g = openGlobal();
        try {
            AdminRow a = findGlobalAdminByName(g, wanted);
            if (a == null || a.active == 0 || !a.name.trim().toUpperCase(java.util.Locale.ROOT).equals(wanted.toUpperCase(java.util.Locale.ROOT))) {
                return false;
            }
            boolean ok = false;
            if (a.pinSalt != null && !a.pinSalt.trim().isEmpty()) {
                ok = verifyPin(pin, a.pinSalt, a.pin);
            } else if (isLegacyHash(a.pin)) {
                ok = constantTimeEquals(legacyHash(pin), a.pin);
            }
            return ok;
        } catch (Exception e) {
            return false;
        } finally {
            g.close();
        }
    }

    public void touchLogin(long userId) {
        if (userId <= 0) return;
        SQLiteDatabase db = open();
        try {
            String now = now();
            ContentValues v = new ContentValues();
            v.put("last_login", now);
            db.update("users_uninvent", v, "id=?", new String[]{String.valueOf(userId)});
            UserRow row = readUserRow(db, userId);
            if (row != null && row.adminGuid != null && !row.adminGuid.trim().isEmpty()) {
                SQLiteDatabase g = openGlobal();
                try {
                    AdminRow a = findGlobalAdminByGuid(g, row.adminGuid);
                    if (a != null) {
                        a.lastLogin = now;
                        updateGlobalAdmin(g, a);
                    }
                } finally {
                    g.close();
                }
            }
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

    /** Indica si el usuario con la sesion actual es administrador. */
    public static boolean isCurrentUserAdmin(Context context) {
        if (context == null) return false;
        User u = currentUser(context);
        if (u == null || !u.active) return false;
        return "administrador".equals(u.typeCode);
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
