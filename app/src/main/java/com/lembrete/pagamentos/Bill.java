package com.lembrete.pagamentos;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;

/** Uma conta a pagar. */
public class Bill {
    public long id;
    public String name = "";
    public String value = "";
    /** Dia do mês original do vencimento (usado para repetir todo mês). */
    public int day;
    /** Próximo vencimento / horário do aviso (epoch ms). */
    public long due;
    public boolean recurring = true;
    public boolean paid;

    public boolean isPending(long now) {
        return !paid && now >= due;
    }

    /** Marca como pago: se repete, empurra para o mês seguinte; senão, fica pago. */
    public void markPaid() {
        if (recurring) {
            due = nextMonth(due, day);
        } else {
            paid = true;
        }
    }

    public static long nextMonth(long due, int day) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(due);
        c.set(Calendar.DAY_OF_MONTH, 1);
        c.add(Calendar.MONTH, 1);
        int max = c.getActualMaximum(Calendar.DAY_OF_MONTH);
        c.set(Calendar.DAY_OF_MONTH, Math.min(day, max));
        return c.getTimeInMillis();
    }

    JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("id", id);
        o.put("name", name);
        o.put("value", value);
        o.put("day", day);
        o.put("due", due);
        o.put("recurring", recurring);
        o.put("paid", paid);
        return o;
    }

    static Bill fromJson(JSONObject o) {
        Bill b = new Bill();
        b.id = o.optLong("id");
        b.name = o.optString("name");
        b.value = o.optString("value");
        b.day = o.optInt("day", 1);
        b.due = o.optLong("due");
        b.recurring = o.optBoolean("recurring", true);
        b.paid = o.optBoolean("paid", false);
        return b;
    }
}
