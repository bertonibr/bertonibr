package com.lembrete.pagamentos;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Guarda as contas no próprio celular (SharedPreferences). */
final class BillStore {
    private static final String PREFS = "dados";
    private static final String KEY = "contas";

    private BillStore() {}

    static List<Bill> load(Context c) {
        List<Bill> list = new ArrayList<>();
        String s = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]");
        try {
            JSONArray a = new JSONArray(s);
            for (int i = 0; i < a.length(); i++) list.add(Bill.fromJson(a.getJSONObject(i)));
        } catch (JSONException ignored) {
        }
        Collections.sort(list, (x, y) -> Long.compare(x.due, y.due));
        return list;
    }

    static void save(Context c, List<Bill> list) {
        JSONArray a = new JSONArray();
        for (Bill b : list) {
            try {
                a.put(b.toJson());
            } catch (JSONException ignored) {
            }
        }
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, a.toString()).commit();
    }

    static List<Bill> pending(Context c) {
        long now = System.currentTimeMillis();
        List<Bill> out = new ArrayList<>();
        for (Bill b : load(c)) if (b.isPending(now)) out.add(b);
        return out;
    }

    static Bill find(List<Bill> list, long id) {
        for (Bill b : list) if (b.id == id) return b;
        return null;
    }
}
