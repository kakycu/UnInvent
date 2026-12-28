package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.widget.Toast;

import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class BluetoothPrinter {
    public static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private static final String PREFS = "uniinvent_prefs";
    private static final String KEY_ADDR = "bt_printer_address";
    private static final String KEY_NAME = "bt_printer_name";

    private BluetoothPrinter() {}

    public static String address(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_ADDR, "");
    }

    public static String name(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_NAME, "");
    }

    public static boolean hasPrinter(Context c) {
        String a = address(c);
        return a != null && !a.trim().isEmpty();
    }

    public static void save(Context c, String addr, String name) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(KEY_ADDR, addr == null ? "" : addr)
                .putString(KEY_NAME, name == null ? "" : name)
                .apply();
    }

    public static void clear(Context c) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .remove(KEY_ADDR).remove(KEY_NAME).apply();
    }

    public static BluetoothAdapter adapter() {
        return BluetoothAdapter.getDefaultAdapter();
    }

    public static List<BluetoothDevice> pairedDevices() {
        List<BluetoothDevice> out = new ArrayList<>();
        BluetoothAdapter a = adapter();
        if (a == null) return out;
        Set<BluetoothDevice> bonded = a.getBondedDevices();
        if (bonded != null) out.addAll(bonded);
        return out;
    }


    public interface SearchCallback {
        void onSelected(String address, String name);
        void onCancelled();
    }


    public static void showSearch(Activity activity, SearchCallback cb) {
        if (activity instanceof MainActivity) {
            MainActivity ma = (MainActivity) activity;
            if (ma.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                ma.requestLocation(() -> showSearch(activity, cb));
                return;
            }
        }
        BluetoothAdapter a = adapter();
        if (a == null) {
            Toast.makeText(activity, "Este dispositivo no tiene Bluetooth", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!a.isEnabled()) {
            try { a.enable(); } catch (Exception ignored) {}
        }
        if (!a.isEnabled()) {
            Toast.makeText(activity, "Enciende el Bluetooth y vuelve a intentar", Toast.LENGTH_SHORT).show();
            if (cb != null) cb.onCancelled();
            return;
        }

        final List<BluetoothDevice> devices = new ArrayList<>(pairedDevices());
        final List<String> labels = new ArrayList<>();
        for (BluetoothDevice d : devices) {
            labels.add((d.getName() == null ? "Sin nombre" : d.getName()) + "  [" + d.getAddress() + "]");
        }

        android.widget.LinearLayout container = new android.widget.LinearLayout(activity);
        container.setOrientation(android.widget.LinearLayout.VERTICAL);
        android.widget.TextView hint = new android.widget.TextView(activity);
        hint.setText("Con cual Impresora?");
        hint.setPadding(16, 16, 16, 8);
        container.addView(hint);

        android.widget.ListView listView = new android.widget.ListView(activity);
        android.widget.ArrayAdapter<String> adapterArr = new android.widget.ArrayAdapter<>(activity, android.R.layout.simple_list_item_1, labels);
        listView.setAdapter(adapterArr);
        android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(android.widget.LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        container.addView(listView, lp);

        final android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(activity)
                .setTitle("Escojer dispositivo:")
                .setView(container)
                .setNegativeButton("Cancelar", null)
                .create();

        listView.setOnItemClickListener((parent, view, position, id) -> {
            BluetoothDevice d = devices.get(position);
            String n = d.getName() == null ? d.getAddress() : d.getName();
            save(activity, d.getAddress(), n);
            Toast.makeText(activity, "Impresora seleccionada: " + n, Toast.LENGTH_SHORT).show();
            dialog.dismiss();
            if (cb != null) cb.onSelected(d.getAddress(), n);
        });

        final android.content.BroadcastReceiver[] receiverHolder = new android.content.BroadcastReceiver[1];
        dialog.setOnShowListener(d -> {
            // auto scan
            try {
                if (a.isDiscovering()) a.cancelDiscovery();
            } catch (Exception ignored) {}
            devices.clear();
            devices.addAll(pairedDevices());
            labels.clear();
            for (BluetoothDevice dev : devices) {
                labels.add((dev.getName() == null ? "Sin nombre" : dev.getName()) + "  [" + dev.getAddress() + "]");
            }
            adapterArr.notifyDataSetChanged();

            android.content.BroadcastReceiver receiver = new android.content.BroadcastReceiver() {
                @Override
                public void onReceive(Context ctx, android.content.Intent intent) {
                    String action = intent.getAction();
                    if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                        BluetoothDevice dev = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                        if (dev == null) return;
                        boolean exists = false;
                        for (BluetoothDevice e : devices) {
                            if (e.getAddress().equals(dev.getAddress())) { exists = true; break; }
                        }
                        if (!exists) {
                            devices.add(dev);
                            labels.add((dev.getName() == null ? "Sin nombre" : dev.getName()) + "  [" + dev.getAddress() + "]");
                            adapterArr.notifyDataSetChanged();
                        }
                    }
                }
            };
            receiverHolder[0] = receiver;
            android.content.IntentFilter filter = new android.content.IntentFilter(BluetoothDevice.ACTION_FOUND);
            activity.registerReceiver(receiver, filter);
            a.startDiscovery();

            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                try { a.cancelDiscovery(); } catch (Exception ignored) {}
                try { activity.unregisterReceiver(receiverHolder[0]); } catch (Exception ignored) {}
                receiverHolder[0] = null;
            }, 12000);
        });

        dialog.setOnDismissListener(d -> {
            try { a.cancelDiscovery(); } catch (Exception ignored) {}
            try { if (receiverHolder[0] != null) activity.unregisterReceiver(receiverHolder[0]); } catch (Exception ignored) {}
            receiverHolder[0] = null;
        });
        dialog.show();
    }
    public interface SendCallback {
        void onResult(boolean ok, String msg);
    }

    public static void send(Context ctx, String address, byte[] data, SendCallback cb) {
        new Thread(() -> {
            boolean ok = false;
            String msg = "Error";
            BluetoothSocket socket = null;
            try {
                BluetoothAdapter a = adapter();
                if (a == null) throw new Exception("Sin Bluetooth");
                BluetoothDevice dev = a.getRemoteDevice(address);
                a.cancelDiscovery();
                // Intento 1: socket seguro
                try {
                    socket = dev.createRfcommSocketToServiceRecord(SPP_UUID);
                    socket.connect();
                } catch (Exception secEx) {
                    if (socket != null) try { socket.close(); } catch (Exception ignored) {}
                    socket = null;
                    // Intento 2: socket inseguro (impresoras economicas)
                    socket = dev.createInsecureRfcommSocketToServiceRecord(SPP_UUID);
                    socket.connect();
                }
                OutputStream os = socket.getOutputStream();
                os.write(data);
                os.flush();
                Thread.sleep(300);
                ok = true;
                msg = "Enviado";
            } catch (Exception e) {
                msg = e.getMessage() == null ? "Error" : e.getMessage();
            } finally {
                if (socket != null) try { socket.close(); } catch (Exception ignored) {}
            }
            final boolean fOk = ok;
            final String fMsg = msg;
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                if (cb != null) cb.onResult(fOk, fMsg);
            });
        }).start();
    }

    public static byte[] buildTicket(Context ctx, Db.SaleGroup sg) {
        Db db = Db.get(ctx);
        String business = db.business();
        String currency = db.currency();
        boolean narrow = ReceiptPaper.T58.equals(ReceiptPaper.get(ctx));
        int width = narrow ? 32 : 48;

        List<String> lines = new ArrayList<>();
        lines.add(center(business, width));
        lines.add(center("Ticket de venta", width));
        lines.add(repeat("-", width));
        String date = sg.date == null || sg.date.isEmpty() ? new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(new java.util.Date(sg.createdAt > 0 ? sg.createdAt : System.currentTimeMillis())) : sg.date;
        lines.add("Fecha: " + date);
        lines.add("Ticket: " + sg.groupId);
        lines.add("Pago: " + sg.paymentLabel());
        lines.add("Vendedor: " + sg.sellerName());
        lines.add(repeat("-", width));
        for (Db.Sale s : sg.lines) {
            String name = s.productName == null ? "" : s.productName;
            if (name.length() > width - 12) name = name.substring(0, width - 12);
            String qty = formatNum(s.qty);
            String price = currency + formatNum(s.total);
            String left = name + " x" + qty;
            lines.add(padRight(left, width - price.length()) + price);
        }
        lines.add(repeat("-", width));
        lines.add(padRight("Subtotal", width - (currency + formatNum(sg.subtotal)).length()) + currency + formatNum(sg.subtotal));
        if (sg.discount > 0.005) lines.add(padRight("Descuento", width - (currency + formatNum(sg.discount)).length()) + currency + formatNum(sg.discount));
        if (sg.tax > 0.005) lines.add(padRight("Impuesto", width - (currency + formatNum(sg.tax)).length()) + currency + formatNum(sg.tax));
        if (sg.tip > 0.005) lines.add(padRight("Propina", width - (currency + formatNum(sg.tip)).length()) + currency + formatNum(sg.tip));
        lines.add(padRight("TOTAL", width - (currency + formatNum(sg.total)).length()) + currency + formatNum(sg.total));
        lines.add(repeat("-", width));
        lines.add(center("Gracias por su compra", width));
        lines.add("");
        lines.add("");

        StringBuilder sb = new StringBuilder();
        for (String l : lines) sb.append(l).append("\n");

        List<Byte> out = new ArrayList<>();
        out.add((byte) 0x1B); out.add((byte) 0x40);
        out.add((byte) 0x1B); out.add((byte) 0x61); out.add((byte) 0x00);
        for (char c : sb.toString().toCharArray()) {
            if (c <= 0x7F) out.add((byte) c);
            else out.add((byte) '?');
        }
        out.add((byte) 0x1D); out.add((byte) 0x56); out.add((byte) 0x41); out.add((byte) 0x03);
        byte[] arr = new byte[out.size()];
        for (int i = 0; i < out.size(); i++) arr[i] = out.get(i);
        return arr;
    }

    private static String formatNum(double d) {
        java.text.DecimalFormat df = new java.text.DecimalFormat("#,##0.00");
        return df.format(d);
    }

    private static String center(String s, int w) {
        if (s == null) s = "";
        if (s.length() >= w) return s.substring(0, w);
        int pad = (w - s.length()) / 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pad; i++) sb.append(' ');
        sb.append(s);
        return sb.toString();
    }

    private static String padRight(String s, int w) {
        if (s == null) s = "";
        if (s.length() >= w) return s.substring(0, w);
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < w) sb.append(' ');
        return sb.toString();
    }

    private static String repeat(String s, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(s);
        return sb.toString();
    }
}
