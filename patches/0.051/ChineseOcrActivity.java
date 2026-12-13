package com.wvdpocket;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions;

import java.io.IOException;

/** Manual screenshot OCR. Raw text is preserved; it is never used to trigger game actions. */
public class ChineseOcrActivity extends Activity {
    private static final int REQUEST_IMAGE = 5101;
    private TextView output;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(24,24,24,24);
        TextView title = new TextView(this); title.setText("游戏截图中文识别"); title.setTextSize(22); root.addView(title);
        TextView note = new TextView(this); note.setText("支持中文字符识别；保留原始输出，不自动进行简体/繁体转换。OCR 结果必须人工复核，当前不会驱动游戏操作。"); root.addView(note);
        Button choose = new Button(this); choose.setText("选择截图"); choose.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_GET_CONTENT); i.setType("image/*");
            startActivityForResult(Intent.createChooser(i, "选择游戏截图"), REQUEST_IMAGE);
        }); root.addView(choose);
        ScrollView scroll = new ScrollView(this); output = new TextView(this); output.setTextIsSelectable(true); output.setPadding(0,20,0,0); scroll.addView(output);
        root.addView(scroll, new LinearLayout.LayoutParams(-1,0,1)); setContentView(root);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_IMAGE || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData(); output.setText("正在识别…");
        try {
            InputImage image = InputImage.fromFilePath(this, uri);
            TextRecognizer recognizer = TextRecognition.getClient(new ChineseTextRecognizerOptions.Builder().build());
            recognizer.process(image)
                    .addOnSuccessListener(result -> {
                        String raw = result.getText();
                        output.setText(raw == null || raw.trim().isEmpty() ? "未识别到文本（unknown）" : raw);
                        boolean enabled = getSharedPreferences("wvd-pocket", MODE_PRIVATE).getBoolean("learning_collection_enabled", false);
                        if (enabled && raw != null && !raw.trim().isEmpty()) {
                            LocalLearningDbHelper db = new LocalLearningDbHelper(this);
                            try { db.recordObservation(true, "manual_screenshot_chinese_ocr", raw, null, 0.0, "raw text; confidence not calibrated; human review required"); }
                            finally { db.close(); }
                        }
                    })
                    .addOnFailureListener(error -> output.setText("识别失败：" + error.getClass().getSimpleName()))
                    .addOnCompleteListener(task -> recognizer.close());
        } catch (IOException error) { output.setText("无法读取所选图片：" + error.getMessage()); }
    }
}
