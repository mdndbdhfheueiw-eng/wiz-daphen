from pathlib import Path
root=Path("_build_source/android-app/app/src/main")
java=root/"java/com/wvdpocket"
tests=Path("_build_source/android-app/app/src/test/java/com/wvdpocket")
tests.mkdir(parents=True,exist_ok=True)
(java/"CombatResourceTextParser.java").write_text(Path("patches/0.081/CombatResourceTextParser.java").read_text())
(tests/"CombatResourceTextParserTest.java").write_text(Path("patches/0.081/CombatResourceTextParserTest.java").read_text())
service=java/"ScreenCaptureService.java"
s=service.read_text()
anchor="                                GameStateParser.ParsedState parsed = GameStateParser.parse(raw);"
assert anchor in s, "Live OCR callback anchor missing; refusing unexpected source."
insert=anchor+"""
                                // OCR values are persisted as unverified observations only.
                                // They cannot initialize or mutate spendable character balances.
                                CombatResourceTextParser.Snapshot resources = CombatResourceTextParser.parse(raw);
                                if (!resources.isEmpty()) {
                                    getSharedPreferences("wvd-pocket", MODE_PRIVATE).edit()
                                            .putString("last_combat_resource_ocr", resources.toJson())
                                            .putLong("last_combat_resource_ocr_at", System.currentTimeMillis()).apply();
                                    if (runtimeSessionId != null) {
                                        RuntimeMemoryStore resourceMemory = new RuntimeMemoryStore(this);
                                        try {
                                            if (resources.hasWillpower()) {
                                                resourceMemory.recordMetric(runtimeSessionId,"willpower_current_ocr",
                                                    resources.willpowerCurrent.doubleValue(),"points","OCR_UNVERIFIED",null);
                                                resourceMemory.recordMetric(runtimeSessionId,"willpower_max_ocr",
                                                    resources.willpowerMax.doubleValue(),"points","OCR_UNVERIFIED",null);
                                            }
                                            if (resources.hasReignite()) {
                                                resourceMemory.recordMetric(runtimeSessionId,"reignite_current_ocr",
                                                    resources.reigniteCurrent.doubleValue(),"charges","OCR_UNVERIFIED",null);
                                            }
                                        } finally { resourceMemory.close(); }
                                    }
                                }"""
s=s.replace(anchor,insert,1)
service.write_text(s)
gradle=Path("_build_source/android-app/app/build.gradle")
g=gradle.read_text()
assert "versionCode 80" in g and "versionName '0.080'" in g
gradle.write_text(g.replace("versionCode 80","versionCode 81").replace("versionName '0.080'","versionName '0.081'"))
validator=Path("_build_source/tools/validate-project.sh")
v=validator.read_text().replace("versionCode 80","versionCode 81").replace("versionName '0.080'","versionName '0.081'")
v+="""
test -s "$APP/app/src/main/java/com/wvdpocket/CombatResourceTextParser.java"
test -s "$APP/app/src/test/java/com/wvdpocket/CombatResourceTextParserTest.java"
grep -q 'CombatResourceTextParser.parse(raw)' "$APP/app/src/main/java/com/wvdpocket/ScreenCaptureService.java"
grep -q 'OCR_UNVERIFIED' "$APP/app/src/main/java/com/wvdpocket/ScreenCaptureService.java"
grep -q "versionName '0.081'" "$APP/app/build.gradle"
"""
validator.write_text(v)
print("Installed 0.081 parser into live OCR callback; observations remain unverified.")
