package com.unicorniosoftware.uniinvent;

import android.content.Context;
import android.content.SharedPreferences;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Datos y calculos del Contador de Dinero: denominaciones de pesos cubanos,
 * divisas con su valor del dia en CUP y formato de importes como la app de referencia.
 */
public final class MoneyCounterData {
    public static final String USD = "USD";
    public static final String EUR = "EUR";

    private static final double[] BASE_DENOMINATIONS = {
            20000, 10000, 5000, 2000, 1000, 500, 200, 100, 50, 20, 10, 5, 3, 1
    };
    private static final String PREF_EXTRA_DENOMS = "money_counter_extra_denoms";
    private static final String PREF_CURRENCIES = "money_counter_currencies";
    private static final DecimalFormat FMT =
            new DecimalFormat("#,##0.##", new DecimalFormatSymbols(Locale.US));

    private MoneyCounterData() {
    }

    public static final class Currency {
        public String code;
        public double value;

        public Currency(String code, double value) {
            this.code = code;
            this.value = value;
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences("config", Context.MODE_PRIVATE);
    }

    /** Denominaciones base mas las agregadas por el usuario, de mayor a menor. */
    public static List<Double> denominations(Context context) {
        TreeSet<Double> ordered = new TreeSet<>(Collections.reverseOrder());
        for (double base : BASE_DENOMINATIONS) {
            ordered.add(base);
        }
        for (double extra : extraDenominations(context)) {
            if (extra > 0 && !Double.isNaN(extra) && !Double.isInfinite(extra)) {
                ordered.add(extra);
            }
        }
        return new ArrayList<>(ordered);
    }

