package com.wvdpocket;
import android.app.Activity;import android.os.Bundle;import android.content.ContentValues;import android.database.sqlite.SQLiteDatabase;import android.widget.*;import java.util.*;
/** Daphne-specific equipment target criteria editor. It stores filters only; no inventory mutation is possible. */
public final class EquipmentTargetActivity extends Activity{
 private LocalLearningDbHelper helper;private EditText filterId,baseId,slot,star,affixCount,enhancement,capTier,effect,affixes,targetCount;private Spinner mode;private TextView status;
 @Override protected void onCreate(Bundle state){super.onCreate(state);helper=new LocalLearningDbHelper(this);ScrollView scroll=new ScrollView(this);LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(24,24,24,24);scroll.addView(root);
  TextView title=new TextView(this);title.setText("巫术达芙妮装备 / 武器定向筛选");title.setTextSize(22);root.addView(title);
  TextView note=new TextView(this);note.setText("颜色只表示加护条数：白0、绿1、蓝2、紫3、红4；星级独立影响加护能力值。此页只保存筛选条件，不会自动强化、改造、出售、分解或替换装备。");root.addView(note);
  filterId=field(root,"筛选方案 ID","例如 weapon_rare_01");baseId=field(root,"装备基底稳定 ID（可选）","equipment_base_id");slot=field(root,"装备部位 / 武器类别（可选）","slot_id");star=field(root,"星级（独立字段）","例如 3");affixCount=field(root,"加护条数 / 颜色映射（0-4）","例如 3（紫色）");enhancement=field(root,"强化等级","例如 10");capTier=field(root,"强度上限阶级（0-3）","例如 2");effect=field(root,"固定特效 ID（可选）","fixed_effect_id");affixes=field(root,"必需加护 ID（逗号分隔）","affix_a,affix_b");targetCount=field(root,"目标合格装备件数","例如 1");mode=new Spinner(this);mode.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"ALL","ANY"}));root.addView(mode);
  Button save=new Button(this);save.setText("保存筛选方案到本地 SQLite");save.setOnClickListener(v->save());root.addView(save);status=new TextView(this);status.setText("尚未保存；当前没有接入装备识别或自动获取。");root.addView(status);setContentView(scroll);
 }
 private EditText field(LinearLayout root,String label,String hint){TextView t=new TextView(this);t.setText(label);root.addView(t);EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);root.addView(e);return e;}
 private Integer optionalInt(EditText e){String s=e.getText().toString().trim();if(s.isEmpty())return null;try{return Integer.valueOf(s);}catch(Exception x){return Integer.MIN_VALUE;}}
 private void save(){String id=filterId.getText().toString().trim();if(id.isEmpty()){status.setText("保存失败：筛选方案 ID 不能为空。");return;}Integer st=optionalInt(star),ac=optionalInt(affixCount),en=optionalInt(enhancement),ct=optionalInt(capTier),tc=optionalInt(targetCount);if(bad(st)||bad(ac)||bad(en)||bad(ct)||bad(tc)|| (st!=null&&st<0)||(ac!=null&&(ac<0||ac>4))||(en!=null&&en<0)||(ct!=null&&(ct<0||ct>3))||tc==null||tc<=0){status.setText("保存失败：数值无效。星级/强化等级须为非负数，加护条数0-4，强度上限0-3，目标件数须大于0。");return;}
  ContentValues v=new ContentValues();v.put("filter_id",id);put(v,"base_id",baseId);put(v,"slot_id",slot);if(st!=null)v.put("star_rating",st);if(ac!=null)v.put("affix_count",ac);if(en!=null)v.put("enhancement_level",en);if(ct!=null)v.put("cap_tier",ct);put(v,"fixed_effect_id",effect);put(v,"required_affixes",affixes);v.put("affix_mode",String.valueOf(mode.getSelectedItem()));v.put("target_count",tc);v.put("updated_at",System.currentTimeMillis());long r=helper.getWritableDatabase().insertWithOnConflict("equipment_filters",null,v,SQLiteDatabase.CONFLICT_REPLACE);status.setText(r>=0?"筛选条件已保存。未接入装备图像识别；不符合条件的装备不会被处理。":"保存失败。");
 }
 private boolean bad(Integer n){return n!=null&&n==Integer.MIN_VALUE;}private void put(ContentValues v,String key,EditText e){String s=e.getText().toString().trim();if(!s.isEmpty())v.put(key,s);}
 @Override protected void onDestroy(){if(helper!=null)helper.close();super.onDestroy();}
}
