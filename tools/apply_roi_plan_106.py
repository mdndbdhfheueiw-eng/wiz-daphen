from pathlib import Path
root = Path("_build_source/android-app")
main = root / "app/src/main/java/com/wvdpocket"
tests = root / "app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True, exist_ok=True)
(main / "UpstreamRoiPlan.java").write_text(Path("patches/0.106/UpstreamRoiPlan.java").read_text())
(tests / "UpstreamRoiPlanTest.java").write_text(Path("patches/0.106/UpstreamRoiPlanTest.java").read_text())
gradle = root / "app/build.gradle"
g = gradle.read_text()
assert "versionCode 105" in g and "versionName '0.105'" in g, "expected 0.105 base"
gradle.write_text(g.replace("versionCode 105", "versionCode 106").replace("versionName '0.105'", "versionName '0.106'"))
validator = Path("_build_source/tools/validate-project.sh")
v = validator.read_text().replace("versionCode 105", "versionCode 106").replace("versionName '0.105'", "versionName '0.106'")
validator.write_text(v)
print("Installed 0.106 calibrated ROI geometry adapter; pixel processing and input dispatch remain disabled.")
