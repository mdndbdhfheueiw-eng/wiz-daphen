package com.wvdpocket;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Read-only catalogue imported from arnold2957/wvd. Selection records intent only. */
public final class TaskCatalogActivity extends Activity {
    private static final class Entry {
        final String id, name;
        final UpstreamTaskDefinition definition;
        Entry(String id, String name, UpstreamTaskDefinition definition) { this.id=id; this.name=name; this.definition=definition; }
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("原版 WVD 任务目录");
        title.setTextSize(22);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView note = new TextView(this);
        note.setText("来源：arnold2957/wvd · resources/quest/quest.json\n此目录用于浏览和记录任务选择。路线、识别条件和执行逻辑仍需逐项移植；选择任务不会启动游戏操作。");
        note.setTextSize(13);
        note.setPadding(0, dp(8), 0, dp(14));
        root.addView(note);

        try {
            JSONObject catalog = readCatalog();
            Map<String, List<Entry>> groups = new TreeMap<>();
            java.util.Iterator<String> keys = catalog.keys();
            int total = 0;
            while (keys.hasNext()) {
                String id = keys.next();
                JSONObject item = catalog.optJSONObject(id);
                if (item == null) continue;
                String category = item.optString("questCategory", "其他");
                String name = item.optString("questName", id);
                if (name == null || name.trim().isEmpty()) name = id;
                UpstreamTaskDefinition definition = UpstreamTaskDefinition.parseTask(id, item);
                groups.computeIfAbsent(category, k -> new ArrayList<Entry>()).add(new Entry(id, name, definition));
                total++;
            }
            TextView count = new TextView(this);
            int targetTotal = 0, routeTotal = 0;
            for (List<Entry> entries : groups.values()) for (Entry entry : entries) {
                targetTotal += entry.definition.targets.size(); routeTotal += entry.definition.route.size();
            }
            count.setText("已解析 " + total + " 个原版任务 · " + targetTotal + " 个任务点 · " + routeTotal + " 个路线步骤（仅解析，未执行）");
            count.setTextSize(15);
            count.setTypeface(null, Typeface.BOLD);
            root.addView(count);

            SharedPreferences prefs = getSharedPreferences("wvd_task_catalog", MODE_PRIVATE);
            String selectedId = prefs.getString("selected_upstream_task_id", "");
            String selectedName = prefs.getString("selected_upstream_task_name", "");
            TextView selected = new TextView(this);
            selected.setText(selectedId.isEmpty() ? "当前选择：尚未选择" : "当前选择：" + selectedName + " (" + selectedId + ")\n状态：已记录，尚未适配为可执行任务");
            selected.setTextSize(14);
            selected.setPadding(0, dp(10), 0, dp(10));
            root.addView(selected);

            for (Map.Entry<String, List<Entry>> group : groups.entrySet()) {
                TextView heading = new TextView(this);
                heading.setText(group.getKey() + "（" + group.getValue().size() + "）");
                heading.setTextSize(18);
                heading.setTypeface(null, Typeface.BOLD);
                heading.setPadding(0, dp(16), 0, dp(6));
                root.addView(heading);
                for (Entry e : group.getValue()) {
                    Button button = new Button(this);
                    button.setAllCaps(false);
                    button.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                    button.setText(e.name + "   [" + e.id + "]");
                    button.setOnClickListener(v -> confirmSelection(e));
                    root.addView(button, new LinearLayout.LayoutParams(-1, -2));
                }
            }
        } catch (Exception ex) {
            TextView error = new TextView(this);
            error.setText("任务目录读取失败：" + ex.getMessage());
            root.addView(error);
        }
    }

    private JSONObject readCatalog() throws Exception {
        try (InputStream in = getAssets().open("quest.json");
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
            return new JSONObject(new String(out.toByteArray(), StandardCharsets.UTF_8));
        }
    }

    private void confirmSelection(Entry e) {
        new AlertDialog.Builder(this)
            .setTitle("记录任务选择")
            .setMessage("将选择“" + e.name + "”。\n\n当前版本只导入了原版任务目录，不代表路线已完成 Android 适配，也不会自动点击或启动刷取。")
            .setNegativeButton("取消", null)
            .setPositiveButton("记录选择", (dialog, which) -> {
                getSharedPreferences("wvd_task_catalog", MODE_PRIVATE).edit()
                    .putString("selected_upstream_task_id", e.id)
                    .putString("selected_upstream_task_name", e.name)
                    .putString("selected_upstream_task_state", e.definition.status)
                    .putInt("selected_upstream_target_count", e.definition.targets.size())
                    .putInt("selected_upstream_route_count", e.definition.route.size())
                    .apply();
                Toast.makeText(this, "已解析并记录：" + e.name + "（路线尚不可执行）", Toast.LENGTH_LONG).show();
                recreate();
            }).show();
    }

    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }
}
