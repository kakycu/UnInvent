package com.unicorniosoftware.uniinvent;

import android.content.Context;
import android.net.Uri;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public final class CsvImport {
    private static boolean productsHaveBarcode = false;
    private static int salesUserColumn = -1;
    private static int salesPaymentColumn = -1;
    private static int salesReferenceColumn = -1;
    private static final Pattern SINGLE = Pattern.compile("-?\\d+(?:\\.\\d+)?");
    private static final Pattern GROUPED = Pattern.compile("-?\\d{1,3}(?:,\\d{3})+(?:\\.\\d+)?");

    public static class Result {
        public int categories;
        public int customers;
        public int debts;
        public int products;
        public int sales;
        public int skipped;
    }

    private CsvImport() {
    }

    public static Result importFrom(Context context, Uri uri, boolean z) throws Exception {
        InputStream inputStreamOpenInputStream = context.getContentResolver().openInputStream(uri);
        if (inputStreamOpenInputStream == null) {
            throw new Exception("No se pudo abrir el archivo.");
        }
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStreamOpenInputStream, "UTF-8"));
        try {
            List<String[]> list = Csv.parse(bufferedReader);
            bufferedReader.close();
            ArrayList arrayList = new ArrayList();
            ArrayList arrayList2 = new ArrayList();
            ArrayList arrayList3 = new ArrayList();
            ArrayList arrayList4 = new ArrayList();
            LinkedHashMap linkedHashMap = new LinkedHashMap();
            Result result = new Result();
            char c = 0;
            for (String[] strArr : list) {
                if (strArr.length != 0) {
                    if (isProductsHeader(strArr)) {
                        c = 1;
                        productsHaveBarcode = strArr.length >= 3 && (norm(strArr[2]).startsWith("codigo") || norm(strArr[2]).contains("barcode") || norm(strArr[2]).contains("code"));
                    } else if (isSalesHeader(strArr)) {
                        c = 2;
                        salesUserColumn = -1;
                        salesPaymentColumn = -1;
                        salesReferenceColumn = -1;
                        for (int col = 0; col < strArr.length; col++) {
                            String header = norm(strArr[col]);
                            if (header.startsWith("usuario") || header.startsWith("vendedor")) {
                                salesUserColumn = col;
                            } else if (header.equals("forma de pago") || header.equals("formapago")
                                    || header.equals("pago") || header.equals("metodo de pago")
                                    || header.equals("metodopago") || header.equals("tipo de pago")
                                    || header.equals("tipopago")) {
                                salesPaymentColumn = col;
                            } else if (header.startsWith("referencia")) {
                                salesReferenceColumn = col;
                            }
                        }
                    } else if (isCustomersHeader(strArr)) {
                        c = 3;
                    } else if (isDebtsHeader(strArr)) {
                        c = 4;
                    } else if (c == 1) {
                        Db.Product product = product(strArr);
                        if (product == null) {
                            result.skipped++;
                        } else {
                            arrayList.add(product);
                            if (product.category.length() > 0) {
                                String strNorm = norm(product.category);
                                if (!linkedHashMap.containsKey(strNorm)) {
                                    Db.Category category = new Db.Category();
                                    category.name = product.category;
                                    category.cost = product.cost;
                                    category.price = product.price;
                                    linkedHashMap.put(strNorm, category);
                                }
                            }
                        }
                    } else if (c == 2) {
                        Db.Sale sale = sale(strArr);
                        if (sale == null) {
                            result.skipped++;
                        } else {
                            arrayList2.add(sale);
                        }
                    } else if (c == 3) {
                        Db.Customer customer = customer(strArr);
                        if (customer == null) {
                            result.skipped++;
                        } else {
                            arrayList3.add(customer);
                        }
                    } else if (c == 4) {
                        Db.Debt debt = debt(strArr);
                        if (debt == null) {
                            result.skipped++;
                        } else {
                            arrayList4.add(debt);
                        }
                    }
                }
            }
            if (c == 0 || (arrayList.isEmpty() && arrayList2.isEmpty() && arrayList3.isEmpty() && arrayList4.isEmpty())) {
                throw new Exception("El archivo no contiene un respaldo válido de UnInvent.");
            }
            int[] iArrImportData = Db.get(context).importData(arrayList, arrayList2, new ArrayList(linkedHashMap.values()), arrayList3, arrayList4, z);
            result.products = iArrImportData[0];
            result.sales = iArrImportData[1];
            result.categories = iArrImportData[2];
            result.customers = iArrImportData[3];
            result.debts = iArrImportData[4];
            return result;
        } catch (Throwable th) {
            bufferedReader.close();
            throw th;
        }
    }

    private static Db.Customer customer(String[] strArr) {
        if (strArr.length < 1) {
            return null;
        }
        String strTrim = strArr[0].trim();
        if (strTrim.length() == 0) {
            return null;
        }
        Db.Customer customer = new Db.Customer();
        customer.name = strTrim;
        customer.phone = strArr.length > 1 ? strArr[1].trim() : "";
        if (strArr.length >= 5) {
            customer.address = strArr[2].trim();
            customer.whatsapp = strArr[3].trim();
            customer.note = strArr[4].trim();
        } else if (strArr.length == 4) {
            customer.address = strArr[2].trim();
            customer.note = strArr[3].trim();
        } else {
            customer.note = strArr.length > 2 ? strArr[2].trim() : "";
        }
        return customer;
    }

    private static Db.Debt debt(String[] strArr) {
        if (strArr.length < 4) {
            return null;
        }
        String strTrim = strArr[0].trim();
        if (!strTrim.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return null;
        }
        String strTrim2 = strArr[1].trim();
        if (strTrim2.length() == 0) {
            return null;
        }
        double dNumber = number(strArr[2]);
        double dNumber2 = number(strArr[3]);
        if (dNumber <= 0.0d) {
            return null;
        }
        if (dNumber2 < 0.0d) {
            dNumber2 = 0.0d;
        }
        Db.Debt debt = new Db.Debt();
        debt.date = strTrim;
        debt.customerName = strTrim2;
        debt.amount = dNumber;
        debt.paid = dNumber2;
        debt.dueDate = strArr.length > 4 ? strArr[4].trim() : "";
        debt.note = strArr.length > 5 ? strArr[5].trim() : "";
        return debt;
    }

    private static double number(String str) {
        if (str == null) {
            return 0.0d;
        }
        String strReplace = str.trim().replace(" ", "");
        if (strReplace.isEmpty()) {
            return 0.0d;
        }
        try {
            return Double.parseDouble(strReplace);
        } catch (Exception e) {
            return 0.0d;
        }
    }

    private static Db.Product product(String[] strArr) {
        if (strArr.length < 3) {
            return null;
        }
        String strTrim = strArr[0].trim();
        if (strTrim.length() == 0) {
            return null;
        }
        int start = productsHaveBarcode ? 3 : 2;
        double[] dArrNumbers = numbers(strArr, start, 4);
        if (dArrNumbers.length < 4) {
            return null;
        }
        Db.Product product = new Db.Product();
        product.name = strTrim;
        product.category = strArr[1].trim();
        if (productsHaveBarcode && strArr.length > 2) {
            product.barcode = strArr[2].trim();
        }
        product.cost = Math.max(0.0d, dArrNumbers[0]);
        product.price = Math.max(0.0d, dArrNumbers[1]);
        product.stock = dArrNumbers[2];
        product.minStock = Math.max(0.0d, dArrNumbers[3]);
        return product;
    }

    private static Db.Sale sale(String[] strArr) {
        if (strArr.length < 3) {
            return null;
        }
        String time = "";
        String[] values = strArr;
        if (strArr.length >= 8 && isTime(strArr[strArr.length - 1])) {
            time = strArr[strArr.length - 1].trim();
            values = Arrays.copyOf(strArr, strArr.length - 1);
        }
        String strTrim = values[0].trim();
        if (!strTrim.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return null;
        }
        String strTrim2 = values[1].trim();
        if (strTrim2.length() == 0) {
            return null;
        }
        // Las cinco columnas numericas ocupan siempre los indices 2 a 6;
        // columnas adicionales (como Usuario) van despues de Ganancia.
        double[] dArrNumbers = numbers(Arrays.copyOf(values, Math.min(values.length, 7)), 2, 5);
        if (dArrNumbers.length < 5) {
            return null;
        }
        double d = dArrNumbers[0];
        double d2 = dArrNumbers[1];
        double d3 = dArrNumbers[2];
        double d4 = dArrNumbers[3];
        double d5 = dArrNumbers[4];
        if (d <= 0.0d) {
            return null;
        }
        if (d4 == 0.0d) {
            d4 = d * d2;
        }
        if (d5 == 0.0d) {
            d5 = d4 - (d * d3);
        }
        Db.Sale sale = new Db.Sale();
        sale.productName = strTrim2;
        sale.qty = d;
        sale.unitPrice = d2;
        sale.unitCost = d3;
        sale.total = d4;
        sale.profit = d5;
        sale.date = strTrim;
        if (salesUserColumn >= 0 && salesUserColumn < values.length) {
            String user = values[salesUserColumn].trim();
            if (user.equalsIgnoreCase("no registrado")) {
                user = "";
            }
            sale.userName = user;
        }
        if (salesPaymentColumn >= 0 && salesPaymentColumn < values.length) {
            String pay = values[salesPaymentColumn].trim();
            sale.payment = pay.isEmpty() ? "efectivo" : Db.normalizePaymentKey(pay);
        }
        if (salesReferenceColumn >= 0 && salesReferenceColumn < values.length) {
            String ref = values[salesReferenceColumn].trim();
            if (ref.length() > 120) {
                ref = ref.substring(0, 120);
            }
            if (!"efectivo".equals(Db.normalizePaymentKey(sale.payment))) {
                sale.paymentReference = ref;
            }
        }
        if (!time.isEmpty()) {
            sale.createdAt = dateTime(strTrim, time);
        }
        return sale;
    }

    private static boolean isTime(String value) {
        return value != null && value.trim().matches("\\d{1,2}:\\d{2}(:\\d{2})?");
    }

    private static long dateTime(String date, String time) {
        if (time == null || time.trim().isEmpty()) {
            return 0L;
        }
        String value = date + " " + time.trim();
        String[] patterns = {"yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm"};
        for (String pattern : patterns) {
            try {
                SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US);
                format.setLenient(false);
                Date parsed = format.parse(value);
                if (parsed != null) {
                    return parsed.getTime();
                }
            } catch (Exception ignored) {
            }
        }
        return 0L;
    }

    private static double[] numbers(String[] strArr, int i, int i2) {
        if (strArr.length - i < i2 || strArr.length - i > 40) {
            return new double[0];
        }
        StringBuilder sb = new StringBuilder();
        for (int i3 = i; i3 < strArr.length; i3++) {
            if (i3 > i) {
                sb.append(',');
            }
            sb.append(strArr[i3]);
        }
        String[] strArrSplit = sb.toString().split(",", -1);
        Choice choice = new Choice();
        search(strArrSplit, 0, i2, new ArrayList(), new ArrayList(), choice);
        int size = choice.values.size();
        double[] dArr = new double[size];
        for (int i4 = 0; i4 < size; i4++) {
            dArr[i4] = choice.values.get(i4).doubleValue();
        }
        return dArr;
    }

    private static class Choice {
        List<Integer> lengths;
        List<Double> values;

        private Choice() {
            this.values = new ArrayList();
        }
    }

    private static void search(String[] strArr, int i, int i2, List<Double> list, List<Integer> list2, Choice choice) {
        int i3;
        if (i2 == 0) {
            if (i == strArr.length && longerFromLeft(list2, choice.lengths)) {
                choice.values = new ArrayList(list);
                choice.lengths = new ArrayList(list2);
                return;
            }
            return;
        }
        if (strArr.length - i < i2) {
            return;
        }
        for (int i4 = i; i4 < strArr.length && (i3 = (i4 - i) + 1) <= 5; i4++) {
            Double dValue = value(tokens(strArr, i, i4), i3);
            if (dValue == null) {
                if (i3 > 1) {
                    return;
                }
            } else {
                list.add(dValue);
                list2.add(Integer.valueOf(i3));
                search(strArr, i4 + 1, i2 - 1, list, list2, choice);
                list2.remove(list2.size() - 1);
                list.remove(list.size() - 1);
            }
        }
    }

    private static boolean longerFromLeft(List<Integer> list, List<Integer> list2) {
        if (list2 == null) {
            return true;
        }
        for (int i = 0; i < list.size() && i < list2.size(); i++) {
            if (!list.get(i).equals(list2.get(i))) {
                return list.get(i).intValue() > list2.get(i).intValue();
            }
        }
        return false;
    }

    private static Double value(String str, int i) {
        try {
            if (i == 1) {
                if (!SINGLE.matcher(str).matches()) {
                    return null;
                }
            } else {
                if (!GROUPED.matcher(str).matches()) {
                    return null;
                }
                String strSubstring = str.startsWith("-") ? str.substring(1) : str;
                if (strSubstring.substring(0, strSubstring.indexOf(44)).startsWith("0")) {
                    return null;
                }
            }
            return Double.valueOf(str.replace(",", ""));
        } catch (Exception e) {
            return null;
        }
    }

    private static String tokens(String[] strArr, int i, int i2) {
        StringBuilder sb = new StringBuilder();
        for (int i3 = i; i3 <= i2; i3++) {
            if (i3 > i) {
                sb.append(',');
            }
            sb.append(strArr[i3]);
        }
        return sb.toString();
    }

    private static boolean isProductsHeader(String[] strArr) {
        return strArr.length >= 2 && norm(strArr[0]).equals("producto") && norm(strArr[1]).startsWith("categoria");
    }

    private static boolean isSalesHeader(String[] strArr) {
        return strArr.length >= 2 && norm(strArr[0]).equals("fecha") && norm(strArr[1]).equals("producto");
    }

    private static boolean isCustomersHeader(String[] strArr) {
        return strArr.length >= 2 && norm(strArr[0]).equals("cliente") && norm(strArr[1]).startsWith("telefono");
    }

    private static boolean isDebtsHeader(String[] strArr) {
        return strArr.length >= 2 && norm(strArr[0]).equals("fecha") && norm(strArr[1]).equals("cliente");
    }

    private static String norm(String str) {
        return Normalizer.normalize(str == null ? "" : str.trim().toLowerCase(Locale.US), Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
    }
}
