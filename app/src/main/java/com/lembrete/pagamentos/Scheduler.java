package com.lembrete.pagamentos;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.List;

/** Agenda o próximo alarme e liga/desliga o aviso fixo. */
final class Scheduler {
    static final String ACTION_ALARM = "com.lembrete.pagamentos.ALARME";
    static final String CHANNEL = "pagamentos";

    private Scheduler() {}

    static void ensureChannel(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm.getNotificationChannel(CHANNEL) == null) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL, "Pagamentos pendentes", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Aviso fixo enquanto houver conta para pagar");
            nm.createNotificationChannel(ch);
        }
    }

    static void refresh(Context ctx) {
        Context app = ctx.getApplicationContext();
        List<Bill> bills = BillStore.load(app);
        long now = System.currentTimeMillis();
        boolean pending = false;
        long next = Long.MAX_VALUE;
        for (Bill b : bills) {
            if (b.isPending(now)) pending = true;
            else if (!b.paid && b.due > now && b.due < next) next = b.due;
        }
        scheduleAlarm(app, next == Long.MAX_VALUE ? 0 : next);

        Intent svc = new Intent(app, OverlayService.class);
        if (pending) {
            try {
                app.startForegroundService(svc);
            } catch (Exception e) {
                // Se o Android não deixar iniciar o serviço agora, ao menos mostra a notificação fixa.
                ensureChannel(app);
                app.getSystemService(NotificationManager.class).notify(
                        OverlayService.NID, OverlayService.buildNotification(app, BillStore.pending(app)));
            }
        } else {
            app.stopService(svc);
            app.getSystemService(NotificationManager.class).cancel(OverlayService.NID);
        }
    }

    private static void scheduleAlarm(Context c, long at) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        Intent i = new Intent(c, AlarmReceiver.class).setAction(ACTION_ALARM);
        PendingIntent pi = PendingIntent.getBroadcast(c, 0, i,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        if (at <= 0) {
            am.cancel(pi);
            return;
        }
        boolean exact;
        if (Build.VERSION.SDK_INT >= 31) {
            exact = am.canScheduleExactAlarms();
        } else {
            exact = true;
        }
        try {
            if (exact) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        }
    }
}
