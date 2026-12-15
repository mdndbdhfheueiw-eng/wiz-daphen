from pathlib import Path
import sqlite3

root = Path("_build_source/android-app/app/src/main")
assets = root / "assets/migrations"
assets.mkdir(parents=True, exist_ok=True)
(assets / "004_development_journal.sql").write_text(
    Path("database/migrations/004_development_journal.sql").read_text()
)
java = root / "java/com/wvdpocket/RuntimeMemoryStore.java"
java.write_text(Path("patches/0.083/RuntimeMemoryStore.java").read_text())

gradle = Path("_build_source/android-app/app/build.gradle")
g = gradle.read_text()
assert "versionCode 82" in g and "versionName '0.082'" in g, "expected 0.082 base"
gradle.write_text(g.replace("versionCode 82", "versionCode 83").replace("versionName '0.082'", "versionName '0.083'"))

validator = Path("_build_source/tools/validate-project.sh")
v = validator.read_text().replace("versionCode 82", "versionCode 83").replace("versionName '0.082'", "versionName '0.083'")
validator.write_text(v)

db = sqlite3.connect(":memory:")
db.executescript(Path("database/migrations/002_runtime_memory.sql").read_text())
db.executescript(Path("database/migrations/003_character_combat_resources.sql").read_text())
sql = Path("database/migrations/004_development_journal.sql").read_text()
db.executescript(sql)
db.executescript(sql)  # migration must be safely repeatable
columns = {r[1] for r in db.execute("PRAGMA table_info(development_journal)")}
required = {"record_id","created_at_utc","record_type","app_version","source_commit","payload_json","payload_sha256","sync_state","remote_commit","synced_at_utc"}
assert required <= columns, sorted(required-columns)
db.execute("""INSERT INTO development_journal(record_id,created_at_utc,record_type,app_version,payload_json,payload_sha256)
VALUES('smoke-1','2026-12-16T00:00:00Z','BUILD_CHECKPOINT','0.083','{}','testhash')""")
assert db.execute("SELECT sync_state FROM development_journal WHERE record_id='smoke-1'").fetchone()[0] == "PENDING"
assert db.execute("PRAGMA integrity_check").fetchone()[0] == "ok"
assert not db.execute("PRAGMA foreign_key_check").fetchall()
assert "DB_VERSION = 4" in java.read_text()
assert 'migrations/004_development_journal.sql' in java.read_text()
print("Development journal SQLite migration v4 smoke tests passed.")
