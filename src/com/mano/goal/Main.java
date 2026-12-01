package com.mano.goal;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#07130C"), CARD = Color.parseColor("#12261A"), ACC = Color.parseColor("#4ADE80"),
            TXT = Color.parseColor("#EBFDF1"), SUB = Color.parseColor("#8DB59B"), AMB = Color.parseColor("#FBBF24"), RD = Color.parseColor("#F87171"), DEEP = Color.parseColor("#14482A");
    static final long DAY = 86400000L;
    SharedPreferences sp; JSONArray gs; LinearLayout body; int open = -1;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String m(double v) { return String.format(Locale.US, "%,.0f", v); }
    EditText num(String h) { EditText e = new EditText(this); e.setHint(h); e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); e.setSingleLine(true); return e; }
    double d(EditText e) { try { return Double.parseDouble(e.getText().toString().trim()); } catch (Exception x) { return -1; } }
    void save() { sp.edit().putString("g", gs.toString()).apply(); render(); }
    double saved(JSONObject g) { double s = 0; JSONArray a = g.optJSONArray("d"); if (a != null) for (int i = 0; i < a.length(); i++) s += a.optJSONObject(i).optDouble("a"); return s; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { gs = new JSONArray(sp.getString("g", "[]")); } catch (Exception e) { gs = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🎯 هدفي", 30, ACC, true));
        c.addView(tv("أهداف ادخار بمبلغ وموعد، ويقولك كام تدخر كل شهر", 14, SUB, false));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(14));
        setContentView(sv); render();
    }

    @Override public void onBackPressed() { if (open >= 0) { open = -1; render(); } else super.onBackPressed(); }

    void render() {
        body.removeAllViews();
        if (open >= 0 && open < gs.length()) { detail(); return; } open = -1;
        TextView add = tv("＋ هدف جديد", 16, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(14), dp(14), dp(14), dp(14)); add.setBackground(bg(ACC, 16)); add.setOnClickListener(v -> addG()); body.addView(add);
        if (gs.length() == 0) body.addView(tv("أضف هدف زي \"سفر\" أو \"موبايل جديد\" بالمبلغ المطلوب وتاريخ تحقيقه، وسجّل كل ما تدخر.", 14, SUB, false), lp(14));
        for (int i = 0; i < gs.length(); i++) { final int k = i; JSONObject g = gs.optJSONObject(i); double t = g.optDouble("t"), s = saved(g), pct = Math.min(100, s / t * 100);
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14), dp(13), dp(14), dp(13)); c.setBackground(bg(CARD, 14));
            c.addView(tv("🎯 " + g.optString("n"), 17, TXT, true)); ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal); pb.setMax(1000); pb.setProgress((int) (pct * 10)); c.addView(pb, lp(6));
            c.addView(tv(m(s) + " من " + m(t) + " ج.م   •   " + String.format(Locale.US, "%.0f", pct) + "%" + (s >= t ? "  ✅" : ""), 13, s >= t ? ACC : SUB, true), lp(2));
            c.setOnClickListener(v -> { open = k; render(); }); body.addView(c, lp(8)); }
        body.addView(tv("دوس على الهدف للتفاصيل وتسجيل الإيداع.", 12, SUB, false), lp(14));
    }

    void detail() {
        final JSONObject g = gs.optJSONObject(open); final int k = open; double t = g.optDouble("t"), s = saved(g), rem = Math.max(0, t - s);
        TextView back = tv("→ رجوع", 14, ACC, true); back.setPadding(0, 0, 0, dp(8)); back.setOnClickListener(v -> { open = -1; render(); }); body.addView(back);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(16), dp(16), dp(16)); c.setBackground(bg(DEEP, 20));
        c.addView(tv(g.optString("n"), 22, TXT, true)); c.addView(tv(m(s) + " / " + m(t) + " ج.م", 26, ACC, true), lp(4));
        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal); pb.setMax(1000); pb.setProgress((int) Math.min(1000, s / t * 1000)); c.addView(pb, lp(6));
        long dl = g.optLong("dl"); long left = dl > 0 ? (long) Math.ceil((dl - System.currentTimeMillis()) / (double) DAY) : -1;
        if (rem <= 0) c.addView(tv("🎉 حققت هدفك!", 16, ACC, true), lp(6));
        else { c.addView(tv("باقي " + m(rem) + " ج.م", 15, TXT, true), lp(6));
            if (dl > 0) { if (left <= 0) c.addView(tv("⏰ الموعد فات، المطلوب الآن " + m(rem) + " ج.م", 14, RD, true), lp(4)); else { double months = Math.max(1, left / 30.4); c.addView(tv("باقي " + left + " يوم  =  تدخر " + m(rem / months) + " ج.م شهرياً (" + m(rem / left) + " يومياً)", 14, AMB, true), lp(4)); } } }
        body.addView(c);
        TextView add = tv("＋ إيداع", 15, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(14), dp(13), dp(14), dp(13)); add.setBackground(bg(ACC, 14)); add.setOnClickListener(v -> dep(g)); body.addView(add, lp(12));
        SimpleDateFormat f = new SimpleDateFormat("d/M/yyyy", Locale.US); JSONArray a = g.optJSONArray("d");
        if (a != null) for (int i = a.length() - 1; i >= 0; i--) { final int j = i; JSONObject o = a.optJSONObject(i); TextView r = tv((o.optDouble("a") >= 0 ? "+" : "") + m(o.optDouble("a")) + " ج.م   •   " + f.format(new Date(o.optLong("t"))), 14, o.optDouble("a") >= 0 ? TXT : RD, false); r.setPadding(dp(14), dp(11), dp(14), dp(11)); r.setBackground(bg(CARD, 12));
            final JSONArray fa = a; r.setOnLongClickListener(x -> { new AlertDialog.Builder(this).setMessage("حذف الإيداع؟").setPositiveButton("حذف", (y, w) -> { fa.remove(j); save(); }).setNegativeButton("إلغاء", null).show(); return true; }); body.addView(r, lp(6)); }
        TextView del = tv("🗑 حذف الهدف", 13, RD, true); del.setGravity(Gravity.CENTER); del.setPadding(dp(10), dp(16), dp(10), dp(10)); del.setOnClickListener(v -> new AlertDialog.Builder(this).setMessage("حذف الهدف وكل إيداعاته؟").setPositiveButton("حذف", (y, w) -> { gs.remove(k); open = -1; save(); }).setNegativeButton("إلغاء", null).show()); body.addView(del, lp(10));
        body.addView(tv("لسحب مبلغ اكتب إيداع بالسالب (مثال -٢٠٠). ضغطة طويلة تحذف إيداع.", 12, SUB, false), lp(6));
    }

    void dep(final JSONObject g) {
        final EditText e = num("المبلغ (جنيه، سالب للسحب)"); e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
        LinearLayout f = new LinearLayout(this); f.setPadding(dp(20), dp(10), dp(20), 0); f.addView(e, new LinearLayout.LayoutParams(-1, -2));
        new AlertDialog.Builder(this).setTitle("إيداع").setView(f).setPositiveButton("حفظ", (x, w) -> { double v = d(e); if (Double.isNaN(v) || v == 0 || e.getText().toString().trim().isEmpty()) { Toast.makeText(this, "اكتب مبلغ", Toast.LENGTH_SHORT).show(); return; } try { JSONArray a = g.optJSONArray("d"); if (a == null) { a = new JSONArray(); g.put("d", a); } JSONObject o = new JSONObject(); o.put("a", v); o.put("t", System.currentTimeMillis()); a.put(o); save(); } catch (Exception ex) {} }).setNegativeButton("إلغاء", null).show();
    }

    void addG() {
        final EditText n = new EditText(this); n.setHint("اسم الهدف (مثال: سفر)"); n.setSingleLine(true); final EditText t = num("المبلغ المطلوب (جنيه)"); final EditText mo = num("خلال كام شهر؟ (اختياري)");
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); f.addView(n); f.addView(t); f.addView(mo);
        new AlertDialog.Builder(this).setTitle("هدف جديد").setView(f).setPositiveButton("حفظ", (x, w) -> { String s = n.getText().toString().trim(); double tv2 = d(t); if (s.isEmpty() || tv2 <= 0) { Toast.makeText(this, "اكتب الاسم والمبلغ", Toast.LENGTH_SHORT).show(); return; }
            try { JSONObject o = new JSONObject(); o.put("n", s); o.put("t", tv2); double mm = d(mo); if (mm > 0) o.put("dl", System.currentTimeMillis() + (long) (mm * 30.4 * DAY)); o.put("d", new JSONArray()); gs.put(o); save(); } catch (Exception e) {} }).setNegativeButton("إلغاء", null).show();
    }
}
