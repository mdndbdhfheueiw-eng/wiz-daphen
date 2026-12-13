package com.wvdpocket;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;

public class WikiCatalogActivity extends Activity {
    private WikiCatalogStore store;private EditText query;private Spinner category;private TextView output;
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);store=new WikiCatalogStore(this);ScrollView scroll=new ScrollView(this);LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(24,24,24,24);scroll.addView(root);
        TextView title=new TextView(this);title.setText("巫术达芙妮 Wiki 图鉴");title.setTextSize(22);root.addView(title);
        TextView note=new TextView(this);note.setText("资料来自中文 Wiki 社区数据表，非官方数据库。导入后可离线搜索；条目默认标记为未核验，不能直接作为自动操作依据。无可靠图片时不显示其他游戏或近似图。");root.addView(note);
        category=new Spinner(this);category.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"全部","装备","强化装备","装备词条","道具"}));root.addView(category);
        query=new EditText(this);query.setSingleLine(true);query.setHint("搜索中文名 / 日文原名 / 属性");root.addView(query);
        Button search=new Button(this);search.setText("搜索本地图鉴");search.setOnClickListener(v->search());root.addView(search);
        Button sync=new Button(this);sync.setText("联网同步 Wiki 数据表");sync.setOnClickListener(v->sync());root.addView(sync);
        output=new TextView(this);output.setText("本地条目数："+store.countEntries());output.setTextIsSelectable(true);root.addView(output);setContentView(scroll);
    }
    private String categoryValue(){switch(category.getSelectedItemPosition()){case 1:return "equipment";case 2:return "equipment_enhanced";case 3:return "equipment_skill";case 4:return "item";default:return "all";}}
    private void search(){List<WikiCatalogStore.Entry> rows=store.search(categoryValue(),query.getText().toString(),50);StringBuilder b=new StringBuilder("结果 ").append(rows.size()).append(" 条\n\n");
        for(WikiCatalogStore.Entry e:rows){b.append(e.nameZh);if(e.nameOriginal!=null&&!e.nameOriginal.isEmpty())b.append(" / ").append(e.nameOriginal);b.append("\n类别：").append(e.category).append(" · 状态：").append(e.verified).append("\n来源：").append(e.sourceUrl).append("\n数据：").append(e.rawFields).append("\n\n");}output.setText(b.toString());}
    private void sync(){output.setText("正在连接 Wiki 数据源…");new Thread(()->{int total=0;StringBuilder errors=new StringBuilder();
        for(WikiCatalogSync.Source source:WikiCatalogSync.SOURCES){try{total+=WikiCatalogSync.syncPage(this,source);}catch(Exception ex){errors.append(source.title).append("：").append(ex.getClass().getSimpleName()).append("\n");}}
        final int count=total;final String err=errors.toString();runOnUiThread(()->{output.setText("本次导入 "+count+" 行；本地总条目 "+store.countEntries()+"\n"+(err.isEmpty()?"全部数据表导入完成。":"部分数据表无法导入：\n"+err)+"\n所有条目仍标记为未核验。");Toast.makeText(this,"Wiki 同步结束",Toast.LENGTH_SHORT).show();});
    }).start();}
    @Override protected void onDestroy(){if(store!=null)store.close();super.onDestroy();}
}
