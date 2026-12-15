from pathlib import Path
root=Path("_build_source/android-app/app/src/main")
java=root/"java/com/wvdpocket"
tests=Path("_build_source/android-app/app/src/test/java/com/wvdpocket")
tests.mkdir(parents=True,exist_ok=True)
(java/"CombatResourceTextParser.java").write_text(Path("patches/0.082/CombatResourceTextParser.java").read_text())
(tests/"CombatResourceTextParserTest.java").write_text(Path("patches/0.082/CombatResourceTextParserTest.java").read_text())
gradle=Path("_build_source/android-app/app/build.gradle")
g=gradle.read_text()
assert "versionCode 81" in g and "versionName '0.081'" in g
gradle.write_text(g.replace("versionCode 81","versionCode 82").replace("versionName '0.081'","versionName '0.082'"))
validator=Path("_build_source/tools/validate-project.sh")
v=validator.read_text()
# The base validator may already have a normalized version marker.
# Align it when present, but do not abort installation if no old marker remains.
v=v.replace("versionCode 81","versionCode 82").replace("versionName '0.081'","versionName '0.082'")
v += """
test -s "$APP/app/src/main/java/com/wvdpocket/CombatResourceTextParser.java"
test -s "$APP/app/src/test/java/com/wvdpocket/CombatResourceTextParserTest.java"
grep -q 'willpowerInvalid' "$APP/app/src/main/java/com/wvdpocket/CombatResourceTextParser.java"
grep -q 'cap != 3' "$APP/app/src/main/java/com/wvdpocket/CombatResourceTextParser.java"
"""
validator.write_text(v)
print("Installed hardened OCR parser 0.082.")
