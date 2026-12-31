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
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;

/** Respaldo completo en JSON: datos, imágenes en base64, usuarios y ajustes. */
public final class BackupJson {
    public static final String FORMAT = "uninvent-backup";
    /** Formato de respaldo general: incluye todos los negocios en un solo archivo. */
    public static final String FORMAT_ALL = "uninvent-backup-all";
    private static final String PREFS_APP = "uniinvent_prefs";
    // Claves de uniinvent_prefs que no viajan en el respaldo: la sesion abierta
    // y la cache del build instalado (las dos son propias de cada dispositivo).
    private static final String[] APP_PREFS_SKIP = {"current_user_id", "installed_build"};
    private static final byte[] MAGIC = "UNIBK1".getBytes(java.nio.charset.StandardCharsets.US_ASCII);

    private static final String[] TABLES = {
            "categories", "products", "customers", "sales", "debts", "debt_payments",
            "cash_sessions", "cash_expenses", "cash_moves", "report_closures",
            "user_types", "users_uninvent"
    };
    private static final String[] DELETE_ORDER = {
            "cash_expenses", "cash_moves", "report_closures", "cash_sessions",
            "debt_payments", "debts", "sales", "customers", "products", "categories",
            "users_uninvent", "user_types"
    };
    private static final String[] INSERT_ORDER = TABLES;

