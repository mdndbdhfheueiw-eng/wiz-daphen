from pathlib import Path
import sqlite3

root = Path("_build_source/android-app/app/src/main")
service = root / "java/com/wvdpocket/ScreenCaptureService.java"
s = service.read_text()
anchor = "    private final CaptureSessionGuard captureGuard = new CaptureSessionGuard();"
assert anchor in s, "capture guard insertion anchor missing"
s = s.replace(anchor, anchor + "\n    private String runtimeSessionId;", 1)

anchor = "            if (projection == null) { stopSelf(startId); return START_NOT_STICKY; }"
assert anchor in s, "projection initialization anchor missing"
s = s.replace(anchor, anchor + """
            RuntimeMemoryStore memory = new RuntimeMemoryStore(this);
            try { runtimeSessionId = memory.startSession("DEVICE_TEST", "0.079", null, null); }
            finally { memory.close(); }""", 1)

anchor = "                                GameStateParser.ParsedState parsed = GameStateParser.parse(raw);"
assert anchor in s, "OCR parsed-state anchor missing"
s = s.replace(anchor, anchor + """
                                if (runtimeSessionId != null) {
                                    RuntimeMemoryStore memory = new RuntimeMemoryStore(this);
                                    try { memory.recordOcr(runtimeSessionId, raw, raw, null, null, null,
                                            0L, false, parsed.toJson()); }
                                    finally { memory.close(); }
                                }""", 1)

anchor = "    @Override public void onDestroy() {"
assert anchor in s, "service teardown anchor missing"
s = s.replace(anchor, anchor + """
        if (runtimeSessionId != null) {
            RuntimeMemoryStore memory = new RuntimeMemoryStore(this);
            try { memory.finishSession(runtimeSessionId, "UNKNOWN"); }
            catch (RuntimeException ignored) { /* preserve service teardown */ }
            finally { memory.close(); }
        }""", 1)
service.write_text(s)

gradle = Path("_build_source/android-app/app/build.gradle")
g = gradle.read_text()
assert "versionCode 78" in g and "versionName '0.078'" in g, "unexpected base app version"
gradle.write_text(g.replace("versionCode 78", "versionCode 79").replace("versionName '0.078'", "versionName '0.079'"))

validator = Path("_build_source/tools/validate-project.sh")
v = validator.read_text().replace("versionCode 78", "versionCode 79").replace("versionName '0.078'", "versionName '0.079'")
validator.write_text(v)

db = sqlite3.connect(":memory:")
db.executescript(Path("database/migrations/002_runtime_memory.sql").read_text())
required = {"device_profiles","game_profiles","runtime_sessions","task_executions","step_executions",
            "metric_samples","ocr_observations","failure_events","recovery_attempts","strategy_versions",
            "strategy_evaluations","strategy_experiments","environment_events","strategy_feedback"}
found = {r[0] for r in db.execute("SELECT name FROM sqlite_master WHERE type='table'")}
assert required <= found, sorted(required - found)
assert db.execute("PRAGMA integrity_check").fetchone()[0] == "ok"
assert not db.execute("PRAGMA foreign_key_check").fetchall()
try:
    db.execute("INSERT INTO runtime_sessions(session_id,source,app_version,started_at) VALUES('bad','FAKE','x',1)")
    raise AssertionError("invalid provenance accepted")
except sqlite3.IntegrityError:
    pass
print("Runtime memory v2 schema and service patch validated.")