    private static List<Double> extraDenominations(Context context) {
        List<Double> list = new ArrayList<>();
        String raw = prefs(context).getString(PREF_EXTRA_DENOMS, null);
        if (raw == null || raw.trim().isEmpty()) {
            return list;
        }
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                double value = array.optDouble(i, 0);
                if (value > 0 && !Double.isNaN(value) && !Double.isInfinite(value)) {
                    list.add(value);
                }
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    public static void addDenomination(Context context, double value) {
        if (!(value > 0) || Double.isNaN(value) || Double.isInfinite(value)) {
            return;
        }
        List<Double> extras = extraDenominations(context);
        for (double existing : extras) {
            if (Double.compare(existing, value) == 0) {
                return;
            }
        }
        extras.add(value);
        try {
            JSONArray array = new JSONArray();
            for (double extra : extras) {
                array.put(extra);
            }
            prefs(context).edit().putString(PREF_EXTRA_DENOMS, array.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    /** Divisas configuradas. Por defecto USD = 780 CUP y EUR = 0 CUP. */
    public static List<Currency> currencies(Context context) {
        List<Currency> list = new ArrayList<>();
        String raw = prefs(context).getString(PREF_CURRENCIES, null);
        if (raw != null && !raw.trim().isEmpty()) {
            try {
                JSONArray array = new JSONArray(raw);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject item = array.optJSONObject(i);
                    if (item == null) {
                        continue;
                    }
                    String code = item.optString("code", "").trim().toUpperCase(Locale.US);
                    if (code.isEmpty()) {
                        continue;
                    }
                    double value = item.optDouble("valor", 0);
                    if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
                        value = 0;
                    }
                    list.add(new Currency(code, value));
                }
            } catch (Exception ignored) {
            }
        }
        if (list.isEmpty()) {
            list.add(new Currency(USD, 780));
            list.add(new Currency(EUR, 0));
        }
        return list;
    }

    public static void saveCurrencies(Context context, List<Currency> currencies) {
        JSONArray array = new JSONArray();
        if (currencies != null) {
            for (Currency currency : currencies) {
                if (currency == null || currency.code == null || currency.code.trim().isEmpty()) {
                    continue;
                }
                try {
                    JSONObject item = new JSONObject();
                    item.put("code", currency.code.trim().toUpperCase(Locale.US));
                    item.put("valor", currency.value);
                    array.put(item);
                } catch (Exception ignored) {
                }
            }
        }
        prefs(context).edit().putString(PREF_CURRENCIES, array.toString()).apply();
    }

    /** Indica si la divisa es una de las predeterminadas (USD o EUR). */
    public static boolean isBaseCurrency(String code) {
        return code != null && (USD.equalsIgnoreCase(code.trim()) || EUR.equalsIgnoreCase(code.trim()));
    }

    /** Elimina una divisa personalizada agregada por el administrador. */
    public static void removeCurrency(Context context, String code) {
        if (code == null || isBaseCurrency(code)) {
            return;
        }
        String normalized = code.trim();
        List<Currency> list = currencies(context);
        List<Currency> remaining = new ArrayList<>();
        for (Currency currency : list) {
            if (currency == null || currency.code == null) {
                continue;
            }
            if (normalized.equalsIgnoreCase(currency.code)) {
                continue;
            }
            remaining.add(currency);
        }
        saveCurrencies(context, remaining);
    }

    /** Restaura la configuracion por defecto del contador (tasas y monedas). */
    public static void resetDefaults(Context context) {
        prefs(context).edit()
                .remove(PREF_EXTRA_DENOMS)
                .remove(PREF_CURRENCIES)
                .apply();
    }

    public static double rate(Context context, String code) {
        if (code == null) {
            return 0;
        }
        for (Currency currency : currencies(context)) {
            if (code.equalsIgnoreCase(currency.code)) {
                return currency.value;
            }
        }
        return 0;
    }

    /** Actualiza el valor del dia de una divisa o la agrega si todavia no existe. */
    public static void setRate(Context context, String code, double value) {
        if (code == null || code.trim().isEmpty()) {
            return;
        }
        String normalized = code.trim().toUpperCase(Locale.US);
        double safe = (Double.isNaN(value) || Double.isInfinite(value) || value < 0) ? 0 : value;
        List<Currency> list = currencies(context);
        boolean updated = false;
        for (Currency currency : list) {
            if (normalized.equalsIgnoreCase(currency.code)) {
                currency.value = safe;
                updated = true;
                break;
            }
        }
        if (!updated) {
            list.add(new Currency(normalized, safe));
        }
        saveCurrencies(context, list);
    }

    public static boolean isAdmin(Context context) {
        try {
            UserStore.User user = UserStore.currentUser(context);
            if (user == null) {
                return false;
            }
            if ("administrador".equals(user.typeCode)) {
                return true;
            }
            return UserStore.allowed(context, "usuarios");
        } catch (Exception e) {
            return false;
        }
    }

    /** Formato de importe de la app de referencia: $ + miles con coma y hasta 2 decimales. */
    public static String fmt(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            value = 0;
        }
        if (Math.abs(value) < 0.0000001) {
            value = 0;
        }
        synchronized (FMT) {
            return "$" + FMT.format(value);
        }
    }

    /** Numero sin ceros decimales innecesarios (780 en vez de 780.0). */
    public static String plainNum(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return "0";
        }
        if (value == Math.rint(value) && Math.abs(value) < 1e15) {
            return String.valueOf((long) value);
        }
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    /** Equivalente a parseFloat(valor.replace(",", ".")) || 0. */
    public static double parseQty(String raw) {
        if (raw == null) {
            return 0;
        }
        String text = raw.trim().replace(',', '.');
        if (text.isEmpty()) {
            return 0;
        }
        try {
            double value = Double.parseDouble(text);
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                return 0;
            }
            return value;
        } catch (Exception e) {
            return 0;
        }
    }

    /** Conversion a CUP redondeada a 2 decimales como en la app de referencia. */
    public static double convert(double qty, double rate) {
        return Math.round((qty * rate) * 100.0d) / 100.0d;
    }
}
