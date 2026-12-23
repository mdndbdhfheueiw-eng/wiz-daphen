from pathlib import Path
root = Path("_build_source/android-app")
main = root / "app/src/main/java/com/wvdpocket"
tests = root / "app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True, exist_ok=True)
(main / "UpstreamTargetBehavior.java").write_text(Path("patches/0.103/UpstreamTargetBehavior.java").read_text())
(tests / "UpstreamTargetBehaviorTest.java").write_text(Path("patches/0.103/UpstreamTargetBehaviorTest.java").read_text())
gradle = root / "app/build.gradle"
g = gradle.read_text()
assert "versionCode 102" in g and "versionName '0.102'" in g, "expected 0.102 base"
gradle.write_text(g.replace("versionCode 102", "versionCode 103").replace("versionName '0.102'", "versionName '0.103'"))
validator = Path("_build_source/tools/validate-project.sh")
v = validator.read_text().replace("versionCode 102", "versionCode 103").replace("versionName '0.102'", "versionName '0.103'")
validator.write_text(v)
print("Installed path-aware target behavior semantics 0.103.")
