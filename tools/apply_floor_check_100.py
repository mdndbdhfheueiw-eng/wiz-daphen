from pathlib import Path

root = Path("_build_source/android-app")
main = root / "app/src/main/java/com/wvdpocket"
tests = root / "app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True, exist_ok=True)
(main / "UpstreamFloorCheck.java").write_text(
    Path("patches/0.100/UpstreamFloorCheck.java").read_text()
)
(tests / "UpstreamFloorCheckTest.java").write_text(
    Path("patches/0.100/UpstreamFloorCheckTest.java").read_text()
)
gradle = root / "app/build.gradle"
g = gradle.read_text()
assert "versionCode 99" in g and "versionName '0.099'" in g, "expected 0.099 base"
gradle.write_text(g.replace("versionCode 99", "versionCode 100").replace("versionName '0.099'", "versionName '0.100'"))
validator = Path("_build_source/tools/validate-project.sh")
v = validator.read_text().replace("versionCode 99", "versionCode 100").replace("versionName '0.099'", "versionName '0.100'")
validator.write_text(v)
print("Installed upstream floor-check alternatives parser 0.100.")
