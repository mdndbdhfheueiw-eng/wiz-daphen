from pathlib import Path
root = Path("_build_source/android-app")
main = root / "app/src/main/java/com/wvdpocket"
tests = root / "app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True, exist_ok=True)
(main / "UpstreamTargetInfo.java").write_text(Path("patches/0.105/UpstreamTargetInfo.java").read_text())
(tests / "UpstreamTargetInfoTest.java").write_text(Path("patches/0.105/UpstreamTargetInfoTest.java").read_text())
(tests / "UpstreamTargetInfoBoundsTest.java").write_text(Path("patches/0.104/UpstreamTargetInfoBoundsTest.java").read_text())
gradle = root / "app/build.gradle"
g = gradle.read_text()
assert "versionCode 104" in g and "versionName '0.104'" in g, "expected 0.104 base"
gradle.write_text(g.replace("versionCode 104", "versionCode 105").replace("versionName '0.104'", "versionName '0.105'"))
validator = Path("_build_source/tools/validate-project.sh")
v = validator.read_text().replace("versionCode 104", "versionCode 105").replace("versionName '0.104'", "versionName '0.105'")
validator.write_text(v)
print("Installed 0.105 exact desktop ROI semantics; dispatch remains disabled.")
