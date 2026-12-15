CREATE TABLE IF NOT EXISTS character_resources(
 character_id TEXT PRIMARY KEY,
 willpower_current INTEGER NOT NULL CHECK(willpower_current >= 0),
 willpower_max INTEGER NOT NULL CHECK(willpower_max BETWEEN 90 AND 110),
 willpower_updated_at INTEGER NOT NULL,
 reignite_current INTEGER NOT NULL DEFAULT 3 CHECK(reignite_current BETWEEN 0 AND 3),
 reignite_updated_at INTEGER NOT NULL,
 updated_at INTEGER NOT NULL
);
CREATE TABLE IF NOT EXISTS resource_event_ledger(
 event_id TEXT PRIMARY KEY,
 character_id TEXT NOT NULL,
 event_type TEXT NOT NULL CHECK(event_type IN ('REVIVAL_SUCCESS','REIGNITE_SPENT','WILLPOWER_REGEN','REIGNITE_REGEN','MANUAL_ADJUSTMENT')),
 resource_key TEXT NOT NULL CHECK(resource_key IN ('WILLPOWER','REIGNITE')),
 delta INTEGER NOT NULL,
 balance_after INTEGER NOT NULL,
 occurred_at INTEGER NOT NULL,
 source TEXT NOT NULL DEFAULT 'UNKNOWN',
 validation_status TEXT NOT NULL DEFAULT 'UNVERIFIED',
 note TEXT,
 FOREIGN KEY(character_id) REFERENCES character_resources(character_id)
);
CREATE INDEX IF NOT EXISTS idx_resource_events_character_time ON resource_event_ledger(character_id, occurred_at);
INSERT OR IGNORE INTO db_schema_migrations(version,name,applied_at) VALUES(3,'character_willpower_and_reignite_rules',CAST(strftime('%s','now') AS INTEGER)*1000);
