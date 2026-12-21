package com.unicorniosoftware.uniinvent;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import java.util.List;

public final class Notify {
    public static final String CHANNEL_STOCK = "stock_bajo";
    public static final String CHANNEL_DEBT = "deudas";

    private Notify() {
    }

    public static void ensureChannels(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        NotificationChannel c1 = new NotificationChannel(CHANNEL_STOCK, "Stock bajo", NotificationManager.IMPORTANCE_DEFAULT);
        c1.setDescription("Avisos de productos por debajo del minimo");
        nm.createNotificationChannel(c1);
        NotificationChannel c2 = new NotificationChannel(CHANNEL_DEBT, "Deudas por vencer", NotificationManager.IMPORTANCE_DEFAULT);
        c2.setDescription("Recordatorios de deudas proximas a vencer");
        nm.createNotificationChannel(c2);
    }

    public static void showStock(Context context, int count, String sample) {
        ensureChannels(context);
        Intent intent = new Intent(context, MainActivity.class);
        intent.putExtra("checkUpdates", false);
        PendingIntent pi = PendingIntent.getActivity(context, 1001, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        String title = "Stock bajo: " + count + " producto(s)";
        String text = count == 1 ? sample : sample + " y " + (count - 1) + " mas";
        NotificationCompat.Builder b = new NotificationCompat.Builder(context, CHANNEL_STOCK)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(pi)
                .setAutoCancel(true);
        try { NotificationManagerCompat.from(context).notify(2001, b.build()); } catch (SecurityException ignored) { }
    }

    public static void showDebts(Context context, int count, String sample) {
        ensureChannels(context);
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(context, 1002, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        String title = "Deudas por vencer: " + count;
        String text = sample;
        NotificationCompat.Builder b = new NotificationCompat.Builder(context, CHANNEL_DEBT)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(pi)
                .setAutoCancel(true);
        try { NotificationManagerCompat.from(context).notify(2002, b.build()); } catch (SecurityException ignored) { }
    }

    public static void cancelAll(Context context) {
        NotificationManagerCompat.from(context).cancel(2001);
        NotificationManagerCompat.from(context).cancel(2002);
    }
}
