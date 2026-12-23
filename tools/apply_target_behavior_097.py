from pathlib import Path

root = Path("_build_source/android-app")
main = root / "app/src/main/java/com/wvdpocket"
tests = root / "app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True, exist_ok=True)
(main / "UpstreamTargetBehavior.java").write_text(
    Path("patches/0.097/UpstreamTargetBehavior.java").read_text()
)
(tests / "UpstreamTargetBehaviorTest.java").write_text(
    Path("patches/0.097/UpstreamTargetBehaviorTest.java").read_text()
)
gradle = root / "app/build.gradle"
g = gradle.read_text()
assert "versionCode 96" in g and "versionName '0.096'" in g, "expected 0.096 base"
gradle.write_text(g.replace("versionCode 96", "versionCode 97").replace("versionName '0.096'", "versionName '0.097'"))
validator = Path("_build_source/tools/validate-project.sh")
v = validator.read_text().replace("versionCode 96", "versionCode 97").replace("versionName '0.096'", "versionName '0.097'")
validator.write_text(v)
print("Installed upstream target behavior semantics 0.097.")