    public interface ProgressListener {
        void onProgress(int percent);
    }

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
        public int businesses;
    }

    /** Metadatos de un archivo de respaldo, leidos antes de restaurar. */
    public static class Info {
        public String businessId = "";
        public String businessName = "";
        public String exportedAt = "";
        public boolean allBusinesses;
        public int businessCount;
    }

    /** Reparte un tramo de progreso entre unidades reales de trabajo. */
    private static final class Phase {
        private final ProgressListener listener;
        private final int from;
        private final int to;
        private final long total;
        private long done;

        Phase(ProgressListener listener, int from, int to, long total) {
            this.listener = listener;
            this.from = from;
            this.to = to;
            this.total = Math.max(0L, total);
        }

        void step(long amount) {
            this.done += Math.max(0L, amount);
            emit();
        }

        void complete() {
            this.done = this.total;
            emit();
        }

        private void emit() {
            if (this.listener == null) {
                return;
            }
            int percent;
            if (this.total <= 0L) {
                percent = this.to;
            } else {
                long clamped = Math.min(this.done, this.total);
                percent = this.from + (int) (((long) (this.to - this.from)) * clamped / this.total);
            }
            report(this.listener, percent);
        }
    }

    private static void report(ProgressListener listener, int percent) {
        if (listener == null) {
            return;
        }
        listener.onProgress(Math.max(0, Math.min(100, percent)));
    }

    private BackupJson() {
    }

    private static void ensureTables(Context context) {
        Db.get(context).getWritableDatabase();
        ProductImages.ensureColumn(context);
        UserStore store = UserStore.get(context);
        store.userTypes();
        store.users();
    }

    // ==================== EXPORTAR ====================

    /** Compresion gzip opcional y cifrado AES-256 opcional; devuelve los bytes listos para escribir. */
    private static byte[] packPayload(String json, boolean compress, String password) throws Exception {
        byte[] jsonBytes = json.getBytes(StandardCharsets.UTF_8);
        byte[] payload;
        if (compress) {
            ByteArrayOutputStream gz = new ByteArrayOutputStream();
            GZIPOutputStream gout = new GZIPOutputStream(gz);
            gout.write(jsonBytes);
            gout.finish();
            gout.close();
            payload = gz.toByteArray();
        } else {
            payload = jsonBytes;
        }
        return (password != null && !password.trim().isEmpty())
                ? encrypt(payload, password.trim()) : payload;
    }

    private static void writeBytes(Context context, Uri uri, byte[] outBytes, ProgressListener listener,
                                   int from, int to) throws Exception {
        OutputStream raw = context.getContentResolver().openOutputStream(uri);
        if (raw == null) {
            throw new Exception("No se pudo abrir el archivo de destino.");
        }
        Phase writePhase = new Phase(listener, from, to, outBytes.length);
        try {
            int offset = 0;
            while (offset < outBytes.length) {
                int count = Math.min(8192, outBytes.length - offset);
                raw.write(outBytes, offset, count);
                offset += count;
                writePhase.step(count);
            }
            raw.flush();
        } finally {
            raw.close();
        }
    }

    /**
     * Exporta TODOS los negocios (activos y archivados) en un solo archivo general.
     * Incluye datos, imagenes, ajustes de cada negocio y las preferencias de la app.
     */
    public static Result exportAllToUri(Context context, Uri uri, boolean compress, String password,
                                        ProgressListener listener) throws Exception {
        if (uri == null) {
            throw new Exception("No se seleccionó ningún archivo.");
        }
        Result result = new Result();
        report(listener, 0);
        java.util.List<BusinessManager.Business> businesses = BusinessManager.list(context);
        JSONObject root = new JSONObject();
        root.put("app", "UnInvent");
        root.put("format", FORMAT_ALL);
        root.put("version", 1);
        root.put("exported_at", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()));
        root.put("db_version", 12);
        root.put("business_count", businesses.size());
        JSONArray arr = new JSONArray();
        final int count = Math.max(1, businesses.size());
        for (int i = 0; i < businesses.size(); i++) {
            final BusinessManager.Business b = businesses.get(i);
            final int base = i * 86 / count;
            final int span = Math.max(1, 86 / count);
            Result one = new Result();
            String json = buildJsonFor(context, b.id, one, new ProgressListener() {
                @Override
                public void onProgress(int percent) {
                    report(listener, base + (int) ((long) span * Math.max(0, Math.min(100, percent)) / 100L));
                }
            });
            JSONObject parsed = new JSONObject(json);
            JSONObject item = new JSONObject();
            item.put("business_id", b.id);
            item.put("business_name", b.name);
            item.put("business_type", b.type);
            item.put("archived", b.archived);
            item.put("created", b.created);
            item.put("tables", parsed.optJSONObject("tables"));
            item.put("images", parsed.optJSONObject("images"));
            item.put("settings", parsed.optJSONObject("settings"));
            arr.put(item);
            result.products += one.products;
            result.categories += one.categories;
            result.sales += one.sales;
            result.customers += one.customers;
            result.debts += one.debts;
            result.payments += one.payments;
            result.users += one.users;
            result.userTypes += one.userTypes;
            result.images += one.images;
            result.settings += one.settings;
        }
        root.put("businesses", arr);
        int appPrefsCount = Math.max(1, context.getSharedPreferences(PREFS_APP, Context.MODE_PRIVATE).getAll().size());
        Phase appPrefsPhase = new Phase(listener, 86, 90, appPrefsCount);
        root.put("app_prefs", dumpAppPrefs(context, result, appPrefsPhase));
        appPrefsPhase.complete();
        byte[] outBytes = packPayload(root.toString(), compress, password);
        writeBytes(context, uri, outBytes, listener, 90, 100);
        report(listener, 100);
        result.businesses = businesses.size();
        return result;
    }

    /** Lee el encabezado de un respaldo para saber a que negocio pertenece, antes de restaurar. */
    public static Info inspect(Context context, Uri uri, String password) throws Exception {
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
        data = decodePayload(data, password);
        JSONObject root = parseRoot(data);
        Info info = new Info();
        info.allBusinesses = FORMAT_ALL.equals(root.optString("format"));
        info.businessId = root.optString("business_id", "");
        info.businessName = root.optString("business_name", "");
        info.exportedAt = root.optString("exported_at", "");
        info.businessCount = root.optInt("business_count", 0);
        if (info.allBusinesses) {
            JSONArray arr = root.optJSONArray("businesses");
            if (arr != null) {
                info.businessCount = arr.length();
            }
        }
        return info;
    }

    public static Result exportToUri(Context context, Uri uri) throws Exception {
        return exportToUri(context, uri, true, null, null);
    }

    public static Result exportToUri(Context context, Uri uri, ProgressListener listener) throws Exception {
        return exportToUri(context, uri, true, null, listener);
    }

    public static Result exportToUri(Context context, Uri uri, boolean compress, ProgressListener listener) throws Exception {
        return exportToUri(context, uri, compress, null, listener);
    }

    /**
     * Exporta el respaldo completo. Si {@code compress} es true se guarda en gzip
     * (.json.gz); si es false se guarda como JSON plano (.json). Si {@code password}
     * no es null ni vacío, el archivo se cifra con AES-256 (GCM) derivando la clave
     * de la contraseña mediante PBKDF2.
     */
    public static Result exportToUri(Context context, Uri uri, boolean compress, String password, ProgressListener listener) throws Exception {
        if (uri == null) {
            throw new Exception("No se seleccionó ningún archivo.");
        }
        Result result = new Result();
        report(listener, 0);
        String json = buildJson(context, result, listener);
        byte[] jsonBytes = json.getBytes(StandardCharsets.UTF_8);
        byte[] payload;
        if (compress) {
            ByteArrayOutputStream gz = new ByteArrayOutputStream();
            GZIPOutputStream gout = new GZIPOutputStream(gz);
            gout.write(jsonBytes);
            gout.finish();
            gout.close();
            payload = gz.toByteArray();
        } else {
            payload = jsonBytes;
        }
        byte[] outBytes = (password != null && !password.trim().isEmpty())
                ? encrypt(payload, password.trim()) : payload;
        OutputStream raw = context.getContentResolver().openOutputStream(uri);
        if (raw == null) {
            throw new Exception("No se pudo abrir el archivo de destino.");
        }
        Phase writePhase = new Phase(listener, 90, 100, outBytes.length);
        try {
            int offset = 0;
            while (offset < outBytes.length) {
                int count = Math.min(8192, outBytes.length - offset);
                raw.write(outBytes, offset, count);
                offset += count;
                writePhase.step(count);
            }
            raw.flush();
        } finally {
            raw.close();
        }
        report(listener, 100);
        return result;
    }

    /** Exporta el respaldo de un negocio concreto (activo o no) en formato JSON gzip. */
    public static Result exportBusinessToUri(Context context, String businessId, Uri uri, ProgressListener listener) throws Exception {
        return exportBusinessToUri(context, businessId, uri, true, null, listener);
    }

    /**
     * Exporta el respaldo de un negocio concreto. Usa el mismo formato que la
     * exportacion principal: compresion gzip opcional y cifrado AES-256 (GCM)
     * con contrasena opcional.
     */
    public static Result exportBusinessToUri(Context context, String businessId, Uri uri,
                                             boolean compress, String password,
                                             ProgressListener listener) throws Exception {
        if (uri == null) {
            throw new Exception("No se seleccion? ning?n archivo.");
        }
        String id = (businessId == null || businessId.trim().isEmpty())
                ? BusinessManager.activeId(context) : businessId;
        Result result = new Result();
        report(listener, 0);
        String json = buildJsonFor(context, id, result, listener);
        byte[] jsonBytes = json.getBytes(StandardCharsets.UTF_8);
        byte[] payload;
        if (compress) {
            ByteArrayOutputStream gz = new ByteArrayOutputStream();
            GZIPOutputStream gout = new GZIPOutputStream(gz);
            gout.write(jsonBytes);
            gout.finish();
            gout.close();
            payload = gz.toByteArray();
        } else {
            payload = jsonBytes;
        }
        byte[] outBytes = (password != null && !password.trim().isEmpty())
                ? encrypt(payload, password.trim()) : payload;
        OutputStream raw = context.getContentResolver().openOutputStream(uri);
        if (raw == null) {
            throw new Exception("No se pudo abrir el archivo de destino.");
        }
        Phase writePhase = new Phase(listener, 90, 100, outBytes.length);
        try {
            int offset = 0;
            while (offset < outBytes.length) {
                int count = Math.min(8192, outBytes.length - offset);
                raw.write(outBytes, offset, count);
                offset += count;
                writePhase.step(count);
            }
            raw.flush();
        } finally {
            raw.close();
        }
        report(listener, 100);
        return result;
    }

    private static String buildJson(Context context, Result result, ProgressListener listener) throws Exception {
        ensureTables(context);
        SQLiteDatabase db = Db.get(context).getWritableDatabase();
        return buildJsonWith(context, BusinessManager.activeId(context), db, result, listener);
    }

    private static String buildJsonFor(Context context, String businessId, Result result, ProgressListener listener) throws Exception {
        boolean active = BusinessManager.isActive(context, businessId);
        SQLiteDatabase db = null;
        boolean close = false;
        if (active) {
            ensureTables(context);
            db = Db.get(context).getWritableDatabase();
        } else {
            File dbFile = context.getDatabasePath(BusinessManager.dbName(context, businessId));
            if (dbFile != null && dbFile.exists()) {
                try {
                    db = SQLiteDatabase.openDatabase(dbFile.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
                    close = true;
                } catch (Exception ignored) {
                    db = null;
                }
            }
        }
        try {
            return buildJsonWith(context, businessId, db, result, listener);
        } finally {
            if (close && db != null) {
                try {
                    db.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private static String buildJsonWith(Context context, String businessId, SQLiteDatabase db, Result result, ProgressListener listener) throws Exception {
        JSONObject root = new JSONObject();
        root.put("app", "UnInvent");
        root.put("format", FORMAT);
        root.put("version", 1);
        root.put("exported_at", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()));
        root.put("db_version", db == null ? 12 : db.getVersion());
        root.put("business_id", businessId);
        root.put("business_name", BusinessManager.nameOf(context, businessId));
        root.put("business_type", BusinessManager.typeOf(context, businessId));

        long totalRows = 0L;
        for (String table : TABLES) {
            totalRows += countRows(db, table);
        }
        Phase rowsPhase = new Phase(listener, 0, 45, totalRows);
        JSONObject tables = new JSONObject();
        for (String table : TABLES) {
            JSONArray rows = dumpTable(db, table, rowsPhase);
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
        rowsPhase.complete();
        root.put("tables", tables);

        File[] imageFiles = ProductImages.folderFor(context, businessId).listFiles();
        long totalImageBytes = 0L;
        if (imageFiles != null) {
            for (File file : imageFiles) {
                if (file != null && file.isFile()) {
                    totalImageBytes += Math.max(0L, file.length());
                }
            }
        }
        Phase imagePhase = new Phase(listener, 45, 80, Math.max(totalImageBytes, 1L));
        root.put("images", dumpImages(context, result, imageFiles, imagePhase));
        imagePhase.complete();

        int settingsCount = BusinessManager.configPrefs(context, businessId).getAll().size();
        Map<String, ?> appPrefsAll = context.getSharedPreferences(PREFS_APP, Context.MODE_PRIVATE).getAll();
        for (String key : appPrefsAll.keySet()) {
            if (!isSkippedAppPref(key)) {
                settingsCount++;
            }
        }
        Phase settingsPhase = new Phase(listener, 80, 90, settingsCount);
        root.put("settings", dumpSettings(context, businessId, result, settingsPhase));
        root.put("app_prefs", dumpAppPrefs(context, result, settingsPhase));
        settingsPhase.complete();
        return root.toString();
    }

    private static boolean isSkippedAppPref(String key) {
        if (key == null) {
            return true;
        }
        for (String skip : APP_PREFS_SKIP) {
            if (skip.equals(key)) {
                return true;
            }
        }
        return false;
    }

    private static JSONObject prefItem(Object value) throws Exception {
        if (value == null) {
            return null;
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
            return null;
        }
        return item;
    }

    /**
     * Respaldado de uniinvent_prefs: opciones de actualizaciones y avisos
     * (auto_check_updates, stock_alerts_enabled, debt_alerts_enabled), papel de
     * recibo, impresora Bluetooth y demas preferencias de la app. theme_mode ya
     * se guarda en settings por compatibilidad, asi que aqui no se repite.
     */
    private static JSONObject dumpAppPrefs(Context context, Result result, Phase phase) throws Exception {
        JSONObject out = new JSONObject();
        SharedPreferences app = context.getSharedPreferences(PREFS_APP, Context.MODE_PRIVATE);
        for (Map.Entry<String, ?> entry : app.getAll().entrySet()) {
            String key = entry.getKey();
            if ("theme_mode".equals(key) || isSkippedAppPref(key)) {
                continue;
            }
            JSONObject item = prefItem(entry.getValue());
            if (item == null) {
                continue;
            }
            out.put(key, item);
            result.settings++;
            phase.step(1L);
        }
        return out;
    }

    private static long countRows(SQLiteDatabase db, String table) {
        if (db == null) {
            return 0L;
        }
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT COUNT(*) FROM " + table, null);
            return c.moveToFirst() ? c.getLong(0) : 0L;
        } catch (Exception e) {
            return 0L;
        } finally {
            if (c != null) {
                c.close();
            }
        }
    }

    private static JSONArray dumpTable(SQLiteDatabase db, String table, Phase phase) throws Exception {
        JSONArray rows = new JSONArray();
        if (db == null) {
            return rows;
        }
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
                phase.step(1L);
            }
        } finally {
            c.close();
        }
        return rows;
    }

    private static JSONObject dumpImages(Context context, Result result, File[] files, Phase phase) throws Exception {
        JSONObject images = new JSONObject();
        if (files == null) {
            return images;
        }
        for (File file : files) {
            if (file == null || !file.isFile()) {
                continue;
            }
            byte[] data = readFile(file);
            if (data.length > 0) {
                images.put(file.getName(), Base64.encodeToString(data, Base64.NO_WRAP));
                result.images++;
            }
            phase.step(Math.max(1L, file.length()));
        }
        return images;
    }

    private static JSONObject dumpSettings(Context context, String businessId, Result result, Phase phase) throws Exception {
        JSONObject settings = new JSONObject();
        SharedPreferences prefs = BusinessManager.configPrefs(context, businessId);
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
            phase.step(1L);
        }
        SharedPreferences app = context.getSharedPreferences(PREFS_APP, Context.MODE_PRIVATE);
        String theme = app.getString("theme_mode", null);
        if (theme != null) {
            JSONObject item = new JSONObject();
            item.put("t", "s");
            item.put("v", theme);
            settings.put("theme_mode", item);
            result.settings++;
            phase.step(1L);
        }
        return settings;
    }

    // ==================== IMPORTAR ====================

    public static Result importFrom(Context context, Uri uri) throws Exception {
        return importFrom(context, uri, null, null);
    }

    public static Result importFrom(Context context, Uri uri, ProgressListener listener) throws Exception {
        return importFrom(context, uri, listener, null);
    }

    public static Result importFrom(Context context, Uri uri, ProgressListener listener, String password) throws Exception {
        if (uri == null) {
            throw new Exception("No se seleccionó ningún archivo.");
        }
        report(listener, 0);
        InputStream in = context.getContentResolver().openInputStream(uri);
        if (in == null) {
            throw new Exception("No se pudo abrir el archivo.");
        }
        long totalSize = sizeOfUri(context, uri);
        byte[] data;
        Phase readPhase = new Phase(listener, 0, 10, totalSize);
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                bos.write(buffer, 0, read);
                readPhase.step(read);
            }
            data = bos.toByteArray();
        } finally {
            in.close();
        }
        readPhase.complete();

        data = decodePayload(data, password);
        JSONObject root = parseRoot(data);
        if (FORMAT_ALL.equals(root.optString("format"))) {
            throw new Exception("Este respaldo es general (contiene todos los negocios). Restáuralo desde Restaurar todo.");
        }
        JSONObject tables = root.optJSONObject("tables");
        if (tables == null) {
            throw new Exception("El respaldo no contiene datos de UnInvent.");
        }
        report(listener, 15);

        Result result = new Result();
        ensureTables(context);
        long totalRows = 0L;
        int deleteCount = 0;
        for (String table : INSERT_ORDER) {
            JSONArray rows = tables.optJSONArray(table);
            if (rows != null) {
                totalRows += rows.length();
            }
        }
        for (String table : DELETE_ORDER) {
            if (tables.has(table)) {
                deleteCount++;
            }
        }
        Phase deletePhase = new Phase(listener, 15, 20, deleteCount);
        Phase insertPhase = new Phase(listener, 20, 65, totalRows);
        SQLiteDatabase db = Db.get(context).getWritableDatabase();
        db.beginTransaction();
        try {
            for (String table : DELETE_ORDER) {
                if (tables.has(table)) {
                    db.delete(table, null, null);
                    deletePhase.step(1L);
                }
            }
            deletePhase.complete();
            for (String table : INSERT_ORDER) {
                JSONArray rows = tables.optJSONArray(table);
                if (rows == null) {
                    continue;
                }
                for (int i = 0; i < rows.length(); i++) {
                    JSONObject row = rows.optJSONObject(i);
                    if (row != null) {
                        ContentValues values = valuesFrom(row);
                        if (values.size() > 0) {
                            db.insertWithOnConflict(table, null, values, SQLiteDatabase.CONFLICT_REPLACE);
                        }
                    }
                    insertPhase.step(1L);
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
            insertPhase.complete();
            // Re-seed built-in user types that may be missing after an older/partial restore.
            try {
                UserStore.seedDefaultTypes(db);
            } catch (Exception ignored) {
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        // Los administradores son globales: tras restaurar, sincroniza el resto de negocios.
        try {
            UserStore.onDatabaseRestored(context);
        } catch (Exception ignored) {
        }

        JSONObject images = root.optJSONObject("images");
        Phase imagePhase = new Phase(listener, 65, 88, images == null ? 0 : images.length());
        result.images = restoreImages(context, images, imagePhase);
        imagePhase.complete();

        JSONObject settings = root.optJSONObject("settings");
        Phase settingsPhase = new Phase(listener, 88, 96, settings == null ? 0 : settings.length());
        result.settings = restoreSettings(context, settings, settingsPhase);
        settingsPhase.complete();

        JSONObject appPrefs = root.optJSONObject("app_prefs");
        Phase appPrefsPhase = new Phase(listener, 96, 100, appPrefs == null ? 0 : appPrefs.length());
        result.settings += restoreAppPrefs(context, appPrefs, appPrefsPhase);
        appPrefsPhase.complete();

        report(listener, 100);
        return result;
    }

    /**
     * Restaura un respaldo de un solo negocio EN EL NEGOCIO AL QUE PERTENECE
     * (segun el campo business_id del archivo). No reemplaza los datos del
     * negocio activo si el respaldo es de otro negocio: los demas negocios y sus
     * datos quedan intactos. Si el negocio del respaldo no existe en este
     * dispositivo, se crea con su nombre y se le restauran sus datos.
     */
    public static Result importBusinessFrom(Context context, Uri uri, ProgressListener listener, String password) throws Exception {
        if (uri == null) {
            throw new Exception("No se seleccionó ningún archivo.");
        }
        report(listener, 0);
        InputStream in = context.getContentResolver().openInputStream(uri);
        if (in == null) {
            throw new Exception("No se pudo abrir el archivo.");
        }
        long totalSize = sizeOfUri(context, uri);
        byte[] data;
        Phase readPhase = new Phase(listener, 0, 10, totalSize);
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                bos.write(buffer, 0, read);
                readPhase.step(read);
            }
            data = bos.toByteArray();
        } finally {
            in.close();
        }
        readPhase.complete();

        data = decodePayload(data, password);
        JSONObject root = parseRoot(data);
        if (FORMAT_ALL.equals(root.optString("format"))) {
            throw new Exception("Este respaldo es general (contiene todos los negocios). Restáuralo desde Restaurar todo.");
        }
        JSONObject tables = root.optJSONObject("tables");
        if (tables == null) {
            throw new Exception("El respaldo no contiene datos de UnInvent.");
        }
        report(listener, 12);

        String targetId = root.optString("business_id", "").trim();
        if (targetId.isEmpty()) {
            targetId = BusinessManager.activeId(context);
        }
        String backupName = root.optString("business_name", "").trim();
        if (backupName.isEmpty()) {
            backupName = BusinessManager.nameOf(context, targetId);
        }
        String backupType = root.optString("business_type", "").trim();
        if (backupType.isEmpty()) {
            backupType = BusinessManager.DEFAULT_TYPE;
        }
        if (BusinessManager.find(context, targetId) == null) {
            BusinessManager.upsertFromBackup(context, targetId, backupName,
                    backupType, false, 0L);
        }

        Result result = new Result();
        restoreBusinessData(context, targetId, tables, root.optJSONObject("images"),
                root.optJSONObject("settings"), result, listener, 12, 94);
        JSONObject appPrefs = root.optJSONObject("app_prefs");
        Phase appPrefsPhase = new Phase(listener, 94, 100, appPrefs == null ? 0 : appPrefs.length());
        result.settings += restoreAppPrefs(context, appPrefs, appPrefsPhase);
        appPrefsPhase.complete();
        if (BusinessManager.isActive(context, targetId)) {
            Db.reset();
        }
        report(listener, 100);
        return result;
    }

    /** Descifra si hace falta y descomprime gzip si hace falta. */
    private static byte[] decodePayload(byte[] data, String password) throws Exception {
        if (isEncryptedBytes(data)) {
            if (password == null || password.trim().isEmpty()) {
                throw new Exception("El respaldo está cifrado. Introduce la contraseña.");
            }
            data = decrypt(data, password.trim());
        }
        if (data.length >= 2 && (data[0] & 0xFF) == 0x1F && (data[1] & 0xFF) == 0x8B) {
            GZIPInputStream gz = new GZIPInputStream(new java.io.ByteArrayInputStream(data));
            ByteArrayOutputStream bos2 = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int r;
            while ((r = gz.read(buf)) != -1) {
                bos2.write(buf, 0, r);
            }
            gz.close();
            data = bos2.toByteArray();
        }
        return data;
    }

    private static JSONObject parseRoot(byte[] data) throws Exception {
        JSONObject root;
        try {
            root = new JSONObject(new String(data, StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new Exception("El archivo no es un respaldo JSON válido.");
        }
        String fmt = root.optString("format");
        if (!FORMAT.equals(fmt) && !FORMAT_ALL.equals(fmt)) {
            throw new Exception("El archivo no es un respaldo válido de UnInvent.");
        }
        return root;
    }

    /**
     * Restaura un respaldo general: crea o actualiza cada negocio con su base,
     * imagenes y ajustes, y restaura tambien las preferencias de la app.
     */
    public static Result importAllFrom(Context context, Uri uri, ProgressListener listener, String password) throws Exception {
        if (uri == null) {
            throw new Exception("No se seleccionó ningún archivo.");
        }
        report(listener, 0);
        InputStream in = context.getContentResolver().openInputStream(uri);
        if (in == null) {
            throw new Exception("No se pudo abrir el archivo.");
        }
        long totalSize = sizeOfUri(context, uri);
        byte[] data;
        Phase readPhase = new Phase(listener, 0, 5, totalSize);
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                bos.write(buffer, 0, read);
                readPhase.step(read);
            }
            data = bos.toByteArray();
        } finally {
            in.close();
        }
        readPhase.complete();
        data = decodePayload(data, password);
        JSONObject root = parseRoot(data);
        if (!FORMAT_ALL.equals(root.optString("format"))) {
            throw new Exception("Este respaldo es de un solo negocio. Restáuralo desde Restaurar (respaldo del negocio activo).");
        }
        JSONArray businesses = root.optJSONArray("businesses");
        if (businesses == null || businesses.length() == 0) {
            throw new Exception("El respaldo general no contiene negocios.");
        }
        report(listener, 8);
        Result result = new Result();
        result.businesses = businesses.length();
        int count = businesses.length();
        for (int i = 0; i < count; i++) {
            JSONObject item = businesses.optJSONObject(i);
            if (item == null) {
                continue;
            }
            int from = 8 + i * 84 / count;
            int to = 8 + (i + 1) * 84 / count;
            String id = item.optString("business_id", "").trim();
            if (id.isEmpty()) {
                id = BusinessManager.LEGACY_ID;
            }
            BusinessManager.upsertFromBackup(context, id,
                    item.optString("business_name", ""),
                    item.optString("business_type", BusinessManager.DEFAULT_TYPE),
                    item.optBoolean("archived", false),
                    item.optLong("created", 0L));
            restoreBusinessData(context, id, item.optJSONObject("tables"),
                    item.optJSONObject("images"), item.optJSONObject("settings"),
                    result, listener, from, to);
            report(listener, to);
        }
        JSONObject appPrefs = root.optJSONObject("app_prefs");
        Phase appPrefsPhase = new Phase(listener, 92, 100, appPrefs == null ? 0 : appPrefs.length());
        result.settings += restoreAppPrefs(context, appPrefs, appPrefsPhase);
        appPrefsPhase.complete();
        Db.reset();
        report(listener, 100);
        return result;
    }

    private static void restoreBusinessData(Context context, String businessId, JSONObject tables,
                                            JSONObject images, JSONObject settings, Result result,
                                            ProgressListener listener, int from, int to) throws Exception {
        boolean active = BusinessManager.isActive(context, businessId);
        SQLiteDatabase db;
        boolean close = false;
        if (active) {
            ensureTables(context);
            db = Db.get(context).getWritableDatabase();
        } else {
            File dbFile = context.getDatabasePath(BusinessManager.dbName(context, businessId));
            File parent = dbFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            db = SQLiteDatabase.openOrCreateDatabase(dbFile, null);
            close = true;
            Db.ensureSchema(db);
            UserStore.ensureSchema(db);
        }
        int span = Math.max(1, to - from);
        int tablesTo = from + span * 55 / 100;
        int imagesTo = from + span * 85 / 100;
        try {
            if (tables != null) {
                long totalRows = 0L;
                int deleteCount = 0;
                for (String table : INSERT_ORDER) {
                    JSONArray rows = tables.optJSONArray(table);
                    if (rows != null) {
                        totalRows += rows.length();
                    }
                }
                for (String table : DELETE_ORDER) {
                    if (tables.has(table)) {
                        deleteCount++;
                    }
                }
                Phase deletePhase = new Phase(listener, from, from + span * 10 / 100, deleteCount);
                Phase insertPhase = new Phase(listener, from + span * 10 / 100, tablesTo, totalRows);
                db.beginTransaction();
                try {
                    for (String table : DELETE_ORDER) {
                        if (tables.has(table)) {
                            db.delete(table, null, null);
                            deletePhase.step(1L);
                        }
                    }
                    deletePhase.complete();
                    for (String table : INSERT_ORDER) {
                        JSONArray rows = tables.optJSONArray(table);
                        if (rows == null) {
                            continue;
                        }
                        for (int i = 0; i < rows.length(); i++) {
                            JSONObject row = rows.optJSONObject(i);
                            if (row != null) {
                                ContentValues values = valuesFrom(row);
                                if (values.size() > 0) {
                                    db.insertWithOnConflict(table, null, values, SQLiteDatabase.CONFLICT_REPLACE);
                                }
                            }
                            insertPhase.step(1L);
                        }
                        addStats(result, table, rows.length());
                    }
                    insertPhase.complete();
                    try {
                        UserStore.seedDefaultTypes(db);
                    } catch (Exception ignored) {
                    }
                    db.setTransactionSuccessful();
                } finally {
                    db.endTransaction();
                }
            }
            Phase imagePhase = new Phase(listener, tablesTo, imagesTo, images == null ? 0 : images.length());
            result.images += restoreImagesTo(context, businessId, images, imagePhase);
            imagePhase.complete();
            if (settings != null) {
                result.settings += restoreSettingsFor(context, businessId, settings,
                        new Phase(listener, imagesTo, to, settings.length()));
            }
            if (active) {
                try {
                    UserStore.onDatabaseRestored(context);
                } catch (Exception ignored) {
                }
                BusinessManager.syncActiveNameFromConfig(context);
                BusinessManager.syncActiveTypeFromConfig(context);
            }
            report(listener, to);
        } finally {
            if (close) {
                try {
                    db.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private static void addStats(Result result, String table, int rows) {
        if ("products".equals(table)) result.products += rows;
        else if ("categories".equals(table)) result.categories += rows;
        else if ("sales".equals(table)) result.sales += rows;
        else if ("customers".equals(table)) result.customers += rows;
        else if ("debts".equals(table)) result.debts += rows;
        else if ("debt_payments".equals(table)) result.payments += rows;
        else if ("users_uninvent".equals(table)) result.users += rows;
        else if ("user_types".equals(table)) result.userTypes += rows;
    }

    private static long sizeOfUri(Context context, Uri uri) {
        Cursor c = null;
        try {
            c = context.getContentResolver().query(uri,
                    new String[]{android.provider.OpenableColumns.SIZE}, null, null, null);
            if (c != null && c.moveToFirst() && !c.isNull(0)) {
                return Math.max(0L, c.getLong(0));
            }
        } catch (Exception ignored) {
        } finally {
            if (c != null) {
                c.close();
            }
        }
        return 0L;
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

    private static int restoreImages(Context context, JSONObject images, Phase phase) {
        return restoreImagesTo(context, BusinessManager.activeId(context), images, phase);
    }

    private static int restoreImagesTo(Context context, String businessId, JSONObject images, Phase phase) {
        if (images == null) {
            return 0;
        }
        int count = 0;
        File dir = ProductImages.folderFor(context, businessId);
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
            try {
                if (safe.isEmpty() || ".".equals(safe) || "..".equals(safe)) {
                    continue;
                }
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
            } finally {
                phase.step(1L);
            }
        }
        return count;
    }

    private static int restoreSettings(Context context, JSONObject settings, Phase phase) {
        return restoreSettingsFor(context, BusinessManager.activeId(context), settings, phase);
    }

    private static int restoreSettingsFor(Context context, String businessId, JSONObject settings, Phase phase) {
        if (settings == null) {
            return 0;
        }
        int count = 0;
        SharedPreferences prefs = BusinessManager.configPrefs(context, businessId);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        SharedPreferences app = context.getSharedPreferences(PREFS_APP, Context.MODE_PRIVATE);
        SharedPreferences.Editor appEditor = app.edit();
        Iterator<String> keys = settings.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            if (phase != null) {
                phase.step(1L);
            }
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
        // El nombre del negocio no puede quedar vacio tras restaurar.
        String regName = BusinessManager.nameOf(context, businessId);
        if (!prefs.contains("business") || prefs.getString("business", "").trim().isEmpty()) {
            editor.putString("business", regName);
        }
        editor.commit();
        appEditor.commit();
        if (BusinessManager.isActive(context, businessId)) {
            BusinessManager.syncActiveNameFromConfig(context);
            BusinessManager.syncActiveTypeFromConfig(context);
        } else {
            try {
                String cfgName = prefs.getString("business", "");
                if (cfgName != null && !cfgName.trim().isEmpty() && !cfgName.trim().equals(regName)) {
                    BusinessManager.rename(context, businessId, cfgName.trim());
                }
            } catch (Exception ignored) {
            }
            String cfgType = prefs.getString("business_type", "");
            if (cfgType != null && !cfgType.trim().isEmpty()) {
                BusinessManager.setType(context, businessId, cfgType);
            }
        }
        return count;
    }

    /** Restaura las preferencias de la app (opciones de avisos, actualizaciones, etc.). */
    private static int restoreAppPrefs(Context context, JSONObject appPrefs, Phase phase) {
        if (appPrefs == null) {
            return 0;
        }
        int count = 0;
        SharedPreferences app = context.getSharedPreferences(PREFS_APP, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = app.edit();
        Iterator<String> keys = appPrefs.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            phase.step(1L);
            if (isSkippedAppPref(key)) {
                continue;
            }
            JSONObject item = appPrefs.optJSONObject(key);
            if (item == null) {
                continue;
            }
            String type = item.optString("t", "s");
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
        return count;
    }

    /** Indica si un archivo de respaldo está cifrado (por su firma). */
    public static boolean isEncrypted(Context context, Uri uri) {
        if (uri == null) return false;
        InputStream in = null;
        try {
            in = context.getContentResolver().openInputStream(uri);
            if (in == null) return false;
            byte[] head = new byte[MAGIC.length];
            int read = 0;
            while (read < head.length) {
                int r = in.read(head, read, head.length - read);
                if (r <= 0) break;
                read += r;
            }
            if (read < MAGIC.length) return false;
            for (int i = 0; i < MAGIC.length; i++) {
                if (head[i] != MAGIC[i]) return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        } finally {
            if (in != null) try { in.close(); } catch (Exception ignored) {}
        }
    }

    private static boolean isEncryptedBytes(byte[] data) {
        if (data == null || data.length < MAGIC.length) return false;
        for (int i = 0; i < MAGIC.length; i++) {
            if (data[i] != MAGIC[i]) return false;
        }
        return true;
    }

    private static byte[] encrypt(byte[] plain, String password) throws Exception {
        SecureRandom rnd = new SecureRandom();
        byte[] salt = new byte[16];
        rnd.nextBytes(salt);
        byte[] iv = new byte[12];
        rnd.nextBytes(iv);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 100000, 256);
        SecretKey tmp = factory.generateSecret(spec);
        SecretKeySpec key = new SecretKeySpec(tmp.getEncoded(), "AES");
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
        byte[] ct = cipher.doFinal(plain);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        bos.write(MAGIC);
        bos.write(salt);
        bos.write(iv);
        bos.write(ct);
        return bos.toByteArray();
    }

    private static byte[] decrypt(byte[] data, String password) throws Exception {
        if (data.length < MAGIC.length + 16 + 12 + 16) {
            throw new Exception("El archivo cifrado no es válido.");
        }
        byte[] salt = Arrays.copyOfRange(data, MAGIC.length, MAGIC.length + 16);
        byte[] iv = Arrays.copyOfRange(data, MAGIC.length + 16, MAGIC.length + 28);
        byte[] ct = Arrays.copyOfRange(data, MAGIC.length + 28, data.length);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 100000, 256);
            SecretKey tmp = factory.generateSecret(spec);
            SecretKeySpec key = new SecretKeySpec(tmp.getEncoded(), "AES");
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
            return cipher.doFinal(ct);
        } catch (Exception e) {
            throw new Exception("Contraseña incorrecta o archivo dañado.");
        }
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
