package com.unicorniosoftware.uniinvent;

import android.content.Context;
import android.content.SharedPreferences;
import java.io.File;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Registro de negocios y resolucion de almacenamiento aislado por negocio.
 *
 * El negocio "principal" conserva los archivos historicos (uniinvent.db,
 * preferencias "config" y carpeta product_images). Cada negocio nuevo usa su
 * propia base SQLite, sus propias preferencias de ajustes y su propia carpeta
 * de imagenes, de modo que todos los datos quedan separados.
 */
public final class BusinessManager {
    public static final String LEGACY_ID = "principal";
    public static final String LEGACY_DB = "uniinvent.db";
    public static final String DEFAULT_NAME = "Mi negocio";

    private static final String REG_PREFS = "business_registry";
    private static final String KEY_REGISTRY = "registry";
    private static final String LEGACY_CONFIG = "config";

    public static final String DEFAULT_TYPE = "tienda";

    /** Tipo de negocio con su icono FontAwesome para el selector. */
    public static final class BusinessType {
        public final String code;
        public final String label;
        public final String icon;

        public BusinessType(String code, String label, String icon) {
            this.code = code;
            this.label = label;
            this.icon = icon;
        }
    }

    private static final BusinessType[] TYPES = {
            new BusinessType("tienda", "Tienda / Kiosco", ""),
            new BusinessType("panaderia", "Panadería", ""),
            new BusinessType("cafeteria", "Cafetería", ""),
            new BusinessType("minimarket", "Minimarket", ""),
            new BusinessType("ropa", "Ropa y calzado", ""),
            new BusinessType("salud", "Salud / Farmacia", ""),
            new BusinessType("restaurante", "Restaurante / Comida", ""),
            new BusinessType("belleza", "Belleza / Peluquería", ""),
            new BusinessType("ferreteria", "Ferretería", ""),
            new BusinessType("electronica", "Electrónica", ""),
            new BusinessType("servicios", "Servicios", ""),
            new BusinessType("otros", "Otros", "")
    };

    public static final class Business {
        public String id = "";
        public String name = "";
        public boolean archived;
        public long created;
        public String type = DEFAULT_TYPE;

        public Business() {
        }

        public Business(String id, String name, boolean archived, long created) {
            this.id = id;
            this.name = name;
            this.archived = archived;
            this.created = created;
        }
    }

    private BusinessManager() {
    }

    // ==================== Almacenamiento por negocio ====================

    public static String configPrefsName(String id) {
        return LEGACY_ID.equals(id) ? LEGACY_CONFIG : "config_" + id;
    }

    public static SharedPreferences configPrefs(Context context, String id) {
        String safe = (id == null || id.trim().isEmpty()) ? LEGACY_ID : id;
        return context.getApplicationContext().getSharedPreferences(configPrefsName(safe), Context.MODE_PRIVATE);
    }

    public static SharedPreferences configPrefs(Context context) {
        return configPrefs(context, activeId(context));
    }

    public static String dbNameFor(String id) {
        return LEGACY_ID.equals(id) ? LEGACY_DB : "uniinvent_" + id + ".db";
    }

    public static String dbName(Context context, String id) {
        return dbNameFor(id == null || id.trim().isEmpty() ? LEGACY_ID : id);
    }

    public static String dbName(Context context) {
        return dbNameFor(activeId(context));
    }

    public static String imagesFolderName(String id) {
        return LEGACY_ID.equals(id) ? ProductImages.FOLDER : ProductImages.FOLDER + "_" + id;
    }

    public static String imagesFolderName(Context context, String id) {
        return imagesFolderName(id == null || id.trim().isEmpty() ? LEGACY_ID : id);
    }

    public static String imagesFolderName(Context context) {
        return imagesFolderName(activeId(context));
    }

    public static String backupImagesFolderName(String id) {
        return LEGACY_ID.equals(id) ? "product_image_backups" : "product_image_backups_" + id;
    }

