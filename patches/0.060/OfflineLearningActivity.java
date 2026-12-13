package com.wvdpocket;
import android.app.Activity;import android.os.Bundle;import android.widget.Button;import android.widget.LinearLayout;import android.widget.ScrollView;import android.widget.TextView;import java.util.List;
/** Review-only offline learning console. Approval never activates a live combat rule. */
public class OfflineLearningActivity extends Activity{
 private OfflineLearningStore store;private LinearLayout root;private TextView status;
 @Override protected void onCreate(Bundle state){super.onCreate(state);store=new OfflineLearningStore(this);ScrollView scroll=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(24,24,24,24);scroll.addView(root);
  TextView title=new TextView(this);title.setText("离线学习与策略候选");title.setTextSize(22);root.addView(title);
  TextView note=new TextView(this);note.setText("只分析已标注且高置信度的怪物/行动结果。未知样本排除；候选必须人工审核。审核通过也只标记为待手动导出，不会自动写入实时规则。");root.addView(note);
  Button analyze=new Button(this);analyze.setText("分析本地战斗记录");analyze.setOnClickListener(v->{OfflineLearningStore.Result r=store.analyzeAndSave();status.setText("有效样本："+r.samples+"；新增待审核候选："+r.candidates);renderCandidates();});root.addView(analyze);
  status=new TextView(this);status.setText("待审核候选："+store.candidates().size());root.addView(status);renderCandidates();setContentView(scroll);
 }
 private void renderCandidates(){while(root.getChildCount()>4)root.removeViewAt(4);List<OfflineLearningStore.CandidateRow> rows=store.candidates();for(OfflineLearningStore.CandidateRow row:rows){TextView t=new TextView(this);t.setText("候选 #"+row.id+"\n"+row.json);root.addView(t);Button approve=new Button(this);approve.setText("审核通过（仅待手动导出）");approve.setOnClickListener(v->{store.review(row.id,true);renderCandidates();});root.addView(approve);Button reject=new Button(this);reject.setText("拒绝候选");reject.setOnClickListener(v->{store.review(row.id,false);renderCandidates();});root.addView(reject);}}
 @Override protected void onDestroy(){if(store!=null)store.close();super.onDestroy();}
}
