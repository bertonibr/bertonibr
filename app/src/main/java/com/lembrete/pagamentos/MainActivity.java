package com.lembrete.pagamentos;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int GREEN = 0xFF2E7D32;
    private static final int RED = 0xFFC62828;
    private static final int GRAY = 0xFF666666;
    private static final int DARK = 0xFF1B1B1B;
    private static final Locale BR = new Locale("pt", "BR");

    private final SimpleDateFormat full = new SimpleDateFormat("dd/MM/yyyy 'às' HH:mm", BR);
    private final SimpleDateFormat dOnly = new SimpleDateFormat("dd/MM/yyyy (EEE)", BR);
    private final SimpleDateFormat tOnly = new SimpleDateFormat("HH:mm", BR);

    private LinearLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(GREEN);
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(0xFFF3F5F4);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(20), dp(16), dp(40));
        sv.addView(root);
        setContentView(sv);

        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
        Scheduler.refresh(this);
    }

    // ---------- tela principal ----------

    private void render() {
        root.removeAllViews();
        root.addView(text("💰 Pagamentos", 28, true, DARK));
        root.addView(text("Avisos de contas a pagar", 15, false, GRAY));

        if (!Settings.canDrawOverlays(this)) root.addView(permissionCard(), margins(0, 16, 0, 0));

        Button add = button("+  Nova conta", GREEN);
        add.setTextSize(18);
        add.setOnClickListener(v -> editDialog(null));
        root.addView(add, margins(0, 16, 0, 4));

        List<Bill> bills = BillStore.load(this);
        long now = System.currentTimeMillis();
        List<Bill> pend = new ArrayList<>(), next = new ArrayList<>();
        for (Bill b : bills) {
            if (b.paid) continue;
            if (b.isPending(now)) pend.add(b);
            else next.add(b);
        }

        if (pend.isEmpty() && next.isEmpty()) {
            TextView empty = text("Nenhuma conta cadastrada.\nToque em “Nova conta” para começar.", 16, false, GRAY);
            empty.setGravity(android.view.Gravity.CENTER);
            root.addView(empty, margins(0, 40, 0, 0));
        }
        if (!pend.isEmpty()) {
            root.addView(text("⚠️  Para pagar agora", 18, true, RED), margins(0, 20, 0, 6));
            for (Bill b : pend) root.addView(card(b, true), margins(0, 6, 0, 6));
        }
        if (!next.isEmpty()) {
            root.addView(text("📅  Próximos vencimentos", 18, true, DARK), margins(0, 20, 0, 6));
            for (Bill b : next) root.addView(card(b, false), margins(0, 6, 0, 6));
        }

        TextView tip = text("Dica (Xiaomi/Redmi/POCO): em Configurações do app, ative “Início automático” e deixe a bateria "
                + "“Sem restrições”, senão o aviso pode não aparecer com o app fechado.", 13, false, GRAY);
        root.addView(tip, margins(0, 28, 0, 4));
        Button cfg = button("Abrir configurações do app", 0xFF78909C);
        cfg.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + getPackageName()))));
        root.addView(cfg, margins(0, 4, 0, 0));
    }

    private View permissionCard() {
        LinearLayout c = box(0xFFFFF8E1, 0xFFFFB300);
        c.addView(text("Falta uma permissão", 17, true, DARK));
        c.addView(text("Para o aviso fixo aparecer na tela, permita “Exibir sobre outros apps” para o Pagamentos.",
                15, false, 0xFF333333));
        Button b = button("Permitir", 0xFFFFA000);
        b.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()))));
        c.addView(b, margins(0, 10, 0, 0));
        return c;
    }

    private View card(Bill b, boolean pending) {
        LinearLayout c = box(Color.WHITE, pending ? RED : 0);
        c.addView(text(b.name, 19, true, DARK));
        if (!b.value.isEmpty()) c.addView(text(b.value, 16, false, 0xFF333333));
        String info = (pending ? "Venceu: " : "Vence: ") + full.format(new Date(b.due))
                + (b.recurring ? "  •  todo mês" : "");
        c.addView(text(info, 14, false, pending ? RED : GRAY), margins(0, 2, 0, 0));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        Button pay = button(pending ? "✓  Já paguei" : "✓  Paguei antes", pending ? GREEN : 0xFF607D8B);
        pay.setOnClickListener(v -> confirmPay(b));
        Button edit = button("Editar", 0xFF9E9E9E);
        edit.setOnClickListener(v -> editDialog(b));
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2f);
        lp1.rightMargin = dp(8);
        row.addView(pay, lp1);
        row.addView(edit, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        c.addView(row, margins(0, 12, 0, 0));
        return c;
    }

    // ---------- ações ----------

    private void confirmPay(Bill b) {
        String msg = "Você já pagou “" + b.name + "”" + (b.value.isEmpty() ? "" : " (" + b.value + ")") + "?";
        if (b.recurring) msg += "\n\nO próximo aviso fica para " + full.format(new Date(Bill.nextMonth(b.due, b.day))) + ".";
        new AlertDialog.Builder(this)
                .setTitle("Confirmar pagamento")
                .setMessage(msg)
                .setPositiveButton("Sim, paguei", (d, w) -> {
                    List<Bill> list = BillStore.load(this);
                    Bill x = BillStore.find(list, b.id);
                    if (x != null) {
                        if (x.recurring) x.markPaid();
                        else list.remove(x);
                        BillStore.save(this, list);
                    }
                    Scheduler.refresh(this);
                    render();
                    Toast.makeText(this, "Pagamento confirmado ✅", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void confirmDelete(Bill b) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir conta")
                .setMessage("Excluir “" + b.name + "” e todos os avisos dela?")
                .setPositiveButton("Excluir", (d, w) -> {
                    List<Bill> list = BillStore.load(this);
                    Bill x = BillStore.find(list, b.id);
                    if (x != null) list.remove(x);
                    BillStore.save(this, list);
                    Scheduler.refresh(this);
                    render();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void editDialog(Bill existing) {
        final Calendar cal = Calendar.getInstance();
        if (existing != null) {
            cal.setTimeInMillis(existing.due);
        } else {
            cal.add(Calendar.DAY_OF_MONTH, 1);
            cal.set(Calendar.HOUR_OF_DAY, 9);
            cal.set(Calendar.MINUTE, 0);
        }
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        LinearLayout f = new LinearLayout(this);
        f.setOrientation(LinearLayout.VERTICAL);
        f.setPadding(dp(22), dp(8), dp(22), 0);

        EditText name = new EditText(this);
        name.setHint("Nome (ex.: Conta de luz)");
        name.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        EditText val = new EditText(this);
        val.setHint("Valor (opcional, ex.: R$ 150,00)");
        if (existing != null) {
            name.setText(existing.name);
            val.setText(existing.value);
        }
        Button date = button("", 0xFF546E7A);
        Button time = button("", 0xFF546E7A);
        Runnable upd = () -> {
            date.setText("📅  Dia: " + dOnly.format(cal.getTime()));
            time.setText("⏰  Hora do aviso: " + tOnly.format(cal.getTime()));
        };
        upd.run();
        date.setOnClickListener(v -> new DatePickerDialog(this, (p, y, m, d) -> {
            cal.set(y, m, d);
            upd.run();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show());
        time.setOnClickListener(v -> new TimePickerDialog(this, (p, h, mi) -> {
            cal.set(Calendar.HOUR_OF_DAY, h);
            cal.set(Calendar.MINUTE, mi);
            upd.run();
        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show());
        CheckBox rep = new CheckBox(this);
        rep.setText("Repetir todo mês");
        rep.setTextSize(16);
        rep.setChecked(existing == null || existing.recurring);

        f.addView(name);
        f.addView(val);
        f.addView(date, margins(0, 10, 0, 0));
        f.addView(time, margins(0, 8, 0, 0));
        f.addView(rep, margins(0, 8, 0, 0));

        AlertDialog.Builder bd = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Nova conta" : "Editar conta")
                .setView(f)
                .setPositiveButton("Salvar", null)
                .setNegativeButton("Cancelar", null);
        if (existing != null) bd.setNeutralButton("Excluir", (d, w) -> confirmDelete(existing));
        AlertDialog dlg = bd.create();
        dlg.setOnShowListener(x -> dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nm = name.getText().toString().trim();
            if (nm.isEmpty()) {
                name.setError("Digite um nome");
                return;
            }
            List<Bill> list = BillStore.load(this);
            Bill b = existing == null ? null : BillStore.find(list, existing.id);
            if (b == null) {
                b = new Bill();
                b.id = System.currentTimeMillis();
                list.add(b);
            }
            b.name = nm;
            b.value = val.getText().toString().trim();
            b.due = cal.getTimeInMillis();
            b.day = cal.get(Calendar.DAY_OF_MONTH);
            b.recurring = rep.isChecked();
            b.paid = false;
            BillStore.save(this, list);
            Scheduler.refresh(this);
            render();
            dlg.dismiss();
            Toast.makeText(this, "Aviso agendado para " + full.format(new Date(b.due)), Toast.LENGTH_LONG).show();
        }));
        dlg.show();
    }

    // ---------- helpers de layout ----------

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private TextView text(String s, int sp, boolean bold, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private Button button(String s, int color) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setTextSize(16);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(12));
        b.setBackground(bg);
        b.setPadding(dp(12), dp(10), dp(12), dp(10));
        b.setStateListAnimator(null);
        return b;
    }

    private LinearLayout box(int fill, int stroke) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fill);
        bg.setCornerRadius(dp(14));
        if (stroke != 0) bg.setStroke(dp(2), stroke);
        c.setBackground(bg);
        c.setElevation(dp(2));
        return c;
    }

    private LinearLayout.LayoutParams margins(int l, int t, int r, int b) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(l), dp(t), dp(r), dp(b));
        return lp;
    }
}
