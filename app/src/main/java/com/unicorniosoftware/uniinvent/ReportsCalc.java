package com.unicorniosoftware.uniinvent;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Cálculos de los reportes replicados de la app de referencia:
 * reporte del día, informe semanal, informe diario, cierres contables y listado de precios.
 */
public final class ReportsCalc {
    public static final String[] DIAS = {"Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom"};
    public static final String[] BLOQUES = {"Madrugada 0–6h", "Mañana 6–12h", "Tarde 12–18h", "Noche 18–24h"};
    public static final String[] TIPOS = {"diario", "semanal", "mensual", "trimestral", "anual", "personalizado"};
    public static final String[] TIPO_LABELS = {"Diario", "Semanal (lun–dom)", "Mensual", "Trimestral", "Anual", "Personalizado (rango libre)"};

    private ReportsCalc() {
    }

    // ---------- Estructuras ----------

    public static class Range {
        public String tipo = "mensual";
        public String desde = "";
        public String hasta = "";
        public String clave = "";
        public String etiqueta = "";
    }

    public static class DayData {
        public String date = "";
        public int salesCount;
        public double sales;
        public double cost;
        public double gross;
        public double expenses;
        public double net;
        public double cash;
        public double transfers;
        public double fiado;
        public double other;
        public String transfersDetail = "";
        public List<Db.ProductStat> products = new ArrayList<>();
        public Map<String, double[]> sellers = new LinkedHashMap<>();
        public Map<String, Double> payments = new LinkedHashMap<>();
    }

    public static class WeekData {
        public String monday = "";
        public String sunday = "";
        public int salesCount;
        public double sales;
        public double cost;
        public double gross;
        public List<Db.ProductStat> top = new ArrayList<>();
        public double[] byDay = new double[7];
        public double[] byBlock = new double[4];
        public List<String> suggestions = new ArrayList<>();
    }

    public static class SeriesPoint {
        public String label = "";
        public String desde = "";
        public String hasta = "";
        public double sales;
        public double expenses;
        public double net;
    }

    public static class AlertItem {
        public String level = "naranja";
        public String text = "";
    }

    public static class CashBoxRange {
        public double opening;
        public String openingDate = "";
        public double movesIn;
        public double movesOut;
        public int closes;
        public double expected;
        public double counted;
        public double difference;
        public boolean openNow;
        public String openDate = "";
    }

    public static class ClosureData {
        public String tipo = "mensual";
        public String clave = "";
        public String etiqueta = "";
        public String desde = "";
        public String hasta = "";
        public int salesCount;
        public double sales;
        public double cost;
        public double gross;
        public double expenses;
        public double net;
        public Map<String, Double> expensesByCat = new LinkedHashMap<>();
        public Map<String, double[]> bySeller = new LinkedHashMap<>();
        public Map<String, Double> byPayment = new LinkedHashMap<>();
        public CashBoxRange cash = new CashBoxRange();
        public int zeroStock;
        public int lowStock;
        public double inventoryValue;
        public List<String> zeroNames = new ArrayList<>();
        public List<String> lowNames = new ArrayList<>();
        public String prevLabel = "";
        public double prevSales;
        public double prevNet;
        public Double salesPct;
        public Double netPct;
        public List<SeriesPoint> series = new ArrayList<>();
        public List<AlertItem> alerts = new ArrayList<>();
    }

    // ---------- Utilidades de fecha ----------

    public static String daysBetweenLabel(String from, String to) {
        return from + " al " + to;
    }

    public static int daysBetween(String from, String to) {
        try {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            f.setLenient(false);
            Date a = f.parse(from);
            Date b = f.parse(to);
            if (a == null || b == null) {
                return 0;
            }
            return (int) ((b.getTime() - a.getTime()) / 86400000L) + 1;
        } catch (Exception e) {
            return 0;
        }
    }

    public static String mondayOf(String date) {
        try {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            f.setLenient(false);
            Date d = f.parse(date);
            Calendar c = Calendar.getInstance();
            if (d != null) {
                c.setTime(d);
            }
            int offset = (c.get(Calendar.DAY_OF_WEEK) + 5) % 7; // 0 = lunes
            return Db.shiftDate(date, -offset);
        } catch (Exception e) {
            return date;
        }
    }

    public static String weekRangeLabel(String monday, String sunday) {
        try {
            SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            in.setLenient(false);
            Date mon = in.parse(monday);
            Date sun = in.parse(sunday);
            Locale es = new Locale("es", "ES");
            String name = new SimpleDateFormat("EEEE", es).format(mon);
            if (!name.isEmpty()) {
                name = name.substring(0, 1).toUpperCase(es) + name.substring(1);
            }
            SimpleDateFormat out = new SimpleDateFormat("dd/MM/yyyy", es);
            return "Semana del: " + name + ", " + out.format(mon) + " al " + out.format(sun);
        } catch (Exception e) {
            return "Semana del " + monday + " al " + sunday;
        }
    }

    public static int lastDayOfMonth(int year, int month) {
        Calendar c = Calendar.getInstance();
        c.set(year, month - 1, 1);
        return c.getActualMaximum(Calendar.DAY_OF_MONTH);
    }

