package com.wvdpocket;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Free-plan AI handoff. Uses Android Sharesheet so the user can select an
 * installed official ChatGPT or Claude app. No API key, scraping, or account
 * session reuse. The user reviews and sends the message, then returns the
 * answer manually because Android apps are sandboxed from each other's chats.
 */
public final class AiAssistantHandoffActivity extends Activity {
    private EditText preview;
    private EditText replyInput;
    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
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
        acceptIncomingShare(getIntent());

        TextView title = new TextView(this);
        title.setText("免费 AI 助手通道");
        title.setTextSize(22);
        title.setGravity(Gravity.START);
        root.addView(title);

        TextView explanation = new TextView(this);
        explanation.setText("使用你手机里 ChatGPT 或 Claude 官方 App 自带的免费额度。这里不要求 API Key，也不会产生本应用的模型 API 费用。\n\n点击分享后，在系统分享面板选择 ChatGPT 或 Claude；检查内容并在对方 App 内手动发送。AI 回复后复制，再回到 WVD Pocket。由于 Android 应用隔离，本应用不能偷偷读取另一款 App 的对话，也不能绕过其免费额度限制。");
        explanation.setTextSize(14);
        explanation.setPadding(0, dp(12), 0, dp(16));
        root.addView(explanation);

        preview = new EditText(this);
        preview.setTextSize(12);
        preview.setMinLines(12);
        preview.setGravity(Gravity.TOP | Gravity.START);
        preview.setText(buildCurrentPrompt());
        root.addView(preview, new LinearLayout.LayoutParams(-1, dp(300)));

        Button refresh = new Button(this);
        refresh.setText("刷新本机诊断记录");
        refresh.setAllCaps(false);
        root.addView(refresh);
        refresh.setOnClickListener(v -> preview.setText(buildCurrentPrompt()));

        Button copy = new Button(this);
        copy.setText("复制诊断提示");
        copy.setAllCaps(false);
        root.addView(copy);
        copy.setOnClickListener(v -> {
            ClipboardManager manager = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            manager.setPrimaryClip(ClipData.newPlainText("WVD Pocket diagnostic", preview.getText().toString()));
            Toast.makeText(this, "已复制；可以切换到 ChatGPT 或 Claude 粘贴。", Toast.LENGTH_LONG).show();
        });

        Button share = new Button(this);
        share.setText("分享给 ChatGPT / Claude");
        share.setAllCaps(false);
        root.addView(share);
        share.setOnClickListener(v -> {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_SUBJECT, "WVD Pocket 运行诊断");
            send.putExtra(Intent.EXTRA_TEXT, preview.getText().toString());
            try {
                startActivity(Intent.createChooser(send, "选择 ChatGPT 或 Claude"));
            } catch (Exception error) {
                Toast.makeText(this, "系统分享面板无法打开；请先复制内容，再手动打开 AI App。", Toast.LENGTH_LONG).show();
            }
        });

        TextView returnNote = new TextView(this);
        returnNote.setText("返回方式：在 ChatGPT / Claude 中复制回复，再回到 WVD Pocket 或本对话粘贴。AI 建议必须先检查，不会自动成为游戏操作命令。");
        returnNote.setTextSize(13);
        returnNote.setPadding(0, dp(14), 0, dp(8));
        root.addView(returnNote);

        TextView replyTitle = new TextView(this);
        replyTitle.setText("从 AI App 返回的建议");
        replyTitle.setTextSize(17);
        replyTitle.setPadding(0, dp(12), 0, dp(8));
        root.addView(replyTitle);

        replyInput = new EditText(this);
        replyInput.setGravity(Gravity.TOP | Gravity.START);
        replyInput.setMinLines(5);
        replyInput.setText(getSharedPreferences("wvd-pocket-ai", MODE_PRIVATE)
                .getString("last_ai_handoff_response", ""));
        root.addView(replyInput, new LinearLayout.LayoutParams(-1, dp(180)));

        Button saveReply = new Button(this);
        saveReply.setText("保存 AI 回复到本机");
        saveReply.setAllCaps(false);
        root.addView(saveReply);
        saveReply.setOnClickListener(v -> {
            String response = replyInput.getText().toString();
            getSharedPreferences("wvd-pocket-ai", MODE_PRIVATE).edit()
                    .putString("last_ai_handoff_response", response)
                    .putLong("last_ai_handoff_response_at", System.currentTimeMillis())
                    .apply();
            Toast.makeText(this, "AI 回复已保存到本机。", Toast.LENGTH_SHORT).show();
        });
    }

    private void acceptIncomingShare(Intent intent) {
        if (intent == null || !Intent.ACTION_SEND.equals(intent.getAction())
                || intent.getType() == null || !intent.getType().startsWith("text/plain")) return;
        CharSequence shared = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
        if (shared == null) return;
        String response = shared.toString();
        if (response.length() > 20000) response = response.substring(0, 20000) + "\n[truncated]";
        getSharedPreferences("wvd-pocket-ai", MODE_PRIVATE).edit()
                .putString("last_ai_handoff_response", response)
                .putLong("last_ai_handoff_response_at", System.currentTimeMillis())
                .apply();
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        acceptIncomingShare(intent);
        if (replyInput != null) {
            replyInput.setText(getSharedPreferences("wvd-pocket-ai", MODE_PRIVATE)
                    .getString("last_ai_handoff_response", ""));
        }
    }

    private String buildCurrentPrompt() {
        android.content.SharedPreferences prefs = getSharedPreferences("wvd-pocket", MODE_PRIVATE);
        boolean running = prefs.getBoolean("live_ocr_running", false);
        long lastAt = prefs.getLong("last_live_ocr_at", 0L);
        String ocr = prefs.getString("last_live_ocr_text", "");
        String state = prefs.getString("last_live_game_state", "");
        String error = prefs.getString("last_live_ocr_error", "");
        String version = "unknown";
        try {
            version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception ignored) { }
        return AiAssistantHandoffPayload.build(version, running, lastAt, ocr, state, error);
    }
}
