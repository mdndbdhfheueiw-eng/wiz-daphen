package com.wvdpocket;

import android.app.Activity;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Button;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Live OCR dashboard and local observation history. It never performs game input. */
public final class ObservationDashboardActivity extends Activity {
    private LinearLayout root;
    private LocalLearningDbHelper db;
    private SharedPreferences prefs;
    private final SharedPreferences.OnSharedPreferenceChangeListener listener = (p, key) -> {
        if (root != null && (key == null || key.startsWith("last_live_") || "live_ocr_running".equals(key))) render();
    };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        db = new LocalLearningDbHelper(this);
        prefs = getSharedPreferences("wvd-pocket", MODE_PRIVATE);
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int padding = (int)(16 * getResources().getDisplayMetrics().density);
        root.setPadding(padding,padding,padding,padding);
        scroll.addView(root);
        setContentView(scroll);
    }

    @Override protected void onResume() {
        super.onResume();
        prefs.registerOnSharedPreferenceChangeListener(listener);
        render();
    }

    @Override protected void onPause() {
        prefs.unregisterOnSharedPreferenceChangeListener(listener);
        super.onPause();
    }

    private TextView addText(String value, int size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        if (bold) t.setTypeface(null, android.graphics.Typeface.BOLD);
        t.setPadding(0, 8, 0, 8);
        root.addView(t);
        return t;
    }

    private String field(JSONObject state, String key, String label) {
        JSONObject f = state.optJSONObject(key);
        if (f == null) return label + "：未知";
        if (f.optBoolean("ambiguous", false)) return label + "：识别冲突";
        if (!f.optBoolean("known", false)) return label + "：未知";
        return label + "：" + f.optInt("current", -1) + "/" + f.optInt("max", -1);
    }

    private void render() {
        root.removeAllViews();
        addText("实机观测数据", 22, true);

        boolean running = prefs.getBoolean("live_ocr_running", false);
        addText("实时识别服务：" + (running ? "正在运行" : "未运行"), 16, true);

        long lastAt = prefs.getLong("last_live_ocr_at", 0L);
        String time = lastAt > 0
                ? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date(lastAt))
                : "尚无成功识别记录";
        addText("最近成功识别：" + time, 13, false);

        String error = prefs.getString("last_live_ocr_error", "");
        if (error != null && !error.isEmpty()) addText("最近错误：" + error, 13, false);

        String raw = prefs.getString("last_live_ocr_text", "");
        addText("最近识别原文", 16, true);
        addText(raw == null || raw.trim().isEmpty()
                ? (running ? "正在等待画面文字…" : "暂无识别文本")
                : raw, 14, false);

        addText("结构化状态", 16, true);
        String stateRaw = prefs.getString("last_live_game_state", "{}");
        try {
            JSONObject state = new JSONObject(stateRaw == null ? "{}" : stateRaw);
            addText(field(state,"hp","HP / 生命"), 14, false);
            addText(field(state,"sp","SP / 技能"), 14, false);
            addText(field(state,"mp","MP / 魔力"), 14, false);
            addText("战斗关键词：" + (state.optBoolean("battleKeywordSeen",false) ? "已检测到" : "未检测到"), 14, false);
        } catch (Exception invalid) {
            addText("状态解析数据不可用", 14, false);
        }
        addText("置信度：未校准；自动动作资格：关闭。识别数据只用于观察和人工复核。", 13, false);

        Button refresh = new Button(this);
        refresh.setText("刷新记录");
        refresh.setOnClickListener(v -> render());
        root.addView(refresh);

        int count = db.countObservations();
        addText("本机 SQLite 历史记录：" + count + " 条（最近 50 条）", 16, true);
        Cursor c = db.getReadableDatabase().rawQuery(
                "SELECT observed_at,event_type,raw_text,context_json FROM observations ORDER BY id DESC LIMIT 50", null);
        try {
            if (c.getCount() == 0) addText("暂无历史记录。请先启动屏幕识别并完成系统授权。", 13, false);
            SimpleDateFormat fmt = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.getDefault());
            while (c.moveToNext()) {
                String line = "\n" + fmt.format(new Date(c.getLong(0))) + " · " + c.getString(1)
                        + "\n" + (c.isNull(2) ? "" : c.getString(2))
                        + "\n解析：" + (c.isNull(3) ? "{}" : c.getString(3));
                addText(line, 13, false);
            }
        } finally { c.close(); }
    }

    @Override protected void onDestroy() {
        if (db != null) db.close();
        super.onDestroy();
    }
}
