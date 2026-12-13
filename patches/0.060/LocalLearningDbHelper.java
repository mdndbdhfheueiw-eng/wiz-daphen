package com.wvdpocket;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Local-only observation store. Collection is opt-in and candidate strategies are never auto-promoted. */
public final class LocalLearningDbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "wvd-pocket-local.db";
    private static final int DB_VERSION = 3;
    public LocalLearningDbHelper(Context context) { super(context, DB_NAME, null, DB_VERSION); }
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE game_sessions (id INTEGER PRIMARY KEY AUTOINCREMENT, channel TEXT NOT NULL DEFAULT 'unknown', game_version TEXT, dungeon_id TEXT, started_at INTEGER NOT NULL, ended_at INTEGER, outcome TEXT)");
        db.execSQL("CREATE TABLE observations (id INTEGER PRIMARY KEY AUTOINCREMENT, session_id INTEGER, observed_at INTEGER NOT NULL, event_type TEXT NOT NULL, raw_text TEXT, normalized_id TEXT, confidence REAL NOT NULL DEFAULT 0, context_json TEXT, decision TEXT, execution_result TEXT, screenshot_ref TEXT, FOREIGN KEY(session_id) REFERENCES game_sessions(id))");
        db.execSQL("CREATE TABLE safety_events (id INTEGER PRIMARY KEY AUTOINCREMENT, occurred_at INTEGER NOT NULL, action_type TEXT NOT NULL, risk_state TEXT NOT NULL, blocked INTEGER NOT NULL, reason TEXT NOT NULL)");
        db.execSQL("CREATE TABLE strategy_candidates (id INTEGER PRIMARY KEY AUTOINCREMENT, created_at INTEGER NOT NULL, rule_json TEXT NOT NULL, sample_count INTEGER NOT NULL DEFAULT 0, success_rate REAL, death_rate REAL, status TEXT NOT NULL DEFAULT 'candidate', review_note TEXT)");
        db.execSQL("CREATE INDEX idx_observations_time ON observations(observed_at)");
        db.execSQL("CREATE INDEX idx_observations_event ON observations(event_type)");
        db.execSQL("CREATE INDEX idx_safety_time ON safety_events(occurred_at)");
        createCombatRuleTables(db); createWikiTables(db);
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) createCombatRuleTables(db);
        if (oldVersion < 3) createWikiTables(db);
        if (newVersion > 3) throw new IllegalStateException("Unsupported local database upgrade: " + oldVersion + " -> " + newVersion);
    }
    private void createCombatRuleTables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS rule_profiles (profile_id TEXT PRIMARY KEY, name TEXT NOT NULL, dungeon_id TEXT, monster_group TEXT, created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL, active INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE TABLE IF NOT EXISTS combat_rules (rule_id TEXT PRIMARY KEY, profile_id TEXT NOT NULL, actor_id TEXT NOT NULL, skill_id TEXT NOT NULL, target_id TEXT, monster_type TEXT, required_status TEXT, priority INTEGER NOT NULL DEFAULT 0, ally_hp_at_or_below INTEGER NOT NULL DEFAULT 100, min_sp INTEGER NOT NULL DEFAULT 0, min_mp INTEGER NOT NULL DEFAULT 0, skill_sp_cost INTEGER NOT NULL DEFAULT 0, skill_mp_cost INTEGER NOT NULL DEFAULT 0, reserve_sp INTEGER NOT NULL DEFAULT 0, reserve_mp INTEGER NOT NULL DEFAULT 0, max_uses INTEGER NOT NULL DEFAULT 0, cooldown_ms INTEGER NOT NULL DEFAULT 0, min_confidence REAL NOT NULL DEFAULT 0.90, fallback TEXT NOT NULL DEFAULT 'SKIP', enabled INTEGER NOT NULL DEFAULT 1, updated_at INTEGER NOT NULL, FOREIGN KEY(profile_id) REFERENCES rule_profiles(profile_id))");
        db.execSQL("CREATE TABLE IF NOT EXISTS rule_execution_history (id INTEGER PRIMARY KEY AUTOINCREMENT, rule_id TEXT NOT NULL, occurred_at INTEGER NOT NULL, outcome TEXT NOT NULL, reason TEXT, FOREIGN KEY(rule_id) REFERENCES combat_rules(rule_id))");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_rules_profile_priority ON combat_rules(profile_id, priority DESC)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_rule_history_time ON rule_execution_history(occurred_at)");
    }
    private void createWikiTables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS wiki_sources (source_id TEXT PRIMARY KEY, title TEXT NOT NULL, url TEXT NOT NULL, retrieved_at INTEGER NOT NULL, attribution TEXT, verification_status TEXT NOT NULL DEFAULT 'unverified')");
        db.execSQL("CREATE TABLE IF NOT EXISTS wiki_entries (entry_id TEXT PRIMARY KEY, category TEXT NOT NULL, name_zh TEXT, name_original TEXT, raw_fields TEXT NOT NULL, source_id TEXT NOT NULL, verified_status TEXT NOT NULL DEFAULT 'unverified', updated_at INTEGER NOT NULL, FOREIGN KEY(source_id) REFERENCES wiki_sources(source_id))");
        db.execSQL("CREATE TABLE IF NOT EXISTS wiki_favorites (entry_id TEXT PRIMARY KEY, created_at INTEGER NOT NULL, FOREIGN KEY(entry_id) REFERENCES wiki_entries(entry_id))");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_wiki_name ON wiki_entries(category, name_zh)");
    }
    public long recordObservation(boolean collectionEnabled, String eventType, String rawText, String normalizedId, double confidence, String contextJson) {
        if (!collectionEnabled) return -1;
        ContentValues v=new ContentValues(); v.put("observed_at",System.currentTimeMillis()); v.put("event_type",eventType==null?"unknown":eventType);
        v.put("raw_text",rawText); v.put("normalized_id",normalizedId); v.put("confidence",Math.max(0.0,Math.min(1.0,confidence))); v.put("context_json",contextJson);
        return getWritableDatabase().insert("observations",null,v);
    }
    public long recordCombatOutcome(boolean collectionEnabled,String monsterId,String actionId,String outcome,double confidence,String contextJson) {
        if (monsterId==null || actionId==null || outcome==null) return -1;
        try {
            org.json.JSONObject context = new org.json.JSONObject(contextJson==null?"{}":contextJson);
            context.put("actionId",actionId); context.put("outcome",outcome);
            return recordObservation(collectionEnabled,"monster_action_outcome",actionId,monsterId,confidence,context.toString());
        } catch(Exception error) { return -1; }
    }
    public long recordSafetyBlock(String actionType,String riskState,String reason) {
        ContentValues v=new ContentValues(); v.put("occurred_at",System.currentTimeMillis()); v.put("action_type",actionType==null?"unknown":actionType);
        v.put("risk_state",riskState==null?"unknown":riskState); v.put("blocked",1); v.put("reason",reason==null?"unknown state; fail closed":reason);
        return getWritableDatabase().insert("safety_events",null,v);
    }
    public int countObservations() { try(Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM observations",null)){return c.moveToFirst()?c.getInt(0):0;} }
}
