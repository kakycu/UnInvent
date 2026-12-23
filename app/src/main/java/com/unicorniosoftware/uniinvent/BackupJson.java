package com.unicorniosoftware.uniinvent;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.util.Base64;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

/** Respaldo completo en JSON: datos, imágenes en base64, usuarios y ajustes. */
public final class BackupJson {
    public static final String FORMAT = "uninvent-backup";
    private static final String PREFS_CONFIG = "config";
    private static final String PREFS_APP = "uniinvent_prefs";

    private static final String[] TABLES = {
            "categories", "products", "customers", "sales", "debts", "debt_payments",
            "user_types", "users_uninvent"
    };
    private static final String[] DELETE_ORDER = {
            "debt_payments", "debts", "sales", "customers", "products", "categories",
            "users_uninvent", "user_types"
    };
    private static final String[] INSERT_ORDER = TABLES;

    public static class Result {
        public int products;
        public int categories;
        public int sales;
        public int customers;
        public int debts;
        public int payments;
        public int users;
        public int userTypes;
        public int images;
        public int settings;
    }

    private BackupJson() {
    }

    private static void ensureTables(Context context) {
        ProductImages.ensureColumn(context);
        UserStore store = UserStore.get(context);
        store.userTypes();
        store.users();
    }

    // ==================== EXPORTAR ====================

    public static Result exportToUri(Context context, Uri uri) throws Exception {
        if (uri == null) {
            throw new Exception("No se seleccionó ningún archivo.");
        }
        Result result = new Result();
        String json = buildJson(context, result);
        OutputStream out = context.getContentResolver().openOutputStream(uri);
        if (out == null) {
            throw new Exception("No se pudo abrir el archivo de destino.");
        }
        try {
            out.write(json.getBytes(StandardCharsets.UTF_8));
            out.flush();
        } finally {
            out.close();
        }
        return result;
    }

    private static String buildJson(Context context, Result result) throws Exception {
        ensureTables(context);
        SQLiteDatabase db = Db.get(context).getWritableDatabase();

        JSONObject root = new JSONObject();
        root.put("app", "UnInvent");
        root.put("format", FORMAT);
        root.put("version", 1);
        root.put("exported_at", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()));
        root.put("db_version", db.getVersion());

