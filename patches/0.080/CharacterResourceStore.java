package com.wvdpocket;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.UUID;

/** Transactional character resource state and idempotent battle-resource ledger. */
public final class CharacterResourceStore {
    public enum RevivalResult { CHARGED, ALREADY_RECORDED, INSUFFICIENT_WILLPOWER, CHARACTER_NOT_INITIALIZED }
    public enum FlameResult { SPENT, ALREADY_RECORDED, NO_CHARGES, CHARACTER_NOT_INITIALIZED }
    private final RuntimeMemoryStore db;
    public CharacterResourceStore(RuntimeMemoryStore db) { this.db = db; }

    public void initialize(String characterId, int willpower, int maxWillpower, int reignite, long now) {
        if (characterId == null || characterId.trim().isEmpty()) throw new IllegalArgumentException("characterId required");
        if (maxWillpower < 90 || maxWillpower > 110 || willpower < 0 || willpower > maxWillpower || reignite < 0 || reignite > 3)
            throw new IllegalArgumentException("Invalid initial resource values");
        ContentValues v = new ContentValues();
        v.put("character_id", characterId); v.put("willpower_current", willpower); v.put("willpower_max", maxWillpower);
        v.put("willpower_updated_at", now); v.put("reignite_current", reignite); v.put("reignite_updated_at", now); v.put("updated_at", now);
        db.getWritableDatabase().insertWithOnConflict("character_resources", null, v, SQLiteDatabase.CONFLICT_IGNORE);
    }

    public Snapshot refresh(String characterId, long now) {
        SQLiteDatabase sql = db.getWritableDatabase(); sql.beginTransaction();
        try {
            Snapshot old = read(sql, characterId);
            if (old == null) return null;
            WillpowerRecoveryPolicy.Recovery wp = WillpowerRecoveryPolicy.recoverWillpower(
                    old.willpower, old.willpowerMax, old.willpowerUpdatedAt, now);
            WillpowerRecoveryPolicy.Recovery flame = WillpowerRecoveryPolicy.recoverReignite(
                    old.reignite, old.reigniteUpdatedAt, now);
            ContentValues v = new ContentValues();
            v.put("willpower_current", wp.current); v.put("willpower_updated_at", wp.updatedAt);
            v.put("reignite_current", flame.current); v.put("reignite_updated_at", flame.updatedAt);
            v.put("updated_at", now);
            sql.update("character_resources", v, "character_id=?", new String[]{characterId});
            if (wp.gained > 0) ledger(sql, characterId, "WILLPOWER_REGEN", "WILLPOWER", wp.gained, wp.current, now, "CLOCK");
            if (flame.gained > 0) ledger(sql, characterId, "REIGNITE_REGEN", "REIGNITE", flame.gained, flame.current, now, "CLOCK");
            sql.setTransactionSuccessful();
            return new Snapshot(characterId, wp.current, old.willpowerMax, wp.updatedAt, flame.current, flame.updatedAt);
        } finally { sql.endTransaction(); }
    }

    public RevivalResult recordSuccessfulRevival(String characterId, String revivalEventId, long now) {
        if (revivalEventId == null || revivalEventId.trim().isEmpty()) throw new IllegalArgumentException("revivalEventId required");
        SQLiteDatabase sql = db.getWritableDatabase(); sql.beginTransaction();
        try {
            if (eventExists(sql, revivalEventId)) { sql.setTransactionSuccessful(); return RevivalResult.ALREADY_RECORDED; }
            Snapshot s = refreshInside(sql, characterId, now);
            if (s == null) return RevivalResult.CHARACTER_NOT_INITIALIZED;
            if (!WillpowerRecoveryPolicy.canRevive(s.willpower)) { sql.setTransactionSuccessful(); return RevivalResult.INSUFFICIENT_WILLPOWER; }
            int balance = s.willpower - WillpowerRecoveryPolicy.REVIVAL_COST;
            ContentValues v = new ContentValues(); v.put("willpower_current", balance); v.put("updated_at", now);
            sql.update("character_resources", v, "character_id=?", new String[]{characterId});
            ledger(sql, revivalEventId, characterId, "REVIVAL_SUCCESS", "WILLPOWER", -30, balance, now, "CONFIRMED_GAME_EVENT");
            sql.setTransactionSuccessful(); return RevivalResult.CHARGED;
        } finally { sql.endTransaction(); }
    }

