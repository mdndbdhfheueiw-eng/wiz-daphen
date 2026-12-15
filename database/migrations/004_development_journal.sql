-- Proposed Android SQLite development journal schema.
-- This migration is not active until wired into LocalLearningDbHelper and verified on-device.
CREATE TABLE IF NOT EXISTS development_journal (
    record_id TEXT PRIMARY KEY NOT NULL,
    created_at_utc TEXT NOT NULL,
    record_type TEXT NOT NULL,
    app_version TEXT NOT NULL,
    source_commit TEXT,
    payload_json TEXT NOT NULL,
    payload_sha256 TEXT NOT NULL,
    sync_state TEXT NOT NULL DEFAULT 'PENDING'
        CHECK (sync_state IN ('PENDING', 'SYNCED', 'CONFLICT', 'LOCAL_ONLY')),
    remote_commit TEXT,
    synced_at_utc TEXT
);

CREATE INDEX IF NOT EXISTS idx_development_journal_sync_state
    ON development_journal(sync_state, created_at_utc);

CREATE INDEX IF NOT EXISTS idx_development_journal_type_time
    ON development_journal(record_type, created_at_utc);