    public static String backupImagesFolderName(Context context, String id) {
        return backupImagesFolderName(id == null || id.trim().isEmpty() ? LEGACY_ID : id);
    }

    // ==================== Registro ====================

    /** Devuelve la lista del registro aceptando tambien la clave antigua "list". */
    private static JSONArray registryList(JSONObject reg) {
        if (reg == null) {
            return null;
        }
        JSONArray lista = reg.optJSONArray("lista");
        return lista != null ? lista : reg.optJSONArray("list");
    }

    private static synchronized JSONObject loadRegistry(Context context) {
        SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(REG_PREFS, Context.MODE_PRIVATE);
        JSONObject reg = null;
        try {
            String raw = prefs.getString(KEY_REGISTRY, null);
            if (raw != null && !raw.trim().isEmpty()) {
                reg = new JSONObject(raw);
            }
        } catch (Exception ignored) {
        }
        JSONArray list = reg == null ? null : registryList(reg);
        if (reg == null || list == null || list.length() == 0) {
            String name = DEFAULT_NAME;
            try {
                String legacy = configPrefs(context, LEGACY_ID).getString("business", "");
                if (legacy != null && !legacy.trim().isEmpty()) {
                    name = legacy.trim();
                }
            } catch (Exception ignored) {
            }
            reg = new JSONObject();
            list = new JSONArray();
            try {
                JSONObject item = new JSONObject();
                item.put("id", LEGACY_ID);
                item.put("nombre", name);
                item.put("archivado", false);
                item.put("creado", System.currentTimeMillis());
                item.put("tipo", typeInfo(configPrefs(context, LEGACY_ID).getString("business_type", DEFAULT_TYPE)).code);
                list.put(item);
                reg.put("activo", LEGACY_ID);
                reg.put("lista", list);
            } catch (Exception ignored) {
            }
            saveRegistry(context, reg);
        }
        String active = reg.optString("activo", LEGACY_ID);
        int activeIndex = -1;
        int firstOpen = -1;
        for (int i = 0; i < list.length(); i++) {
            JSONObject item = list.optJSONObject(i);
            if (item == null) {
                continue;
            }
            if (active.equals(item.optString("id", ""))) {
                activeIndex = i;
            }
            if (firstOpen < 0 && !item.optBoolean("archivado", false)) {
                firstOpen = i;
            }
        }
        boolean activeArchived = activeIndex >= 0 && list.optJSONObject(activeIndex) != null
                && list.optJSONObject(activeIndex).optBoolean("archivado", false);
        if (activeIndex < 0 || activeArchived) {
            if (firstOpen < 0) {
                firstOpen = 0;
                JSONObject first = list.optJSONObject(0);
                if (first != null) {
                    try {
                        first.put("archivado", false);
                    } catch (Exception ignored) {
                    }
                }
            }
            JSONObject picked = list.optJSONObject(firstOpen);
            String newActive = picked == null ? LEGACY_ID : picked.optString("id", LEGACY_ID);
            try {
                reg.put("activo", newActive);
            } catch (Exception ignored) {
            }
            saveRegistry(context, reg);
        }
        return reg;
    }

