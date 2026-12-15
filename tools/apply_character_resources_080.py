from pathlib import Path
import sqlite3

root = Path("_build_source/android-app/app/src/main")
java = root / "java/com/wvdpocket"
tests = Path("_build_source/android-app/app/src/test/java/com/wvdpocket")
assets = root / "assets/migrations"
assets.mkdir(parents=True, exist_ok=True)
tests.mkdir(parents=True, exist_ok=True)
for name in ("RuntimeMemoryStore.java", "WillpowerRecoveryPolicy.java", "CharacterResourceStore.java", "RecoveryPolicyEngine.java"):
    (java / name).write_text(Path("patches/0.080/" + name).read_text())
(assets / "003_character_combat_resources.sql").write_text(Path("database/migrations/003_character_combat_resources.sql").read_text())
(tests / "WillpowerRecoveryPolicyTest.java").write_text(Path("patches/0.080/WillpowerRecoveryPolicyTest.java").read_text())
(tests / "RecoveryPolicyResourceTest.java").write_text(Path("patches/0.080/RecoveryPolicyResourceTest.java").read_text())
(tests / "RecoveryPolicyEngineTest.java").write_text(Path("patches/0.080/RecoveryPolicyEngineTest.java").read_text())

gradle = Path("_build_source/android-app/app/build.gradle")
g = gradle.read_text()
assert "versionCode 79" in g and "versionName '0.079'" in g, "expected 0.079 base after previous patch"
gradle.write_text(g.replace("versionCode 79", "versionCode 80").replace("versionName '0.079'", "versionName '0.080'"))
validator = Path("_build_source/tools/validate-project.sh")
v = validator.read_text()
v = v.replace("versionCode 79", "versionCode 80").replace("versionName '0.079'", "versionName '0.080'")
validator.write_text(v)

db = sqlite3.connect(":memory:")
db.execute("PRAGMA foreign_keys=ON")
db.executescript(Path("database/migrations/002_runtime_memory.sql").read_text())
db.executescript(Path("database/migrations/003_character_combat_resources.sql").read_text())
required = {"character_resources", "resource_event_ledger"}
found = {r[0] for r in db.execute("SELECT name FROM sqlite_master WHERE type='table'")}
assert required <= found, sorted(required-found)
db.execute("INSERT INTO character_resources(character_id,willpower_current,willpower_max,willpower_updated_at,reignite_current,reignite_updated_at,updated_at) VALUES('hero',90,100,0,3,0,0)")
try:
    db.execute("INSERT INTO character_resources(character_id,willpower_current,willpower_max,willpower_updated_at,reignite_current,reignite_updated_at,updated_at) VALUES('bad',10,120,0,4,0,0)")
    raise AssertionError("resource caps not enforced")
except sqlite3.IntegrityError:
    pass
db.execute("INSERT INTO resource_event_ledger(event_id,character_id,event_type,resource_key,delta,balance_after,occurred_at) VALUES('revive-1','hero','REVIVAL_SUCCESS','WILLPOWER',-30,60,1000)")
try:
    db.execute("INSERT INTO resource_event_ledger(event_id,character_id,event_type,resource_key,delta,balance_after,occurred_at) VALUES('revive-1','hero','REVIVAL_SUCCESS','WILLPOWER',-30,30,1001)")
    raise AssertionError("duplicate event ID accepted")
except sqlite3.IntegrityError:
    pass
assert db.execute("PRAGMA integrity_check").fetchone()[0] == "ok"
assert not db.execute("PRAGMA foreign_key_check").fetchall()
print("Character resource schema v3 smoke tests passed.")
