-- WVD Pocket local catalog aliases, schema version 7
CREATE TABLE IF NOT EXISTS wiki_item_aliases (
  alias_id INTEGER PRIMARY KEY AUTOINCREMENT,
  entry_id TEXT NOT NULL,
  alias_text TEXT NOT NULL,
  normalized_alias TEXT NOT NULL,
  language TEXT NOT NULL DEFAULT 'unknown',
  source_type TEXT NOT NULL DEFAULT 'candidate',
  verification_status TEXT NOT NULL DEFAULT 'candidate',
  created_at INTEGER NOT NULL,
  UNIQUE(entry_id, normalized_alias),
  FOREIGN KEY(entry_id) REFERENCES wiki_entries(entry_id)
);
CREATE INDEX IF NOT EXISTS idx_wiki_alias_normalized
  ON wiki_item_aliases(normalized_alias, verification_status);