    private static void saveRegistry(Context context, JSONObject reg) {
        try {
            context.getApplicationContext().getSharedPreferences(REG_PREFS, Context.MODE_PRIVATE)
                    .edit().putString(KEY_REGISTRY, reg.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    private static JSONObject findEntry(JSONObject reg, String id) {
        if (reg == null || id == null) {
            return null;
        }
        JSONArray list = registryList(reg);
        if (list == null) {
            return null;
        }
        for (int i = 0; i < list.length(); i++) {
            JSONObject item = list.optJSONObject(i);
            if (item != null && id.equals(item.optString("id", ""))) {
                return item;
            }
        }
        return null;
    }

    public static synchronized List<Business> list(Context context) {
        List<Business> out = new ArrayList<>();
        JSONObject reg = loadRegistry(context);
        JSONArray list = registryList(reg);
        if (list == null) {
            return out;
        }
        for (int i = 0; i < list.length(); i++) {
            JSONObject item = list.optJSONObject(i);
            if (item == null) {
                continue;
            }
            String id = item.optString("id", "");
            if (id.trim().isEmpty()) {
                continue;
            }
            String name = item.optString("nombre", "").trim();
            if (name.isEmpty()) {
                name = DEFAULT_NAME;
            }
            Business b = new Business(id, name, item.optBoolean("archivado", false), item.optLong("creado", 0L));
            String tipo = item.optString("tipo", "");
            if (tipo == null || tipo.trim().isEmpty()) {
                tipo = configPrefs(context, id).getString("business_type", DEFAULT_TYPE);
            }
            b.type = typeInfo(tipo).code;
            out.add(b);
        }
        return out;
    }

    public static synchronized List<Business> activeList(Context context) {
        List<Business> out = new ArrayList<>();
        for (Business b : list(context)) {
            if (!b.archived) {
                out.add(b);
            }
        }
        return out;
    }

    public static synchronized Business find(Context context, String id) {
        if (id == null) {
            return null;
        }
        for (Business b : list(context)) {
            if (id.equals(b.id)) {
                return b;
            }
        }
        return null;
    }

    public static synchronized String activeId(Context context) {
        JSONObject reg = loadRegistry(context);
        String active = reg.optString("activo", LEGACY_ID);
        if (active == null || active.trim().isEmpty()) {
            active = LEGACY_ID;
        }
        return active;
    }

    public static synchronized Business activeBusiness(Context context) {
        String id = activeId(context);
        Business b = find(context, id);
        if (b != null) {
            return b;
        }
        String fallbackName = configPrefs(context).getString("business", DEFAULT_NAME);
        if (fallbackName == null || fallbackName.trim().isEmpty()) {
            fallbackName = DEFAULT_NAME;
        }
        Business fallback = new Business(LEGACY_ID, fallbackName.trim(), false, 0L);
        fallback.type = typeInfo(configPrefs(context, LEGACY_ID).getString("business_type", DEFAULT_TYPE)).code;
        return fallback;
    }

    public static synchronized String activeName(Context context) {
        Business b = activeBusiness(context);
        if (b == null || b.name == null || b.name.trim().isEmpty()) {
            return DEFAULT_NAME;
        }
        return b.name.trim();
    }

    public static synchronized String nameOf(Context context, String id) {
        Business b = find(context, id);
        return b == null || b.name == null || b.name.trim().isEmpty() ? DEFAULT_NAME : b.name.trim();
    }

    public static synchronized boolean isActive(Context context, String id) {
        return id != null && id.equals(activeId(context));
    }

    // ==================== Tipo de negocio ====================

    public static BusinessType[] types() {
        return TYPES.clone();
    }

    public static BusinessType typeInfo(String code) {
        if (code != null) {
            for (BusinessType t : TYPES) {
                if (t.code.equals(code.trim())) {
                    return t;
                }
            }
        }
        return TYPES[0];
    }

    public static synchronized BusinessType typeInfoOf(Context context, String id) {
        return typeInfo(typeOf(context, id));
    }

    public static synchronized String typeOf(Context context, String id) {
        String safeId = (id == null || id.trim().isEmpty()) ? activeId(context) : id;
        String code = "";
        try {
            JSONObject reg = loadRegistry(context);
            JSONObject item = findEntry(reg, safeId);
            if (item != null) {
                code = item.optString("tipo", "");
            }
        } catch (Exception ignored) {
        }
        if (code == null || code.trim().isEmpty()) {
            code = configPrefs(context, safeId).getString("business_type", DEFAULT_TYPE);
        }
        return typeInfo(code).code;
    }

    public static synchronized void setType(Context context, String id, String rawCode) {
        String safeId = (id == null || id.trim().isEmpty()) ? activeId(context) : id;
        BusinessType type = typeInfo(rawCode);
        try {
            JSONObject reg = loadRegistry(context);
            JSONObject item = findEntry(reg, safeId);
            if (item != null) {
                item.put("tipo", type.code);
                saveRegistry(context, reg);
            }
        } catch (Exception ignored) {
        }
        configPrefs(context, safeId).edit().putString("business_type", type.code).apply();
    }

    // ==================== Operaciones ====================

    private static boolean sameName(JSONObject reg, String name, String exceptId) {
        if (reg == null) {
            return false;
        }
        JSONArray list = registryList(reg);
        if (list == null) {
            return false;
        }
        for (int i = 0; i < list.length(); i++) {
            JSONObject item = list.optJSONObject(i);
            if (item == null) {
                continue;
            }
            String id = item.optString("id", "");
            if (exceptId != null && exceptId.equals(id)) {
                continue;
            }
            if (item.optBoolean("archivado", false)) {
                continue;
            }
            String other = item.optString("nombre", "").trim();
            if (other.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    private static String newId(JSONObject reg) {
        long seed = System.currentTimeMillis();
        while (true) {
            String id = "n" + Long.toString(seed, 36) + Integer.toString((int) (Math.random() * 1296), 36);
            if (findEntry(reg, id) == null) {
                return id;
            }
            seed++;
        }
    }

    public static synchronized Business create(Context context, String rawName) throws Exception {
        return create(context, rawName, null);
    }

    public static synchronized Business create(Context context, String rawName, String rawType) throws Exception {
        String name = rawName == null ? "" : rawName.trim();
        if (name.isEmpty()) {
            throw new Exception("Pon el nombre del negocio nuevo");
        }
        JSONObject reg = loadRegistry(context);
        if (sameName(reg, name, null)) {
            throw new Exception("Ya hay un negocio con ese nombre");
        }
        String id = newId(reg);
        String currentId = reg.optString("activo", LEGACY_ID);

        // Ajustes iniciales del negocio nuevo: nombre, moneda y aceptacion de licencia.
        SharedPreferences activeCfg = configPrefs(context, currentId);
        SharedPreferences newCfg = configPrefs(context, id);
        SharedPreferences.Editor ed = newCfg.edit();
        ed.clear();
        ed.putString("business", name);
        String currency = activeCfg.getString("currency", "$");
        ed.putString("currency", currency == null || currency.trim().isEmpty() ? "$" : currency.trim());
        BusinessType newType = typeInfo(rawType);
        ed.putString("business_type", newType.code);
        if (activeCfg.getBoolean("license_accepted", false)) {
            ed.putBoolean("license_accepted", true);
        }
        ed.commit();

        JSONArray list = registryList(reg);
        long now = System.currentTimeMillis();
        try {
            JSONObject item = new JSONObject();
            item.put("id", id);
            item.put("nombre", name);
            item.put("archivado", false);
            item.put("creado", now);
            item.put("tipo", newType.code);
            list.put(item);
            reg.put("lista", list);
        } catch (Exception ignored) {
        }
        saveRegistry(context, reg);
        Business created = new Business(id, name, false, now);
        created.type = newType.code;
        return created;
    }

    public static synchronized void rename(Context context, String id, String rawName) throws Exception {
        String name = rawName == null ? "" : rawName.trim();
        if (name.isEmpty()) {
            throw new Exception("Escribe el nombre del negocio");
        }
        JSONObject reg = loadRegistry(context);
        JSONObject target = findEntry(reg, id);
        if (target == null) {
            throw new Exception("Ese negocio no existe");
        }
        if (sameName(reg, name, id)) {
            throw new Exception("Ya hay un negocio con ese nombre");
        }
        try {
            target.put("nombre", name);
            reg.put("activo", reg.optString("activo", LEGACY_ID));
        } catch (Exception ignored) {
        }
        saveRegistry(context, reg);
        configPrefs(context, id).edit().putString("business", name).apply();
    }

    /** Devuelve null si pudo archivar/desarchivar o el mensaje de error. */
    public static synchronized String setArchived(Context context, String id, boolean archived) {
        JSONObject reg = loadRegistry(context);
        JSONObject target = findEntry(reg, id);
        if (target == null) {
            return "Ese negocio no existe";
        }
        String active = reg.optString("activo", LEGACY_ID);
        if (archived) {
            if (id.equals(active)) {
                return "No puedes archivar el negocio activo: cambia primero a otro";
            }
            int open = 0;
            JSONArray list = registryList(reg);
            if (list != null) {
                for (int i = 0; i < list.length(); i++) {
                    JSONObject item = list.optJSONObject(i);
                    if (item != null && !item.optBoolean("archivado", false)) {
                        open++;
                    }
                }
            }
            if (open <= 1) {
                return "Tiene que quedar al menos un negocio activo";
            }
        } else {
            String name = target.optString("nombre", "").trim();
            if (sameName(reg, name, id)) {
                return "Ya hay un negocio activo con ese nombre";
            }
        }
        try {
            target.put("archivado", archived);
        } catch (Exception ignored) {
        }
        saveRegistry(context, reg);
        return null;
    }

    /**
     * Crea o actualiza un negocio del registro durante una restauracion general.
     * No archiva el negocio activo y conserva su id original para que sus datos
     * (base, imagenes y ajustes) se restauren en el lugar correcto.
     */
    public static synchronized Business upsertFromBackup(Context context, String rawId, String rawName,
                                                        String rawType, boolean archived, long created) {
        String id = rawId == null ? "" : rawId.trim();
        if (id.isEmpty()) {
            id = LEGACY_ID;
        }
        String name = rawName == null ? "" : rawName.trim();
        if (name.isEmpty()) {
            name = DEFAULT_NAME;
        }
        BusinessType type = typeInfo(rawType);
        JSONObject reg = loadRegistry(context);
        JSONArray list = registryList(reg);
        if (list == null) {
            list = new JSONArray();
        }
        String active = reg.optString("activo", LEGACY_ID);
        boolean activeTarget = id.equals(active);
        JSONObject item = findEntry(reg, id);
        try {
            if (item == null) {
                item = new JSONObject();
                item.put("id", id);
                item.put("creado", created > 0 ? created : System.currentTimeMillis());
                list.put(item);
                reg.put("lista", list);
            }
            item.put("nombre", name);
            item.put("tipo", type.code);
            item.put("archivado", !activeTarget && archived);
            if (created > 0) {
                item.put("creado", created);
            }
        } catch (Exception ignored) {
        }
        saveRegistry(context, reg);
        try {
            configPrefs(context, id).edit()
                    .putString("business", name)
                    .putString("business_type", type.code)
                    .commit();
        } catch (Exception ignored) {
        }
        Business b = new Business(id, name, !activeTarget && archived, created);
        b.type = type.code;
        return b;
    }

    /** Borra por completo un negocio no activo (registro, base, preferencias e imagenes). Devuelve null si pudo o el mensaje de error. */
    public static synchronized String deleteBusiness(Context context, String id) {
        if (context == null || id == null || id.trim().isEmpty()) {
            return "Negocio invalido";
        }
        String active = activeId(context);
        if (id.equals(active)) {
            return "No puedes borrar el negocio activo";
        }
        JSONObject reg = loadRegistry(context);
        JSONObject target = findEntry(reg, id);
        if (target == null) {
            return "Ese negocio no existe";
        }
        JSONArray list = registryList(reg);
        int count = (list == null) ? 0 : list.length();
        if (count <= 1) {
            return "Tiene que quedar al menos un negocio";
        }
        JSONArray newList = new JSONArray();
        if (list != null) {
            for (int i = 0; i < list.length(); i++) {
                JSONObject item = list.optJSONObject(i);
                if (item != null && id.equals(item.optString("id", ""))) {
                    continue;
                }
                if (item != null) {
                    newList.put(item);
                }
            }
        }
        try {
            reg.put("lista", newList);
        } catch (Exception ignored) {
        }
        saveRegistry(context, reg);
        Context app = context.getApplicationContext();
        app.deleteDatabase(dbNameFor(id));
        try {
            app.getSharedPreferences(configPrefsName(id), Context.MODE_PRIVATE).edit().clear().commit();
        } catch (Exception ignored) {
        }
        deleteDir(new File(app.getFilesDir(), imagesFolderName(id)));
        deleteDir(new File(app.getFilesDir(), backupImagesFolderName(id)));
        return null;
    }

    private static void deleteDir(File dir) {
        if (dir == null || !dir.exists()) {
            return;
        }
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isDirectory()) {
                    deleteDir(f);
                } else {
                    f.delete();
                }
            }
        }
        dir.delete();
    }

    /** Cambia el negocio activo. Devuelve null si pudo o el mensaje de error. */
    public static synchronized String setActive(Context context, String id) {
        JSONObject reg = loadRegistry(context);
        JSONObject target = findEntry(reg, id);
        if (target == null) {
            return "Ese negocio no existe";
        }
        if (target.optBoolean("archivado", false)) {
            return "Ese negocio está archivado: desarchívalo primero en Ajustes";
        }
        if (id.equals(reg.optString("activo", LEGACY_ID))) {
            return null;
        }
        try {
            reg.put("activo", id);
        } catch (Exception ignored) {
        }
        saveRegistry(context, reg);
        Db.reset();
        return null;
    }

    /** Sincroniza el nombre del negocio activo con el campo "business" de sus ajustes. */
    public static synchronized void updateActiveName(Context context, String rawName) {
        String name = rawName == null ? "" : rawName.trim();
        if (name.isEmpty()) {
            name = DEFAULT_NAME;
        }
        JSONObject reg = loadRegistry(context);
        JSONArray list = registryList(reg);
        if (list == null) {
            return;
        }
        String active = reg.optString("activo", LEGACY_ID);
        for (int i = 0; i < list.length(); i++) {
            JSONObject item = list.optJSONObject(i);
            if (item != null && active.equals(item.optString("id", ""))) {
                if (!name.equals(item.optString("nombre", ""))) {
                    try {
                        item.put("nombre", name);
                    } catch (Exception ignored) {
                    }
                    saveRegistry(context, reg);
                }
                return;
            }
        }
    }

    /** Tras restaurar un respaldo, alinea el nombre del registro con los ajustes restaurados. */
    public static synchronized void syncActiveNameFromConfig(Context context) {
        SharedPreferences cfg = configPrefs(context);
        String name = cfg == null ? "" : cfg.getString("business", "");
        if (name == null || name.trim().isEmpty()) {
            cfg.edit().putString("business", activeName(context)).apply();
        } else {
            updateActiveName(context, name);
        }
    }

    /** Tras restaurar un respaldo, alinea el tipo de negocio del registro con los ajustes restaurados. */
    public static synchronized void syncActiveTypeFromConfig(Context context) {
        SharedPreferences cfg = configPrefs(context);
        String code = cfg == null ? "" : cfg.getString("business_type", "");
        if (code != null && !code.trim().isEmpty()) {
            setType(context, activeId(context), code);
        }
    }

    /** Nombre de archivo seguro para respaldos. */
    public static String slug(String rawName) {
        String value = rawName == null ? "" : rawName.trim();
        try {
            value = Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("[\\u0300-\\u036f]", "");
        } catch (Exception ignored) {
        }
        value = value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
        return value.isEmpty() ? "negocio" : value;
    }
}
