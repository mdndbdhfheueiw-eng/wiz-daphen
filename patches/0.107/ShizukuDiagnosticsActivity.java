package com.wvdpocket;

import android.app.Activity;
import android.os.Bundle;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import rikka.shizuku.Shizuku;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Read-only Shizuku smoke test. It never taps, swipes, installs, or changes settings.
 */
public final class ShizukuDiagnosticsActivity extends Activity {
    private static final int REQUEST_CODE = 107;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private TextView status;
    private Button checkButton;

    private final Shizuku.OnRequestPermissionResultListener permissionListener =
            (requestCode, grantResult) -> {
                if (requestCode == REQUEST_CODE) {
                    if (grantResult == PackageManager.PERMISSION_GRANTED) {
                        runReadOnlyProbe();
                    } else {
                        showStatus("Shizuku 权限未授予。没有执行任何命令。");
                    }
                }
            };

    private final Runnable binderReceived = () -> runOnUiThread(this::refreshStatus);
    private final Runnable binderDead = () -> runOnUiThread(
            () -> showStatus("Shizuku 连接已断开。请先恢复 Shizuku 服务。"));

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
        Shizuku.addRequestPermissionResultListener(permissionListener);
        Shizuku.addBinderReceivedListener(binderReceived);
        Shizuku.addBinderDeadListener(binderDead);
        refreshStatus();
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("Shizuku 实机连接检查");
        title.setTextSize(22);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView note = new TextView(this);
        note.setText("只读取连接状态、UID、Android 版本和设备型号。不会点击游戏、滑动、安装应用或修改系统设置。");
        note.setTextSize(15);
        note.setPadding(0, dp(12), 0, dp(16));
        root.addView(note);

        status = new TextView(this);
        status.setTextSize(15);
        status.setTextIsSelectable(true);
        root.addView(status);

        checkButton = new Button(this);
        checkButton.setText("运行只读检查");
        checkButton.setOnClickListener(v -> requestOrRun());
        root.addView(checkButton);

        Button close = new Button(this);
        close.setText("返回");
        close.setOnClickListener(v -> finish());
        root.addView(close);
        setContentView(scroll);
    }

    private void refreshStatus() {
        boolean online;
        try {
            online = Shizuku.pingBinder();
        } catch (Throwable error) {
            online = false;
        }
        if (!online) {
            showStatus("状态：未连接到 Shizuku Binder。");
            return;
        }
        try {
            int permission = Shizuku.checkSelfPermission();
            int uid = Shizuku.getUid();
            showStatus("状态：Shizuku Binder 在线\n应用授权：" +
                    (permission == PackageManager.PERMISSION_GRANTED ? "已授权" : "未授权") +
                    "\n执行身份 UID：" + uid + (uid == 2000 ? "（ADB Shell）" :
                    uid == 0 ? "（Root）" : "（其他身份）"));
        } catch (Throwable error) {
            showStatus("Binder 在线，但读取授权/身份失败：" + error.getClass().getSimpleName());
        }
    }

    private void requestOrRun() {
        if (!Shizuku.pingBinder()) {
            showStatus("Shizuku Binder 不在线。没有执行命令。");
            return;
        }
        try {
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                runReadOnlyProbe();
            } else {
                showStatus("正在请求 Shizuku 授权……");
                Shizuku.requestPermission(REQUEST_CODE);
            }
        } catch (Throwable error) {
            showStatus("无法检查 Shizuku 授权：" + error.getClass().getSimpleName());
        }
    }

    private void runReadOnlyProbe() {
        checkButton.setEnabled(false);
        showStatus("正在执行只读检查……");
        worker.execute(() -> {
            String result;
            Process process = null;
            try {
                if (!Shizuku.pingBinder() ||
                        Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                    throw new SecurityException("Shizuku 不在线或授权已失效");
                }
                // Static, read-only commands only. No user-provided shell text is accepted.
                process = Shizuku.newProcess(new String[]{
                        "sh", "-c",
                        "id; printf 'ANDROID_RELEASE='; getprop ro.build.version.release; " +
                        "printf 'DEVICE_MODEL='; getprop ro.product.model"
                }, null, null);
                StringBuilder output = new StringBuilder();
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append('\n');
                }
                boolean finished = process.waitFor(8, TimeUnit.SECONDS);
                if (!finished) {
                    process.destroy();
                    throw new IllegalStateException("只读命令超时");
                }
                int exit = process.exitValue();
                result = "只读命令退出码：" + exit + "\n" + output;
                if (exit != 0) result += "\n检查未通过。";
                else result += "\n只读检查通过。";
            } catch (Throwable error) {
                result = "只读检查失败：" + error.getClass().getSimpleName() +
                        (error.getMessage() == null ? "" : "\n" + error.getMessage());
            } finally {
                if (process != null) process.destroy();
            }
            final String finalResult = result;
            runOnUiThread(() -> {
                showStatus(finalResult);
                checkButton.setEnabled(true);
            });
        });
    }

    private void showStatus(String value) {
        if (status != null) status.setText(value);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener);
        Shizuku.removeBinderReceivedListener(binderReceived);
        Shizuku.removeBinderDeadListener(binderDead);
        worker.shutdownNow();
        super.onDestroy();
    }
}
