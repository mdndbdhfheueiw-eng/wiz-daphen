from pathlib import Path

root = Path("_build_source/android-app")
main = root / "app/src/main/java/com/wvdpocket"
tests = root / "app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True, exist_ok=True)
(main / "UpstreamTaskBehaviorProfile.java").write_text(
    Path("patches/0.096/UpstreamTaskBehaviorProfile.java").read_text()
)
(tests / "UpstreamTaskBehaviorProfileTest.java").write_text(
    Path("patches/0.096/UpstreamTaskBehaviorProfileTest.java").read_text()
)
gradle = root / "app/build.gradle"
g = gradle.read_text()
assert "versionCode 94" in g and "versionName '0.094'" in g, "expected 0.094 base"
gradle.write_text(g.replace("versionCode 94", "versionCode 96").replace("versionName '0.094'", "versionName '0.096'"))
validator = Path("_build_source/tools/validate-project.sh")
v = validator.read_text().replace("versionCode 94", "versionCode 96").replace("versionName '0.094'", "versionName '0.096'")
validator.write_text(v)
print("Installed lossless upstream task behavior profile 0.096.")