        JSONObject tables = new JSONObject();
        for (String table : TABLES) {
            JSONArray rows = dumpTable(db, table);
            tables.put(table, rows);
            if ("products".equals(table)) result.products = rows.length();
            else if ("categories".equals(table)) result.categories = rows.length();
            else if ("sales".equals(table)) result.sales = rows.length();
            else if ("customers".equals(table)) result.customers = rows.length();
            else if ("debts".equals(table)) result.debts = rows.length();
            else if ("debt_payments".equals(table)) result.payments = rows.length();
            else if ("users_uninvent".equals(table)) result.users = rows.length();
            else if ("user_types".equals(table)) result.userTypes = rows.length();
        }
        root.put("tables", tables);
        root.put("images", dumpImages(context, result));
        root.put("settings", dumpSettings(context, result));
        return root.toString();
    }

    private static JSONArray dumpTable(SQLiteDatabase db, String table) throws Exception {
        JSONArray rows = new JSONArray();
        Cursor c = db.rawQuery("SELECT * FROM " + table, null);
        try {
            String[] cols = c.getColumnNames();
            while (c.moveToNext()) {
                JSONObject row = new JSONObject();
                for (int i = 0; i < cols.length; i++) {
                    int type = c.getType(i);
                    if (type == Cursor.FIELD_TYPE_NULL) {
                        row.put(cols[i], JSONObject.NULL);
                    } else if (type == Cursor.FIELD_TYPE_INTEGER) {
                        row.put(cols[i], c.getLong(i));
                    } else if (type == Cursor.FIELD_TYPE_FLOAT) {
                        row.put(cols[i], c.getDouble(i));
                    } else if (type == Cursor.FIELD_TYPE_BLOB) {
                        row.put(cols[i], Base64.encodeToString(c.getBlob(i), Base64.NO_WRAP));
                    } else {
                        row.put(cols[i], c.getString(i));
                    }
                }
                rows.put(row);
            }
        } finally {
            c.close();
        }
        return rows;
    }

    private static JSONObject dumpImages(Context context, Result result) throws Exception {
        JSONObject images = new JSONObject();
        File[] files = ProductImages.folder(context).listFiles();
        if (files == null) {
            return images;
        }
        for (File file : files) {
            if (file == null || !file.isFile()) {
                continue;
            }
            byte[] data = readFile(file);
            if (data.length == 0) {
                continue;
            }
            images.put(file.getName(), Base64.encodeToString(data, Base64.NO_WRAP));
            result.images++;
        }
        return images;
    }

    private static JSONObject dumpSettings(Context context, Result result) throws Exception {
        JSONObject settings = new JSONObject();
        SharedPreferences prefs = context.getSharedPreferences(PREFS_CONFIG, Context.MODE_PRIVATE);
        Map<String, ?> all = prefs.getAll();
        for (Map.Entry<String, ?> entry : all.entrySet()) {
            Object value = entry.getValue();
            if (value == null) {
                continue;
            }
            JSONObject item = new JSONObject();
            if (value instanceof Boolean) {
                item.put("t", "b");
                item.put("v", value);
            } else if (value instanceof Integer) {
                item.put("t", "i");
                item.put("v", value);
            } else if (value instanceof Long) {
                item.put("t", "l");
                item.put("v", value);
            } else if (value instanceof Float) {
                item.put("t", "f");
                item.put("v", ((Float) value).doubleValue());
            } else if (value instanceof String) {
                item.put("t", "s");
                item.put("v", value);
            } else {
                continue;
            }
            settings.put(entry.getKey(), item);
            result.settings++;
        }
        SharedPreferences app = context.getSharedPreferences(PREFS_APP, Context.MODE_PRIVATE);
        String theme = app.getString("theme_mode", null);
        if (theme != null) {
            JSONObject item = new JSONObject();
            item.put("t", "s");
            item.put("v", theme);
            settings.put("theme_mode", item);
            result.settings++;
        }
        return settings;
    }

    // ==================== IMPORTAR ====================

    public static Result importFrom(Context context, Uri uri) throws Exception {
        if (uri == null) {
            throw new Exception("No se seleccionó ningún archivo.");
        }
        InputStream in = context.getContentResolver().openInputStream(uri);
        if (in == null) {
            throw new Exception("No se pudo abrir el archivo.");
        }
        byte[] data;
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                bos.write(buffer, 0, read);
            }
            data = bos.toByteArray();
        } finally {
            in.close();
        }

        JSONObject root;
        try {
            root = new JSONObject(new String(data, StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new Exception("El archivo no es un respaldo JSON válido.");
        }
        if (!FORMAT.equals(root.optString("format"))) {
            throw new Exception("El archivo no es un respaldo válido de UnInvent.");
        }
        JSONObject tables = root.optJSONObject("tables");
        if (tables == null) {
            throw new Exception("El respaldo no contiene datos de UnInvent.");
        }

        Result result = new Result();
        ensureTables(context);
        SQLiteDatabase db = Db.get(context).getWritableDatabase();
        db.beginTransaction();
        try {
            for (String table : DELETE_ORDER) {
                if (tables.has(table)) {
                    db.delete(table, null, null);
                }
            }
            for (String table : INSERT_ORDER) {
                JSONArray rows = tables.optJSONArray(table);
                if (rows == null) {
                    continue;
                }
                for (int i = 0; i < rows.length(); i++) {
                    JSONObject row = rows.optJSONObject(i);
                    if (row == null) {
                        continue;
                    }
                    ContentValues values = valuesFrom(row);
                    if (values.size() > 0) {
                        db.insertWithOnConflict(table, null, values, SQLiteDatabase.CONFLICT_REPLACE);
                    }
                }
                if ("products".equals(table)) result.products = rows.length();
                else if ("categories".equals(table)) result.categories = rows.length();
                else if ("sales".equals(table)) result.sales = rows.length();
                else if ("customers".equals(table)) result.customers = rows.length();
                else if ("debts".equals(table)) result.debts = rows.length();
                else if ("debt_payments".equals(table)) result.payments = rows.length();
                else if ("users_uninvent".equals(table)) result.users = rows.length();
                else if ("user_types".equals(table)) result.userTypes = rows.length();
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }

        result.images = restoreImages(context, root.optJSONObject("images"));
        result.settings = restoreSettings(context, root.optJSONObject("settings"));
        return result;
    }

    private static ContentValues valuesFrom(JSONObject row) throws Exception {
        ContentValues values = new ContentValues();
        Iterator<String> keys = row.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            if (row.isNull(key)) {
                values.putNull(key);
                continue;
            }
            Object value = row.get(key);
            if (value instanceof Boolean) {
                values.put(key, ((Boolean) value).booleanValue() ? 1 : 0);
            } else if (value instanceof Integer || value instanceof Long) {
                values.put(key, ((Number) value).longValue());
            } else if (value instanceof Number) {
                values.put(key, ((Number) value).doubleValue());
            } else {
                values.put(key, String.valueOf(value));
            }
        }
        return values;
    }

    private static int restoreImages(Context context, JSONObject images) {
        if (images == null) {
            return 0;
        }
        int count = 0;
        File dir = ProductImages.folder(context);
        File[] old = dir.listFiles();
        if (old != null) {
            for (File file : old) {
                if (file != null && file.isFile()) {
                    try {
                        file.delete();
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        Iterator<String> keys = images.keys();
        while (keys.hasNext()) {
            String name = keys.next();
            String safe = new File(name == null ? "" : name).getName();
            if (safe.isEmpty() || ".".equals(safe) || "..".equals(safe)) {
                continue;
            }
            try {
                String encoded = images.optString(name, "");
                if (encoded.trim().isEmpty()) {
                    continue;
                }
                byte[] bytes = Base64.decode(encoded, Base64.DEFAULT);
                if (bytes.length == 0) {
                    continue;
                }
                File target = new File(dir, safe);
                FileOutputStream out = new FileOutputStream(target);
                try {
                    out.write(bytes);
                    out.flush();
                } finally {
                    out.close();
                }
                count++;
            } catch (Exception ignored) {
            }
        }
        return count;
    }

    private static int restoreSettings(Context context, JSONObject settings) {
        if (settings == null) {
            return 0;
        }
        int count = 0;
        SharedPreferences prefs = context.getSharedPreferences(PREFS_CONFIG, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        SharedPreferences app = context.getSharedPreferences(PREFS_APP, Context.MODE_PRIVATE);
        SharedPreferences.Editor appEditor = app.edit();
        Iterator<String> keys = settings.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            JSONObject item = settings.optJSONObject(key);
            if (item == null) {
                continue;
            }
            String type = item.optString("t", "s");
            if ("theme_mode".equals(key)) {
                appEditor.putString(key, item.optString("v", "dark"));
                count++;
                continue;
            }
            if ("b".equals(type)) {
                editor.putBoolean(key, item.optBoolean("v", false));
            } else if ("i".equals(type)) {
                editor.putInt(key, item.optInt("v", 0));
            } else if ("l".equals(type)) {
                editor.putLong(key, item.optLong("v", 0L));
            } else if ("f".equals(type)) {
                editor.putFloat(key, (float) item.optDouble("v", 0.0d));
            } else {
                editor.putString(key, item.optString("v", ""));
            }
            count++;
        }
        editor.commit();
        appEditor.commit();
        return count;
    }

    private static byte[] readFile(File file) throws Exception {
        FileInputStream in = new FileInputStream(file);
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                bos.write(buffer, 0, read);
            }
            return bos.toByteArray();
        } finally {
            in.close();
        }
    }
}
