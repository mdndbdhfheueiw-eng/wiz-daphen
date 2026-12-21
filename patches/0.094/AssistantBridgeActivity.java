package com.wvdpocket;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.net.Uri;

/**
 * Free-account handoff to the user's installed ChatGPT/Claude app or browser.
 * No API keys, paid API calls, embedded webview login, or background data transfer.
 */
public final class AssistantBridgeActivity extends Activity {
    private static final String CHATGPT = "https://chatgpt.com/";
    private static final String CLAUDE = "https://claude.ai/";
    private static final String HANDOFF =
        "请协助继续开发 WVD Pocket。先阅读 GitHub 仓库 CLAUDE.md、" +
        "docs/HANDOFF_TO_CLAUDE_0.093.md、docs/VERIFICATION_STATUS_0.093.md。" +
        "请区分已实现、已测试、未验证和未实现；不要编造真机测试或构建结果。" +
        "优先审查 Android 上游任务解析、路线执行安全门、屏幕识别和执行后验证。" +
        "仓库：https://github.com/mdndbdhfheueiw-eng/wiz-daphen " +
        "分支：codex/fix-emulator-tcg-smoke-0.093";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(13,17,27));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(40,40,40,40);
        root.setBackgroundColor(Color.rgb(13,17,27));
        TextView title = new TextView(this);
        title.setText("GPT / Claude 免费账户通道");
        title.setTextColor(Color.WHITE);
        title.setTextSize(22);
        title.setPadding(0,0,0,24);
        root.addView(title);
        TextView info = new TextView(this);
        info.setText("使用手机上自己的 ChatGPT 或 Claude 免费账户。按钮会打开官方应用（如已安装）或浏览器；不会调用付费 API，也不会读取或保存账号密码。免费额度由各平台账户规则决定。");
        info.setTextColor(Color.LTGRAY);
        info.setTextSize(15);
        root.addView(info);
        addButton(root, "打开 ChatGPT", () -> open(CHATGPT));
        addButton(root, "打开 Claude", () -> open(CLAUDE));
        addButton(root, "复制 / 分享项目交接提示", this::shareHandoff);
        setContentView(root);
    }

    private void addButton(LinearLayout root, String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = 22;
        root.addView(b, lp);
        b.setOnClickListener(v -> action.run());
    }

    private void open(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (Exception e) { Toast.makeText(this, "无法打开链接，请检查浏览器", Toast.LENGTH_LONG).show(); }
    }

    private void shareHandoff() {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, "WVD Pocket 项目交接");
        send.putExtra(Intent.EXTRA_TEXT, HANDOFF);
        startActivity(Intent.createChooser(send, "发送给 ChatGPT 或 Claude"));
    }
}
