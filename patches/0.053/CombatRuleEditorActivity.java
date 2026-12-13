package com.wvdpocket;

import android.app.Activity;
import android.os.Bundle;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.UUID;

/** Basic local rule editor. Rules default to disabled and are proposals only. */
public class CombatRuleEditorActivity extends Activity {
    private EditText actor, skill, target, monster, priority, allyHp, minSp, minMp, spCost, mpCost,
            reserveSp, reserveMp, maxUses, cooldown, confidence;
    private CheckBox enabled;
    private Spinner fallback;
    private CombatRuleStore store;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        store = new CombatRuleStore(this);
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(24,24,24,24); scroll.addView(root);
        TextView title = new TextView(this); title.setText("战斗规则配置"); title.setTextSize(22); root.addView(title);
        TextView note = new TextView(this); note.setText("当前使用稳定 ID 输入角色、技能和目标；图鉴名称选择器尚未接入。规则默认停用，启用后也只生成动作建议，不会点击游戏。识别未知或置信度不足时会暂停。"); root.addView(note);
        actor=field(root,"角色稳定 ID（必填）","actor_id",InputType.TYPE_CLASS_TEXT);
        skill=field(root,"技能稳定 ID（必填）","skill_id",InputType.TYPE_CLASS_TEXT);
        target=field(root,"目标 ID / 目标选择器","enemy_front",InputType.TYPE_CLASS_TEXT);
        monster=field(root,"怪物类型 ID（留空表示不限）","",InputType.TYPE_CLASS_TEXT);
        priority=field(root,"规则优先级","10",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_SIGNED);
        allyHp=field(root,"我方 HP 百分比低于等于此值时触发","100",InputType.TYPE_CLASS_NUMBER);
        minSp=field(root,"最低 SP","0",InputType.TYPE_CLASS_NUMBER); minMp=field(root,"最低 MP","0",InputType.TYPE_CLASS_NUMBER);
        spCost=field(root,"技能 SP 消耗","0",InputType.TYPE_CLASS_NUMBER); mpCost=field(root,"技能 MP 消耗","0",InputType.TYPE_CLASS_NUMBER);
        reserveSp=field(root,"保留 SP","0",InputType.TYPE_CLASS_NUMBER); reserveMp=field(root,"保留 MP","0",InputType.TYPE_CLASS_NUMBER);
        maxUses=field(root,"每场最多使用次数（0=不限）","0",InputType.TYPE_CLASS_NUMBER);
        cooldown=field(root,"冷却毫秒","0",InputType.TYPE_CLASS_NUMBER);
        confidence=field(root,"最低识别置信度（默认 0.90）","0.90",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        TextView fbLabel=new TextView(this); fbLabel.setText("资源不足时的回退"); root.addView(fbLabel);
        fallback=new Spinner(this); fallback.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"跳过","普通攻击"})); root.addView(fallback);
        enabled=new CheckBox(this); enabled.setText("保存后启用此规则（默认关闭）"); enabled.setChecked(false); root.addView(enabled);
        Button save=new Button(this); save.setText("保存到本地 SQLite"); save.setOnClickListener(v -> saveRule()); root.addView(save);
        TextView count=new TextView(this); count.setText("已保存规则数："+store.countRules()); root.addView(count);
        setContentView(scroll);
    }

    private EditText field(LinearLayout root,String label,String hint,int inputType) {
        TextView l=new TextView(this); l.setText(label); root.addView(l);
        EditText e=new EditText(this); e.setSingleLine(true); e.setHint(hint); e.setInputType(inputType); root.addView(e); return e;
    }
    private int number(EditText e,int fallbackValue) { try { return Integer.parseInt(e.getText().toString().trim()); } catch(Exception ex) { return fallbackValue; } }
    private double decimal(EditText e,double fallbackValue) { try { return Double.parseDouble(e.getText().toString().trim()); } catch(Exception ex) { return fallbackValue; } }
    private void saveRule() {
        String actorId=actor.getText().toString().trim(), skillId=skill.getText().toString().trim();
        if(actorId.isEmpty()||skillId.isEmpty()) { Toast.makeText(this,"角色稳定 ID 和技能稳定 ID 必填",Toast.LENGTH_LONG).show(); return; }
        String id="rule_"+UUID.randomUUID().toString();
        CombatRuleEngine.Rule rule=new CombatRuleEngine.Rule(id,actorId,skillId,target.getText().toString().trim(),
                monster.getText().toString().trim(),"",number(priority,10),Math.max(0,Math.min(100,number(allyHp,100))),
                number(minSp,0),number(minMp,0),number(spCost,0),number(mpCost,0),number(reserveSp,0),number(reserveMp,0),
                Math.max(0,number(maxUses,0)),Math.max(0,number(cooldown,0)),Math.max(0.0,Math.min(1.0,decimal(confidence,0.90))),
                fallback.getSelectedItemPosition()==1?CombatRuleEngine.Fallback.BASIC_ATTACK:CombatRuleEngine.Fallback.SKIP,enabled.isChecked());
        store.saveProfile("default","默认战斗规则",null,null);
        long result=store.saveRule("default",rule);
        Toast.makeText(this,result<0?"保存失败":(enabled.isChecked()?"规则已保存并启用":"规则已保存，保持停用"),Toast.LENGTH_LONG).show();
    }
    @Override protected void onDestroy() { if(store!=null) store.close(); super.onDestroy(); }
}
