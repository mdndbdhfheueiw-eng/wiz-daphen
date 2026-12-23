from pathlib import Path
root = Path("_build_source/android-app")
main = root / "app/src/main/java/com/wvdpocket"
tests = root / "app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True, exist_ok=True)
(main / "UpstreamTargetInfo.java").write_text(Path("patches/0.104/UpstreamTargetInfo.java").read_text())
(tests / "UpstreamTargetInfoBoundsTest.java").write_text(Path("patches/0.104/UpstreamTargetInfoBoundsTest.java").read_text())
gradle = root / "app/build.gradle"
g = gradle.read_text()
assert "versionCode 103" in g and "versionName '0.103'" in g, "expected 0.103 base"
gradle.write_text(g.replace("versionCode 103", "versionCode 104").replace("versionName '0.103'", "versionName '0.104'"))
validator = Path("_build_source/tools/validate-project.sh")
v = validator.read_text().replace("versionCode 103", "versionCode 104").replace("versionName '0.103'", "versionName '0.104'")
validator.write_text(v)
print("Installed 0.104 swipe-coordinate bounds validation; no input dispatch enabled.")
