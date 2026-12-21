package com.cumple;

import android.app.*;
import android.content.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class Avisos extends BroadcastReceiver {
    static SharedPreferences datos(Context c) {
        return c.getSharedPreferences("cumples", Context.MODE_PRIVATE);
    }

    // fecha guardada como "mes-dia"
    static long faltan(String fecha) {
        String[] p = fecha.split("-");
        int mes = Integer.parseInt(p[0]), dia = Integer.parseInt(p[1]);
        LocalDate hoy = LocalDate.now();
        // el 29 de febrero pasa al 1 de marzo en años no bisiestos
        LocalDate d = LocalDate.of(hoy.getYear(), mes, 1).plusDays(dia - 1);
        if (d.isBefore(hoy)) d = LocalDate.of(hoy.getYear() + 1, mes, 1).plusDays(dia - 1);
        return ChronoUnit.DAYS.between(hoy, d);
    }

    static void programar(Context c) {
        Calendar h = Calendar.getInstance();
        h.set(Calendar.HOUR_OF_DAY, 9);
        h.set(Calendar.MINUTE, 0);
        PendingIntent pi = PendingIntent.getBroadcast(c, 0,
                new Intent(c, Avisos.class), PendingIntent.FLAG_IMMUTABLE);
        c.getSystemService(AlarmManager.class).setInexactRepeating(
                AlarmManager.RTC_WAKEUP, h.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pi);
    }

    @Override
    public void onReceive(Context c, Intent i) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())) {
            programar(c);
            return;
        }
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(
                "c", "Cumpleaños", NotificationManager.IMPORTANCE_HIGH));
        for (Map.Entry<String, ?> e : datos(c).getAll().entrySet()) {
            long f = faltan((String) e.getValue());
            if (f != 0 && f != 3) continue;
            String texto = f == 0 ? "¡Hoy cumple " + e.getKey() + "! 🎂"
                    : "En 3 días cumple " + e.getKey();
            nm.notify(e.getKey().hashCode(), new Notification.Builder(c, "c")
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle(texto).build());
        }
    }
}
