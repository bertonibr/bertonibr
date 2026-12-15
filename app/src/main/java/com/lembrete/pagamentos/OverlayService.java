package com.lembrete.pagamentos;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.TextView;

import java.util.List;

/**
 * Mantém o aviso flutuante no topo da tela (estilo "pílula") e a notificação fixa
 * enquanto existir conta pendente. O aviso NÃO aceita toques: tocar nele sem querer
 * não faz nada — o pagamento só é confirmado dentro do app.
 */
public class OverlayService extends Service {
    static final int NID = 1001;

    private WindowManager wm;
    private TextView pill;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        List<Bill> pend = BillStore.pending(this);
        Notification n = buildNotification(this, pend);
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NID, n);
        }
        if (pend.isEmpty()) {
            stopSelf();
            return START_NOT_STICKY;
        }
        showOverlay(summary(pend));
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        removeOverlay();
        stopForeground(STOP_FOREGROUND_REMOVE);
        super.onDestroy();
    }

    static String summary(List<Bill> p) {
        if (p.isEmpty()) return "Nenhuma conta pendente";
        if (p.size() == 1) {
            Bill b = p.get(0);
            return "💰 Pagar: " + b.name + (b.value.isEmpty() ? "" : " • " + b.value);
        }
        return "💰 " + p.size() + " contas para pagar";
    }

    static Notification buildNotification(Context c, List<Bill> p) {
        Scheduler.ensureChannel(c);
        Intent open = new Intent(c, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 0, open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification.Builder nb = new Notification.Builder(c, Scheduler.CHANNEL)
                .setSmallIcon(R.drawable.ic_stat)
                .setColor(0xFF2E7D32)
                .setContentTitle(summary(p))
                .setContentText("Abra o app Pagamentos para confirmar")
                .setContentIntent(pi)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setCategory(Notification.CATEGORY_REMINDER);
        if (p.size() > 1) {
            Notification.InboxStyle st = new Notification.InboxStyle();
            for (Bill b : p) st.addLine(b.name + (b.value.isEmpty() ? "" : " — " + b.value));
            st.setSummaryText("Abra o app para confirmar");
            nb.setStyle(st);
        }
        if (Build.VERSION.SDK_INT >= 31) {
            nb.setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE);
        }
        return nb.build();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private void showOverlay(String text) {
        if (!Settings.canDrawOverlays(this)) return;
        if (pill != null) {
            pill.setText(text);
            return;
        }
        wm = getSystemService(WindowManager.class);
        pill = new TextView(this);
        pill.setText(text);
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(17);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setSingleLine(true);
        pill.setPadding(dp(20), dp(11), dp(20), dp(11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xF0202124);
        bg.setCornerRadius(dp(30));
        bg.setStroke(dp(2), 0xFF43A047);
        pill.setBackground(bg);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        lp.y = dp(160);
        // 0.8 = limite do Android 12+ para o toque "atravessar" o aviso até o app de baixo.
        lp.alpha = 0.8f;
        try {
            wm.addView(pill, lp);
        } catch (Exception e) {
            pill = null;
        }
    }

    private void removeOverlay() {
        if (pill != null && wm != null) {
            try {
                wm.removeView(pill);
            } catch (Exception ignored) {
            }
        }
        pill = null;
    }
}
