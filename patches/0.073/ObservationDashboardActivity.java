package com.wvdpocket;

import android.app.Activity;
import android.os.Bundle;
import android.database.Cursor;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Button;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Displays locally persisted OCR observations; never performs game input. */
public final class ObservationDashboardActivity extends Activity {
    private LinearLayout root;
    private LocalLearningDbHelper db;
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        db = new LocalLearningDbHelper(this);
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = (int)(16 * getResources().getDisplayMetrics().density);
        root.setPadding(p,p,p,p);
        scroll.addView(root);
        setContentView(scroll);
        render();
    }
    private void render() {
        root.removeAllViews();
        TextView title = new TextView(this);
        title.setText("实机观测数据");
        title.setTextSize(22);
        root.addView(title);
        int count = db.countObservations();
        TextView summary = new TextView(this);
        summary.setText("本机 SQLite 已保存观测记录：" + count + " 条\n数据来源：MediaProjection 截图 + 中文 OCR\n置信度：当前版本尚未校准；所有识别结果仅供观察，不可直接驱动操作。");
        summary.setTextSize(14);
        root.addView(summary);
        Button refresh = new Button(this);
        refresh.setText("刷新观测记录");
        refresh.setOnClickListener(v -> render());
        root.addView(refresh);
        Cursor c = db.getReadableDatabase().rawQuery(
            "SELECT observed_at,event_type,raw_text,context_json FROM observations ORDER BY id DESC LIMIT 50", null);
        try {
            if (c.getCount()==0) {
                TextView empty = new TextView(this);
                empty.setText("暂无记录。请先返回主界面启动屏幕识别，并确认 Android 的屏幕捕获授权。");
                root.addView(empty);
            }
            SimpleDateFormat fmt = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.getDefault());
            while(c.moveToNext()) {
                TextView item = new TextView(this);
                item.setText("\n" + fmt.format(new Date(c.getLong(0))) + " · " + c.getString(1) + "\n" +
                    (c.isNull(2) ? "" : c.getString(2)) + "\n解析：" + (c.isNull(3) ? "{}" : c.getString(3)));
                item.setTextSize(13);
                root.addView(item);
            }
        } finally { c.close(); }
    }
    @Override protected void onDestroy(){ if(db!=null)db.close(); super.onDestroy(); }
}
