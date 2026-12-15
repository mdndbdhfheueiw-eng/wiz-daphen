package com.wvdpocket;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/** Local evidence store. Simulated, device, and live-game evidence remain separate. Schema is migrated from the checked-in SQL asset; nullable metrics stay unknown rather than being recorded as zero. */
public final class RuntimeMemoryStore extends SQLiteOpenHelper {
    private static final String DB_NAME = "wvd-pocket-runtime.db";
    private static final int DB_VERSION = 4;
    private final Context appContext;

    public RuntimeMemoryStore(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
        appContext = context.getApplicationContext();
        setWriteAheadLoggingEnabled(true);
    }

    @Override public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override public void onCreate(SQLiteDatabase db) { applyMigration(db, "migrations/002_runtime_memory.sql"); applyMigration(db, "migrations/003_character_combat_resources.sql"); applyMigration(db, "migrations/004_development_journal.sql"); }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) applyMigration(db, "migrations/002_runtime_memory.sql");
        if (oldVersion < 3) applyMigration(db, "migrations/003_character_combat_resources.sql");
        if (oldVersion < 4) applyMigration(db, "migrations/004_development_journal.sql");
        if (newVersion > 4) throw new IllegalStateException("Unsupported runtime DB version " + newVersion);
    }

    private void applyMigration(SQLiteDatabase db, String assetPath) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                appContext.getAssets().open(assetPath), StandardCharsets.UTF_8))) {
            StringBuilder sql = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("--") || trimmed.startsWith("PRAGMA")) continue;
                sql.append(line).append('\n');
                if (trimmed.endsWith(";")) {
                    String statement = sql.toString().trim();
                    if (!statement.isEmpty()) db.execSQL(statement.substring(0, statement.length() - 1));
                    sql.setLength(0);
                }
            }
            if (sql.toString().trim().length() > 0) db.execSQL(sql.toString());
        } catch (Exception error) {
            throw new IllegalStateException("Unable to apply runtime memory migration", error);
        }
    }

    public String startSession(String source, String appVersion, String deviceId, String gameProfileId) {
        if (!("SIMULATED".equals(source) || "DEVICE_TEST".equals(source) || "LIVE_GAME".equals(source)))
            throw new IllegalArgumentException("Invalid evidence source");
        String id = UUID.randomUUID().toString();
        ContentValues v = new ContentValues();
        v.put("session_id", id); v.put("source", source);
        v.put("app_version", appVersion == null ? "unknown" : appVersion);
        v.put("device_id", deviceId); v.put("game_profile_id", gameProfileId);
        v.put("started_at", System.currentTimeMillis()); v.put("outcome", "UNKNOWN");
        v.put("validation_status", "UNVERIFIED");
        getWritableDatabase().insertOrThrow("runtime_sessions", null, v);
        return id;
    }

    public long recordOcr(String sessionId, String rawText, String normalizedText,
                          String fieldKey, String fieldValue, Double confidence, Long latencyMs,
                          boolean empty, String contextJson) {
        ContentValues v = new ContentValues();
        v.put("session_id", sessionId); v.put("observed_at", System.currentTimeMillis());
        v.put("language_hint", "zh-Hant/zh-Hans/ja"); v.put("raw_text", rawText);
        v.put("normalized_text", normalizedText); v.put("field_key", fieldKey); v.put("field_value", fieldValue);
        if (confidence != null) v.put("confidence", confidence);
        if (latencyMs != null) v.put("latency_ms", latencyMs);
        v.put("is_empty", empty ? 1 : 0);
        v.put("validation_status", "UNVERIFIED"); v.put("context_json", contextJson);
        return getWritableDatabase().insert("ocr_observations", null, v);
    }

    public void recordMetric(String sessionId, String key, Double value, String unit, String source, Double confidence) {
        ContentValues v = new ContentValues();
        v.put("session_id", sessionId); v.put("sampled_at", System.currentTimeMillis());
        v.put("metric_key", key); if (value != null) v.put("metric_value", value);
        v.put("unit", unit); v.put("source", source == null ? "UNKNOWN" : source);
        if (confidence != null) v.put("confidence", confidence);
        getWritableDatabase().insert("metric_samples", null, v);
    }

    public String recordFailure(String sessionId, String category, String reasonCode, String detail, String preStateJson) {
        String id = UUID.randomUUID().toString();
        ContentValues v = new ContentValues();
        v.put("failure_id", id); v.put("session_id", sessionId);
        v.put("occurred_at", System.currentTimeMillis()); v.put("category", category);
        v.put("reason_code", reasonCode); v.put("detail", detail); v.put("pre_state_json", preStateJson);
        v.put("validation_status", "UNVERIFIED");
        getWritableDatabase().insertOrThrow("failure_events", null, v);
        return id;
    }

    public void recordRecovery(String failureId, String strategyId, String action, int attemptNo,
                               int depth, Long durationMs, String outcome, String terminalState) {
        if (!("SUCCESS".equals(outcome) || "FAILED".equals(outcome) || "UNKNOWN".equals(outcome) || "ABORTED".equals(outcome)))
            throw new IllegalArgumentException("Invalid recovery outcome");
        ContentValues v = new ContentValues();
        v.put("recovery_id", UUID.randomUUID().toString()); v.put("failure_id", failureId);
        v.put("attempted_at", System.currentTimeMillis()); v.put("strategy_id", strategyId);
        v.put("recovery_action", action); v.put("attempt_no", attemptNo); v.put("depth", depth);
        if (durationMs != null) v.put("duration_ms", durationMs);
        v.put("outcome", outcome); v.put("terminal_state", terminalState);
        v.put("validation_status", "UNVERIFIED");
        getWritableDatabase().insertOrThrow("recovery_attempts", null, v);
    }

    public void finishSession(String sessionId, String outcome) {
        if (!("SUCCESS".equals(outcome) || "FAILED".equals(outcome) || "PARTIAL".equals(outcome)
                || "UNKNOWN".equals(outcome) || "ABORTED".equals(outcome)))
            throw new IllegalArgumentException("Invalid session outcome");
        ContentValues v = new ContentValues();
        v.put("ended_at", System.currentTimeMillis()); v.put("outcome", outcome);
        getWritableDatabase().update("runtime_sessions", v, "session_id=?", new String[]{sessionId});
    }
}
