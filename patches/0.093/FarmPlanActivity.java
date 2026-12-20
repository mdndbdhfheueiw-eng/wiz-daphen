package com.wvdpocket;
import android.app.Activity;import android.os.Bundle;import android.content.ContentValues;import android.database.sqlite.SQLiteDatabase;import android.widget.*;import java.util.*;
/** Name-first target editor. It stores the selected catalog key, never asks the user to invent an item ID. */
public final class FarmPlanActivity extends Activity{
 private LocalLearningDbHelper helper;private WikiCatalogStore catalog;private EditText itemName,target,current,slots,sourceId;private CheckBox inventoryKnown,unlocked,available,verified,storyChoice,purchaseAuthorized;private Spinner sourceType,candidateSpinner;private TextView result;
 private String resolvedItemKey;private ItemIdentityResolver.Result lastResolution;private final List<ItemIdentityResolver.RankedCandidate> selectable=new ArrayList<>();
 private final String[] types={"UNKNOWN","MONSTER_DROP","CHEST","GATHERING","QUEST","PURCHASE","EXCHANGE","CRAFT"};
 @Override protected void onCreate(Bundle state){super.onCreate(state);helper=new LocalLearningDbHelper(this);catalog=new WikiCatalogStore(this);ScrollView scroll=new ScrollView(this);LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(24,24,24,24);scroll.addView(root);
  TextView title=new TextView(this);title.setText("按名称设置指定道具目标");title.setTextSize(22);root.addView(title);
  TextView note=new TextView(this);note.setText("输入中文、日文或英文名称后匹配本地图鉴。唯一高置信度匹配才会自动绑定；歧义必须由你选择。绑定的是本地目录键，不冒充游戏原始 ID。请先在 Wiki 图鉴页面同步数据。");root.addView(note);
  itemName=field(root,"道具名称（不需要填写 ID）","例如：回复药 / 日文名称 / English name");
  Button resolve=new Button(this);resolve.setText("识别名称并匹配图鉴");resolve.setOnClickListener(v->resolveName());root.addView(resolve);
  candidateSpinner=new Spinner(this);root.addView(candidateSpinner);
  Button confirm=new Button(this);confirm.setText("确认当前候选（仅歧义时使用）");confirm.setOnClickListener(v->confirmCandidate());root.addView(confirm);
  target=field(root,"目标最终持有总量","例如 50");current=field(root,"当前持有数量（人工确认）","例如 12");slots=field(root,"背包空位","例如 8");inventoryKnown=check(root,"库存数量已核对（默认不勾选）",false);
  sourceId=field(root,"来源 ID（无已核验来源可留空）","source_id");sourceType=new Spinner(this);sourceType.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,types));root.addView(sourceType);
  unlocked=check(root,"来源章节/地图已解锁",false);available=check(root,"来源当前可用",false);verified=check(root,"来源有可追溯核验证据",false);storyChoice=check(root,"涉及剧情/奖励分支（必须排除）",false);purchaseAuthorized=check(root,"用户明确授权购买（默认不勾选）",false);
  Button save=new Button(this);save.setText("保存目标到本地 SQLite");save.setOnClickListener(v->save());root.addView(save);
  Button evaluate=new Button(this);evaluate.setText("评估缺口与来源（只规划）");evaluate.setOnClickListener(v->evaluate());root.addView(evaluate);
  result=new TextView(this);result.setText("尚未识别名称");root.addView(result);setContentView(scroll);
 }
 private EditText field(LinearLayout root,String label,String hint){TextView t=new TextView(this);t.setText(label);root.addView(t);EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);root.addView(e);return e;}
 private CheckBox check(LinearLayout root,String text,boolean checked){CheckBox c=new CheckBox(this);c.setText(text);c.setChecked(checked);root.addView(c);return c;}
 private int number(EditText e){try{return Integer.parseInt(e.getText().toString().trim());}catch(Exception x){return -1;}}
 private void resolveName(){
  resolvedItemKey=null;String query=itemName.getText().toString();lastResolution=catalog.resolveName(query);selectable.clear();
  if(lastResolution.status==ItemIdentityResolver.Status.MATCHED){resolvedItemKey=lastResolution.best.candidate.internalKey;result.setText("唯一匹配成功： "+lastResolution.best.candidate.displayName()+"\n内部目录键："+resolvedItemKey+"\n匹配分数："+lastResolution.best.score+"\n来源："+lastResolution.best.candidate.sourceId+"\n注意：来源数据仍需游戏内核验；未发现可靠原始 ID 时不会伪造。");}
  else if(lastResolution.status==ItemIdentityResolver.Status.AMBIGUOUS){selectable.addAll(lastResolution.ranked);List<String> labels=new ArrayList<>();for(ItemIdentityResolver.RankedCandidate r:selectable)labels.add(r.candidate.displayName()+" ["+r.candidate.category+"] · "+String.format(Locale.ROOT,"%.2f",r.score));candidateSpinner.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,labels));result.setText("名称存在歧义，尚未绑定目标。请选择正确类别/名称后再按“确认当前候选”。\n候选数："+selectable.size());}
  else result.setText("图鉴中未找到可靠候选。不会生成目标 ID，也不会启动刷取。请先同步 Wiki 或补充经确认的别名。");
 }
 private void confirmCandidate(){
  int index=candidateSpinner.getSelectedItemPosition();if(lastResolution==null||lastResolution.status!=ItemIdentityResolver.Status.AMBIGUOUS||index<0||index>=selectable.size()){result.setText("当前没有可确认的歧义候选。");return;}
  ItemIdentityResolver.Candidate c=selectable.get(index).candidate;resolvedItemKey=c.internalKey;catalog.addUserConfirmedAlias(c.internalKey,itemName.getText().toString(),"user_confirmed");
  result.setText("已由你确认名称映射： "+c.displayName()+"\n本地目录键："+resolvedItemKey+"\n该名称已保存为用户确认别名。仍需独立核验游戏内物品身份。");
 }
 private FarmPlanEngine.Target readTarget(){int t=number(target),c=number(current),f=number(slots);List<FarmPlanEngine.Source> sources=new ArrayList<>();String sid=sourceId.getText().toString().trim();if(!sid.isEmpty()){FarmPlanEngine.SourceType type;try{type=FarmPlanEngine.SourceType.valueOf(String.valueOf(sourceType.getSelectedItem()));}catch(Exception e){type=FarmPlanEngine.SourceType.UNKNOWN;}sources.add(new FarmPlanEngine.Source(sid,type,unlocked.isChecked(),available.isChecked(),verified.isChecked(),storyChoice.isChecked(),purchaseAuthorized.isChecked()));}return new FarmPlanEngine.Target(resolvedItemKey,t,c,f,inventoryKnown.isChecked(),sources);}
 private void save(){FarmPlanEngine.Target t=readTarget();if(resolvedItemKey==null||resolvedItemKey.trim().isEmpty()){result.setText("保存失败：必须先通过名称识别并绑定唯一目录条目。");return;}if(t.targetTotal<=0||t.currentTotal<0||t.freeSlots<0){result.setText("保存失败：请填写有效目标数量、当前数量和空位数。");return;}ContentValues v=new ContentValues();v.put("item_id",resolvedItemKey);v.put("target_total",t.targetTotal);v.put("current_total",t.currentTotal);v.put("free_slots",t.freeSlots);v.put("inventory_known",t.inventoryKnown?1:0);String sid=sourceId.getText().toString().trim();v.put("source_id",sid.isEmpty()?null:sid);v.put("source_type",String.valueOf(sourceType.getSelectedItem()));v.put("source_unlocked",unlocked.isChecked()?1:0);v.put("source_available",available.isChecked()?1:0);v.put("source_verified",verified.isChecked()?1:0);v.put("story_choice",storyChoice.isChecked()?1:0);v.put("purchase_authorized",purchaseAuthorized.isChecked()?1:0);v.put("updated_at",System.currentTimeMillis());long n=helper.getWritableDatabase().insertWithOnConflict("farm_targets",null,v,SQLiteDatabase.CONFLICT_REPLACE);result.setText(n>=0?"已保存目标："+itemName.getText().toString()+"\n内部目录键："+resolvedItemKey+"\n保存到本地 SQLite；尚未执行任何游戏操作。":"保存失败，请检查输入。");}
 private void evaluate(){if(resolvedItemKey==null){result.setText("请先识别并确认道具名称。");return;}FarmPlanEngine.Decision d=FarmPlanEngine.evaluate(readTarget());result.setText("规划状态："+d.state+"\n缺少数量："+d.missing+"\n来源："+(d.sourceId==null?"无":d.sourceId)+"\n原因："+d.reason+"\n\n本页仅做规划，不会自动执行。");}
 @Override protected void onDestroy(){if(helper!=null)helper.close();if(catalog!=null)catalog.close();super.onDestroy();}
}
