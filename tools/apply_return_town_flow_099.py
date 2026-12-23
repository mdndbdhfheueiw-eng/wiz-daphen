from pathlib import Path

root = Path("_build_source/android-app")
main = root / "app/src/main/java/com/wvdpocket"
tests = root / "app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True, exist_ok=True)
(main / "UpstreamReturnTownFlow.java").write_text(
    Path("patches/0.099/UpstreamReturnTownFlow.java").read_text()
)
(tests / "UpstreamReturnTownFlowTest.java").write_text(
    Path("patches/0.099/UpstreamReturnTownFlowTest.java").read_text()
)
gradle = root / "app/build.gradle"
g = gradle.read_text()
assert "versionCode 98" in g and "versionName '0.098'" in g, "expected 0.098 base"
gradle.write_text(g.replace("versionCode 98", "versionCode 99").replace("versionName '0.098'", "versionName '0.099'"))
validator = Path("_build_source/tools/validate-project.sh")
v = validator.read_text().replace("versionCode 98", "versionCode 99").replace("versionName '0.098'", "versionName '0.099'")
validator.write_text(v)
print("Installed typed upstream return-to-town flow 0.099.")
