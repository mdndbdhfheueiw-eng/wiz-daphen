from pathlib import Path

root = Path("_build_source/android-app")
main = root / "app/src/main/java/com/wvdpocket"
tests = root / "app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True, exist_ok=True)
(main / "UpstreamSpecialJunkTransition.java").write_text(
    Path("patches/0.098/UpstreamSpecialJunkTransition.java").read_text()
)
(tests / "UpstreamSpecialJunkTransitionTest.java").write_text(
    Path("patches/0.098/UpstreamSpecialJunkTransitionTest.java").read_text()
)
gradle = root / "app/build.gradle"
g = gradle.read_text()
assert "versionCode 97" in g and "versionName '0.097'" in g, "expected 0.097 base"
gradle.write_text(g.replace("versionCode 97", "versionCode 98").replace("versionName '0.097'", "versionName '0.098'"))
validator = Path("_build_source/tools/validate-project.sh")
v = validator.read_text().replace("versionCode 97", "versionCode 98").replace("versionName '0.097'", "versionName '0.098'")
validator.write_text(v)
print("Installed upstream special-junk callback validation 0.098.")
