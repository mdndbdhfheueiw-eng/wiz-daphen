package com.wvdpocket;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Native mobile-first shell for WVD Pocket.
 * Keeps navigation and task categories separate instead of appending every
 * feature as a button to the legacy MainActivity screen.
 */
public final class PocketHomeActivity extends Activity {
    private static final int REQUEST_CAPTURE = 5201;
    private LinearLayout root;
    private LinearLayout page;
    private TextView pageTitle;
    private int activeTab = 0;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(13, 17, 27));
        getWindow().setNavigationBarColor(Color.rgb(13, 17, 27));
        buildShell();
        showTab(0);
    }

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(18));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void buildShell() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(13, 17, 27));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(20), dp(18), dp(20), dp(14));
        TextView brand = text("WVD POCKET", 12, Color.rgb(128, 164, 255), true);
        header.addView(brand);
        pageTitle = text("运行控制台", 25, Color.WHITE, true);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(-1, -2);
        titleLp.topMargin = dp(5);
        header.addView(pageTitle, titleLp);
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(4), dp(16), dp(20));
        scroll.addView(page);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(dp(6), dp(8), dp(6), dp(8));
        nav.setBackgroundColor(Color.rgb(20, 26, 39));
        String[] labels = {"首页", "任务", "策略", "数据", "设置"};
        for (int i = 0; i < labels.length; i++) {
            final int tab = i;
            Button b = new Button(this);
            b.setText(labels[i]);
            b.setTextSize(11);
            b.setAllCaps(false);
            b.setTextColor(Color.WHITE);
            b.setBackgroundColor(Color.TRANSPARENT);
            b.setPadding(dp(3), 0, dp(3), 0);
            nav.addView(b, new LinearLayout.LayoutParams(0, dp(48), 1));
            b.setOnClickListener(v -> showTab(tab));
        }
        root.addView(nav);
        setContentView(root);
    }

    private void addCard(String title, String subtitle, String action, Runnable click) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(15), dp(16), dp(15));
        card.setBackground(shape(Color.rgb(26, 34, 51), Color.rgb(43, 56, 80)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(11);
        page.addView(card, lp);
        card.addView(text(title, 16, Color.WHITE, true));
        TextView desc = text(subtitle, 12, Color.rgb(169, 181, 204), false);
        LinearLayout.LayoutParams dpLp = new LinearLayout.LayoutParams(-1, -2);
        dpLp.topMargin = dp(6);
        card.addView(desc, dpLp);
        if (action != null) {
            TextView link = text(action + "  ›", 13, Color.rgb(130, 169, 255), true);
            LinearLayout.LayoutParams aLp = new LinearLayout.LayoutParams(-1, -2);
            aLp.topMargin = dp(12);
            card.addView(link, aLp);
            card.setOnClickListener(v -> click.run());
        }
    }

    private void addSection(String title, String subtitle) {
        TextView t = text(title, 18, Color.WHITE, true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(14);
        lp.bottomMargin = dp(9);
        page.addView(t, lp);
        if (subtitle != null) {
            TextView s = text(subtitle, 12, Color.rgb(143, 157, 183), false);
            page.addView(s);
        }
    }

    private void requestCapture() {
        if (getSharedPreferences("wvd-pocket", MODE_PRIVATE).getBoolean("live_ocr_running", false)) {
            Toast.makeText(this, "屏幕识别已在运行，无需重复授权。", Toast.LENGTH_SHORT).show();
            return;
        }
        MediaProjectionManager manager = (MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);
        if (manager != null) startActivityForResult(manager.createScreenCaptureIntent(), REQUEST_CAPTURE);
    }

    private void stopCapture() {
        stopService(new Intent(this, ScreenCaptureService.class));
        Toast.makeText(this, "已请求停止屏幕识别。", Toast.LENGTH_SHORT).show();
    }

    private void launch(Class<?> target) {
        try { startActivity(new Intent(this, target)); }
        catch (Exception e) { Toast.makeText(this, "页面暂不可用：" + target.getSimpleName(), Toast.LENGTH_SHORT).show(); }
    }

    private void showTab(int tab) {
        activeTab = tab;
        page.removeAllViews();
        String[] titles = {"运行控制台", "任务中心", "策略配置", "识别与记录", "应用设置"};
        pageTitle.setText(titles[tab]);
        if (tab == 0) {
            addCard("游戏连接", "先确认游戏处于前台，再启动画面识别。未验证前不会自动执行任务。", "启动屏幕识别", () -> requestCapture());
            addCard("停止屏幕识别", "释放当前屏幕采集会话；不会退出游戏。", "停止识别", () -> stopCapture());
            addCard("当前运行状态", "识别与任务执行状态会在接入实时管线后显示。", "查看观测数据", () -> launch(ObservationDashboardActivity.class));
            addSection("快捷入口", "按用途进入独立功能页面");
            addCard("自动刷取计划", "目标道具、数量、路线与掉落核验。", "打开任务计划", () -> launch(FarmPlanActivity.class));
            addCard("装备与武器筛选", "按品质、星数和词条设置目标。", "设置筛选条件", () -> launch(EquipmentTargetActivity.class));
            addCard("悬浮控制面板", "缩小、贴边或隐藏面板，不主动停止识别服务。", "打开悬浮面板功能", () -> launch(MainActivity.class));
        } else if (tab == 1) {
            addSection("任务分类", "把任务选择与运行参数分开管理");
            addCard("原版 WVD 任务目录", "浏览已导入的任务定义；未完成 Android 适配的任务会标记待审核。", "浏览任务目录", () -> launch(TaskCatalogActivity.class));
            addCard("指定道具刷取", "配置道具目标数量和刷取计划。", "创建刷取计划", () -> launch(FarmPlanActivity.class));
            addCard("装备 / 武器定向刷取", "设置品质、星级和必需词条。", "设置装备目标", () -> launch(EquipmentTargetActivity.class));
        } else if (tab == 2) {
            addSection("战斗与行动", "高级策略默认折叠，避免首屏拥挤");
            addCard("战斗规则", "角色技能、目标选择、行动顺序与恢复策略。", "编辑战斗规则", () -> launch(CombatRuleEditorActivity.class));
            addCard("离线学习", "查看识别样本与策略候选，审核后再启用。", "查看学习记录", () -> launch(OfflineLearningActivity.class));
            addCard("安全原则", "识别置信度不足、游戏失焦或截图过期时暂停动作。", null, () -> {});
        } else if (tab == 3) {
            addSection("识别与本地数据", "观察结果与真实游戏动作分开记录");
            addCard("实时观测面板", "查看 OCR、游戏状态识别与截图时间。", "打开观测数据", () -> launch(ObservationDashboardActivity.class));
            addCard("中文 OCR 测试", "支持简体与繁体识别验证。", "打开 OCR 页面", () -> launch(ChineseOcrActivity.class));
            addCard("Wiki 图鉴", "查看游戏资料与装备词条数据库。", "打开图鉴", () -> launch(WikiCatalogActivity.class));
        } else {
            addSection("连接与应用", "首次授权后尽量避免重复打扰");
            addCard("识别权限", "屏幕捕获需要 Android 系统授权；运行期间不重复请求授权。", "启动识别授权", () -> requestCapture());
            addCard("停止屏幕识别", "停止采集服务并释放本次授权会话。", "停止识别", () -> stopCapture());
            addCard("旧版工具入口", "保留原有功能作为迁移过渡入口。", "打开旧版工具", () -> launch(MainActivity.class));
            addCard("版本与验证", "只有构建成功、APK 校验通过的版本才会标记为可下载。", null, () -> {});
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CAPTURE && resultCode == RESULT_OK && data != null) {
            Intent service = new Intent(this, ScreenCaptureService.class);
            service.putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, resultCode);
            service.putExtra(ScreenCaptureService.EXTRA_RESULT_DATA, data);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(service); else startService(service);
        }
    }
}
