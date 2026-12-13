package com.wvdpocket;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

/** Persists user-defined rule profiles and rules locally; it never enables rules by itself. */
public final class CombatRuleStore {
    private final LocalLearningDbHelper helper;
    public CombatRuleStore(Context context) { helper = new LocalLearningDbHelper(context); }

    public void saveProfile(String profileId, String name, String dungeonId, String monsterGroup) {
        long now = System.currentTimeMillis();
        ContentValues v = new ContentValues(); v.put("profile_id", profileId); v.put("name", name);
        v.put("dungeon_id", dungeonId); v.put("monster_group", monsterGroup); v.put("updated_at", now);
        v.put("created_at", now);
        helper.getWritableDatabase().insertWithOnConflict("rule_profiles", null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public long saveRule(String profileId, CombatRuleEngine.Rule r) {
        if (profileId == null || r == null || r.id == null || r.actorId == null || r.skillId == null) return -1;
        ContentValues v = new ContentValues();
        v.put("rule_id", r.id); v.put("profile_id", profileId); v.put("actor_id", r.actorId);
        v.put("skill_id", r.skillId); v.put("target_id", r.targetId); v.put("monster_type", r.monsterType);
        v.put("required_status", r.requiredStatus); v.put("priority", r.priority);
        v.put("ally_hp_at_or_below", r.allyHpAtOrBelow); v.put("min_sp", r.minSp); v.put("min_mp", r.minMp);
        v.put("skill_sp_cost", r.skillSpCost); v.put("skill_mp_cost", r.skillMpCost);
        v.put("reserve_sp", r.reserveSp); v.put("reserve_mp", r.reserveMp); v.put("max_uses", r.maxUses);
        v.put("cooldown_ms", r.cooldownMs); v.put("min_confidence", r.minConfidence);
        v.put("fallback", r.fallback.name()); v.put("enabled", r.enabled ? 1 : 0);
        v.put("updated_at", System.currentTimeMillis());
        return helper.getWritableDatabase().insertWithOnConflict("combat_rules", null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public List<CombatRuleEngine.Rule> loadRules(String profileId) {
        List<CombatRuleEngine.Rule> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().query("combat_rules", null, "profile_id=? AND enabled=1",
                new String[]{profileId}, null, null, "priority DESC, updated_at DESC")) {
            while (c.moveToNext()) {
                result.add(new CombatRuleEngine.Rule(c.getString(c.getColumnIndexOrThrow("rule_id")),
                        c.getString(c.getColumnIndexOrThrow("actor_id")), c.getString(c.getColumnIndexOrThrow("skill_id")),
                        c.getString(c.getColumnIndexOrThrow("target_id")), c.getString(c.getColumnIndexOrThrow("monster_type")),
                        c.getString(c.getColumnIndexOrThrow("required_status")), c.getInt(c.getColumnIndexOrThrow("priority")),
                        c.getInt(c.getColumnIndexOrThrow("ally_hp_at_or_below")), c.getInt(c.getColumnIndexOrThrow("min_sp")),
                        c.getInt(c.getColumnIndexOrThrow("min_mp")), c.getInt(c.getColumnIndexOrThrow("skill_sp_cost")),
                        c.getInt(c.getColumnIndexOrThrow("skill_mp_cost")), c.getInt(c.getColumnIndexOrThrow("reserve_sp")),
                        c.getInt(c.getColumnIndexOrThrow("reserve_mp")), c.getInt(c.getColumnIndexOrThrow("max_uses")),
                        c.getLong(c.getColumnIndexOrThrow("cooldown_ms")), c.getDouble(c.getColumnIndexOrThrow("min_confidence")),
                        CombatRuleEngine.Fallback.valueOf(c.getString(c.getColumnIndexOrThrow("fallback"))),
                        c.getInt(c.getColumnIndexOrThrow("enabled")) == 1));
            }
        }
        return result;
    }

    public void recordOutcome(String ruleId, String outcome, String reason) {
        ContentValues v = new ContentValues(); v.put("rule_id", ruleId); v.put("occurred_at", System.currentTimeMillis());
        v.put("outcome", outcome); v.put("reason", reason);
        helper.getWritableDatabase().insert("rule_execution_history", null, v);
    }

    public int countRules() {
        try (Cursor c = helper.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM combat_rules", null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }
    public void close() { helper.close(); }
}