    public FlameResult spendReignite(String characterId, String spendEventId, long now) {
        if (spendEventId == null || spendEventId.trim().isEmpty()) throw new IllegalArgumentException("spendEventId required");
        SQLiteDatabase sql = db.getWritableDatabase(); sql.beginTransaction();
        try {
            if (eventExists(sql, spendEventId)) { sql.setTransactionSuccessful(); return FlameResult.ALREADY_RECORDED; }
            Snapshot s = refreshInside(sql, characterId, now);
            if (s == null) return FlameResult.CHARACTER_NOT_INITIALIZED;
            if (s.reignite <= 0) { sql.setTransactionSuccessful(); return FlameResult.NO_CHARGES; }
            int balance = s.reignite - 1;
            ContentValues v = new ContentValues(); v.put("reignite_current", balance);
            // When full, spending starts a fresh two-hour recharge interval.
            v.put("reignite_updated_at", s.reignite == 3 ? now : s.reigniteUpdatedAt);
            v.put("updated_at", now);
            sql.update("character_resources", v, "character_id=?", new String[]{characterId});
            ledger(sql, spendEventId, characterId, "REIGNITE_SPENT", "REIGNITE", -1, balance, now, "CONFIRMED_GAME_EVENT");
            sql.setTransactionSuccessful(); return FlameResult.SPENT;
        } finally { sql.endTransaction(); }
    }

    private Snapshot refreshInside(SQLiteDatabase sql, String characterId, long now) {
        Snapshot old = read(sql, characterId); if (old == null) return null;
        WillpowerRecoveryPolicy.Recovery wp = WillpowerRecoveryPolicy.recoverWillpower(old.willpower, old.willpowerMax, old.willpowerUpdatedAt, now);
        WillpowerRecoveryPolicy.Recovery flame = WillpowerRecoveryPolicy.recoverReignite(old.reignite, old.reigniteUpdatedAt, now);
        ContentValues v = new ContentValues(); v.put("willpower_current", wp.current); v.put("willpower_updated_at", wp.updatedAt);
        v.put("reignite_current", flame.current); v.put("reignite_updated_at", flame.updatedAt); v.put("updated_at", now);
        sql.update("character_resources", v, "character_id=?", new String[]{characterId});
        if (wp.gained > 0) ledger(sql, characterId, "WILLPOWER_REGEN", "WILLPOWER", wp.gained, wp.current, now, "CLOCK");
        if (flame.gained > 0) ledger(sql, characterId, "REIGNITE_REGEN", "REIGNITE", flame.gained, flame.current, now, "CLOCK");
        return new Snapshot(characterId, wp.current, old.willpowerMax, wp.updatedAt, flame.current, flame.updatedAt);
    }

    private Snapshot read(SQLiteDatabase sql, String id) {
        try (Cursor c = sql.query("character_resources", null, "character_id=?", new String[]{id}, null, null, null)) {
            if (!c.moveToFirst()) return null;
            return new Snapshot(id, c.getInt(c.getColumnIndexOrThrow("willpower_current")),
                    c.getInt(c.getColumnIndexOrThrow("willpower_max")), c.getLong(c.getColumnIndexOrThrow("willpower_updated_at")),
                    c.getInt(c.getColumnIndexOrThrow("reignite_current")), c.getLong(c.getColumnIndexOrThrow("reignite_updated_at")));
        }
    }
    private boolean eventExists(SQLiteDatabase sql, String id) {
        try (Cursor c = sql.query("resource_event_ledger", new String[]{"event_id"}, "event_id=?", new String[]{id}, null, null, null)) {
            return c.moveToFirst();
        }
    }
    private void ledger(SQLiteDatabase sql, String characterId, String type, String key, int delta, int balance, long now, String source) {
        ledger(sql, UUID.randomUUID().toString(), characterId, type, key, delta, balance, now, source);
    }
    private void ledger(SQLiteDatabase sql, String eventId, String characterId, String type, String key, int delta, int balance, long now, String source) {
        ContentValues v = new ContentValues(); v.put("event_id", eventId); v.put("character_id", characterId);
        v.put("event_type", type); v.put("resource_key", key); v.put("delta", delta); v.put("balance_after", balance);
        v.put("occurred_at", now); v.put("source", source); v.put("validation_status", source.startsWith("CONFIRMED") ? "CONFIRMED" : "UNVERIFIED");
        sql.insertOrThrow("resource_event_ledger", null, v);
    }

    public static final class Snapshot {
        public final String characterId; public final int willpower, willpowerMax, reignite;
        public final long willpowerUpdatedAt, reigniteUpdatedAt;
        Snapshot(String id, int wp, int max, long wpAt, int flame, long flameAt) {
            characterId=id; willpower=wp; willpowerMax=max; willpowerUpdatedAt=wpAt; reignite=flame; reigniteUpdatedAt=flameAt;
        }
    }
}