    private static String dateOf(int year, int month, int day) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day);
    }

    public static double monthFraction(String from, String to) {
        double total = 0.0d;
        String cur = from;
        int guard = 0;
        while (cur.compareTo(to) <= 0 && guard < 400) {
            guard++;
            int y = Integer.parseInt(cur.substring(0, 4));
            int m = Integer.parseInt(cur.substring(5, 7));
            int last = lastDayOfMonth(y, m);
            String endOfMonth = dateOf(y, m, last);
            String end = to.compareTo(endOfMonth) < 0 ? to : endOfMonth;
            int days = Math.max(1, daysBetween(cur, end));
            total += (double) days / (double) last;
            cur = Db.shiftDate(end, 1);
        }
        return Math.round(total * 10000.0d) / 10000.0d;
    }

    // ---------- Rangos de cierre ----------

    public static Range rangeFor(String tipo, String fecha, String desde, String hasta) {
        String f = (fecha == null || fecha.trim().isEmpty()) ? Db.today() : fecha.trim();
        String t = (tipo == null || tipo.trim().isEmpty()) ? "mensual" : tipo.trim();
        Range r = new Range();
        r.tipo = t;
        if ("diario".equals(t)) {
            r.desde = f;
            r.hasta = f;
            r.clave = f;
            r.etiqueta = "Diario " + f;
        } else if ("semanal".equals(t)) {
            String mon = mondayOf(f);
            String sun = Db.shiftDate(mon, 6);
            r.desde = mon;
            r.hasta = sun;
            r.clave = mon;
            r.etiqueta = weekRangeLabel(mon, sun);
        } else if ("mensual".equals(t)) {
            int y = Integer.parseInt(f.substring(0, 4));
            int m = Integer.parseInt(f.substring(5, 7));
            r.desde = dateOf(y, m, 1);
            r.hasta = dateOf(y, m, lastDayOfMonth(y, m));
            r.clave = String.format(Locale.US, "%04d-%02d", y, m);
            r.etiqueta = "Mes " + r.clave;
        } else if ("trimestral".equals(t)) {
            int y = Integer.parseInt(f.substring(0, 4));
            int m = Integer.parseInt(f.substring(5, 7));
            int q = ((m - 1) / 3) + 1;
            int startMonth = 3 * (q - 1) + 1;
            int endMonth = startMonth + 2;
            r.desde = dateOf(y, startMonth, 1);
            r.hasta = dateOf(y, endMonth, lastDayOfMonth(y, endMonth));
            r.clave = y + "-T" + q;
            r.etiqueta = "Trimestre " + y + "-T" + q;
        } else if ("anual".equals(t)) {
            int y = Integer.parseInt(f.substring(0, 4));
            r.desde = y + "-01-01";
            r.hasta = y + "-12-31";
            r.clave = String.valueOf(y);
            r.etiqueta = "Año fiscal " + y;
        } else {
            String d = (desde == null || desde.trim().isEmpty()) ? f : desde.trim();
            String h = (hasta == null || hasta.trim().isEmpty()) ? f : hasta.trim();
            if (h.compareTo(d) < 0) {
                String tmp = d;
                d = h;
                h = tmp;
            }
            r.tipo = "personalizado";
            r.desde = d;
            r.hasta = h;
            r.clave = d + "_" + h;
            double months = Math.round(monthFraction(d, h) * 100.0d) / 100.0d;
            r.etiqueta = "Personalizado del " + d + " al " + h + " (" + Ui.qty(months) + " meses)";
        }
        return r;
    }

    public static String tipoLabel(String tipo) {
        for (int i = 0; i < TIPOS.length; i++) {
            if (TIPOS[i].equals(tipo)) {
                return TIPO_LABELS[i];
            }
        }
        return tipo == null ? "" : tipo;
    }

    public static int tipoIndex(String tipo) {
        for (int i = 0; i < TIPOS.length; i++) {
            if (TIPOS[i].equals(tipo)) {
                return i;
            }
        }
        return 2;
    }

    private static Range previousRange(Range r) {
        Range p = new Range();
        if ("diario".equals(r.tipo)) {
            String d = Db.shiftDate(r.desde, -1);
            p.desde = d;
            p.hasta = d;
        } else if ("semanal".equals(r.tipo)) {
            p.desde = Db.shiftDate(r.desde, -7);
            p.hasta = Db.shiftDate(r.hasta, -7);
        } else if ("mensual".equals(r.tipo)) {
            String prev = Db.shiftDate(r.desde, -1);
            int y = Integer.parseInt(prev.substring(0, 4));
            int m = Integer.parseInt(prev.substring(5, 7));
            p.desde = dateOf(y, m, 1);
            p.hasta = dateOf(y, m, lastDayOfMonth(y, m));
        } else if ("trimestral".equals(r.tipo)) {
            int y = Integer.parseInt(r.desde.substring(0, 4));
            int m = Integer.parseInt(r.desde.substring(5, 7));
            int q = ((m - 1) / 3) + 1;
            int py = q == 1 ? y - 1 : y;
            int pq = q == 1 ? 4 : q - 1;
            int startMonth = 3 * (pq - 1) + 1;
            int endMonth = startMonth + 2;
            p.desde = dateOf(py, startMonth, 1);
            p.hasta = dateOf(py, endMonth, lastDayOfMonth(py, endMonth));
        } else if ("anual".equals(r.tipo)) {
            int y = Integer.parseInt(r.desde.substring(0, 4)) - 1;
            p.desde = y + "-01-01";
            p.hasta = y + "-12-31";
        } else {
            int days = Math.max(1, daysBetween(r.desde, r.hasta));
            p.hasta = Db.shiftDate(r.desde, -1);
            p.desde = Db.shiftDate(p.hasta, -(days - 1));
        }
        p.tipo = r.tipo;
        p.etiqueta = p.desde + " al " + p.hasta;
        p.clave = p.desde + "_" + p.hasta;
        return p;
    }

    // ---------- Reporte del día ----------

    public static DayData dayData(Db db, String date) {
        DayData d = new DayData();
        d.date = date;
        double[] t = db.rangeTotals(date, date);
        d.salesCount = (int) t[0];
        d.sales = Db.round2(t[1]);
        d.cost = Db.round2(t[4]);
        d.gross = Db.round2(d.sales - d.cost);
        d.expenses = db.expensesTotalForDate(date);
        d.net = Db.round2(d.gross - d.expenses);
        d.products = db.productStats(date, date);
        java.util.Collections.sort(d.products, new java.util.Comparator<Db.ProductStat>() {
            @Override
            public int compare(Db.ProductStat a, Db.ProductStat b) {
                return Double.compare(b.profit, a.profit);
            }
        });
        d.sellers = db.sellerStats(date, date);
        d.payments = db.paymentStats(date, date);
        double cash = 0.0d, transfers = 0.0d, fiado = 0.0d, other = 0.0d;
        StringBuilder detail = new StringBuilder();
        for (Map.Entry<String, Double> e : d.payments.entrySet()) {
            String key = Db.normalizePaymentKey(e.getKey());
            double value = e.getValue() == null ? 0.0d : e.getValue().doubleValue();
            if (key.equals("efectivo")) {
                cash += value;
            } else if (key.equals("fiado")) {
                fiado += value;
            } else if (key.equals("transfermovil") || key.equals("enzona") || key.equals("pago en linea")
                    || key.equals("cheque")) {
                transfers += value;
                if (detail.length() > 0) {
                    detail.append(" · ");
                }
                detail.append(shortPaymentLabel(key)).append(" ").append(money(db, value));
            } else {
                other += value;
            }
        }
        d.cash = Db.round2(cash);
        d.transfers = Db.round2(transfers);
        d.fiado = Db.round2(fiado);
        d.other = Db.round2(other);
        d.transfersDetail = detail.toString();
        return d;
    }

    private static String shortPaymentLabel(String key) {
        String k = Db.normalizePaymentKey(key);
        if ("efectivo".equals(k)) return "Efectivo";
        if ("transfermovil".equals(k)) return "Transfermóvil";
        if ("enzona".equals(k)) return "EnZona";
        if ("pago en linea".equals(k)) return "Pago en Línea";
        if ("cheque".equals(k)) return "Cheque";
        if ("fiado".equals(k)) return "Fiado";
        return Db.paymentLabel(k);
    }

    // ---------- Informe semanal ----------

    public static WeekData weekData(Db db, String baseDate, boolean withSuggestions) {
        WeekData w = new WeekData();
        w.monday = mondayOf(baseDate);
        w.sunday = Db.shiftDate(w.monday, 6);
        double[] t = db.rangeTotals(w.monday, w.sunday);
        w.salesCount = (int) t[0];
        w.sales = Db.round2(t[1]);
        w.cost = Db.round2(t[4]);
        w.gross = Db.round2(w.sales - w.cost);
        List<Db.ProductStat> all = db.productStats(w.monday, w.sunday);
        java.util.Collections.sort(all, new java.util.Comparator<Db.ProductStat>() {
            @Override
            public int compare(Db.ProductStat a, Db.ProductStat b) {
                return Double.compare(b.qty, a.qty);
            }
        });
        for (int i = 0; i < all.size() && i < 5; i++) {
            w.top.add(all.get(i));
        }
        for (int i = 0; i < 7; i++) {
            String day = Db.shiftDate(w.monday, i);
            w.byDay[i] = Db.round2(db.rangeTotals(day, day)[1]);
        }
        double[] hours = db.hourlyTotals(w.monday, w.sunday);
        for (int h = 0; h < 24; h++) {
            int block = h < 6 ? 0 : (h < 12 ? 1 : (h < 18 ? 2 : 3));
            w.byBlock[block] += hours[h];
        }
        for (int i = 0; i < 4; i++) {
            w.byBlock[i] = Db.round2(w.byBlock[i]);
        }
        if (withSuggestions && w.salesCount > 0) {
            buildSuggestions(db, w);
        }
        return w;
    }

    private static void buildSuggestions(Db db, WeekData w) {
        if (!w.top.isEmpty() && w.top.get(0).qty > 0) {
            Db.ProductStat first = w.top.get(0);
            w.suggestions.add("TOP: " + first.name + " es tu estrella con " + Ui.qty(first.qty)
                    + " vendidos (" + money(db, first.total) + "). No te quedes sin él.");
        }
        int bestDay = 0;
        for (int i = 1; i < w.byDay.length; i++) {
            if (w.byDay[i] > w.byDay[bestDay]) bestDay = i;
        }
        if (w.byDay[bestDay] > 0) {
            w.suggestions.add("El día más fuerte es el " + DIAS[bestDay] + ". Refuerza la mercancía la víspera.");
        }
        int bestBlock = 0;
        for (int i = 1; i < w.byBlock.length; i++) {
            if (w.byBlock[i] > w.byBlock[bestBlock]) bestBlock = i;
        }
        if (w.byBlock[bestBlock] > 0) {
            int from = bestBlock * 6;
            w.suggestions.add("El horario pico es " + BLOQUES[bestBlock] + " (" + from + "–" + (from + 6)
                    + "h). Ten todo listo antes.");
        }
        double minDefault = db.defaultMinStock();
        List<Db.Product> products = db.products("", false);
        for (Db.ProductStat stat : w.top) {
            for (Db.Product p : products) {
                if (p.name != null && p.name.equalsIgnoreCase(stat.name)) {
                    double min = p.minStock > 0 ? p.minStock : minDefault;
                    if (min > 0 && p.stock <= min) {
                        w.suggestions.add(p.name + " está por agotarse y es de lo más vendido: repón ya.");
                    }
                    break;
                }
            }
        }
        int zeroDays = 0;
        for (double v : w.byDay) {
            if (v <= 0.0d) zeroDays++;
        }
        if (zeroDays >= 2) {
            w.suggestions.add("Hubo " + zeroDays + " días sin ventas esta semana. Revisa qué pasó esos días.");
        }
        while (w.suggestions.size() > 6) {
            w.suggestions.remove(w.suggestions.size() - 1);
        }
    }

    // ---------- Cierres contables ----------

    public static ClosureData closureData(Db db, Range range) {
        ClosureData d = new ClosureData();
        d.tipo = range.tipo;
        d.clave = range.clave;
        d.etiqueta = range.etiqueta;
        d.desde = range.desde;
        d.hasta = range.hasta;
        double[] t = db.rangeTotals(range.desde, range.hasta);
        d.salesCount = (int) t[0];
        d.sales = Db.round2(t[1]);
        d.cost = Db.round2(t[4]);
        d.gross = Db.round2(d.sales - d.cost);
        List<Db.CashExpense> expenses = db.expensesBetween(range.desde, range.hasta);
        double totalExpenses = 0.0d;
        for (Db.CashExpense e : expenses) {
            totalExpenses += e.amount;
            String cat = (e.category == null || e.category.trim().isEmpty()) ? "General" : e.category.trim();
            Double prev = d.expensesByCat.get(cat);
            d.expensesByCat.put(cat, Db.round2((prev == null ? 0.0d : prev.doubleValue()) + e.amount));
        }
        d.expenses = Db.round2(totalExpenses);
        d.net = Db.round2(d.gross - d.expenses);
        d.bySeller = db.sellerStats(range.desde, range.hasta);
        d.byPayment = db.paymentStats(range.desde, range.hasta);

        CashBoxRange c = new CashBoxRange();
        List<Db.CashSession> closes = db.closedCashSessionsBetween(range.desde, range.hasta);
        c.closes = closes.size();
        double exp = 0.0d, cnt = 0.0d, dif = 0.0d;
        for (Db.CashSession s : closes) {
            exp += s.expectedAmount;
            cnt += s.countedAmount;
            dif += s.difference;
        }
        c.expected = Db.round2(exp);
        c.counted = Db.round2(cnt);
        c.difference = Db.round2(dif);
        double[] moveTotals = db.cashMovesTotals(range.desde, range.hasta);
        c.movesIn = moveTotals[0];
        c.movesOut = moveTotals[1];
        Db.CashSession open = db.openSession();
        c.openNow = open != null;
        c.openDate = open == null ? "" : open.date;
        if (open != null && open.date != null && open.date.compareTo(range.desde) >= 0 && open.date.compareTo(range.hasta) <= 0) {
            c.opening = Db.round2(open.openingAmount);
            c.openingDate = open.date;
        }
        d.cash = c;

        double minDefault = db.defaultMinStock();
        List<Db.Product> products = db.products("", false);
        d.inventoryValue = Db.round2(db.stockValue());
        for (Db.Product p : products) {
            if (p.stock <= 0.0d) {
                d.zeroStock++;
                if (d.zeroNames.size() < 5) d.zeroNames.add(p.name);
            } else {
                double min = p.minStock > 0 ? p.minStock : minDefault;
                if (min > 0 && p.stock <= min) {
                    d.lowStock++;
                    if (d.lowNames.size() < 5) d.lowNames.add(p.name);
                }
            }
        }

        Range prevRange = previousRange(range);
        double[] pt = db.rangeTotals(prevRange.desde, prevRange.hasta);
        double prevExpenses = 0.0d;
        for (Db.CashExpense e : db.expensesBetween(prevRange.desde, prevRange.hasta)) {
            prevExpenses += e.amount;
        }
        d.prevLabel = prevRange.etiqueta;
        d.prevSales = Db.round2(pt[1]);
        double prevGross = Db.round2(pt[1] - pt[4]);
        d.prevNet = Db.round2(prevGross - prevExpenses);
        d.salesPct = pct(d.sales, d.prevSales);
        d.netPct = pct(d.net, d.prevNet);

        d.series = series(db, range.desde, range.hasta);
        d.alerts = alerts(db, d, range);
        return d;
    }

    private static Double pct(double current, double previous) {
        if (Math.abs(previous) < 0.000001d) {
            return null;
        }
        return Db.round2((current - previous) / Math.abs(previous) * 100.0d);
    }

    private static List<SeriesPoint> series(Db db, String from, String to) {
        List<SeriesPoint> list = new ArrayList<>();
        int days = daysBetween(from, to);
        if (days <= 0) {
            return list;
        }
        if (days <= 31) {
            for (int i = 0; i < days; i++) {
                String day = Db.shiftDate(from, i);
                list.add(seriesPoint(db, day.substring(8) + "/" + day.substring(5, 7), day, day));
            }
        } else if (days <= 56) {
            String cur = mondayOf(from);
            int guard = 0;
            while (cur.compareTo(to) <= 0 && guard < 20) {
                guard++;
                String end = Db.shiftDate(cur, 6);
                String d = cur.compareTo(from) < 0 ? from : cur;
                String h = end.compareTo(to) > 0 ? to : end;
                list.add(seriesPoint(db, d.substring(8) + "/" + d.substring(5, 7), d, h));
                cur = Db.shiftDate(cur, 7);
            }
        } else {
            String cur = from.substring(0, 7) + "-01";
            int guard = 0;
            while (cur.compareTo(to) <= 0 && guard < 60) {
                guard++;
                int y = Integer.parseInt(cur.substring(0, 4));
                int m = Integer.parseInt(cur.substring(5, 7));
                String endOfMonth = dateOf(y, m, lastDayOfMonth(y, m));
                String d = cur.compareTo(from) < 0 ? from : cur;
                String h = endOfMonth.compareTo(to) > 0 ? to : endOfMonth;
                list.add(seriesPoint(db, cur.substring(0, 7), d, h));
                cur = Db.shiftDate(endOfMonth, 1);
            }
        }
        return list;
    }

    private static SeriesPoint seriesPoint(Db db, String label, String from, String to) {
        SeriesPoint p = new SeriesPoint();
        p.label = label;
        p.desde = from;
        p.hasta = to;
        double[] t = db.rangeTotals(from, to);
        p.sales = Db.round2(t[1]);
        double cost = Db.round2(t[4]);
        double expenses = 0.0d;
        for (Db.CashExpense e : db.expensesBetween(from, to)) {
            expenses += e.amount;
        }
        p.expenses = Db.round2(expenses);
        p.net = Db.round2(p.sales - cost - p.expenses);
        return p;
    }

    private static List<AlertItem> alerts(Db db, ClosureData d, Range range) {
        List<AlertItem> list = new ArrayList<>();
        if (d.prevSales > 0.0d && d.sales < 0.8d * d.prevSales) {
            double drop = Db.round2((d.prevSales - d.sales) / d.prevSales * 100.0d);
            list.add(alert("rojo", "Caída de ventas: " + money(db, d.sales) + " frente a "
                    + money(db, d.prevSales) + " del período anterior (-" + Ui.qty(drop) + "%)."));
        }
        if (d.sales > 0.0d && d.expenses > d.sales) {
            list.add(alert("rojo", "Gastos sobre ingresos: gastos " + money(db, d.expenses)
                    + " superan las ventas " + money(db, d.sales) + "."));
        } else if (d.sales > 0.0d && d.expenses > d.gross) {
            list.add(alert("naranja", "Gastos " + money(db, d.expenses)
                    + " superan la ganancia bruta " + money(db, d.gross) + "."));
        }
        if (Math.abs(d.cash.difference) > 0.01d) {
            list.add(alert(d.cash.difference < 0 ? "rojo" : "naranja",
                    "Diferencia de caja en el período: " + money(db, d.cash.difference)
                            + " en " + d.cash.closes + " cierre(s) de caja."));
        }
        if (d.cash.openNow && range.hasta.compareTo(Db.today()) < 0) {
            list.add(alert("naranja", "La caja sigue abierta sin cerrar."));
        }
        if (d.zeroStock + d.lowStock > 0) {
            StringBuilder sb = new StringBuilder("Inventario bajo: " + d.zeroStock + " agotado(s) y "
                    + d.lowStock + " bajo el mínimo");
            if (!d.zeroNames.isEmpty()) {
                sb.append(" (");
                for (int i = 0; i < d.zeroNames.size(); i++) {
                    if (i > 0) sb.append(", ");
                    sb.append(d.zeroNames.get(i));
                }
                sb.append(")");
            }
            sb.append(".");
            list.add(alert("naranja", sb.toString()));
        }
        if (d.net < 0.0d) {
            list.add(alert("rojo", "Ganancia neta estimada negativa: " + money(db, d.net) + "."));
        }
        return list;
    }

    private static AlertItem alert(String level, String text) {
        AlertItem a = new AlertItem();
        a.level = level;
        a.text = text;
        return a;
    }

    // ---------- JSON de cierres (totales congelados) ----------

    public static JSONObject closureToJson(ClosureData d) {
        JSONObject o = new JSONObject();
        try {
            o.put("tipo", d.tipo);
            o.put("clave", d.clave);
            o.put("etiqueta", d.etiqueta);
            o.put("desde", d.desde);
            o.put("hasta", d.hasta);
            o.put("salesCount", d.salesCount);
            o.put("ventas", d.sales);
            o.put("costoVentas", d.cost);
            o.put("bruta", d.gross);
            o.put("gastos", d.expenses);
            o.put("neta", d.net);
            JSONObject cats = new JSONObject();
            for (Map.Entry<String, Double> e : d.expensesByCat.entrySet()) {
                cats.put(e.getKey(), e.getValue());
            }
            o.put("gastosPorCat", cats);
            JSONObject sellers = new JSONObject();
            for (Map.Entry<String, double[]> e : d.bySeller.entrySet()) {
                JSONArray arr = new JSONArray();
                arr.put(e.getValue()[0]);
                arr.put(e.getValue()[1]);
                sellers.put(e.getKey(), arr);
            }
            o.put("porVendedor", sellers);
            JSONObject pays = new JSONObject();
            for (Map.Entry<String, Double> e : d.byPayment.entrySet()) {
                pays.put(e.getKey(), e.getValue());
            }
            o.put("porPago", pays);
            JSONObject cash = new JSONObject();
            cash.put("apertura", d.cash.opening);
            cash.put("aperturaFecha", d.cash.openingDate);
            cash.put("entradas", d.cash.movesIn);
            cash.put("salidas", d.cash.movesOut);
            cash.put("cierres", d.cash.closes);
            cash.put("esperado", d.cash.expected);
            cash.put("contado", d.cash.counted);
            cash.put("diferencia", d.cash.difference);
            cash.put("abiertaAhora", d.cash.openNow);
            cash.put("fechaAbierta", d.cash.openDate);
            o.put("caja", cash);
            o.put("agotados", d.zeroStock);
            o.put("bajos", d.lowStock);
            o.put("inventarioValor", d.inventoryValue);
            JSONArray zn = new JSONArray();
            for (String s : d.zeroNames) zn.put(s);
            o.put("agotadosNombres", zn);
            JSONArray ln = new JSONArray();
            for (String s : d.lowNames) ln.put(s);
            o.put("bajosNombres", ln);
            o.put("prevLabel", d.prevLabel);
            o.put("prevVentas", d.prevSales);
            o.put("prevNeta", d.prevNet);
            if (d.salesPct == null) o.put("ventasPct", JSONObject.NULL); else o.put("ventasPct", d.salesPct.doubleValue());
            if (d.netPct == null) o.put("netaPct", JSONObject.NULL); else o.put("netaPct", d.netPct.doubleValue());
            JSONArray series = new JSONArray();
            for (SeriesPoint p : d.series) {
                JSONObject sp = new JSONObject();
                sp.put("label", p.label);
                sp.put("desde", p.desde);
                sp.put("hasta", p.hasta);
                sp.put("ventas", p.sales);
                sp.put("gastos", p.expenses);
                sp.put("neta", p.net);
                series.put(sp);
            }
            o.put("serie", series);
            JSONArray alerts = new JSONArray();
            for (AlertItem a : d.alerts) {
                JSONObject aj = new JSONObject();
                aj.put("nivel", a.level);
                aj.put("texto", a.text);
                alerts.put(aj);
            }
            o.put("alertas", alerts);
        } catch (Exception ignored) {
        }
        return o;
    }

    public static ClosureData closureFromJson(String json) {
        ClosureData d = new ClosureData();
        if (json == null || json.trim().isEmpty()) {
            return d;
        }
        try {
            JSONObject o = new JSONObject(json);
            d.tipo = o.optString("tipo", "mensual");
            d.clave = o.optString("clave", "");
            d.etiqueta = o.optString("etiqueta", "");
            d.desde = o.optString("desde", "");
            d.hasta = o.optString("hasta", "");
            d.salesCount = o.optInt("salesCount", 0);
            d.sales = o.optDouble("ventas", 0.0d);
            d.cost = o.optDouble("costoVentas", 0.0d);
            d.gross = o.optDouble("bruta", 0.0d);
            d.expenses = o.optDouble("gastos", 0.0d);
            d.net = o.optDouble("neta", 0.0d);
            JSONObject cats = o.optJSONObject("gastosPorCat");
            if (cats != null) {
                java.util.Iterator<String> it = cats.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    d.expensesByCat.put(k, cats.optDouble(k, 0.0d));
                }
            }
            JSONObject sellers = o.optJSONObject("porVendedor");
            if (sellers != null) {
                java.util.Iterator<String> it = sellers.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    JSONArray arr = sellers.optJSONArray(k);
                    if (arr != null && arr.length() >= 2) {
                        d.bySeller.put(k, new double[]{arr.optDouble(0, 0.0d), arr.optDouble(1, 0.0d)});
                    }
                }
            }
            JSONObject pays = o.optJSONObject("porPago");
            if (pays != null) {
                java.util.Iterator<String> it = pays.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    d.byPayment.put(k, pays.optDouble(k, 0.0d));
                }
            }
            JSONObject cash = o.optJSONObject("caja");
            if (cash != null) {
                d.cash.opening = cash.optDouble("apertura", 0.0d);
                d.cash.openingDate = cash.optString("aperturaFecha", "");
                d.cash.movesIn = cash.optDouble("entradas", 0.0d);
                d.cash.movesOut = cash.optDouble("salidas", 0.0d);
                d.cash.closes = cash.optInt("cierres", 0);
                d.cash.expected = cash.optDouble("esperado", 0.0d);
                d.cash.counted = cash.optDouble("contado", 0.0d);
                d.cash.difference = cash.optDouble("diferencia", 0.0d);
                d.cash.openNow = cash.optBoolean("abiertaAhora", false);
                d.cash.openDate = cash.optString("fechaAbierta", "");
            }
            d.zeroStock = o.optInt("agotados", 0);
            d.lowStock = o.optInt("bajos", 0);
            d.inventoryValue = o.optDouble("inventarioValor", 0.0d);
            JSONArray zn = o.optJSONArray("agotadosNombres");
            if (zn != null) {
                for (int i = 0; i < zn.length(); i++) d.zeroNames.add(zn.optString(i, ""));
            }
            JSONArray ln = o.optJSONArray("bajosNombres");
            if (ln != null) {
                for (int i = 0; i < ln.length(); i++) d.lowNames.add(ln.optString(i, ""));
            }
            d.prevLabel = o.optString("prevLabel", "");
            d.prevSales = o.optDouble("prevVentas", 0.0d);
            d.prevNet = o.optDouble("prevNeta", 0.0d);
            if (!o.isNull("ventasPct")) d.salesPct = o.optDouble("ventasPct", 0.0d);
            if (!o.isNull("netaPct")) d.netPct = o.optDouble("netaPct", 0.0d);
            JSONArray series = o.optJSONArray("serie");
            if (series != null) {
                for (int i = 0; i < series.length(); i++) {
                    JSONObject sp = series.optJSONObject(i);
                    if (sp == null) continue;
                    SeriesPoint p = new SeriesPoint();
                    p.label = sp.optString("label", "");
                    p.desde = sp.optString("desde", "");
                    p.hasta = sp.optString("hasta", "");
                    p.sales = sp.optDouble("ventas", 0.0d);
                    p.expenses = sp.optDouble("gastos", 0.0d);
                    p.net = sp.optDouble("neta", 0.0d);
                    d.series.add(p);
                }
            }
            JSONArray alerts = o.optJSONArray("alertas");
            if (alerts != null) {
                for (int i = 0; i < alerts.length(); i++) {
                    JSONObject aj = alerts.optJSONObject(i);
                    if (aj == null) continue;
                    AlertItem a = new AlertItem();
                    a.level = aj.optString("nivel", "naranja");
                    a.text = aj.optString("texto", "");
                    d.alerts.add(a);
                }
            }
        } catch (Exception ignored) {
        }
        return d;
    }

    // ---------- Textos y exportación ----------

    public static String businessName(Db db) {
        String b = db.business();
        return (b == null || b.trim().isEmpty()) ? "Mi negocio" : b.trim();
    }

    public static String money(Db db, double v) {
        String c = db.currency();
        return (c == null ? "" : c) + Ui.num(v);
    }

    public static String dayReportText(Db db, String date) {
        DayData d = dayData(db, date);
        StringBuilder sb = new StringBuilder();
        sb.append("🏪 ").append(businessName(db)).append("\n");
        sb.append("📊 Reporte del día — ").append(date).append("\n\n");
        sb.append("VENTAS: ").append(d.salesCount).append(" ventas, total ").append(money(db, d.sales)).append("\n");
        if (d.salesCount > 0) {
            if (!d.sellers.isEmpty()) {
                sb.append("Por vendedor: ");
                boolean first = true;
                for (Map.Entry<String, double[]> e : d.sellers.entrySet()) {
                    if (!first) sb.append(", ");
                    sb.append(e.getKey()).append(" ").append(money(db, e.getValue()[1]));
                    first = false;
                }
                sb.append("\n");
            }
            if (!d.payments.isEmpty()) {
                sb.append("Por pago: ");
                boolean first = true;
                for (Map.Entry<String, Double> e : d.payments.entrySet()) {
                    if (!first) sb.append(", ");
                    sb.append(Db.paymentLabel(e.getKey())).append(" ").append(money(db, e.getValue()));
                    first = false;
                }
                sb.append("\n");
            }
            sb.append("EFECTIVO: ").append(money(db, d.cash))
                    .append(" · TRANSFERENCIAS: ").append(money(db, d.transfers)).append("\n");
            sb.append("\nPRODUCTOS VENDIDOS:\n");
            for (Db.ProductStat p : d.products) {
                sb.append("· ").append(p.name).append(": ").append(Ui.qty(p.qty))
                        .append(" · total ").append(money(db, p.total))
                        .append(" · costo ").append(money(db, p.cost))
                        .append(" · ganancia ").append(money(db, p.profit)).append("\n");
            }
        }
        sb.append("Costo vendido: ").append(money(db, d.cost))
                .append(" · Ganancia bruta: ").append(money(db, d.gross)).append("\n\n");
        List<Db.CashExpense> expenses = db.expensesForDate(date);
        sb.append("GASTOS (").append(expenses.size()).append("): total ").append(money(db, d.expenses)).append("\n");
        for (Db.CashExpense e : expenses) {
            sb.append("· ").append(e.concept).append(": ").append(money(db, e.amount)).append("\n");
        }
        sb.append("\nCAJA:\n");
        Db.CashSession open = db.openSession();
        if (open != null && date.equals(open.date)) {
            sb.append("· Apertura: ").append(money(db, open.openingAmount)).append("\n");
        }
        List<Db.CashSession> closes = db.closedCashSessionsBetween(date, date);
        for (Db.CashSession s : closes) {
            sb.append("· Cierre: contado ").append(money(db, s.countedAmount))
                    .append(", diferencia ").append(money(db, s.difference)).append("\n");
        }
        sb.append("\nGanancia neta: ").append(money(db, d.net));
        return sb.toString();
    }

    public static String weekReportText(Db db, String baseDate) {
        WeekData w = weekData(db, baseDate, true);
        StringBuilder sb = new StringBuilder();
        sb.append("🏪 ").append(businessName(db)).append("\n");
        sb.append("📊 Informe semanal ").append(w.monday).append(" al ").append(w.sunday).append("\n\n");
        if (w.salesCount == 0) {
            sb.append("Sin ventas esta semana.");
            return sb.toString();
        }
        sb.append("VENTAS: ").append(w.salesCount).append(" ventas, total ").append(money(db, w.sales))
                .append(" · Ganancia bruta ").append(money(db, w.gross)).append("\n\n");
        sb.append("LO MÁS VENDIDO:\n");
        for (int i = 0; i < w.top.size(); i++) {
            Db.ProductStat p = w.top.get(i);
            sb.append(i + 1).append(". ").append(p.name).append(": ").append(Ui.qty(p.qty))
                    .append(" (").append(money(db, p.total)).append(")\n");
        }
        sb.append("\nPOR DÍA:\n");
        for (int i = 0; i < 7; i++) {
            sb.append(DIAS[i]).append(": ").append(money(db, w.byDay[i])).append("\n");
        }
        sb.append("\nPOR HORARIO:\n");
        for (int i = 0; i < 4; i++) {
            sb.append(BLOQUES[i]).append(": ").append(money(db, w.byBlock[i])).append("\n");
        }
        if (!w.suggestions.isEmpty()) {
            sb.append("\nSUGERENCIAS:\n");
            for (String s : w.suggestions) {
                sb.append("· ").append(s).append("\n");
            }
        }
        return sb.toString();
    }

    public static String weekReportHtml(Db db, String baseDate) {
        WeekData w = weekData(db, baseDate, true);
        StringBuilder b = new StringBuilder();
        b.append("<div class=\"muted\" style=\"font-size:12px;font-weight:600;color:#333;margin-bottom:6px\">").append(esc(businessName(db))).append("</div>");
        b.append("<div class=\"muted\">Informe semanal — ").append(esc(w.monday)).append(" al ").append(esc(w.sunday)).append("</div>");
        if (w.salesCount == 0) {
            b.append("<p>Sin ventas esta semana.</p>");
            return htmlShell("Informe semanal", b.toString());
        }
        b.append("<div>");
        b.append(kpiHtml("Ventas", money(db, w.sales), false));
        b.append(kpiHtml("# Ventas", String.valueOf(w.salesCount), false));
        b.append(kpiHtml("Ganancia bruta", money(db, w.gross), false));
        b.append("</div>");
        b.append("<h2>Lo más vendido</h2>");
        b.append("<table><tr><th>#</th><th>Producto</th><th class=\"num\">Cant.</th><th class=\"num\">Total</th></tr>");
        for (int i = 0; i < w.top.size(); i++) {
            Db.ProductStat p = w.top.get(i);
            b.append("<tr><td>").append(i + 1).append("</td><td>").append(esc(p.name))
                    .append("</td><td class=\"num\">").append(Ui.qty(p.qty))
                    .append("</td><td class=\"num\">").append(esc(money(db, p.total))).append("</td></tr>");
        }
        b.append("</table>");
        b.append("<h2>Ventas por día</h2>");
        double maxDay = 0.0d;
        for (double v : w.byDay) if (v > maxDay) maxDay = v;
        if (maxDay <= 0.0d) maxDay = 1.0d;
        for (int i = 0; i < 7; i++) {
            int pct = (int) Math.round(w.byDay[i] / maxDay * 100.0d);
            b.append("<div class=\"row\"><span>").append(DIAS[i]).append("</span>")
                    .append("<div style=\"flex:1;margin:0 8px;background:#eee;height:8px;border-radius:4px;overflow:hidden\">")
                    .append("<div style=\"width:").append(pct).append("%;background:#3b82f6;height:8px\"></div></div>")
                    .append("<b>").append(esc(money(db, w.byDay[i]))).append("</b></div>");
        }
        b.append("<h2>Ventas por horario</h2>");
        double maxBlock = 0.0d;
        for (double v : w.byBlock) if (v > maxBlock) maxBlock = v;
        if (maxBlock <= 0.0d) maxBlock = 1.0d;
        String[] blocks = {"Madrugada 0–6h", "Mañana 6–12h", "Tarde 12–18h", "Noche 18–24h"};
        for (int i = 0; i < 4; i++) {
            int pct = (int) Math.round(w.byBlock[i] / maxBlock * 100.0d);
            b.append("<div class=\"row\"><span>").append(blocks[i]).append("</span>")
                    .append("<div style=\"flex:1;margin:0 8px;background:#eee;height:8px;border-radius:4px;overflow:hidden\">")
                    .append("<div style=\"width:").append(pct).append("%;background:#3b82f6;height:8px\"></div></div>")
                    .append("<b>").append(esc(money(db, w.byBlock[i]))).append("</b></div>");
        }
        if (!w.suggestions.isEmpty()) {
            b.append("<h2>Sugerencias</h2>");
            for (String s : w.suggestions) {
                b.append("<p>• ").append(esc(s)).append("</p>");
            }
        }
        return htmlShell("Informe semanal", b.toString());
    }

    public static String weekReportCsv(Db db, String baseDate) {
        WeekData w = weekData(db, baseDate, true);
        StringBuilder sb = new StringBuilder();
        sb.append("Informe semanal,").append(csv(w.monday)).append(" al ").append(csv(w.sunday)).append("\n");
        sb.append("Negocio,").append(csv(businessName(db))).append("\n\n");
        sb.append("Resumen\n");
        sb.append("Ventas,# Ventas,Ganancia bruta\n");
        sb.append(Ui.csvNum(w.sales)).append(",").append(w.salesCount).append(",").append(Ui.csvNum(w.gross)).append("\n\n");
        sb.append("Lo mas vendido\nProducto,Cantidad,Total\n");
        for (Db.ProductStat p : w.top) {
            sb.append(csv(p.name)).append(",").append(Ui.csvNum(p.qty)).append(",").append(Ui.csvNum(p.total)).append("\n");
        }
        sb.append("\nVentas por dia\nDia,Total\n");
        for (int i = 0; i < 7; i++) {
            sb.append(csv(DIAS[i])).append(",").append(Ui.csvNum(w.byDay[i])).append("\n");
        }
        sb.append("\nVentas por horario\nHorario,Total\n");
        String[] blocks = {"Madrugada 0-6h", "Manana 6-12h", "Tarde 12-18h", "Noche 18-24h"};
        for (int i = 0; i < 4; i++) {
            sb.append(csv(blocks[i])).append(",").append(Ui.csvNum(w.byBlock[i])).append("\n");
        }
        if (!w.suggestions.isEmpty()) {
            sb.append("\nSugerencias\nSugerencia\n");
            for (String s : w.suggestions) {
                sb.append(csv(s)).append("\n");
            }
        }
        return sb.toString();
    }

    private static java.util.Map<String, double[]> marginMap(Db db) {
        java.util.Map<String, double[]> map = new java.util.HashMap<>();
        for (Db.Product p : db.products("", false)) {
            String cat = (p.category == null || p.category.isEmpty()) ? "General" : p.category;
            if (!map.containsKey(cat)) {
                map.put(cat, new double[]{0.0, 0.0});
            }
            double[] v = map.get(cat);
            v[0] += 1.0;
            if (p.price > 0.0) {
                v[1] += (p.price - p.cost) / p.price * 100.0;
            }
        }
        return map;
    }

    public static String marginReportText(Db db) {
        java.util.Map<String, double[]> map = marginMap(db);
        StringBuilder sb = new StringBuilder();
        sb.append("🏪 ").append(businessName(db)).append("\n");
        sb.append("📊 Margen por categoría\n\n");
        if (map.isEmpty()) {
            sb.append("Sin productos");
            return sb.toString();
        }
        for (java.util.Map.Entry<String, double[]> e : map.entrySet()) {
            double avg = e.getValue()[0] > 0 ? e.getValue()[1] / e.getValue()[0] : 0.0;
            sb.append(e.getKey()).append(": ").append(String.format(java.util.Locale.getDefault(), "%.1f", avg))
                    .append("% (" + (int) e.getValue()[0] + " productos)\n");
        }
        return sb.toString();
    }

    public static String marginReportHtml(Db db) {
        java.util.Map<String, double[]> map = marginMap(db);
        StringBuilder b = new StringBuilder();
        b.append("<div class=\"muted\" style=\"font-size:12px;font-weight:600;color:#333;margin-bottom:6px\">").append(esc(businessName(db))).append("</div>");
        b.append("<div class=\"muted\">Margen por categoría</div>");
        if (map.isEmpty()) {
            b.append("<p>Sin productos.</p>");
            return htmlShell("Margen por categoría", b.toString());
        }
        b.append("<table><tr><th>Categoría</th><th class=\"num\">Productos</th><th class=\"num\">Margen promedio</th></tr>");
        for (java.util.Map.Entry<String, double[]> e : map.entrySet()) {
            double avg = e.getValue()[0] > 0 ? e.getValue()[1] / e.getValue()[0] : 0.0;
            b.append("<tr><td>").append(esc(e.getKey())).append("</td><td class=\"num\">")
                    .append((int) e.getValue()[0]).append("</td><td class=\"num\">")
                    .append(String.format(java.util.Locale.getDefault(), "%.1f", avg)).append("%</td></tr>");
        }
        b.append("</table>");
        return htmlShell("Margen por categoría", b.toString());
    }

    public static String marginReportCsv(Db db) {
        java.util.Map<String, double[]> map = marginMap(db);
        StringBuilder sb = new StringBuilder();
        sb.append("Margen por categoria\n");
        sb.append("Categoria,Productos,Margen promedio %\n");
        for (java.util.Map.Entry<String, double[]> e : map.entrySet()) {
            double avg = e.getValue()[0] > 0 ? e.getValue()[1] / e.getValue()[0] : 0.0;
            sb.append(csv(e.getKey())).append(",").append((int) e.getValue()[0]).append(",")
                    .append(String.format(java.util.Locale.getDefault(), "%.1f", avg)).append("\n");
        }
        return sb.toString();
    }

    // ---------- Reporte de ventas (día / mes / año) ----------

    public static String salesReportText(Db db, int mode, String specificDate) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        int year = cal.get(java.util.Calendar.YEAR);
        int month = cal.get(java.util.Calendar.MONTH) + 1;
        StringBuilder sb = new StringBuilder();
        sb.append("🏪 ").append(businessName(db)).append("\n");
        if (mode == 0) {
            String day = (specificDate == null || specificDate.trim().isEmpty()) ? Db.today() : specificDate.trim();
            double[] t = db.totalsForDate(day);
            sb.append("Reporte de Ventas del Día: ").append(day).append("\n");
            sb.append("Ventas: ").append(money(db, t[1])).append("\n");
            sb.append("Ganancia: ").append(money(db, t[2])).append("\n");
            sb.append("Unidades: ").append(Ui.qty(t[3])).append("\n");
        } else if (mode == 1) {
            String monthStr = String.format(java.util.Locale.US, "%04d-%02d", year, month);
            double[] t = db.totalsForMonth(monthStr);
            sb.append("Reportes de Ventas del Mes: ").append(month).append("/").append(year).append("\n");
            sb.append("Ventas: ").append(money(db, t[1])).append("\n");
            sb.append("Ganancia: ").append(money(db, t[2])).append("\n");
            sb.append("Unidades: ").append(Ui.qty(t[3])).append("\n");
            int lastDay = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
            for (int d = 1; d <= lastDay; d++) {
                String ds = String.format("%04d-%02d-%02d", year, month, d);
                sb.append(d).append(": ").append(money(db, db.totalsForDate(ds)[1])).append("\n");
            }
        } else {
            double totalVentas = 0.0d, totalGan = 0.0d, totalUnid = 0.0d;
            sb.append("Reportes de Ventas del año: ").append(year).append("\n");
            for (int m = 1; m <= 12; m++) {
                String key = String.format("%04d-%02d", year, m);
                double[] t = db.totalsForMonth(key);
                totalVentas += t[1];
                totalGan += t[2];
                totalUnid += t[3];
                sb.append(m).append(": ").append(money(db, t[1])).append("\n");
            }
            sb.append("Ventas: ").append(money(db, totalVentas)).append("\n");
            sb.append("Ganancia: ").append(money(db, totalGan)).append("\n");
            sb.append("Unidades: ").append(Ui.qty(totalUnid)).append("\n");
        }
        return sb.toString();
    }

    public static String salesReportCsv(Db db, int mode, String specificDate) {
        return salesReportText(db, mode, specificDate);
    }

    public static String salesReportHtml(Db db, int mode, String specificDate) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        int year = cal.get(java.util.Calendar.YEAR);
        int month = cal.get(java.util.Calendar.MONTH) + 1;
        StringBuilder b = new StringBuilder();
        b.append("<div class=\"muted\" style=\"font-size:12px;font-weight:600;color:#333;margin-bottom:6px\">").append(esc(businessName(db))).append("</div>");
        if (mode == 0) {
            String day = (specificDate == null || specificDate.trim().isEmpty()) ? Db.today() : specificDate.trim();
            double[] t = db.totalsForDate(day);
            b.append("<div class=\"muted\">Reporte de Ventas del Día: ").append(esc(day)).append("</div>");
            b.append("<div>");
            b.append(kpiHtml("Ventas", money(db, t[1]), false));
            b.append(kpiHtml("Ganancia", money(db, t[2]), false));
            b.append(kpiHtml("Unidades", Ui.qty(t[3]), false));
            b.append("</div>");
        } else if (mode == 1) {
            String monthStr = String.format(java.util.Locale.US, "%04d-%02d", year, month);
            double[] t = db.totalsForMonth(monthStr);
            b.append("<div class=\"muted\">Reportes de Ventas del Mes: ").append(month).append("/").append(year).append("</div>");
            b.append("<div>");
            b.append(kpiHtml("Ventas", money(db, t[1]), false));
            b.append(kpiHtml("Ganancia", money(db, t[2]), false));
            b.append(kpiHtml("Unidades", Ui.qty(t[3]), false));
            b.append("</div>");
            int lastDay = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
            double max = 0.0d;
            java.util.List<Double> vals = new java.util.ArrayList<>();
            for (int d = 1; d <= lastDay; d++) {
                String ds = String.format("%04d-%02d-%02d", year, month, d);
                double v = db.totalsForDate(ds)[1];
                vals.add(v);
                if (v > max) max = v;
            }
            if (max <= 0.0d) max = 1.0d;
            b.append("<h2>Ventas por día</h2>");
            for (int d = 1; d <= lastDay; d++) {
                int pct = (int) Math.round(vals.get(d - 1) / max * 100.0d);
                b.append("<div class=\"row\"><span>").append(d).append("</span>")
                        .append("<div style=\"flex:1;margin:0 8px;background:#eee;height:8px;border-radius:4px;overflow:hidden\">")
                        .append("<div style=\"width:").append(pct).append("%;background:#3b82f6;height:8px\"></div></div>")
                        .append("<b>").append(esc(money(db, vals.get(d - 1)))).append("</b></div>");
            }
        } else {
            double totalVentas = 0.0d, totalGan = 0.0d, totalUnid = 0.0d;
            b.append("<div class=\"muted\">Reportes de Ventas del año: ").append(year).append("</div>");
            java.util.List<Double> vals = new java.util.ArrayList<>();
            double max = 0.0d;
            for (int m = 1; m <= 12; m++) {
                String key = String.format("%04d-%02d", year, m);
                double[] t = db.totalsForMonth(key);
                totalVentas += t[1];
                totalGan += t[2];
                totalUnid += t[3];
                vals.add(t[1]);
                if (t[1] > max) max = t[1];
            }
            if (max <= 0.0d) max = 1.0d;
            String[] months = {"Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"};
            b.append("<h2>Ventas por mes</h2>");
            for (int m = 1; m <= 12; m++) {
                int pct = (int) Math.round(vals.get(m - 1) / max * 100.0d);
                b.append("<div class=\"row\"><span>").append(months[m - 1]).append("</span>")
                        .append("<div style=\"flex:1;margin:0 8px;background:#eee;height:8px;border-radius:4px;overflow:hidden\">")
                        .append("<div style=\"width:").append(pct).append("%;background:#3b82f6;height:8px\"></div></div>")
                        .append("<b>").append(esc(money(db, vals.get(m - 1)))).append("</b></div>");
            }
            b.append("<div>");
            b.append(kpiHtml("Ventas", money(db, totalVentas), false));
            b.append(kpiHtml("Ganancia", money(db, totalGan), false));
            b.append(kpiHtml("Unidades", Ui.qty(totalUnid), false));
            b.append("</div>");
        }
        String title = mode == 0 ? "Reporte de ventas (día)" : (mode == 1 ? "Reporte de ventas (mes)" : "Reporte de ventas (año)");
        return htmlShell(title, b.toString());
    }

    public static String dailyFullText(Db db, String date) {
        DayData d = dayData(db, date);
        StringBuilder sb = new StringBuilder();
        sb.append("🏪 ").append(businessName(db)).append("\n");
        sb.append("🗓️ INFORME DIARIO — ").append(date).append("\n\n");
        sb.append("VENTAS\n");
        sb.append("Ventas del día: ").append(d.salesCount).append("\n");
        sb.append("Total vendido: ").append(money(db, d.sales)).append("\n");
        sb.append("Costo de lo vendido: ").append(money(db, d.cost)).append("\n");
        sb.append("Ganancia bruta: ").append(money(db, d.gross)).append("\n\n");
        sb.append("VENTAS POR VENDEDOR\n");
        if (d.sellers.isEmpty()) {
            sb.append("Sin ventas\n");
        } else {
            for (Map.Entry<String, double[]> e : d.sellers.entrySet()) {
                sb.append("· ").append(e.getKey()).append(": ").append(Ui.qty(e.getValue()[0]))
                        .append(" ventas, ").append(money(db, e.getValue()[1])).append("\n");
            }
        }
        sb.append("\nFORMAS DE PAGO\n");
        if (d.payments.isEmpty()) {
            sb.append("Sin pagos\n");
        } else {
            for (Map.Entry<String, Double> e : d.payments.entrySet()) {
                sb.append("· ").append(Db.paymentLabel(e.getKey())).append(": ")
                        .append(money(db, e.getValue())).append("\n");
            }
        }
        sb.append("\nPRODUCTOS VENDIDOS\n");
        if (d.products.isEmpty()) {
            sb.append("Sin productos vendidos\n");
        } else {
            for (Db.ProductStat p : d.products) {
                sb.append("· ").append(p.name).append(": ").append(Ui.qty(p.qty))
                        .append(" · total ").append(money(db, p.total))
                        .append(" · costo ").append(money(db, p.cost))
                        .append(" · ganancia ").append(money(db, p.profit)).append("\n");
            }
        }
        List<Db.CashExpense> expenses = db.expensesForDate(date);
        sb.append("\nGASTOS (").append(expenses.size()).append("): total ").append(money(db, d.expenses)).append("\n");
        for (Db.CashExpense e : expenses) {
            sb.append("· ").append(e.concept).append(": ").append(money(db, e.amount)).append("\n");
        }
        sb.append("\nCAJA Y CUADRE\n");
        Db.CashSession open = db.openSession();
        if (open != null && date.equals(open.date)) {
            sb.append("· Apertura: ").append(money(db, open.openingAmount))
                    .append(" · ").append(open.openedBy).append("\n");
        }
        List<Db.CashSession> closes = db.closedCashSessionsBetween(date, date);
        if (closes.isEmpty() && (open == null || !date.equals(open.date))) {
            sb.append("· Sin movimientos de caja este día\n");
        }
        for (Db.CashSession s : closes) {
            sb.append("· Cierre: esperado ").append(money(db, s.expectedAmount))
                    .append(" · contado ").append(money(db, s.countedAmount))
                    .append(" · diferencia ").append(money(db, s.difference)).append("\n");
        }
        double[] moves = db.cashMovesTotals(date, date);
        if (moves[0] > 0.0d || moves[1] > 0.0d) {
            sb.append("· Entradas de efectivo: ").append(money(db, moves[0]))
                    .append(" · Salidas: ").append(money(db, moves[1])).append("\n");
        }
        List<Db.Product> low = db.products("", true);
        int zero = 0;
        StringBuilder lowNames = new StringBuilder();
        StringBuilder zeroNames = new StringBuilder();
        for (Db.Product p : low) {
            if (p.stock <= 0.0d) {
                zero++;
                if (zeroNames.length() > 0) zeroNames.append(", ");
                if (zeroNames.length() < 120) zeroNames.append(p.name);
            } else {
                if (lowNames.length() > 0) lowNames.append(", ");
                if (lowNames.length() < 120) lowNames.append(p.name);
            }
        }
        sb.append("\nINVENTARIO\n");
        sb.append("Agotados: ").append(zero).append(zeroNames.length() > 0 ? " (" + zeroNames + ")" : "").append("\n");
        sb.append("Bajos: ").append(low.size() - zero).append(lowNames.length() > 0 ? " (" + lowNames + ")" : "").append("\n");
        sb.append("\nBALANCE\n");
        sb.append("Ganancia neta estimada: ").append(money(db, d.net));
        return sb.toString();
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static String htmlShell(String title, String body) {
        String icon = "data:image/png;base64," + AppIconBase64.VALUE;
        return "<!DOCTYPE html><html><head><meta charset=\"utf-8\"><title>" + esc(title) + "</title>"
                + "<style>"
                + "@page{margin:16mm 14mm 18mm 14mm;@bottom-center{content:\"Página \" counter(page) \" de \" counter(pages);font-size:9px;color:#555}}"
                + "body{font-family:Roboto,Arial,sans-serif;color:#111;padding:0;font-size:12px;margin:0}"
                + ".doc-header{display:flex;align-items:center;gap:10px;border-bottom:2px solid #a855f7;padding:8px 0;margin-bottom:12px}"
                + ".doc-header img{width:32px;height:32px;border-radius:6px}"
                + ".doc-header .app{font-size:11px;color:#a855f7;font-weight:600}"
                + ".doc-header .title{font-size:16px;font-weight:700;color:#111}"
                + "h1{font-size:18px;margin:0 0 2px}h2{font-size:14px;margin:16px 0 6px;border-bottom:1px solid #ccc;padding-bottom:3px}"
                + ".muted{color:#555;font-size:11px;margin-bottom:10px}"
                + "table{width:100%;border-collapse:collapse;margin-top:4px}"
                + "th,td{border:1px solid #ccc;padding:4px 6px;text-align:left;font-size:11px}"
                + "th{background:#f0f0f0}.num{text-align:right}"
                + ".kpi{display:inline-block;border:1px solid #ccc;border-radius:6px;padding:6px 10px;margin:3px 4px 3px 0;min-width:110px}"
                + ".kpi small{display:block;color:#555;font-size:10px}.kpi b{font-size:14px}"
                + ".neg{color:#b91c1c}.row{display:flex;justify-content:space-between;border-bottom:1px dotted #ddd;padding:3px 0}"
                + ".doc-footer{position:fixed;bottom:0;left:0;right:0;text-align:center;font-size:9px;color:#555;border-top:1px solid #ddd;padding-top:4px}"
                + "</style></head><body>"
                + "<div class=\"doc-header\"><img src=\"" + icon + "\" alt=\"UnInvent\"><div><div class=\"app\">UnInvent</div><div class=\"title\">" + esc(title) + "</div></div></div>"
                + body
                + "<div class=\"doc-footer\">UnInvent · Documento generado automáticamente</div>"
                + "</body></html>";
    }

    public static String dailyReportHtml(Db db, String date) {
        DayData d = dayData(db, date);
        StringBuilder b = new StringBuilder();
        b.append("<div class=\"muted\" style=\"font-size:12px;font-weight:600;color:#333;margin-bottom:6px\">").append(esc(businessName(db))).append("</div>");
        b.append("<div class=\"muted\">Informe diario — ").append(esc(date)).append("</div>");
        b.append("<div>");
        b.append(kpiHtml("Ventas", money(db, d.sales), false));
        b.append(kpiHtml("Gastos", money(db, d.expenses), false));
        b.append(kpiHtml("Ganancia bruta", money(db, d.gross), false));
        b.append(kpiHtml("Ganancia neta", money(db, d.net), d.net < 0));
        b.append("</div>");
        b.append("<h2>Ventas por vendedor</h2>");
        if (d.sellers.isEmpty()) {
            b.append("<p>Sin ventas.</p>");
        } else {
            b.append("<table><tr><th>Vendedor</th><th class=\"num\">Ventas</th><th class=\"num\">Total</th></tr>");
            for (Map.Entry<String, double[]> e : d.sellers.entrySet()) {
                b.append("<tr><td>").append(esc(e.getKey())).append("</td><td class=\"num\">")
                        .append(Ui.qty(e.getValue()[0])).append("</td><td class=\"num\">")
                        .append(esc(money(db, e.getValue()[1]))).append("</td></tr>");
            }
            b.append("</table>");
        }
        b.append("<h2>Formas de pago</h2>");
        if (d.payments.isEmpty()) {
            b.append("<p>Sin pagos.</p>");
        } else {
            b.append("<table><tr><th>Forma de pago</th><th class=\"num\">Total</th></tr>");
            for (Map.Entry<String, Double> e : d.payments.entrySet()) {
                b.append("<tr><td>").append(esc(Db.paymentLabel(e.getKey()))).append("</td><td class=\"num\">")
                        .append(esc(money(db, e.getValue()))).append("</td></tr>");
            }
            b.append("</table>");
        }
        b.append("<h2>Productos vendidos</h2>");
        if (d.products.isEmpty()) {
            b.append("<p>Sin productos vendidos.</p>");
        } else {
            b.append("<table><tr><th>Producto</th><th class=\"num\">Cant.</th><th class=\"num\">Total</th><th class=\"num\">Costo</th><th class=\"num\">Ganancia</th></tr>");
            for (Db.ProductStat p : d.products) {
                b.append("<tr><td>").append(esc(p.name)).append("</td><td class=\"num\">").append(Ui.qty(p.qty))
                        .append("</td><td class=\"num\">").append(esc(money(db, p.total)))
                        .append("</td><td class=\"num\">").append(esc(money(db, p.cost)))
                        .append("</td><td class=\"num\">").append(esc(money(db, p.profit))).append("</td></tr>");
            }
            b.append("</table>");
        }
        List<Db.CashExpense> expenses = db.expensesForDate(date);
        b.append("<h2>Gastos (").append(expenses.size()).append(")</h2>");
        b.append("<p>Total de gastos: <b>").append(esc(money(db, d.expenses))).append("</b></p>");
        for (Db.CashExpense e : expenses) {
            b.append("<div class=\"row\"><span>").append(esc(e.concept)).append("</span><b>")
                    .append(esc(money(db, e.amount))).append("</b></div>");
        }
        b.append("<h2>Caja y cuadre</h2>");
        Db.CashSession open = db.openSession();
        if (open != null && date.equals(open.date)) {
            b.append("<div class=\"row\"><span>Apertura (").append(esc(open.openedBy)).append(")</span><b>")
                    .append(esc(money(db, open.openingAmount))).append("</b></div>");
        }
        for (Db.CashSession s : db.closedCashSessionsBetween(date, date)) {
            b.append("<div class=\"row\"><span>Cierre — esperado ").append(esc(money(db, s.expectedAmount)))
                    .append(" · contado ").append(esc(money(db, s.countedAmount))).append("</span><b>")
                    .append(esc(money(db, s.difference))).append("</b></div>");
        }
        List<Db.Product> low = db.products("", true);
        int zero = 0;
        for (Db.Product p : low) {
            if (p.stock <= 0.0d) zero++;
        }
        b.append("<h2>Inventario</h2>");
        b.append("<p>Agotados: <b>").append(zero).append("</b> · Bajos: <b>").append(low.size() - zero).append("</b></p>");
        b.append("<h2>Balance</h2>");
        b.append("<p>Total vendido ").append(esc(money(db, d.sales))).append(" − costo ")
                .append(esc(money(db, d.cost))).append(" − gastos ").append(esc(money(db, d.expenses)))
                .append(" = <b>").append(esc(money(db, d.net))).append("</b></p>");
        return htmlShell("Informe diario " + date, b.toString());
    }

    private static String kpiHtml(String label, String value, boolean negative) {
        return "<div class=\"kpi\"><small>" + esc(label) + "</small><b" + (negative ? " class=\"neg\"" : "")
                + ">" + esc(value) + "</b></div>";
    }

    public static String dailyReportCsv(Db db, String date) {
        DayData d = dayData(db, date);
        StringBuilder sb = new StringBuilder();
        sb.append("Informe diario,").append(csv(date)).append("\n");
        sb.append("Negocio,").append(csv(businessName(db))).append("\n\n");
        sb.append("Resumen\n");
        sb.append("Ventas,Total vendido,Costo vendido,Ganancia bruta,Gastos,Ganancia neta,Efectivo,Transferencias\n");
        sb.append(d.salesCount).append(",").append(Ui.csvNum(d.sales)).append(",").append(Ui.csvNum(d.cost))
                .append(",").append(Ui.csvNum(d.gross)).append(",").append(Ui.csvNum(d.expenses))
                .append(",").append(Ui.csvNum(d.net)).append(",").append(Ui.csvNum(d.cash))
                .append(",").append(Ui.csvNum(d.transfers)).append("\n\n");
        sb.append("Ventas por vendedor\nVendedor,Ventas,Total\n");
        for (Map.Entry<String, double[]> e : d.sellers.entrySet()) {
            sb.append(csv(e.getKey())).append(",").append(Ui.csvNum(e.getValue()[0])).append(",")
                    .append(Ui.csvNum(e.getValue()[1])).append("\n");
        }
        sb.append("\nFormas de pago\nForma de pago,Total\n");
        for (Map.Entry<String, Double> e : d.payments.entrySet()) {
            sb.append(csv(Db.paymentLabel(e.getKey()))).append(",").append(Ui.csvNum(e.getValue())).append("\n");
        }
        sb.append("\nProductos vendidos\nProducto,Cantidad,Total,Costo,Ganancia\n");
        for (Db.ProductStat p : d.products) {
            sb.append(csv(p.name)).append(",").append(Ui.csvNum(p.qty)).append(",").append(Ui.csvNum(p.total))
                    .append(",").append(Ui.csvNum(p.cost)).append(",").append(Ui.csvNum(p.profit)).append("\n");
        }
        sb.append("\nGastos\nConcepto,Monto\n");
        for (Db.CashExpense e : db.expensesForDate(date)) {
            sb.append(csv(e.concept)).append(",").append(Ui.csvNum(e.amount)).append("\n");
        }
        sb.append("\nCaja\nConcepto,Valor\n");
        Db.CashSession open = db.openSession();
        if (open != null && date.equals(open.date)) {
            sb.append("Apertura,").append(Ui.csvNum(open.openingAmount)).append("\n");
        }
        for (Db.CashSession s : db.closedCashSessionsBetween(date, date)) {
            sb.append("Cierre esperado,").append(Ui.csvNum(s.expectedAmount)).append("\n");
            sb.append("Cierre contado,").append(Ui.csvNum(s.countedAmount)).append("\n");
            sb.append("Diferencia,").append(Ui.csvNum(s.difference)).append("\n");
        }
        return sb.toString();
    }

    public static String closureText(Db db, String etiqueta, String tipo, String estado, String responsable, String obs, ClosureData d) {
        StringBuilder sb = new StringBuilder();
        sb.append("🏪 ").append(businessName(db)).append("\n");
        sb.append("🧾 CIERRE CONTABLE — ").append(etiqueta).append("\n");
        sb.append("Tipo: ").append(tipoLabel(tipo)).append(" · ").append(estado).append("\n\n");
        sb.append("Ventas: ").append(money(db, d.sales)).append(" (").append(d.salesCount).append(" ventas)\n");
        sb.append("Costo de ventas: ").append(money(db, d.cost)).append("\n");
        sb.append("Ganancia bruta: ").append(money(db, d.gross)).append("\n");
        sb.append("Gastos: ").append(money(db, d.expenses)).append("\n");
        sb.append("Ganancia neta estimada: ").append(money(db, d.net)).append("\n");
        if (d.prevLabel != null && !d.prevLabel.isEmpty()) {
            sb.append("Frente a ").append(d.prevLabel).append(": ventas ")
                    .append(pctText(d.salesPct)).append(" · neta ").append(pctText(d.netPct)).append("\n");
        }
        sb.append("\nGASTOS POR CATEGORÍA:\n");
        if (d.expensesByCat.isEmpty()) {
            sb.append("Sin gastos\n");
        } else {
            for (Map.Entry<String, Double> e : d.expensesByCat.entrySet()) {
                sb.append("· ").append(e.getKey()).append(": ").append(money(db, e.getValue())).append("\n");
            }
        }
        sb.append("\nCAJA:\n");
        sb.append("· Cierres: ").append(d.cash.closes).append(" · esperado ").append(money(db, d.cash.expected))
                .append(" · contado ").append(money(db, d.cash.counted))
                .append(" · diferencia ").append(money(db, d.cash.difference)).append("\n");
        sb.append("· Entradas: ").append(money(db, d.cash.movesIn)).append(" · salidas: ")
                .append(money(db, d.cash.movesOut)).append("\n");
        if (d.cash.openNow) {
            sb.append("· Caja abierta sin cerrar: ").append(money(db, d.cash.opening)).append("\n");
        }
        sb.append("\nINVENTARIO:\n");
        sb.append("· Valor a costo: ").append(money(db, d.inventoryValue))
                .append(" · agotados: ").append(d.zeroStock).append(" · bajos: ").append(d.lowStock).append("\n");
        if (!d.alerts.isEmpty()) {
            sb.append("\nALERTAS:\n");
            for (AlertItem a : d.alerts) {
                sb.append("· ").append(a.text).append("\n");
            }
        }
        if (responsable != null && !responsable.trim().isEmpty()) {
            sb.append("\nResponsable: ").append(responsable.trim()).append("\n");
        }
        if (obs != null && !obs.trim().isEmpty()) {
            sb.append("Observaciones: ").append(obs.trim()).append("\n");
        }
        return sb.toString();
    }

    private static String pctText(Double pct) {
        if (pct == null) return "—";
        return (pct.doubleValue() > 0 ? "+" : "") + Ui.qty(pct.doubleValue()) + "%";
    }

    public static String closureHtml(Db db, String etiqueta, String tipo, String estado, String responsable,
                                     String fechaCierreTxt, String obs, ClosureData d) {
        StringBuilder b = new StringBuilder();
        b.append("<div class=\"muted\" style=\"font-size:12px;font-weight:600;color:#333;margin-bottom:6px\">").append(esc(businessName(db))).append("</div>");
        b.append("<div class=\"muted\">Cierre contable — ").append(esc(etiqueta)).append("<br>")
                .append(esc(tipoLabel(tipo))).append(" · ").append(esc(estado));
        if (fechaCierreTxt != null && !fechaCierreTxt.isEmpty()) {
            b.append(" · ").append(esc(fechaCierreTxt));
        }
        if (responsable != null && !responsable.trim().isEmpty()) {
            b.append(" · ").append(esc(responsable));
        }
        b.append("</div><div>");
        b.append(kpiHtml("Ventas", money(db, d.sales), false));
        b.append(kpiHtml("Costo de ventas", money(db, d.cost), false));
        b.append(kpiHtml("Ganancia bruta", money(db, d.gross), false));
        b.append(kpiHtml("Gastos", money(db, d.expenses), false));
        b.append(kpiHtml("Ganancia neta estimada", money(db, d.net), d.net < 0));
        b.append("</div>");
        if (d.prevLabel != null && !d.prevLabel.isEmpty()) {
            b.append("<p>Frente a ").append(esc(d.prevLabel)).append(": ventas ").append(esc(pctText(d.salesPct)))
                    .append(" · neta ").append(esc(pctText(d.netPct))).append("</p>");
        }
        b.append("<h2>Gastos por categoría</h2>");
        if (d.expensesByCat.isEmpty()) {
            b.append("<p>Sin gastos.</p>");
        } else {
            b.append("<table><tr><th>Categoría</th><th class=\"num\">Total</th></tr>");
            for (Map.Entry<String, Double> e : d.expensesByCat.entrySet()) {
                b.append("<tr><td>").append(esc(e.getKey())).append("</td><td class=\"num\">")
                        .append(esc(money(db, e.getValue()))).append("</td></tr>");
            }
            b.append("</table>");
        }
        b.append("<h2>Ventas por vendedor</h2>");
        if (d.bySeller.isEmpty()) {
            b.append("<p>Sin ventas.</p>");
        } else {
            b.append("<table><tr><th>Vendedor</th><th class=\"num\">Ventas</th><th class=\"num\">Total</th></tr>");
            for (Map.Entry<String, double[]> e : d.bySeller.entrySet()) {
                b.append("<tr><td>").append(esc(e.getKey())).append("</td><td class=\"num\">")
                        .append(Ui.qty(e.getValue()[0])).append("</td><td class=\"num\">")
                        .append(esc(money(db, e.getValue()[1]))).append("</td></tr>");
            }
            b.append("</table>");
        }
        b.append("<h2>Formas de pago</h2>");
        if (d.byPayment.isEmpty()) {
            b.append("<p>Sin pagos.</p>");
        } else {
            b.append("<table><tr><th>Forma de pago</th><th class=\"num\">Total</th></tr>");
            for (Map.Entry<String, Double> e : d.byPayment.entrySet()) {
                b.append("<tr><td>").append(esc(Db.paymentLabel(e.getKey()))).append("</td><td class=\"num\">")
                        .append(esc(money(db, e.getValue()))).append("</td></tr>");
            }
            b.append("</table>");
        }
        b.append("<h2>Caja</h2>");
        b.append("<table><tr><th>Concepto</th><th class=\"num\">Valor</th></tr>");
        b.append("<tr><td>Cierres de caja</td><td class=\"num\">").append(d.cash.closes).append("</td></tr>");
        b.append("<tr><td>Efectivo esperado</td><td class=\"num\">").append(esc(money(db, d.cash.expected))).append("</td></tr>");
        b.append("<tr><td>Efectivo contado</td><td class=\"num\">").append(esc(money(db, d.cash.counted))).append("</td></tr>");
        b.append("<tr><td>Diferencia</td><td class=\"num\">").append(esc(money(db, d.cash.difference))).append("</td></tr>");
        b.append("<tr><td>Entradas de efectivo</td><td class=\"num\">").append(esc(money(db, d.cash.movesIn))).append("</td></tr>");
        b.append("<tr><td>Salidas de efectivo</td><td class=\"num\">").append(esc(money(db, d.cash.movesOut))).append("</td></tr>");
        if (d.cash.openNow) {
            b.append("<tr><td>Caja abierta sin cerrar</td><td class=\"num\">").append(esc(money(db, d.cash.opening))).append("</td></tr>");
        }
        b.append("</table>");
        b.append("<h2>Inventario</h2>");
        b.append("<p>Valor a costo: <b>").append(esc(money(db, d.inventoryValue))).append("</b> · Agotados: <b>")
                .append(d.zeroStock).append("</b> · Bajos: <b>").append(d.lowStock).append("</b></p>");
        if (!d.series.isEmpty()) {
            b.append("<h2>Ventas y gastos por subperíodo</h2>");
            b.append("<table><tr><th>Subperíodo</th><th class=\"num\">Ventas</th><th class=\"num\">Gastos</th><th class=\"num\">Neta</th></tr>");
            for (SeriesPoint p : d.series) {
                b.append("<tr><td>").append(esc(p.label)).append("</td><td class=\"num\">")
                        .append(esc(money(db, p.sales))).append("</td><td class=\"num\">")
                        .append(esc(money(db, p.expenses))).append("</td><td class=\"num\">")
                        .append(esc(money(db, p.net))).append("</td></tr>");
            }
            b.append("</table>");
        }
        if (!d.alerts.isEmpty()) {
            b.append("<h2>Alertas</h2>");
            for (AlertItem a : d.alerts) {
                b.append("<p class=\"").append("rojo".equals(a.level) ? "neg" : "").append("\">")
                        .append(esc(a.text)).append("</p>");
            }
        }
        if (obs != null && !obs.trim().isEmpty()) {
            b.append("<h2>Observaciones</h2><p>").append(esc(obs.trim())).append("</p>");
        }
        return htmlShell("Cierre " + etiqueta, b.toString());
    }

    public static String closureCsv(Db db, String etiquetaS, String tipo, String estado, String responsable,
                                    String fechaCierreTxt, String obs, ClosureData d) {
        StringBuilder sb = new StringBuilder();
        sb.append("Cierre contable,").append(csv(etiquetaS)).append("\n");
        sb.append("Negocio,").append(csv(businessName(db))).append("\n");
        sb.append("Tipo,").append(csv(tipoLabel(tipo))).append("\n");
        sb.append("Estado,").append(csv(estado)).append("\n");
        sb.append("Responsable,").append(csv(responsable)).append("\n");
        sb.append("Fecha de cierre,").append(csv(fechaCierreTxt)).append("\n");
        sb.append("Observaciones,").append(csv(obs)).append("\n\n");
        sb.append("Resumen\nConcepto,Valor\n");
        sb.append("Ventas,").append(Ui.csvNum(d.sales)).append("\n");
        sb.append("Numero de ventas,").append(d.salesCount).append("\n");
        sb.append("Costo de ventas,").append(Ui.csvNum(d.cost)).append("\n");
        sb.append("Ganancia bruta,").append(Ui.csvNum(d.gross)).append("\n");
        sb.append("Gastos,").append(Ui.csvNum(d.expenses)).append("\n");
        sb.append("Ganancia neta estimada,").append(Ui.csvNum(d.net)).append("\n");
        sb.append("Ventas del periodo anterior,").append(Ui.csvNum(d.prevSales)).append("\n");
        sb.append("Neta del periodo anterior,").append(Ui.csvNum(d.prevNet)).append("\n\n");
        sb.append("Gastos por categoria\nCategoria,Total\n");
        for (Map.Entry<String, Double> e : d.expensesByCat.entrySet()) {
            sb.append(csv(e.getKey())).append(",").append(Ui.csvNum(e.getValue())).append("\n");
        }
        sb.append("\nVentas por vendedor\nVendedor,Ventas,Total\n");
        for (Map.Entry<String, double[]> e : d.bySeller.entrySet()) {
            sb.append(csv(e.getKey())).append(",").append(Ui.csvNum(e.getValue()[0])).append(",")
                    .append(Ui.csvNum(e.getValue()[1])).append("\n");
        }
        sb.append("\nFormas de pago\nForma de pago,Total\n");
        for (Map.Entry<String, Double> e : d.byPayment.entrySet()) {
            sb.append(csv(Db.paymentLabel(e.getKey()))).append(",").append(Ui.csvNum(e.getValue())).append("\n");
        }
        sb.append("\nCaja\nConcepto,Valor\n");
        sb.append("Cierres,").append(d.cash.closes).append("\n");
        sb.append("Esperado,").append(Ui.csvNum(d.cash.expected)).append("\n");
        sb.append("Contado,").append(Ui.csvNum(d.cash.counted)).append("\n");
        sb.append("Diferencia,").append(Ui.csvNum(d.cash.difference)).append("\n");
        sb.append("Entradas,").append(Ui.csvNum(d.cash.movesIn)).append("\n");
        sb.append("Salidas,").append(Ui.csvNum(d.cash.movesOut)).append("\n\n");
        sb.append("Inventario\nAgotados,").append(d.zeroStock).append("\nBajos,").append(d.lowStock)
                .append("\nValor a costo,").append(Ui.csvNum(d.inventoryValue)).append("\n\n");
        sb.append("Subperiodos\nSubperiodo,Ventas,Gastos,Neta\n");
        for (SeriesPoint p : d.series) {
            sb.append(csv(p.label)).append(",").append(Ui.csvNum(p.sales)).append(",")
                    .append(Ui.csvNum(p.expenses)).append(",").append(Ui.csvNum(p.net)).append("\n");
        }
        sb.append("\nAlertas\nAlerta\n");
        for (AlertItem a : d.alerts) {
            sb.append(csv(a.text)).append("\n");
        }
        return sb.toString();
    }

    private static String csv(String s) {
        if (s == null) return "";
        String v = s.replace("\"", "\"\"");
        if (v.contains(",") || v.contains("\"") || v.contains("\n")) {
            return "\"" + v + "\"";
        }
        return v;
    }

    /**
     * Nivel de existencia para los listados de precios:
     * 1 = agotado (rojo), 2 = en el mínimo (verde), 0 = normal.
     */
    public static int stockLevel(Db db, Db.Product p) {
        if (p == null) {
            return 0;
        }
        if (p.stock <= 0.0d) {
            return 1;
        }
        double min = p.minStock > 0.0d ? p.minStock : db.defaultMinStock();
        if (min > 0.0d && p.stock <= min) {
            return 2;
        }
        return 0;
    }

    public static String priceListHtml(Db db, Context context) {
        List<Db.Product> products = db.products("", false);
        double totalStock = 0.0d;
        double totalPrice = 0.0d;
        for (Db.Product p : products) {
            totalStock += p.stock;
            totalPrice += p.price;
        }
        totalStock = Db.round2(totalStock);
        totalPrice = Db.round2(totalPrice);
        final int rowsPerPage = 34;
        int totalPages = Math.max(1, (products.size() + rowsPerPage - 1) / rowsPerPage);
        String exportedAt = new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.US).format(new Date());
        UserStore.User exporter = context == null ? null : UserStore.currentUser(context);
        String exporterName = (exporter == null || exporter.name == null || exporter.name.trim().isEmpty())
                ? "Usuario no identificado" : exporter.name.trim();
        String exporterRole = exporter == null ? "Sin rol" : exporter.role();
        String icon = "data:image/png;base64," + AppIconBase64.VALUE;
        StringBuilder b = new StringBuilder();
        b.append("<!DOCTYPE html><html><head><meta charset=\"utf-8\"><title>Listado de precios</title><style>");
        b.append("@page{size:8.5in 11in;margin:0}");
        b.append("body{font-family:Roboto,Arial,sans-serif;color:#111;font-size:10px;margin:0;padding:0}");
        b.append(".page{width:215.9mm;height:279.4mm;padding:14mm 14mm 16mm 14mm;position:relative;overflow:hidden;page-break-after:always;break-after:page;box-sizing:border-box;background:#fff}");
        b.append(".page:last-child{page-break-after:auto}");
        b.append(".doc-header{display:flex;align-items:center;gap:10px;border-bottom:2px solid #a855f7;padding:0 0 6px;margin-bottom:8px}");
        b.append(".doc-header img{width:30px;height:30px;border-radius:6px}");
        b.append(".doc-header .doc-title{flex:1;min-width:0}");
        b.append(".doc-header .app{font-size:10px;color:#a855f7;font-weight:600}");
        b.append(".doc-header .title{font-size:16px;font-weight:700;color:#111;line-height:1.15}");
        b.append(".doc-header .biz{font-size:9px;color:#555;margin-top:1px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap}");
        b.append(".doc-header .doc-meta{text-align:right;font-size:8.5px;color:#444;line-height:12px;white-space:nowrap}");
        b.append("table{width:100%;border-collapse:collapse;table-layout:fixed}");
        b.append("th,td{border:1px solid #ccc;padding:4px 6px;text-align:left;font-size:10px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;line-height:13px}");
        b.append("th{background:#f0f0f0}.num{text-align:right}");
        b.append("tr.total td{font-weight:700;background:#f7f7f7}");
        b.append(".page-footer{position:absolute;left:14mm;right:14mm;bottom:7mm;border-top:1px solid #ddd;padding-top:4px;display:flex;justify-content:space-between;font-size:9px;color:#555}");
        b.append("</style></head><body>");
        for (int page = 0; page < totalPages; page++) {
            int from = page * rowsPerPage;
            int to = Math.min(products.size(), from + rowsPerPage);
            b.append("<div class=\"page\">");
            b.append("<div class=\"doc-header\"><img src=\"").append(icon)
                    .append("\" alt=\"UnInvent\"><div class=\"doc-title\"><div class=\"app\">UnInvent</div><div class=\"title\">Listado de precios</div><div class=\"biz\">")
                    .append(esc(businessName(db)))
                    .append("</div></div><div class=\"doc-meta\"><div><b>Fecha y hora:</b> ").append(esc(exportedAt))
                    .append("</div><div><b>Usuario:</b> ").append(esc(exporterName))
                    .append("</div><div><b>Rol:</b> ").append(esc(exporterRole)).append("</div></div></div>");
            b.append("<table><colgroup><col style=\"width:48%\"><col style=\"width:22%\"><col style=\"width:12%\"><col style=\"width:18%\"></colgroup>");
            b.append("<thead><tr><th>Producto</th><th>Código</th><th class=\"num\">Existencia</th><th class=\"num\">Precio</th></tr></thead><tbody>");
            if (products.isEmpty()) {
                b.append("<tr><td colspan=\"4\" style=\"text-align:center;color:#555\">No hay productos.</td></tr>");
            } else {
                for (int i = from; i < to; i++) {
                    Db.Product p = products.get(i);
                    int level = stockLevel(db, p);
                    String stockStyle = level == 1
                            ? " style=\"color:#dc2626;font-weight:700\""
                            : (level == 2 ? " style=\"color:#15803d;font-weight:700\"" : "");
                    b.append("<tr><td>").append(esc(p.name)).append("</td><td>").append(esc(p.barcode == null ? "" : p.barcode))
                            .append("</td><td class=\"num\"").append(stockStyle).append(">").append(Ui.qty(p.stock))
                            .append("</td><td class=\"num\"><b>").append(esc(money(db, p.price))).append("</b></td></tr>");
                }
            }
            if (page == totalPages - 1) {
                b.append("<tr class=\"total\"><td colspan=\"2\">Total general</td><td class=\"num\">")
                        .append(esc(Ui.qty(totalStock))).append("</td><td class=\"num\">")
                        .append(esc(money(db, totalPrice))).append("</td></tr>");
            }
            b.append("</tbody></table>");
            b.append("<div class=\"page-footer\"><span>UnInvent · Documento generado automáticamente</span><span>Página ")
                    .append(page + 1).append(" de ").append(totalPages).append("</span></div>");
            b.append("</div>");
        }
        b.append("</body></html>");
        return b.toString();
    }

    public static String priceListCsv(Db db) {
        StringBuilder b = new StringBuilder();
        double totalStock = 0.0d;
        double totalPrice = 0.0d;
        b.append("Producto,Código,Existencia,Precio\n");
        for (Db.Product p : db.products("", false)) {
            totalStock += p.stock;
            totalPrice += p.price;
            b.append(csv(p.name)).append(",").append(csv(p.barcode == null ? "" : p.barcode))
                    .append(",").append(Ui.csvNum(p.stock))
                    .append(",").append(Ui.csvNum(p.price)).append("\n");
        }
        b.append("Total general,,").append(Ui.csvNum(Db.round2(totalStock))).append(",")
                .append(Ui.csvNum(Db.round2(totalPrice))).append("\n");
        return b.toString();
    }

    public static String priceListText(Db db) {
        StringBuilder b = new StringBuilder();
        b.append(businessName(db)).append(" - Listado de precios\n\n");
        double totalStock = 0.0d;
        double totalPrice = 0.0d;
        for (Db.Product p : db.products("", false)) {
            totalStock += p.stock;
            totalPrice += p.price;
            b.append(p.name);
            if (p.barcode != null && !p.barcode.trim().isEmpty()) {
                b.append(" (" + p.barcode.trim() + ")");
            }
            b.append(" - Existencia: ").append(Ui.qty(p.stock));
            b.append(" - ").append(money(db, p.price)).append("\n");
        }
        b.append("\nTotal existencia: ").append(Ui.qty(Db.round2(totalStock))).append("\n");
        b.append("Total precio: ").append(money(db, Db.round2(totalPrice))).append("\n");
        return b.toString();
    }
}
