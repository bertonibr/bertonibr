package com.lembrete.pagamentos;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Chamado na hora do vencimento e quando o celular liga. */
public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Scheduler.refresh(context);
    }
}
