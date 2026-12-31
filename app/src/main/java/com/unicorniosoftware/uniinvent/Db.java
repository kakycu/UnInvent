package com.unicorniosoftware.uniinvent;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class Db extends SQLiteOpenHelper {
    private static final String CREATE_CATEGORIES = "CREATE TABLE IF NOT EXISTS categories (id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,cost REAL NOT NULL DEFAULT 0,price REAL NOT NULL DEFAULT 0,created_at TEXT NOT NULL DEFAULT '')";
    private static final String CREATE_CUSTOMERS = "CREATE TABLE IF NOT EXISTS customers (id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,phone TEXT,address TEXT,whatsapp TEXT,note TEXT,created_at TEXT NOT NULL DEFAULT '')";
    private static final String CREATE_DEBTS = "CREATE TABLE IF NOT EXISTS debts (id INTEGER PRIMARY KEY AUTOINCREMENT,customer_id INTEGER NOT NULL DEFAULT 0,customer_name TEXT NOT NULL,group_id INTEGER NOT NULL DEFAULT 0,date TEXT NOT NULL,due_date TEXT,amount REAL NOT NULL DEFAULT 0,note TEXT,created_at TEXT NOT NULL DEFAULT '')";
    private static final String CREATE_DEBT_PAYMENTS = "CREATE TABLE IF NOT EXISTS debt_payments (id INTEGER PRIMARY KEY AUTOINCREMENT,debt_id INTEGER NOT NULL,amount REAL NOT NULL DEFAULT 0,date TEXT NOT NULL,note TEXT,created_at TEXT NOT NULL DEFAULT '')";
    private static final String CREATE_PRODUCTS = "CREATE TABLE IF NOT EXISTS products (id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,category TEXT,cost REAL NOT NULL DEFAULT 0,price REAL NOT NULL DEFAULT 0,stock REAL NOT NULL DEFAULT 0,min_stock REAL NOT NULL DEFAULT 0,barcode TEXT,expiry_date TEXT,image_path TEXT,created_at TEXT NOT NULL DEFAULT '')";
    private static final String CREATE_SALES = "CREATE TABLE IF NOT EXISTS sales (id INTEGER PRIMARY KEY AUTOINCREMENT,product_id INTEGER,product_name TEXT,qty REAL NOT NULL,unit_price REAL NOT NULL,unit_cost REAL NOT NULL,total REAL NOT NULL,profit REAL NOT NULL,date TEXT NOT NULL,created_at TEXT NOT NULL DEFAULT '',group_id INTEGER NOT NULL DEFAULT 0,payment TEXT NOT NULL DEFAULT 'efectivo',discount REAL NOT NULL DEFAULT 0,tax_rate REAL NOT NULL DEFAULT 0,tax REAL NOT NULL DEFAULT 0,tip REAL NOT NULL DEFAULT 0,rounding REAL NOT NULL DEFAULT 0,user_name TEXT NOT NULL DEFAULT '',payment_reference TEXT NOT NULL DEFAULT '',cash_session_id INTEGER NOT NULL DEFAULT 0)";
    private static final String CREATE_CASH_SESSIONS = "CREATE TABLE IF NOT EXISTS cash_sessions (id INTEGER PRIMARY KEY AUTOINCREMENT,date TEXT NOT NULL,opened_at TEXT NOT NULL,opened_by TEXT NOT NULL DEFAULT '',opening_amount REAL NOT NULL DEFAULT 0,status TEXT NOT NULL DEFAULT 'open',closed_at TEXT NOT NULL DEFAULT '',closed_by TEXT NOT NULL DEFAULT '',expected_amount REAL NOT NULL DEFAULT 0,counted_amount REAL NOT NULL DEFAULT 0,difference REAL NOT NULL DEFAULT 0,notes TEXT NOT NULL DEFAULT '',created_at TEXT NOT NULL DEFAULT '')";
    private static final String CREATE_CASH_EXPENSES = "CREATE TABLE IF NOT EXISTS cash_expenses (id INTEGER PRIMARY KEY AUTOINCREMENT,session_id INTEGER NOT NULL DEFAULT 0,date TEXT NOT NULL,category TEXT NOT NULL DEFAULT 'General',concept TEXT NOT NULL DEFAULT '',amount REAL NOT NULL DEFAULT 0,payment TEXT NOT NULL DEFAULT 'efectivo',user_name TEXT NOT NULL DEFAULT '',created_at TEXT NOT NULL DEFAULT '')";
    private static final String CREATE_CASH_MOVES = "CREATE TABLE IF NOT EXISTS cash_moves (id INTEGER PRIMARY KEY AUTOINCREMENT,session_id INTEGER NOT NULL DEFAULT 0,date TEXT NOT NULL,kind TEXT NOT NULL DEFAULT 'in',concept TEXT NOT NULL DEFAULT '',amount REAL NOT NULL DEFAULT 0,is_fund INTEGER NOT NULL DEFAULT 0,user_name TEXT NOT NULL DEFAULT '',created_at TEXT NOT NULL DEFAULT '')";
    private static final String CREATE_REPORT_CLOSURES = "CREATE TABLE IF NOT EXISTS report_closures (id INTEGER PRIMARY KEY AUTOINCREMENT,tipo TEXT NOT NULL,clave TEXT NOT NULL,etiqueta TEXT NOT NULL DEFAULT '',desde TEXT NOT NULL DEFAULT '',hasta TEXT NOT NULL DEFAULT '',estado TEXT NOT NULL DEFAULT 'cerrado',fecha_cierre INTEGER NOT NULL DEFAULT 0,responsable TEXT NOT NULL DEFAULT '',observaciones TEXT NOT NULL DEFAULT '',totales TEXT NOT NULL DEFAULT '{}',historial TEXT NOT NULL DEFAULT '[]',created_at TEXT NOT NULL DEFAULT '',UNIQUE(tipo,clave))";
    private static final String DEBT_SELECT = "SELECT d.id, d.customer_id, d.customer_name, d.group_id, d.date, IFNULL(d.due_date,''), d.amount, IFNULL((SELECT SUM(p.amount) FROM debt_payments p WHERE p.debt_id=d.id),0) AS paid, IFNULL(d.note,'') FROM debts d ";
    public static final String DEFAULT_WA_MESSAGE = "¡Hola!\n\nSomos {negocio}.\nDirección: {direccion}\nTeléfono: {telefono}\nCorreo: {correo}\nWhatsApp: {whatsapp}\n\n¡Gracias por tu preferencia!";
    private static final int VERSION = 12;
    private static Db instance;
    private static String instanceDbName;
    private final SharedPreferences prefs;
    private final Context appContext;

    public static class Category {
        public double cost;
        public long id;
        public String name = "";
        public double price;
    }

    public static class Customer {
        public double balance;
        public long id;
        public int openDebts;
        public String name = "";
        public String phone = "";
        public String address = "";
        public String whatsapp = "";
        public String note = "";
    }

    public static class DayStat {
        public int count;
        public double profit;
        public double revenue;
    }

    public static class Payment {
        public double amount;
        public long debtId;
        public long id;
        public String date = "";
        public String note = "";
    }

    public static class CashSession {
        public long id;
        public String date = "";
        public String openedAt = "";
        public String openedBy = "";
        public double openingAmount;
        public String status = "open";
        public String closedAt = "";
        public String closedBy = "";
        public double expectedAmount;
        public double countedAmount;
        public double difference;
        public String notes = "";

        public boolean isOpen() {
            return "open".equalsIgnoreCase(this.status);
        }
    }

    public static class CashExpense {
        public long id;
        public long sessionId;
        public String date = "";
        public String category = "General";
        public String concept = "";
        public double amount;
        public String payment = "efectivo";
        public String userName = "";
        public String createdAt = "";
    }

    public static class CashMove {
        public long id;
        public long sessionId;
        public String date = "";
        public String kind = "in";
        public String concept = "";
        public double amount;
        public boolean isFund;
        public String userName = "";
        public String createdAt = "";

        public boolean isIn() {
            return "in".equalsIgnoreCase(this.kind);
        }
    }

    public static class ReportClosure {
        public long id;
        public String tipo = "";
        public String clave = "";
        public String etiqueta = "";
        public String desde = "";
        public String hasta = "";
        public String estado = "cerrado";
        public long fechaCierre;
        public String responsable = "";
        public String observaciones = "";
        public String totales = "{}";
        public String historial = "[]";

        public boolean isClosed() {
            return "cerrado".equalsIgnoreCase(this.estado);
        }
    }

    public static class ProductStat {
        public String name = "";
        public double qty;
        public double total;
        public double cost;
        public double profit;
    }

    public static class Sale {
        public long createdAt;
        public long groupId;
        public long id;
        public long cashSessionId;
        public long productId;
        public double profit;
        public double qty;
        public double total;
        public double unitCost;
        public double unitPrice;
        public double discount;
        public double taxRate;
        public double tax;
        public double tip;
        public double rounding;
        public String productName = "";
        public String date = "";
        public String payment = "efectivo";
        public String paymentReference = "";
        public String userName = "";

        public double subtotal() {
            return Db.round2(this.total + this.discount - this.tax - this.tip - this.rounding);
        }
    }

    public static class SaleResult {
        public long debtId;
        public String error;
        public long groupId;
    }

    public static synchronized Db get(Context context) {
        Context app = context.getApplicationContext();
        String dbName = BusinessManager.dbName(app);
        if (instance == null || !dbName.equals(instanceDbName)) {
            if (instance != null) {
                try {
                    instance.close();
                } catch (Exception ignored) {
                }
            }
            instance = new Db(app, dbName);
            instanceDbName = dbName;
        }
        return instance;
    }

    /** Cierra la instancia activa para que el proximo acceso abra la base del negocio actual. */
    public static synchronized void reset() {
        if (instance != null) {
            try {
                instance.close();
            } catch (Exception ignored) {
            }
        }
        instance = null;
        instanceDbName = null;
    }

    private Db(Context context, String dbName) {
        super(context, dbName, (SQLiteDatabase.CursorFactory) null, VERSION);
        this.prefs = BusinessManager.configPrefs(context);
        this.appContext = context.getApplicationContext();
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.execSQL(CREATE_PRODUCTS);
        sQLiteDatabase.execSQL(CREATE_SALES);
        sQLiteDatabase.execSQL("CREATE INDEX IF NOT EXISTS idx_sales_date ON sales(date)");
        sQLiteDatabase.execSQL(CREATE_CATEGORIES);
        sQLiteDatabase.execSQL(CREATE_CUSTOMERS);
        sQLiteDatabase.execSQL(CREATE_DEBTS);
        sQLiteDatabase.execSQL(CREATE_DEBT_PAYMENTS);
        sQLiteDatabase.execSQL("CREATE INDEX IF NOT EXISTS idx_debts_customer ON debts(customer_id)");
        sQLiteDatabase.execSQL("CREATE INDEX IF NOT EXISTS idx_payments_debt ON debt_payments(debt_id)");
        createCashTables(sQLiteDatabase);
    }

    /** Crea todas las tablas de datos si faltan (bases de negocios restaurados). */
    public static void ensureSchema(SQLiteDatabase db) {
        if (db == null) {
            return;
        }
        db.execSQL(CREATE_PRODUCTS);
        db.execSQL(CREATE_SALES);
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_sales_date ON sales(date)");
        db.execSQL(CREATE_CATEGORIES);
        db.execSQL(CREATE_CUSTOMERS);
        db.execSQL(CREATE_DEBTS);
        db.execSQL(CREATE_DEBT_PAYMENTS);
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_debts_customer ON debts(customer_id)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_payments_debt ON debt_payments(debt_id)");
        createCashTables(db);
        try {
            db.setVersion(VERSION);
        } catch (Exception ignored) {
        }
    }

    private static void createCashTables(SQLiteDatabase db) {
        db.execSQL(CREATE_CASH_SESSIONS);
        db.execSQL(CREATE_CASH_EXPENSES);
        db.execSQL(CREATE_CASH_MOVES);
        db.execSQL(CREATE_REPORT_CLOSURES);
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_cash_sessions_date ON cash_sessions(date)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_cash_expenses_date ON cash_expenses(date)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_cash_moves_session ON cash_moves(session_id)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_report_closures_fecha ON report_closures(fecha_cierre)");
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase sQLiteDatabase, int i, int i2) {
        if (i < 2) {
            sQLiteDatabase.execSQL(CREATE_CATEGORIES);
            sQLiteDatabase.execSQL("INSERT INTO categories (name, cost, price, created_at) SELECT TRIM(category), MAX(cost), MAX(price), strftime('%Y-%m-%d %H:%M:%S','now','localtime') FROM products WHERE TRIM(IFNULL(category,'')) <> '' GROUP BY TRIM(category) COLLATE NOCASE");
        }
        if (i < 3) {
            sQLiteDatabase.execSQL("ALTER TABLE sales ADD COLUMN group_id INTEGER NOT NULL DEFAULT 0");
            sQLiteDatabase.execSQL("ALTER TABLE sales ADD COLUMN payment TEXT NOT NULL DEFAULT 'efectivo'");
            sQLiteDatabase.execSQL(CREATE_CUSTOMERS);
            sQLiteDatabase.execSQL(CREATE_DEBTS);
            sQLiteDatabase.execSQL(CREATE_DEBT_PAYMENTS);
            sQLiteDatabase.execSQL("CREATE INDEX IF NOT EXISTS idx_debts_customer ON debts(customer_id)");
            sQLiteDatabase.execSQL("CREATE INDEX IF NOT EXISTS idx_payments_debt ON debt_payments(debt_id)");
        }
        if (i < 5) {
            try { sQLiteDatabase.execSQL("ALTER TABLE products ADD COLUMN barcode TEXT"); } catch (Exception ignored) {}
            try { sQLiteDatabase.execSQL("ALTER TABLE products ADD COLUMN expiry_date TEXT"); } catch (Exception ignored) {}
        }
        if (i < 4) {
            String[] tables = {"products", "categories", "customers", "sales", "debts", "debt_payments"};
            for (String table : tables) {
                sQLiteDatabase.execSQL("UPDATE " + table + " SET created_at = strftime('%Y-%m-%d %H:%M:%S', created_at/1000, 'unixepoch', 'localtime') WHERE created_at > 0 AND typeof(created_at) IN ('integer','real')");
            }
        }
        if (i < 6) {
            try { sQLiteDatabase.execSQL("ALTER TABLE sales ADD COLUMN discount REAL NOT NULL DEFAULT 0"); } catch (Exception ignored) {}
            try { sQLiteDatabase.execSQL("ALTER TABLE sales ADD COLUMN tax_rate REAL NOT NULL DEFAULT 0"); } catch (Exception ignored) {}
            try { sQLiteDatabase.execSQL("ALTER TABLE sales ADD COLUMN tax REAL NOT NULL DEFAULT 0"); } catch (Exception ignored) {}
            try { sQLiteDatabase.execSQL("ALTER TABLE sales ADD COLUMN tip REAL NOT NULL DEFAULT 0"); } catch (Exception ignored) {}
            try { sQLiteDatabase.execSQL("ALTER TABLE sales ADD COLUMN rounding REAL NOT NULL DEFAULT 0"); } catch (Exception ignored) {}
        }
        if (i < 7) {
            try { sQLiteDatabase.execSQL("ALTER TABLE customers ADD COLUMN address TEXT"); } catch (Exception ignored) {}
            try { sQLiteDatabase.execSQL("ALTER TABLE customers ADD COLUMN whatsapp TEXT"); } catch (Exception ignored) {}
        }
        if (i < 8) {
            try { sQLiteDatabase.execSQL("ALTER TABLE products ADD COLUMN image_path TEXT"); } catch (Exception ignored) {}
        }
        if (i < 9) {
            try { sQLiteDatabase.execSQL("ALTER TABLE sales ADD COLUMN user_name TEXT NOT NULL DEFAULT ''"); } catch (Exception ignored) {}
        }
        if (i < 10) {
            try { sQLiteDatabase.execSQL("ALTER TABLE sales ADD COLUMN cash_session_id INTEGER NOT NULL DEFAULT 0"); } catch (Exception ignored) {}
            createCashTables(sQLiteDatabase);
            try { sQLiteDatabase.execSQL("CREATE INDEX IF NOT EXISTS idx_sales_cash_session ON sales(cash_session_id)"); } catch (Exception ignored) {}
        }
        if (i < 11) {
            try { sQLiteDatabase.execSQL("ALTER TABLE cash_moves ADD COLUMN is_fund INTEGER NOT NULL DEFAULT 0"); } catch (Exception ignored) {}
        }
        if (i < 12) {
            try { sQLiteDatabase.execSQL("ALTER TABLE sales ADD COLUMN payment_reference TEXT NOT NULL DEFAULT ''"); } catch (Exception ignored) {}
        }
    }

    public static class Product {
        public double cost;
        public long id;
        public double minStock;
        public double price;
        public double stock;
        public String name = "";
        public String category = "";
        public String barcode = "";
        public String expiryDate = "";
        public String imagePath = "";

        public boolean isLow(double d) {
            double d2 = this.minStock;
            if (d2 > 0.0d) {
                d = d2;
            }
            return this.stock <= d;
        }
    }

    public static class SaleGroup {
        public long createdAt;
        public long debtId;
        public long groupId;
        public double profit;
        public long rawGroupId;
        public double total;
        public double subtotal;
        public double discount;
        public double taxRate;
        public double tax;
        public double tip;
        public double rounding;
        public String date = "";
        public String payment = "efectivo";
        public String paymentReference = "";
        public String userName = "";
        public final List<Sale> lines = new ArrayList();

        public boolean hasAdjustments() {
            return this.discount > 0.005d || this.tax > 0.005d || this.tip > 0.005d || Math.abs(this.rounding) > 0.005d || this.taxRate > 0.005d;
        }

        public double units() {
            Iterator<Sale> it = this.lines.iterator();
            double d = 0.0d;
            while (it.hasNext()) {
                d += it.next().qty;
            }
            return d;
        }

        public String sellerName() {
            String name = this.userName == null ? "" : this.userName.trim();
            return name.isEmpty() ? "No registrado" : name;
        }

        public String paymentLabel() {
            return Db.paymentLabel(this.payment);
        }
    }

    /**
     * Normaliza la forma de pago a una clave canónica: efectivo, transfermovil, enzona,
     * pago en linea, cheque o fiado. Los valores vacíos o desconocidos se tratan como efectivo, igual que
     * el valor por defecto de la tabla de ventas.
     */
    public static String normalizePaymentKey(String key) {
        String k = key == null ? "" : key.trim().toLowerCase(Locale.US);
        k = Normalizer.normalize(k, Normalizer.Form.NFD).replaceAll("\\p{M}+", "").trim();
        if (k.isEmpty() || k.equals("efectivo") || k.equals("efectivo en mano")
                || k.equals("contado") || k.equals("cash")) {
            return "efectivo";
        }
        if (k.equals("transferencia") || k.equals("transfermovil") || k.equals("transfer movil")
                || k.equals("transfer") || k.equals("tm")) {
            return "transfermovil";
        }
        if (k.equals("enzona") || k.equals("transferencia enzona")) {
            return "enzona";
        }
        if (k.equals("pago en linea") || k.equals("pago linea") || k.equals("online")) {
            return "pago en linea";
        }
        if (k.equals("cheque") || k.equals("cheque bancario") || k.equals("check")) {
            return "cheque";
        }
        if (k.equals("fiado") || k.equals("credito") || k.equals("a credito")) {
            return "fiado";
        }
        return k;
    }

    /** True solo para pagos en efectivo real (excluye transferencias, cheque y fiado). */
    public static boolean isCashPayment(String key) {
        return "efectivo".equals(normalizePaymentKey(key));
    }

    /** Nombre visible de la forma de pago almacenada en la venta. */
    public static String paymentLabel(String key) {
        String k = normalizePaymentKey(key);
        if (k.equals("transfermovil")) return "Transfermóvil";
        if (k.equals("enzona")) return "EnZona";
        if (k.equals("pago en linea")) return "Pago en Línea";
        if (k.equals("cheque")) return "Cheque";
        if (k.equals("fiado")) return "Fiado";
        return "Efectivo";
    }

    public static class Charges {
        public double subtotal;
        public double discount;
        public double taxRate;
        public double tax;
        public double tip;
        public double rounding;
        public double total;
    }

    public static Charges calculateCharges(double subtotal, double discount, double taxRate, double tip, boolean roundTotal) {
        Charges charges = new Charges();
        charges.subtotal = round2(Math.max(0.0d, subtotal));
        charges.discount = round2(Math.max(0.0d, Math.min(discount, charges.subtotal)));
        charges.taxRate = Math.max(0.0d, taxRate);
        double taxable = Math.max(0.0d, round2(charges.subtotal - charges.discount));
        charges.tax = round2(taxable * charges.taxRate / 100.0d);
        charges.tip = round2(Math.max(0.0d, tip));
        double beforeRounding = round2(charges.subtotal - charges.discount + charges.tax + charges.tip);
        charges.rounding = roundTotal ? round2(Math.floor(beforeRounding + 0.5d) - beforeRounding) : 0.0d;
        charges.total = round2(beforeRounding + charges.rounding);
        return charges;
    }

    public static class Debt {
        public double amount;
        public long customerId;
        public long groupId;
        public long id;
        public double paid;
        public String customerName = "";
        public String date = "";
        public String dueDate = "";
        public String note = "";

        public double balance() {
            return Db.round2(this.amount - this.paid);
        }

        public boolean isPaid() {
            return balance() <= 0.005d;
        }

        public boolean isOverdue() {
            String str;
            return !isPaid() && (str = this.dueDate) != null && str.length() > 0 && this.dueDate.compareTo(Db.today()) < 0;
        }
    }

    public static class SaleItem {
        public double price;
        public long productId;
        public double qty;

        public SaleItem(long j, double d, double d2) {
            this.productId = j;
            this.qty = d;
            this.price = d2;
        }
    }

    public String business() {
        return this.prefs.getString("business", "Mi negocio");
    }

    public void setBusiness(String str) {
        String value = str == null ? "" : str.trim();
        this.prefs.edit().putString("business", value).apply();
        BusinessManager.updateActiveName(this.appContext, value);
    }

    public String currency() {
        return this.prefs.getString("currency", "$");
    }

    public void setCurrency(String str) {
        this.prefs.edit().putString("currency", str == null ? "" : str.trim()).apply();
    }

    public String address() {
        return this.prefs.getString("address", "");
    }

    public void setAddress(String str) {
        this.prefs.edit().putString("address", str == null ? "" : str.trim()).apply();
    }

    public String phone() {
        return this.prefs.getString("phone", "");
    }

    public void setPhone(String str) {
        this.prefs.edit().putString("phone", str == null ? "" : str.trim()).apply();
    }

    public String email() {
        return this.prefs.getString("email", "");
    }

    public void setEmail(String str) {
        this.prefs.edit().putString("email", str == null ? "" : str.trim()).apply();
    }

    public String whatsapp() {
        return this.prefs.getString("whatsapp", "");
    }

    public void setWhatsapp(String str) {
        this.prefs.edit().putString("whatsapp", str == null ? "" : str.trim()).apply();
    }

    public String waMessage() {
        return this.prefs.getString("wa_message", DEFAULT_WA_MESSAGE);
    }

    public void setWaMessage(String str) {
        String value = str == null ? "" : str.trim();
        this.prefs.edit().putString("wa_message", value.isEmpty() ? DEFAULT_WA_MESSAGE : str).apply();
    }

    public int receiptLayout() {
        return Math.max(0, Math.min(2, this.prefs.getInt("receipt_layout", 0)));
    }

    public void setReceiptLayout(int layout) {
        this.prefs.edit().putInt("receipt_layout", Math.max(0, Math.min(2, layout))).apply();
    }

    public double defaultMinStock() {
        return Double.longBitsToDouble(this.prefs.getLong("min_stock", Double.doubleToLongBits(5.0d)));
    }

    public void setDefaultMinStock(double d) {
        this.prefs.edit().putLong("min_stock", Double.doubleToLongBits(d)).apply();
    }

    public boolean allowNegative() {
        return this.prefs.getBoolean("allow_negative", false);
    }

    public boolean licenseAccepted() {
        return this.prefs.getBoolean("license_accepted", false);
    }

    public void setLicenseAccepted(boolean z) {
        this.prefs.edit().putBoolean("license_accepted", z).apply();
    }

    public void setAllowNegative(boolean z) {
        this.prefs.edit().putBoolean("allow_negative", z).apply();
    }

    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public static String shiftDate(String str, int i) {
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date date = simpleDateFormat.parse(str);
            if (date == null) {
                return str;
            }
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(5, i);
            return simpleDateFormat.format(calendar.getTime());
        } catch (Exception e) {
            return str;
        }
    }

    public List<Product> products(String str, boolean z) {
        boolean z2;
        ArrayList arrayList = new ArrayList();
        StringBuilder sb = new StringBuilder("SELECT * FROM products");
        if (str != null && str.trim().length() > 0) {
            sb.append(" WHERE (name LIKE ? OR category LIKE ? OR COALESCE(barcode, '') LIKE ?)");
            String str2 = "%" + str.trim() + "%";
            arrayList.add(str2);
            arrayList.add(str2);
            arrayList.add(str2);
            z2 = true;
        } else {
            z2 = false;
        }
        if (z) {
            sb.append(z2 ? " AND " : " WHERE ");
            sb.append("stock <= (CASE WHEN min_stock > 0 THEN min_stock ELSE ? END)");
            arrayList.add(String.valueOf(defaultMinStock()));
        }
        sb.append(" ORDER BY name COLLATE NOCASE ASC");
        ArrayList arrayList2 = new ArrayList();
        Cursor cursorRawQuery = getReadableDatabase().rawQuery(sb.toString(), (String[]) arrayList.toArray(new String[0]));
        while (cursorRawQuery.moveToNext()) {
            try {
                arrayList2.add(readProduct(cursorRawQuery));
            } catch (Throwable th) {
                cursorRawQuery.close();
                throw th;
            }
        }
        cursorRawQuery.close();
        return arrayList2;
    }

    public Product product(long j) {
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT * FROM products WHERE id=?", new String[]{String.valueOf(j)});
        try {
            return cursorRawQuery.moveToFirst() ? readProduct(cursorRawQuery) : null;
        } finally {
            cursorRawQuery.close();
        }
    }

    public Product productByBarcode(String barcode) {
        if (barcode == null || barcode.trim().isEmpty()) {
            return null;
        }
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT * FROM products WHERE COALESCE(barcode, '')=?", new String[]{barcode.trim()});
        try {
            return cursorRawQuery.moveToFirst() ? readProduct(cursorRawQuery) : null;
        } finally {
            cursorRawQuery.close();
        }
    }

    private Product readProduct(Cursor cursor) {
        Product product = new Product();
        product.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        product.name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
        String string = cursor.getString(cursor.getColumnIndexOrThrow("category"));
        if (string == null) {
            string = "";
        }
        product.category = string;
        product.cost = cursor.getDouble(cursor.getColumnIndexOrThrow("cost"));
        product.price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"));
        product.stock = cursor.getDouble(cursor.getColumnIndexOrThrow("stock"));
        product.minStock = cursor.getDouble(cursor.getColumnIndexOrThrow("min_stock"));
        int barcodeIndex = cursor.getColumnIndex("barcode");
        if (barcodeIndex >= 0) {
            String barcode = cursor.getString(barcodeIndex);
            product.barcode = barcode == null ? "" : barcode;
        }
        int expiryIndex = cursor.getColumnIndex("expiry_date");
        if (expiryIndex >= 0) {
            String expiry = cursor.getString(expiryIndex);
            product.expiryDate = expiry == null ? "" : expiry;
        }
        int imageIndex = cursor.getColumnIndex("image_path");
        if (imageIndex >= 0) {
            String image = cursor.getString(imageIndex);
            product.imagePath = image == null ? "" : image;
        }
        return product;
    }

    public boolean productNameExists(String name, long excludeId) {
        if (name == null || name.trim().isEmpty()) return false;
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM products WHERE LOWER(TRIM(name)) = LOWER(?) AND id != ?", new String[]{name.trim(), String.valueOf(excludeId)});
        try { return c.moveToFirst() && c.getInt(0) > 0; } finally { c.close(); }
    }

    public boolean productBarcodeExists(String barcode, long excludeId) {
        if (barcode == null || barcode.trim().isEmpty()) return false;
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM products WHERE TRIM(COALESCE(barcode, '')) = ? AND id != ?", new String[]{barcode.trim(), String.valueOf(excludeId)});
        try { return c.moveToFirst() && c.getInt(0) > 0; } finally { c.close(); }
    }

    public long insertProduct(Product product) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", product.name.trim());
        contentValues.put("category", product.category == null ? "" : product.category.trim());
        contentValues.put("cost", Double.valueOf(product.cost));
        contentValues.put("price", Double.valueOf(product.price));
        contentValues.put("stock", Double.valueOf(product.stock));
        contentValues.put("min_stock", Double.valueOf(product.minStock));
        contentValues.put("barcode", product.barcode == null ? "" : product.barcode.trim());
        contentValues.put("expiry_date", product.expiryDate == null ? "" : product.expiryDate.trim());
        contentValues.put("image_path", product.imagePath == null ? "" : product.imagePath.trim());
        contentValues.put("created_at", nowText());
        return getWritableDatabase().insert("products", null, contentValues);
    }

    public void updateProduct(Product product) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", product.name.trim());
        contentValues.put("category", product.category == null ? "" : product.category.trim());
        contentValues.put("cost", Double.valueOf(product.cost));
        contentValues.put("price", Double.valueOf(product.price));
        contentValues.put("stock", Double.valueOf(product.stock));
        contentValues.put("min_stock", Double.valueOf(product.minStock));
        contentValues.put("barcode", product.barcode == null ? "" : product.barcode.trim());
        contentValues.put("expiry_date", product.expiryDate == null ? "" : product.expiryDate.trim());
        contentValues.put("image_path", product.imagePath == null ? "" : product.imagePath.trim());
        getWritableDatabase().update("products", contentValues, "id=?", new String[]{String.valueOf(product.id)});
    }

    public void deleteProduct(long j) {
        Product product = product(j);
        if (product != null && product.imagePath != null && !product.imagePath.isEmpty()) {
            try {
                // Usa la carpeta del negocio activo (no siempre product_images/).
                ProductImages.delete(this.appContext, j);
            } catch (Exception ignored) {
            }
        }
        getWritableDatabase().delete("products", "id=?", new String[]{String.valueOf(j)});
    }

    public void addStock(long j, double d) {
        getWritableDatabase().execSQL("UPDATE products SET stock = MAX(0, stock + ?) WHERE id=?", new Object[]{Double.valueOf(d), Long.valueOf(j)});
    }

    public double stockValue() {
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT IFNULL(SUM(cost*stock),0) FROM products", null);
        try {
            return cursorRawQuery.moveToFirst() ? cursorRawQuery.getDouble(0) : 0.0d;
        } finally {
            cursorRawQuery.close();
        }
    }

    public int productCount() {
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM products", null);
        try {
            return cursorRawQuery.moveToFirst() ? cursorRawQuery.getInt(0) : 0;
        } finally {
            cursorRawQuery.close();
        }
    }

    public int lowStockCount() {
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM products WHERE stock <= (CASE WHEN min_stock > 0 THEN min_stock ELSE ? END)", new String[]{String.valueOf(defaultMinStock())});
        try {
            return cursorRawQuery.moveToFirst() ? cursorRawQuery.getInt(0) : 0;
        } finally {
            cursorRawQuery.close();
        }
    }

    public int zeroStockCount() {
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM products WHERE stock = 0", null);
        try {
            return cursorRawQuery.moveToFirst() ? cursorRawQuery.getInt(0) : 0;
        } finally {
            cursorRawQuery.close();
        }
    }

    public int noBarcodeCount() {
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM products WHERE COALESCE(barcode, '') = ''", null);
        try {
            return cursorRawQuery.moveToFirst() ? cursorRawQuery.getInt(0) : 0;
        } finally {
            cursorRawQuery.close();
        }
    }

    public List<Category> categories() {
        ArrayList arrayList = new ArrayList();
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT * FROM categories ORDER BY name COLLATE NOCASE ASC", null);
        while (cursorRawQuery.moveToNext()) {
            try {
                Category category = new Category();
                category.id = cursorRawQuery.getLong(cursorRawQuery.getColumnIndexOrThrow("id"));
                category.name = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow("name"));
                category.cost = cursorRawQuery.getDouble(cursorRawQuery.getColumnIndexOrThrow("cost"));
                category.price = cursorRawQuery.getDouble(cursorRawQuery.getColumnIndexOrThrow("price"));
                arrayList.add(category);
            } catch (Throwable th) {
                cursorRawQuery.close();
                throw th;
            }
        }
        cursorRawQuery.close();
        return arrayList;
    }

    public Category category(String str) {
        Category category = null;
        if (str == null || str.trim().isEmpty()) {
            return null;
        }
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT * FROM categories WHERE name = ? COLLATE NOCASE", new String[]{str.trim()});
        try {
            if (cursorRawQuery.moveToFirst()) {
                category = new Category();
                category.id = cursorRawQuery.getLong(cursorRawQuery.getColumnIndexOrThrow("id"));
                category.name = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow("name"));
                category.cost = cursorRawQuery.getDouble(cursorRawQuery.getColumnIndexOrThrow("cost"));
                category.price = cursorRawQuery.getDouble(cursorRawQuery.getColumnIndexOrThrow("price"));
            }
            return category;
        } finally {
            cursorRawQuery.close();
        }
    }

    public Category categoryById(long j) {
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT * FROM categories WHERE id=?", new String[]{String.valueOf(j)});
        try {
            if (cursorRawQuery.moveToFirst()) {
                Category category = new Category();
                category.id = cursorRawQuery.getLong(cursorRawQuery.getColumnIndexOrThrow("id"));
                category.name = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow("name"));
                category.cost = cursorRawQuery.getDouble(cursorRawQuery.getColumnIndexOrThrow("cost"));
                category.price = cursorRawQuery.getDouble(cursorRawQuery.getColumnIndexOrThrow("price"));
                return category;
            }
            return null;
        } finally {
            cursorRawQuery.close();
        }
    }

    public long insertCategory(Category category) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", category.name.trim());
        contentValues.put("cost", Double.valueOf(category.cost));
        contentValues.put("price", Double.valueOf(category.price));
        contentValues.put("created_at", nowText());
        return getWritableDatabase().insert("categories", null, contentValues);
    }

    public void upsertCategory(String str, double d, double d2) {
        if (str == null || str.trim().isEmpty()) {
            return;
        }
        String strTrim = str.trim();
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.beginTransaction();
        try {
            Category category = category(strTrim);
            if (category == null) {
                Category category2 = new Category();
                category2.name = strTrim;
                category2.cost = d;
                category2.price = d2;
                insertCategory(category2);
            } else {
                ContentValues contentValues = new ContentValues();
                contentValues.put("name", strTrim);
                contentValues.put("cost", Double.valueOf(d));
                contentValues.put("price", Double.valueOf(d2));
                writableDatabase.update("categories", contentValues, "id=?", new String[]{String.valueOf(category.id)});
            }
            ContentValues contentValues2 = new ContentValues();
            contentValues2.put("category", strTrim);
            contentValues2.put("cost", Double.valueOf(d));
            contentValues2.put("price", Double.valueOf(d2));
            writableDatabase.update("products", contentValues2, "category = ? COLLATE NOCASE", new String[]{strTrim});
            writableDatabase.setTransactionSuccessful();
        } finally {
            writableDatabase.endTransaction();
        }
    }

    public void updateCategory(Category category) {
        Category category2;
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.beginTransaction();
        try {
            Cursor cursorRawQuery = writableDatabase.rawQuery("SELECT * FROM categories WHERE id=?", new String[]{String.valueOf(category.id)});
            try {
                if (!cursorRawQuery.moveToFirst()) {
                    category2 = null;
                } else {
                    category2 = new Category();
                    category2.name = cursorRawQuery.getString(cursorRawQuery.getColumnIndexOrThrow("name"));
                }
                cursorRawQuery.close();
                ContentValues contentValues = new ContentValues();
                contentValues.put("name", category.name.trim());
                contentValues.put("cost", Double.valueOf(category.cost));
                contentValues.put("price", Double.valueOf(category.price));
                writableDatabase.update("categories", contentValues, "id=?", new String[]{String.valueOf(category.id)});
                if (category2 != null && !category2.name.equalsIgnoreCase(category.name.trim())) {
                    ContentValues contentValues2 = new ContentValues();
                    contentValues2.put("category", category.name.trim());
                    writableDatabase.update("products", contentValues2, "category = ? COLLATE NOCASE", new String[]{category2.name});
                }
                ContentValues contentValues3 = new ContentValues();
                contentValues3.put("cost", Double.valueOf(category.cost));
                contentValues3.put("price", Double.valueOf(category.price));
                writableDatabase.update("products", contentValues3, "category = ? COLLATE NOCASE", new String[]{category.name.trim()});
                writableDatabase.setTransactionSuccessful();
                writableDatabase.endTransaction();
            } catch (Throwable th) {
                cursorRawQuery.close();
                throw th;
            }
        } catch (Throwable th2) {
            writableDatabase.endTransaction();
            throw th2;
        }
    }

    public void deleteCategory(long j) {
        getWritableDatabase().delete("categories", "id=?", new String[]{String.valueOf(j)});
    }

    public int categoryCount() {
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM categories", null);
        try {
            return cursorRawQuery.moveToFirst() ? cursorRawQuery.getInt(0) : 0;
        } finally {
            cursorRawQuery.close();
        }
    }

    public String registerSales(List<SaleItem> list) {
        return registerSale(list, "efectivo", 0L, "", "", "").error;
    }

    public SaleResult registerSale(List<SaleItem> list, String str, long j, String str2, String str3, String str4) {
        return registerSale(list, str, j, str2, str3, str4, 0.0d, 0.0d, 0.0d, false, "");
    }

    public SaleResult registerSale(List<SaleItem> list, String str, long j, String str2, String str3, String str4, double discount, double taxRate, double tip, boolean roundTotal) {
        return registerSale(list, str, j, str2, str3, str4, discount, taxRate, tip, roundTotal, "");
    }

    public SaleResult registerSale(List<SaleItem> list, String str, long j, String str2, String str3, String str4, double discount, double taxRate, double tip, boolean roundTotal, String userName) {
        return registerSale(list, str, j, str2, str3, str4, discount, taxRate, tip, roundTotal, userName, "");
    }

    public SaleResult registerSale(List<SaleItem> list, String str, long j, String str2, String str3, String str4, double discount, double taxRate, double tip, boolean roundTotal, String userName, String paymentReference) {
        SaleResult saleResult = new SaleResult();
        if (list == null || list.isEmpty()) {
            saleResult.error = "No hay productos en la venta";
            return saleResult;
        }
        boolean zEquals = "fiado".equals(normalizePaymentKey(str));
        String strTrim = str2 == null ? "" : str2.trim();
        if (zEquals && strTrim.isEmpty()) {
            saleResult.error = "Escribe el nombre del cliente";
            return saleResult;
        }
        if (discount < -0.000001d || taxRate < -0.000001d || tip < -0.000001d) {
            saleResult.error = "El descuento, el impuesto y la propina no pueden ser negativos";
            return saleResult;
        }
        String strTrim2 = str3 != null ? str3.trim() : "";
        String strUser = userName == null ? "" : userName.trim();
        String strRef = paymentReference == null ? "" : paymentReference.trim();
        if (strRef.length() > 120) {
            strRef = strRef.substring(0, 120);
        }
        if ("efectivo".equals(normalizePaymentKey(str))) {
            strRef = "";
        }
        String strToday = today();
        maybeAutoCloseCash();
        CashSession cajaAbierta = openSessionForDate(strToday);
        if (cajaAbierta == null) {
            saleResult.error = "La caja está cerrada. Abre la caja para poder vender.";
            return saleResult;
        }
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.beginTransaction();
        try {
            HashMap<Long, Double> map = new HashMap<>();
            String str7 = today();
            long jNextGroupId = nextGroupId(writableDatabase);
            int n = list.size();
            Product[] products = new Product[n];
            double[] lineSubtotals = new double[n];
            double[] lineBaseProfits = new double[n];
            double subtotal = 0.0d;
            int maxIndex = 0;
            for (int idx = 0; idx < n; idx++) {
                SaleItem next = list.get(idx);
                if (next.qty <= 0.0d) {
                    writableDatabase.endTransaction();
                    saleResult.error = "Cantidad inválida";
                    return saleResult;
                }
                Product product = product(next.productId);
                if (product == null) {
                    writableDatabase.endTransaction();
                    saleResult.error = "Producto no encontrado";
                    return saleResult;
                }
                Double prev = map.get(Long.valueOf(product.id));
                double dDoubleValue = prev != null ? prev.doubleValue() : 0.0d;
                if (!allowNegative() && product.stock - dDoubleValue < next.qty) {
                    writableDatabase.endTransaction();
                    saleResult.error = "Stock insuficiente de " + product.name + " (quedan " + qtyText(product.stock) + ")";
                    return saleResult;
                }
                products[idx] = product;
                lineSubtotals[idx] = round2(next.qty * next.price);
                lineBaseProfits[idx] = round2(lineSubtotals[idx] - round2(next.qty * product.cost));
                if (lineSubtotals[idx] > lineSubtotals[maxIndex]) {
                    maxIndex = idx;
                }
                subtotal = round2(subtotal + lineSubtotals[idx]);
                map.put(Long.valueOf(product.id), Double.valueOf(dDoubleValue + next.qty));
            }
            if (discount > subtotal + 0.005d) {
                writableDatabase.endTransaction();
                saleResult.error = "El descuento no puede superar el subtotal";
                return saleResult;
            }
            Charges charges = calculateCharges(subtotal, discount, taxRate, tip, roundTotal);
            double[] discountAlloc = allocate(charges.discount, lineSubtotals, subtotal, maxIndex);
            double[] taxAlloc = allocate(charges.tax, lineSubtotals, subtotal, maxIndex);
            double[] tipAlloc = allocate(charges.tip, lineSubtotals, subtotal, maxIndex);
            double[] roundingAlloc = new double[n];
            if (Math.abs(charges.rounding) > 0.000001d) {
                roundingAlloc[maxIndex] = charges.rounding;
            }
            for (int idx = 0; idx < n; idx++) {
                SaleItem next = list.get(idx);
                Product product = products[idx];
                double lineTotal = round2(lineSubtotals[idx] - discountAlloc[idx] + taxAlloc[idx] + tipAlloc[idx] + roundingAlloc[idx]);
                double lineProfit = round2(lineBaseProfits[idx] - discountAlloc[idx] + tipAlloc[idx] + roundingAlloc[idx]);
                ContentValues contentValues = new ContentValues();
                contentValues.put("product_id", Long.valueOf(product.id));
                contentValues.put("product_name", product.name);
                contentValues.put("qty", Double.valueOf(next.qty));
                contentValues.put("unit_price", Double.valueOf(next.price));
                contentValues.put("unit_cost", Double.valueOf(product.cost));
                contentValues.put("total", Double.valueOf(lineTotal));
                contentValues.put("profit", Double.valueOf(lineProfit));
                contentValues.put("date", str7);
                contentValues.put("created_at", nowText());
                contentValues.put("group_id", Long.valueOf(jNextGroupId));
                contentValues.put("payment", normalizePaymentKey(str));
                contentValues.put("payment_reference", strRef);
                contentValues.put("discount", Double.valueOf(discountAlloc[idx]));
                contentValues.put("tax_rate", Double.valueOf(charges.taxRate));
                contentValues.put("tax", Double.valueOf(taxAlloc[idx]));
                contentValues.put("tip", Double.valueOf(tipAlloc[idx]));
                contentValues.put("rounding", Double.valueOf(roundingAlloc[idx]));
                contentValues.put("user_name", strUser);
                contentValues.put("cash_session_id", Long.valueOf(cajaAbierta.id));
                writableDatabase.insert("sales", null, contentValues);
            }
            for (Map.Entry<Long, Double> entry : map.entrySet()) {
                Product product2 = product(entry.getKey().longValue());
                if (product2 != null) {
                    ContentValues contentValues2 = new ContentValues();
                    contentValues2.put("stock", Double.valueOf(product2.stock - entry.getValue().doubleValue()));
                    writableDatabase.update("products", contentValues2, "id=?", new String[]{String.valueOf(entry.getKey())});
                }
            }
            if (zEquals) {
                long jCustomer = j;
                if (jCustomer <= 0) {
                    jCustomer = findOrCreateCustomer(writableDatabase, strTrim);
                }
                saleResult.debtId = insertDebt(writableDatabase, jCustomer, strTrim, jNextGroupId, str7, strTrim2, round2(charges.total), str4);
            }
            saleResult.groupId = jNextGroupId;
            writableDatabase.setTransactionSuccessful();
            writableDatabase.endTransaction();
            return saleResult;
        } catch (Exception e) {
            if (writableDatabase.inTransaction()) {
                writableDatabase.endTransaction();
            }
            saleResult.error = e.getMessage() != null ? e.getMessage() : "No se pudo registrar la venta";
            return saleResult;
        }
    }

    private static double[] allocate(double amount, double[] weights, double totalWeight, int remainderIndex) {
        int n = weights.length;
        double[] res = new double[n];
        if (n == 0 || Math.abs(amount) < 0.000001d) {
            return res;
        }
        if (totalWeight <= 0.000001d) {
            res[remainderIndex] = round2(amount);
            return res;
        }
        double allocated = 0.0d;
        for (int i = 0; i < n; i++) {
            if (i == remainderIndex) {
                continue;
            }
            res[i] = round2(amount * weights[i] / totalWeight);
            allocated = round2(allocated + res[i]);
        }
        res[remainderIndex] = round2(amount - allocated);
        return res;
    }

    private static long nextGroupId(SQLiteDatabase sQLiteDatabase) {
        Cursor cursorRawQuery = sQLiteDatabase.rawQuery("SELECT IFNULL(MAX(group_id),0)+1 FROM sales", null);
        try {
            return cursorRawQuery.moveToFirst() ? cursorRawQuery.getLong(0) : 1L;
        } finally {
            cursorRawQuery.close();
        }
    }

    private static String qtyText(double d) {
        return d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d);
    }

    public List<Sale> salesForDate(String str) {
        ArrayList arrayList = new ArrayList();
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT * FROM sales WHERE date=? ORDER BY created_at DESC, id DESC", new String[]{str});
        while (cursorRawQuery.moveToNext()) {
            try {
                arrayList.add(readSale(cursorRawQuery));
            } catch (Throwable th) {
                cursorRawQuery.close();
                throw th;
            }
        }
        cursorRawQuery.close();
        return arrayList;
    }

    public List<Sale> allSales() {
        ArrayList arrayList = new ArrayList();
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT * FROM sales ORDER BY date DESC, created_at DESC, id DESC", null);
        while (cursorRawQuery.moveToNext()) {
            try {
                arrayList.add(readSale(cursorRawQuery));
            } catch (Throwable th) {
                cursorRawQuery.close();
                throw th;
            }
        }
        cursorRawQuery.close();
        return arrayList;
    }

    private Sale readSale(Cursor cursor) {
        Sale sale = new Sale();
        sale.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        sale.productId = cursor.getLong(cursor.getColumnIndexOrThrow("product_id"));
        sale.productName = cursor.getString(cursor.getColumnIndexOrThrow("product_name"));
        sale.qty = cursor.getDouble(cursor.getColumnIndexOrThrow("qty"));
        sale.unitPrice = cursor.getDouble(cursor.getColumnIndexOrThrow("unit_price"));
        sale.unitCost = cursor.getDouble(cursor.getColumnIndexOrThrow("unit_cost"));
        sale.total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"));
        sale.profit = cursor.getDouble(cursor.getColumnIndexOrThrow("profit"));
        sale.date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
        sale.createdAt = millisTime(cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
        int columnIndex = cursor.getColumnIndex("group_id");
        sale.groupId = columnIndex >= 0 ? cursor.getLong(columnIndex) : 0L;
        int columnIndex2 = cursor.getColumnIndex("payment");
        String str = "efectivo";
        String string = columnIndex2 >= 0 ? cursor.getString(columnIndex2) : "efectivo";
        if (string != null && !string.isEmpty()) {
            str = string;
        }
        sale.payment = str;
        int refIndex = cursor.getColumnIndex("payment_reference");
        String refValue = refIndex >= 0 ? cursor.getString(refIndex) : "";
        sale.paymentReference = refValue == null ? "" : refValue.trim();
        sale.discount = readColumnDouble(cursor, "discount");
        sale.taxRate = readColumnDouble(cursor, "tax_rate");
        sale.tax = readColumnDouble(cursor, "tax");
        sale.tip = readColumnDouble(cursor, "tip");
        sale.rounding = readColumnDouble(cursor, "rounding");
        int userIndex = cursor.getColumnIndex("user_name");
        String userName = userIndex >= 0 ? cursor.getString(userIndex) : "";
        sale.userName = userName == null ? "" : userName.trim();
        int cashIndex = cursor.getColumnIndex("cash_session_id");
        sale.cashSessionId = cashIndex >= 0 ? cursor.getLong(cashIndex) : 0L;
        return sale;
    }

    private static double readColumnDouble(Cursor cursor, String column) {
        int index = cursor.getColumnIndex(column);
        return index >= 0 ? cursor.getDouble(index) : 0.0d;
    }

    public List<SaleGroup> saleGroupsForMonth(String str) {
        ArrayList<SaleGroup> result = new ArrayList();
        Cursor cursor = getReadableDatabase().rawQuery("SELECT DISTINCT date FROM sales WHERE date LIKE ? ORDER BY date DESC", new String[]{str + "%"});
        while (cursor.moveToNext()) {
            result.addAll(saleGroupsForDate(cursor.getString(0)));
        }
        cursor.close();
        return result;
    }

    public List<SaleGroup> saleGroupsForYear(String str) {
        ArrayList<SaleGroup> result = new ArrayList();
        Cursor cursor = getReadableDatabase().rawQuery("SELECT DISTINCT date FROM sales WHERE date LIKE ? ORDER BY date DESC", new String[]{str + "-%"});
        while (cursor.moveToNext()) {
            result.addAll(saleGroupsForDate(cursor.getString(0)));
        }
        cursor.close();
        return result;
    }

    public List<SaleGroup> saleGroupsForDate(String str) {
        List<Sale> listSalesForDate = salesForDate(str);
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (Sale sale : listSalesForDate) {
            long j = sale.groupId > 0 ? sale.groupId : -sale.id;
            SaleGroup saleGroup = (SaleGroup) linkedHashMap.get(Long.valueOf(j));
            if (saleGroup == null) {
                saleGroup = new SaleGroup();
                saleGroup.groupId = j;
                saleGroup.rawGroupId = sale.groupId;
                saleGroup.date = sale.date;
                saleGroup.createdAt = sale.createdAt;
                saleGroup.payment = sale.payment;
                if (saleGroup.paymentReference.isEmpty() && sale.paymentReference != null) {
                    saleGroup.paymentReference = sale.paymentReference;
                }
                saleGroup.taxRate = sale.taxRate;
                linkedHashMap.put(Long.valueOf(j), saleGroup);
            }
            if (saleGroup.userName.isEmpty() && !sale.userName.isEmpty()) {
                saleGroup.userName = sale.userName;
            }
            saleGroup.lines.add(sale);
            saleGroup.total = round2(saleGroup.total + sale.total);
            saleGroup.profit = round2(saleGroup.profit + sale.profit);
            saleGroup.subtotal = round2(saleGroup.subtotal + sale.subtotal());
            saleGroup.discount = round2(saleGroup.discount + sale.discount);
            saleGroup.tax = round2(saleGroup.tax + sale.tax);
            saleGroup.tip = round2(saleGroup.tip + sale.tip);
            saleGroup.rounding = round2(saleGroup.rounding + sale.rounding);
        }
        ArrayList<SaleGroup> arrayList = new ArrayList(linkedHashMap.values());
        for (SaleGroup saleGroup2 : arrayList) {
            if (saleGroup2.rawGroupId > 0) {
                saleGroup2.debtId = debtIdForGroup(saleGroup2.rawGroupId);
            }
            Collections.reverse(saleGroup2.lines);
        }
        return arrayList;
    }

    public void deleteSaleGroup(long j) {
        long j2;
        double d;
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.beginTransaction();
        try {
            if (j > 0) {
                ArrayList<double[]> arrayList = new ArrayList();
                Cursor cursorRawQuery = writableDatabase.rawQuery("SELECT product_id, qty FROM sales WHERE group_id=?", new String[]{String.valueOf(j)});
                while (cursorRawQuery.moveToNext()) {
                    try {
                        arrayList.add(new double[]{cursorRawQuery.getLong(0), cursorRawQuery.getDouble(1)});
                    } catch (Throwable th) {
                        cursorRawQuery.close();
                        throw th;
                    }
                }
                cursorRawQuery.close();
                for (double[] dArr : arrayList) {
                    writableDatabase.execSQL("UPDATE products SET stock = stock + ? WHERE id=?", new Object[]{Double.valueOf(dArr[1]), Long.valueOf((long) dArr[0])});
                }
                Cursor cursorRawQuery2 = writableDatabase.rawQuery("SELECT id FROM debts WHERE group_id=?", new String[]{String.valueOf(j)});
                ArrayList<Long> arrayList2 = new ArrayList();
                while (cursorRawQuery2.moveToNext()) {
                    try {
                        arrayList2.add(Long.valueOf(cursorRawQuery2.getLong(0)));
                    } catch (Throwable th2) {
                        cursorRawQuery2.close();
                        throw th2;
                    }
                }
                cursorRawQuery2.close();
                for (Long l : arrayList2) {
                    writableDatabase.delete("debt_payments", "debt_id=?", new String[]{String.valueOf(l)});
                    writableDatabase.delete("debts", "id=?", new String[]{String.valueOf(l)});
                }
                writableDatabase.delete("sales", "group_id=?", new String[]{String.valueOf(j)});
            } else {
                long j3 = -j;
                Cursor cursorRawQuery3 = writableDatabase.rawQuery("SELECT product_id, qty FROM sales WHERE id=?", new String[]{String.valueOf(j3)});
                try {
                    if (!cursorRawQuery3.moveToFirst()) {
                        j2 = -1;
                        d = 0.0d;
                    } else {
                        j2 = cursorRawQuery3.getLong(0);
                        d = cursorRawQuery3.getDouble(1);
                    }
                    cursorRawQuery3.close();
                    writableDatabase.delete("sales", "id=?", new String[]{String.valueOf(j3)});
                    if (j2 > 0) {
                        writableDatabase.execSQL("UPDATE products SET stock = stock + ? WHERE id=?", new Object[]{Double.valueOf(d), Long.valueOf(j2)});
                    }
                } catch (Throwable th3) {
                    cursorRawQuery3.close();
                    throw th3;
                }
            }
            writableDatabase.setTransactionSuccessful();
            writableDatabase.endTransaction();
        } catch (Throwable th4) {
            writableDatabase.endTransaction();
            throw th4;
        }
    }

    public double[] totalsForDate(String str) {
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT COUNT(*), IFNULL(SUM(total),0), IFNULL(SUM(profit),0), IFNULL(SUM(qty),0), IFNULL(SUM(unit_cost*qty),0) FROM sales WHERE date=?", new String[]{str});
        try {
            return cursorRawQuery.moveToFirst() ? new double[]{cursorRawQuery.getDouble(0), cursorRawQuery.getDouble(1), cursorRawQuery.getDouble(2), cursorRawQuery.getDouble(3), cursorRawQuery.getDouble(4)} : new double[]{0.0d, 0.0d, 0.0d, 0.0d, 0.0d};
        } finally {
            cursorRawQuery.close();
        }
    }

    public double[] totalsAll() {
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT COUNT(*), IFNULL(SUM(total),0), IFNULL(SUM(profit),0), IFNULL(SUM(qty),0), IFNULL(SUM(unit_cost*qty),0) FROM sales", null);
        try {
            return cursorRawQuery.moveToFirst() ? new double[]{cursorRawQuery.getDouble(0), cursorRawQuery.getDouble(1), cursorRawQuery.getDouble(2), cursorRawQuery.getDouble(3), cursorRawQuery.getDouble(4)} : new double[]{0.0d, 0.0d, 0.0d, 0.0d, 0.0d};
        } finally {
            cursorRawQuery.close();
        }
    }

    public Map<String, DayStat> salesByDay(String str) {
        HashMap map = new HashMap();
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT date, COUNT(*), IFNULL(SUM(total),0), IFNULL(SUM(profit),0) FROM sales WHERE date LIKE ? GROUP BY date", new String[]{str + "-%"});
        while (cursorRawQuery.moveToNext()) {
            try {
                DayStat dayStat = new DayStat();
                dayStat.count = cursorRawQuery.getInt(1);
                dayStat.revenue = cursorRawQuery.getDouble(2);
                dayStat.profit = cursorRawQuery.getDouble(3);
                map.put(cursorRawQuery.getString(0), dayStat);
            } catch (Throwable th) {
                cursorRawQuery.close();
                throw th;
            }
        }
        cursorRawQuery.close();
        return map;
    }

    public List<String> saleMonths() {
        ArrayList<String> result = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT DISTINCT substr(date,1,7) AS month FROM sales WHERE date IS NOT NULL AND length(date) >= 7 ORDER BY month DESC",
                null);
        try {
            while (cursor.moveToNext()) {
                String month = cursor.getString(0);
                if (month != null && month.matches("\\d{4}-\\d{2}")) {
                    result.add(month);
                }
            }
        } finally {
            cursor.close();
        }
        return result;
    }

    public double[] totalsForMonth(String str) {
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT COUNT(*), IFNULL(SUM(total),0), IFNULL(SUM(profit),0), IFNULL(SUM(qty),0), IFNULL(SUM(unit_cost*qty),0) FROM sales WHERE date LIKE ?", new String[]{str + "-%"});
        try {
            return cursorRawQuery.moveToFirst() ? new double[]{cursorRawQuery.getDouble(0), cursorRawQuery.getDouble(1), cursorRawQuery.getDouble(2), cursorRawQuery.getDouble(3), cursorRawQuery.getDouble(4)} : new double[]{0.0d, 0.0d, 0.0d, 0.0d, 0.0d};
        } finally {
            cursorRawQuery.close();
        }
    }

    public double[] totalsForYear(String str) {
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT COUNT(*), IFNULL(SUM(total),0), IFNULL(SUM(profit),0), IFNULL(SUM(qty),0), IFNULL(SUM(unit_cost*qty),0) FROM sales WHERE date LIKE ?", new String[]{str + "-%"});
        try {
            return cursorRawQuery.moveToFirst() ? new double[]{cursorRawQuery.getDouble(0), cursorRawQuery.getDouble(1), cursorRawQuery.getDouble(2), cursorRawQuery.getDouble(3), cursorRawQuery.getDouble(4)} : new double[]{0.0d, 0.0d, 0.0d, 0.0d, 0.0d};
        } finally {
            cursorRawQuery.close();
        }
    }

    public void deleteSale(long j) {
        long j2;
        double d;
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.beginTransaction();
        try {
            Cursor cursorRawQuery = writableDatabase.rawQuery("SELECT product_id, qty FROM sales WHERE id=?", new String[]{String.valueOf(j)});
            try {
                if (!cursorRawQuery.moveToFirst()) {
                    j2 = -1;
                    d = 0.0d;
                } else {
                    j2 = cursorRawQuery.getLong(0);
                    d = cursorRawQuery.getDouble(1);
                }
                cursorRawQuery.close();
                writableDatabase.delete("sales", "id=?", new String[]{String.valueOf(j)});
                if (j2 > 0) {
                    writableDatabase.execSQL("UPDATE products SET stock = stock + ? WHERE id=?", new Object[]{Double.valueOf(d), Long.valueOf(j2)});
                }
                writableDatabase.setTransactionSuccessful();
                writableDatabase.endTransaction();
            } catch (Throwable th) {
                cursorRawQuery.close();
                throw th;
            }
        } catch (Throwable th2) {
            writableDatabase.endTransaction();
            throw th2;
        }
    }

    public int saleCount() {
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM sales", null);
        try {
            return cursorRawQuery.moveToFirst() ? cursorRawQuery.getInt(0) : 0;
        } finally {
            cursorRawQuery.close();
        }
    }

    public List<Customer> customers() {
        ArrayList arrayList = new ArrayList();
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT c.id, c.name, IFNULL(c.phone,''), IFNULL(c.address,''), IFNULL(c.whatsapp,''), IFNULL(c.note,''), IFNULL((SELECT SUM(d.amount) FROM debts d WHERE d.customer_id=c.id),0), IFNULL((SELECT SUM(p.amount) FROM debt_payments p JOIN debts d2 ON d2.id=p.debt_id WHERE d2.customer_id=c.id),0), (SELECT COUNT(*) FROM debts d3 WHERE d3.customer_id=c.id AND d3.amount > IFNULL((SELECT SUM(p2.amount) FROM debt_payments p2 WHERE p2.debt_id=d3.id),0)) FROM customers c ORDER BY c.name COLLATE NOCASE ASC", null);
        while (cursorRawQuery.moveToNext()) {
            try {
                Customer customer = new Customer();
                customer.id = cursorRawQuery.getLong(0);
                customer.name = cursorRawQuery.getString(1);
                customer.phone = cursorRawQuery.getString(2);
                customer.address = cursorRawQuery.getString(3);
                customer.whatsapp = cursorRawQuery.getString(4);
                customer.note = cursorRawQuery.getString(5);
                customer.balance = round2(cursorRawQuery.getDouble(6) - cursorRawQuery.getDouble(7));
                customer.openDebts = cursorRawQuery.getInt(8);
                arrayList.add(customer);
            } catch (Throwable th) {
                cursorRawQuery.close();
                throw th;
            }
        }
        cursorRawQuery.close();
        return arrayList;
    }

    public Customer customer(long j) {
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT id, name, IFNULL(phone,''), IFNULL(address,''), IFNULL(whatsapp,''), IFNULL(note,'') FROM customers WHERE id=?", new String[]{String.valueOf(j)});
        try {
            if (cursorRawQuery.moveToFirst()) {
                Customer customer = new Customer();
                customer.id = cursorRawQuery.getLong(0);
                customer.name = cursorRawQuery.getString(1);
                customer.phone = cursorRawQuery.getString(2);
                customer.address = cursorRawQuery.getString(3);
                customer.whatsapp = cursorRawQuery.getString(4);
                customer.note = cursorRawQuery.getString(5);
                return customer;
            }
            return null;
        } finally {
            cursorRawQuery.close();
        }
    }

    public long customerIdByName(String str) {
        if (str == null || str.trim().isEmpty()) {
            return 0L;
        }
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT id FROM customers WHERE name = ? COLLATE NOCASE", new String[]{str.trim()});
        try {
            return cursorRawQuery.moveToFirst() ? cursorRawQuery.getLong(0) : 0L;
        } finally {
            cursorRawQuery.close();
        }
    }

    private long findOrCreateCustomer(SQLiteDatabase sQLiteDatabase, String str) {
        String strTrim = str == null ? "" : str.trim();
        if (strTrim.isEmpty()) {
            return 0L;
        }
        Cursor cursorRawQuery = sQLiteDatabase.rawQuery("SELECT id FROM customers WHERE name = ? COLLATE NOCASE", new String[]{strTrim});
        try {
            if (cursorRawQuery.moveToFirst()) {
                long j = cursorRawQuery.getLong(0);
                cursorRawQuery.close();
                return j;
            }
            cursorRawQuery.close();
            ContentValues contentValues = new ContentValues();
            contentValues.put("name", strTrim);
            contentValues.put("phone", "");
            contentValues.put("address", "");
            contentValues.put("whatsapp", "");
            contentValues.put("note", "");
            contentValues.put("created_at", nowText());
            return sQLiteDatabase.insert("customers", null, contentValues);
        } catch (Throwable th) {
            cursorRawQuery.close();
            throw th;
        }
    }

    public long insertCustomer(Customer customer) {
        String strTrim = customer.name == null ? "" : customer.name.trim();
        if (strTrim.isEmpty()) {
            return 0L;
        }
        long jCustomerIdByName = customerIdByName(strTrim);
        if (jCustomerIdByName > 0) {
            return jCustomerIdByName;
        }
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", strTrim);
        contentValues.put("phone", customer.phone == null ? "" : customer.phone.trim());
        contentValues.put("address", customer.address == null ? "" : customer.address.trim());
        contentValues.put("whatsapp", customer.whatsapp == null ? "" : customer.whatsapp.trim());
        contentValues.put("note", customer.note != null ? customer.note.trim() : "");
        contentValues.put("created_at", nowText());
        return getWritableDatabase().insert("customers", null, contentValues);
    }

    public boolean updateCustomer(Customer customer) {
        String strTrim = customer.name == null ? "" : customer.name.trim();
        if (strTrim.isEmpty()) {
            return false;
        }
        long jCustomerIdByName = customerIdByName(strTrim);
        if (jCustomerIdByName > 0 && jCustomerIdByName != customer.id) {
            return false;
        }
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", strTrim);
        contentValues.put("phone", customer.phone == null ? "" : customer.phone.trim());
        contentValues.put("address", customer.address == null ? "" : customer.address.trim());
        contentValues.put("whatsapp", customer.whatsapp == null ? "" : customer.whatsapp.trim());
        contentValues.put("note", customer.note != null ? customer.note.trim() : "");
        SQLiteDatabase writableDatabase = getWritableDatabase();
        int iUpdate = writableDatabase.update("customers", contentValues, "id=?", new String[]{String.valueOf(customer.id)});
        ContentValues contentValues2 = new ContentValues();
        contentValues2.put("customer_name", strTrim);
        writableDatabase.update("debts", contentValues2, "customer_id=?", new String[]{String.valueOf(customer.id)});
        return iUpdate > 0;
    }

    public String deleteCustomer(long j) {
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM debts WHERE customer_id=?", new String[]{String.valueOf(j)});
        try {
            int i = cursorRawQuery.moveToFirst() ? cursorRawQuery.getInt(0) : 0;
            cursorRawQuery.close();
            if (i > 0) {
                return "Este cliente tiene deudas registradas";
            }
            getWritableDatabase().delete("customers", "id=?", new String[]{String.valueOf(j)});
            return null;
        } catch (Throwable th) {
            cursorRawQuery.close();
            throw th;
        }
    }

    public int customerCount() {
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM customers", null);
        try {
            return cursorRawQuery.moveToFirst() ? cursorRawQuery.getInt(0) : 0;
        } finally {
            cursorRawQuery.close();
        }
    }

    private Debt readDebt(Cursor cursor) {
        Debt debt = new Debt();
        debt.id = cursor.getLong(0);
        debt.customerId = cursor.getLong(1);
        debt.customerName = cursor.getString(2);
        debt.groupId = cursor.getLong(3);
        debt.date = cursor.getString(4);
        debt.dueDate = cursor.getString(5);
        debt.amount = round2(cursor.getDouble(6));
        debt.paid = round2(cursor.getDouble(7));
        debt.note = cursor.getString(8);
        return debt;
    }

    public List<Debt> debts(boolean z) {
        ArrayList arrayList = new ArrayList();
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT d.id, d.customer_id, d.customer_name, d.group_id, d.date, IFNULL(d.due_date,''), d.amount, IFNULL((SELECT SUM(p.amount) FROM debt_payments p WHERE p.debt_id=d.id),0) AS paid, IFNULL(d.note,'') FROM debts d ORDER BY d.date DESC, d.id DESC", null);
        while (cursorRawQuery.moveToNext()) {
            try {
                Debt debt = readDebt(cursorRawQuery);
                if (!z || !debt.isPaid()) {
                    arrayList.add(debt);
                }
            } catch (Throwable th) {
                cursorRawQuery.close();
                throw th;
            }
        }
        cursorRawQuery.close();
        Collections.sort(arrayList, new Comparator<Debt>() { // from class: com.unicorniosoftware.uniinvent.Db.1
            @Override // java.util.Comparator
            public int compare(Debt debt2, Debt debt3) {
                boolean zIsPaid = debt2.isPaid();
                boolean zIsPaid2 = debt3.isPaid();
                if (zIsPaid != zIsPaid2) {
                    return (zIsPaid ? 1 : 0) - (zIsPaid2 ? 1 : 0);
                }
                return debt3.date.compareTo(debt2.date);
            }
        });
        return arrayList;
    }

    public Debt debt(long j) {
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT d.id, d.customer_id, d.customer_name, d.group_id, d.date, IFNULL(d.due_date,''), d.amount, IFNULL((SELECT SUM(p.amount) FROM debt_payments p WHERE p.debt_id=d.id),0) AS paid, IFNULL(d.note,'') FROM debts d WHERE d.id=?", new String[]{String.valueOf(j)});
        try {
            return cursorRawQuery.moveToFirst() ? readDebt(cursorRawQuery) : null;
        } finally {
            cursorRawQuery.close();
        }
    }

    public List<Debt> debtsForCustomer(long j) {
        ArrayList arrayList = new ArrayList();
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT d.id, d.customer_id, d.customer_name, d.group_id, d.date, IFNULL(d.due_date,''), d.amount, IFNULL((SELECT SUM(p.amount) FROM debt_payments p WHERE p.debt_id=d.id),0) AS paid, IFNULL(d.note,'') FROM debts d WHERE d.customer_id=? ORDER BY d.date DESC, d.id DESC", new String[]{String.valueOf(j)});
        while (cursorRawQuery.moveToNext()) {
            try {
                arrayList.add(readDebt(cursorRawQuery));
            } catch (Throwable th) {
                cursorRawQuery.close();
                throw th;
            }
        }
        cursorRawQuery.close();
        return arrayList;
    }

    public long debtIdForGroup(long j) {
        if (j <= 0) {
            return 0L;
        }
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT id FROM debts WHERE group_id=? ORDER BY id DESC LIMIT 1", new String[]{String.valueOf(j)});
        try {
            return cursorRawQuery.moveToFirst() ? cursorRawQuery.getLong(0) : 0L;
        } finally {
            cursorRawQuery.close();
        }
    }

    private long insertDebt(SQLiteDatabase sQLiteDatabase, long j, String str, long j2, String str2, String str3, double d, String str4) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("customer_id", Long.valueOf(j));
        contentValues.put("customer_name", str == null ? "" : str.trim());
        contentValues.put("group_id", Long.valueOf(j2));
        contentValues.put("date", str2);
        contentValues.put("due_date", str3 == null ? "" : str3.trim());
        contentValues.put("amount", Double.valueOf(round2(d)));
        contentValues.put("note", str4 != null ? str4.trim() : "");
        contentValues.put("created_at", nowText());
        return sQLiteDatabase.insert("debts", null, contentValues);
    }

    public long addDebt(Debt debt) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.beginTransaction();
        try {
            String strTrim = debt.customerName == null ? "" : debt.customerName.trim();
            long jFindOrCreateCustomer = debt.customerId;
            if (jFindOrCreateCustomer <= 0) {
                jFindOrCreateCustomer = findOrCreateCustomer(writableDatabase, strTrim);
            }
            long j = jFindOrCreateCustomer;
            Customer customer = j > 0 ? customer(j) : null;
            if (customer != null) {
                strTrim = customer.name;
            }
            long jInsertDebt = insertDebt(writableDatabase, j, strTrim, debt.groupId, debt.date, debt.dueDate, debt.amount, debt.note);
            writableDatabase.setTransactionSuccessful();
            return jInsertDebt;
        } finally {
            writableDatabase.endTransaction();
        }
    }

    public void updateDebt(Debt debt) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.beginTransaction();
        try {
            String strTrim = "";
            String strTrim2 = debt.customerName == null ? "" : debt.customerName.trim();
            long jFindOrCreateCustomer = debt.customerId;
            if (jFindOrCreateCustomer <= 0) {
                jFindOrCreateCustomer = findOrCreateCustomer(writableDatabase, strTrim2);
            }
            Customer customer = jFindOrCreateCustomer > 0 ? customer(jFindOrCreateCustomer) : null;
            if (customer != null) {
                strTrim2 = customer.name;
            }
            ContentValues contentValues = new ContentValues();
            contentValues.put("customer_id", Long.valueOf(jFindOrCreateCustomer));
            contentValues.put("customer_name", strTrim2);
            contentValues.put("date", debt.date);
            contentValues.put("due_date", debt.dueDate == null ? "" : debt.dueDate.trim());
            contentValues.put("amount", Double.valueOf(round2(debt.amount)));
            if (debt.note != null) {
                strTrim = debt.note.trim();
            }
            contentValues.put("note", strTrim);
            writableDatabase.update("debts", contentValues, "id=?", new String[]{String.valueOf(debt.id)});
            writableDatabase.setTransactionSuccessful();
        } finally {
            writableDatabase.endTransaction();
        }
    }

    public void deleteDebt(long j) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.beginTransaction();
        try {
            writableDatabase.delete("debt_payments", "debt_id=?", new String[]{String.valueOf(j)});
            writableDatabase.delete("debts", "id=?", new String[]{String.valueOf(j)});
            writableDatabase.setTransactionSuccessful();
        } finally {
            writableDatabase.endTransaction();
        }
    }

    public int deletePaidDebts() {
        int count = 0;
        List<Debt> all = debts(false);
        for (Debt d : all) {
            if (d.isPaid()) {
                deleteDebt(d.id);
                count++;
            }
        }
        return count;
    }

    public List<Payment> paymentsForDebt(long j) {
        ArrayList arrayList = new ArrayList();
        Cursor cursorRawQuery = getReadableDatabase().rawQuery("SELECT id, debt_id, amount, date, IFNULL(note,'') FROM debt_payments WHERE debt_id=? ORDER BY date DESC, id DESC", new String[]{String.valueOf(j)});
        while (cursorRawQuery.moveToNext()) {
            try {
                Payment payment = new Payment();
                payment.id = cursorRawQuery.getLong(0);
                payment.debtId = cursorRawQuery.getLong(1);
                payment.amount = cursorRawQuery.getDouble(2);
                payment.date = cursorRawQuery.getString(3);
                payment.note = cursorRawQuery.getString(4);
                arrayList.add(payment);
            } catch (Throwable th) {
                cursorRawQuery.close();
                throw th;
            }
        }
        cursorRawQuery.close();
        return arrayList;
    }

    public String addPayment(long j, double d, String str, String str2) {
        double dRound2 = round2(d);
        if (dRound2 <= 0.0d) {
            return "Escribe un monto mayor que 0";
        }
        Debt debt = debt(j);
        if (debt == null) {
            return "Deuda no encontrada";
        }
        double dBalance = debt.balance();
        if (dBalance <= 0.0d) {
            return "Esta deuda ya está pagada";
        }
        if (dRound2 > 0.005d + dBalance) {
            return "El abono supera el saldo (" + qtyText(dBalance) + ")";
        }
        if (dRound2 > dBalance) {
            dRound2 = dBalance;
        }
        ContentValues contentValues = new ContentValues();
        contentValues.put("debt_id", Long.valueOf(j));
        contentValues.put("amount", Double.valueOf(dRound2));
        contentValues.put("date", (str == null || str.trim().isEmpty()) ? today() : str.trim());
        contentValues.put("note", str2 == null ? "" : str2.trim());
        contentValues.put("created_at", nowText());
        getWritableDatabase().insert("debt_payments", null, contentValues);
        return null;
    }

    public void deletePayment(long j) {
        getWritableDatabase().delete("debt_payments", "id=?", new String[]{String.valueOf(j)});
    }

    public double totalReceivable() {
        Iterator<Debt> it = debts(true).iterator();
        double d = 0.0d;
        while (it.hasNext()) {
            double dBalance = it.next().balance();
            if (dBalance > 0.0d) {
                d += dBalance;
            }
        }
        return round2(d);
    }

    public int openDebtCount() {
        int i = 0;
        for (Debt debt : debts(true)) {
            i++;
        }
        return i;
    }

    public int overdueDebtCount() {
        Iterator<Debt> it = debts(true).iterator();
        int i = 0;
        while (it.hasNext()) {
            if (it.next().isOverdue()) {
                i++;
            }
        }
        return i;
    }

    public int debtorCount() {
        HashMap map = new HashMap();
        for (Debt debt : debts(true)) {
            map.put(Long.valueOf(debt.customerId > 0 ? debt.customerId : -debt.id), Boolean.TRUE);
        }
        return map.size();
    }

    public int[] importData(List<Product> list, List<Sale> list2, List<Category> list3, List<Customer> list4, List<Debt> list5, boolean z) {
        String str;
        String str2;
        String str3;
        String str4;
        Iterator<Debt> it;
        int i;
        String str5 = null;
        String str6;
        String str7;
        String str8;
        int i2;
        HashMap map;
        String str9;
        String str10 = "amount";
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.beginTransaction();
        String str11 = "debts";
        String str12 = "debt_payments";
        String str13 = "customers";
        if (z) {
            try {
                writableDatabase.delete("debt_payments", null, null);
                writableDatabase.delete("debts", null, null);
                writableDatabase.delete("customers", null, null);
                writableDatabase.delete("sales", null, null);
                writableDatabase.delete("products", null, null);
                writableDatabase.delete("categories", null, null);
            } catch (Throwable th) {
                writableDatabase.endTransaction();
                throw th;
            }
        }
        HashMap map2 = new HashMap();
        Cursor cursorRawQuery = writableDatabase.rawQuery("SELECT id, name FROM products", null);
        while (cursorRawQuery.moveToNext()) {
            try {
                map2.put(key(cursorRawQuery.getString(1)), Long.valueOf(cursorRawQuery.getLong(0)));
            } catch (Throwable th2) {
                cursorRawQuery.close();
                throw th2;
            }
        }
        cursorRawQuery.close();
        long jCurrentTimeMillis = System.currentTimeMillis();
        Iterator<Product> it2 = list.iterator();
        int i3 = 0;
        while (true) {
            str = "name";
            str12 = str12;
            str2 = "created_at";
            str11 = str11;
            if (!it2.hasNext()) {
                break;
            }
            it2 = it2;
            Product next = it2.next();
            str10 = str10;
            String strKey = key(next.name);
            if (!z && map2.containsKey(strKey)) {
                next.id = ((Long) map2.get(strKey)).longValue();
            } else {
                ContentValues contentValues = new ContentValues();
                String str14 = str13;
                contentValues.put("name", next.name);
                contentValues.put("category", next.category == null ? "" : next.category);
                contentValues.put("cost", Double.valueOf(next.cost));
                contentValues.put("price", Double.valueOf(next.price));
                contentValues.put("stock", Double.valueOf(next.stock));
                contentValues.put("min_stock", Double.valueOf(next.minStock));
                contentValues.put("barcode", next.barcode == null ? "" : next.barcode.trim());
                contentValues.put("created_at", textTime(jCurrentTimeMillis));
                long jInsert = writableDatabase.insert("products", null, contentValues);
                if (jInsert > 0) {
                    next.id = jInsert;
                    map2.put(strKey, Long.valueOf(jInsert));
                    i3++;
                }
                str13 = str14;
            }
        }
        String str15 = str10;
        String str16 = "";
        String str17 = str13;
        HashMap map3 = new HashMap();
        Cursor cursorRawQuery2 = writableDatabase.rawQuery("SELECT name FROM categories", null);
        while (cursorRawQuery2.moveToNext()) {
            try {
                map3.put(key(cursorRawQuery2.getString(0)), Boolean.TRUE);
            } catch (Throwable th3) {
                cursorRawQuery2.close();
                throw th3;
            }
        }
        cursorRawQuery2.close();
        Iterator<Category> it3 = list3.iterator();
        int i4 = 0;
        while (it3.hasNext()) {
            Category next2 = it3.next();
            String strKey2 = key(next2.name);
            if (strKey2.length() == 0 || map3.containsKey(strKey2)) {
                it3 = it3;
                map2 = map2;
                i3 = i3;
                str = str;
            } else {
                Iterator<Category> it4 = it3;
                ContentValues contentValues2 = new ContentValues();
                int i5 = i3;
                contentValues2.put(str, next2.name);
                String str18 = str;
                HashMap map4 = map2;
                contentValues2.put("cost", Double.valueOf(next2.cost));
                contentValues2.put("price", Double.valueOf(next2.price));
                contentValues2.put("created_at", textTime(jCurrentTimeMillis));
                if (writableDatabase.insert("categories", null, contentValues2) > 0) {
                    map3.put(strKey2, Boolean.TRUE);
                    i4++;
                }
                it3 = it4;
                map2 = map4;
                i3 = i5;
                str = str18;
            }
        }
        String str19 = str;
        int i6 = i3;
        HashMap map5 = map2;
        Iterator<Sale> it5 = list2.iterator();
        int i7 = 0;
        while (true) {
            str3 = "group_id";
            str4 = "date";
            if (!it5.hasNext()) {
                break;
            }
            Sale next3 = it5.next();
            HashMap map6 = map5;
            Long l = (Long) map6.get(key(next3.productName));
            ContentValues contentValues3 = new ContentValues();
            contentValues3.put("product_id", Long.valueOf(l == null ? 0L : l.longValue()));
            contentValues3.put("product_name", next3.productName);
            contentValues3.put("qty", Double.valueOf(next3.qty));
            contentValues3.put("unit_price", Double.valueOf(next3.unitPrice));
            contentValues3.put("unit_cost", Double.valueOf(next3.unitCost));
            contentValues3.put("total", Double.valueOf(next3.total));
            contentValues3.put("profit", Double.valueOf(next3.profit));
            contentValues3.put("date", next3.date);
            contentValues3.put("created_at", textTime(next3.createdAt > 0 ? next3.createdAt : jCurrentTimeMillis));
            contentValues3.put("group_id", (Integer) 0);
            String paymentKey = normalizePaymentKey(next3.payment);
            String saleRef = next3.paymentReference == null ? "" : next3.paymentReference.trim();
            if (saleRef.length() > 120) {
                saleRef = saleRef.substring(0, 120);
            }
            if ("efectivo".equals(paymentKey)) {
                saleRef = "";
            }
            contentValues3.put("payment", paymentKey);
            contentValues3.put("payment_reference", saleRef);
            contentValues3.put("user_name", next3.userName == null ? "" : next3.userName.trim());
            if (writableDatabase.insert("sales", null, contentValues3) > 0) {
                i7++;
            }
            map5 = map6;
        }
        HashMap map7 = new HashMap();
        Cursor cursorRawQuery3 = writableDatabase.rawQuery("SELECT name FROM customers", null);
        while (cursorRawQuery3.moveToNext()) {
            try {
                map7.put(key(cursorRawQuery3.getString(0)), Boolean.TRUE);
            } catch (Throwable th4) {
                cursorRawQuery3.close();
                throw th4;
            }
        }
        cursorRawQuery3.close();
        Iterator<Customer> it6 = list4.iterator();
        int i8 = 0;
        while (it6.hasNext()) {
            Customer next4 = it6.next();
            String strTrim = next4.name == null ? str16 : next4.name.trim();
            String strKey3 = key(strTrim);
            if (strTrim.isEmpty() || map7.containsKey(strKey3)) {
                it6 = it6;
                str19 = str19;
                str17 = str17;
                i7 = i7;
            } else {
                Iterator<Customer> it7 = it6;
                ContentValues contentValues4 = new ContentValues();
                int i9 = i7;
                String str20 = str19;
                contentValues4.put(str20, strTrim);
                contentValues4.put("phone", next4.phone == null ? str16 : next4.phone);
                contentValues4.put("note", next4.note == null ? str16 : next4.note);
                contentValues4.put("created_at", textTime(jCurrentTimeMillis));
                String str21 = str17;
                if (writableDatabase.insert(str21, null, contentValues4) > 0) {
                    map7.put(strKey3, Boolean.TRUE);
                    i8++;
                }
                it6 = it7;
                str19 = str20;
                str17 = str21;
                i7 = i9;
            }
        }
        int i10 = i7;
        String str22 = str17;
        String str23 = str19;
        HashMap map8 = new HashMap();
        Cursor cursorRawQuery4 = writableDatabase.rawQuery("SELECT customer_name, date, amount, IFNULL(note,'') FROM debts", null);
        while (cursorRawQuery4.moveToNext()) {
            try {
                int i11 = i8;
                int i12 = i4;
                String str24 = str3;
                String str25 = str4;
                map8.put(debtKey(cursorRawQuery4.getString(0), cursorRawQuery4.getString(1), cursorRawQuery4.getDouble(2), cursorRawQuery4.getString(3)), Boolean.TRUE);
                i8 = i11;
                i4 = i12;
                str4 = str25;
                str3 = str24;
            } catch (Throwable th5) {
                cursorRawQuery4.close();
                throw th5;
            }
        }
        int i13 = i8;
        int i14 = i4;
        String str26 = str3;
        String str27 = str4;
        cursorRawQuery4.close();
        Iterator<Debt> it8 = list5.iterator();
        int i15 = i13;
        int i16 = 0;
        while (it8.hasNext()) {
            Debt next5 = it8.next();
            String strTrim2 = next5.customerName == null ? str16 : next5.customerName.trim();
            if (strTrim2.isEmpty()) {
                it = it8;
                i = i15;
                str5 = str2;
            } else {
                it = it8;
                i = i15;
                if (next5.amount <= 0.0d) {
                    str5 = str2;
                } else {
                    String str28 = str2;
                    String strDebtKey = debtKey(strTrim2, next5.date, next5.amount, next5.note);
                    if (map8.containsKey(strDebtKey)) {
                        str5 = str28;
                    } else {
                        Cursor cursorRawQuery5 = writableDatabase.rawQuery("SELECT id FROM customers WHERE name = ? COLLATE NOCASE", new String[]{strTrim2});
                        try {
                            long jInsert2 = cursorRawQuery5.moveToFirst() ? cursorRawQuery5.getLong(0) : 0L;
                            cursorRawQuery5.close();
                            if (jInsert2 > 0) {
                                str6 = str23;
                                str7 = str16;
                                str8 = str28;
                                i2 = i;
                            } else {
                                ContentValues contentValues5 = new ContentValues();
                                contentValues5.put(str23, strTrim2);
                                str7 = str16;
                                contentValues5.put("phone", str7);
                                contentValues5.put("note", str7);
                                str6 = str23;
                                str8 = str28;
                                contentValues5.put(str8, Long.valueOf(jCurrentTimeMillis));
                                jInsert2 = writableDatabase.insert(str22, null, contentValues5);
                                if (jInsert2 > 0 && !map7.containsKey(key(strTrim2))) {
                                    map7.put(key(strTrim2), Boolean.TRUE);
                                    i2 = i + 1;
                                } else {
                                    i2 = i;
                                }
                            }
                            ContentValues contentValues6 = new ContentValues();
                            HashMap map9 = map7;
                            int i17 = i2;
                            str7 = str16;
                            contentValues6.put("customer_id", Long.valueOf(jInsert2));
                            contentValues6.put("customer_name", strTrim2);
                            contentValues6.put("group_id", Integer.valueOf(0));
                            contentValues6.put("date", next5.date);
                            contentValues6.put("due_date", next5.dueDate == null ? str7 : next5.dueDate);
                            contentValues6.put("amount", Double.valueOf(round2(next5.amount)));
                            contentValues6.put("note", next5.note == null ? str7 : next5.note);
                            contentValues6.put("created_at", textTime(jCurrentTimeMillis));
                            String str33 = str22;
                            str11 = str11;
                            long jInsert3 = writableDatabase.insert(str11, null, contentValues6);
                            if (jInsert3 <= 0) {
                                map = map8;
                                str11 = str11;
                                str9 = str12;
                            } else {
                                HashMap map10 = map8;
                                double dMin = Math.min(round2(next5.paid), round2(next5.amount));
                                if (dMin > 0.0d) {
                                    ContentValues contentValues7 = new ContentValues();
                                    contentValues7.put("debt_id", Long.valueOf(jInsert3));
                                    contentValues7.put("amount", Double.valueOf(dMin));
                                    contentValues7.put("date", next5.date);
                                    contentValues7.put("note", "Abono importado");
                                    contentValues7.put("created_at", textTime(jCurrentTimeMillis));
                                    str9 = str12;
                                    writableDatabase.insert("debt_payments", null, contentValues7);
                                } else {
                                    str9 = str12;
                                }
                                map = map10;
                                map.put(strDebtKey, Boolean.TRUE);
                                i16++;
                            }
                            it8 = it;
                            i15 = i17;
                            str12 = str9;
                            map8 = map;
                            map7 = map9;
                            str22 = str33;
                            str23 = str6;
                        } catch (Throwable th6) {
                            cursorRawQuery5.close();
                            throw th6;
                        }
                    }
                }
            }
            it8 = it;
            i15 = i;
            str27 = str27;
            str12 = str12;
            map8 = map8;
            map7 = map7;
            str16 = str16;
            str26 = str26;
            str22 = str22;
            str15 = str15;
            str2 = str5;
            str23 = str23;
        }
        writableDatabase.setTransactionSuccessful();
        int[] iArr = {i6, i10, i14, i15, i16};
        writableDatabase.endTransaction();
        return iArr;
    }

    public static String nowText() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
    }

    public static String textTime(long millis) {
        return millis > 0 ? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date(millis)) : nowText();
    }

    public static long millisTime(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0L;
        }
        String text = value.trim();
        String[] patterns = {"yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd'T'HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy-MM-dd"};
        for (String pattern : patterns) {
            try {
                SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US);
                format.setLenient(false);
                Date date = format.parse(text);
                if (date != null) {
                    return date.getTime();
                }
            } catch (Exception ignored) {
            }
        }
        try {
            long numeric = Long.parseLong(text);
            return numeric > 0 && numeric < 100000000000L ? numeric * 1000L : numeric;
        } catch (Exception ignored) {
            return 0L;
        }
    }

    private static String debtKey(String str, String str2, double d, String str3) {
        StringBuilder sbAppend = new StringBuilder().append(key(str)).append("|");
        if (str2 == null) {
            str2 = "";
        }
        return sbAppend.append(str2).append("|").append(round2(d)).append("|").append(key(str3)).toString();
    }

    private static String key(String str) {
        return str == null ? "" : str.trim().toLowerCase(Locale.US);
    }

    public void clearAll() {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.beginTransaction();
        try {
            writableDatabase.delete("cash_expenses", null, null);
            writableDatabase.delete("cash_moves", null, null);
            writableDatabase.delete("cash_sessions", null, null);
            writableDatabase.delete("report_closures", null, null);
            writableDatabase.delete("debt_payments", null, null);
            writableDatabase.delete("debts", null, null);
            writableDatabase.delete("customers", null, null);
            writableDatabase.delete("sales", null, null);
            writableDatabase.delete("products", null, null);
            writableDatabase.delete("categories", null, null);
            writableDatabase.setTransactionSuccessful();
        } finally {
            writableDatabase.endTransaction();
        }
    }


    // ==================== CAJA ====================

    public CashSession openSession() {
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM cash_sessions WHERE status='open' ORDER BY id DESC LIMIT 1", null);
        try {
            return c.moveToFirst() ? readCashSession(c) : null;
        } finally {
            c.close();
        }
    }

    public CashSession openSessionForDate(String date) {
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM cash_sessions WHERE status='open' AND date=? ORDER BY id DESC LIMIT 1", new String[]{date});
        try {
            return c.moveToFirst() ? readCashSession(c) : null;
        } finally {
            c.close();
        }
    }

    public CashSession cashSession(long id) {
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM cash_sessions WHERE id=?", new String[]{String.valueOf(id)});
        try {
            return c.moveToFirst() ? readCashSession(c) : null;
        } finally {
            c.close();
        }
    }

    private CashSession readCashSession(Cursor c) {
        CashSession s = new CashSession();
        s.id = c.getLong(c.getColumnIndexOrThrow("id"));
        s.date = c.getString(c.getColumnIndexOrThrow("date"));
        s.openedAt = c.getString(c.getColumnIndexOrThrow("opened_at"));
        s.openedBy = c.getString(c.getColumnIndexOrThrow("opened_by"));
        s.openingAmount = c.getDouble(c.getColumnIndexOrThrow("opening_amount"));
        s.status = c.getString(c.getColumnIndexOrThrow("status"));
        s.closedAt = c.getString(c.getColumnIndexOrThrow("closed_at"));
        s.closedBy = c.getString(c.getColumnIndexOrThrow("closed_by"));
        s.expectedAmount = c.getDouble(c.getColumnIndexOrThrow("expected_amount"));
        s.countedAmount = c.getDouble(c.getColumnIndexOrThrow("counted_amount"));
        s.difference = c.getDouble(c.getColumnIndexOrThrow("difference"));
        s.notes = c.getString(c.getColumnIndexOrThrow("notes"));
        return s;
    }

    /** Devuelve cualquier sesión de caja (abierta o cerrada) de la fecha indicada. */
    public CashSession cashSessionForDateAny(String date) {
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM cash_sessions WHERE date=? ORDER BY id DESC LIMIT 1", new String[]{date});
        try {
            if (c.moveToFirst()) {
                return readCashSession(c);
            }
            return null;
        } finally {
            c.close();
        }
    }

    /** Abre una sesión de caja para hoy. Devuelve -1 si ya hay una caja (abierta o cerrada) para hoy. */
    public long openCashSession(double openingAmount, String userName) {
        if (cashSessionForDateAny(today()) != null) {
            return -1L;
        }
        SQLiteDatabase db = getWritableDatabase();
        String now = nowText();
        ContentValues v = new ContentValues();
        v.put("date", today());
        v.put("opened_at", now);
        v.put("opened_by", userName == null ? "" : userName.trim());
        v.put("opening_amount", Double.valueOf(round2(Math.max(0.0d, openingAmount))));
        v.put("status", "open");
        v.put("created_at", now);
        return db.insert("cash_sessions", null, v);
    }

    /** Ventas en efectivo cobradas con una sesión de caja. */
    public double sessionCashSales(long sessionId) {
        return sessionPaymentSum(sessionId, "efectivo");
    }

    /** Ventas cobradas por Transfermóvil en una sesión de caja. */
    public double sessionTransfermovilSales(long sessionId) {
        return sessionPaymentSum(sessionId, "transfermovil");
    }

    /** Ventas cobradas por EnZona en una sesión de caja. */
    public double sessionEnzonaSales(long sessionId) {
        return sessionPaymentSum(sessionId, "enzona");
    }

    /** Ventas cobradas por Pago en Línea en una sesión de caja. */
    public double sessionPagoLineaSales(long sessionId) {
        return sessionPaymentSum(sessionId, "pago en linea");
    }

    /** Ventas cobradas con cheque en una sesión de caja. */
    public double sessionChequeSales(long sessionId) {
        return sessionPaymentSum(sessionId, "cheque");
    }

    /** Ventas fiadas en una sesión de caja. */
    public double sessionFiadoSales(long sessionId) {
        return sessionPaymentSum(sessionId, "fiado");
    }

    /** Suma ventas de una sesión para una forma de pago ya normalizada. */
    public double sessionPaymentSum(long sessionId, String paymentKey) {
        Double value = sessionPaymentStats(sessionId).get(normalizePaymentKey(paymentKey));
        return value == null ? 0.0d : round2(value.doubleValue());
    }

    public double sessionMoves(long sessionId, String kind) {
        Cursor c = getReadableDatabase().rawQuery("SELECT IFNULL(SUM(amount),0) FROM cash_moves WHERE session_id=? AND kind=?", new String[]{String.valueOf(sessionId), kind});
        try {
            return c.moveToFirst() ? round2(c.getDouble(0)) : 0.0d;
        } finally {
            c.close();
        }
    }

    /** Gastos en efectivo de la sesión (los vinculados y los registrados sin caja ese mismo día). */
    public double sessionCashExpenses(long sessionId, String date) {
        Cursor c = getReadableDatabase().rawQuery("SELECT IFNULL(SUM(amount),0) FROM cash_expenses WHERE COALESCE(NULLIF(LOWER(TRIM(IFNULL(payment,''))),''),'efectivo')='efectivo' AND (session_id=? OR (session_id=0 AND date=?))", new String[]{String.valueOf(sessionId), date});
        try {
            return c.moveToFirst() ? round2(c.getDouble(0)) : 0.0d;
        } finally {
            c.close();
        }
    }

    /** Efectivo esperado en caja = fondo + ventas en efectivo + entradas - salidas - gastos. */
    public double sessionExpected(long sessionId) {
        CashSession s = cashSession(sessionId);
        if (s == null) {
            return 0.0d;
        }
        return round2(s.openingAmount + sessionCashSales(sessionId)
                + sessionMoves(sessionId, "in") - sessionMoves(sessionId, "out")
                - sessionCashExpenses(sessionId, s.date));
    }

    public boolean closeCashSession(long id, double counted, String userName, String notes) {
        CashSession s = cashSession(id);
        if (s == null || !s.isOpen()) {
            return false;
        }
        double expected = sessionExpected(id);
        ContentValues v = new ContentValues();
        v.put("status", "closed");
        v.put("closed_at", nowText());
        v.put("closed_by", userName == null ? "" : userName.trim());
        v.put("expected_amount", Double.valueOf(expected));
        v.put("counted_amount", Double.valueOf(round2(counted)));
        v.put("difference", Double.valueOf(round2(counted - expected)));
        v.put("notes", notes == null ? "" : notes.trim());
        return getWritableDatabase().update("cash_sessions", v, "id=? AND status='open'", new String[]{String.valueOf(id)}) > 0;
    }

    /** Reabre una caja cerrada del mismo día para poder seguir vendiendo. */
    public boolean reopenCashSession(long id, String userName) {
        CashSession s = cashSession(id);
        if (s == null || s.isOpen() || !s.date.equals(today())) {
            return false;
        }
        ContentValues v = new ContentValues();
        v.put("status", "open");
        v.put("closed_at", "");
        v.put("closed_by", "");
        return getWritableDatabase().update("cash_sessions", v, "id=? AND status='closed'", new String[]{String.valueOf(id)}) > 0;
    }

    /** Hora de cierre programado (HH:MM) o cadena vacía si no está activo. */
    public String autoCloseTime() {
        String t = this.prefs.getString("cash_auto_close_time", "");
        return t == null ? "" : t.trim();
    }

    /** Cierra la caja abierta de hoy si ya pasó la hora programada. Devuelve true si cerró. */
    public boolean maybeAutoCloseCash() {
        String t = autoCloseTime();
        if (t.isEmpty()) {
            return false;
        }
        CashSession s = openSessionForDate(today());
        if (s == null) {
            return false;
        }
        String now = new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
        String[] parts = t.split(":");
        String hhmm;
        try {
            hhmm = String.format(Locale.US, "%02d:%02d", Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
        } catch (Exception e) {
            return false;
        }
        if (now.compareTo(hhmm) < 0) {
            return false;
        }
        double expected = sessionExpected(s.id);
        return closeCashSession(s.id, expected, "Cierre automático", "Cierre programado a las " + hhmm);
    }

    public List<CashMove> cashMoves(long sessionId) {
        ArrayList<CashMove> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM cash_moves WHERE session_id=? ORDER BY created_at DESC, id DESC", new String[]{String.valueOf(sessionId)});
        try {
            while (c.moveToNext()) {
                CashMove m = new CashMove();
                m.id = c.getLong(c.getColumnIndexOrThrow("id"));
                m.sessionId = c.getLong(c.getColumnIndexOrThrow("session_id"));
                m.date = c.getString(c.getColumnIndexOrThrow("date"));
                m.kind = c.getString(c.getColumnIndexOrThrow("kind"));
                m.concept = c.getString(c.getColumnIndexOrThrow("concept"));
                m.amount = c.getDouble(c.getColumnIndexOrThrow("amount"));
                try { m.isFund = c.getInt(c.getColumnIndexOrThrow("is_fund")) == 1; } catch (Exception ignored) { m.isFund = false; }
                m.userName = c.getString(c.getColumnIndexOrThrow("user_name"));
                m.createdAt = c.getString(c.getColumnIndexOrThrow("created_at"));
                list.add(m);
            }
        } finally {
            c.close();
        }
        return list;
    }

    /** Movimientos de fondo de caja de una sesión. */
    public List<CashMove> cashFundMoves(long sessionId) {
        ArrayList<CashMove> list = new ArrayList<>();
        for (CashMove m : cashMoves(sessionId)) {
            if (m.isFund) {
                list.add(m);
            }
        }
        return list;
    }

    public long addCashMove(long sessionId, String kind, String concept, double amount, String userName) {
        return addCashMove(sessionId, kind, concept, amount, userName, false);
    }

    public long addCashMove(long sessionId, String kind, String concept, double amount, String userName, boolean isFund) {
        ContentValues v = new ContentValues();
        v.put("session_id", Long.valueOf(sessionId));
        v.put("date", today());
        v.put("kind", "out".equals(kind) ? "out" : "in");
        v.put("concept", concept == null ? "" : concept.trim());
        v.put("amount", Double.valueOf(round2(Math.max(0.0d, amount))));
        v.put("is_fund", isFund ? 1 : 0);
        v.put("user_name", userName == null ? "" : userName.trim());
        v.put("created_at", nowText());
        return getWritableDatabase().insert("cash_moves", null, v);
    }

    public long addExpense(long sessionId, String concept, double amount, String userName) {
        String date = today();
        CashSession open = openSessionForDate(date);
        if (open == null || isDailyClosureClosed(date)) {
            return -1L;
        }
        if (sessionId > 0 && sessionId != open.id) {
            return -1L;
        }
        String text = concept == null ? "" : concept.trim();
        double value = round2(amount);
        if (text.isEmpty() || value <= 0.0d) {
            return -1L;
        }
        ContentValues v = new ContentValues();
        v.put("session_id", Long.valueOf(open.id));
        v.put("date", date);
        v.put("category", "General");
        v.put("concept", text);
        v.put("amount", Double.valueOf(value));
        v.put("payment", "efectivo");
        v.put("user_name", userName == null ? "" : userName.trim());
        v.put("created_at", nowText());
        return getWritableDatabase().insert("cash_expenses", null, v);
    }

    /** Indica si existe un cierre contable diario cerrado para la fecha indicada. */
    public boolean isDailyClosureClosed(String date) {
        if (date == null || date.trim().isEmpty()) {
            return false;
        }
        ReportClosure closure = reportClosureByKey("diario", date.trim());
        return closure != null && closure.isClosed();
    }

    /**
     * Los gastos de hoy solo se pueden registrar, editar o eliminar mientras la caja de hoy
     * siga abierta y no exista un cierre contable diario cerrado para hoy.
     */
    public boolean canModifyTodayExpenses() {
        String date = today();
        if (openSessionForDate(date) == null) {
            return false;
        }
        return !isDailyClosureClosed(date);
    }

    /** true si el gasto pertenece a la caja abierta de hoy y el día no está cerrado. */
    public boolean canModifyExpense(CashExpense expense) {
        if (expense == null || !today().equals(expense.date) || !canModifyTodayExpenses()) {
            return false;
        }
        CashSession open = openSessionForDate(expense.date);
        return open != null && (expense.sessionId == 0L || expense.sessionId == open.id);
    }

    /** Edita concepto y monto de un gasto de hoy solo si la caja sigue abierta y el día no está cerrado. */
    public boolean updateExpense(long id, String concept, double amount) {
        CashExpense existing = expense(id);
        if (existing == null || !canModifyExpense(existing)) {
            return false;
        }
        String text = concept == null ? "" : concept.trim();
        double value = round2(amount);
        if (text.isEmpty() || value <= 0.0d) {
            return false;
        }
        ContentValues v = new ContentValues();
        v.put("concept", text);
        v.put("amount", Double.valueOf(value));
        return getWritableDatabase().update("cash_expenses", v, "id=? AND date=?",
                new String[]{String.valueOf(id), existing.date}) > 0;
    }

    /** Elimina un gasto de hoy solo si la caja sigue abierta y el día no está cerrado. */
    public boolean deleteExpense(long id) {
        CashExpense existing = expense(id);
        if (existing == null || !canModifyExpense(existing)) {
            return false;
        }
        return getWritableDatabase().delete("cash_expenses", "id=? AND date=?",
                new String[]{String.valueOf(id), existing.date}) > 0;
    }

    private CashExpense expense(long id) {
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM cash_expenses WHERE id=?", new String[]{String.valueOf(id)});
        try {
            return c.moveToFirst() ? readCashExpense(c) : null;
        } finally {
            c.close();
        }
    }

    public List<CashExpense> expensesForDate(String date) {
        ArrayList<CashExpense> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM cash_expenses WHERE date=? ORDER BY created_at DESC, id DESC", new String[]{date});
        try {
            while (c.moveToNext()) {
                list.add(readCashExpense(c));
            }
        } finally {
            c.close();
        }
        return list;
    }

    public List<CashExpense> expensesBetween(String from, String to) {
        ArrayList<CashExpense> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM cash_expenses WHERE date>=? AND date<=? ORDER BY created_at DESC, id DESC", new String[]{from, to});
        try {
            while (c.moveToNext()) {
                list.add(readCashExpense(c));
            }
        } finally {
            c.close();
        }
        return list;
    }

    private CashExpense readCashExpense(Cursor c) {
        CashExpense e = new CashExpense();
        e.id = c.getLong(c.getColumnIndexOrThrow("id"));
        e.sessionId = c.getLong(c.getColumnIndexOrThrow("session_id"));
        e.date = c.getString(c.getColumnIndexOrThrow("date"));
        e.category = c.getString(c.getColumnIndexOrThrow("category"));
        e.concept = c.getString(c.getColumnIndexOrThrow("concept"));
        e.amount = c.getDouble(c.getColumnIndexOrThrow("amount"));
        e.payment = c.getString(c.getColumnIndexOrThrow("payment"));
        e.userName = c.getString(c.getColumnIndexOrThrow("user_name"));
        e.createdAt = c.getString(c.getColumnIndexOrThrow("created_at"));
        return e;
    }

    public double expensesTotalForDate(String date) {
        Cursor c = getReadableDatabase().rawQuery("SELECT IFNULL(SUM(amount),0) FROM cash_expenses WHERE date=?", new String[]{date});
        try {
            return c.moveToFirst() ? round2(c.getDouble(0)) : 0.0d;
        } finally {
            c.close();
        }
    }

    public List<CashSession> closedCashSessions(int limit) {
        ArrayList<CashSession> list = new ArrayList<>();
        String sql = "SELECT * FROM cash_sessions WHERE status='closed' ORDER BY closed_at DESC, id DESC";
        if (limit > 0) {
            sql += " LIMIT " + limit;
        }
        Cursor c = getReadableDatabase().rawQuery(sql, null);
        try {
            while (c.moveToNext()) {
                list.add(readCashSession(c));
            }
        } finally {
            c.close();
        }
        return list;
    }

    public List<CashSession> closedCashSessionsBetween(String from, String to) {
        ArrayList<CashSession> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM cash_sessions WHERE status='closed' AND substr(closed_at,1,10)>=? AND substr(closed_at,1,10)<=? ORDER BY closed_at DESC, id DESC", new String[]{from, to});
        try {
            while (c.moveToNext()) {
                list.add(readCashSession(c));
            }
        } finally {
            c.close();
        }
        return list;
    }

    public double[] sessionSalesTotals(long sessionId) {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(DISTINCT CASE WHEN group_id>0 THEN group_id ELSE -id END), IFNULL(SUM(total),0), IFNULL(SUM(profit),0), IFNULL(SUM(qty),0), IFNULL(SUM(unit_cost*qty),0) FROM sales WHERE cash_session_id=?", new String[]{String.valueOf(sessionId)});
        try {
            return c.moveToFirst() ? new double[]{c.getDouble(0), c.getDouble(1), c.getDouble(2), c.getDouble(3), c.getDouble(4)} : new double[]{0, 0, 0, 0, 0};
        } finally {
            c.close();
        }
    }

    // ==================== REPORTES ====================

    /** Totales de ventas en un rango de fechas: cantidad de ventas, total, ganancia, unidades y costo. */
    public double[] rangeTotals(String from, String to) {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(DISTINCT CASE WHEN group_id>0 THEN group_id ELSE -id END), IFNULL(SUM(total),0), IFNULL(SUM(profit),0), IFNULL(SUM(qty),0), IFNULL(SUM(unit_cost*qty),0) FROM sales WHERE date>=? AND date<=?", new String[]{from, to});
        try {
            return c.moveToFirst() ? new double[]{c.getDouble(0), c.getDouble(1), c.getDouble(2), c.getDouble(3), c.getDouble(4)} : new double[]{0, 0, 0, 0, 0};
        } finally {
            c.close();
        }
    }

    public List<ProductStat> productStats(String from, String to) {
        ArrayList<ProductStat> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT IFNULL(product_name,''), IFNULL(SUM(qty),0), IFNULL(SUM(total),0), IFNULL(SUM(unit_cost*qty),0), IFNULL(SUM(profit),0) FROM sales WHERE date>=? AND date<=? GROUP BY product_name", new String[]{from, to});
        try {
            while (c.moveToNext()) {
                ProductStat p = new ProductStat();
                p.name = c.getString(0);
                p.qty = round2(c.getDouble(1));
                p.total = round2(c.getDouble(2));
                p.cost = round2(c.getDouble(3));
                p.profit = round2(c.getDouble(4));
                list.add(p);
            }
        } finally {
            c.close();
        }
        return list;
    }

    /** Ventas por vendedor en un rango: nombre -> {cantidad de ventas, total}. */
    public Map<String, double[]> sellerStats(String from, String to) {
        LinkedHashMap<String, double[]> map = new LinkedHashMap<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT CASE WHEN TRIM(IFNULL(user_name,''))='' THEN 'No registrado' ELSE TRIM(user_name) END, COUNT(DISTINCT CASE WHEN group_id>0 THEN group_id ELSE -id END), IFNULL(SUM(total),0) FROM sales WHERE date>=? AND date<=? GROUP BY 1 ORDER BY 3 DESC", new String[]{from, to});
        try {
            while (c.moveToNext()) {
                map.put(c.getString(0), new double[]{c.getDouble(1), round2(c.getDouble(2))});
            }
        } finally {
            c.close();
        }
        return map;
    }

    /** Lista de vendedores distintos registrados en ventas. */
    public List<String> sellers() {
        ArrayList<String> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT DISTINCT TRIM(user_name) FROM sales WHERE TRIM(IFNULL(user_name,''))<>'' ORDER BY 1 COLLATE NOCASE", null);
        try {
            while (c.moveToNext()) {
                String n = c.getString(0);
                if (n != null && !n.trim().isEmpty() && !list.contains(n.trim())) {
                    list.add(n.trim());
                }
            }
        } finally {
            c.close();
        }
        Cursor c2 = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM sales WHERE TRIM(IFNULL(user_name,''))=''", null);
        try {
            if (c2.moveToFirst() && c2.getInt(0) > 0 && !list.contains("No registrado")) {
                list.add("No registrado");
            }
        } finally {
            c2.close();
        }
        return list;
    }

    /** Agrupa ventas por forma de pago normalizada y las ordena de mayor a menor. */
    private LinkedHashMap<String, Double> paymentStatsQuery(String sql, String[] args) {
        HashMap<String, Double> sums = new HashMap<>();
        Cursor c = getReadableDatabase().rawQuery(sql, args);
        try {
            while (c.moveToNext()) {
                String key = normalizePaymentKey(c.getString(0));
                double amount = c.getDouble(1);
                Double prev = sums.get(key);
                sums.put(key, prev == null ? amount : prev.doubleValue() + amount);
            }
        } finally {
            c.close();
        }
        List<Map.Entry<String, Double>> entries = new ArrayList<>(sums.entrySet());
        Collections.sort(entries, new Comparator<Map.Entry<String, Double>>() {
            @Override
            public int compare(Map.Entry<String, Double> a, Map.Entry<String, Double> b) {
                return Double.compare(b.getValue().doubleValue(), a.getValue().doubleValue());
            }
        });
        LinkedHashMap<String, Double> map = new LinkedHashMap<>();
        for (Map.Entry<String, Double> e : entries) {
            map.put(e.getKey(), round2(e.getValue().doubleValue()));
        }
        return map;
    }

    /** Ventas por forma de pago en un rango: clave normalizada -> total. */
    public Map<String, Double> paymentStats(String from, String to) {
        return paymentStatsQuery("SELECT IFNULL(payment,'efectivo'), IFNULL(total,0) FROM sales WHERE date>=? AND date<=?",
                new String[]{from, to});
    }

    /** Ventas por forma de pago de una sesión de caja: clave normalizada -> total. */
    public Map<String, Double> sessionPaymentStats(long sessionId) {
        return paymentStatsQuery("SELECT IFNULL(payment,'efectivo'), IFNULL(total,0) FROM sales WHERE cash_session_id=?",
                new String[]{String.valueOf(sessionId)});
    }

    /** Ventas por hora (0..23) en un rango de fechas. */
    public double[] hourlyTotals(String from, String to) {
        double[] hours = new double[24];
        Cursor c = getReadableDatabase().rawQuery("SELECT created_at, total FROM sales WHERE date>=? AND date<=?", new String[]{from, to});
        try {
            while (c.moveToNext()) {
                String created = c.getString(0);
                int h = 0;
                if (created != null && created.length() >= 13) {
                    try {
                        h = Integer.parseInt(created.substring(11, 13));
                    } catch (Exception ignored) {
                    }
                }
                if (h >= 0 && h < 24) {
                    hours[h] += c.getDouble(1);
                }
            }
        } finally {
            c.close();
        }
        for (int i = 0; i < 24; i++) {
            hours[i] = round2(hours[i]);
        }
        return hours;
    }

    public double[] cashMovesTotals(String from, String to) {
        Cursor c = getReadableDatabase().rawQuery("SELECT IFNULL(SUM(CASE WHEN kind='in' THEN amount ELSE 0 END),0), IFNULL(SUM(CASE WHEN kind='out' THEN amount ELSE 0 END),0) FROM cash_moves WHERE date>=? AND date<=?", new String[]{from, to});
        try {
            return c.moveToFirst() ? new double[]{round2(c.getDouble(0)), round2(c.getDouble(1))} : new double[]{0, 0};
        } finally {
            c.close();
        }
    }

    /** Ventas en efectivo cobradas en un rango de fechas (sin crédito). */
    public double cashSalesBetween(String from, String to) {
        Double cash = paymentStats(from, to).get("efectivo");
        return cash == null ? 0.0d : round2(cash.doubleValue());
    }

    /** Depósitos semanales registrados en un rango (cash_moves con concepto 'Depósito semanal al banco'). */
    public double depositsBetween(String from, String to) {
        Cursor c = getReadableDatabase().rawQuery("SELECT IFNULL(SUM(amount),0) FROM cash_moves WHERE date>=? AND date<=? AND kind='out' AND concept LIKE 'Depósito semanal al banco%'", new String[]{from, to});
        try {
            return c.moveToFirst() ? round2(c.getDouble(0)) : 0.0d;
        } finally {
            c.close();
        }
    }

    // ==================== CIERRES CONTABLES ====================

    public ReportClosure reportClosureByKey(String tipo, String clave) {
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM report_closures WHERE tipo=? AND clave=?", new String[]{tipo, clave});
        try {
            return c.moveToFirst() ? readReportClosure(c) : null;
        } finally {
            c.close();
        }
    }

    public ReportClosure reportClosure(long id) {
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM report_closures WHERE id=?", new String[]{String.valueOf(id)});
        try {
            return c.moveToFirst() ? readReportClosure(c) : null;
        } finally {
            c.close();
        }
    }

    public List<ReportClosure> reportClosures() {
        ArrayList<ReportClosure> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM report_closures ORDER BY fecha_cierre DESC, id DESC", null);
        try {
            while (c.moveToNext()) {
                list.add(readReportClosure(c));
            }
        } finally {
            c.close();
        }
        return list;
    }

    private ReportClosure readReportClosure(Cursor c) {
        ReportClosure r = new ReportClosure();
        r.id = c.getLong(c.getColumnIndexOrThrow("id"));
        r.tipo = c.getString(c.getColumnIndexOrThrow("tipo"));
        r.clave = c.getString(c.getColumnIndexOrThrow("clave"));
        r.etiqueta = c.getString(c.getColumnIndexOrThrow("etiqueta"));
        r.desde = c.getString(c.getColumnIndexOrThrow("desde"));
        r.hasta = c.getString(c.getColumnIndexOrThrow("hasta"));
        r.estado = c.getString(c.getColumnIndexOrThrow("estado"));
        r.fechaCierre = c.getLong(c.getColumnIndexOrThrow("fecha_cierre"));
        r.responsable = c.getString(c.getColumnIndexOrThrow("responsable"));
        r.observaciones = c.getString(c.getColumnIndexOrThrow("observaciones"));
        r.totales = c.getString(c.getColumnIndexOrThrow("totales"));
        r.historial = c.getString(c.getColumnIndexOrThrow("historial"));
        return r;
    }

    /** Crea o actualiza el cierre de un período con los totales congelados en JSON. */
    public long saveReportClosure(String tipo, String clave, String etiqueta, String desde, String hasta, String totalesJson, String responsable, String observaciones) {
        ReportClosure existing = reportClosureByKey(tipo, clave);
        long now = System.currentTimeMillis();
        String resp = responsable == null ? "" : responsable.trim();
        String obs = observaciones == null ? "" : observaciones.trim();
        org.json.JSONArray history = new org.json.JSONArray();
        if (existing != null) {
            try {
                history = new org.json.JSONArray(existing.historial == null ? "[]" : existing.historial);
            } catch (Exception ignored) {
                history = new org.json.JSONArray();
            }
        }
        try {
            org.json.JSONObject action = new org.json.JSONObject();
            action.put("accion", existing == null ? "cierre" : "recierre");
            action.put("ts", now);
            action.put("fecha", today());
            action.put("responsable", resp);
            action.put("observaciones", obs);
            org.json.JSONObject totals = new org.json.JSONObject(totalesJson == null ? "{}" : totalesJson);
            action.put("ventas", totals.optDouble("ventas", 0.0d));
            action.put("neta", totals.optDouble("neta", 0.0d));
            history.put(action);
        } catch (Exception ignored) {
        }
        ContentValues v = new ContentValues();
        v.put("tipo", tipo);
        v.put("clave", clave);
        v.put("etiqueta", etiqueta == null ? "" : etiqueta);
        v.put("desde", desde);
        v.put("hasta", hasta);
        v.put("estado", "cerrado");
        v.put("fecha_cierre", Long.valueOf(now));
        v.put("responsable", resp);
        v.put("observaciones", obs);
        v.put("totales", totalesJson == null ? "{}" : totalesJson);
        v.put("historial", history.toString());
        SQLiteDatabase db = getWritableDatabase();
        if (existing != null) {
            db.update("report_closures", v, "id=?", new String[]{String.valueOf(existing.id)});
            return existing.id;
        }
        v.put("created_at", nowText());
        return db.insert("report_closures", null, v);
    }

    public boolean reopenReportClosure(long id, String motivo, String responsable) {
        ReportClosure existing = reportClosure(id);
        if (existing == null || !existing.isClosed()) {
            return false;
        }
        org.json.JSONArray history = new org.json.JSONArray();
        try {
            history = new org.json.JSONArray(existing.historial == null ? "[]" : existing.historial);
        } catch (Exception ignored) {
            history = new org.json.JSONArray();
        }
        try {
            org.json.JSONObject action = new org.json.JSONObject();
            action.put("accion", "reapertura");
            action.put("ts", System.currentTimeMillis());
            action.put("fecha", today());
            action.put("responsable", responsable == null ? "" : responsable.trim());
            action.put("motivo", motivo == null ? "" : motivo.trim());
            history.put(action);
        } catch (Exception ignored) {
        }
        ContentValues v = new ContentValues();
        v.put("estado", "reabierto");
        v.put("historial", history.toString());
        return getWritableDatabase().update("report_closures", v, "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    public static double round2(double d) {
        return Math.round(d * 100.0d) / 100.0d;
    }

    /** Siembra datos de ejemplo para caja y cierres contables a partir de las ventas importadas. */
    public int[] seedDemoCashData() {
        int sessions = 0, expenses = 0, moves = 0, closures = 0;
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            Cursor c = db.rawQuery("SELECT DISTINCT date FROM sales ORDER BY date", null);
            List<String> dates = new ArrayList<String>();
            while (c.moveToNext()) {
                dates.add(c.getString(0));
            }
            c.close();
            for (String date : dates) {
                double opening = 50.0d;
                ContentValues v = new ContentValues();
                v.put("date", date);
                v.put("opened_at", date + " 08:00:00");
                v.put("opened_by", "Administrador");
                v.put("opening_amount", opening);
                v.put("status", "closed");
                v.put("closed_at", date + " 20:00:00");
                v.put("closed_by", "Administrador");
                v.put("created_at", date + " 08:00:00");
                long sid = db.insert("cash_sessions", null, v);
                if (sid <= 0) {
                    continue;
                }
                sessions++;
                // gastos
                insertDemoExpense(db, sid, date, "Hielo", 5.0d, "efectivo", "Administrador", date + " 10:00:00");
                expenses++;
                insertDemoExpense(db, sid, date, "Bolsas", 3.0d, "transferencia", "Administrador", date + " 11:00:00");
                expenses++;
                // movimientos
                insertDemoMove(db, sid, date, "in", "Cambio inicial", 20.0d, "Administrador", date + " 09:00:00");
                moves++;
                insertDemoMove(db, sid, date, "out", "Pago proveedor", 10.0d, "Administrador", date + " 15:00:00");
                moves++;
                // vincular ventas del dia
                ContentValues link = new ContentValues();
                link.put("cash_session_id", sid);
                db.update("sales", link, "date=?", new String[]{date});
                // totales de efectivo
                double cashSales = queryPaymentSum(db, "SELECT IFNULL(payment,'efectivo'), IFNULL(total,0) FROM sales WHERE cash_session_id=?", new String[]{String.valueOf(sid)}, "efectivo");
                double cashExp = queryDouble(db, "SELECT IFNULL(SUM(amount),0) FROM cash_expenses WHERE COALESCE(NULLIF(LOWER(TRIM(IFNULL(payment,''))),''),'efectivo')='efectivo' AND session_id=?", new String[]{String.valueOf(sid)});
                double in = queryDouble(db, "SELECT IFNULL(SUM(amount),0) FROM cash_moves WHERE session_id=? AND kind='in'", new String[]{String.valueOf(sid)});
                double out = queryDouble(db, "SELECT IFNULL(SUM(amount),0) FROM cash_moves WHERE session_id=? AND kind='out'", new String[]{String.valueOf(sid)});
                double expected = round2(opening + cashSales + in - out - cashExp);
                ContentValues upd = new ContentValues();
                upd.put("expected_amount", expected);
                upd.put("counted_amount", expected);
                upd.put("difference", 0.0d);
                db.update("cash_sessions", upd, "id=?", new String[]{String.valueOf(sid)});
            }
            // cierres contables mensuales
            Cursor m = db.rawQuery("SELECT DISTINCT substr(date,1,7) FROM sales ORDER BY 1", null);
            List<String> months = new ArrayList<String>();
            while (m.moveToNext()) {
                months.add(m.getString(0));
            }
            m.close();
            for (String month : months) {
                String desde = month + "-01";
                String hasta = lastDayOfMonth(month);
                ReportsCalc.Range range = new ReportsCalc.Range();
                range.tipo = "mensual";
                range.desde = desde;
                range.hasta = hasta;
                range.clave = month;
                range.etiqueta = "Mes " + month;
                ReportsCalc.ClosureData d = ReportsCalc.closureData(this, range);
                String totales = ReportsCalc.closureToJson(d).toString();
                // historial
                org.json.JSONArray hist = new org.json.JSONArray();
                try {
                    org.json.JSONObject action = new org.json.JSONObject();
                    action.put("accion", "cierre");
                    action.put("ts", System.currentTimeMillis());
                    action.put("fecha", today());
                    action.put("responsable", "Administrador");
                    hist.put(action);
                } catch (Exception ignored) {
                }
                ContentValues cv = new ContentValues();
                cv.put("tipo", "mensual");
                cv.put("clave", month);
                cv.put("etiqueta", "Mes " + month);
                cv.put("desde", desde);
                cv.put("hasta", hasta);
                cv.put("estado", "cerrado");
                cv.put("fecha_cierre", System.currentTimeMillis());
                cv.put("responsable", "Administrador");
                cv.put("observaciones", "");
                cv.put("totales", totales);
                cv.put("historial", hist.toString());
                cv.put("created_at", nowText());
                if (db.insertWithOnConflict("report_closures", null, cv, SQLiteDatabase.CONFLICT_IGNORE) > 0) {
                    closures++;
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return new int[]{sessions, expenses, moves, closures};
    }

    private void insertDemoExpense(SQLiteDatabase db, long sid, String date, String concept, double amount, String payment, String user, String createdAt) {
        ContentValues v = new ContentValues();
        v.put("session_id", sid);
        v.put("date", date);
        v.put("category", "General");
        v.put("concept", concept);
        v.put("amount", round2(amount));
        v.put("payment", payment);
        v.put("user_name", user);
        v.put("created_at", createdAt);
        db.insert("cash_expenses", null, v);
    }

    private void insertDemoMove(SQLiteDatabase db, long sid, String date, String kind, String concept, double amount, String user, String createdAt) {
        ContentValues v = new ContentValues();
        v.put("session_id", sid);
        v.put("date", date);
        v.put("kind", kind);
        v.put("concept", concept);
        v.put("amount", round2(amount));
        v.put("user_name", user);
        v.put("created_at", createdAt);
        db.insert("cash_moves", null, v);
    }

    private double queryDouble(SQLiteDatabase db, String sql, String[] args) {
        Cursor c = db.rawQuery(sql, args);
        try {
            return c.moveToFirst() ? c.getDouble(0) : 0.0d;
        } finally {
            c.close();
        }
    }

    private static double queryPaymentSum(SQLiteDatabase db, String sql, String[] args, String paymentKey) {
        String wanted = normalizePaymentKey(paymentKey);
        double total = 0.0d;
        Cursor c = db.rawQuery(sql, args);
        try {
            while (c.moveToNext()) {
                if (wanted.equals(normalizePaymentKey(c.getString(0)))) {
                    total += c.getDouble(1);
                }
            }
        } finally {
            c.close();
        }
        return round2(total);
    }

    private String lastDayOfMonth(String yyyyMm) {
        try {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            int y = Integer.parseInt(yyyyMm.substring(0, 4));
            int m = Integer.parseInt(yyyyMm.substring(5, 7)) - 1;
            cal.set(y, m, 1);
            int last = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
            return String.format(java.util.Locale.US, "%s-%02d", yyyyMm, last);
        } catch (Exception e) {
            return yyyyMm + "-28";
        }
    }
}
